package com.live.drooky.fragment

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.live.drooky.R
import com.live.drooky.activities.ChatActivity
import com.live.drooky.adapter.InProgressOrderAdapter
import com.live.drooky.databinding.BottomsheetPrintDetailsBinding
import com.live.drooky.databinding.InprogressOrderFragmentBinding
import com.live.drooky.model.BookingHistoryResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InProgressOrderFragment : Fragment(), Observer<Resource<Any>> {
    private lateinit var binding : InprogressOrderFragmentBinding
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    private lateinit var adapter : InProgressOrderAdapter
    private val list = ArrayList<BookingHistoryResponse.Body>()
    private lateinit var receiver: BroadcastReceiver
    private var showLoader = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = InprogressOrderFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loaderDialog = LoaderDialog(requireContext())
        initListener()
        showLoader = true
        getBookingHistory()

        receiver = object : BroadcastReceiver() {
            override fun onReceive(p0: Context?, p1: Intent?) {
                if (p1?.action == "cancelOrder") {
                    showLoader = true
                    getBookingHistory()
                }
            }
        }
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(receiver, IntentFilter("cancelOrder"))

    }

    private fun initListener() {
        setAdapter()
        binding.swipeRefresh.setOnRefreshListener{
            binding.swipeRefresh.isRefreshing = true
            showLoader = false
            getBookingHistory()
        }
    }

    private fun getBookingHistory() {
        val map = HashMap<String, String>()
        map["type"] = "0"
        viewModel.getBookingHistory(map,requireActivity()).observe(requireActivity(), this)
    }

    private fun setAdapter() {
        adapter = InProgressOrderAdapter(requireContext(), list, 1)
        binding.rvInProgress.adapter = adapter

        adapter.onItemClickListener = { pos, clickType,model->
            when(clickType){
                "cancel" -> {
                    val bundle = Bundle()
                    bundle.putString("bookingId", model.id.toString())
                    val fragment = CancelJobFragment()
                    fragment.arguments = bundle
                    requireActivity().supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, fragment).addToBackStack(null)
                        .commit()
                }
                "print" -> {
                    bottomSheetViewPrintDetails(model)
                }
                "chat" -> {
                   startActivity(Intent(requireContext(),ChatActivity::class.java).apply {
                       putExtra("id",model.id.toString())
                       putExtra("uid2",model.supplier_id.toString())
                   })
                }
            }
        }
    }

    private fun bottomSheetViewPrintDetails(model: BookingHistoryResponse.Body) {
        val dialog = BottomSheetDialog(requireContext(), R.style.CustomBottomSheetDialogTheme)
        val printDetailsBinding =  BottomsheetPrintDetailsBinding.inflate(layoutInflater)
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.setContentView(printDetailsBinding.root)
        dialog.setCancelable(true)

        with(printDetailsBinding){
            layerHeight.text = model.layer_height.toString()
            infill.text = model.infill.toString()
            infillPattern.text = model.infill_pattern ?: "---"
            printMaterial.text = model.print_material ?: "---"
            color.text = model.color ?: "---"
            tvQuantity.text = model.print_quantity ?: "---"

            ivBack.setOnClickListener {
                dialog.dismiss()
            }
        }

        dialog.show()
    }


    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                binding.swipeRefresh.isRefreshing = false
                when (value.data) {
                    is BookingHistoryResponse -> {
                        val res = value.data
                        list.clear()
                        val filterList = res.body?.filter {it.status != 0 && it.status != 3 && it.status != 4 && it.status != 8  }?.reversed()
                        filterList?.let { list.addAll(it) }
                        adapter.notifyDataSetChanged()
                    }
                }
            }

            Status.LOADING -> {
                if (showLoader){
                    loaderDialog.show()
                }
            }

            Status.ERROR -> {
                loaderDialog.dismiss()
                showErrorAlert(requireActivity(), value.message.toString())
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(receiver)

    }

}