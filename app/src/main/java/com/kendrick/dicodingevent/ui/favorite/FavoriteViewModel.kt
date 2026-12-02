package com.kendrick.dicodingevent.ui.favorite

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.kendrick.dicodingevent.data.local.entity.FavoriteEvent
import com.kendrick.dicodingevent.data.repository.EventRepository

class FavoriteViewModel(repository: EventRepository) : ViewModel() {
    val favorites: LiveData<List<FavoriteEvent>> = repository.getFavoriteEvents()
}
