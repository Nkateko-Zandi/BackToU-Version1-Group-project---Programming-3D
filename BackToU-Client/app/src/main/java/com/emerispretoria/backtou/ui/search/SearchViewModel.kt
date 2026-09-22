package com.emerispretoria.backtou.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.CampusDto
import com.emerispretoria.backtou.data.remote.dto.CategoryDto
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

/* Member 3 - Handles searching and filtering lost and found items
* Line 16 - 91 adapted from android.developer, 2026*/
class SearchViewModel(
    private val itemRepository: ItemRepository
) : ViewModel() {

    // Stores the results returned by the Search API
    private val _searchState =
        MutableLiveData<Resource<List<ItemDto>>>()

    val searchState: LiveData<Resource<List<ItemDto>>> =
        _searchState

    // Stores the categories returned by the API
    private val _categoriesState =
        MutableLiveData<Resource<List<CategoryDto>>>()

    val categoriesState: LiveData<Resource<List<CategoryDto>>> =
        _categoriesState

    // Stores the campuses returned by the API
    private val _campusesState =
        MutableLiveData<Resource<List<CampusDto>>>()

    val campusesState: LiveData<Resource<List<CampusDto>>> =
        _campusesState

    /*
     * Searches for items using the selected filters.
     * Null values mean that a filter has not been selected.
     adapted from android.developer, 2026*/
    fun searchItems(
        keyword: String? = null,
        categoryId: Int? = null,
        campusId: Int? = null,
        type: String? = null,
        date: String? = null
    ) {

        _searchState.value = Resource.Loading

        viewModelScope.launch {

            _searchState.value =
                itemRepository.searchItems(
                    keyword = keyword,
                    categoryId = categoryId,
                    campusId = campusId,
                    type = type,
                    date = date
                )
        }
    }

    // Loads the available item categories from the API -adapted from android.developer, 2026
    fun loadCategories() {

        _categoriesState.value = Resource.Loading

        viewModelScope.launch {

            _categoriesState.value =
                itemRepository.getCategories()
        }
    }

    // Loads the available campuses from the API - adapted from android.developer, 2026
    fun loadCampuses() {

        _campusesState.value = Resource.Loading

        viewModelScope.launch {

            _campusesState.value =
                itemRepository.getCampuses()
        }
    }
}
/*Reference List
Android.developer, 2026. ViewModel overview- https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 21 September 2026]
Android.developer, 2026. Extend LiveData - https://developer.android.com/topic/libraries/architecture/livedata [Accessed 21 September 2026]
Android.developer, 2026. Kotlin coroutines on Android - https://developer.android.com/kotlin/coroutines [Accessed 21 September 2026]
* */