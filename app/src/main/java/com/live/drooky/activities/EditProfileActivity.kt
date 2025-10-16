package com.live.drooky.activities

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.live.drooky.R
import com.live.drooky.databinding.ActivityEditProfileBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.model.EditProfileResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.ImagePickerActivity
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.longToTime
import com.live.drooky.utils.prepareFilePart
import com.live.drooky.utils.savePreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.Calendar

@AndroidEntryPoint
class EditProfileActivity : ImagePickerActivity(), Observer<Resource<Any>> {
    private lateinit var binding : ActivityEditProfileBinding
    private var image = ""
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog

    override fun selectedImage(imagePath: String?, code: Int) {
        imagePath?.let {
            image = it
            Glide.with(this).load(it).into(binding.ivProfile)
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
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

        setData()
        initListener()
    }

    private fun setData() {
        with(binding){
            Glide.with(this@EditProfileActivity).load(ApiConstants.IMAGE_BASE_URL+getPreference("image","")).placeholder(
                R.drawable.ic_placeholder).into(binding.ivProfile)
            etFname.setText(getPreference("fName",""))
            etLname.setText(getPreference("lName",""))
            etEmail.setText(getPreference("email",""))
            etOrganizer.setText(getPreference("org",""))
            etDOB.setText(getPreference("dob","").replace("00-00-0000",""))
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,R.style.MyAppTheme,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, selectedDay)
                }
                    val date = longToTime(selectedCalendar.time.time,"dd-MM-yyyy")
                    binding.etDOB.setText(date)

            },
            year, month, day
        )
        val minCalender = Calendar.getInstance()
        datePickerDialog.datePicker.maxDate = minCalender.time.time
        datePickerDialog.show()
        datePickerDialog.getButton(DatePickerDialog.BUTTON_NEGATIVE).textSize = 14f
        datePickerDialog.getButton(DatePickerDialog.BUTTON_POSITIVE).textSize = 14f
        datePickerDialog.getButton(DatePickerDialog.BUTTON_NEGATIVE).setTextColor(
            ContextCompat.getColor(this, R.color.red))
        datePickerDialog.getButton(DatePickerDialog.BUTTON_POSITIVE).setTextColor(
            ContextCompat.getColor(this, R.color.blue))
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun initListener() {
        binding.apply {
            ivBack.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
            tvUploadPhoto.setOnClickListener {
                askStorageManagerPermission(this@EditProfileActivity,1,false)
            }

            etDOB.setOnClickListener{
                showDatePicker()
            }

            btnSave.setOnClickListener {

                if (binding.etFname.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@EditProfileActivity,
                        getString(R.string.please_fill_in_the_required_fields_1))
                    return@setOnClickListener
                }

                if (binding.etLname.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@EditProfileActivity,
                        getString(R.string.please_fill_in_the_required_fields_2))
                    return@setOnClickListener
                }

                if (binding.etDOB.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@EditProfileActivity,
                        getString(R.string.please_fill_in_the_required_fields_3))
                    return@setOnClickListener
                }

                if (binding.etEmail.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@EditProfileActivity,
                        getString(R.string.please_fill_in_the_required_fields_4))
                    return@setOnClickListener
                }

                val map = HashMap<String, RequestBody>()
                map["fname"] = binding.etFname.text.toString().trim().toRequestBody()
                map["lname"] = binding.etLname.text.toString().trim().toRequestBody()
                map["dob"] = binding.etDOB.text.toString().trim().toRequestBody()
                map["email"] = binding.etEmail.text.toString().trim().toRequestBody()
                map["organization"] = binding.etOrganizer.text.toString().trim().toRequestBody()

                var mulImage : MultipartBody.Part? = null
                if (image.isNotEmpty()){
                    mulImage = prepareFilePart("image", File(image))
                }
                viewModel.editProfile(map,mulImage,this@EditProfileActivity).observe(this@EditProfileActivity,this@EditProfileActivity)
            }
        }
    }


    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is EditProfileResponse -> {
                        val res = value.data
                        showMessageAlert(this, value.data.msg ?: "")
                        savePreference("fName", res.body?.fname ?: "")
                        savePreference("lName", res.body?.lname ?: "")
                        savePreference("email",res.body?.email ?: "")
                        savePreference("image",res.body?.image ?: "")
                        savePreference("dob",res.body?.dob ?: "")
                        savePreference("org",res.body?.organization ?: "")
                        lifecycleScope.launch {
                            delay(700)
                            onBackPressedDispatcher.onBackPressed()
                        }
                    }
                }
            }

            Status.LOADING -> {
                loaderDialog.show()
            }

            Status.ERROR -> {
                loaderDialog.dismiss()
                showErrorAlert(this, value.message.toString())
            }
        }
    }

}