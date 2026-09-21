package com.emerispretoria.backtou.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.CategoryDto
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch
import com.emerispretoria.backtou.data.remote.dto.CampusDto

/*Member 3 - Handles searching and filtering lost and found items*/
class SearchViewModel (
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val _searchState = MutableLiveData<Resource<List<ItemDto>>>()

    val searchState: LiveData<Resource<List<ItemDto>>> = _searchState

    /*Searches for items using the selected filters
    * Null values mean that a filter has not been selected*/
    fun searchItems (
        keyword: String? = null,
        categoryId: Int? = null,
        campusId: Int? = null,
        type: String? = null,
        date: String? = null
    ) {
        _searchState.value = Resource.Loading

        viewModelScope.launch {
            _searchState.value = itemRepository.searchItems(
                keyword = keyword,
            categoryId = categoryId,
            campusId= campusId,
            type = type,
            date = date
            )
        }
    }
    private val _categoriesState =
        MutableLiveData<Resource<List<CategoryDto>>>()

    val categoriesState: LiveData<Resource<List<CategoryDto>>> =
        _categoriesState

    // Loads the available item categories from the API
    fun loadCategories() {
        _categoriesState.value = Resource.Loading

        viewModelScope.launch {
            _categoriesState.value =
                itemRepository.getCategories()
        }
    }
}