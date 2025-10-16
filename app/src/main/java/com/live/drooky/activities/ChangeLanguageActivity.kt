package com.live.drooky.activities

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.LocaleList
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import com.live.drooky.R
import com.live.drooky.databinding.ActivityChangeLanguageBinding
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.savePreference
import java.util.Locale

class ChangeLanguageActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChangeLanguageBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeLanguageBinding.inflate(layoutInflater)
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
        val language = getPreference("language","")
        if (language == "en"){
            binding.switchButton1.isChecked = true
            binding.switchButton.isChecked = false
            binding.switchFrench.isChecked = false
            binding.switchSpanish.isChecked = false
            binding.switchItalian.isChecked = false
        }else if (language == "fr"){
            binding.switchButton1.isChecked = false
            binding.switchButton.isChecked = false
            binding.switchFrench.isChecked = true
            binding.switchSpanish.isChecked = false
            binding.switchItalian.isChecked = false
        }else if (language == "es"){
            binding.switchButton1.isChecked = false
            binding.switchButton.isChecked = false
            binding.switchFrench.isChecked = false
            binding.switchSpanish.isChecked = true
            binding.switchItalian.isChecked = false
        }else if (language == "it"){
            binding.switchButton1.isChecked = false
            binding.switchButton.isChecked = false
            binding.switchFrench.isChecked = false
            binding.switchSpanish.isChecked = false
            binding.switchItalian.isChecked = true
        }else{
            binding.switchButton1.isChecked = false
            binding.switchButton.isChecked = true
            binding.switchFrench.isChecked = false
            binding.switchSpanish.isChecked = false
            binding.switchItalian.isChecked = false
        }
        binding.switchButton.setOnClickListener {
            if (binding.switchButton.isChecked){
                setAppLocale("de")
            }
            binding.switchButton1.isChecked = false
            binding.switchFrench.isChecked = false
            binding.switchSpanish.isChecked = false
            binding.switchItalian.isChecked = false

        }

        binding.switchButton1.setOnClickListener {
            if (binding.switchButton1.isChecked){
                setAppLocale("en")
            }
            binding.switchButton.isChecked = false
            binding.switchFrench.isChecked = false
            binding.switchSpanish.isChecked = false
            binding.switchItalian.isChecked = false

        }

        binding.switchFrench.setOnClickListener {
            if (binding.switchFrench.isChecked){
                setAppLocale("fr")
            }
            binding.switchButton.isChecked = false
            binding.switchButton1.isChecked = false
            binding.switchSpanish.isChecked = false
            binding.switchItalian.isChecked = false

        }

        binding.switchSpanish.setOnClickListener {
            if (binding.switchSpanish.isChecked){
                setAppLocale("es")
            }
            binding.switchButton.isChecked = false
            binding.switchButton1.isChecked = false
            binding.switchFrench.isChecked = false
            binding.switchItalian.isChecked = false

        }

        binding.switchItalian.setOnClickListener {
            if (binding.switchItalian.isChecked){
                setAppLocale("it")
            }
            binding.switchButton.isChecked = false
            binding.switchButton1.isChecked = false
            binding.switchFrench.isChecked = false
            binding.switchSpanish.isChecked = false

        }


        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setAppLocale(language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)  // Update the default locale

        val config = resources.configuration
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            config.setLocales(LocaleList.forLanguageTags(language))
        } else {
            config.setLocales(LocaleList(locale))
        }

        resources.updateConfiguration(config, resources.displayMetrics)

        savePreference("language", language)

        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
    }
}

