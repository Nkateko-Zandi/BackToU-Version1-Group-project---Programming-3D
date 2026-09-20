package com.emerispretoria.backtou.ui.myreports

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

class MyReportsViewModel(
    private val itemRepository: ItemRepository
) : ViewModel(){
    private val _myReportsState = MutableLiveData<Resource<List<ItemDto>>>()
    val myReportsState: LiveData<Resource<List<ItemDto>>> = _myReportsState

    /*Loads reports created by the currently Logged-in user*/
    fun loadMyReports(){
        _myReportsState.value = Resource.Loading
        viewModelScope.launch {
            _myReportsState.value = itemRepository.getMyReports()
        }
    }
}