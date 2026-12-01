package dev.kevin.kevbazar.presentation.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kevin.kevbazar.domain.campaign.Campaign
import dev.kevin.kevbazar.domain.model.Progress
import dev.kevin.kevbazar.domain.usecase.ObserveProgressUseCase
import dev.kevin.kevbazar.presentation.navigation.AppNavigator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Un marché de l'album. */
data class StageCard(
    val index: Int,
    /** Affaires résolues dans ce quartier (0..10). */
    val won: Int,
    val stars: Int,
    /** Tampon obtenu : les dix chines sont finies. */
    val stamped: Boolean,
    /** Quartier en cours. */
    val current: Boolean,
)

data class AlbumUiState(
    val stages: List<StageCard> = emptyList(),
    val stars: Int = 0,
    val bestStreak: Int = 0,
    /** Affaires résolues au-delà de la campagne. */
    val beyond: Int = 0,
)

class AlbumViewModel(
    observeProgress: ObserveProgressUseCase,
    private val navigator: AppNavigator,
) : ViewModel() {
    private val progress = observeProgress()

    val state: StateFlow<AlbumUiState> =
        progress
            .map(::toUiState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, toUiState(progress.value))

    fun onBack() = navigator.back()

    private fun toUiState(p: Progress): AlbumUiState {
        val stages =
            (0 until Campaign.STAGES).map { i ->
                val from = i * Campaign.STAGE
                val won = (p.won - from).coerceIn(0, Campaign.STAGE)
                StageCard(
                    index = i,
                    won = won,
                    stars =
                        p.stars
                            .drop(from)
                            .take(Campaign.STAGE)
                            .sum(),
                    stamped = won == Campaign.STAGE,
                    current = Campaign.stage(p.level) == i && p.level <= Campaign.LEVELS,
                )
            }
        return AlbumUiState(stages, p.totalStars, p.daily.bestStreak, (p.won - Campaign.LEVELS).coerceAtLeast(0))
    }
}
