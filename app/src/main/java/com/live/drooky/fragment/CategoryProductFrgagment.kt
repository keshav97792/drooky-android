package com.live.drooky.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.google.android.flexbox.AlignItems
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.JustifyContent
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.live.drooky.R
import com.live.drooky.activities.LikesActivity
import com.live.drooky.adapter.FilterAdapter
import com.live.drooky.adapter.ProductAdapter
import com.live.drooky.databinding.BottomsheetFilterBinding
import com.live.drooky.databinding.FragmentCategoryProductFrgagmentBinding
import com.live.drooky.model.CategoryModel
import com.live.drooky.model.CategoryResponse
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.LibraryItemsResponse
import com.live.drooky.model.ProductModel
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class CategoryProductFrgagment : Fragment(),Observer<Resource<Any>> {
    private lateinit var binding: FragmentCategoryProductFrgagmentBinding
    private var productList = ArrayList<LibraryItemsResponse.Body>()
    private var productAdapter: ProductAdapter? = null
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog: LoaderDialog
    var categoryId = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCategoryProductFrgagmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loaderDialog = LoaderDialog(requireContext())
        categoryId = arguments?.getString("categoryId") ?: ""
        val name = arguments?.getString("name") ?: ""
        binding.tvCategoryName.text = name
        initListener()
        setProductAdapter()
        binding.shimmerLayout.startShimmer()
        binding.clMainLayout.gone()
        binding.shimmerLayout.visible()
        getItemList()
    }

    fun getItemList(){
        val map = HashMap<String, String>()
        map["category_id"] = categoryId
        viewModel.libraryItems(map,requireActivity()).observe(viewLifecycleOwner,this)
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

            mvFilter.setOnClickListener {
                bottomSheetFilter()
            }
        }
    }


/*    private fun productList() {
        productList.clear()
        productList.add(
            ProductModel(
                title = "The \$30 3D Scanner loram ipsum dolor sit amit conseutor",
                image = R.drawable.dummy_product_image1,
                price = "20",
                likeCount = "937"
            )
        )
        productList.add(
            ProductModel(
                title = "Škoda 130 RS 1:24 color, Monte Carlo edition",
                image = R.drawable.product_dummy_image2,
                price = "20",
                likeCount = "937"
            )
        )
        productList.add(
            ProductModel(
                title = "Tumbler Batmobile - Wcad Edition",
                image = R.drawable.product_dummy_image3,
                price = "20",
                likeCount = "937"
            )
        )
        productList.add(
            ProductModel(
                title = "Tumbler Batmobile - Wcad Edition",
                image = R.drawable.product_dummy_image3,
                price = "20",
                likeCount = "937"
            )
        )
        productList.add(
            ProductModel(
                title = "Tumbler Batmobile - Wcad Edition",
                image = R.drawable.product_dummy_image3,
                price = "20",
                likeCount = "937"
            )
        )
        productList.add(
            ProductModel(
                title = "Tumbler Batmobile - Wcad Edition",
                image = R.drawable.product_dummy_image3,
                price = "20",
                likeCount = "937"
            )
        )
        productList.add(
            ProductModel(
                title = "Wolf, Articulated Fidget Figure, 3mf Included",
                image = R.drawable.product_dummy_image4,
                price = "20",
                likeCount = "937"
            )
        )
        productList.add(
            ProductModel(
                title = "Wolf, Articulated Fidget Figure, 3mf Included",
                image = R.drawable.product_dummy_image4,
                price = "20",
                likeCount = "937"
            )
        )
    }*/

    private fun setProductAdapter() {
        productAdapter = ProductAdapter(requireContext(), productList)
        binding.rvModel.adapter = productAdapter

        productAdapter?.likeUnlikeListener = {model,pos->
            val map = HashMap<String, String>()
            map["type"] = model.isLike.toString()
            map["library_id"] = model.id.toString()

            viewModel.likeLibrary(map,requireActivity()).observe(viewLifecycleOwner){value->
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

    private fun bottomSheetFilter() {
        val dialog = BottomSheetDialog(requireContext(), R.style.CustomBottomSheetDialogTheme)
        val filterBinding = BottomsheetFilterBinding.inflate(layoutInflater)
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.setContentView(filterBinding.root)
        dialog.setCancelable(true)

        val materialPrintList = ArrayList<CategoryModel>()
        materialPrintList.addAll(
            listOf(
                CategoryModel(name = "Multi"),
                CategoryModel(name = "Single Print")
            )
        )

        val printTypeList = ArrayList<CategoryModel>()
        printTypeList.addAll(
            listOf(
                CategoryModel(name = "FDM"), CategoryModel(name = "SLA"),
                CategoryModel(name = "SLS"),
                CategoryModel(name = "DLP")
            )
        )

        val printMaterialList = ArrayList<CategoryModel>()
        printMaterialList.addAll(
            listOf(
                CategoryModel(name = "PLA"),
                CategoryModel(name = "ABS TPU"),
                CategoryModel(name = "Nylon")
            )
        )

        val materialColorList = ArrayList<CategoryModel>()
        materialColorList.addAll(
            listOf(
                CategoryModel(name = "Red"),
                CategoryModel(name = "Yellow Green"),
                CategoryModel(name = "Orange"),
                CategoryModel(name = "Grey"),
                CategoryModel(name = "Black"),
                CategoryModel(name = "Translucent"),
                CategoryModel(name = "White")
            )
        )

        with(filterBinding) {
            val layoutManager = FlexboxLayoutManager(context)
            layoutManager.flexDirection = FlexDirection.ROW
            rvMaterialPrint.layoutManager = layoutManager
            val materialAdapter = FilterAdapter(requireContext(), materialPrintList)
            rvMaterialPrint.adapter = materialAdapter

            val layoutManager1 = FlexboxLayoutManager(context)
            layoutManager1.flexDirection = FlexDirection.ROW
            rvPrintType.layoutManager = layoutManager1
            val printTypeAdapter = FilterAdapter(requireContext(), printTypeList)
            rvPrintType.adapter = printTypeAdapter

            val layoutManager2 = FlexboxLayoutManager(context)
            layoutManager2.flexDirection = FlexDirection.ROW
            rvPrintMaterial.layoutManager = layoutManager2
            val printMaterialAdapter = FilterAdapter(requireContext(), printMaterialList)
            rvPrintMaterial.adapter = printMaterialAdapter

            val layoutManager3 = FlexboxLayoutManager(context)
            layoutManager3.flexDirection = FlexDirection.ROW
            rvMaterialColor.layoutManager = layoutManager3
            val materialColorAdapter = FilterAdapter(requireContext(), materialColorList)
            rvMaterialColor.adapter = materialColorAdapter

            lifecycleScope.launch {
                delay(100)
                materialAdapter.notifyDataSetChanged()
                printTypeAdapter.notifyDataSetChanged()
                printMaterialAdapter.notifyDataSetChanged()
                materialColorAdapter.notifyDataSetChanged()
            }

            cvConfirm.setOnClickListener {
                dialog.dismiss()
            }

            cvReset.setOnClickListener {
                dialog.dismiss()
            }
        }

        dialog.show()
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

    override fun onDestroy() {
        super.onDestroy()
        binding.shimmerLayout.stopShimmer()
        binding.clMainLayout.visible()
        binding.shimmerLayout.gone()
    }

}