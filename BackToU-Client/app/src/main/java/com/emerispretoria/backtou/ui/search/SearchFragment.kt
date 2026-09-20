package com.emerispretoria.backtou.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.databinding.FragmentSearchBinding

class SearchFragment: Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    //Current Lost/Found filter. Null means show all item types
    private var selectedType: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Show all Lost and Found items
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

        // Reset all search and filter values
        binding.btnClearFilters.setOnClickListener {
            clearFilters()
        }

        // We will connect this to the API next
        binding.btnApplyFilters.setOnClickListener {
            applyFilters()
        }
    }
/*Applies the selected filters
* The API call will be added when the SearchViewModel is connected*/
    private fun applyFilters() {
       val keyword = binding.etSearch.text?.toString()?.trim().orEmpty()

    }
    private fun clearFilters() {
        binding.etSearch.text?.clear()

        selectedType = null
        updateStatusSelection()

        binding.btnCategoryFilter.text = "Category\nAll categories"
        binding.btnLocationFilter.text = "Location / Building\nAll locations"
        binding.btnDateFilter.text = "Date\nAnytime"
        binding.btnSortFilter.text = "Sort By \nAll"
    }

    /*Updates the appearance of the ALL, lost and found buttons*/
    private fun updateStatusSelection() {
        val blue = android.graphics.Color.parseColor("#2964D0")
        val white = android.graphics.Color.WHITE
        val black = android.graphics.Color.BLACK


        // Reset all buttons
        binding.tvStatusAll.setBackgroundColor(white)
        binding.tvStatusLost.setBackgroundColor(white)
        binding.tvStatusFound.setBackgroundColor(white)

        binding.tvStatusAll.setTextColor(black)
        binding.tvStatusLost.setTextColor(black)
        binding.tvStatusFound.setTextColor(black)

        // Highlight the selected filter
        when (selectedType) {

            null -> {
                binding.tvStatusAll.setBackgroundColor(blue)
                binding.tvStatusAll.setTextColor(white)
            }

            "LOST" -> {
                binding.tvStatusLost.setBackgroundColor(blue)
                binding.tvStatusLost.setTextColor(white)
            }

            "FOUND" -> {
                binding.tvStatusFound.setBackgroundColor(blue)
                binding.tvStatusFound.setTextColor(white)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
