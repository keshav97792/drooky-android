package com.live.drooky.fragment

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.live.drooky.databinding.FragmentRateSupplierBinding
import com.live.drooky.model.BookingHistoryResponse
import com.live.drooky.model.CommonResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.formatDate
import com.live.drooky.utils.getRandomAlphabetPair
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RateSupplierFragment : Fragment(), Observer<Resource<Any>> {

    private lateinit var binding : FragmentRateSupplierBinding
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    var model : BookingHistoryResponse.Body? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View {
        binding = FragmentRateSupplierBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        model = arguments?.getSerializable("model") as? BookingHistoryResponse.Body
        loaderDialog = LoaderDialog(requireContext())

        setData()
        initListener()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setData() {
        Log.d("fjbgjkdgdga",model?.is_rate.toString())

        model?.let {
            binding.apply {
                if (!it.order_id.isNullOrEmpty()){
                    tvOrderNo.text = buildString {
                        append("Order Number: ")
                        append(it.order_id)
                    }
                }else{
                    tvOrderNo.text = buildString {
                        append("Order Number: ")
                        append(it.printer_type)
                        append(formatDate(it.createdAt ?: "", "yyyyMMdd"))
                        append(getRandomAlphabetPair())
                        append(it.id)
                    }
                }
                tv4.text = buildString {
                    append(it.printer_type)
                    append(" Printer")
                }
                if (!model?.print_quality.isNullOrEmpty()){
                    printerRating.rating = model!!.print_quality!!.toFloat()
                }
                if (!model?.supplier_service.isNullOrEmpty()){
                    supplierServiceRating.rating = model!!.supplier_service!!.toFloat()
                }
                if (!model?.delivery_service.isNullOrEmpty()){
                    deliveryService.rating = model!!.delivery_service!!.toFloat()
                }
                Log.d("fjbgjkdgdga",model?.is_rate.toString())
                if (model?.is_rate == 0){
                    printerRating.setIsIndicator(false)
                    supplierServiceRating.setIsIndicator(false)
                    deliveryService.setIsIndicator(false)
                    btnSubmit.visible()
                }else{
                    printerRating.setIsIndicator(true)
                    supplierServiceRating.setIsIndicator(true)
                    deliveryService.setIsIndicator(true)
                    btnSubmit.gone()
                }
            }
        }
    }

    private fun initListener() {
        binding.apply {

            requireActivity().onBackPressedDispatcher.addCallback(object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().supportFragmentManager.popBackStack()
                }
            })

            ivBack.setOnClickListener {
                requireActivity().supportFragmentManager.popBackStack()
            }
            btnSubmit.setOnClickListener {
                if (printerRating.rating == 0f){
                    showErrorAlert(requireActivity(),"Please add printer rating")
                    return@setOnClickListener
                }
                if (supplierServiceRating.rating == 0f){
                    showErrorAlert(requireActivity(),"Please add Supplier service rating")
                    return@setOnClickListener
                }

                if (deliveryService.rating == 0f){
                    showErrorAlert(requireActivity(),"Please add delivery service rating")
                    return@setOnClickListener
                }

                val map = HashMap<String,String>()
                map["booking_id"] = model?.id.toString()
                map["print_quality"] = printerRating.rating.toString()
                map["supplier_service"] = supplierServiceRating.rating.toString()
                map["delivery_service"] = deliveryService.rating.toString()

                viewModel.rateBooking(map,requireActivity()).observe(viewLifecycleOwner,this@RateSupplierFragment)
            }
        }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is CommonResponse -> {
                        val res = value.data
                        showMessageAlert(requireActivity(), res.msg.toString())
                        lifecycleScope.launch {
                            delay(700)
                            requireActivity().supportFragmentManager.popBackStack()
                            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(Intent("ratingOrder"))
                        }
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

}