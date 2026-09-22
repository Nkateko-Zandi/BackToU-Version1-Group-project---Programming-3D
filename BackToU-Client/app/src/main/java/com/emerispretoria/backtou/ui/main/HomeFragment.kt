package com.emerispretoria.backtou.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.databinding.FragmentHomeBinding
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.material.snackbar.Snackbar
import androidx.lifecycle.lifecycleScope
import com.emerispretoria.backtou.data.remote.dto.toAbsoluteImageUrl
import kotlinx.coroutines.launch
/*line 27 - 231 adapted from android.developer, 2026:*/
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HomeViewModel

    //Stores the recent items displayed on the dashboard -  adapted from android developer, 2026:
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
        // Uses the shared application dependencies to create the repository - adapted from android developer, 2026:
        val app = requireActivity().application as BackToUApplication

        loadGreeting(app)

        val repo = ItemRepository(
            app.apiService,
            app.database.itemDao(),
            app.sessionManager,
            app
        )

        // Initialises the ViewModel used to load recent dashboard items -  adapted from android developer, 2026:
        viewModel = ViewModelProvider(
            this,
            ViewModelFactory { HomeViewModel(repo) }
        )[HomeViewModel::class.java]

        setupClickListeners()
        observeRecentItems()

        // Loads the latest items displayed on the dashboard -  adapted from android developer, 2026:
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

    private fun loadGreeting(app: BackToUApplication) {
        val userId = app.sessionManager.getUserId() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val user = app.database.userDao().getUserOnce(userId)
            val firstName = user?.fullName?.trim()?.split(" ")?.firstOrNull()
            binding.tvGreeting.text = if (!firstName.isNullOrBlank()) "Hello $firstName" else "Hello"
        }
    }

    //Observes the recent items returned by the Home ViewModel -  adapted from android developer, 2026:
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
        bindRecentItemCard(
            index = 0,
            card = binding.cardRecentItemOne,
            image = binding.imgRecentItemOne,
            name = binding.tvRecentItemOneName,
            location = binding.tvRecentItemOneLocation,
            info = binding.tvRecentItemOneInfo
        )
        bindRecentItemCard(
            index = 1,
            card = binding.cardRecentItemTwo,
            image = binding.imgRecentItemTwo,
            name = binding.tvRecentItemTwoName,
            location = binding.tvRecentItemTwoLocation,
            info = binding.tvRecentItemTwoInfo
        )
    }

    private fun bindRecentItemCard(
        index: Int,
        card: View,
        image: ImageView,
        name: TextView,
        location: TextView,
        info: TextView
    ) {
        val item = recentItems.getOrNull(index)
        if (item == null) {
            card.visibility = View.GONE
            return
        }

        card.visibility = View.VISIBLE
        name.text = item.name
        location.text = item.locationName ?: item.safeCollectionLocation ?: "Location not available"

        val typeLabel = if (item.type.equals("FOUND", ignoreCase = true)) "Found" else "Lost"
        info.text = "${timeAgo(item.dateReported)} - $typeLabel"

        val imageUrl = item.images?.firstOrNull()?.toAbsoluteImageUrl()
        if (imageUrl != null) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(image)
        } else {
            image.setImageResource(R.mipmap.ic_launcher)
        }
    }

    // Falls back to the raw string if the date can't be parsed, rather than crashing again.  adapted from android developer, 2026:
    private fun timeAgo(isoDate: String): String {
        return try {
            val reportedAt = java.time.OffsetDateTime.parse(isoDate)
            val minutes = java.time.Duration.between(reportedAt, java.time.OffsetDateTime.now()).toMinutes()
            when {
                minutes < 60 -> "${minutes}m ago"
                minutes < 1440 -> "${minutes / 60}h ago"
                else -> "${minutes / 1440}d ago"
            }
        } catch (e: Exception) {
            isoDate
        }
    }

    //Opens the details screen for the selected dashboard item - adapted from android developer, 2026:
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
/* Reference List
Android.developer, 2026. Fragments. [online] Available at: https://developer.android.com/guide/fragments [Accessed 18 September 2026]
Android.developer, 2026. ViewModel overview. [online] Available at: https://developer.android.com/topic/libraries/architecture/viewmodel [Accessed 17 September 2026]
Android.developer, 2026. Create dynamic lists with RecyclerView. [online] Available at: https://developer.android.com/develop/ui/views/layout/recyclerview [Accessed 18 September 2026]
Android.developer, 2026. View binding. [online] Available at: https://developer.android.com/topic/libraries/view-binding [Accessed 16 September 2026]
Android.developer, 2026. Navigation. [online] Available at: https://developer.android.com/guide/navigation [Accessed 18 September 2026]
* */