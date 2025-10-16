package com.live.drooky.activities

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.LocaleList
import android.os.Looper
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.live.drooky.R
import com.live.drooky.databinding.ActivitySplashBinding
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.savePreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class SplashActivity : AppCompatActivity() {
    private lateinit var binding : ActivitySplashBinding
    private lateinit var biometricManager: BiometricManager
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private val permission = arrayOf(
        Manifest.permission.POST_NOTIFICATIONS)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = getColor(R.color.app_color)
        window.navigationBarColor = getColor(R.color.app_color)
        val language = getPreference("language","")
        if (language.isEmpty()){
            Log.d("Safasgsgsag",Locale.getDefault().language)
            setAppLocale(Locale.getDefault().language)
        }else{
            setAppLocale(language)
        }

        val videoUri = Uri.parse("android.resource://${packageName}/${R.raw.splash_video}")
        binding.videoView.setVideoURI(videoUri)

        binding.videoView.setOnPreparedListener {
            binding.videoView.start()
        }

        binding.videoView.setOnCompletionListener {
            requestNotificationPermission()
            lifecycleScope.launch {
                delay(3000)
            }
        }
    }

   /* private val biometricPrompt = BiometricPrompt.PromptInfo.Builder().setTitle("Drooky")
        .setSubtitle("Unlock your screen with face or fingerprint").setNegativeButtonText("cancel")
        .setConfirmationRequired(false).build()


    private val biometricPromptHandler: BiometricPrompt
        private get() {
            return BiometricPrompt(this,
                ContextCompat.getMainExecutor(this),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                        finish()
                    }

                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                        finish()
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                    }
                })
        }

    private fun checkBiometricAvailability() {
        biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            BiometricManager.BIOMETRIC_SUCCESS -> biometricPromptHandler.authenticate(
                biometricPrompt
            )

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> loginDirectly()
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> loginDirectly()
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                loginDirectly()
            }
            else -> {
                loginDirectly()
            }
        }
    }*/

  /*  private fun login() {
        lifecycleScope.launch {
            if (getPreference("isLogin",false)){
                if (getPreference("isFaceEnable",true)) {
                    checkBiometricAvailability()
                }else{
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                    finish()
                }

            }else{
                startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                finish()
            }
        }
    }*/

    private fun loginDirectly() {
        lifecycleScope.launch {
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
         /*   finish()
            if (getPreference("isLogin",false)){
                startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                finish()
            }else{
                startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                finish()
            }*/

        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!hasPermissions1(permission)) {
                requestPermission1()
            } else {
                loginDirectly()
            }
        } else {
            loginDirectly()
        }
    }

    private fun hasPermissions1(permissions: Array<String>): Boolean = permissions.all {
        ActivityCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun requestPermission1() {
        requestNotificationPermissions.launch(permission)
    }

    private val requestNotificationPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            loginDirectly()
        }


    private fun setAppLocale(language: String) {
        val locale = Locale(language)
        val config = resources.configuration
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            config.setLocales(LocaleList.forLanguageTags(language))
        } else
            config.setLocales(LocaleList(locale))
        createConfigurationContext(config)
        Log.d("dsSDGsdgd",language.toString())
        savePreference("language",language)

    }

}