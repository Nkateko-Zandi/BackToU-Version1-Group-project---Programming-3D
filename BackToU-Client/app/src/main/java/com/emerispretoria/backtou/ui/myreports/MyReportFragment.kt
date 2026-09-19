package com.emerispretoria.backtou.ui.myreports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
//import androidx.browser.R
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.emerispretoria.backtou.data.local.entity.ItemEntity
import com.emerispretoria.backtou.databinding.FragmentMyReportsBinding
import com.google.android.gms.common.api.Status
import com.emerispretoria.backtou.R


class MyReportFragment : Fragment() {
    private var _binding: FragmentMyReportsBinding? = null
    private val binding get() = _binding!!

    private lateinit var reportsAdapter: MyReportsAdapter

    // Temporary data used while the REST API connection is being completed.
    // This will later be replaced with reports belonging to the logged-in user
    private val sampleReports = listOf(
        ItemEntity(
            id = 1,
            type = "FOUND",
            name = "iPhone 13",
            description = "Black iPhone found in the library.",
            categoryId = 1,
            locationId = 1,
            dateReported = "2h ago",
            timeReported = null,
            status = "ACTIVE",
            createdBy = 1,
            safeCollectionLocation = "Library",
            createdAt = "",
            updatedAt = ""
        ),
        ItemEntity(
            id = 2,
            type = "LOST",
            name = "Car Keys",
            description = "Car keys lost near the parking lot.",
            categoryId = 2,
            locationId = 2,
            dateReported = "1h ago",
            timeReported = null,
            status = "ACTIVE",
            createdBy = 1,
            safeCollectionLocation = "Parking Lot",
            createdAt = "",
            updatedAt = ""
        ),
        ItemEntity(
            id = 3,
            type = "FOUND",
            name = "Student Card",
            description = "Student card found near the library.",
            categoryId = 3,
            locationId = 1,
            dateReported = "Yesterday",
            timeReported = null,
            status = "CLAIMED",
            createdBy = 1,
            safeCollectionLocation = "Library",
            createdAt = "",
            updatedAt = ""
        ),

        ItemEntity(
            id = 4,
            type = "LOST",
            name = "Backpack",
            description = "Black backpack lost on campus.",
            categoryId = 4,
            locationId = 3,
            dateReported = "2 days ago",
            timeReported = null,
            status = "RESOLVED",
            createdBy = 1,
            safeCollectionLocation = "Student Centre",
            createdAt = "",
            updatedAt = ""
        )
    )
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

        setupRecyclerView()
        setupStatusFilters()
        setupBackButton()

        // Active reports are displayed when the page first opens.
        filterReports("ACTIVE")
    }
    /**
     * Filters the reports according to the status selected by the user.
     */
    private fun filterReports(status: String) {
        val filteredReports = sampleReports.filter {
            it.status.equals(status, ignoreCase = true)
        }

        reportsAdapter.submitList(filteredReports)

        updateSelectedFilter(status)
    }
    /**
     * Updates the status tabs so the currently selected filter is highlighted.
     */
    private fun updateSelectedFilter(selectedStatus: String) {
        val selectedColour = ContextCompat.getColor(requireContext(),R.color.my_reports_blue)

        val defaultColour = ContextCompat.getColor(requireContext(), R.color.my_reports_filter_background)

        val white =
            ContextCompat.getColor(requireContext(), android.R.color.white)
        val black =
            ContextCompat.getColor(requireContext(), android.R.color.black)

        val filters = mapOf(
            "ACTIVE" to binding.tvActive,
            "CLAIMED" to binding.tvClaimed,
            "RETURNED" to binding.tvReturned,
            "RESOLVED" to binding.tvResolved
        )

        filters.forEach { (status, textView) ->

            if (status == selectedStatus) {
                textView.setBackgroundColor(selectedColour)
                textView.setTextColor(white)
            } else {
                textView.setBackgroundColor(defaultColour)
                textView.setTextColor(black)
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
        binding.tvActive.setOnClickListener { filterReports("CLAIMED") }
        binding.tvActive.setOnClickListener { filterReports("RETURNED") }
        binding.tvActive.setOnClickListener { filterReports("RESOLVED") }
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
        /* Report details navigation will be added after the my reports
        * list and filtering functionality is complete*/
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Fragment views can be destroyed while the Fragment still exists,
        // so the binding reference must be cleared to avoid memory leaks.
        _binding = null
    }
}