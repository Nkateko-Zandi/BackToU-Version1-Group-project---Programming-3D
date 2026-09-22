package com.emerispretoria.backtou.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

//Class Adopted from Android Developers (s.a.)
class HomeViewModel (
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val _recentItemsState = MutableLiveData<Resource<List<ItemDto>>>()

    val recentItemsState: LiveData<Resource<List<ItemDto>>> = _recentItemsState

    //Loads the most recent items for the dashboard
    fun loadRecentItems() {
        _recentItemsState.value = Resource.Loading
        viewModelScope.launch { _recentItemsState.value = itemRepository.getRecentItems() }
    }
}
/**
 * Android Developers (s.a.) Navigate between destinations. Available at: https://developer.android.com/guide/navigation/navigate (Accessed: 19 September 2026). Android Developers (n.d.) Bottom navigation. Available at: https://developer.android.com/develop/ui/views/components/bottom-navigation-view (Accessed: 22 September 2026).
 */