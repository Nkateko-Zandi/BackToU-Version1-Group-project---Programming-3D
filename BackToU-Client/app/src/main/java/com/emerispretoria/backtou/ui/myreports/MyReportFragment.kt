package com.emerispretoria.backtou.ui.myreports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.emerispretoria.backtou.data.local.entity.ItemEntity
import com.emerispretoria.backtou.databinding.FragmentMyReportsBinding
import com.emerispretoria.backtou.R
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
/*line 21 - 222 adapted from android.developer, 2026:*/
class MyReportFragment : Fragment() {
    private var _binding: FragmentMyReportsBinding? = null
    private val binding get() = _binding!!

    private lateinit var reportsAdapter: MyReportsAdapter
    private lateinit var viewModel: MyReportsViewModel
    // REST API connection - reports belonging to the logged-in user - adapted from android.developer, 2026
    private var myReports: List<ItemEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyReportsBinding.inflate(inflater,container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //use the same repository setup as the reporting screens
        val app = requireActivity().application as BackToUApplication

        val repo = ItemRepository(
            app.apiService,
            app.database.itemDao(),
            app.sessionManager,
            app
        )
        //Initailise the ViewModel using the shared repository for loading the user's reports
        //adapted from android.developer, 2026
        viewModel = ViewModelProvider(
            this, ViewModelFactory{ MyReportsViewModel(repo)}
        )[MyReportsViewModel::class.java]

        setupRecyclerView()
        setupStatusFilters()
        setupBackButton()

        observeMyReports()

        viewModel.loadMyReports()
        // Active reports are displayed when the page first opens.
//        filterReports("ACTIVE")
    }

    private fun observeMyReports() {
        //Observes changes to the user's reports returned by ViewModel
        viewModel.myReportsState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressMyReports.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    binding.progressMyReports.visibility = View.GONE
                    //Converts the API report data ItemEntity objects
                    //that can displayed by the My Reports adapter
                    myReports = result.data.map { item ->
                        ItemEntity(
                            id = item.id,
                            type = item.type,
                            name = item.name,
                            description = item.description,
                            categoryId = item.categoryId,
                            locationId = item.locationId,
                            dateReported = item.dateReported,
                            timeReported =  item.timeReported,
                            status = item.status,
                            createdBy = item.createdBy,
                            safeCollectionLocation = item.safeCollectionLocation,
                            createdAt = "",
                            updatedAt = ""
                        )
                    }
                    //Updates the number shown for each status
                    updateReportCounts()

                    //Active reports are displayed by default after the data loads
                    filterReports("ACTIVE")
                }
                //Handles errors that occur while loading the reports
                is Resource.Error -> {
                    binding.progressMyReports.visibility = View.GONE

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
     * Filters the reports according to the status selected by the user.
    adapted from android.developer, 2026*/
    private fun filterReports(status: String) {
        val filteredReports = myReports.filter {
            it.status.equals(status, ignoreCase = true)
        }

        reportsAdapter.submitList(filteredReports)

        updateSelectedFilter(status)
    }
    private fun updateReportCounts(){
        val activeCount = myReports.count {
            it.status.equals("ACTIVE", ignoreCase = true)
        }
        val claimedCount = myReports.count {
            it.status.equals("CLAIMED", ignoreCase = true)
        }
        val returnedCount = myReports.count {
            it.status.equals("RETURNED", ignoreCase = true)
        }
        val resolvedCount = myReports.count {
            it.status.equals("RESOLVED", ignoreCase = true)
        }
        binding.tvActive.text = "$activeCount\nActive\nReports"
        binding.tvClaimed.text = "$claimedCount\nClaimed"
        binding.tvReturned.text = "$returnedCount\nReturned"
        binding.tvResolved.text = "$resolvedCount\nResolved"
    }
    /**
     * Updates the status tabs so the currently selected filter is highlighted.
    adapted from android.developer, 2026*/
    private fun updateSelectedFilter(selectedStatus: String) {
        val selectedColour = ContextCompat.getColor(requireContext(), R.color.backtou_primary)
        val defaultColour = ContextCompat.getColor(requireContext(), R.color.backtou_background)
        val selectedTextColour = ContextCompat.getColor(requireContext(), R.color.backtou_on_primary)
        val defaultTextColour = ContextCompat.getColor(requireContext(), R.color.backtou_on_surface)

        val filters = mapOf(
            "ACTIVE" to binding.tvActive,
            "CLAIMED" to binding.tvClaimed,
            "RETURNED" to binding.tvReturned,
            "RESOLVED" to binding.tvResolved
        )

        filters.forEach { (status, textView) ->
            if (status == selectedStatus) {
                textView.setBackgroundColor(selectedColour)
                textView.setTextColor(selectedTextColour)
            } else {
                textView.setBackgroundColor(defaultColour)
                textView.setTextColor(defaultTextColour)
            }
        }
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            requireActivity()
                .onBackPressedDispatcher
                .onBackPressed()
        }
    }

    private fun setupStatusFilters() {
        binding.tvActive.setOnClickListener { filterReports("ACTIVE") }
        binding.tvClaimed.setOnClickListener { filterReports("CLAIMED") }
        binding.tvReturned.setOnClickListener { filterReports("RETURNED") }
        binding.tvResolved.setOnClickListener { filterReports("RESOLVED") }
    }

    private fun setupRecyclerView() {
        reportsAdapter = MyReportsAdapter { item ->
            openReportDetails(item)
        }

        binding.recyclerMyReports.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reportsAdapter
        }
    }

    private fun openReportDetails(item: ItemEntity) {
        /* Opens the details screen for the selected report - adapted from android.developer, 2026*/
        val itemId = item.id
        //Only opens the details screen when the item has a server Id
        if(itemId != null){
            val bundle = Bundle().apply {
                putInt("itemId", itemId)
            }
            findNavController().navigate(
                R.id.itemDetailsFragment,
                bundle
            )
        }else {
            Snackbar.make(binding.root,"Item details are not available yet",
                Snackbar.LENGTH_SHORT).show()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        // Fragment views can be destroyed while the Fragment still exists,
        // so the binding reference must be cleared to avoid memory leaks.
        _binding = null
    }
}
/* Reference List
Android.developer, 2026. Fragments. [online] Available at: https://developer.android.com/guide/fragments [Accessed 18 September 2026]
Android.developer, 2026. ViewModel overview. [online] Available at: https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 17 September 2026]
Android.developer, 2026. Create dynamic lists with RecyclerView. [online] Available at: https://developer.android.com/develop/ui/views/layout/recyclerview [Accessed 18 September 2026]
Android.developer, 2026. View binding. [online] Available at: https://developer.android.com/topic/libraries/view-binding [Accessed 16 September 2026]
Android.developer, 2026. Navigation. [online] Available at: https://developer.android.com/guide/navigation [Accessed 18 September 2026]
* */