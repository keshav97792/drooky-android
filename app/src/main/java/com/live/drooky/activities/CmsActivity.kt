package com.live.drooky.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import com.live.drooky.R
import com.live.drooky.databinding.ActivityCmsBinding
import com.live.drooky.model.ContentResponse
import com.live.drooky.model.ImpressionModel
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CmsActivity : AppCompatActivity(), Observer<Resource<Any>> {
    private lateinit var binding : ActivityCmsBinding
    private val viewModel by viewModels<HomeViewModel>()
    private lateinit var loaderDialog : LoaderDialog
    private var from = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCmsBinding.inflate(layoutInflater)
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
        from = intent.getStringExtra("from").toString()
        loaderDialog = LoaderDialog(this)
        initListener()
    }


    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is ContentResponse -> {
                        val res = value.data
                        res.body?.let {
                            when (from) {
                                "terms" -> {
                                    binding.tvDesc.text = HtmlCompat.fromHtml(it.termsContentSup.toString(),
                                        HtmlCompat.FROM_HTML_MODE_LEGACY)
                                }
                                "privacy" -> {
                                    binding.tvDesc.text = HtmlCompat.fromHtml(it.dataProtSup.toString(),
                                        HtmlCompat.FROM_HTML_MODE_LEGACY)
                                }

                                else -> {
                                    binding.tvDesc.text = HtmlCompat.fromHtml(it.termsContentSup.toString(),
                                        HtmlCompat.FROM_HTML_MODE_LEGACY)
                                }
                            }
                        }
                    }
                    is ImpressionModel -> {
                        val res = value.data
                        res.body?.let {
                            binding.tvDesc.text = HtmlCompat.fromHtml(it.imp.toString(),
                                HtmlCompat.FROM_HTML_MODE_LEGACY)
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


    private fun initListener() {
        binding.apply {
           when (from) {
               "impressum" -> {
                   tvForgetPassword.text = getString(R.string.impressum)
                   viewModel.impression(this@CmsActivity).observe(this@CmsActivity,this@CmsActivity)
               }
               "terms" -> {
                   tvForgetPassword.text = getString(R.string.terms_conditions)
                   viewModel.getTermsCondition(this@CmsActivity).observe(this@CmsActivity,this@CmsActivity)
               }
               "privacy" -> {
                   tvForgetPassword.text = getString(R.string.privacy_policy)
                   viewModel.getDataProtection(this@CmsActivity).observe(this@CmsActivity,this@CmsActivity)
               }
               else -> {
                   tvForgetPassword.text = getString(R.string.terms_conditions)
                   viewModel.getTermsCondition(this@CmsActivity).observe(this@CmsActivity,this@CmsActivity)
               }
           }
            iv1.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
    }
}