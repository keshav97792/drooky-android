package com.live.drooky.fragment

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.slider.Slider
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.gson.Gson
import com.live.drooky.R
import com.live.drooky.activities.MainActivity
import com.live.drooky.activities.Upload3dModelActivity
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.FragmentHomeBinding
import com.live.drooky.model.ChatResponse
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.NearBySupplierResponse
import com.live.drooky.model.NewJobResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.socket.SocketManager
import com.live.drooky.utils.LocationUpdateFragment
import com.live.drooky.utils.getCity
import com.live.drooky.utils.getCompleteAddressFromLatLngAsString
import com.live.drooky.utils.getDefaultLocationString
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.getSearchLocationString
import com.live.drooky.utils.getStreet
import com.live.drooky.utils.resizeMarkerIcon
import com.live.drooky.utils.resizeMarkerIcon1
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@AndroidEntryPoint
class HomeFragment : LocationUpdateFragment(), SocketManager.Observer, OnMapReadyCallback, Observer<Resource<Any>> {

    private lateinit var binding: FragmentHomeBinding
    private var fields = listOf(Place.Field.LAT_LNG, Place.Field.ADDRESS, Place.Field.ID, Place.Field.NAME)
    private lateinit var startLocationLauncher: ActivityResultLauncher<Intent>
    private var currentCircle: Circle? = null
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    private var mMap: GoogleMap? = null
    private var latitude = 30.7333
    private var longitude = 76.7794
    private var radius = 5
    private var oldRadius = 5
    private lateinit var dialog :BottomSheetDialog
    private var alertDialog : AlertDialog ? = null
    private lateinit var viewSheet :View
    private lateinit var socketManager: SocketManager
    private var updateDialog: AlertDialog? = null
    private var dialogBuilder: AlertDialog.Builder? = null

    override fun updatedLatLng(lat: Double?, lng: Double?) {
        try {
            latitude = lat ?: 0.0
            longitude = lng ?: 0.0
            setupMap()
            stopLocationUpdates()
            binding.tvSearch.setText(getDefaultLocationString(requireContext(),latitude,longitude))
            getNearBySuppliers()
        }catch (e:Exception){

        }

    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog = BottomSheetDialog(requireContext(), R.style.CustomBottomSheetDialogTheme)
        viewSheet = layoutInflater.inflate(R.layout.bottomsheet_set_radius, null)
        socketManager = MyApplication.instance!!.getSocketManager()!!
        if (!socketManager.isConnected() || socketManager.getmSocket() == null) {
            socketManager.init()
        }
        Places.initialize(requireContext(), getString(R.string.map_key))
        loaderDialog = LoaderDialog(requireContext())
        val mapFragment = requireActivity().supportFragmentManager.findFragmentById(R.id.map_fragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
        getLiveLocation(requireActivity())

        startLocationLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val place = Autocomplete.getPlaceFromIntent(result.data!!)
                latitude = place.latLng?.latitude ?: 0.0
                longitude = place.latLng?.longitude ?: 0.0
                binding.tvSearch.setText(getSearchLocationString(requireContext(),latitude,longitude))
                setupMap()
                getNearBySuppliers()
            }
        }
            val newMapFragment = SupportMapFragment.newInstance()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.map_fragment, newMapFragment)
                .commit()
            newMapFragment.getMapAsync(this)

        initListener()
    }

    private fun getNearBySuppliers(){
        try {
            val map = HashMap<String,String>()
            map["printer_type"] = "FDM"
            map["lat"] = latitude.toString()
            map["lng"] = longitude.toString()
            map["radius"] = radius.toString()
//        if (getPreference("isLogin",false)){
            viewModel.nearSuppliers(map,requireActivity()).observe(viewLifecycleOwner,this)
//        }

        }catch (e:Exception){

        }

    }

    private fun getMyJob(){
        val map = HashMap<String,String>()
        map["type"] = "1"
        viewModel.getMyJob(map,requireActivity()).observe(viewLifecycleOwner) {value->
            when (value.status) {
                Status.SUCCESS -> {
                    when (value.data) {
                        is NewJobResponse -> {
                            val res= value.data.body
                            if (!res.isNullOrEmpty()){
                                res.firstOrNull()?.let {
                                    if (alertDialog == null){
                                        dialogAcceptOrder(it)
                                    }
                                    else if (alertDialog?.isShowing==false){
                                        dialogAcceptOrder(it)
                                    }
                                }
                            }
                        }
                    }
                }
                Status.LOADING -> {

                }
                Status.ERROR -> {
                    loaderDialog.dismiss()
                    showErrorAlert(requireActivity(), value.message.toString())
                }
            }
        }
    }

    private fun initListener() {
        binding.apply {
            tvSLAPrinting.setOnClickListener {
                dialogFeatureComingSoon()
            }
            tvSearch.setOnClickListener {
                val intent = Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields)
                    .build(requireContext())
                startLocationLauncher.launch(intent)
            }
            ivOpenRadiusSheet.setOnClickListener {
                setRadiusBottomSheet()
            }
            btnUpload.setOnClickListener {
                startActivity(Intent(requireContext(), Upload3dModelActivity::class.java).apply {
                    putExtra("lat",latitude.toString())
                    putExtra("lng",longitude.toString())
                })

            }
        }
    }

    private fun dialogFeatureComingSoon(){
        val dialogView: View = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_feature_coming_soon, null)

        val builder = AlertDialog.Builder(requireContext())
            .setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        val width = (resources.displayMetrics.widthPixels * 0.66).toInt()
        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

        dialogView.findViewById<TextView>(R.id.tvConfirm).setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun setRadiusBottomSheet() {
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        val tvDis = viewSheet.findViewById<AppCompatTextView>(R.id.radius)
        val cross = viewSheet.findViewById<AppCompatImageView>(R.id.ivBack)
        val setRadius = viewSheet.findViewById<AppCompatButton>(R.id.btnSetLocation)
        val slider = viewSheet.findViewById<Slider>(R.id.rsDistance)

        cross.setOnClickListener {
            if (oldRadius != radius){
                radius = oldRadius
                setupMap()
                getNearBySuppliers()
            }
            dialog.dismiss()
        }

        oldRadius = radius
        slider.value = oldRadius.toFloat()
        tvDis.text = oldRadius.toString()+ " km"
        setRadius.setOnClickListener {
            dialog.dismiss()
        }

        slider.addOnSliderTouchListener(object : Slider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: Slider) {
                tvDis.text = slider.value.toInt().toString()+ " km"
            }
            override fun onStopTrackingTouch(slider: Slider) {
                radius = slider.value.toInt()
                tvDis.text = slider.value.toInt().toString()+ " km"
                setupMap()
                getNearBySuppliers()

            }
        })

        dialog.setCancelable(true)
        dialog.setContentView(viewSheet)
        dialog.show()
    }

    private fun setupMap() {
        Log.d("sdfdsf",latitude.toString())
        Log.d("sdfdsf",longitude.toString())
        val latLong = LatLng(latitude, longitude)
        mMap?.clear()
        val marker = MarkerOptions()
            .position(LatLng(latitude,longitude))
            .icon(resizeMarkerIcon1(requireContext(),R.drawable.ic_loc, 70, 80))
        mMap?.addMarker(marker)
        updateCircle(latLong)
    }

    private fun updateCircle(latLong: LatLng) {
        val radiusInMeters = radius * 1000
        currentCircle?.remove()

        val circleOptions = CircleOptions()
            .center(latLong)
            .radius(radiusInMeters.toDouble())
            .strokeColor(Color.RED)
            .fillColor(Color.argb(50, 255, 0, 0))
            .strokeWidth(5f)

        currentCircle = mMap?.addCircle(circleOptions)
        adjustCameraToFitCircle(latLong, radiusInMeters.toDouble())
    }

    private fun adjustCameraToFitCircle(latLong: LatLng, radiusInMeters: Double) {
        val radiusInDegrees = radiusInMeters / 111320
        val latOffset = radiusInDegrees
        val lngOffset = radiusInDegrees / Math.cos(Math.toRadians(latLong.latitude))

        val boundsBuilder = LatLngBounds.builder()
        boundsBuilder.include(LatLng(latLong.latitude + latOffset, latLong.longitude + lngOffset))  // NE
        boundsBuilder.include(LatLng(latLong.latitude + latOffset, latLong.longitude - lngOffset))  // NW
        boundsBuilder.include(LatLng(latLong.latitude - latOffset, latLong.longitude + lngOffset))  // SE
        boundsBuilder.include(LatLng(latLong.latitude - latOffset, latLong.longitude - lngOffset))  // SW

        val bounds = boundsBuilder.build()
        val cameraUpdate = CameraUpdateFactory.newLatLngBounds(bounds, 100)  // Adjust the padding as needed
        mMap?.animateCamera(cameraUpdate)
    }

    override fun onMapReady(p0: GoogleMap) {
        mMap = p0
        try {
           mMap?.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(
                    requireContext(), R.raw.grass_map_style
                )
            )
        } catch (e: Resources.NotFoundException) {
            Log.e("MapStyle", "Style resource not found.", e)
        }


    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is NearBySupplierResponse -> {
                        try {
                            val res = value.data
                            res.body?.forEach {
                                mMap?.clear()
                                setupMap()
                                val marker = MarkerOptions()
                                    .position(LatLng((it?.lat ?: "0.0").toDouble(),(it?.lng ?: "0.0").toDouble()))
                                    .icon(resizeMarkerIcon(requireContext(),R.drawable.map_icon_show, 90, 100))
                                mMap?.addMarker(marker)
                            }
                        }catch (e:Exception){

                        }

                    }

                    is CommonResponse -> {
                        val res = value.data
                        alertDialog?.dismiss()
                    }
                }
            }

            Status.LOADING -> {
                loaderDialog.show()
            }

            Status.ERROR -> {
                loaderDialog.dismiss()
                showErrorAlert(requireActivity(), value.message.toString())
            }
        }
    }

    private fun dialogAcceptOrder(model: NewJobResponse.Body){
        val dialogView: View = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_searching, null)

        val builder = AlertDialog.Builder(requireContext())
            .setView(dialogView)

        alertDialog = builder.create()
        alertDialog?.setCancelable(false)
        alertDialog?.setCanceledOnTouchOutside(false)
        alertDialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog?.show()
        val width = (resources.displayMetrics.widthPixels * 0.66).toInt()
        alertDialog!!.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

        Glide.with(requireContext()).asGif().load(R.drawable.searching_gif).into(dialogView.findViewById(R.id.ivGif))
        dialogView.findViewById<TextView>(R.id.tvAccept).setOnClickListener {
            dialogConfirm(model.id.toString())
        }
    }

    private fun dialogConfirm(id:String){
        val dialogView: View = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirm_cancel, null)
        val builder = AlertDialog.Builder(requireContext())
            .setView(dialogView)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()
        val width = (resources.displayMetrics.widthPixels * 0.66).toInt()
        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

        dialogView.findViewById<TextView>(R.id.tvConfirm).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<TextView>(R.id.tvCancel).setOnClickListener {
            dialog.dismiss()
            cancelBooking(id)
        }
    }

    private fun cancelBooking(id:String){
        val map = HashMap<String, String>()
        map["booking_id"] = id
        map["status"] = "3"
        map["notes"] = ""
        viewModel.cancelBooking(map,requireActivity()).observe(requireActivity(), this)
    }

    override fun onError(event: String, vararg args: Any) {
    }

    override fun onResponse(event: String, vararg args: Any) {
        when (event) {
            SocketManager.BOOKING_REQUEST -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    try {
                        val msgObject = args[0] as JSONObject
                        Log.d("sfkjsgdjkdgsdgh","bokingggggggggg")
                        val status = msgObject.optBoolean("status")
                        if (!status) {
                            showErrorAlert(
                                requireActivity(),
                                getString(R.string.no_drooky_supplier_around_you_please_try_on_different_location)
                            )
                        }else{
                            showMessageAlert(requireActivity(), "Done.")
                        }
                        Log.d("sfkjsgdjkdgsdgh",msgObject.toString())

                    }catch (e: Exception){
                        Log.d("doneeeeeeee"+requireActivity(),args[0].toString())
                    }
                }
            }
            SocketManager.NO_ONE_ACCEPTED_LISTENER -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    try {
                        val jsonObject= args[0] as JSONObject
                        alertDialog?.dismiss()
                        val status = jsonObject.optString("message") ?: ""
                        Log.d("sfkjsgdjkdgsdgh","no one accepted"+jsonObject.toString())
                        showErrorAlert(requireActivity(),status)

                    }catch (e: Exception){
                      //  showErrorAlert(requireActivity(),args[0].toString())
                    }
                }
            }
            SocketManager.ACCEPTED_LISTENER -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    try {
                        val jsonObject= args[0] as JSONObject
                        alertDialog?.dismiss()
                        (requireActivity() as MainActivity).apply {
                            binding.bottomNavigation.selectedItemId = R.id.navManage
                        }
                        Log.d("sfkjsgdjkdgsdgh","no one accepted"+jsonObject.toString())
                    }catch (e: Exception){
                      //  showErrorAlert(requireActivity(),args[0].toString())
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        socketManager.unRegister(this)
        socketManager.onRegister(this)
        if (getPreference("isLogin",false)){
            getMyJob()
        }
        socketManager.activateBookingListener()
        socketManager.activateNoOneBookingListener()
        checkForAppUpdate()
    }

    override fun onDestroy() {
        super.onDestroy()
        socketManager.unRegister(this)
    }


    private fun checkForAppUpdate() {
        val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(requireContext())

        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo: AppUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                showUpdateDialog()
            }
        }.addOnFailureListener { exception ->
            Log.e("AppUpdate", "Failed to check for updates", exception)
        }
    }
    private fun showUpdateDialog() {
        if (updateDialog?.isShowing == true) {
            return
        }
        dialogBuilder = AlertDialog.Builder(requireContext())
        dialogBuilder?.setTitle("Update Required")
        dialogBuilder?.setMessage("This version is now outdated. Please update to the latest version.")
        dialogBuilder?.setCancelable(false)
        dialogBuilder?.setPositiveButton("Update") { _, _ ->
            openPlayStore()
        }
        updateDialog = dialogBuilder?.create()
        updateDialog?.show()
    }

    private fun openPlayStore() {
        val packageName = requireActivity().applicationContext.packageName
        Log.d("dskfjbdjkd",packageName)
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
        } catch (e: Exception) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")))
        }
    }

}