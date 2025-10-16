package com.live.drooky.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import com.live.drooky.R
import com.live.drooky.databinding.ActivityVerificationBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.ResentOtpResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.savePreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerificationActivity : AppCompatActivity(), Observer<Resource<Any>> {
    private lateinit var binding :  ActivityVerificationBinding

    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerificationBinding.inflate(layoutInflater)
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
        initListener()
    }

    private fun initListener() {
        binding.apply {
             iv1.setOnClickListener {
                 onBackPressedDispatcher.onBackPressed()
             }

            btnVerify.setOnClickListener {
                if (binding.otpPin.text.toString().length != 6){
                    showErrorAlert(this@VerificationActivity,
                        getString(R.string.please_enter_valid_6_digit_otp))
                    return@setOnClickListener
                }
                val map = HashMap<String,String>()
                map["otp"] = binding.otpPin.text.toString()

                viewModel.verifyOtp(map,this@VerificationActivity).observe(this@VerificationActivity,this@VerificationActivity)
            }
            tvResend.setOnClickListener {
                val map = HashMap<String,String>()
                viewModel.resendOtp(map,this@VerificationActivity).observe(this@VerificationActivity,this@VerificationActivity)
            }
        }
    }


    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is CommonResponse -> {
                        savePreference("isLogin",true)
                        startActivity(Intent(this@VerificationActivity, WelcomeScreenActivity::class.java))
                    }

                    is ResentOtpResponse -> {
                        showMessageAlert(this,value.data.msg.toString())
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