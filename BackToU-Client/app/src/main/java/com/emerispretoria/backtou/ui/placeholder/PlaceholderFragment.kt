package com.emerispretoria.backtou.ui.placeholder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.emerispretoria.backtou.databinding.FragmentPlaceholderBinding

/**
 * Stand-in destination for the four bottom-navigation
 * Class adopted from Android Developers (s.a.)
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
/**
 * Android Developers (s.a.) Navigate between destinations. Available at: https://developer.android.com/guide/navigation/navigate (Accessed: 19 September 2026).
 */