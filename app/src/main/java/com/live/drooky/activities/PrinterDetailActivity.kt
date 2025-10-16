package com.live.drooky.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import com.live.drooky.R
import com.live.drooky.databinding.ActivityPrinterDetailBinding

class PrinterDetailActivity : AppCompatActivity() {

    private lateinit var binding : ActivityPrinterDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrinterDetailBinding.inflate(layoutInflater)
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
           ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

           btnSave.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

            tvDelete.setOnClickListener {

            }
        }
    }
}