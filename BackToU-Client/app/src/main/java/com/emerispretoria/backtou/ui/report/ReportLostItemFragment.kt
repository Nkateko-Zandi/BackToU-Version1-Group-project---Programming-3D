package com.emerispretoria.backtou.ui.report

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.databinding.FragmentReportLostItemBinding
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.gms.location.LocationServices
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.util.Calendar
import java.util.Locale

class ReportLostItemFragment : Fragment() {

    private var _binding: FragmentReportLostItemBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ItemViewModel
    private var selectedDate: String = ""
    private var categoryId: Int? = null
    private var categories: List<com.emerispretoria.backtou.data.remote.dto.CategoryDto> = emptyList()
    private val photoUris = mutableListOf<String>()
    private var activeSlot = 0
    private var cameraUri: Uri? = null
    private var selectedLocation: GeoPoint? = null
    private var selectedLocationName: String? = null
    private var currentStep = 1
    private var locationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    private val pickGallery = registerForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let { onPhotoPicked(it.toString()) } }
    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) cameraUri?.let { onPhotoPicked(it.toString()) } }
    private var marker: Marker? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReportLostItemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLogger.d(TAG, "ReportLostItemFragment onViewCreated")
        Configuration.getInstance().userAgentValue = requireContext().packageName
        val app = requireActivity().application as BackToUApplication
        val repo = com.emerispretoria.backtou.data.repository.ItemRepository(app.apiService, app.database.itemDao(), app.sessionManager, app)
        viewModel = ViewModelProvider(this, ViewModelFactory { ItemViewModel(repo) })[ItemViewModel::class.java]

        binding.toolbarReportLost.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.editDate.setOnClickListener { showDatePicker() }
        binding.buttonNext.setOnClickListener { goToStep2() }
        binding.buttonStep2Next.setOnClickListener { goToStep3() }
        binding.buttonStep2Back.setOnClickListener { showStep(1) }
        binding.buttonStep3Back.setOnClickListener { showStep(2) }
        binding.buttonSubmit.setOnClickListener { submit() }
        binding.buttonViewMyReport.setOnClickListener { findNavController().popBackStack(R.id.homeFragment, false) }
        binding.buttonBackToHome.setOnClickListener { findNavController().popBackStack(R.id.homeFragment, false) }
        binding.buttonSwitchToFound.visibility = View.GONE
        binding.cardPhoto1.setOnClickListener { askPhoto(0) }
        binding.cardPhoto2.setOnClickListener { askPhoto(1) }
        binding.cardPhoto3.setOnClickListener { askPhoto(2) }
        binding.textUseCurrent.setOnClickListener { useCurrentLocation() }
        binding.editMapSearch.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val q = v.text?.toString()?.trim().orEmpty()
                if (q.isNotBlank()) searchLocation(q)
                true
            } else false
        }
        setupMap()
        observe()
        loadCategories()
        loadLocations()
        showStep(1)
    }

    private fun showStep(step: Int) {
        currentStep = step
        binding.step1.visibility = if (step == 1) View.VISIBLE else View.GONE
        binding.step2.visibility = if (step == 2) View.VISIBLE else View.GONE
        binding.step3.visibility = if (step == 3) View.VISIBLE else View.GONE
        binding.stepThankYou.visibility = View.GONE
        binding.textStep.text = "$step of 3"
        binding.progressStep.progress = when (step) { 1 -> 33; 2 -> 66; 3 -> 100; else -> 0 }
        if (step == 2) binding.mapView.onResume()
    }

    private fun setupMap() {
        val map = binding.mapView
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        val ctrl = map.controller
        ctrl.setZoom(15.0)
        ctrl.setCenter(GeoPoint(-25.7479, 28.2293)) // Pretoria — empty until user picks
        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                p?.let { placeMarker(it); selectedLocation = it; resolveLocationName(it) }
                return true
            }
            override fun longPressHelper(p: GeoPoint?): Boolean = false
        }
        map.overlays.add(MapEventsOverlay(receiver))
    }

    private fun placeMarker(p: GeoPoint) {
        val map = binding.mapView
        marker?.let { map.overlays.remove(it) }
        marker = Marker(map).apply {
            position = p; setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM); title = "Selected location"; isDraggable = true
            setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                override fun onMarkerDragStart(m: Marker?) {}
                override fun onMarkerDrag(m: Marker?) {}
                override fun onMarkerDragEnd(m: Marker?) { m?.position?.let { selectedLocation = it; resolveLocationName(it); syncDropdownToPin(it) } }
            })
        }
        map.overlays.add(marker)
        map.invalidate()
        syncDropdownToPin(p)
        AppLogger.d(TAG, "Map pin at $p")
    }

    private fun syncDropdownToPin(p: GeoPoint) {
        // Find closest seeded building within ~500m and sync dropdown
        var best: Pair<String, GeoPoint>? = null
        var bestDist = Double.MAX_VALUE
        demoBuildings.forEach { (name, gp) ->
            val d = p.distanceToAsDouble(gp)
            if (d < bestDist) { bestDist = d; best = name to gp }
        }
        if (best != null && bestDist < 500) {
            val (name, _) = best!!
            seededLocations.find { it.building.equals(name, true) }?.let {
                locationId = it.id
                binding.autoLocation.setText(name, false)
                selectedLocationName = name
            }
        }
    }

    private fun resolveLocationName(p: GeoPoint) {
        selectedLocationName = String.format(Locale.US, "%.5f, %.5f", p.latitude, p.longitude)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val gc = Geocoder(requireContext(), Locale.getDefault())
                val res: List<Address>? = gc.getFromLocation(p.latitude, p.longitude, 1)
                val addr = res?.firstOrNull()
                val name = when {
                    addr == null -> String.format(Locale.US, "%.5f, %.5f", p.latitude, p.longitude)
                    !addr.getAddressLine(0).isNullOrBlank() -> addr.getAddressLine(0)
                    !addr.locality.isNullOrBlank() -> addr.locality
                    else -> String.format(Locale.US, "%.5f, %.5f", p.latitude, p.longitude)
                }
                withContext(Dispatchers.Main) { selectedLocationName = name; AppLogger.d(TAG, "Resolved $p -> $name") }
            } catch (e: Exception) { AppLogger.w(TAG, "Geocoder failed", e) }
        }
    }

    // Demo campus pins spread across Pretoria campus so pins don't stack
    private val demoBuildings = listOf(
        "Library" to GeoPoint(-25.7479, 28.2293),
        "IT Building" to GeoPoint(-25.7488, 28.2355),
        "Student Centre" to GeoPoint(-25.7512, 28.2300),
        "Cafeteria" to GeoPoint(-25.7445, 28.2270),
        "Main Building" to GeoPoint(-25.7460, 28.2335),
        "Parking Area" to GeoPoint(-25.7525, 28.2250)
    )

    private fun searchLocation(query: String) {
        AppLogger.d(TAG, "Search location: $query")
        // 1) Try local campus buildings first (offline, instant, matches mockup)
        val q = query.lowercase()
        val localMatches = demoBuildings.filter { it.first.lowercase().contains(q) }
        if (localMatches.isNotEmpty()) {
            val options = localMatches.map { it.first }.toTypedArray()
            MaterialAlertDialogBuilder(requireContext()).setTitle("Select location")
                .setItems(options) { _, which ->
                    val (name, p) = localMatches[which]
                    selectedLocation = p; selectedLocationName = name
                    placeMarker(p); binding.mapView.controller.animateTo(p)
                    Snackbar.make(binding.root, "Found: $name", Snackbar.LENGTH_SHORT).show()
                }.show()
            return
        }
        // 2) Fallback to real Geocoder (needs internet/Google backend)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val gc = Geocoder(requireContext(), Locale.getDefault())
                val res = gc.getFromLocationName(query, 5)
                if (!res.isNullOrEmpty()) {
                    val options = res.map { it.getAddressLine(0) ?: "${it.latitude},${it.longitude}" }.toTypedArray()
                    withContext(Dispatchers.Main) {
                        MaterialAlertDialogBuilder(requireContext()).setTitle("Select location")
                            .setItems(options) { _, which ->
                                val addr = res[which]
                                val p = GeoPoint(addr.latitude, addr.longitude)
                                selectedLocation = p; selectedLocationName = addr.getAddressLine(0) ?: query
                                placeMarker(p); binding.mapView.controller.animateTo(p)
                            }.show()
                    }
                } else withContext(Dispatchers.Main) { Snackbar.make(binding.root, "No results for \"$query\" — try Library, IT Building, or tap map to pin", Snackbar.LENGTH_SHORT).show() }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { Snackbar.make(binding.root, "No results for \"$query\" — try Library or tap map", Snackbar.LENGTH_SHORT).show() }
            }
        }
    }

    private var seededLocations: List<com.emerispretoria.backtou.data.remote.dto.LocationDto> = emptyList()
    private var locationId: Int? = null

    private fun useCurrentLocation() {
        // Campus-based: randomise between seeded locations so demo stays on campus even on emulator without GPS
        if (demoBuildings.isNotEmpty()) {
            val (name, p) = demoBuildings.random()
            selectedLocation = p; selectedLocationName = name
            // Sync dropdown to that building if it matches a seeded Location
            seededLocations.find { it.building.equals(name, true) }?.let { locationId = it.id; binding.autoLocation.setText(name, false) }
            placeMarker(p); binding.mapView.controller.animateTo(p)
            Snackbar.make(binding.root, "Current location: $name", Snackbar.LENGTH_SHORT).show()
            AppLogger.i(TAG, "Randomised current location to $name at $p")
            return
        }
        val perms = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (perms.any { ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED }) {
            locationPermissionLauncher.launch(perms); return
        }
        val fused = LocationServices.getFusedLocationProviderClient(requireContext())
        try {
            fused.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    val p = GeoPoint(loc.latitude, loc.longitude)
                    selectedLocation = p; selectedLocationName = "Current location"
                    placeMarker(p); binding.mapView.controller.animateTo(p)
                    AppLogger.i(TAG, "Current location $p")
                } else Snackbar.make(binding.root, "Couldn't get current location", Snackbar.LENGTH_SHORT).show()
            }
        } catch (e: SecurityException) { AppLogger.w(TAG, "Location permission missing", e) }
    }

    private fun loadLocations() {
        val app = requireActivity().application as BackToUApplication
        lifecycleScope.launch {
            try {
                val res = app.apiService.getLocations()
                if (res.isSuccessful && res.body() != null) {
                    seededLocations = res.body()!!
                    val names = seededLocations.map { it.building }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
                    binding.autoLocation.setAdapter(adapter)
                    binding.autoLocation.setOnItemClickListener { _, _, pos, _ ->
                        val loc = seededLocations[pos]; locationId = loc.id
                        // Move fake map pin to this building's demo coordinate if we have one, else keep name
                        val demo = demoBuildings.find { it.first.equals(loc.building, true) }
                        val p = demo?.second ?: selectedLocation ?: GeoPoint(-25.7479, 28.2293)
                        selectedLocation = p; selectedLocationName = loc.building
                        placeMarker(p); binding.mapView.controller.animateTo(p)
                        AppLogger.d(TAG, "Location dropdown picked ${loc.building} id=${loc.id}")
                    }
                }
            } catch (e: Exception) { AppLogger.w(TAG, "Locations load failed", e) }
        }
    }

    private fun goToStep2() {
        if (binding.editItemName.text?.toString()?.trim().isNullOrEmpty() || binding.editDescription.text?.toString()?.trim().isNullOrEmpty() || selectedDate.isBlank()) {
            AppLogger.w(TAG, "Validation failed on step1 -> step2")
            Snackbar.make(binding.root, "Complete Item Details first", Snackbar.LENGTH_SHORT).show(); return
        }
        AppLogger.i(TAG, "Step 1 validated, going to 2 of 3 map")
        showStep(2)
    }

    private fun goToStep3() {
        binding.textReviewName.text = binding.editItemName.text?.toString() ?: ""
        binding.textReviewCategory.text = binding.autoCategory.text?.toString() ?: "—"
        binding.textReviewDesc.text = binding.editDescription.text?.toString() ?: ""
        binding.textReviewLocation.text = "Lost at: ${selectedLocationName ?: "Not selected"}"
        binding.textReviewDate.text = "Date lost: ${if (selectedDate.isNotBlank()) selectedDate else binding.editDate.text.toString()}"
        if (photoUris.isNotEmpty()) binding.imageReviewThumb.setImageURI(Uri.parse(photoUris.first())) else binding.imageReviewThumb.setImageResource(R.drawable.ic_add)
        showStep(3)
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
                    val entities = categories.map { com.emerispretoria.backtou.data.local.entity.CategoryEntity(it.id, it.name, it.iconKey) }
                    app.database.referenceDao().upsertCategories(entities)
                    val names = categories.map { it.name }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
                    binding.autoCategory.setAdapter(adapter)
                    binding.autoCategory.setOnItemClickListener { _, _, pos, _ -> categoryId = categories[pos].id }
                    AppLogger.d(TAG, "Categories loaded ${categories.size}")
                }
            } catch (e: Exception) { AppLogger.w(TAG, "Categories load failed", e) }
        }
    }

    private fun askPhoto(slot: Int) {
        AppLogger.d(TAG, "Photo card $slot tapped, current photos=${photoUris.size}")
        activeSlot = slot
        if (photoUris.size > slot) { photoUris.removeAt(slot); refreshPhotos(); AppLogger.i(TAG, "Photo removed slot=$slot"); return }
        MaterialAlertDialogBuilder(requireContext()).setTitle("Add photo").setItems(arrayOf("Gallery", "Camera")) { _, which ->
            AppLogger.i(TAG, "Photo source picked: ${if (which == 0) "Gallery" else "Camera"} for slot $slot")
            if (which == 0) pickGallery.launch("image/*")
            else {
                val file = File(requireContext().cacheDir, "lost_${System.currentTimeMillis()}.jpg")
                cameraUri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", file)
                takePhoto.launch(cameraUri)
            }
        }.show()
    }

    private fun onPhotoPicked(uriStr: String) {
        AppLogger.d(TAG, "Photo picked slot=$activeSlot uri=$uriStr")
        if (photoUris.size <= activeSlot) photoUris.add(uriStr) else photoUris[activeSlot] = uriStr
        if (photoUris.size > 3) photoUris.subList(3, photoUris.size).clear()
        refreshPhotos()
    }

    private fun refreshPhotos() {
        val views = listOf(binding.imagePhoto1 to binding.textPhoto1Add, binding.imagePhoto2 to binding.textPhoto2Add, binding.imagePhoto3 to binding.textPhoto3Add)
        views.forEachIndexed { idx, (img, plus) ->
            if (idx < photoUris.size) { img.visibility = View.VISIBLE; plus.visibility = View.GONE; img.setImageURI(Uri.parse(photoUris[idx])) }
            else { img.visibility = View.GONE; plus.visibility = View.VISIBLE; img.setImageDrawable(null) }
        }
    }

    private fun submit() {
        val name = binding.editItemName.text?.toString().orEmpty()
        val desc = binding.editDescription.text?.toString().orEmpty()
        val catId = categoryId
        val date = selectedDate.ifBlank { binding.editDate.text?.toString().orEmpty() }
        AppLogger.d(TAG, "Submit lost: name=$name catId=$catId locId=$locationId photos=${photoUris.size}")
        viewModel.createLostItem(name, desc, catId, locationId, date, photoUris.toList())
    }

    private fun observe() {
        viewModel.createState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> { binding.buttonSubmit.isEnabled = false; binding.progressReport.visibility = View.VISIBLE }
                is Resource.Success -> {
                    binding.progressReport.visibility = View.GONE; binding.buttonSubmit.isEnabled = true
                    AppLogger.i(TAG, "Lost report success id=${res.data.id}")
                    binding.step3.visibility = View.GONE; binding.stepThankYou.visibility = View.VISIBLE
                    binding.textStep.text = "Done"; binding.progressStep.progress = 100
                    viewModel.consumeCreateState()
                }
                is Resource.Error -> {
                    binding.progressReport.visibility = View.GONE; binding.buttonSubmit.isEnabled = true
                    Snackbar.make(binding.root, res.message, Snackbar.LENGTH_LONG).show()
                    AppLogger.w(TAG, "Lost report error: ${res.message}")
                    viewModel.consumeCreateState()
                }
                null -> Unit
            }
        }
    }

    override fun onResume() { super.onResume(); binding.mapView.onResume() }
    override fun onPause() { super.onPause(); binding.mapView.onPause() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
    companion object { private const val TAG = "ReportLost" }
}
