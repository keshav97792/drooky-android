package com.live.drooky.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.live.drooky.R
import com.live.drooky.databinding.ActivityForgotBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.isValidEmail
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ForgotActivity : AppCompatActivity(), Observer<Resource<Any>> {

    private lateinit var binding : ActivityForgotBinding
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotBinding.inflate(layoutInflater)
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

            btnSubmit.setOnClickListener {
                if (etMail.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@ForgotActivity,
                        getString(R.string.email_address_is_required_3))
                    return@setOnClickListener
                }
                if (!isValidEmail(etMail.text.toString())) {
                    showErrorAlert(this@ForgotActivity,
                        getString(R.string.please_enter_valid_email_address_3))
                    return@setOnClickListener
                }
                val map = HashMap<String,String>()
                map["email"] = binding.etMail.text.toString().trim()

                viewModel.forgotPassword(map,this@ForgotActivity).observe(this@ForgotActivity,this@ForgotActivity)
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
                        showMessageAlert(this,value.data.msg.toString())
                        lifecycleScope.launch(Dispatchers.Main) {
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