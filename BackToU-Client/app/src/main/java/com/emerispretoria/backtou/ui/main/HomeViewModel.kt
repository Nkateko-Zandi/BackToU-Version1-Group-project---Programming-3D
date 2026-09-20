package com.emerispretoria.backtou.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

class HomeViewModel (
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val _recentItemsState = MutableLiveData<Resource<List<ItemDto>>>()

    val recentItemsState: LiveData<Resource<List<ItemDto>>> = _recentItemsState

    //Loads the most recent items for the dashboard
    fun loadRecentItems() {
        _recentItemsState.value = Resource.Loading
        viewModelScope.launch { _recentItemsState.value = itemRepository.geteRecentItems() }
    }
}