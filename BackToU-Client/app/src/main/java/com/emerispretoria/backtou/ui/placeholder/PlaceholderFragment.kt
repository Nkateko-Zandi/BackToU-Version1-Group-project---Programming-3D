package com.emerispretoria.backtou.ui.placeholder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.emerispretoria.backtou.databinding.FragmentPlaceholderBinding

/**
 * Stand-in destination for the four bottom-navigation tabs owned by
 * Member 2 (Report) and Member 3 (Home, Search, Chat). Its only job is to
 * keep the bottom navigation - and therefore the whole app - running on a
 * device while those screens are being built; each member replaces their
 * destination's fragment class in `res/navigation/nav_graph.xml` once
 * their screen is ready, no other file needs to change.
 */
class PlaceholderFragment : Fragment() {

    private var _binding: FragmentPlaceholderBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaceholderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val title = arguments?.getString(ARG_TITLE).orEmpty()
        val description = arguments?.getString(ARG_DESCRIPTION).orEmpty()
        binding.textPlaceholderTitle.text = title
        binding.textPlaceholderDescription.text = description
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_TITLE = "screenTitle"
        private const val ARG_DESCRIPTION = "screenDescription"
    }
}