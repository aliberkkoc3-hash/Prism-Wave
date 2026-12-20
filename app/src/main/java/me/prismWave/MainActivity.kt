package me.prismWave

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import me.prismWave.model.Track
import me.prismWave.ui.PrismDarkColors
import me.prismWave.ui.states.LoadingState
import me.prismWave.ui.states.MainMenuState

sealed class AppState {
    data object Loading : AppState()
    data class MainMenu(val initialTracks: List<Track>, val initialError: String?) : AppState()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = PrismDarkColors) {
                var currentState by remember { mutableStateOf<AppState>(AppState.Loading) }

                Crossfade(
                    targetState = currentState,
                    animationSpec = tween(500),
                    label = "stateTransition"
                ) { state ->
                    when (state) {
                        is AppState.Loading -> {
                            LoadingState { tracks, error ->
                                currentState = AppState.MainMenu(tracks, error)
                            }
                        }
                        is AppState.MainMenu -> {
                            MainMenuState(
                                initialTracks = state.initialTracks,
                                initialError = state.initialError
                            )
                        }
                    }
                }
            }
        }
    }
}
