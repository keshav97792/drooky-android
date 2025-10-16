package com.live.drooky.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.live.drooky.R
import com.live.drooky.activities.MainActivity
import com.live.drooky.databinding.FragmentCancelJobBinding
import com.live.drooky.model.BookingHistoryResponse
import com.live.drooky.model.CommonResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CancelJobFragment : Fragment(), Observer<Resource<Any>> {
    private lateinit var binding : FragmentCancelJobBinding
    private var spinnerReason = ArrayList<String>()
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    private var bookingId = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCancelJobBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loaderDialog = LoaderDialog(requireContext())
        bookingId = arguments?.getString("bookingId","") ?: ""
        spinnerReason.clear()
        spinnerReason.add("Select Reason")
        spinnerReason.add("Ordered By Mistake")
        spinnerReason.add("Need to Change Shipping Address")
        spinnerReason.add("Item Won’t Arrive on Time")
        spinnerReason.add("No Longer Needed or Wanted")
        spinnerReason.add("Duplicate Order")
        spinnerReason.add("Other")
        initListener()
        setReasonSpinner()
    }

    private fun cancelBooking(){
        if (binding.spinnerReason.selectedItem == "Select Reason"){
            showErrorAlert(requireActivity(),"Please select reason")
            return
        }
        val map = HashMap<String, String>()
        map["booking_id"] = bookingId
        map["status"] = "3"
        map["notes"] = binding.spinnerReason.selectedItem.toString()
        viewModel.cancelBooking(map,requireActivity()).observe(requireActivity(), this)
    }

    private fun initListener() {
        requireActivity().onBackPressedDispatcher.addCallback(object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                requireActivity().supportFragmentManager.popBackStack()
            }
        })
        binding.apply {

            iv1.setOnClickListener {
                requireActivity().supportFragmentManager.popBackStack()
            }
            btnSubmit.setOnClickListener {
                cancelBooking()
            }
        }
    }

    private fun setReasonSpinner() {
        val arrayAdapter: ArrayAdapter<String> =
            ArrayAdapter(requireContext(), R.layout.select_spinner, spinnerReason)
        arrayAdapter.setDropDownViewResource(R.layout.select_spinner)
        binding.spinnerReason.adapter = arrayAdapter
        binding.spinnerReason.dropDownVerticalOffset = 140

        binding.spinnerReason.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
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
                                requireContext(),
                                R.color.white
                            )
                        )
                    } else {
                        tvSpinner.setTextColor(
                            ContextCompat.getColorStateList(
                                requireContext(),
                                R.color.text_color_grey
                            )
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}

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
                            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(Intent("cancelOrder"))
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