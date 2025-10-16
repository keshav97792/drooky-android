package com.live.drooky

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.animation.ScaleAnimation
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson
import com.live.drooky.activities.VIewModelActivity
import com.live.drooky.activities.ViewProfileActivity
import com.live.drooky.adapter.ItemDetailAdapter
import com.live.drooky.adapter.ProductDetailsAdapter
import com.live.drooky.adapter.ProductFilesAdapter
import com.live.drooky.adapter.ProductSliderAdapter
import com.live.drooky.adapter.SingleMultiAdapter
import com.live.drooky.databinding.ActivityProductDetailBinding
import com.live.drooky.fragment.CartFragment
import com.live.drooky.fragment.LoginBottomSheetFragment
import com.live.drooky.model.CategoryModel
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.FilamentListResponse
import com.live.drooky.model.LibraryDetailResponse
import com.live.drooky.model.ProductBannerModel
import com.live.drooky.model.SingleMultiModel
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.formatCountSafe
import com.live.drooky.utils.formatIsoDateToReadable
import com.live.drooky.utils.formatMinutesToHoursAndMinutes
import com.live.drooky.utils.formatToGrams
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.utils.stringDoubleDigitFormat
import com.live.drooky.utils.visible
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.getValue

@AndroidEntryPoint
class ProductDetailActivity : AppCompatActivity(), Observer<Resource<Any>> {

    private lateinit var binding: ActivityProductDetailBinding
    private lateinit var adapter: ProductFilesAdapter
    private lateinit var detailsAdapter: ProductDetailsAdapter
    private var filesList = ArrayList<LibraryDetailResponse.Body.Folder>()
    private var filamentList = ArrayList<FilamentListResponse.Body>()
    private var libraryId = ""
    private var value = 1
    private var singleMultiModel = ArrayList<SingleMultiModel>()
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog: LoaderDialog
    private var data: LibraryDetailResponse.Body? = null
    private var showDialog = true
    private var singleMultiAdapter: SingleMultiAdapter? = null

    private var spinnerColorList = ArrayList<String>()

    private var infill = "0.2"
    private var printMaterial = ""
    private var printerType = ""
    private var weight = ""
    private var euroPrice = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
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
                bottom = systemBars.bottom,
                right = systemBars.right,
                top = systemBars.top
            )
            insets
        }
        loaderDialog = LoaderDialog(this)
        libraryId = intent.getStringExtra("id") ?: ""
        initListener()

        binding.iv1.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        setSpinnerMaterialPrint()
        binding.shimmerLayout.startShimmer()
        binding.clMainLayout.gone()
        binding.shimmerLayout.visible()
        showDialog = false
        getDetail()
    }

    private fun getDetail() {
        val map = HashMap<String, String>()
        map["library_id"] = libraryId
        viewModel.libraryDetail(map, this).observe(this, this)
    }

    private fun initListener() {
        with(binding) {
            cvLayout.setOnClickListener {
                val folderStlFiles: List<LibraryDetailResponse.Body.Folder.File> =
                    data?.folder?.flatMap { folder ->
                        folder.files.orEmpty().filter { isStlFile(it) }
                    } ?: emptyList()

                val arrayList = ArrayList<LibraryDetailResponse.Body.Folder.File>()
                arrayList.addAll(folderStlFiles)

                if (arrayList.isEmpty()) {
                    showErrorAlert(this@ProductDetailActivity, "No Model available!")
                } else {
                    startActivity(
                        Intent(
                            this@ProductDetailActivity, VIewModelActivity::class.java
                        ).apply {
                            putExtra("data", arrayList)
                            putExtra("from", "product")
                        })
                }

            }

            iv2.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    startActivity(Intent(this@ProductDetailActivity, CartFragment::class.java))
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(
                        this@ProductDetailActivity.supportFragmentManager, "LoginBottomSheet"
                    )
                }
            }

            tvDecrement.setOnClickListener {
                if (value > 1) {
                    value -= 1
                    tvValue.setText(value.toString())
                    tvValue.setSelection(tvValue.text.length)
                }
            }

            tvIncrement.setOnClickListener {
                value += 1
                tvValue.setText(value.toString())
                tvValue.setSelection(tvValue.text.length)
            }

            tvValue.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    p0: CharSequence?, p1: Int, p2: Int, p3: Int
                ) {
                }

                override fun onTextChanged(
                    p0: CharSequence?, p1: Int, p2: Int, p3: Int
                ) {
                    if (p0.toString().isNotEmpty()) {
                        value = p0.toString().toInt()
                    } else {
                        value = 0
                    }
                }

                override fun afterTextChanged(p0: Editable?) {

                }

            })

            txtViewProfile.setOnClickListener {
                val id = if (!this@ProductDetailActivity.data?.author_override.isNullOrEmpty()) {
                    this@ProductDetailActivity.data?.author_override.toString()
                } else {
                    this@ProductDetailActivity.data?.user_id.toString()
                }
                val name = if (!data?.author_override.isNullOrEmpty()) {
                    data?.author_override ?: ""
                } else {
                    data?.username ?: ""
                }
                startActivity(
                    Intent(
                        this@ProductDetailActivity, ViewProfileActivity::class.java
                    ).apply {
                        putExtra("userId", id)
                        putExtra(
                            "name", name
                        )
                    })
            }

            iv8.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    if (data?.isLike == 1) {
                        data?.isLike = 0
                        data?.totalLikes = (data?.totalLikes ?: 0) - 1
                        iv8.setImageResource(R.drawable.ic_heart)
                    } else {
                        data?.totalLikes = (data?.totalLikes ?: 0) + 1
                        data?.isLike = 1
                        iv8.setImageResource(R.drawable.fille_heart)
                    }

                    val map = HashMap<String, String>()
                    map["type"] = data?.isLike.toString()
                    map["library_id"] = data?.id.toString()

                    viewModel.likeLibrary(map, this@ProductDetailActivity)
                        .observe(this@ProductDetailActivity) { value ->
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
                                    showErrorAlert(
                                        this@ProductDetailActivity, value.message.toString()
                                    )
                                }
                            }
                        }
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(supportFragmentManager, "LoginBottomSheet")
                }
            }

            clAddtocart.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    if (binding.spinnerSeeThis.selectedItem == "How will you use this?") {
                        showErrorAlert(
                            this@ProductDetailActivity,
                            getString(R.string.please_select_how_will_you_use_this)
                        )
                        return@setOnClickListener
                    }

                    /* val printType =
                         singleMultiModel.any { it.printType.isNullOrEmpty() || it.printType == "Select" }

                     if (printType) {
                         showErrorAlert(
                             this@ProductDetailActivity, getString(R.string.please_select_print_type)
                         )
                         return@setOnClickListener
                     }
                     val materialType =
                         singleMultiModel.any { it.printMaterial.isNullOrEmpty() || it.printMaterial == "Select" }

                     if (materialType) {
                         showErrorAlert(
                             this@ProductDetailActivity,
                             getString(R.string.please_select_material_type_2)
                         )
                         return@setOnClickListener
                     }

                     val colorType =
                         singleMultiModel.any { it.color.isNullOrEmpty() || it.color == "Select" }
 */
                    if (binding.spinnerColor.selectedItem == "Select Color") {
                        showErrorAlert(
                            this@ProductDetailActivity, getString(R.string.please_select_color_4)
                        )
                        return@setOnClickListener
                    }

                    if (value < 1) {
                        showErrorAlert(
                            this@ProductDetailActivity, getString(R.string.please_select_quantity)
                        )
                        return@setOnClickListener
                    }

                    /* val selectedList = singleMultiModel.filter {
                         it.printType != "Select" && it.printMaterial != "Select" && it.color != "Select"
                     }*/

                    val jsonArray = JSONArray()
                    val jsonObject = JSONObject()
                    jsonObject.put("print_type", printerType)
                    jsonObject.put("print_material", printMaterial)
                    jsonObject.put("color", binding.spinnerColor.selectedItem.toString())
                    jsonArray.put(jsonObject)
                    /* for (item in selectedList) {
                         val jsonObject = JSONObject()
                         jsonObject.put("print_type", item.printType)
                         jsonObject.put("print_material", item.printMaterial)
                         jsonObject.put("color", item.color)
                         jsonArray.put(jsonObject)
                     }*/
                    val price =
                        (data?.price ?: 0).toString().toDouble() * binding.tvValue.text.toString()
                            .toInt()
                    val totalPrice = stringDoubleDigitFormat(price)
                    val map = HashMap<String, String>()
                    map["quality"] = binding.tvValue.text.toString().trim()
                    map["amount"] = totalPrice.toString()
                    map["library_id"] = libraryId
                    map["print_setting"] = jsonArray.toString()
                    val stlFile = data?.folder       // folder is a list
                        ?.flatMap {
                            it?.files ?: emptyList()
                        }   // collect all files from all folders
                        ?.firstOrNull { file ->
                            file?.original_name?.endsWith(".stl", ignoreCase = true) == true
                        }

                    map["image"] = stlFile?.storage_key ?: "dummy"

                    for ((key, value) in map) {
                        Log.d("CartMap", "$key : $value")
                    }

                    viewModel.addToCart(map, this@ProductDetailActivity)
                        .observe(this@ProductDetailActivity) { value ->
                            when (value.status) {
                                Status.SUCCESS -> {
                                    loaderDialog.dismiss()
                                    when (value.data) {
                                        is CommonResponse -> {
                                            val res = value.data
                                            showMessageAlert(
                                                this@ProductDetailActivity,
                                                value.data.msg.toString()
                                            )
                                        }
                                    }
                                }

                                Status.LOADING -> {
                                    loaderDialog.show()
                                }

                                Status.ERROR -> {
                                    loaderDialog.dismiss()
                                    showErrorAlert(
                                        this@ProductDetailActivity, value.message.toString()
                                    )
                                }
                            }
                        }
                } else {
                    ApiConstants.screenType = 1
                    LoginBottomSheetFragment().show(supportFragmentManager, "LoginBottomSheet")
                }
            }

            tvDetails.setOnClickListener {
//                setDetailsAdapter()
                txtDescription1.visible()
                tvDesc.visible()
                rvProductDetails.gone()
                viewDetails.visible()
                viewDetails.setBackgroundColor(
                    ContextCompat.getColor(
                        this@ProductDetailActivity, R.color.red
                    )
                )
                tvDetails.setTextColor(
                    ContextCompat.getColor(
                        this@ProductDetailActivity, R.color.white
                    )
                )
                viewFiles.gone()
                tvFiles.setTextColor(
                    ContextCompat.getColor(
                        this@ProductDetailActivity, R.color.text_color_grey
                    )
                )
            }

            tvFiles.setOnClickListener {
                setFilesAdapter()
                txtDescription1.gone()
                tvDesc.gone()
                rvProductDetails.visible()
                viewFiles.visible()
                viewFiles.setBackgroundColor(
                    ContextCompat.getColor(
                        this@ProductDetailActivity, R.color.red
                    )
                )
                tvFiles.setTextColor(
                    ContextCompat.getColor(
                        this@ProductDetailActivity, R.color.white
                    )
                )

                viewDetails.gone()
                tvDetails.setTextColor(
                    ContextCompat.getColor(
                        this@ProductDetailActivity, R.color.text_color_grey
                    )
                )
            }
        }
    }

    private fun setDetailsAdapter() {
        detailsAdapter = ProductDetailsAdapter(this)
        binding.rvProductDetails.adapter = detailsAdapter
    }

    private fun setFilesAdapter() {
        adapter = ProductFilesAdapter(this, filesList)
        binding.rvProductDetails.adapter = adapter
    }

    private fun setListAdapter() {
        data?.let {

            val list = ArrayList<CategoryModel>()
            val folders = data?.folder.orEmpty()

            val modelFiles = folders.flatMap { folder ->
                folder.files.orEmpty().filter { it.mime_type?.startsWith("model/") == true }
            }
            list.addAll(
                listOf(
                    CategoryModel(
                        name = formatMinutesToHoursAndMinutes(it.time ?: ""),
                        image = R.drawable.ic_clock_white
                    ),
                    CategoryModel(name = formatToGrams(it.gram ?: ""), image = R.drawable.ic_gram),
                    CategoryModel(name = it.print_type ?: "", image = R.drawable.fdm_icon),
                    CategoryModel(name = it.print_material ?: "", image = R.drawable.pla_icon),
                    CategoryModel(
                        name = (if (modelFiles.isEmpty()) "0" else modelFiles.size.toString()) + " parts",
                        image = R.drawable.part_icon
                    ),
                )
            )

            val layoutManager = FlexboxLayoutManager(this)
            layoutManager.flexDirection = FlexDirection.ROW
            binding.rvList.layoutManager = layoutManager

            val adapter = ItemDetailAdapter(this, list)
            binding.rvList.adapter = adapter

            lifecycleScope.launch {
                delay(100)
                adapter.notifyDataSetChanged()
            }
        }


    }


    private fun setSpinnerMaterialPrint() {

        binding.tv7.visible()
        binding.llApplyCoupon.visible()
        binding.llQuantity.visible()
        setSee()

        /*  singleMultiModel.clear()
          singleMultiModel.add(SingleMultiModel(list = filamentList))

          setSingleMultiAdapter()
  */
    }

    /*  private fun setSingleMultiAdapter() {
          singleMultiAdapter = SingleMultiAdapter(this, singleMultiModel)
          binding.rvSingleMulti.adapter = singleMultiAdapter
      }
  */

    private fun setSpinnerColor() {
        val shadeList =
            filamentList.distinctBy { it.color.toString().trim() }.map { it.color ?: "" }.sorted()
        val modelShades =
            filamentList.distinctBy { it.color.toString().trim() }.sortedBy { it.color }
        spinnerColorList.clear()
        spinnerColorList.add("Select Color")
        spinnerColorList.addAll(shadeList)
        val arrayAdapter: ArrayAdapter<String> =
            ArrayAdapter(this, R.layout.select_spinner, spinnerColorList)
        arrayAdapter.setDropDownViewResource(R.layout.select_spinner)
        binding.spinnerColor.adapter = arrayAdapter
        binding.spinnerColor.dropDownVerticalOffset = 140

        binding.spinnerColor.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                try {
                    val textView: View = (parent?.getChildAt(0) as View)
                    val tvSpinner = textView.findViewById<TextView>(R.id.tvSpinner)

                    if (position == 0) {
                        tvSpinner.setTextColor(
                            ContextCompat.getColorStateList(
                                this@ProductDetailActivity, R.color.text_color_grey
                            )
                        )
                        weight = ""
                        euroPrice = ""
                    } else {
                        tvSpinner.setTextColor(
                            ContextCompat.getColorStateList(
                                this@ProductDetailActivity, R.color.white
                            )
                        )
                        weight = modelShades[position].weight_g ?: ""
                        euroPrice = modelShades[position].eur_price ?: ""
                        Log.d("dsfsgsg", weight)
                        Log.d("dsfsgsg", euroPrice)
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setSee() {
        val seeList = ArrayList<String>()
        seeList.add("How will you use this?")
        seeList.add("Everyday Indoor Use")
        seeList.add("Functional Parts & Prototypes")
        seeList.add("Heavy Duty & Outdoor Use")
//        seeList.add("High-Res Miniatures & Models")
        val arrayAdapter: ArrayAdapter<String> =
            ArrayAdapter(this, R.layout.select_spinner, seeList)
        arrayAdapter.setDropDownViewResource(R.layout.select_spinner)
        binding.spinnerSeeThis.adapter = arrayAdapter
        binding.spinnerSeeThis.dropDownVerticalOffset = 140

        binding.spinnerSeeThis.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?, view: View?, position: Int, id: Long
                ) {
                    try {
                        val textView: View = (parent?.getChildAt(0) as View)
                        val tvSpinner = textView.findViewById<TextView>(R.id.tvSpinner)


                        if (position == 1) {
                            infill = "20%"
                            printMaterial = "PLA"
                            printerType = "FDM"
                        } else if (position == 2) {
                            infill = "20%"
                            printMaterial = "PETG"
                            printerType = "FDM"


                        } else if (position == 3) {
                            infill = "30%"
                            printMaterial = "ASA"
                            printerType = "FDM"

                        } else if (position == 4) {
                            infill = "100%"
                            printMaterial = "Regular Resin"
                            printerType = "SLA"

                        }

                        if (position == 0) {
                            tvSpinner.setTextColor(
                                ContextCompat.getColorStateList(
                                    this@ProductDetailActivity, R.color.text_color_grey
                                )
                            )
                            infill = ""
                            printMaterial = ""
                            printerType = ""
                        } else {
                            tvSpinner.setTextColor(
                                ContextCompat.getColorStateList(
                                    this@ProductDetailActivity, R.color.white
                                )
                            )
                        }


                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {/* if (showDialog){
                     loaderDialog.dismiss()
                 }*/

                when (value.data) {
                    is LibraryDetailResponse -> {
                        binding.shimmerLayout.stopShimmer()
                        binding.clMainLayout.visible()
                        binding.shimmerLayout.gone()
                        val res = value.data
                        data = res.body ?: LibraryDetailResponse.Body()
                        setData()
                    }
                }
            }

            Status.LOADING -> {/* if (showDialog){
                     loaderDialog.show()
                 }*/
            }

            Status.ERROR -> {
                binding.shimmerLayout.stopShimmer()
                binding.clMainLayout.visible()
                binding.shimmerLayout.gone()/* if (showDialog){
                     loaderDialog.dismiss()
                 }*/

                showErrorAlert(this, value.message.toString())
            }
        }
    }

    private fun setData() {
        with(binding) {
            data?.let {
                tv9.text = it.title ?: ""
                tvProductPrice.text = buildString {
                    append("€")
                    append(it.price)
                }
                if (data?.isLike == 1) {
                    iv8.setImageResource(R.drawable.fille_heart)
                } else {
                    iv8.setImageResource(R.drawable.ic_heart)
                }
                setListAdapter()/*  tvRecomendedPrintingProfile.text = buildString {
                      append("Recommended Print Profile: ")
                      append(it.print_type ?: "")
                      append(" Printing - ")
                      append(it.print_material ?: "")
                  }*/

                txtSellerName.text = buildString {
                    if (!it.author_override.isNullOrEmpty()) {
                        append(it.author_override ?: "")
                    } else {
                        append(it.username ?: "")
                    }
                }

                tvDate.text = formatIsoDateToReadable(it.createdAt ?: "")
                tvLike.text = formatCountSafe(it.totalLikes ?: 0)
                tvLicense.text = data?.license ?: ""
                tvDesc.text = data?.description ?: ""
                tvDesc.visible()
                rvProductDetails.gone()

                filesList.clear()
                filesList.addAll(data?.folder ?: ArrayList())

                setSliderAdapter()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        getFilamentList()
    }


    private fun getFilamentList() {
        viewModel.getFilamentList(this).observe(this) { value ->
            when (value.status) {
                Status.SUCCESS -> {
//                    loaderDialog.dismiss()
                    when (value.data) {
                        is FilamentListResponse -> {
                            val res = value.data
                            filamentList.clear()
                            filamentList.addAll(res.body ?: ArrayList())
                            setSpinnerColor()

//                            setSingleMultiAdapter()
                            /* setSpinnerMaterial()
                             setSpinnerColor()*/
                        }
                    }
                }

                Status.LOADING -> {
//                    loaderDialog.show()
                }

                Status.ERROR -> {
//                    loaderDialog.dismiss()
                    showErrorAlert(this, value.message.toString())
                }
            }
        }
    }

    private fun isStlFile(file: LibraryDetailResponse.Body.Folder.File): Boolean {
        val mime = file.mime_type?.lowercase() ?: ""
        val key = file.storage_key?.lowercase() ?: ""

        // STL if mime is exactly "model/stl" or file name ends with .stl
        return mime == "model/stl" || key.endsWith(".stl")
    }

    private fun isNonStlImage(file: LibraryDetailResponse.Body.Folder.File): Boolean {
        val mime = file.mime_type?.lowercase() ?: ""
        val key = file.storage_key?.lowercase() ?: ""

        if (mime == "model/stl" || key.endsWith(".stl")) return false

        if (mime.startsWith("image/")) return true

        return key.endsWith(".jpg") || key.endsWith(".jpeg") || key.endsWith(".png") || key.endsWith(
            ".webp"
        ) || key.endsWith(".gif") || key.endsWith(".bmp") || key.endsWith(".svg")
    }

    private fun setSliderAdapter() {
        with(binding) {
            val folderImageKeys: List<String> = data?.folder?.flatMap { folder ->
                folder.files.orEmpty().filter { isNonStlImage(it) }
                    .mapNotNull { it.storage_key }
            } ?: emptyList()
            val modelList = folderImageKeys.map {
                ProductBannerModel(
                    image = it, id = 0, type = 0
                )
            } as ArrayList<ProductBannerModel>

            if (modelList.isEmpty()) {
                modelList.add(
                    ProductBannerModel(
                        image = "", id = 0, type = 0
                    )
                )
            }

            ivTrainerImage.adapter = ProductSliderAdapter(this@ProductDetailActivity, modelList)
            TabLayoutMediator(tabLayout, ivTrainerImage) { tab, _ ->
                tab.setIcon(R.drawable.dot_unselected)
            }.attach()

            if (modelList.size > 1) {
                tabLayout.visible()
            } else {
                tabLayout.gone()
            }

            tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    tab.setIcon(R.drawable.dot_selected)
                    val scaleUp = ScaleAnimation(
                        1.0f, 1.0f,  // Start and end X scale
                        1.0f, 1.0f,  // Start and end Y scale
                        ScaleAnimation.RELATIVE_TO_SELF, 0.5f, ScaleAnimation.RELATIVE_TO_SELF, 0.5f
                    ).apply {
                        duration = 200
                        fillAfter = true
                    }
                    tab.view.startAnimation(scaleUp)
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {
                    tab.setIcon(R.drawable.dot_unselected)
                    val scaleDown = ScaleAnimation(
                        1.0f, 1.0f,  // Start and end X scale
                        1.0f, 1.0f,  // Start and end Y scale
                        ScaleAnimation.RELATIVE_TO_SELF, 0.5f, ScaleAnimation.RELATIVE_TO_SELF, 0.5f
                    ).apply {
                        duration = 200
                        fillAfter = true
                    }
                    tab.view.startAnimation(scaleDown)
                }

                override fun onTabReselected(tab: TabLayout.Tab) {
                }
            })
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        binding.shimmerLayout.stopShimmer()
        binding.clMainLayout.visible()
        binding.shimmerLayout.gone()
    }

}