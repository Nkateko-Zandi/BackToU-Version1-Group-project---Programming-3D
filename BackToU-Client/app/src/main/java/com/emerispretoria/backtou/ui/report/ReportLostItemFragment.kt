package com.emerispretoria.backtou.ui.report

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.databinding.FragmentReportLostItemBinding
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar
import android.widget.ArrayAdapter
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ReportLostItemFragment : Fragment() {

    private var _binding: FragmentReportLostItemBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ItemViewModel
    private var selectedDate: String = ""
    private var categoryId: Int? = null
    private var categories: List<com.emerispretoria.backtou.data.remote.dto.CategoryDto> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReportLostItemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLogger.d(TAG, "ReportLostItemFragment onViewCreated")
        val app = requireActivity().application as BackToUApplication
        val repo = com.emerispretoria.backtou.data.repository.ItemRepository(app.apiService, app.database.itemDao(), app.sessionManager)
        viewModel = ViewModelProvider(this, ViewModelFactory { ItemViewModel(repo) })[ItemViewModel::class.java]

        binding.toolbarReportLost.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.editDate.setOnClickListener { showDatePicker() }
        binding.buttonNext.setOnClickListener { submit() }
        binding.buttonSwitchToFound.setOnClickListener { findNavController().navigate(R.id.reportFoundFragment) }
        observe()
        loadCategories()
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            selectedDate = String.format("%04d-%02d-%02d", y, m + 1, d)
            binding.editDate.setText(selectedDate)
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun loadCategories() {
        val app = requireActivity().application as BackToUApplication
        lifecycleScope.launch {
            try {
                val res = app.apiService.getCategories()
                if (res.isSuccessful && res.body() != null) {
                    categories = res.body()!!
                    // Seed Room so FK on items.categoryId passes offline
                    val entities = categories.map { com.emerispretoria.backtou.data.local.entity.CategoryEntity(it.id, it.name, it.iconKey) }
                    app.database.referenceDao().upsertCategories(entities)
                    val names = categories.map { it.name }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
                    binding.autoCategory.setAdapter(adapter)
                    binding.autoCategory.setOnItemClickListener { _, _, pos, _ -> categoryId = categories[pos].id }
                    AppLogger.d(TAG, "Categories loaded ${categories.size} and cached locally")
                }
            } catch (e: Exception) { AppLogger.w(TAG, "Categories load failed", e) }
        }
    }

    private fun submit() {
        val name = binding.editItemName.text?.toString().orEmpty()
        val desc = binding.editDescription.text?.toString().orEmpty()
        val catId = categoryId
        val date = selectedDate.ifBlank { binding.editDate.text?.toString().orEmpty() }
        AppLogger.d(TAG, "Submit lost: name=$name catId=$catId")
        viewModel.createLostItem(name, desc, catId, null, date)
    }

    private fun observe() {
        viewModel.createState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> { binding.buttonNext.isEnabled = false; binding.progressReport.visibility = View.VISIBLE }
                is Resource.Success -> {
                    binding.progressReport.visibility = View.GONE; binding.buttonNext.isEnabled = true
                    Snackbar.make(binding.root, if (res.fromCache) "Saved offline — will sync" else "Lost report created #${res.data.id}", Snackbar.LENGTH_LONG).show()
                    AppLogger.i(TAG, "Lost report success id=${res.data.id}")
                    viewModel.consumeCreateState()
                }
                is Resource.Error -> {
                    binding.progressReport.visibility = View.GONE; binding.buttonNext.isEnabled = true
                    Snackbar.make(binding.root, res.message, Snackbar.LENGTH_LONG).show()
                    AppLogger.w(TAG, "Lost report error: ${res.message}")
                    viewModel.consumeCreateState()
                }
                null -> Unit
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
    companion object { private const val TAG = "ReportLost" }
}
