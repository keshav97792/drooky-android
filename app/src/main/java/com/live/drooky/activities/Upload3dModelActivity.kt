package com.live.drooky.activities

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentResolverCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.amazonaws.auth.BasicAWSCredentials
import com.amazonaws.auth.CognitoCachingCredentialsProvider
import com.amazonaws.mobileconnectors.s3.transferutility.TransferListener
import com.amazonaws.mobileconnectors.s3.transferutility.TransferObserver
import com.amazonaws.mobileconnectors.s3.transferutility.TransferState
import com.amazonaws.mobileconnectors.s3.transferutility.TransferUtility
import com.amazonaws.regions.Regions
import com.amazonaws.services.s3.AmazonS3Client
import com.amazonaws.services.s3.model.ObjectMetadata
import com.amazonaws.services.s3.model.PutObjectRequest
import com.dmitrybrant.modelviewer.util.Util.closeSilently
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.live.drooky.BuildConfig
import com.live.drooky.R
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.ActivityUpload3dModelBinding
import com.live.drooky.fragment.LoginBottomSheetFragment
import com.live.drooky.model.BookingResponse
import com.live.drooky.model.CalculateTimeResponse
import com.live.drooky.model.CalculaterPriceResponse
import com.live.drooky.model.DiscountResponse
import com.live.drooky.model.FilamentListResponse
import com.live.drooky.model.KeysResponse
import com.live.drooky.model.MyAddressResponse
import com.live.drooky.model.StripePaymentResponse
import com.live.drooky.modelviewer.Model
import com.live.drooky.modelviewer.ModelSurfaceView
import com.live.drooky.modelviewer.obj.ObjModel
import com.live.drooky.modelviewer.ply.PlyModel
import com.live.drooky.modelviewer.stl.StlModel
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.socket.SocketManager
import com.live.drooky.utils.convertSeconds
import com.live.drooky.utils.formatDate
import com.live.drooky.utils.getCompleteAddressFromLatLngAsString
import com.live.drooky.utils.getCountry
import com.live.drooky.utils.getCurrentDate
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.getRandomAlphabetPair
import com.live.drooky.utils.getSearchLocationString
import com.live.drooky.utils.isLocationNotGermany
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import com.skydoves.balloon.ArrowOrientation
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale


@AndroidEntryPoint
class Upload3dModelActivity : AppCompatActivity(), Observer<Resource<Any>> {
    private lateinit var binding: ActivityUpload3dModelBinding
    private var value = 1
    private lateinit var sampleModels: List<String>
    private var modelView: ModelSurfaceView? = null
    private val disposables = CompositeDisposable()
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog: LoaderDialog
    private var length = ""
    private var width = ""
    private var height = ""
    private var infill = "0.2"
    private var printMaterial = ""
    private var printerType = ""

    private var facets = ""
    private var weight = ""
    private var voulme = ""
    private var country = ""
    private var euroPrice = ""
    private val list = ArrayList<MyAddressResponse.Body>()
    private var spinnerMaterialList = ArrayList<String>()
    private var spinnerColorList = ArrayList<String>()
    private var filamentList = ArrayList<FilamentListResponse.Body>()
    private var lat = ""
    private var lng = ""
    private var location = ""
    private var basePrice = 0.0
    private var baseIntialPrice = 0.0
    private var taxRate = 0
    private var shippingFee = 0.0
    private var totalPrice = 0.0
    private var initialTotalPrice = 0.0
    private lateinit var receiver: BroadcastReceiver
    private var uri: Uri? = null
    private var filePath = ""
    private var filename = ""
    private lateinit var paymentSheet: PaymentSheet
    private var bookingId = ""
    private var createdAt = ""
    private var discountPercentage = ""
    private var maximumDiscount = ""
    private var remainingCount = ""
    private var discountAmount = 0.0
    private var taxAmount = 0.0
    private var initialShippingFee = 0.0
    private var accessKey = ""
    private var secretKey = ""
    private var bucketName = ""
    private var region = ""

    private var fields =
        listOf(Place.Field.LAT_LNG, Place.Field.ADDRESS, Place.Field.ID, Place.Field.NAME)
    private lateinit var startLocationLauncher: ActivityResultLauncher<Intent>


    private lateinit var socketManager: SocketManager
    val decimalFormatSymbols = DecimalFormatSymbols(Locale.US)


    private val openDocumentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK && it.data?.data != null) {
                uri = it.data?.data
                grantUriPermission(packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                filename = getFileName(uri!!) ?: ""

                filePath = getFileFromUri(this, uri!!)?.absolutePath ?: ""
                Log.d("gfddnggfhg", it.data?.data!!.path.toString())
                Log.d("gfddnggfhg", filePath.toString())

                beginLoadModel(uri!!)
                binding.tvFileExt.text = filename
                if (lat.isNotEmpty() && lng.isNotEmpty()) {
                    location = getSearchLocationString(this, lat.toDouble(), lng.toDouble())
                    country = getCountry(this, lat.toDouble(), lng.toDouble())
                    binding.extAddress.setText(location)
                } else {
                    getAddress()
                }
                getFilamentList()
            } else {
                finish()
            }
        }

    fun getFileFromUri(context: Context, uri: Uri): File? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.cacheDir, filename)
        file.outputStream().use { output ->
            inputStream.copyTo(output)
        }
        return file
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                beginOpenModel()
            } else {
                finish()
                Toast.makeText(this, R.string.read_permission_failed, Toast.LENGTH_SHORT).show()
            }
        }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpload3dModelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = getColor(R.color.app_color)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(
                left = systemBars.left,
                bottom = view.paddingBottom + 10,
                right = systemBars.right,
                top = systemBars.top
            )
            insets
        }
        loaderDialog = LoaderDialog(this)
        Places.initialize(this, getString(R.string.map_key))

        lat = intent.getStringExtra("lat") ?: ""
        lng = intent.getStringExtra("lng") ?: ""

        binding.progressBar.visibility = View.GONE
        sampleModels = assets.list("")!!.filter { it.endsWith(".stl") }

        if (intent.data != null && savedInstanceState == null) {
            beginLoadModel(intent.data!!)
        }
        checkReadPermissionThenOpen()
        initListener()

        paymentSheet = PaymentSheet(this, ::onPaymentSheetResult)
        socketManager = MyApplication.instance!!.getSocketManager()!!
        if (!socketManager.isConnected() || socketManager.getmSocket() == null) {
            socketManager.init()
        }

        startLocationLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val place = Autocomplete.getPlaceFromIntent(result.data!!)
                lat = (place.latLng?.latitude ?: 0.0).toString()
                lng = (place.latLng?.longitude ?: 0.0).toString()
                country = getCountry(this@Upload3dModelActivity, lat.toDouble(), lng.toDouble())
                binding.extAddress.setText(
                    getSearchLocationString(
                        this,
                        place.latLng?.latitude ?: 0.0,
                        place.latLng?.longitude ?: 0.0
                    )
                )
                binding.etSearchAddress.setText(
                    getSearchLocationString(
                        this,
                        place.latLng?.latitude ?: 0.0,
                        place.latLng?.longitude ?: 0.0
                    )
                )
                if (binding.spinnerColor.selectedItem != "Select Color" && printerType.isNotEmpty()) {
                    getPrice()
                }
            }
        }

        receiver = object : BroadcastReceiver() {
            override fun onReceive(p0: Context?, p1: Intent?) {
                if (p1?.action == "location") {
                    lat = p1.getStringExtra("lat") ?: ""
                    lng = p1.getStringExtra("lng") ?: ""
                    location = p1.getStringExtra("completeAddress") ?: ""
                    if (lat.isNotEmpty() && lng.isNotEmpty()) {
//                        location = getSearchLocationString(this@Upload3dModelActivity,lat.toDouble(),lng.toDouble())
                        country =
                            getCountry(this@Upload3dModelActivity, lat.toDouble(), lng.toDouble())
                        binding.extAddress.setText(location)
                        if (binding.spinnerColor.selectedItem != "Select Color") {
                            getPrice()
                        }
                    }
                }
            }
        }
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(receiver, IntentFilter("location"))
    }

    private fun getAddress() {
        viewModel.getAddress(this).observe(this) { value ->
            when (value.status) {
                Status.SUCCESS -> {
                    loaderDialog.dismiss()
                    when (value.data) {
                        is MyAddressResponse -> {
                            list.clear()
                            list.addAll(value.data.body!!)
                            val defaultList = list.filter { it.make_default == 1 }
                            if (defaultList.isNotEmpty()) {
                                binding.extAddress.setText(defaultList.first().address)
                                location = defaultList.first().address ?: ""
                                lat = defaultList.first().lat ?: ""
                                lng = defaultList.first().lng ?: ""
                                country = getCountry(this, lat.toDouble(), lng.toDouble())

                            }
                        }
                    }
                }

                Status.LOADING -> {
                    loaderDialog.dismiss()
                }

                Status.ERROR -> {
                    loaderDialog.dismiss()
                    showErrorAlert(this, value.message.toString())
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        /*  createNewModelView(MyApplication.currentModel)
          if (MyApplication.currentModel != null) {
              title = MyApplication.currentModel!!.title
          }*/
    }

    override fun onPause() {
        super.onPause()
        modelView?.onPause()
    }

    override fun onResume() {
        super.onResume()
        modelView?.onResume()
        getKeys()
    }

    override fun onDestroy() {
        disposables.clear()
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiver)
    }

    private fun initListener() {
        binding.apply {
            tvValue.text = value.toString()

            iv1.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }

            txtApply.setOnClickListener {
                if (txtApply.text == "Apply") {
                    if (binding.extVoucher.text.toString().isEmpty()) {
                        showErrorAlert(
                            this@Upload3dModelActivity,
                            getString(R.string.please_enter_voucher_code_1)
                        )
                        return@setOnClickListener
                    }
                    if (binding.spinnerColor.selectedItem == "Select Color") {
                        showErrorAlert(
                            this@Upload3dModelActivity,
                            getString(R.string.please_select_color_1)
                        )
                        return@setOnClickListener
                    }
                    if (binding.spinnerSeeThis.selectedItem == "How will you  use this?") {
                        showErrorAlert(
                            this@Upload3dModelActivity,
                            getString(R.string.please_select_how_will_you_use_this)
                        )
                        return@setOnClickListener
                    }
                    validateVoucher()
                } else {
                    discountPercentage = ""
                    maximumDiscount = ""
                    remainingCount = ""
                    setPrice()
                }

            }

            tvOrderTotal.setOnClickListener {
                setPopUpWindow(it)
            }

            iv2.setOnClickListener {
                etLocation.visible()
            }

            etSearchAddress.setOnClickListener {
                val intent = Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields)
                    .build(this@Upload3dModelActivity)
                startLocationLauncher.launch(intent)
            }

            extAddress.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    startActivity(
                        Intent(
                            this@Upload3dModelActivity,
                            MySavedLocationActivity::class.java
                        ).apply {
                            putExtra("from", "upload")
                        })
                }
            }

            tvSLAPrinting.setOnClickListener {
                dialogFeatureComingSoon()
            }

            tvDecrement.setOnClickListener {
                if (value > 1) {
                    value -= 1
                    tvValue.text = value.toString()
                    setPrice()
                }
            }

            tvIncrement.setOnClickListener {
                value += 1
                tvValue.text = value.toString()
                setPrice()
            }

            btnConfirmOrder.setOnClickListener {
                if (uri == null) {
                    showErrorAlert(
                        this@Upload3dModelActivity,
                        getString(R.string.please_select_model_1)
                    )
                    return@setOnClickListener
                }
               /* if (spinnerPrintMaterial.selectedItem == "Material") {
                    showErrorAlert(
                        this@Upload3dModelActivity,
                        getString(R.string.please_select_material_type_2)
                    )
                    return@setOnClickListener
                }*/
                if (spinnerColor.selectedItem == "Select Color") {
                    showErrorAlert(
                        this@Upload3dModelActivity,
                        getString(R.string.please_select_color_4)
                    )
                    return@setOnClickListener
                }
                if (binding.spinnerSeeThis.selectedItem == "How will you  use this?") {
                    showErrorAlert(
                        this@Upload3dModelActivity,
                        getString(R.string.please_select_how_will_you_use_this)
                    )
                    return@setOnClickListener
                }
                if (binding.extAddress.text.toString().isEmpty()) {
                    showErrorAlert(
                        this@Upload3dModelActivity,
                        getString(R.string.please_select_address_4)
                    )
                    return@setOnClickListener
                }
                Log.d("dsfsddsfsd", filePath)
                if (isLocationNotGermany(
                        this@Upload3dModelActivity,
                        lat.toDouble(),
                        lng.toDouble()
                    )
                ) {
                    dialogCountryNotAvailable()
                    return@setOnClickListener
                }

                if (getPreference("isLogin", false)) {
                    uploadToS3(filePath)
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(supportFragmentManager, "LoginBottomSheet")

                    /*    startActivity(Intent(this@Upload3dModelActivity, LoginActivity::class.java))
                        overridePendingTransition(R.anim.slide_in_bottom, R.anim.no_animation)
                 */
                }

            }
        }
    }

    private fun dialogFeatureComingSoon() {
        val dialogView: View =
            LayoutInflater.from(this).inflate(R.layout.dialog_feature_coming_soon, null)

        val builder = AlertDialog.Builder(this)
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

    private fun checkReadPermissionThenOpen() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED)
        ) {
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else {
            beginOpenModel()
        }
    }

    private fun beginOpenModel() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        openDocumentLauncher.launch(intent)
    }

    private fun createNewModelView(model: Model?) {
        if (model != null) {
            if (modelView != null) {
                binding.containerView.removeView(modelView)
            }
            if (model is StlModel) {
                val dimensions = model.getDimensions()
                Log.d(
                    "ModelDimensions",
                    "Width:  ${dimensions?.first}, Height: ${dimensions?.second}, Depth: ${dimensions?.third}, Volume: ${model.getVolume()}"
                )

                binding.containerView.removeView(modelView)

                if ((dimensions?.first ?: "0.0").toDouble() <= 700.toDouble() && (dimensions?.second
                        ?: "0.0").toDouble() <= 700.toDouble() && (dimensions?.third
                        ?: "0.0").toDouble() <= 700.toDouble()
                ) {
                    binding.tvLength.text =
                        "Length: " + dimensions?.third + "mm\n" + "Width: " + dimensions?.first + "mm\n" + "Height: " + dimensions?.second + "mm"
                    length = dimensions?.third ?: ""
                    width = dimensions?.first ?: ""
                    height = dimensions?.second ?: ""
                    voulme = model.getVolume()
                    facets = model.facetCount.toString()
                    calculateTime()
                    modelView = ModelSurfaceView(this, model)
                    binding.containerView.addView(modelView, 0)
                } else {
                    Log.d("fdssdgdgsdg", modelView.toString())
                    Toast.makeText(
                        applicationContext,
                        getString(R.string.drooky_does_not_yet_accept_3d_model_files_larger_than_700mm_in_dimension_please_stay_tuned),
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
            MyApplication.currentModel = null

        }

    }

    private fun beginLoadModel(uri: Uri) {
        binding.progressBar.visibility = View.VISIBLE

        disposables.add(
            Observable.fromCallable {
                var model: Model? = null
                var stream: InputStream? = null
                try {
                    val cr = applicationContext.contentResolver
                    val fileName = getFileName(cr, uri)
                    stream = if ("http" == uri.scheme || "https" == uri.scheme) {
                        val client = OkHttpClient()
                        val request: Request = Request.Builder().url(uri.toString()).build()
                        val response = client.newCall(request).execute()
                        ByteArrayInputStream(response.body!!.bytes())
                    } else {
                        cr.openInputStream(uri)
                    }
                    if (stream != null) {
                        if (!fileName.isNullOrEmpty()) {
                            model = when {
                                fileName.lowercase(Locale.ROOT).endsWith(".stl") -> {
                                    StlModel(stream)
                                }

                                fileName.lowercase(Locale.ROOT).endsWith(".obj") -> {
                                    ObjModel(stream)
                                }

                                fileName.lowercase(Locale.ROOT).endsWith(".ply") -> {
                                    PlyModel(stream)
                                }

                                else -> {
                                    // assume it's STL.
                                    StlModel(stream)
                                }
                            }
                            model.title = fileName
                        } else {
                            model = StlModel(stream)
                        }
                    }
                    MyApplication.currentModel = model
                    model!!
                } finally {
                    closeSilently(stream)
                }
            }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .doAfterTerminate {
                    binding.progressBar.visibility = View.GONE
                }
                .subscribe({
                    setCurrentModel(it)
                }, {
                    it.printStackTrace()
                    Toast.makeText(
                        applicationContext,
                        getString(R.string.open_model_error, it.message),
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                })
        )
    }

    private fun getFileName(cr: ContentResolver, uri: Uri): String? {
        if ("content" == uri.scheme) {
            val projection = arrayOf(MediaStore.MediaColumns.DISPLAY_NAME)
            ContentResolverCompat.query(
                cr,
                uri,
                projection,
                null,
                null,
                null,
                null as CancellationSignal?
            )?.use { metaCursor ->
                if (metaCursor.moveToFirst()) {
                    return metaCursor.getString(0)
                }
            }
        }
        return uri.lastPathSegment
    }

    private fun setCurrentModel(model: Model) {
        createNewModelView(model)
        title = model.title
        binding.progressBar.visibility = View.GONE
    }

    @SuppressLint("Range")
    fun getFileName(uri: Uri): String? {
        return contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME))
            } else {
                null
            }
        }
    }

    private fun setSpinnerMaterial() {
        val materialList =
            filamentList.distinctBy { it.material_type ?: "" }.map { it.material_type ?: "" }
                .sorted()
        val materialListModel =
            filamentList.distinctBy { it.material_type ?: "" }.sortedBy { it.material_type ?: "" }
        spinnerMaterialList.clear()
        spinnerMaterialList.add("Material")
        spinnerMaterialList.addAll(materialList)
        val arrayAdapter: ArrayAdapter<String> =
            ArrayAdapter(this, R.layout.select_spinner, spinnerMaterialList)
        arrayAdapter.setDropDownViewResource(R.layout.select_spinner)
        binding.spinnerPrintMaterial.adapter = arrayAdapter
        binding.spinnerPrintMaterial.dropDownVerticalOffset = 140

        val index = spinnerMaterialList.indexOfFirst { it.uppercase() == "PLA" }
        if (index != -1) {
            binding.spinnerPrintMaterial.setSelection(index)
        }
        binding.spinnerPrintMaterial.isEnabled = false
        binding.spinnerPrintMaterial.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    try {
                        val textView: View = (parent?.getChildAt(0) as View)
                        val tvSpinner = textView.findViewById<TextView>(R.id.tvSpinner)
                        if (position != 0) {
                            tvSpinner.setTextColor(
                                ContextCompat.getColorStateList(
                                    this@Upload3dModelActivity,
                                    R.color.white
                                )
                            )
                            printerType = materialListModel[position - 1].printer_type ?: ""
                        } else {
                            tvSpinner.setTextColor(
                                ContextCompat.getColorStateList(
                                    this@Upload3dModelActivity,
                                    R.color.text_color_grey
                                )
                            )
                            printerType = ""
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }


    private fun setSpinnerColor() {
        val shadeList =
            filamentList.distinctBy { it.color.toString().trim() }.map { it.color ?: "" }.sorted()
        val modelShades =
            filamentList.distinctBy { it.color.toString().trim() }.sortedBy { it.color }
        spinnerColorList.clear()
//        spinnerColorList.add("Select Color")
        spinnerColorList.addAll(shadeList)
        val arrayAdapter: ArrayAdapter<String> =
            ArrayAdapter(this, R.layout.select_spinner, spinnerColorList)
        arrayAdapter.setDropDownViewResource(R.layout.select_spinner)
        binding.spinnerColor.adapter = arrayAdapter
        binding.spinnerColor.dropDownVerticalOffset = 140

        binding.spinnerColor.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                try {
                    val textView: View = (parent?.getChildAt(0) as View)
                    val tvSpinner = textView.findViewById<TextView>(R.id.tvSpinner)

//                    if (position != 0) {
                    tvSpinner.setTextColor(
                        ContextCompat.getColorStateList(
                            this@Upload3dModelActivity,
                            R.color.white
                        )
                    )
                    weight = modelShades[position].weight_g ?: ""
                    euroPrice = modelShades[position].eur_price ?: ""
                    Log.d("dsfsgsg", weight)
                    Log.d("dsfsgsg", euroPrice)

                    if (printerType.isNotEmpty()){
                        getPrice()
                    }

                    /* } else {
                         tvSpinner.setTextColor(
                             ContextCompat.getColorStateList(
                                 this@Upload3dModelActivity,
                                 R.color.text_color_grey
                             )
                         )
                         weight = ""
                         euroPrice = ""
                     }*/
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setSee() {
        val seeList = ArrayList<String>()
        seeList.add("How will you use this?")
        seeList.add("Everyday Indoor Use")
        seeList.add("Functional Parts & Prototypes")
        seeList.add("Heavy Duty & Outdoor Use")
//        seeList.add("High-Res Miniatures & Models")
        val arrayAdapter: ArrayAdapter<String> =
            ArrayAdapter(this, R.layout.select_spinner, seeList)
        arrayAdapter.setDropDownViewResource(R.layout.select_spinner)
        binding.spinnerSeeThis.adapter = arrayAdapter
        binding.spinnerSeeThis.dropDownVerticalOffset = 140

        binding.spinnerSeeThis.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    try {
                        val textView: View = (parent?.getChildAt(0) as View)
                        val tvSpinner = textView.findViewById<TextView>(R.id.tvSpinner)


                        if (position == 1) {
                            infill = "20%"
                            printMaterial = "PLA"
                            printerType = "FDM"
                        } else if (position == 2) {
                            infill = "20%"
                            printMaterial = "PETG"
                            printerType = "FDM"


                        } else if (position == 3) {
                            infill = "30%"
                            printMaterial = "ASA"
                            printerType = "FDM"

                        } else if (position == 4) {
                            infill = "100%"
                            printMaterial = "Regular Resin"
                            printerType = "SLA"

                        }

                        if (position == 0) {
                            tvSpinner.setTextColor(
                                ContextCompat.getColorStateList(
                                    this@Upload3dModelActivity,
                                    R.color.text_color_grey
                                )
                            )
                            infill = ""
                            printMaterial = ""
                            printerType = ""
                        } else {
                            tvSpinner.setTextColor(
                                ContextCompat.getColorStateList(
                                    this@Upload3dModelActivity,
                                    R.color.white
                                )
                            )

                            getPrice()
                        }


                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun getFilamentList() {
        viewModel.getFilamentList(this).observe(this) { value ->
            when (value.status) {
                Status.SUCCESS -> {
                    loaderDialog.dismiss()
                    when (value.data) {
                        is FilamentListResponse -> {
                            val res = value.data
                            filamentList.clear()
                            filamentList.addAll(res.body ?: ArrayList())
//                            setSpinnerMaterial()
                            setSpinnerColor()
                            setSee()
                        }
                    }
                }

                Status.LOADING -> {
                    loaderDialog.show()
                }

                Status.ERROR -> {
                    loaderDialog.dismiss()
                    showErrorAlert(this, value.message.toString())
                }
            }
        }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is BookingResponse -> {
                        val res = value.data
                        bookingId = res.body?.id.toString()
                        stripePayment(res.body?.id.toString())
                    }

                    is StripePaymentResponse -> {
                        val res = value.data
                        PaymentConfiguration.init(
                            applicationContext,
                            res.body?.publishKey ?: ""
                        )
                        onPayClicked(
                            res.body?.paymentIntent?.client_secret.toString(),
                            res.body?.customer_id.toString(),
                            res.body?.ephemeralKey?.secret.toString()
                        )
                    }

                    is DiscountResponse -> {
                        val res = value.data
                        discountPercentage = res.body?.discount_percentage.toString()
                        maximumDiscount = res.body?.maximum_discount.toString()
                        remainingCount = res.body?.remaining_person_count.toString()

                        setPrice()

                    }
                }
            }

            Status.LOADING -> {
                loaderDialog.show()
            }

            Status.ERROR -> {
                loaderDialog.dismiss()
                showErrorAlert(this, value.message.toString())
            }
        }
    }

    private fun stripePayment(id: String) {
        val map = HashMap<String, String>()
        map["base_amount"] = basePrice.toString()
        map["booking_id"] = id
        if (discountAmount != 0.0) {
            val addDiscountWithTotal = totalPrice + discountAmount
            map["amount"] = String.format(Locale.US, "%.2f", addDiscountWithTotal)
        } else {
            map["amount"] = totalPrice.toString()
        }
        viewModel.stripePayment(map, this).observe(this, this)
    }

    private fun getPrice() {
        val map = HashMap<String, String>()
        map["length"] = length
        map["width"] = width
        map["volume"] = voulme
        map["height"] = height
        map["facets"] = facets
        map["country"] = country
        map["infill"] = infill
        map["filamentweight"] = weight
        map["eur_price"] = euroPrice

        viewModel.getPrice(map, this).observe(this) { value ->
            when (value.status) {
                Status.SUCCESS -> {
                    loaderDialog.dismiss()
                    when (value.data) {
                        is CalculaterPriceResponse -> {
                            val res = value.data
                            val formatter = DecimalFormat("#.##", decimalFormatSymbols)
                            basePrice = formatter.format(res.body?.basePrice ?: 0.0).toDouble()
                            baseIntialPrice =
                                formatter.format(res.body?.basePrice ?: 0.0).toDouble()
                            taxRate = res.body?.taxRate ?: 0
                            shippingFee = formatter.format(res.body?.shippingFee ?: 0.0).toDouble()
                            initialShippingFee =
                                formatter.format(res.body?.shippingFee ?: 0.0).toDouble()
                            totalPrice = formatter.format(res.body?.totalPrice ?: 0.0).toDouble()
                            initialTotalPrice =
                                formatter.format(res.body?.totalPrice ?: 0.0).toDouble()
                            setPrice()

                        }
                    }
                }

                Status.LOADING -> {
                    loaderDialog.show()
                }

                Status.ERROR -> {
                    loaderDialog.dismiss()
                    showErrorAlert(this, value.message.toString())
                }
            }
        }
    }

    private fun setPrice() {
        val formatter = DecimalFormat("#.##", decimalFormatSymbols)
        val count = binding.tvValue.text.toString().toInt()
        basePrice = baseIntialPrice * count
        shippingFee = formatter.format(initialShippingFee * count).toDouble()
        var finalTotalAmountWithShippingFee = 0.0
        var finalDiscountWithTax = 0.0
        if (discountPercentage.isNotEmpty()) {

            val discount = (basePrice * discountPercentage.toDouble()) / 100
            val finalDiscount =
                if (discount > maximumDiscount.toDouble()) maximumDiscount.toDouble() else discount
            val finalDiscountAfterApplying = basePrice - finalDiscount
            finalDiscountWithTax = (finalDiscountAfterApplying * (taxRate.toDouble() / 100))
            finalTotalAmountWithShippingFee =
                formatter.format(finalDiscountAfterApplying + finalDiscountWithTax + shippingFee)
                    .toDouble()
            binding.txtApply.text = "Remove"
            binding.extVoucher.isEnabled = false
            discountAmount = finalDiscount

        } else {
            finalDiscountWithTax = (basePrice * (taxRate.toDouble() / 100))
            finalTotalAmountWithShippingFee =
                formatter.format(basePrice + finalDiscountWithTax + shippingFee).toDouble()
            binding.txtApply.text = "Apply"
            binding.extVoucher.setText("")
            binding.extVoucher.isEnabled = true
            discountAmount = 0.0
        }

        taxAmount = formatter.format(finalDiscountWithTax).toDouble()
        totalPrice = finalTotalAmountWithShippingFee
        binding.tvOrderTotal.text = buildString {
            append("€")
            append(String.format(Locale.US, "%.2f", finalTotalAmountWithShippingFee))
        }
    }


    private fun validateVoucher() {
        val map = HashMap<String, String>()
        map["voucher_code"] = binding.extVoucher.text.toString().trim()

        viewModel.validateVoucher(map, this).observe(this, this)
    }

    private fun calculateTime() {
        val map = HashMap<String, String>()
        map["length"] = length
        map["width"] = width
        map["height"] = height
        map["facets"] = facets

        viewModel.calculateTime(map, this).observe(this) { value ->
            when (value.status) {
                Status.SUCCESS -> {
                    loaderDialog.dismiss()
                    when (value.data) {
                        is CalculateTimeResponse -> {
                            val res = value.data
//                           val days =  calculateDaysFromMinutes(res.body?.predictPrintTime ?: 0.0)
                            val days = convertSeconds((res.body?.predictPrintTime ?: 0.0).toInt())
//                            val roundDays = roundToNextHigherInteger(days)
                            if (days == "0") {
                                binding.tvDeliveryTime.text = buildString {
                                    append("3 Days")
                                }
                            } else {
                                binding.tvDeliveryTime.text = buildString {
                                    append((days.toInt() + 2).toString() + " Days")
                                }
                            }
                        }
                    }
                }

                Status.LOADING -> {
                    loaderDialog.dismiss()
                }

                Status.ERROR -> {
                    loaderDialog.dismiss()
                    showErrorAlert(this, value.message.toString())
                }
            }
        }
    }

    private fun uploadToS3(filePath: String) {
        val awsCredentials = BasicAWSCredentials(accessKey, secretKey)
        val s3Client = AmazonS3Client(awsCredentials)

        val file = File(filePath)
        Log.d("FileCheck", "File exists: ${file.exists()}, Path: ${file.absolutePath}")
        if (!file.exists()) {
            Log.e("FileError", "File not found at path: $filePath")
            return
        }

        loaderDialog.show()

        // Use Coroutine for background threading
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val putObjectRequest = PutObjectRequest(bucketName, file.name, file)

                // Optional: Add metadata
                val metadata = ObjectMetadata()
                metadata.contentType = "model/stl"
                putObjectRequest.metadata = metadata

                // Upload file
                s3Client.putObject(putObjectRequest)

                // Update UI on the main thread
                withContext(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    createBooking()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    Log.e("UploadError", "Exception during S3 upload", e)
                }
            }
        }
    }

    /* private fun uploadToS3(filePath: String) {
         val identityPoolId = "us-east-1:12345678-abcd-1234-cdef-567890abcdef" // Replace with your Cognito Identity Pool ID
         val bucketName = "3dupload-storage" // Replace with your S3 bucket name
         val region = Regions.US_EAST_1 // Change based on your AWS region

         val credentialsProvider = CognitoCachingCredentialsProvider(
             applicationContext,
             identityPoolId,
             region
         )

         val s3Client = AmazonS3Client(credentialsProvider)
         val transferUtility = TransferUtility.builder()
             .context(applicationContext)
             .s3Client(s3Client)
             .build()

         val file = File(filePath)
         Log.d("FileCheck", "File exists: ${file.exists()}, Path: ${file.absolutePath}")

         if (!file.exists()) {
             Log.e("FileError", "File not found at path: $filePath")
             return
         }

         loaderDialog.show()

         CoroutineScope(Dispatchers.IO).launch {
             try {
                 val observer: TransferObserver = transferUtility.upload(bucketName, file.name, file)

                 observer.setTransferListener(object : TransferListener {
                     override fun onStateChanged(id: Int, state: TransferState?) {
                         if (state == TransferState.COMPLETED) {
                             CoroutineScope(Dispatchers.Main).launch {
                                 loaderDialog.dismiss()
                                 createBooking()
                             }
                             Log.d("UploadSuccess", "File uploaded successfully!")
                         } else if (state == TransferState.FAILED) {
                             Log.e("UploadError", "File upload failed!")
                             loaderDialog.dismiss()
                         }
                     }

                     override fun onProgressChanged(id: Int, bytesCurrent: Long, bytesTotal: Long) {
                         val progress = (bytesCurrent.toFloat() / bytesTotal.toFloat()) * 100
                         Log.d("UploadProgress", "Progress: $progress%")
                     }

                     override fun onError(id: Int, ex: Exception?) {
                         Log.e("UploadError", "Error during upload", ex)
                         loaderDialog.dismiss()
                     }
                 })
             } catch (e: Exception) {
                 withContext(Dispatchers.Main) {
                     loaderDialog.dismiss()
                     Log.e("UploadError", "Exception during S3 upload", e)
                 }
             }
         }
     }
 */

    private fun createBooking() {
        val map = HashMap<String, String>()
        map["user_id"] = getPreference("uid", "")
        map["image"] = filename
        map["print_material"] = printMaterial
        map["color"] = binding.spinnerColor.selectedItem.toString()
        map["facets"] = facets
        map["layer_height"] = "0.2"
        map["infill"] = infill
        map["perimters"] = ""
        map["solid_layer_top"] = ""
        map["solid_layer_bottom"] = ""
        map["infill_pattern"] = ""
        map["length"] = length
        map["height"] = height
        map["weight"] = width
        map["print_quantity"] = binding.tvValue.text.toString().trim()
        map["address"] = location
        map["printer_type"] = printerType
        map["base_amount"] = basePrice.toString()
        map["lat"] = lat
        map["lng"] = lng
        map["voucher_code"] = binding.extVoucher.text.toString().trim()
        if (discountAmount != 0.0) {
            val addDiscountWithTotal = totalPrice + discountAmount
            map["amount"] = String.format(Locale.US, "%.2f", addDiscountWithTotal)
        } else {
            map["amount"] = totalPrice.toString()
        }
        map["discount_price"] = discountAmount.toString()

        for ((key, value) in map) {
            println("Key: $key, Value: $value")
            Log.d("createeBooking", "createBooking: " + key + " value: " + value)

        }
        viewModel.createBooking(map, this).observe(this, this)
    }

    private fun onPayClicked(
        paymentIntentClientSecret: String,
        customer_id: String,
        ephemeralKey: String
    ) {
        val configuration = PaymentSheet.Configuration(
            "Drooky",
            PaymentSheet.CustomerConfiguration(customer_id, ephemeralKey),
        )
        paymentSheet.presentWithPaymentIntent(paymentIntentClientSecret, configuration)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun onPaymentSheetResult(paymentResult: PaymentSheetResult) {
        when (paymentResult) {
            is PaymentSheetResult.Completed -> {

                val orderId = printerType + getCurrentDate() + getRandomAlphabetPair() + bookingId
                val jsonObject = JSONObject()
                jsonObject.put("user_id", getPreference("uid", ""))
                jsonObject.put("image", filename)
                jsonObject.put("print_material", printMaterial)
                jsonObject.put("color", binding.spinnerColor.selectedItem.toString())
                jsonObject.put("facets", facets)
                jsonObject.put("layer_height", "0.2")
                jsonObject.put("infill", infill)
                jsonObject.put("perimters", "")
                jsonObject.put("solid_layer_top", "")
                jsonObject.put("solid_layer_bottom", "")
                jsonObject.put("infill_pattern", "")
                jsonObject.put("length", length)
                jsonObject.put("height", height)
                jsonObject.put("weight", width)
                jsonObject.put("print_quantity", binding.tvValue.text.toString().trim())
                jsonObject.put("address", location)
                jsonObject.put("printer_type", printerType)
                jsonObject.put("booking_id", bookingId)
                jsonObject.put("base_amount", basePrice.toString())
                jsonObject.put("shipping", shippingFee.toString())
                jsonObject.put("tax", taxAmount.toString())
                jsonObject.put("order_id", orderId)
                if (discountAmount != 0.0) {
                    val addDiscountWithTotal = totalPrice + discountAmount
                    Log.d("dsdgsga", addDiscountWithTotal.toString())
                    jsonObject.put("amount", String.format(Locale.US, "%.2f", addDiscountWithTotal))
                } else {
                    jsonObject.put("amount", totalPrice.toString())
                }
                jsonObject.put("lat", lat)
                jsonObject.put("lng", lng)
                jsonObject.put("voucher_code", binding.extVoucher.text.toString())
                jsonObject.put("discount_price", discountAmount)

                Log.d("fsgdfgdfhdfh", jsonObject.toString())
                socketManager.sendBookingRequest(jsonObject)
                finish()
            }

            is PaymentSheetResult.Canceled -> {
                Log.i("Payment failed", "Payment canceled!")
            }

            is PaymentSheetResult.Failed -> {
                Log.d("dfbdsfsdfg", paymentResult.error.localizedMessage.toString())
                showErrorAlert(
                    this,
                    "Payment failed " + paymentResult.error.localizedMessage.toString()
                )
            }
        }
    }


    private fun setPopUpWindow(
        view1: View
    ) {
        val inflater = LayoutInflater.from(this)
        val contentView = inflater.inflate(R.layout.price_information_menu, null)

        val tvBasePrice = contentView.findViewById<TextView>(R.id.tvBasePrice)
        val tvTaxPrice = contentView.findViewById<TextView>(R.id.tvTaxPrice)
        val tvShippingFee = contentView.findViewById<TextView>(R.id.tvShippingFee)
        val tvCouponDiscount = contentView.findViewById<TextView>(R.id.tvCouponDiscount)

        tvBasePrice.text = buildString {
            append("€")
            append(basePrice)
        }
        tvTaxPrice.text = buildString {
            append("€")
            append(taxAmount)
        }
        tvShippingFee.text = buildString {
            append("€")
            append(shippingFee)
        }

        tvCouponDiscount.text = buildString {
            append("€")
            append(discountAmount)
        }


        val balloon = Balloon.Builder(baseContext)
            .setArrowSize(20)
            .setArrowOrientation(ArrowOrientation.BOTTOM)
            .setArrowPosition(0.9f)
            .setCornerRadius(16f)
            .setMarginLeft(8)
            .setMarginRight(8)
            .setBackgroundColor(ContextCompat.getColor(this, android.R.color.black))
            .setBalloonAnimation(BalloonAnimation.CIRCULAR)
            .setLifecycleOwner(this)
            .setLayout(contentView)
            .build()

        balloon.bodyWindow.isOutsideTouchable = true

        balloon.showAlignTop(view1)
    }


    private fun dialogCountryNotAvailable() {
        val dialogView: View =
            LayoutInflater.from(this).inflate(R.layout.dialog_feature_coming_soon, null)

        val builder = AlertDialog.Builder(this)
            .setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val descText = dialogView.findViewById<TextView>(R.id.tvHeading)
        descText.text =
            getString(R.string.oops_drooky_is_not_yet_available_in_your_country_we_re_coming_soon)

        dialog.show()

        val width = (resources.displayMetrics.widthPixels * 0.66).toInt()
        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

        dialogView.findViewById<TextView>(R.id.tvConfirm).setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun getKeys() {
        viewModel.getKeys(this).observe(this) { value ->
            when (value.status) {
                Status.SUCCESS -> {
                    when (value.data) {
                        is KeysResponse -> {
                            val res = value.data
                            val decodedObj = decodeBody(res.body.toString())

                            accessKey = decodedObj.getString("accessKeyId")
                            secretKey = decodedObj.getString("secretAccessKey")
                            region = decodedObj.getString("region")
                            bucketName = decodedObj.getString("bucket")
                        }
                    }
                }

                Status.LOADING -> {
                }

                Status.ERROR -> {
                    showErrorAlert(this, value.message.toString())
                }
            }
        }
    }

    fun decodeBody(encodedBody: String): JSONObject {
        // Decode from Base64
        val decodedBytes = Base64.decode(encodedBody, Base64.DEFAULT)
        val decodedString = String(decodedBytes, Charsets.UTF_8)

        // Convert to JSONObject
        return JSONObject(decodedString)
    }

//    private fun dialogFeatureComingSoon() {
//        val dialog = Dialog(this)
//        dialog.setContentView(R.layout.dialog_feature_coming_soon)
//        dialog.setCancelable(true)
//        dialog.setCanceledOnTouchOutside(false)
//        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
//        dialog.window!!.setGravity(Gravity.CENTER)
//
//        val confirm: TextView = dialog.findViewById(R.id.tvConfirm)
//
//        val width = (resources.displayMetrics.widthPixels * 0.66).toInt()
//        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
//
//        confirm.setOnClickListener {
//            dialog.dismiss()
//        }
//        dialog.show()
//    }
}