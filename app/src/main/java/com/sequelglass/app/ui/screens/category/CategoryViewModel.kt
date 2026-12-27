package com.sequelglass.app.ui.screens.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sequelglass.app.domain.model.Episode
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.TrackingFilter
import com.sequelglass.app.domain.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryUiState(
    val type: MediaType,
    val filters: List<TrackingFilter> = emptyList(),
    val selectedFilter: TrackingFilter = TrackingFilter.WATCHLIST,
    val outNowHero: List<MediaItem> = emptyList(),
    val watchNext: List<Pair<MediaItem, Episode>> = emptyList(),
    val upcoming: List<MediaItem> = emptyList(),
    val filteredItems: List<MediaItem> = emptyList()
)

class CategoryViewModel(
    private val type: MediaType,
    private val repository: MediaRepository
) : ViewModel() {

    private val filters = type.filterTabs()
    private val selectedFilter = MutableStateFlow(filters.first())

    val uiState: StateFlow<CategoryUiState> = combine(
        repository.observeByCategory(type),
        repository.observeWatchNextEpisodes(type),
        repository.observeUpcoming(type),
        selectedFilter
    ) { items, watchNext, upcoming, filter ->
        CategoryUiState(
            type = type,
            filters = filters,
            selectedFilter = filter,
            outNowHero = items.filter { it.isOutNowHighlight }.ifEmpty { items.take(2) },
            watchNext = watchNext,
            upcoming = upcoming,
            filteredItems = items.filter { it.trackingStatus.matchesFilter(filter) }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoryUiState(type = type, filters = filters, selectedFilter = filters.first())
    )

    fun selectFilter(filter: TrackingFilter) {
        selectedFilter.value = filter
    }

    fun markEpisodeWatched(episodeId: String, watched: Boolean) {
        viewModelScope.launch {
            repository.toggleEpisodeWatched(episodeId, watched)
        }
    }

    class Factory(
        private val type: MediaType,
        private val repository: MediaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CategoryViewModel(type, repository) as T
        }
    }
}
