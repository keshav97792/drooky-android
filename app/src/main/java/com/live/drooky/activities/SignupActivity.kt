package com.live.drooky.activities

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.live.drooky.R
import com.live.drooky.databinding.ActivitySignupBinding
import com.live.drooky.model.SignupResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.isValidEmail
import com.live.drooky.utils.isValidPassword
import com.live.drooky.utils.savePreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignupActivity : AppCompatActivity(), Observer<Resource<Any>> {
    private lateinit var binding: ActivitySignupBinding
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog

    private var deviceToken = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        loaderDialog = LoaderDialog(this)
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
        initListener()
    }

    private fun initListener() {
        var fullText = getString(R.string.i_accept_the_terms_conditions)
        var clickableText = getString(R.string.terms_conditions)

        val fullText1 = getString(R.string.i_accept_the_data_protection_and_privacy)
        val clickableText1 = getString(R.string.data_protection_and_privacy)

        binding.apply {
            spanTerms(fullText,clickableText)
            spanDataProtection(fullText1,clickableText1)

            iv1.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

            btnFinish.setOnClickListener {
                with(binding) {
                    if (fName.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity,
                            getString(R.string.please_enter_first_name))
                        return@setOnClickListener
                    }
                    if (lName.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity,
                            getString(com.live.drooky.R.string.please_enter_last_name))
                        return@setOnClickListener
                    }
                  /*  if (etCode.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity, "Please enter country code")
                        return@setOnClickListener

                    }*/
                  /*  if (etNumber.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity, "Please enter mobile number")
                        return@setOnClickListener

                    }
                    if (etNumber.text.toString().trim().length < 8) {
                        showErrorAlert(this@SignupActivity, "Please enter correct mobile number")
                        return@setOnClickListener

                    }*/
                    if (email.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity, getString(R.string.email_address_is_required))
                        return@setOnClickListener

                    }
                    if (!isValidEmail(email.text.toString())) {
                        showErrorAlert(this@SignupActivity,  getString(R.string.please_enter_valid_email_address))
                        return@setOnClickListener

                    }
                    if (etRepeatMail.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity,
                            getString(R.string.please_enter_repeat_email))
                        return@setOnClickListener

                    }
                    if (!isValidEmail(etRepeatMail.text.toString())) {
                        showErrorAlert(this@SignupActivity,
                            getString(R.string.please_enter_valid_email_address_1))
                        return@setOnClickListener

                    }
                    if (etRepeatMail.text.toString() != email.text.toString()) {
                        showErrorAlert(
                            this@SignupActivity,
                            getString(R.string.email_does_not_match_please_try_again)
                        )
                        return@setOnClickListener

                    }
                    if (etPass.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity,
                            getString(R.string.password_is_required_1))
                        return@setOnClickListener

                    }
                    if (!isValidPassword(etPass.text.toString())) {
                        showErrorAlert(
                            this@SignupActivity,
                            getString(R.string.password_should_contain_1_number_1_upper_letter_1_lower_letter_1_special_character_and_be_at_least_8_characters_long)
                        )
                        return@setOnClickListener

                    }
                    if (etConPass.text.toString().trim().isEmpty()) {
                        showErrorAlert(this@SignupActivity,
                            getString(R.string.please_enter_confirm_password))
                        return@setOnClickListener

                    }
                    if (etPass.text.toString() != etConPass.text.toString()) {
                        showErrorAlert(
                            this@SignupActivity,
                            getString(R.string.password_does_not_match_please_try_again)
                        )
                        return@setOnClickListener

                    }
                    if (!cbTerms.isChecked) {
                        showErrorAlert(this@SignupActivity,
                            getString(com.live.drooky.R.string.please_accept_the_terms_conditions))
                        return@setOnClickListener

                    }
                    if (!cbData.isChecked) {
                        showErrorAlert(
                            this@SignupActivity,
                            getString(R.string.please_accept_the_data_protection_and_privacy_policy)
                        )
                        return@setOnClickListener
                    }
                }
                val map = HashMap<String, String>()
                map["email"] = binding.email.text.toString().trim()
                map["password"] = binding.etPass.text.toString().trim()
                map["fname"] = binding.fName.text.toString().trim()
                map["lname"] = binding.lName.text.toString().trim()
                map["type"] = "1"
                map["subscribeToNews"] = "1"
                map["dob"] = "00-00-0000"
                map["deviceToken"] = deviceToken
                map["deviceType"] = "1"
//                map["phone"] = binding.etNumber.text.toString().trim()
//                map["countryCode"] = binding.ccp.selectedCountryCodeWithPlus.toString()

                viewModel.signUp(map,this@SignupActivity).observe(this@SignupActivity,this@SignupActivity)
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
                            savePreference("isNotification",it.notificationEnable.toString())
                           // socketManager.init()
                             startActivity(Intent(this@SignupActivity, VerificationActivity::class.java))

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


    private fun spanDataProtection(fullText1: String, clickableText1: String) {
        val spannableString = SpannableString(fullText1)

        val start = fullText1.indexOf(clickableText1)
        val end = start + clickableText1.length

        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(Intent(this@SignupActivity, CmsActivity::class.java).apply {
                    putExtra("from", "privacy")
                })
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
                ds.color = ContextCompat.getColor(this@SignupActivity, R.color.text_color_grey)
            }
        }

        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        binding.tvData.text = spannableString
        binding.tvData.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun spanTerms(fullText: String, clickableText: String) {
        var start = fullText.indexOf(clickableText)
        var end = start + clickableText.length

        val spannableString = SpannableString(fullText)

        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(Intent(this@SignupActivity, CmsActivity::class.java).apply {
                    putExtra("from", "terms")
                })
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
                ds.color = ContextCompat.getColor(this@SignupActivity, R.color.text_color_grey)
            }
        }

        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        binding.tvTerms.setText(spannableString)
        binding.tvTerms.setMovementMethod(LinkMovementMethod.getInstance())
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