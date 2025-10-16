package com.live.drooky.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.LocaleList
import android.util.Log
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.live.drooky.R
import com.live.drooky.adapter.ViewPagerAdapter
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.ActivityMainBinding
import com.live.drooky.fragment.HomeFragment
import com.live.drooky.fragment.LibraryFragment
import com.live.drooky.fragment.LoginBottomSheetFragment
import com.live.drooky.fragment.OrderHistoryFragment
import com.live.drooky.fragment.ProfileFragment
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.socket.SocketManager
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.savePreference
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

     lateinit var binding : ActivityMainBinding
    private lateinit var fragmentList: MutableList<Fragment>
    private lateinit var viewpagerAdapter: ViewPagerAdapter
    private lateinit var socketManager: SocketManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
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
        binding.viewPager.isUserInputEnabled = false
        socketManager = MyApplication.instance!!.getSocketManager()!!
        socketManager.disconnect()
        socketManager.init()
        val language = getPreference("language","")
        if (language.isEmpty()){
            setAppLocale(Locale.getDefault().language)
        }else{
            setAppLocale(language)
        }
        initData()
        initFragment()
        initListener()

        if (intent.getStringExtra("from") == "1"){
            binding.bottomNavigation.selectedItemId = R.id.navManage
        }
    }

    private fun initData() {
        fragmentList = ArrayList()
//        fragmentList.add(HomeFragment())
        fragmentList.add(LibraryFragment())
        fragmentList.add(HomeFragment())
        fragmentList.add(OrderHistoryFragment())
        fragmentList.add(ProfileFragment())
    }

    private fun initFragment() {
        viewpagerAdapter = ViewPagerAdapter(fragmentList, this)
        binding.viewPager.adapter = viewpagerAdapter
    }

    private fun initListener() {
        binding.apply {
            binding.bottomNavigation.setOnItemSelectedListener { item ->
                supportFragmentManager.popBackStack()
                when (item.itemId) {
                    R.id.navHome->{
                        binding.viewPager.setCurrentItem(0,false)
                    }
                    R.id.navUpload->{
                        binding.viewPager.setCurrentItem(1,false)
                    }
                    R.id.navManage->{
                        if (!getPreference("isLogin",false)){
                            ApiConstants.screenType = 2
                            LoginBottomSheetFragment().show(supportFragmentManager, "LoginBottomSheet")
                          /*  startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                            overridePendingTransition(R.anim.slide_in_bottom, R.anim.no_animation)*/
                        }else{
                            binding.viewPager.setCurrentItem(2,false)
                        }
                    }
                    R.id.navAccount->{
                        if (!getPreference("isLogin",false)){
                            ApiConstants.screenType = 3
                            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                            overridePendingTransition(R.anim.slide_in_left, R.anim.no_animation)
                        }else{
                            binding.viewPager.setCurrentItem(3,false)
                        }
                    }
                }
                true
            }
        }
    }

    fun loadFragment(fragment: Fragment) {
        Log.d("fDLJShdsjgbdsg","gfjdsbdsgdsgdsgds")
        supportFragmentManager.beginTransaction()
            .add(R.id.fragment_container, fragment).addToBackStack(null)
            .commit()
    }


    fun setScreen(){
        if (ApiConstants.screenType == 2) {
            if (getPreference("isLogin",false)){
                binding.viewPager.setCurrentItem(2, false)
                binding.bottomNavigation.selectedItemId = R.id.navManage
            }else{
                binding.bottomNavigation.selectedItemId = R.id.navHome
            }

            ApiConstants.screenType = 0
        } else if (ApiConstants.screenType == 3) {
            if (getPreference("isLogin",false)){
                binding.viewPager.setCurrentItem(3, false)
                binding.bottomNavigation.selectedItemId = R.id.navAccount
            }else{
                binding.bottomNavigation.selectedItemId = R.id.navHome
            }
            ApiConstants.screenType = 0

        } else {
            binding.viewPager.setCurrentItem(0, false)
            binding.bottomNavigation.selectedItemId = R.id.navHome
        }
    }

    override fun onResume() {
        super.onResume()
        if (ApiConstants.screenType == 2) {
            if (getPreference("isLogin",false)){
                binding.viewPager.setCurrentItem(2, false)
                binding.bottomNavigation.selectedItemId = R.id.navManage
            }else{
                binding.bottomNavigation.selectedItemId = R.id.navHome
            }

            ApiConstants.screenType = 0
        } else if (ApiConstants.screenType == 3) {
            if (getPreference("isLogin",false)){
                binding.viewPager.setCurrentItem(3, false)
                binding.bottomNavigation.selectedItemId = R.id.navAccount
            }else{
                binding.bottomNavigation.selectedItemId = R.id.navHome
            }
            ApiConstants.screenType = 0

        } else {
            binding.viewPager.setCurrentItem(0, false)
            binding.bottomNavigation.selectedItemId = R.id.navHome
        }
    }

    private fun setAppLocale(language: String) {
        val locale = Locale(language)
        val config = resources.configuration
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            config.setLocales(LocaleList.forLanguageTags(language))
        } else
            config.setLocales(LocaleList(locale))
        createConfigurationContext(config)
        savePreference("language",language)

    }
}