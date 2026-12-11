package ui.screens

import com.example.project_mobile_app.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SavedItineraryRoute(
    onBack: () -> Unit,
    viewModel: SavedItineraryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    val saved = state.saved
    val itinerary = state.itinerary

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.hasError || saved == null || itinerary == null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.saved_itinerary_load_error))

                Spacer(Modifier.height(16.dp))

                Button(onClick = viewModel::loadItinerary) {
                    Text(stringResource(R.string.saved_itinerary_retry))
                }

                TextButton(onClick = onBack) {
                    Text(stringResource(R.string.action_back))
                }
            }
        }

        else -> {
            ItineraryResultScreen(
                interests = saved.interests,
                durationHours = saved.durationHours,
                startMinutes = saved.startMinutes,
                startingPoint = saved.startingPoint,
                generation = saved.generation,
                itinerary = itinerary,
                selectedTab = state.selectedTab,
                onTabChanged = viewModel::onTabChanged,
                onBack = onBack,
                readOnly = true
            )
        }
    }
}
