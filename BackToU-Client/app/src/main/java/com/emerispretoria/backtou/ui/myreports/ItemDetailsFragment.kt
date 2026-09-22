package com.emerispretoria.backtou.ui.myreports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.remote.dto.toAbsoluteImageUrl
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.databinding.FragmentItemDetailsBinding
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
/*Line 21 - 177 adapted from android.developer, 2026; GitHub, (s.a):*/
class ItemDetailsFragment : Fragment() {

    private var _binding: FragmentItemDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ItemDetailsViewModel

    // Stores the ID of the item selected by the user - adapted from android.developer, 2026; GitHub, (s.a):
    private var itemId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentItemDetailsBinding.inflate(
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

        // Gets the selected item's ID from the navigation arguments - adapted from android.developer, 2026; GitHub, (s.a):
        itemId = arguments?.getInt("itemId", -1) ?: -1

        // Uses the shared application dependencies to create the repository
        val app = requireActivity().application as BackToUApplication

        val repo = ItemRepository(
            app.apiService,
            app.database.itemDao(),
            app.sessionManager,
            app
        )

        // Initialises the ViewModel used to load the selected item's details - adapted from android.developer, 2026; GitHub, (s.a):
        viewModel = ViewModelProvider(
            this,
            ViewModelFactory { ItemDetailsViewModel(repo) }
        )[ItemDetailsViewModel::class.java]

        setupBackButton()
        observeItemDetails()

        // Loads the item only when a valid ID was received
        if (itemId != -1) {
            viewModel.loadItemDetails(itemId)
        } else {
            Snackbar.make(
                binding.root,
                "Unable to open item details.",
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    // Observes the selected item's details returned by the ViewModel - adapted from android.developer, 2026; GitHub, (s.a):
    private fun observeItemDetails() {

        viewModel.itemDetailsState.observe(viewLifecycleOwner) { result ->

            when (result) {

                // Shows the loading indicator while item details are retrieved
                is Resource.Loading -> {
                    binding.progressItemDetails.visibility = View.VISIBLE
                    binding.scrollItemDetails.visibility = View.INVISIBLE
                }

                // Displays the selected item when loading is successful
                is Resource.Success -> {
                    binding.progressItemDetails.visibility = View.GONE
                    binding.scrollItemDetails.visibility = View.VISIBLE

                    displayItemDetails(result.data)
                }

                // Displays an error message if the item cannot be loaded
                is Resource.Error -> {
                    binding.progressItemDetails.visibility = View.GONE
                    binding.scrollItemDetails.visibility = View.VISIBLE

                    Snackbar.make(
                        binding.root,
                        result.message,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Displays the selected item's information on the Details screen - adapted from android.developer, 2026; GitHub, (s.a):
    private fun displayItemDetails(item: ItemDto) {

        binding.tvItemName.text = item.name
        binding.tvDescription.text = item.description
        binding.tvDate.text = item.dateReported
        binding.tvStatus.text = formatStatus(item.status)

        // Changes the labels depending on whether the item was lost or found
        if (item.type.equals("FOUND", ignoreCase = true)) {
            binding.tvLocationLabel.text = "Found At"
            binding.tvDateLabel.text = "Date Found"
        } else {
            binding.tvLocationLabel.text = "Lost At"
            binding.tvDateLabel.text = "Date Lost"
        }

        binding.tvLocation.text =
            item.locationName ?: item.safeCollectionLocation ?: "Location not available"

        // Displays the first item image when one is available
        val imageUrl = item.images?.firstOrNull()?.toAbsoluteImageUrl()

        if (imageUrl != null) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(binding.imgItem)
        } else {
            binding.imgItem.setImageResource(R.mipmap.ic_launcher)
        }
    }

    // Converts API status values into readable text - adapted from android.developer, 2026; GitHub, (s.a):
    private fun formatStatus(status: String): String {
        return when (status.uppercase()) {
            "ACTIVE" -> "Active"
            "POTENTIAL_MATCH" -> "Potential Match"
            "CLAIMED" -> "Claimed"
            "RETURNED" -> "Returned"
            "RESOLVED" -> "Resolved"
            else -> status
        }
    }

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
GitHub, 2026. Glide - https://github.com/bumptech/glide [Accessed 20 September 2026]
* */