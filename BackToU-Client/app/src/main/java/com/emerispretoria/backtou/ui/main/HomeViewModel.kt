package com.emerispretoria.backtou.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch
/*line 12 - 23 adapted from android.developer, 2026:*/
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
/*Reference List
Android.developer, 2026. ViewModel overview- https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 17 September 2026]
Android.developer, 2026. Extend LiveData - https://developer.android.com/topic/libraries/architecture/livedata [Accessed 17 September 2026]
Android.developer, 2026. Kotlin coroutines on Android - https://developer.android.com/kotlin/coroutines [Accessed 17 September 2026]
* */