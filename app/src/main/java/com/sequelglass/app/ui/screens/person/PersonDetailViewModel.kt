package com.sequelglass.app.ui.screens.person

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.PersonProfile
import com.sequelglass.app.domain.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PersonUiState(
    val person: PersonProfile? = null,
    val knownFor: List<MediaItem> = emptyList()
)

class PersonDetailViewModel(
    private val personId: String,
    private val repository: MediaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonUiState())
    val uiState: StateFlow<PersonUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val person = repository.getPersonById(personId)
            val knownFor = person?.let { repository.getMediaByIds(it.knownForMediaIds) }.orEmpty()
            _uiState.value = PersonUiState(person = person, knownFor = knownFor)
        }
    }

    class Factory(
        private val personId: String,
        private val repository: MediaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PersonDetailViewModel(personId, repository) as T
        }
    }
}
