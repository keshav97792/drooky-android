package com.live.drooky.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.live.drooky.activities.LikesActivity
import com.live.drooky.activities.MainActivity
import com.live.drooky.adapter.AllCategoryAdapter
import com.live.drooky.databinding.FragmentAllCategoriesBinding
import com.live.drooky.model.CategoryModel
import com.live.drooky.model.CategoryResponse
import com.live.drooky.model.LibraryItemsResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class AllCategoriesFragment : Fragment(), Observer<Resource<Any>> {
    private lateinit var binding: FragmentAllCategoriesBinding
    private var categoryList = ArrayList<CategoryResponse.Body>()
    private var categoryAdapter: AllCategoryAdapter? = null

    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog: LoaderDialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAllCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loaderDialog = LoaderDialog(requireContext())
        initListener()
        setCategoryAdapter()
        getCategoryList()
    }

    fun getCategoryList() {
        viewModel.getCategory(requireActivity()).observe(viewLifecycleOwner, this)
    }

    private fun initListener() {
        with(binding) {
            ivLike.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    startActivity(Intent(requireContext(), LikesActivity::class.java))
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(requireActivity().supportFragmentManager, "LoginBottomSheet")
                }
            }
            ivCart.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    startActivity(Intent(requireContext(), CartFragment::class.java))
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(requireActivity().supportFragmentManager, "LoginBottomSheet")
                }

            }

            iv1.setOnClickListener {
                requireActivity().supportFragmentManager.popBackStack()
            }

            tv3.setOnClickListener {
                requireActivity().supportFragmentManager.popBackStack()
            }
        }
    }

    /* private fun setCategoryList() {
         categoryList.clear()
         categoryList.add(CategoryModel(name = "Art", isSelected = false))
         categoryList.add(CategoryModel(name = "Coin & Badges", isSelected = false))
         categoryList.add(CategoryModel(name = "Education", isSelected = false))
         categoryList.add(CategoryModel(name = "Fashion", isSelected = false))
         categoryList.add(CategoryModel(name = "Generative 3D Models", isSelected = false))
         categoryList.add(CategoryModel(name = "Hobby & DIY", isSelected = false))
         categoryList.add(CategoryModel(name = "Household", isSelected = false))
         categoryList.add(CategoryModel(name = "Miniatures", isSelected = false))
         categoryList.add(CategoryModel(name = "Others", isSelected = false))
         categoryList.add(CategoryModel(name = "Sculptures", isSelected = false))
         categoryList.add(CategoryModel(name = "Tools", isSelected = false))
         categoryList.add(CategoryModel(name = "Toy & Games", isSelected = false))
     }*/

    private fun setCategoryAdapter() {
        categoryAdapter = AllCategoryAdapter(requireContext(), categoryList)
        binding.rvAllCategories.adapter = categoryAdapter

        categoryAdapter?.onClick = { pos, model ->
            with(requireActivity() as MainActivity) {
                val bundle = Bundle()
                bundle.putString("categoryId", model.id.toString())
                bundle.putString("name", model.name.toString())
                val fragment = CategoryProductFrgagment()
                fragment.arguments = bundle
                loadFragment(fragment)
            }
        }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is CategoryResponse -> {
                        val res = value.data
                        categoryList.clear()
                        categoryList.addAll(res.body ?: ArrayList())
                        categoryAdapter?.notifyDataSetChanged()
                    }
                }
            }

            Status.LOADING -> {
                loaderDialog.show()
            }

            Status.ERROR -> {
                loaderDialog.dismiss()
                showErrorAlert(requireActivity(), value.message.toString())
            }
        }
    }

}