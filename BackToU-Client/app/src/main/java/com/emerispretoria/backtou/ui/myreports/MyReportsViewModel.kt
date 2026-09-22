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
/*line 12 - 23 adapted from android.developer, 2026:*/
class MyReportsViewModel(
    private val itemRepository: ItemRepository
) : ViewModel() {
    companion object { private const val TAG = "MyReportsViewModel"} //android.developer, 2026
    private val _myReportsState = MutableLiveData<Resource<List<ItemDto>>>()
    val myReportsState: LiveData<Resource<List<ItemDto>>> = _myReportsState

    /*Loads reports created by the currently Logged-in user*/
    fun loadMyReports() {
        Log.d(TAG,"Loading reports for logged-in-user")
        _myReportsState.value = Resource.Loading
        viewModelScope.launch {
            _myReportsState.value = itemRepository.getMyReports()
            Log.d(TAG,"My Reports request completed") //android.developer, 2026
        }
    }
    override fun onCleared() {
        super.onCleared()
        Log.d(TAG,"MyReportsViewModel cleared") //android.developer, 2026
    }
}
    /*Reference List
Android.developer, 2026. ViewModel overview- https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 17 September 2026]
Android.developer, 2026. Extend LiveData - https://developer.android.com/topic/libraries/architecture/livedata [Accessed 17 September 2026]
Android.developer, 2026. Kotlin coroutines on Android - https://developer.android.com/kotlin/coroutines [Accessed 17 September 2026]
Android.developer, 2026. Log. [online] Available at: https://developer.android.com/reference/android/util/Log [Accessed 22 September 2026]
* */
