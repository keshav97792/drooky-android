package com.live.drooky.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.live.drooky.R
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.ActivityLoginBinding
import com.live.drooky.model.SignupResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.socket.SocketManager
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.isValidEmail
import com.live.drooky.utils.savePreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity(), Observer<Resource<Any>> {

    private lateinit var binding : ActivityLoginBinding
    private val viewModel by viewModels<HomeViewModel>()
    private lateinit var loaderDialog : LoaderDialog
    private lateinit var socketManager: SocketManager
    private var deviceToken = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = getColor(R.color.app_color)
        window.navigationBarColor = getColor(R.color.app_color)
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
        socketManager = MyApplication.instance!!.getSocketManager()!!
        socketManager.disconnect()
        initListener()
    }

    private fun initListener() {
         binding.apply {

             onBackPressedDispatcher.addCallback(this@LoginActivity , object : OnBackPressedCallback(true) {
                 override fun handleOnBackPressed() {
                     finish()
                     if (ApiConstants.screenType== 3){
                         overridePendingTransition(R.anim.no_animation, R.anim.slide_out_right)
                     }else{
                         overridePendingTransition(R.anim.no_animation, R.anim.slide_out_top)
                     }
                 }
             })

             btnSignIn.setOnClickListener {
                 if (etMail.text.toString().trim().isEmpty()) {
                     showErrorAlert(this@LoginActivity,  getString(R.string.email_address_is_required))
                     return@setOnClickListener
                 }
                 if (!isValidEmail(etMail.text.toString())) {
                     showErrorAlert(this@LoginActivity,  getString(R.string.please_enter_valid_email_address))
                     return@setOnClickListener
                 }

                 if (etPass.text.toString().trim().isEmpty()) {
                     showErrorAlert(this@LoginActivity,  getString(R.string.password_is_required))
                     return@setOnClickListener
                 }

                 val map = HashMap<String,String>()
                 map["email"] = binding.etMail.text.toString().trim()
                 map["password"] = binding.etPass.text.toString().trim()
                 map["deviceToken"] = deviceToken
                 map["type"] = "1"
                 map["deviceType"] = "1"
                 viewModel.login(map,this@LoginActivity).observe(this@LoginActivity,this@LoginActivity)
             }

             tvForgetPassword.setOnClickListener {
                 startActivity(Intent(this@LoginActivity, ForgotActivity::class.java))
                 finish()
             }

             btnNewUserSignup.setOnClickListener {
                 startActivity(Intent(this@LoginActivity, SignupActivity::class.java))
                 finish()
             }
         }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is SignupResponse -> {
                        val res = value.data

                        res.body?.let {
                            savePreference("fName",it.fname ?: "")
                            savePreference("lName",it.lname ?: "")
                            savePreference("phone",it.phone ?: "")
                            savePreference("countryCode",it.countryCode ?: "")
                            savePreference("email",it.email ?: "")
                            savePreference("image",it.image ?: "")
                            savePreference("token",it.authKey ?: "")
                            savePreference("uid",it.id.toString())
                            savePreference("dob",res.body.dob ?: "")
                            savePreference("org",res.body.organization ?: "")
                            savePreference("isNotification",it.notificationEnable.toString())
                            savePreference("primary_street_address",it.streetname ?: "")
                            savePreference("primary_city_address",it.city ?: "")
                            savePreference("primary_state_address",it.state ?: "")
                            savePreference("primary_country_address",it.country ?: "")
                            savePreference("primary_postal_address",it.zipcode ?: "")
                            savePreference("primary_hno_address",it.houseNumber ?: "")
                            savePreference("primary_lat_address",it.lat ?: "")
                            savePreference("primary_lng_address",it.lng ?: "")
                            socketManager.init()
                            if (res.body.isVerify == 0){
                                startActivity(Intent(this, VerificationActivity::class.java))
                            }else{
                                savePreference("isLogin",true)
                                onBackPressedDispatcher.onBackPressed()
                                finish()
                                if (ApiConstants.screenType== 3){
                                    overridePendingTransition(R.anim.no_animation, R.anim.slide_out_right)
                                }else{
                                    overridePendingTransition(R.anim.no_animation, R.anim.slide_out_top)
                                }
                               /* startActivity(Intent(this, MainActivity::class.java))
                                finishAffinity()*/
                            }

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

    private fun getDeviceToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("Devicetoken", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            val token = task.result
            Log.d("Devicetoken", "FCM Token : $token")
            deviceToken = token
        })
    }

    override fun onResume() {
        super.onResume()
        getDeviceToken()
    }
}