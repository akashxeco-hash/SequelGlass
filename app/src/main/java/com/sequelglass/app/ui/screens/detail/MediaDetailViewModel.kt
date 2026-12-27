package com.sequelglass.app.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.TrackingStatus
import com.sequelglass.app.domain.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MediaDetailViewModel(
    private val mediaId: String,
    private val repository: MediaRepository
) : ViewModel() {

    val mediaItem: StateFlow<MediaItem?> = repository.observeMediaById(mediaId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun setTrackingStatus(status: TrackingStatus) {
        viewModelScope.launch {
            repository.updateTrackingStatus(mediaId, status)
        }
    }

    fun toggleEpisodeWatched(episodeId: String, watched: Boolean) {
        viewModelScope.launch {
            repository.toggleEpisodeWatched(episodeId, watched)
        }
    }

    fun toggleReleaseNotification(enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleReleaseNotification(mediaId, enabled)
        }
    }

    class Factory(
        private val mediaId: String,
        private val repository: MediaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MediaDetailViewModel(mediaId, repository) as T
        }
    }
}
