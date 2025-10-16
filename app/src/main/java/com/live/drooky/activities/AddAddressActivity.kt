package com.live.drooky.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.hbb20.CountryCodePicker
import com.live.drooky.R
import com.live.drooky.databinding.ActivityAddAddressBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.MyAddressResponse
import com.live.drooky.model.NearBySupplierResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.LocationUpdateUtility
import com.live.drooky.utils.getCity
import com.live.drooky.utils.getCompleteAddressFromLatLngAsString
import com.live.drooky.utils.getCountry
import com.live.drooky.utils.getPostalCode
import com.live.drooky.utils.getStreet
import com.live.drooky.utils.resizeMarkerIcon
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ln

@AndroidEntryPoint
class AddAddressActivity : LocationUpdateUtility(), Observer<Resource<Any>> {

    private lateinit var binding : ActivityAddAddressBinding
    private var fields = listOf(Place.Field.LAT_LNG, Place.Field.ADDRESS, Place.Field.ID, Place.Field.NAME)
    private var latitude = 30.7333
    private var longitude = 76.7794
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    private var model : MyAddressResponse.Body? = null
    private lateinit var startLocationLauncher: ActivityResultLauncher<Intent>
    override fun updatedLatLng(lat: Double?, lng: Double?) {
        latitude = lat ?: 0.0
        longitude = lng ?: 0.0

        binding.etStreetName.setText(getStreet(this,latitude,longitude))
        binding.etCity.setText(getCity(this,latitude,longitude))
        binding.etCountry.setText(getCountry(this,latitude,longitude))
        binding.etPostalCode.setText(getPostalCode(this,latitude,longitude))
        stopLocationUpdates()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAddressBinding.inflate(layoutInflater)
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
                bottom = view.paddingBottom+10,
                right = systemBars.right,
                top = systemBars.top
            )
            insets
        }
        Places.initialize(this, getString(R.string.map_key))
        loaderDialog = LoaderDialog(this)
        model = intent.getSerializableExtra("model") as? MyAddressResponse.Body

        setData()

        initListener()
        startLocationLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val place = Autocomplete.getPlaceFromIntent(result.data!!)
                latitude = place.latLng?.latitude ?: 0.0
                longitude = place.latLng?.longitude ?: 0.0
                binding.etStreetName.setText(getStreet(this,latitude,longitude))
                binding.etCity.setText(getCity(this,latitude,longitude))
                binding.etCountry.setText(getCountry(this,latitude,longitude))
                binding.etPostalCode.setText(getPostalCode(this,latitude,longitude))
            }
        }
    }

    private fun setData() {
        with(binding){
            model?.let {
                etLocationName.setText(it.address)
                etStreetName.setText(it.street_name)
                etHouseNo.setText(it.house_number)
                etCity.setText(it.city)
                etCountry.setText(it.country)
                etPostalCode.setText(it.postal_code)
                cbTerms.isChecked = it.make_default == 1
            }
        }
    }

    private fun initListener() {
        binding.apply {
            etSearchAddress.setOnClickListener {
                val intent = Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields)
                    .build(this@AddAddressActivity)
                startLocationLauncher.launch(intent)
            }
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

            btnSave.setOnClickListener {

                if (binding.etStreetName.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddAddressActivity,
                        getString(R.string.please_select_street_name))
                    return@setOnClickListener
                }

                if (binding.etHouseNo.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddAddressActivity,
                        getString(R.string.please_enter_house_number))
                    return@setOnClickListener
                }
                if (binding.etCity.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddAddressActivity, getString(R.string.please_enter_city))
                    return@setOnClickListener
                }

                if (binding.etCountry.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddAddressActivity,
                        getString(R.string.please_select_country))
                    return@setOnClickListener
                }

                if (binding.etPostalCode.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddAddressActivity,
                        getString(R.string.please_enter_postal_code))
                    return@setOnClickListener
                }

                val map = HashMap<String,String>()

                if (etLocationName.text.toString().trim().isEmpty()){
                    map["address"] = etStreetName.text.toString().trim()
                }else{
                    map["address"] = etLocationName.text.toString().trim()
                }
                map["house_number"] = etHouseNo.text.toString().trim()
                map["city"] = etCity.text.toString().trim()
                map["postal_code"] = etPostalCode.text.toString().trim()
                map["street_name"] = etStreetName.text.toString().trim()
                map["country"] = etCountry.text.toString().trim()
                map["lat"] = latitude.toString()
                map["lng"] = longitude.toString()
                map["make_default"] = if (cbTerms.isChecked) "1" else "0"

                if (model != null) {
                    map["address_id"] = model!!.id.toString()
                    viewModel.editAddress(map,this@AddAddressActivity).observe(this@AddAddressActivity,this@AddAddressActivity)
                }else{
                    viewModel.addAddress(map,this@AddAddressActivity).observe(this@AddAddressActivity,this@AddAddressActivity)
                }
            }

            etCountry.setOnClickListener {
                ccp.launchCountrySelectionDialog()
            }
            ccp.setOnCountryChangeListener {
                etCountry.setText(ccp.selectedCountryName)
            }
            ivLoc.setOnClickListener{
                getLiveLocation(this@AddAddressActivity)
            }
        }
    }


    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is CommonResponse -> {
                        showMessageAlert(this, value.data.msg ?: "")
                        lifecycleScope.launch {
                            delay(700)
                            onBackPressedDispatcher.onBackPressed()
                        }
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