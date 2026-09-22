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
import android.util.Log
/* Member 3 - Handles searching and filtering lost and found items
* Line 16 - 91 adapted from android.developer, 2026*/
class SearchViewModel(
    private val itemRepository: ItemRepository
) : ViewModel() {
    companion object{ private const val TAG = "SearchViewModel"} //android.developer, 2026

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
        Log.d(TAG,"Search started: keyword=$keyword,categoryId=$categoryId,"+
        "campusId=$campusId, type=$type, date=$date") //android.developer, 2026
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
            Log.d(TAG, "Search request completed") //android.developer, 2026
        }
    }
    // Loads the available item categories from the API -adapted from android.developer, 2026
    fun loadCategories() {
        Log.d(TAG,"Loading search categories")
        _categoriesState.value = Resource.Loading

        viewModelScope.launch {

            _categoriesState.value =
                itemRepository.getCategories()
            Log.d(TAG,"Category loading request completed") //android.developer, 2026
        }
    }
    // Loads the available campuses from the API - adapted from android.developer, 2026
    fun loadCampuses() {
        Log.d(TAG,"Loading search campuses") //android.developer, 2026
        _campusesState.value = Resource.Loading

        viewModelScope.launch {
            _campusesState.value =
                itemRepository.getCampuses()
            Log.d(TAG,"Campus loading request completed") //android.developer, 2026
        }
    }
}
/*Reference List
Android.developer, 2026. ViewModel overview. [online] Available at: https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 21 September 2026]
Android.developer, 2026. Extend LiveData. [online] Available at: https://developer.android.com/topic/libraries/architecture/livedata [Accessed 21 September 2026]
Android.developer, 2026. Kotlin coroutines on Android. [online] Available at: https://developer.android.com/kotlin/coroutines [Accessed 21 September 2026]
Android.developer, 2026. Log. [online] Available at: https://developer.android.com/reference/android/util/Log [Accessed 22 September 2026]
* */