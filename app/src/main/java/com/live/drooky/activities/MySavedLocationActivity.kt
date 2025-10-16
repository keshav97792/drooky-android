package com.live.drooky.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.live.drooky.R
import com.live.drooky.adapter.MySavedLocationAdapter
import com.live.drooky.databinding.ActivityMySavedLocationBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.MyAddressResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MySavedLocationActivity : AppCompatActivity(), Observer<Resource<Any>> {

    private lateinit var adapter : MySavedLocationAdapter
    private val list = ArrayList<MyAddressResponse.Body>()
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    private lateinit var binding : ActivityMySavedLocationBinding
    private var from = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMySavedLocationBinding.inflate(layoutInflater)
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
        loaderDialog = LoaderDialog(this)
        from = intent.getStringExtra("from") ?: ""
        initListener()
    }

    private fun getAddress(){
        viewModel.getAddress(this).observe(this,this)
    }

    private fun initListener() {
        setAdapter()

        binding.apply {
            ivBack.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
            ivAddLocation.setOnClickListener {
                startActivity(Intent(this@MySavedLocationActivity, AddAddressActivity::class.java))
            }
        }
    }

    private fun setAdapter(){
        adapter = MySavedLocationAdapter(this , list,from)
        binding.rvSavedAddress.adapter = adapter

        adapter.onItemClickListener = {pos, type ->
            var completeAddress = buildString {
                append(list[pos].street_name ?: "")
                append(" ")
                append(list[pos].house_number ?: "")
                append(" ")
                append(list[pos].postal_code ?: "")
                append(" ")
                append(list[pos].city ?: "")
                append(", ")
                append(list[pos].country ?: "")
            }.trim().replace(", ,", ",")
            if (completeAddress.startsWith(",")) {
                completeAddress = completeAddress.substring(1).trim()
            }
            val intent = Intent("location")
            intent.putExtra("lat",list[pos].lat.toString())
            intent.putExtra("lng",list[pos].lng.toString())
            intent.putExtra("completeAddress",completeAddress)

            LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
            finish()
        }
    }


    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is MyAddressResponse -> {
                        list.clear()
                        list.addAll(value.data.body!!)
                        adapter.notifyItemRangeChanged(0,list.size)

                        if (list.isNotEmpty()){
                            binding.tvNoDataFound.gone()
                        }else{
                            binding.tvNoDataFound.visible()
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

    override fun onResume() {
        super.onResume()
        getAddress()
    }
}