package com.emerispretoria.backtou.ui.report

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.databinding.FragmentReportChooserBinding
import com.emerispretoria.backtou.util.AppLogger

class ReportChooserFragment : Fragment() {
    private var _binding: FragmentReportChooserBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReportChooserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLogger.d(TAG, "ReportChooser onViewCreated")
        binding.cardReportLost.setOnClickListener { findNavController().navigate(R.id.action_chooser_to_createReport) }
        binding.cardReportFound.setOnClickListener { findNavController().navigate(R.id.action_chooser_to_found) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
    companion object { private const val TAG = "ReportChooser" }
}
