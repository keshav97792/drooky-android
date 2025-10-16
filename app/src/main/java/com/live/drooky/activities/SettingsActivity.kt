package com.live.drooky.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import com.live.drooky.R
import com.live.drooky.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding : ActivitySettingsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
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
        initListener()
    }

    private fun initListener() {
        binding.apply {

             ivBack.setOnClickListener {
                 onBackPressedDispatcher.onBackPressed()
             }
            llPrimaryAddress.setOnClickListener {
                startActivity(Intent(this@SettingsActivity, AddressActivity::class.java))
            }
            llPrivacy.setOnClickListener {
                startActivity(Intent(this@SettingsActivity, PrivacyActivity::class.java))
            }
            llSecurity.setOnClickListener {
                startActivity(Intent(this@SettingsActivity, SecurityPasswordActivity::class.java))
            }
            llCommunicationPref.setOnClickListener {
                startActivity(Intent(this@SettingsActivity, CommunicationPreferencesActivity::class.java))
            }

            llChangeLanguage.setOnClickListener {
                startActivity(Intent(this@SettingsActivity, ChangeLanguageActivity::class.java))
            }
        }
    }
}