package com.emerispretoria.backtou.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.databinding.FragmentHomeBinding
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HomeViewModel

    //Stores the recent items displayed on the dashboard
    private var recentItems: List<ItemDto> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
        // Uses the shared application dependencies to create the repository
        val app = requireActivity().application as BackToUApplication

        val repo = ItemRepository(
            app.apiService,
            app.database.itemDao(),
            app.sessionManager
        )

        // Initialises the ViewModel used to load recent dashboard items
        viewModel = ViewModelProvider(
            this,
            ViewModelFactory { HomeViewModel(repo) }
        )[HomeViewModel::class.java]

        setupClickListeners()
        observeRecentItems()

        // Loads the latest items displayed on the dashboard
        viewModel.loadRecentItems()
    }

    private fun setupClickListeners() {

        // Open Search
        binding.cardSearch.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)
        }

        // Open Lost Item report
        binding.cardReportLost.setOnClickListener {
            findNavController().navigate(R.id.reportLostFragment)
        }

        // Open Found Item report
        binding.cardReportFound.setOnClickListener {
            findNavController().navigate(R.id.reportFoundFragment)
        }

        // Browse all categories
        binding.tvSeeAllCategories.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)
        }

        // Open My Reports
        binding.tvViewReports.setOnClickListener {
            findNavController().navigate(R.id.myReportsFragment)
        }
        // Opens the first recent item's Details screen
        binding.cardRecentItemOne.setOnClickListener {
            recentItems.getOrNull(0)?.let { item ->
                openItemDetails(item)
            }
        }
        //Opens the second recent item's Details screen
        binding.cardRecentItemTwo.setOnClickListener {
            recentItems.getOrNull(1)?.let { item ->
                openItemDetails(item)
            }
        }
    }
    //Observes the recent items returned by the Home ViewModel
    private fun observeRecentItems(){
        viewModel.recentItemsState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    //Recent items are currently being loaded
                }
                is Resource.Success -> {
                    //Stores the latest items returned by the API
                    recentItems = result.data

                    //Updated the dashboard with the real item information
                    displayRecentItems()
                }
                is Resource.Error -> {
                    Snackbar.make(binding.root, result.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayRecentItems() {
        TODO("Not yet implemented")
    }

    //Opens the details screen for the selected dashboard item
    private fun openItemDetails(item: ItemDto) {
        val itemId = item.id
        if (itemId != null) {
            val bundle = Bundle().apply {
                putInt("itemId", itemId)
            }
            findNavController().navigate(
                R.id.itemDetailsFragment,bundle
            )
        }else {
            Snackbar.make(binding.root, "Item details are not available yet", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}