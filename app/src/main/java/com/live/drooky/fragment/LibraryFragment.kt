package com.live.drooky.fragment

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.live.drooky.R
import com.live.drooky.activities.LikesActivity
import com.live.drooky.activities.MainActivity
import com.live.drooky.adapter.CategoryAdapter
import com.live.drooky.adapter.ProductAdapter
import com.live.drooky.databinding.FragmentLibraryBinding
import com.live.drooky.model.CategoryResponse
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.LibraryItemsResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Timer
import java.util.TimerTask
import kotlin.getValue

@AndroidEntryPoint
class LibraryFragment : Fragment(), Observer<Resource<Any>> {
    private lateinit var binding: FragmentLibraryBinding
    private var categoryList = ArrayList<CategoryResponse.Body>()
    private var categoryAdapter: CategoryAdapter? = null

    private var productList = ArrayList<LibraryItemsResponse.Body>()
    private var productAdapter: ProductAdapter? = null

    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog: LoaderDialog
    private var categoryId = ""
    private var search = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loaderDialog = LoaderDialog(requireContext())
        initListener()
        setCategoryAdapter()
        setProductAdapter()
        binding.shimmerLayout.startShimmer()
        binding.clMainLayout.gone()
        binding.shimmerLayout.visible()
        getCategoryList()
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

            txtAllCategories.setOnClickListener {
                with(requireActivity() as MainActivity) {
                    Log.d("dfdbdbfds", "dssfdsdsfdsfdas")
                    loadFragment(AllCategoriesFragment())
                }
            }
            ivLike.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    startActivity(Intent(requireContext(), LikesActivity::class.java))
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(
                        requireActivity().supportFragmentManager,
                        "LoginBottomSheet"
                    )
                }
            }
            ivCart.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    startActivity(Intent(requireContext(), CartFragment::class.java))
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(
                        requireActivity().supportFragmentManager,
                        "LoginBottomSheet"
                    )
                }

            }
        }
    }

    private fun setCategoryAdapter() {
        categoryAdapter = CategoryAdapter(requireContext(), categoryList)
        binding.rvCategory.adapter = categoryAdapter

        categoryAdapter?.clickListener = { model, pos ->
            categoryId = (model.id ?: "").toString()
            getItemList()
        }

    }

    fun getCategoryList() {
        viewModel.getCategory(requireActivity()).observe(viewLifecycleOwner, this)
    }

    fun getItemList() {
        val map = HashMap<String, String>()
        map["category_id"] = categoryId
        viewModel.libraryItems(map, requireActivity()).observe(viewLifecycleOwner, this)
    }

    private fun setProductAdapter() {
        productAdapter = ProductAdapter(requireContext(), productList)
        binding.rvModel.adapter = productAdapter

        productAdapter?.loginListener = { model, pos ->
            ApiConstants.screenType = 1
            LoginBottomSheetFragment().show(
                requireActivity().supportFragmentManager,
                "LoginBottomSheet"
            )
        }

        productAdapter?.likeUnlikeListener = { model, pos ->
            val map = HashMap<String, String>()
            map["type"] = model.isLike.toString()
            map["library_id"] = model.id.toString()

            viewModel.likeLibrary(map, requireActivity()).observe(viewLifecycleOwner) { value ->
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
                        showErrorAlert(requireActivity(), value.message.toString())
                    }
                }
            }
        }
    }

    private fun searchData() {
        if (search.isNotEmpty()) {
            val newList = productList.filter {
                it.title.toString().contains(search, true)
            } as ArrayList
            val adapter = ProductAdapter(requireContext(), newList)
            binding.rvModel.adapter = adapter
            adapter.loginListener = { model, pos ->
                ApiConstants.screenType = 1
                LoginBottomSheetFragment().show(
                    requireActivity().supportFragmentManager,
                    "LoginBottomSheet"
                )
            }
            if (newList.isNotEmpty()) {
                binding.tvNoDataFound.gone()
            } else {
                binding.tvNoDataFound.visible()
            }

            adapter.likeUnlikeListener = { model, pos ->
                val map = HashMap<String, String>()
                map["type"] = model.isLike.toString()
                map["library_id"] = model.id.toString()

                viewModel.likeLibrary(map, requireActivity()).observe(viewLifecycleOwner) { value ->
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
                            showErrorAlert(requireActivity(), value.message.toString())
                        }
                    }
                }
            }
        } else {
            setProductAdapter()
        }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
//                loaderDialog.dismiss()
                when (value.data) {
                    is CategoryResponse -> {
                        val res = value.data
                        categoryList.clear()
                        categoryList.addAll(res.body ?: ArrayList())
                        categoryList.add(0, CategoryResponse.Body(name = "All"))
                        categoryList.firstOrNull()?.isSelected = true
                        categoryAdapter?.notifyDataSetChanged()
                    }

                    is LibraryItemsResponse -> {
                        binding.shimmerLayout.stopShimmer()
                        binding.clMainLayout.visible()
                        binding.shimmerLayout.gone()
                        val res = value.data
                        productList.clear()
                        productList.addAll(res.body ?: ArrayList())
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
                showErrorAlert(requireActivity(), value.message.toString())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        getItemList()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.shimmerLayout.stopShimmer()
        binding.clMainLayout.visible()
        binding.shimmerLayout.gone()
    }

}