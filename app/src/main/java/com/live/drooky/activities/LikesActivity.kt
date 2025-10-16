package com.live.drooky.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import com.live.drooky.R
import com.live.drooky.adapter.CategoryAdapter
import com.live.drooky.adapter.ProductAdapter
import com.live.drooky.databinding.ActivityLikesBinding
import com.live.drooky.fragment.CartFragment
import com.live.drooky.fragment.LoginBottomSheetFragment
import com.live.drooky.model.CategoryModel
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.LibraryItemsResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class LikesActivity : AppCompatActivity(), Observer<Resource<Any>> {
    private lateinit var binding: ActivityLikesBinding
    private var categoryList = ArrayList<CategoryModel>()
    private var categoryAdapter: CategoryAdapter? = null

    private var productList = ArrayList<LibraryItemsResponse.Body>()
    private var productAdapter: ProductAdapter? = null

    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog: LoaderDialog
    private var search = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLikesBinding.inflate(layoutInflater)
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
        setProductAdapter()
        binding.shimmerLayout.startShimmer()
        binding.clMainLayout.gone()
        binding.shimmerLayout.visible()
        getLikeList()

    }

    private fun initListener() {
        with(binding) {
            tvSearch.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    search = s.toString().trim()
                    searchData()
                }

                override fun afterTextChanged(s: Editable?) {
                }
            })
            iv2.setOnClickListener {
                startActivity(Intent(this@LikesActivity, CartFragment::class.java))
            }

            iv1.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    private fun searchData() {
        if (search.isNotEmpty()) {
            val newList = productList.filter {
                it.title.toString().contains(search, true)
            } as ArrayList
            val adapter = ProductAdapter(this, newList)
            binding.rvModel.adapter = adapter
            adapter.loginListener = {model,pos->
                ApiConstants.screenType = 1
                LoginBottomSheetFragment().show(supportFragmentManager, "LoginBottomSheet")
            }

            adapter.likeUnlikeListener = {model,pos->
                val map = HashMap<String, String>()
                map["type"] = model.isLike.toString()
                map["library_id"] = model.id.toString()

                viewModel.likeLibrary(map,this).observe(this){value->
                    when (value.status) {
                        Status.SUCCESS -> {
                            when (value.data) {
                                is CommonResponse -> {
                                }
                            }
                        }
                        Status.LOADING -> {
                        }
                        Status.ERROR -> {
                            showErrorAlert(this, value.message.toString())
                        }
                    }
                }
            }

            if (newList.isNotEmpty()) {
                binding.tvNoDataFound.gone()
            } else {
                binding.tvNoDataFound.visible()
            }
        } else {
            setProductAdapter()
        }
    }

    private fun setProductAdapter() {
        productAdapter = ProductAdapter(this, productList)
        binding.rvModel.adapter = productAdapter
        productAdapter?.loginListener = {model,pos->
            ApiConstants.screenType = 1
            LoginBottomSheetFragment().show(supportFragmentManager, "LoginBottomSheet")
        }

        productAdapter?.likeUnlikeListener = {model,pos->
            val map = HashMap<String, String>()
            map["type"] = model.isLike.toString()
            map["library_id"] = model.id.toString()

            viewModel.likeLibrary(map,this).observe(this){value->
                when (value.status) {
                    Status.SUCCESS -> {
                        when (value.data) {
                            is CommonResponse -> {
                            }
                        }
                    }
                    Status.LOADING -> {
                    }
                    Status.ERROR -> {
                        showErrorAlert(this, value.message.toString())
                    }
                }
            }
        }
    }

    fun getLikeList() {
        viewModel.listLike(this).observe(this, this)
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
//                loaderDialog.dismiss()
                when (value.data) {
                    is LibraryItemsResponse -> {
                        binding.shimmerLayout.stopShimmer()
                        binding.clMainLayout.visible()
                        binding.shimmerLayout.gone()
                        val res = value.data
                        productList.clear()
                        productList.addAll(res.body ?: ArrayList())
                        productList.forEach {
                            it.isLike = 1
                        }
                        productAdapter?.notifyDataSetChanged()

                        if (productList.isNotEmpty()) {
                            binding.tvNoDataFound.gone()
                        } else {
                            binding.tvNoDataFound.visible()
                        }
                    }
                }
            }

            Status.LOADING -> {
//                loaderDialog.show()
            }

            Status.ERROR -> {
                binding.shimmerLayout.stopShimmer()
                binding.clMainLayout.visible()
                binding.shimmerLayout.gone()
//                loaderDialog.dismiss()
                showErrorAlert(this, value.message.toString())
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.shimmerLayout.stopShimmer()
        binding.clMainLayout.visible()
        binding.shimmerLayout.gone()
    }

}