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
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.live.drooky.R
import com.live.drooky.databinding.ActivityAddAddressBinding
import com.live.drooky.databinding.ActivityAddressBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.LocationUpdateUtility
import com.live.drooky.utils.getCity
import com.live.drooky.utils.getCountry
import com.live.drooky.utils.getPostalCode
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.getState
import com.live.drooky.utils.getStreet
import com.live.drooky.utils.savePreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AddressActivity : LocationUpdateUtility(), Observer<Resource<Any>> {

    private lateinit var binding : ActivityAddressBinding
    private var fields = listOf(Place.Field.LAT_LNG, Place.Field.ADDRESS, Place.Field.ID, Place.Field.NAME)
    private var latitude = 30.7333
    private var longitude = 76.7794
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    private lateinit var startLocationLauncher: ActivityResultLauncher<Intent>

    override fun updatedLatLng(lat: Double?, lng: Double?) {
        latitude = lat ?: 0.0
        longitude = lng ?: 0.0

        binding.etStreetName.setText(getStreet(this,latitude,longitude))
        binding.etState.setText(getState(this,latitude,longitude))
        binding.etCity.setText(getCity(this,latitude,longitude))
        binding.etCountry.setText(getCountry(this,latitude,longitude))
        binding.etPostalCode.setText(getPostalCode(this,latitude,longitude))
        stopLocationUpdates()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddressBinding.inflate(layoutInflater)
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

        getPrimaryAddress()

        initListener()
        startLocationLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val place = Autocomplete.getPlaceFromIntent(result.data!!)
                latitude = place.latLng?.latitude ?: 0.0
                longitude = place.latLng?.longitude ?: 0.0
                binding.etStreetName.setText(getStreet(this,latitude,longitude))
                binding.etState.setText(getState(this,latitude,longitude))
                binding.etCity.setText(getCity(this,latitude,longitude))
                binding.etCountry.setText(getCountry(this,latitude,longitude))
                binding.etPostalCode.setText(getPostalCode(this,latitude,longitude))
            }
        }
        initListener()
    }

    private fun initListener() {
        binding.apply {
            etAddress.setOnClickListener {
                val intent = Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields)
                    .build(this@AddressActivity)
                startLocationLauncher.launch(intent)
            }

            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

            btnUpdate.setOnClickListener {

                if (binding.etStreetName.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddressActivity,
                        getString(R.string.please_select_street_name_1))
                    return@setOnClickListener
                }

                if (binding.etCity.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddressActivity, getString(R.string.please_enter_city_1))
                    return@setOnClickListener
                }

                if (binding.etCountry.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddressActivity, getString(R.string.please_select_country_1))
                    return@setOnClickListener
                }

                if (binding.etPostalCode.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@AddressActivity,
                        getString(R.string.please_enter_postal_code_1))
                    return@setOnClickListener
                }

                val map = HashMap<String,String>()

                map["location"] = etStreetName.text.toString().trim()
                map["city"] = etCity.text.toString().trim()
                map["state"] = etState.text.toString().trim()
                map["zipcode"] = etPostalCode.text.toString().trim()
                map["street_name"] = etStreetName.text.toString().trim()
                map["country"] = etCountry.text.toString().trim()
                map["lat"] = latitude.toString()
                map["lng"] = longitude.toString()

                viewModel.updateLocation(map,this@AddressActivity).observe(this@AddressActivity,this@AddressActivity)
            }

            etCountry.setOnClickListener {
                ccp.launchCountrySelectionDialog()
            }
            ccp.setOnCountryChangeListener {
                etCountry.setText(ccp.selectedCountryName)
            }
            ivLoc.setOnClickListener{
                getLiveLocation(this@AddressActivity)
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
                        savePreference("primary_street_address",binding.etStreetName.text.toString())
                        savePreference("primary_city_address",binding.etCity.text.toString())
                        savePreference("primary_state_address",binding.etState.text.toString())
                        savePreference("primary_country_address",binding.etCountry.text.toString())
                        savePreference("primary_postal_address",binding.etPostalCode.text.toString())
                        savePreference("primary_lat_address",latitude.toString())
                        savePreference("primary_lng_address",longitude.toString())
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

    private fun getPrimaryAddress(){
        binding.etStreetName.setText(getPreference("primary_street_address",""))
        binding.etCity.setText(getPreference("primary_city_address",""))
        binding.etState.setText(getPreference("primary_state_address",""))
        binding.etCountry.setText(getPreference("primary_country_address",""))
        binding.etPostalCode.setText(getPreference("primary_postal_address",""))
        if (getPreference("primary_lat_address","0.0").isNotEmpty()){
            latitude = (getPreference("primary_lat_address","0.0")).toString().toDouble()
        }
        if (getPreference("primary_lng_address","0.0").isNotEmpty()){
            longitude = (getPreference("primary_lng_address","0.0")).toString().toDouble()
        }
    }
}