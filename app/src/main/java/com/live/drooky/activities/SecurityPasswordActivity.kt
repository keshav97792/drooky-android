package com.live.drooky.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.live.drooky.R
import com.live.drooky.databinding.ActivitySecurityPasswordBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.isValidPassword
import com.live.drooky.utils.savePreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SecurityPasswordActivity : AppCompatActivity(), Observer<Resource<Any>> {

    private lateinit var binding : ActivitySecurityPasswordBinding
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecurityPasswordBinding.inflate(layoutInflater)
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
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

            switchButton.setOnCheckedChangeListener { buttonView, isChecked ->
                savePreference("isFaceEnable",isChecked)
            }

            btnSaveChanges.setOnClickListener {
                if (etOldPwd.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@SecurityPasswordActivity,
                        getString(R.string.please_enter_old_password_3))
                    return@setOnClickListener
                }

                if (etNewPwd.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@SecurityPasswordActivity,
                        getString(R.string.please_enter_new_password_5))
                    return@setOnClickListener
                }
                if (!isValidPassword(etNewPwd.text.toString())) {
                    showErrorAlert(
                        this@SecurityPasswordActivity,
                        getString(R.string.password_should_contain_1_number_1_upper_letter_1_lower_letter_1_special_character_and_be_at_least_8_characters_long_5)
                    )
                    return@setOnClickListener
                }

                if (etConfirmPwd.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@SecurityPasswordActivity,
                        getString(R.string.please_enter_confirm_password_5))
                    return@setOnClickListener
                }

                if (etNewPwd.text.toString().trim() != etConfirmPwd.text.toString().trim()) {
                    showErrorAlert(this@SecurityPasswordActivity,
                        getString(R.string.new_password_and_confirm_password_doesn_t_match_5))
                    return@setOnClickListener
                }

                apiChangePassword()
            }
        }
    }

    private fun apiChangePassword(){
        val map = HashMap<String,String>()
        map["old_password"] = binding.etOldPwd.text.toString().trim()
        map["new_password"] = binding.etNewPwd.text.toString().trim()

        viewModel.changePassword(map,this).observe(this,this)
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is CommonResponse -> {
                        val res = value.data
                        res.body?.let {
                            showMessageAlert(this, res.msg.toString())
                            lifecycleScope.launch {
                                delay(700)
                                onBackPressedDispatcher.onBackPressed()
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

}