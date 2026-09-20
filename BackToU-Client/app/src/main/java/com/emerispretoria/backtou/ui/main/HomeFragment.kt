package com.emerispretoria.backtou.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}