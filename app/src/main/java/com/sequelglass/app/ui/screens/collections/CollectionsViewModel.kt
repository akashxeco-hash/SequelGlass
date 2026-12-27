package com.sequelglass.app.ui.screens.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sequelglass.app.domain.model.MediaCollection
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CollectionRowModel(
    val collection: MediaCollection,
    val previewPosters: List<MediaItem>
)

data class CollectionsUiState(
    val grouped: Map<MediaType, List<CollectionRowModel>> = emptyMap()
)

class CollectionsViewModel(private val repository: MediaRepository) : ViewModel() {

    val uiState: StateFlow<CollectionsUiState> = combine(
        repository.observeCollections(),
        repository.observeAllMedia()
    ) { collections, allMedia ->
        val byId = allMedia.associateBy { it.id }
        val grouped = collections
            .map { col ->
                CollectionRowModel(
                    collection = col,
                    previewPosters = col.mediaIds.mapNotNull { byId[it] }.take(3)
                )
            }
            .groupBy { it.collection.category }
        CollectionsUiState(grouped = grouped)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CollectionsUiState()
    )

    fun createCollection(title: String, category: MediaType) {
        viewModelScope.launch {
            repository.createCollection(title = title, category = category)
        }
    }

    class Factory(private val repository: MediaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CollectionsViewModel(repository) as T
        }
    }
}
