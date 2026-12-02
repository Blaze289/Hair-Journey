package com.example.data

/**
 * Product facts taken directly from the product pages.
 * Do not add marketing or unverified health claims.
 */
object ProductCatalog {
    const val PRODUCT_PAGE_NOTE = "Details from the product page. Check the page for current info."
    const val PRICE_CHANGE_NOTE = "Prices as listed on the product page, may change."

    val serumConcerns = listOf(
        "Hair thinning",
        "Hair fall + hair thinning",
    )

    val gummyConcerns = listOf(
        "Stage 1: Moderate hair damage",
        "Stage 2: Severe hair damage and hair thinning",
    )

    const val SERUM_INSTRUCTIONS =
        "Massage over the entire scalp for 2 minutes, twice daily, consistently for 3 months."
    const val SERUM_SUITABILITY = "Marked suitable for women above 18."

    const val GUMMY_INSTRUCTIONS = "One gummy every day, after any meal."
    const val GUMMY_INGREDIENTS_NOTE =
        "Contains biotin, zinc, vitamins B12 and D. No added refined sugar. Mixed berry flavour. Marked suitable for women above 18."

    data class GummyPricing(
        val count: Int,
        val perPieceRupees: Int,
        val listedPackPriceRupees: Int?,
        val label: String,
    )

    val gummyPacks = listOf(
        GummyPricing(count = 30, perPieceRupees = 17, listedPackPriceRupees = 499, label = "30 gummies (30 days)"),
        GummyPricing(count = 60, perPieceRupees = 14, listedPackPriceRupees = null, label = "60 gummies (60 days)"),
        GummyPricing(count = 90, perPieceRupees = 13, listedPackPriceRupees = null, label = "90 gummies (90 days)"),
        GummyPricing(count = 120, perPieceRupees = 12, listedPackPriceRupees = null, label = "120 gummies (120 days)"),
    )

    data class PhaseInfo(
        val id: Int,
        val dayRangeLabel: String,
        val title: String,
        val summary: String,
    )

    val phases = listOf(
        PhaseInfo(
            id = 1,
            dayRangeLabel = "Days 1–30",
            title = "Building the habit",
            summary = "Too early to judge. Per the product page, you won't see results in just 1 month — focus on making the routine steady.",
        ),
        PhaseInfo(
            id = 2,
            dayRangeLabel = "Days 31–60",
            title = "Early signs window",
            summary = "Serum users may notice baby hair around month 2, per the product page. Gummies are still building strength over 3 months.",
        ),
        PhaseInfo(
            id = 3,
            dayRangeLabel = "Days 61–90",
            title = "Results window",
            summary = "Per the product page, around month 3 serum users may notice visible reduction in thinning and gummy users may notice visible gain in hair strength.",
        ),
        PhaseInfo(
            id = 4,
            dayRangeLabel = "After Day 90",
            title = "Keep going",
            summary = "Per the product page: serum volume builds from month 4 onwards; gummies support improved strength and texture at month 4 and longer-term strength from month 6 onwards.",
        ),
    )

    fun phaseForDay(dayNumber: Int): PhaseInfo = when {
        dayNumber <= 30 -> phases[0]
        dayNumber <= 60 -> phases[1]
        dayNumber <= 90 -> phases[2]
        else -> phases[3]
    }

    fun reactionGuidance(type: ReactionType): String = when (type) {
        ReactionType.ITCHING ->
            "Mild itching in the first weeks is reported by some people, so monitor it. Stop using the product and consult a doctor or contact support if it is severe or does not settle."
        ReactionType.DRY_SCALP ->
            "Dryness or flaking is reported by some serum users. Monitor how your scalp feels over a few days. Stop using the product and consult a doctor or contact support if it worsens or feels uncomfortable."
        ReactionType.ACNE ->
            "Some users report breakouts near the hairline or skin changes while starting a new routine. Keep the roll-on to the scalp and wash hands after massaging. Stop using and consult a doctor if it persists."
        ReactionType.MORE_HAIR_FALL ->
            "Temporary changes in shedding can be stressful to see, and season, stress, or illness also affect hair fall. Log it in your check-ins to track the trend, and stop and consult a doctor if heavy shedding continues."
    }
}
