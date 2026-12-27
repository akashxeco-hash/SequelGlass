package com.sequelglass.app.ui.screens.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sequelglass.app.domain.model.Episode
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CategorySummary(
    val type: MediaType,
    val totalCount: Int,
    val activeCount: Int,
    val previewItems: List<MediaItem>
)

data class SavedUiState(
    val categories: List<CategorySummary> = emptyList(),
    val watchNext: Pair<MediaItem, Episode>? = null,
    val nextRelease: MediaItem? = null
)

class SavedViewModel(repository: MediaRepository) : ViewModel() {

    val uiState: StateFlow<SavedUiState> = combine(
        repository.observeSavedMedia(),
        repository.observeWatchNextEpisodes(),
        repository.observeUpcoming()
    ) { saved, watchNextList, upcoming ->
        val categories = MediaType.entries.map { type ->
            val items = saved.filter { it.type == type }
            CategorySummary(
                type = type,
                totalCount = items.size,
                activeCount = items.count { it.trackingStatus == com.sequelglass.app.domain.model.TrackingStatus.IN_PROGRESS },
                previewItems = items.take(3)
            )
        }
        SavedUiState(
            categories = categories,
            watchNext = watchNextList.firstOrNull(),
            nextRelease = upcoming.firstOrNull()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SavedUiState()
    )

    class Factory(private val repository: MediaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SavedViewModel(repository) as T
        }
    }
}
