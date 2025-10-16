package com.live.drooky.fragment

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.live.drooky.R
import com.live.drooky.activities.MainActivity
import com.live.drooky.activities.MySavedLocationActivity
import com.live.drooky.activities.Upload3dModelActivity
import com.live.drooky.adapter.CartMainAdapter
import com.live.drooky.databinding.FragmentCartBinding
import com.live.drooky.model.CartListResponse
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.OrderPaymentResponse
import com.live.drooky.model.PlaceOrderResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.getCountry
import com.live.drooky.utils.getCurrentDate
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.getRandomAlphabetPair
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.utils.stringDoubleDigitFormat
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CartFragment : AppCompatActivity(), Observer<Resource<Any>> {
    private lateinit var binding: FragmentCartBinding
    private var from = ""
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog: LoaderDialog
    val cartList = ArrayList<CartListResponse.Body>()
    var cartAdapter: CartMainAdapter? = null
    var allSelected = false
    private lateinit var startLocationLauncher: ActivityResultLauncher<Intent>
    private var latitude = 0.0
    private var longitude = 0.0
    private var totalAmount = 0.0
    private var address = ""
    private var bookingIds = ""
    private var fields =
        listOf(Place.Field.LAT_LNG, Place.Field.ADDRESS, Place.Field.ID, Place.Field.NAME)
    private lateinit var paymentSheet: PaymentSheet
    private lateinit var receiver: BroadcastReceiver

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentCartBinding.inflate(layoutInflater)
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
                bottom =  systemBars.bottom,
                right = systemBars.right,
                top = systemBars.top
            )
            insets
        }
        Places.initialize(this, getString(R.string.map_key))
        paymentSheet = PaymentSheet(this, ::onPaymentSheetResult)
        from = intent.getStringExtra("from") ?: ""
        loaderDialog = LoaderDialog(this)

        setCartAdapter()
        getCart()
        initListener()

        receiver = object : BroadcastReceiver() {
            override fun onReceive(p0: Context?, p1: Intent?) {
                if (p1?.action == "location") {
                    latitude = (p1.getStringExtra("lat") ?: "0.0").toDouble()
                    longitude = (p1.getStringExtra("lng") ?: "0.0").toDouble()
                    address = p1.getStringExtra("completeAddress") ?: ""
                    binding.etAddress.setText(address)
                }
            }
        }
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(receiver, IntentFilter("location"))
    }

    private fun setCartAdapter() {
        cartAdapter = CartMainAdapter(this, cartList)
        binding.rvOuterCart.adapter = cartAdapter
    }

    private fun initListener() {
        with(binding) {

            startLocationLauncher = registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val place = Autocomplete.getPlaceFromIntent(result.data!!)
                    latitude = place.latLng?.latitude ?: 0.0
                    longitude = place.latLng?.longitude ?: 0.0
                    binding.etAddress.setText(place.address)
                    address = place.address ?: ""
                }
            }

            etAddress.setOnClickListener {
                if (getPreference("isLogin",false)){
                    startActivity(Intent(this@CartFragment, MySavedLocationActivity::class.java).apply {
                        putExtra("from","upload")
                    })
                }

               /* val intent = Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields)
                    .build(this@CartFragment)
                startLocationLauncher.launch(intent)*/
            }

            btnUploadModels1.setOnClickListener {
                startActivity(Intent(this@CartFragment, Upload3dModelActivity::class.java))
            }

            btnUploadModels.setOnClickListener {
                startActivity(Intent(this@CartFragment, Upload3dModelActivity::class.java))
            }

            ivDel.setOnClickListener {
                dialogDeleteCart()
            }
            ivSeletecdAll.setOnClickListener {
                if (allSelected) {
                    allSelected = false
                    ivSeletecdAll.setImageResource(R.drawable.unseletected_radio)
                    cartList.forEach {
                        it.isSelected = false
                        it.cartDetail?.forEach { cart ->
                            cart.isSelected = false
                        }
                    }
                    cartAdapter?.notifyDataSetChanged()
                } else {
                    allSelected = true
                    ivSeletecdAll.setImageResource(R.drawable.selected_radio)
                    cartList.forEach {
                        it.isSelected = true
                        it.cartDetail?.forEach { cart ->
                            cart.isSelected = true
                        }
                    }
                    cartAdapter?.notifyDataSetChanged()
                }

            }

            ivBack.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
            btnCheckout.setOnClickListener {
                if (address.isEmpty()) {
                    showErrorAlert(this@CartFragment, getString(R.string.please_select_address_4))
                    return@setOnClickListener
                }
                placeOrder()
                /* startActivity(Intent(this@CartFragment, MainActivity::class.java).apply {
                 })
                 finishAffinity()*/
            }

            cvGetStarted.setOnClickListener {
                startActivity(Intent(this@CartFragment, MainActivity::class.java).apply {
//                    putExtra("from", "1")
                })
                finishAffinity()
            }

        }
    }

    private fun dialogDeleteCart() {
        val dialogView: View =
            LayoutInflater.from(this).inflate(R.layout.dialog_delete_product, null)

        val builder = AlertDialog.Builder(this).setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()
        val width = (resources.displayMetrics.widthPixels * 0.66).toInt()
        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialogView.findViewById<TextView>(R.id.tvConfirm).setOnClickListener {
            dialog.dismiss()
            val selectedList = cartList.flatMap { it.cartDetail.orEmpty() }.filter { it.isSelected }
            if (selectedList.isEmpty()) {
                showErrorAlert(this, "Please select cart item")
                return@setOnClickListener
            }
            val selectedIds = selectedList.map { it.id }

            val map = HashMap<String, String>()
            map["cart_id"] = selectedIds.joinToString(",")
            viewModel.deleteCart(map, this).observe(this) { value ->
                when (value.status) {
                    Status.SUCCESS -> {
                        loaderDialog.dismiss()
                        when (value.data) {
                            is CommonResponse -> {
                                val selectedIds = selectedList.map { it.id }
                                val newList = cartList.map { supplier ->
                                    supplier.copy(
                                        cartDetail = ArrayList(
                                            supplier.cartDetail.orEmpty()
                                                .filterNot { it.id in selectedIds }
                                        )
                                    )
                                }.filter { it.cartDetail?.isNotEmpty() == true }

                                cartList.clear()
                                cartList.addAll(newList)

                                if (cartList.isEmpty()) {
                                    binding.llUploadModel.visible()
                                    binding.llEmpty.visible()
                                    binding.llUploadModel1.gone()
                                    binding.rvOuterCart.gone()
                                    binding.rlCart.gone()
                                    binding.tlAddress.gone()
                                } else {
                                    binding.llUploadModel.gone()
                                    binding.llEmpty.gone()
                                    binding.llUploadModel1.visible()
                                    binding.rvOuterCart.visible()
                                    binding.rlCart.visible()
                                    binding.tlAddress.visible()

                                }
                                cartAdapter?.notifyDataSetChanged()

                                calculatePrice()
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

        dialogView.findViewById<TextView>(R.id.tvCancel).setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun getCart() {
        viewModel.cartList(this).observe(this, this)
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is CartListResponse -> {
                        val res = value.data
                        cartList.clear()
                        cartList.addAll(res.body ?: ArrayList())

                        if (cartList.isEmpty()) {
                            binding.llUploadModel.visible()
                            binding.llEmpty.visible()
                            binding.llUploadModel1.gone()
                            binding.rvOuterCart.gone()
                            binding.rlCart.gone()
                            binding.tlAddress.gone()

                        } else {
                            binding.llUploadModel.gone()
                            binding.llEmpty.gone()
                            binding.llUploadModel1.visible()
                            binding.rvOuterCart.visible()
                            binding.rlCart.visible()
                            binding.tlAddress.visible()

                        }
                        cartAdapter?.notifyDataSetChanged()
                        calculatePrice()
                    }

                    is PlaceOrderResponse -> {
                        val res = value.data
                        bookingIds = res.body?.joinToString(",") ?: ""
                        val map = HashMap<String, String>()
                        map["amount"] = totalAmount.toString()
                        map["booking_id"] = bookingIds
                        viewModel.orderPayment(map, this).observe(this, this)

                    }

                    is OrderPaymentResponse -> {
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

                    is CommonResponse -> {
                        val res = value.data
                        lifecycleScope.launch {
                            showMessageAlert(this@CartFragment, res.msg.toString())
                            delay(800)
                            startActivity(Intent(this@CartFragment, MainActivity::class.java))
                            finishAffinity()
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

    private fun calculatePrice() {
        totalAmount = cartList
            .flatMap { it.cartDetail.orEmpty() }
            .sumOf { (it.amount ?: 0.0).toString().toDouble() }

        binding.tvSubTotal.text = buildString {
            append("€")
            append(stringDoubleDigitFormat(totalAmount))
        }
    }

    private fun placeOrder() {
        val map = HashMap<String, String>()
        map["address"] = address
        map["lat"] = latitude.toString()
        map["lng"] = longitude.toString()
        viewModel.placeOrder(map, this).observe(this, this)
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
                val map = HashMap<String, String>()
                map["booking_id"] = bookingIds
                viewModel.confirmOrder(map, this).observe(this, this)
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

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiver)
    }

}