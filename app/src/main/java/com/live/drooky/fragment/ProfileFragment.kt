package com.live.drooky.fragment

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.live.drooky.Constants
import com.live.drooky.R
import com.live.drooky.activities.CmsActivity
import com.live.drooky.activities.EditProfileActivity
import com.live.drooky.activities.LoginActivity
import com.live.drooky.activities.MainActivity
import com.live.drooky.activities.MessageActivity
import com.live.drooky.activities.MySavedLocationActivity
import com.live.drooky.activities.SettingsActivity
import com.live.drooky.databinding.FragmentProfileBinding
import com.live.drooky.model.CommonResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.utils.clearPreferences
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.showMessageAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() , Observer<Resource<Any>> {

    private lateinit var binding : FragmentProfileBinding
    private val viewModel by viewModels<HomeViewModel>()
    lateinit var loaderDialog : LoaderDialog
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loaderDialog = LoaderDialog(requireContext())
        initListener()
    }

    private fun initListener() {
        binding.apply {

            llEditProfile.setOnClickListener {
                startActivity(Intent(requireContext(), EditProfileActivity::class.java))
            }
            llSavedLoc.setOnClickListener {
                startActivity(Intent(requireContext(), MySavedLocationActivity::class.java))
            }
            llSettings.setOnClickListener {
                startActivity(Intent(requireContext(), SettingsActivity::class.java))
            }
            llMessage.setOnClickListener {
                startActivity(Intent(requireContext(), MessageActivity::class.java))
            }
            llImpressum.setOnClickListener {
                startActivity(Intent(requireContext(), CmsActivity::class.java).apply {
                    putExtra("from", "impressum")
                })
            }
            llTerms.setOnClickListener {
                startActivity(Intent(requireContext(), CmsActivity::class.java).apply {
                    putExtra("from", "terms")
                })
            }
            llPrivacy.setOnClickListener {
                startActivity(Intent(requireContext(), CmsActivity::class.java).apply {
                    putExtra("from", "privacy")
                })
            }
            logout.setOnClickListener {
                dialogLogout()
            }
        }
    }

    private fun dialogLogout(){
        val dialogView: View = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_account, null)

        val builder = AlertDialog.Builder(requireContext())
            .setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.show()

        val width = (resources.displayMetrics.widthPixels * 0.66).toInt()

        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

        dialogView.findViewById<TextView>(R.id.tvHeading).text = getString(R.string.are_your_sure_you_want_to_logout)

        dialogView.findViewById<TextView>(R.id.tvConfirm).setOnClickListener {
            dialog.dismiss()
            viewModel.logout(requireActivity()).observe(requireActivity(),this)

        }

        dialogView.findViewById<TextView>(R.id.tvCancel).setOnClickListener {
            dialog.dismiss()
        }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is CommonResponse -> {
                        val res = value.data
                        res.body?.let {
                            showMessageAlert(requireActivity(), res.msg.toString())
                            lifecycleScope.launch {
                                delay(700)
                                clearPreferences()
                                startActivity(Intent(requireContext(), MainActivity::class.java))
                                requireActivity().finishAffinity()
                            }
                        }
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

    override fun onResume() {
        super.onResume()
        Glide.with(this).load(ApiConstants.IMAGE_BASE_URL + getPreference("image", "")).placeholder(
            R.drawable.ic_placeholder).into(binding.ivProfile)
        binding.tvEmail.text = getPreference("email", "")
        binding.tvUsername.text = getPreference("fName", "") + " " + getPreference("lName", "")

    }



}