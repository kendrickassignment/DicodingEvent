package com.kendrick.dicodingevent.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.kendrick.dicodingevent.data.UiState
import com.kendrick.dicodingevent.data.isLoadingOrSuccess
import com.kendrick.dicodingevent.data.local.entity.FavoriteEvent
import com.kendrick.dicodingevent.data.repository.EventRepository
import com.kendrick.dicodingevent.data.response.DetailEvent
import com.kendrick.dicodingevent.util.fetch
import kotlinx.coroutines.launch

class DetailViewModel(private val repository: EventRepository) : ViewModel() {

    private val _event = MutableLiveData<UiState<DetailEvent>>()
    val event: LiveData<UiState<DetailEvent>> = _event

    private val eventId = MutableLiveData<Int>()

    /** Live favorite status of the shown event, backed by Room. */
    val isFavorite: LiveData<Boolean> = eventId.switchMap { id ->
        repository.getFavoriteEventById(id).map { it != null }
    }

    fun load(id: Int, force: Boolean = false) {
        if (eventId.value != id) eventId.value = id
        if (!force && _event.value.isLoadingOrSuccess()) return
        fetch(_event) { repository.getEventDetail(id) }
    }

    fun toggleFavorite(event: DetailEvent) {
        viewModelScope.launch {
            if (isFavorite.value == true) {
                repository.removeFavorite(event.id)
            } else {
                repository.addFavorite(
                    FavoriteEvent(
                        id = event.id,
                        name = event.name,
                        mediaCover = event.mediaCover.ifBlank { event.imageLogo }
                    )
                )
            }
        }
    }
}
