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
import com.emerispretoria.backtou.databinding.FragmentReportFoundItemBinding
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

class ReportFoundItemFragment : Fragment() {

    private var _binding: FragmentReportFoundItemBinding? = null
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
    private var selectedLocationId: Int? = null
    private var seededLocations: List<com.emerispretoria.backtou.data.remote.dto.LocationDto> = emptyList()
    private var marker: Marker? = null
    private var locationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    private val pickGallery = registerForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let { onPhotoPicked(it.toString()) } }
    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) cameraUri?.let { onPhotoPicked(it.toString()) } }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReportFoundItemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLogger.d(TAG, "ReportFoundItemFragment onViewCreated")
        Configuration.getInstance().userAgentValue = requireContext().packageName
        val app = requireActivity().application as BackToUApplication
        val repo = com.emerispretoria.backtou.data.repository.ItemRepository(app.apiService, app.database.itemDao(), app.sessionManager, app)
        viewModel = ViewModelProvider(this, ViewModelFactory { ItemViewModel(repo) })[ItemViewModel::class.java]

        binding.toolbarReportFound.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.editFoundDate.setOnClickListener { showDatePicker() }
        binding.buttonNextFound.setOnClickListener { goToStep2() }
        binding.buttonStep2NextFound.setOnClickListener { goToStep3() }
        binding.buttonStep2BackFound.setOnClickListener { showStep(1) }
        binding.buttonStep3BackFound.setOnClickListener { showStep(2) }
        binding.buttonSubmitFound.setOnClickListener { submit() }
        binding.buttonViewMyReportFound.setOnClickListener { findNavController().popBackStack(R.id.homeFragment, false) }
        binding.buttonBackToHomeFound.setOnClickListener { findNavController().popBackStack(R.id.homeFragment, false) }
        binding.buttonSwitchToLost.visibility = View.GONE
        binding.cardFoundPhoto1.setOnClickListener { askPhoto(0) }
        binding.cardFoundPhoto2.setOnClickListener { askPhoto(1) }
        binding.cardFoundPhoto3.setOnClickListener { askPhoto(2) }
        binding.textUseCurrentFound.setOnClickListener { useCurrentLocation() }
        binding.editMapSearchFound.setOnEditorActionListener { v, actionId, _ ->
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
        binding.step1Found.visibility = if (step == 1) View.VISIBLE else View.GONE
        binding.step2Found.visibility = if (step == 2) View.VISIBLE else View.GONE
        binding.step3Found.visibility = if (step == 3) View.VISIBLE else View.GONE
        binding.stepThankYouFound.visibility = View.GONE
        binding.textStepFound.text = "$step of 3"
        binding.progressStepFound.progress = when (step) { 1 -> 33; 2 -> 66; 3 -> 100; else -> 0 }
        if (step == 2) binding.mapViewFound.onResume()
    }

    private val demoBuildings = listOf(
        "Library" to GeoPoint(-25.7479, 28.2293),
        "IT Building" to GeoPoint(-25.7488, 28.2355),
        "Student Centre" to GeoPoint(-25.7512, 28.2300),
        "Cafeteria" to GeoPoint(-25.7445, 28.2270),
        "Main Building" to GeoPoint(-25.7460, 28.2335),
        "Parking Area" to GeoPoint(-25.7525, 28.2250)
    )

    private fun setupMap() {
        val map = binding.mapViewFound
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        map.controller.setZoom(15.0)
        map.controller.setCenter(GeoPoint(-25.7479, 28.2293))
        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean { p?.let { placeMarker(it); selectedLocation = it; resolveLocationName(it) }; return true }
            override fun longPressHelper(p: GeoPoint?): Boolean = false
        }
        map.overlays.add(MapEventsOverlay(receiver))
    }

    private fun placeMarker(p: GeoPoint) {
        val map = binding.mapViewFound
        marker?.let { map.overlays.remove(it) }
        marker = Marker(map).apply {
            position = p; setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM); title = "Selected location"; isDraggable = true
            setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                override fun onMarkerDragStart(m: Marker?) {}
                override fun onMarkerDrag(m: Marker?) {}
                override fun onMarkerDragEnd(m: Marker?) { m?.position?.let { selectedLocation = it; resolveLocationName(it); syncDropdownToPin(it) } }
            })
        }
        map.overlays.add(marker); map.invalidate()
        syncDropdownToPin(p)
    }

    private fun syncDropdownToPin(p: GeoPoint) {
        var best: Pair<String, GeoPoint>? = null
        var bestDist = Double.MAX_VALUE
        demoBuildings.forEach { (name, gp) ->
            val d = p.distanceToAsDouble(gp)
            if (d < bestDist) { bestDist = d; best = name to gp }
        }
        if (best != null && bestDist < 500) {
            val (name, _) = best!!
            seededLocations.find { it.building.equals(name, true) }?.let {
                selectedLocationId = it.id
                binding.autoLocationFound.setText(name, false)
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
                withContext(Dispatchers.Main) { selectedLocationName = name }
            } catch (e: Exception) { AppLogger.w(TAG, "Geocoder failed", e) }
        }
    }

    private fun searchLocation(query: String) {
        val q = query.lowercase()
        val localMatches = demoBuildings.filter { it.first.lowercase().contains(q) }
        if (localMatches.isNotEmpty()) {
            val options = localMatches.map { it.first }.toTypedArray()
            MaterialAlertDialogBuilder(requireContext()).setTitle("Select location")
                .setItems(options) { _, which ->
                    val (name, p) = localMatches[which]
                    selectedLocation = p; selectedLocationName = name
                    placeMarker(p); binding.mapViewFound.controller.animateTo(p)
                    Snackbar.make(binding.root, "Found: $name", Snackbar.LENGTH_SHORT).show()
                }.show()
            return
        }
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
                                placeMarker(p); binding.mapViewFound.controller.animateTo(p)
                            }.show()
                    }
                } else withContext(Dispatchers.Main) { Snackbar.make(binding.root, "No results for \"$query\" — try Library, IT Building, or tap map", Snackbar.LENGTH_SHORT).show() }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { Snackbar.make(binding.root, "No results for \"$query\" — try Library or tap map", Snackbar.LENGTH_SHORT).show() }
            }
        }
    }

    private fun useCurrentLocation() {
        if (demoBuildings.isNotEmpty()) {
            val (name, p) = demoBuildings.random()
            selectedLocation = p; selectedLocationName = name
            seededLocations.find { it.building.equals(name, true) }?.let { selectedLocationId = it.id; binding.autoLocationFound.setText(name, false) }
            placeMarker(p); binding.mapViewFound.controller.animateTo(p)
            Snackbar.make(binding.root, "Current location: $name", Snackbar.LENGTH_SHORT).show()
            return
        }
        val perms = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (perms.any { ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED }) { locationPermissionLauncher.launch(perms); return }
        val fused = LocationServices.getFusedLocationProviderClient(requireContext())
        try {
            fused.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    val p = GeoPoint(loc.latitude, loc.longitude)
                    selectedLocation = p; selectedLocationName = "Current location"
                    placeMarker(p); binding.mapViewFound.controller.animateTo(p)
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
                    binding.autoLocationFound.setAdapter(adapter)
                    binding.autoLocationFound.setOnItemClickListener { _, _, pos, _ ->
                        val loc = seededLocations[pos]; selectedLocationId = loc.id
                        val demo = demoBuildings.find { it.first.equals(loc.building, true) }
                        val p = demo?.second ?: selectedLocation ?: GeoPoint(-25.7479, 28.2293)
                        selectedLocation = p; selectedLocationName = loc.building
                        placeMarker(p); binding.mapViewFound.controller.animateTo(p)
                    }
                }
            } catch (e: Exception) { AppLogger.w(TAG, "Locations load failed", e) }
        }
    }

    private fun goToStep2() {
        if (binding.editFoundItemName.text?.toString()?.trim().isNullOrEmpty() || binding.editFoundDescription.text?.toString()?.trim().isNullOrEmpty() || selectedDate.isBlank()) {
            AppLogger.w(TAG, "Validation failed on step1 -> step2")
            Snackbar.make(binding.root, "Complete Item Details first", Snackbar.LENGTH_SHORT).show(); return
        }
        AppLogger.i(TAG, "Step 1 validated, going to 2 of 3 map")
        showStep(2)
    }

    private fun goToStep3() {
        binding.textReviewNameFound.text = binding.editFoundItemName.text?.toString() ?: ""
        binding.textReviewCategoryFound.text = binding.autoFoundCategory.text?.toString() ?: "—"
        binding.textReviewDescFound.text = binding.editFoundDescription.text?.toString() ?: ""
        binding.textReviewLocationFound.text = "Found at: ${selectedLocationName ?: "Not selected"}"
        binding.textReviewDateFound.text = "Date found: ${if (selectedDate.isNotBlank()) selectedDate else binding.editFoundDate.text.toString()}"
        if (photoUris.isNotEmpty()) binding.imageReviewThumbFound.setImageURI(Uri.parse(photoUris.first())) else binding.imageReviewThumbFound.setImageResource(R.drawable.ic_add)
        showStep(3)
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            selectedDate = String.format("%04d-%02d-%02d", y, m + 1, d)
            binding.editFoundDate.setText(selectedDate)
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
                    binding.autoFoundCategory.setAdapter(adapter)
                    binding.autoFoundCategory.setOnItemClickListener { _, _, pos, _ -> categoryId = categories[pos].id }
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
                val file = File(requireContext().cacheDir, "found_${System.currentTimeMillis()}.jpg")
                cameraUri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", file)
                takePhoto.launch(cameraUri)
            }
        }.show()
    }

    private fun onPhotoPicked(uriStr: String) {
        if (photoUris.size <= activeSlot) photoUris.add(uriStr) else photoUris[activeSlot] = uriStr
        if (photoUris.size > 3) photoUris.subList(3, photoUris.size).clear()
        refreshPhotos()
    }

    private fun refreshPhotos() {
        val views = listOf(binding.imageFoundPhoto1 to binding.textFoundPhoto1Add, binding.imageFoundPhoto2 to binding.textFoundPhoto2Add, binding.imageFoundPhoto3 to binding.textFoundPhoto3Add)
        views.forEachIndexed { idx, (img, plus) ->
            if (idx < photoUris.size) { img.visibility = View.VISIBLE; plus.visibility = View.GONE; img.setImageURI(Uri.parse(photoUris[idx])) }
            else { img.visibility = View.GONE; plus.visibility = View.VISIBLE; img.setImageDrawable(null) }
        }
    }

    private fun submit() {
        val name = binding.editFoundItemName.text?.toString().orEmpty()
        val desc = binding.editFoundDescription.text?.toString().orEmpty()
        val catId = categoryId
        val date = selectedDate.ifBlank { binding.editFoundDate.text?.toString().orEmpty() }
        val safeLoc = binding.editSafeLocation.text?.toString()?.ifBlank { null }
        AppLogger.d(TAG, "Submit found: name=$name catId=$catId locId=$selectedLocationId photos=${photoUris.size}")
        viewModel.createFoundItem(name, desc, catId, selectedLocationId, date, safeLoc, photoUris.toList())
    }

    private fun observe() {
        viewModel.createState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> { binding.buttonSubmitFound.isEnabled = false; binding.progressFound.visibility = View.VISIBLE }
                is Resource.Success -> {
                    binding.progressFound.visibility = View.GONE; binding.buttonSubmitFound.isEnabled = true
                    binding.step3Found.visibility = View.GONE; binding.stepThankYouFound.visibility = View.VISIBLE
                    binding.textStepFound.text = "Done"; binding.progressStepFound.progress = 100
                    viewModel.consumeCreateState()
                }
                is Resource.Error -> {
                    binding.progressFound.visibility = View.GONE; binding.buttonSubmitFound.isEnabled = true
                    Snackbar.make(binding.root, res.message, Snackbar.LENGTH_LONG).show()
                    viewModel.consumeCreateState()
                }
                null -> Unit
            }
        }
    }

    override fun onResume() { super.onResume(); binding.mapViewFound.onResume() }
    override fun onPause() { super.onPause(); binding.mapViewFound.onPause() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
    companion object { private const val TAG = "ReportFound" }
}
