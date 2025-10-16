package com.live.drooky.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.live.drooky.R
import com.live.drooky.adapter.OrderFragmentStateAdapter
import com.live.drooky.databinding.OrderHistoryFragmentBinding
import com.live.drooky.model.NearBySupplierResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrderHistoryFragment : Fragment(){

    private lateinit var binding: OrderHistoryFragmentBinding
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = OrderHistoryFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loaderDialog = LoaderDialog(requireContext())

        initListener()
    }


    private fun initListener() {
        setUpTabViewPager()
        binding.apply {
        }
    }

    private fun setUpTabViewPager() {
        val adapter = OrderFragmentStateAdapter(requireActivity())
        binding.viewpager.adapter = adapter

        val tabTitles = listOf(getString(R.string.in_progress),getString(R.string.completed),getString(R.string.cancelled))
        TabLayoutMediator(binding.tabLayout, binding.viewpager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }

}