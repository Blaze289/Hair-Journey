package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Local-only persistence backed by SharedPreferences + app-private JPEG files.
 * Every disk operation is wrapped in try/catch with an in-memory fallback
 * so the app keeps working even if device storage is unavailable.
 */
class LocalJourneyRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefsName = "hair_journey_companion_v1"
    private val stateKey = "journey_state_json"

    // In-memory fallbacks when storage is unavailable
    private var inMemoryData: JourneyData = JourneyData()
    private val inMemoryPhotos = mutableMapOf<String, ByteArray>()

    var storageAvailable: Boolean = true
        private set

    fun loadJourneyData(): JourneyData {
        return try {
            val prefs = appContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            val raw = prefs.getString(stateKey, null)
            storageAvailable = true
            if (raw.isNullOrBlank()) {
                inMemoryData
            } else {
                parseJson(raw).also { inMemoryData = it }
            }
        } catch (_: Exception) {
            storageAvailable = false
            inMemoryData
        }
    }

    fun saveJourneyData(data: JourneyData) {
        inMemoryData = data
        try {
            val prefs = appContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            val json = serializeJson(data)
            prefs.edit().putString(stateKey, json).apply()
            storageAvailable = true
        } catch (_: Exception) {
            storageAvailable = false
        }
    }

    /**
     * Reads a picked image URI, shrinks it to max 480px on the longest edge,
     * compresses to JPEG (~72% quality), and stores only locally on device.
     */
    suspend fun saveShrunkPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        val photoKey = "parting_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val bytes = shrinkImageUriToJpeg(uri) ?: return@withContext null

        inMemoryPhotos[photoKey] = bytes
        try {
            val dir = File(appContext.filesDir, "checkin_photos")
            if (!dir.exists()) dir.mkdirs()
            File(dir, "$photoKey.jpg").writeBytes(bytes)
        } catch (_: Exception) {
            // In-memory cache already holds the shrunk bytes
        }
        photoKey
    }

    suspend fun loadPhotoBitmap(photoKey: String): Bitmap? = withContext(Dispatchers.IO) {
        inMemoryPhotos[photoKey]?.let { bytes ->
            return@withContext try {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (_: Exception) {
                null
            }
        }
        try {
            val file = File(File(appContext.filesDir, "checkin_photos"), "$photoKey.jpg")
            if (file.exists()) {
                val bytes = file.readBytes()
                inMemoryPhotos[photoKey] = bytes
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun clearAllData() {
        inMemoryData = JourneyData()
        inMemoryPhotos.clear()
        try {
            val prefs = appContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
        } catch (_: Exception) {
            storageAvailable = false
        }
        try {
            val dir = File(appContext.filesDir, "checkin_photos")
            if (dir.exists()) dir.deleteRecursively()
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    private fun shrinkImageUriToJpeg(uri: Uri): ByteArray? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            val maxDim = 480
            var sampleSize = 1
            while ((srcW / sampleSize) > maxDim * 2 || (srcH / sampleSize) > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scale = maxDim.toFloat() / max(decoded.width, decoded.height).toFloat()
            val scaled = if (scale < 1f) {
                val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val rotationDegrees = try {
                appContext.contentResolver.openInputStream(uri)?.use { exifStream ->
                    when (android.media.ExifInterface(exifStream).getAttributeInt(
                        android.media.ExifInterface.TAG_ORIENTATION,
                        android.media.ExifInterface.ORIENTATION_NORMAL,
                    )) {
                        android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
            } catch (_: Exception) {
                0f
            }

            val finalBitmap = if (rotationDegrees != 0f) {
                val matrix = android.graphics.Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(scaled, 0, 0, scaled.width, scaled.height, matrix, true).also {
                    if (it !== scaled) scaled.recycle()
                }
            } else {
                scaled
            }

            val out = ByteArrayOutputStream()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 72, out)
            finalBitmap.recycle()
            out.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    private fun serializeJson(data: JourneyData): String {
        val root = JSONObject()
        root.put("isDemo", data.isDemo)

        data.profile?.let { p ->
            val prof = JSONObject()
            prof.put("product", p.product.name)
            prof.put("serumConcern", p.serumConcern)
            prof.put("gummyConcern", p.gummyConcern)
            prof.put("serumSize", p.serumSize.name)
            prof.put("serumEstimatedDays", p.serumEstimatedDays)
            prof.put("gummyPack", p.gummyPack.name)
            prof.put("startDateIso", p.startDateIso)
            root.put("profile", prof)
        }

        val logsArr = JSONArray()
        data.dailyLogs.values.forEach { log ->
            logsArr.put(
                JSONObject().apply {
                    put("dateIso", log.dateIso)
                    put("serumMorning", log.serumMorning)
                    put("serumNight", log.serumNight)
                    put("gummyAfterMeal", log.gummyAfterMeal)
                },
            )
        }
        root.put("dailyLogs", logsArr)

        val checkInsArr = JSONArray()
        data.checkIns.forEach { item ->
            checkInsArr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("dateIso", item.dateIso)
                    put("hairFall", item.hairFall.name)
                    put("note", item.note)
                    if (item.photoKey != null) put("photoKey", item.photoKey)
                },
            )
        }
        root.put("checkIns", checkInsArr)

        val reactionsArr = JSONArray()
        data.reactions.forEach { item ->
            reactionsArr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("dateIso", item.dateIso)
                    put("type", item.type.name)
                    put("note", item.note)
                },
            )
        }
        root.put("reactions", reactionsArr)

        return root.toString()
    }

    private fun parseJson(raw: String): JourneyData {
        val root = JSONObject(raw)
        val isDemo = root.optBoolean("isDemo", false)

        val profile = if (root.has("profile") && !root.isNull("profile")) {
            val prof = root.getJSONObject("profile")
            val product = safeEnum(prof.optString("product"), ProductSelection.SERUM)
            val serumSize = safeEnum(prof.optString("serumSize"), SerumSize.ML_25)
            val gummyPack = safeEnum(prof.optString("gummyPack"), GummyPackSize.PACK_30)
            JourneyProfile(
                product = product,
                serumConcern = prof.optString("serumConcern", ProductCatalog.serumConcerns.first()),
                gummyConcern = prof.optString("gummyConcern", ProductCatalog.gummyConcerns.first()),
                serumSize = serumSize,
                serumEstimatedDays = prof.optInt("serumEstimatedDays", serumSize.defaultEstimatedDays),
                gummyPack = gummyPack,
                startDateIso = prof.optString("startDateIso", DateUtils.todayIso()),
            )
        } else {
            null
        }

        val logsMap = mutableMapOf<String, DailyLogEntry>()
        val logsArr = root.optJSONArray("dailyLogs") ?: JSONArray()
        for (i in 0 until logsArr.length()) {
            val obj = logsArr.getJSONObject(i)
            val dateIso = obj.optString("dateIso", "")
            if (dateIso.isNotBlank()) {
                logsMap[dateIso] = DailyLogEntry(
                    dateIso = dateIso,
                    serumMorning = obj.optBoolean("serumMorning", false),
                    serumNight = obj.optBoolean("serumNight", false),
                    gummyAfterMeal = obj.optBoolean("gummyAfterMeal", false),
                )
            }
        }

        val checkIns = mutableListOf<CheckInEntry>()
        val checkInsArr = root.optJSONArray("checkIns") ?: JSONArray()
        for (i in 0 until checkInsArr.length()) {
            val obj = checkInsArr.getJSONObject(i)
            checkIns.add(
                CheckInEntry(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    dateIso = obj.optString("dateIso", DateUtils.todayIso()),
                    hairFall = safeEnum(obj.optString("hairFall"), HairFallLevel.MEDIUM),
                    note = obj.optString("note", ""),
                    photoKey = if (obj.has("photoKey") && !obj.isNull("photoKey")) {
                        obj.optString("photoKey")
                    } else {
                        null
                    },
                ),
            )
        }

        val reactions = mutableListOf<ReactionEntry>()
        val reactionsArr = root.optJSONArray("reactions") ?: JSONArray()
        for (i in 0 until reactionsArr.length()) {
            val obj = reactionsArr.getJSONObject(i)
            reactions.add(
                ReactionEntry(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    dateIso = obj.optString("dateIso", DateUtils.todayIso()),
                    type = safeEnum(obj.optString("type"), ReactionType.ITCHING),
                    note = obj.optString("note", ""),
                ),
            )
        }

        return JourneyData(
            profile = profile,
            dailyLogs = logsMap,
            checkIns = checkIns,
            reactions = reactions,
            isDemo = isDemo,
        )
    }

    private inline fun <reified T : Enum<T>> safeEnum(name: String, fallback: T): T {
        return try {
            enumValueOf<T>(name)
        } catch (_: Exception) {
            fallback
        }
    }
}
