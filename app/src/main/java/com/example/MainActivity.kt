package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.JourneyViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.HairJourneyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HairJourneyTheme {
                HairJourneyApp()
            }
        }
    }
}

@Composable
fun HairJourneyApp(
    viewModel: JourneyViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBanner()
        }
    }

    val showOnboarding = uiState.data.profile == null || uiState.isEditingSetup

    if (uiState.isEditingSetup && uiState.data.profile != null) {
        BackHandler {
            viewModel.cancelSetupEditor()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        if (showOnboarding) {
            OnboardingScreen(
                initialProfile = uiState.data.profile,
                isEditingExisting = uiState.isEditingSetup && uiState.data.profile != null,
                onComplete = viewModel::completeOnboarding,
                onTryDemo = viewModel::loadDemoData,
                onCancelEdit = if (uiState.isEditingSetup) viewModel::cancelSetupEditor else null,
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            DashboardScreen(
                uiState = uiState,
                onToggleSerumMorning = viewModel::toggleSerumMorning,
                onToggleSerumNight = viewModel::toggleSerumNight,
                onToggleGummy = viewModel::toggleGummyAfterMeal,
                onAdjustSerumDays = viewModel::adjustSerumEstimatedDays,
                onAddCheckIn = viewModel::addCheckIn,
                onAddReaction = viewModel::addReaction,
                onEditSetup = viewModel::openSetupEditor,
                onLoadDemoData = viewModel::loadDemoData,
                onResetData = viewModel::resetAllData,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
