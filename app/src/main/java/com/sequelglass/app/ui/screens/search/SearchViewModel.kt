package com.sequelglass.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.TrackingStatus
import com.sequelglass.app.domain.repository.MediaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SearchFilterTab(val label: String, val mediaType: MediaType?) {
    TOP("Top Results", null),
    MOVIES("Movies", MediaType.MOVIE),
    SERIES("Series", MediaType.SERIES),
    GAMES("Games", MediaType.GAME),
    BOOKS("Books", MediaType.BOOK)
}

data class SearchUiState(
    val query: String = "",
    val selectedTab: SearchFilterTab = SearchFilterTab.TOP,
    val results: List<MediaItem> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(private val repository: MediaRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedTab = MutableStateFlow(SearchFilterTab.TOP)

    val uiState: StateFlow<SearchUiState> = combine(query, selectedTab) { q, tab ->
        q to tab
    }.flatMapLatest { (q, tab) ->
        repository.searchMedia(q, tab.mediaType).combine(query) { results, currentQ ->
            SearchUiState(
                query = currentQ,
                selectedTab = tab,
                results = results
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState()
    )

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun selectTab(tab: SearchFilterTab) {
        selectedTab.value = tab
    }

    fun toggleQuickAdd(item: MediaItem) {
        viewModelScope.launch {
            val next = if (item.isSaved) TrackingStatus.NOT_SAVED else TrackingStatus.WANT
            repository.updateTrackingStatus(item.id, next)
        }
    }

    class Factory(private val repository: MediaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(repository) as T
        }
    }
}
