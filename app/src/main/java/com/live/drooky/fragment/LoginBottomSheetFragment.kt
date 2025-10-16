package com.live.drooky.fragment

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.messaging.FirebaseMessaging
import com.live.drooky.R
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.ActivityLoginBinding
import com.live.drooky.model.SignupResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.socket.SocketManager
import com.live.drooky.utils.*
import com.live.drooky.viewModel.HomeViewModel
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.live.drooky.activities.ForgotActivity
import com.live.drooky.activities.MainActivity
import com.live.drooky.activities.SignupActivity
import com.live.drooky.retrofit.ApiConstants
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginBottomSheetFragment : BottomSheetDialogFragment(), Observer<Resource<Any>> {

    private var _binding: ActivityLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel by activityViewModels<HomeViewModel>()
    private lateinit var loaderDialog: LoaderDialog
    private lateinit var socketManager: SocketManager
    private var deviceToken = ""

//    override fun getTheme(): Int = R.style.BottomSheetDialogTheme // Full-screen theme

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = ActivityLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.setCanceledOnTouchOutside(false)
        loaderDialog = LoaderDialog(requireContext())
        socketManager = MyApplication.instance!!.getSocketManager()!!
        socketManager.disconnect()

        initListeners()
        getDeviceToken()
    }

    private fun initListeners() {
        binding.apply {
          /*  ivBack.setOnClickListener {
                dismiss()
            }*/

            btnSignIn.setOnClickListener {
                if (etMail.text.toString().trim().isEmpty()) {
                    Toast.makeText(requireContext(), getString(R.string.email_address_is_required),Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!isValidEmail(etMail.text.toString())) {
                    Toast.makeText(requireContext(),
                        getString(R.string.please_enter_valid_email_address),Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (etPass.text.toString().trim().isEmpty()) {
                    Toast.makeText(requireContext(),
                        getString(R.string.password_is_required),Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val map = hashMapOf(
                    "email" to etMail.text.toString().trim(),
                    "password" to etPass.text.toString().trim(),
                    "deviceToken" to deviceToken,
                    "type" to "1",
                    "deviceType" to "1"
                )

                viewModel.login(map, requireActivity()).observe(viewLifecycleOwner, this@LoginBottomSheetFragment)
            }

            tvForgetPassword.setOnClickListener {
                startActivity(Intent(requireContext(), ForgotActivity::class.java))
                dismiss()

            }

            btnNewUserSignup.setOnClickListener {
                startActivity(Intent(requireContext(), SignupActivity::class.java))
                dismiss()
            }
        }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                val res = value.data as? SignupResponse ?: return
                res.body?.let {
                    savePreference("fName", it.fname ?: "")
                    savePreference("lName", it.lname ?: "")
                    savePreference("phone", it.phone ?: "")
                    savePreference("countryCode", it.countryCode ?: "")
                    savePreference("email", it.email ?: "")
                    savePreference("image", it.image ?: "")
                    savePreference("token", it.authKey ?: "")
                    savePreference("uid", it.id.toString())
                    savePreference("dob", it.dob ?: "")
                    savePreference("org", it.organization ?: "")
                    savePreference("isNotification", it.notificationEnable.toString())
                    savePreference("primary_street_address", it.streetname ?: "")
                    savePreference("primary_city_address", it.city ?: "")
                    savePreference("primary_state_address", it.state ?: "")
                    savePreference("primary_country_address", it.country ?: "")
                    savePreference("primary_postal_address", it.zipcode ?: "")
                    savePreference("primary_hno_address", it.houseNumber ?: "")
                    savePreference("primary_lat_address", it.lat ?: "")
                    savePreference("primary_lng_address", it.lng ?: "")

                    socketManager.init()

                    if (it.isVerify == 0) {
                        // Navigate to verification
                    } else {
                        savePreference("isLogin", true)
                       if (ApiConstants.screenType == 2){
                           (requireActivity() as MainActivity).setScreen()
                        }else{
                           ApiConstants.screenType = 0
                       }
                        dismiss()

                    }
                }
            }

            Status.LOADING -> loaderDialog.show()
            Status.ERROR -> {
                loaderDialog.dismiss()
                Toast.makeText(requireContext(), value.message ?: "Unknown error",Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getDeviceToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("Devicetoken", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            deviceToken = task.result ?: ""
            Log.d("Devicetoken", "FCM Token : $deviceToken")
        })
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog
        dialog?.window?.setSoftInputMode(
            android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
        )
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
        val behavior = com.google.android.material.bottomsheet.BottomSheetBehavior.from(bottomSheet!!)
        behavior.state = com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
        behavior.skipCollapsed = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)

        if (ApiConstants.screenType == 2){
            (requireActivity() as MainActivity).setScreen()
        }
    }
}
