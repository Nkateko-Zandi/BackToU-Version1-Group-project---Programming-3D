package com.emerispretoria.backtou.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.remote.dto.CampusDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.databinding.FragmentSearchBinding
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
import com.emerispretoria.backtou.data.remote.dto.CategoryDto
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import androidx.core.content.ContextCompat

/**
 * Member 3 - Allows users to browse, search and filter
 * lost and found items - line 26 - 548 adapted from android.developer, 2026  .
 */
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    // Displays the items returned by the Search API
    private lateinit var searchAdapter: SearchAdapter

    // Handles Search API requests and results
    private lateinit var viewModel: SearchViewModel

    // Null means both Lost and Found items are included
    private var selectedType: String? = null
    // Categories returned by the API
    private var categories: List<CategoryDto> = emptyList()
    // Null means all categories
    private var selectedCategoryId: Int? = null

    private var campuses: List<CampusDto> = emptyList()
    private var selectedCampusId: Int? = null
    private var selectedDate: String? = null
    //Controls how the search results are sorted
    private var selectedSort: String ="ALL"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentSearchBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        setupRecyclerView()
        setupClickListeners()

        observeSearchResults()
        observeCategories()
        observeCampuses()

        //Load filter data from the API
        viewModel.loadCategories()
        viewModel.loadCampuses()

        // Ensures "All" is selected when the screen first opens
        updateStatusSelection()
    }

    private fun observeCampuses() {
        viewModel.campusesState.observe(viewLifecycleOwner) {result ->
            when( result){
                is Resource.Loading -> {
                    //No seperate loader needed
                }
                is Resource.Success -> {
                    campuses = result.data
                }
                is Resource.Error -> {
                    Snackbar.make(binding.root, result.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * Connects the Search screen to ItemRepository. adapted from android.developer, 2026
     */
    private fun setupViewModel() {

        val app =
            requireActivity().application as BackToUApplication

        val repository = ItemRepository(
            app.apiService,
            app.database.itemDao(),
            app.sessionManager,
            app
        )

        viewModel = ViewModelProvider(
            this,
            ViewModelFactory {
                SearchViewModel(repository)
            }
        )[SearchViewModel::class.java]
    }

    /**
     * Sets up the RecyclerView used to display search results. adapted from android.developer, 2026
     */
    private fun setupRecyclerView() {

        searchAdapter = SearchAdapter { item ->

            // Open Item Details using the selected item's API ID
            val bundle = Bundle().apply {
                putInt("itemId", item.id)
            }

            findNavController().navigate(
                R.id.itemDetailsFragment,
                bundle
            )
        }

        binding.rvSearchResults.apply {
            layoutManager =
                LinearLayoutManager(requireContext())

            adapter = searchAdapter
        }
    }

    /**
     * Sets up the buttons and filter controls. adapted from android.developer, 2026
     */
    private fun setupClickListeners() {

        // Return to the previous screen
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Show both Lost and Found items
        binding.tvStatusAll.setOnClickListener {
            selectedType = null
            updateStatusSelection()
        }

        // Show Lost items only
        binding.tvStatusLost.setOnClickListener {
            selectedType = "LOST"
            updateStatusSelection()
        }

        // Show Found items only
        binding.tvStatusFound.setOnClickListener {
            selectedType = "FOUND"
            updateStatusSelection()
        }
        // Category filter
        binding.btnCategoryFilter.setOnClickListener {
            showCategoryDialog()
        }

        // Campus filter
        binding.btnLocationFilter.setOnClickListener {
            showCampusDialog()
        }
        //Date
        binding.btnDateFilter.setOnClickListener {
            showDatePicker()
        }
        binding.btnSortFilter.setOnClickListener {
            showSortDialog()
        }
        // Apply the current search criteria
        binding.btnApplyFilters.setOnClickListener {
            applyFilters()
        }

        // Reset the Search screen
        binding.btnClearFilters.setOnClickListener {
            clearFilters()
        }
    }
/*Adapted from android.developer, 2026*/
    private fun showSortDialog() {
        val options = arrayOf(
            "All","Newest first","Oldest first","Name A-Z"
        )
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Sort By")
            .setItems(options) { _, position ->
                when(position) {
                    0 -> {
                        selectedSort = "ALL"
                        binding.btnSortFilter.text =
                            "Sort By\nAll"
                    }

                    1 -> {
                        selectedSort = "NEWEST"
                        binding.btnSortFilter.text =
                            "Sort By\nNewest first"
                    }

                    2 -> {
                        selectedSort = "OLDEST"
                        binding.btnSortFilter.text =
                            "Sort By\nOldest first"
                    }

                    3 -> {
                        selectedSort = "NAME"
                        binding.btnSortFilter.text =
                            "Sort By\nName A-Z"
                    }
                }
            }.show()
    }
    /*Sorts items - adapted from android.developer, 2026*/
    private fun sortItems(
        items: List<ItemDto>
    ): List<ItemDto> {
        return when (selectedSort){
            "NEWEST" -> {
                items.sortedByDescending { it.dateReported }
            }
            "OLDEST" -> {
                items.sortedBy { it.dateReported }
            }
            "NAME" -> {
                items.sortedBy { it.name.lowercase() }
            }
            else -> items
        }
    }
//    adapted from android.developer, 2026
    private fun showDatePicker() {
        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val month = calendar.get(java.util.Calendar.MONTH)
        val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)

        android.app.DatePickerDialog(
            requireContext(),{_,selectedYear, selectedMonth, selectedDay ->
                // API-friendly format: yyyy-MM-dd
                selectedDate = String.format(
                    java.util.Locale.US,
                    "%04d-%02d-%02d",
                    selectedYear,
                    selectedMonth + 1,
                    selectedDay
                )
                binding.btnDateFilter.text = "Date\n$selectedDate"
            },
            year,month,day
        ).show()
    }
//adapted from android.developer, 2026
    private fun showCampusDialog() {
        if (campuses.isEmpty()) {
            Snackbar.make(
                binding.root,
                "Campuses are not available yet.",
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        val options = mutableListOf("All campuses")

        options.addAll(
            campuses.map { "${it.name} - ${it.city}" }
        )

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Campus")
            .setItems(options.toTypedArray()) { _, position ->

                if (position == 0) {
                    selectedCampusId = null

                    binding.btnLocationFilter.text =
                        "Campus\nAll campuses"
                } else {
                    val selectedCampus = campuses[position - 1]

                    selectedCampusId = selectedCampus.id

                    binding.btnLocationFilter.text =
                        "Campus\n${selectedCampus.name}"
                }
            }
            .show()
    }
//adapted from android.developer, 2026. Shows a list of categories
    private fun showCategoryDialog() {

        if (categories.isEmpty()) {
            Snackbar.make(
                binding.root,
                "Categories are not available yet.",
                Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        val options = mutableListOf("All categories")

        options.addAll(
            categories.map { it.name }
        )

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Select Category")
            .setItems(options.toTypedArray()) { _, position ->

                if (position == 0) {

                    selectedCategoryId = null

                    binding.btnCategoryFilter.text =
                        "Category\nAll categories"

                } else {

                    val selectedCategory =
                        categories[position - 1]

                    selectedCategoryId =
                        selectedCategory.id

                    binding.btnCategoryFilter.text =
                        "Category\n${selectedCategory.name}"
                }
            }
            .show()
    }
    /**
     * Sends the current search criteria to the ViewModel. adapted from android.developer, 2026
     */
    private fun applyFilters() {

        val keyword = binding.etSearch.text
            ?.toString()
            ?.trim()
            .orEmpty()

        /*
         * An empty keyword is valid.
         * This allows users to browse using filters only.
         */
        viewModel.searchItems(
            keyword = keyword.ifBlank { null },
            categoryId = selectedCategoryId,
            campusId = selectedCampusId,
            type = selectedType,
            date = selectedDate
        )
    }

    /**
     * Observes results returned by the Search API. adapted from android.developer, 2026
     */
    private fun observeSearchResults() {

        viewModel.searchState.observe(
            viewLifecycleOwner
        ) { result ->

            when (result) {

                is Resource.Loading -> {

                    binding.progressSearch.visibility =
                        View.VISIBLE

                    binding.tvNoResults.visibility =
                        View.GONE
                }

                is Resource.Success -> {
                    binding.progressSearch.visibility = View.GONE

                    // Sort the results using the selected option
                    val items = sortItems(result.data)

                    searchAdapter.submitList(items)

                    binding.tvNoResults.visibility =
                        if (items.isEmpty()) View.VISIBLE else View.GONE

                }

                is Resource.Error -> {

                    binding.progressSearch.visibility =
                        View.GONE

                    binding.tvNoResults.visibility =
                        View.GONE

                    Snackbar.make(
                        binding.root,
                        result.message,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    /**
     * Changes the appearance of All, Lost and Found
     * depending on the currently selected type.
    adapted from android.developer, 2026*/
    private fun updateStatusSelection() {

        val context = requireContext()

        val selectedBackground = ContextCompat.getColor(context, R.color.backtou_primary)
        val selectedText = ContextCompat.getColor(context, R.color.backtou_on_primary)

        val unselectedBackground = ContextCompat.getColor(context, R.color.backtou_surface)
        val unselectedText = ContextCompat.getColor(context, R.color.backtou_on_surface)

        // Reset all three options
        binding.tvStatusAll.setBackgroundColor(unselectedBackground)
        binding.tvStatusLost.setBackgroundColor(unselectedBackground)
        binding.tvStatusFound.setBackgroundColor(unselectedBackground)

        binding.tvStatusAll.setTextColor(unselectedText)
        binding.tvStatusLost.setTextColor(unselectedText)
        binding.tvStatusFound.setTextColor(unselectedText)

        // Highlight the selected option
        when (selectedType) {

            null -> {
                binding.tvStatusAll.setBackgroundColor(selectedBackground)
                binding.tvStatusAll.setTextColor(selectedText)
            }

            "LOST" -> {
                binding.tvStatusLost.setBackgroundColor(selectedBackground)
                binding.tvStatusLost.setTextColor(selectedText)
            }

            "FOUND" -> {
                binding.tvStatusFound.setBackgroundColor(selectedBackground)
                binding.tvStatusFound.setTextColor(selectedText)
            }
        }
    }
    private fun observeCategories() {

        viewModel.categoriesState.observe(viewLifecycleOwner) { result ->

            when (result) {

                is Resource.Loading -> {
                    // No separate loader needed for the category filter
                }

                is Resource.Success -> {
                    categories = result.data
                }

                is Resource.Error -> {
                    Snackbar.make(
                        binding.root,
                        result.message,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    /**
     * Resets all Search filters to their default values.
    adapted from android.developer, 2026*/
    private fun clearFilters() {

        // Clear keyword
        binding.etSearch.text?.clear()

        // Reset Lost/Found selection
        selectedType = null
        updateStatusSelection()

        // Reset selected filter values
        selectedCategoryId = null
        selectedCampusId = null
        selectedDate = null
        selectedSort = "ALL"

        // Reset filter labels
        binding.btnCategoryFilter.text =
            "Category\nAll categories"

        binding.btnLocationFilter.text =
            "Campus\nAll campuses"

        binding.btnDateFilter.text =
            "Date\nAnytime"

        binding.btnSortFilter.text =
            "Sort By\nAll"

        // Remove previous search results
        searchAdapter.submitList(emptyList())

        binding.tvNoResults.visibility =
            View.GONE

        binding.progressSearch.visibility =
            View.GONE
    }

    /**
     * Clears View Binding when the Fragment view is destroyed.
    adapted from android.developer, 2026*/
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
/* Reference List
Android.developer, 2026. Fragments. [online] Available at: https://developer.android.com/guide/fragments [Accessed 18 September 2026]
Android.developer, 2026. ViewModel overview. [online] Available at: https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 17 September 2026]
Android.developer, 2026. Create dynamic lists with RecyclerView. [online] Available at: https://developer.android.com/develop/ui/views/layout/recyclerview [Accessed 18 September 2026]
Android.developer, 2026. View binding. [online] Available at: https://developer.android.com/topic/libraries/view-binding [Accessed 16 September 2026]
Android.developer, 2026. Navigation. [online] Available at: https://developer.android.com/guide/navigation [Accessed 18 September 2026]
Android.developer, 2026. DatePickerDialog. [online] Available at: https://developer.android.com/reference/android/app/DatePickerDialog [Accessed 17 September 2026]

* */