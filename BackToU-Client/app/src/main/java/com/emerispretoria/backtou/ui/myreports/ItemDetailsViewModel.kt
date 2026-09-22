package com.emerispretoria.backtou.ui.myreports

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

/*line 13 - 28 adapted from android.developer, 2026:*/
class ItemDetailsViewModel (
    private val itemRepository: ItemRepository
): ViewModel() {
    companion object { private const val TAG = "ItemDetailsViewModel"} //android.developer, 2026
    private val _itemDetailsState = MutableLiveData<Resource<ItemDto>>()
    val itemDetailsState: LiveData<Resource<ItemDto>> = _itemDetailsState

    //Loads the selected item's details using its ID
    fun loadItemDetails(itemId: Int){
        Log.d(TAG, "Loading item details for itemId=$itemId") //android.developer, 2026
        _itemDetailsState.value = Resource.Loading
        viewModelScope.launch {
            _itemDetailsState.value = itemRepository.getItem(itemId)
            Log.d(TAG,"Item Details request completed for itemId=$itemId") //android.developer, 2026
        }
    }
    override fun onCleared() {
        super.onCleared()
        Log.d(TAG,"ItemsDetailsViewModel cleared") //android.developer, 2026
    }
}/*Reference List
Android.developer, 2026. ViewModel overview- https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 20 September 2026]
Android.developer, 2026. Extend LiveData - https://developer.android.com/topic/libraries/architecture/livedata [Accessed 20 September 2026]
Android.developer, 2026. Kotlin coroutines on Android - https://developer.android.com/kotlin/coroutines [Accessed 20 September 2026]
Android.developer, 2026. Log. [online] Available at: https://developer.android.com/reference/android/util/Log [Accessed 22 September 2026]
* */