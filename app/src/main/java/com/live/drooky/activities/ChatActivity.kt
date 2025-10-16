package com.live.drooky.activities

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.live.drooky.R
import com.live.drooky.adapter.ChatAdapter
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.ActivityChatBinding
import com.live.drooky.model.BookingDetailResponse
import com.live.drooky.model.ChatResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.retrofit.Resource
import com.live.drooky.retrofit.Status
import com.live.drooky.socket.SocketManager
import com.live.drooky.utils.ImagePickerActivity
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.gone
import com.live.drooky.utils.imageToBase64
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.viewModel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@AndroidEntryPoint
class ChatActivity : ImagePickerActivity(), SocketManager.Observer, Observer<Resource<Any>> {

    private lateinit var binding : ActivityChatBinding
    lateinit var loaderDialog : LoaderDialog
    private lateinit var adapter: ChatAdapter
    private val list = ArrayList<ChatResponse.ChatResponseItem>()
    private lateinit var socketManager: SocketManager
    private var jobId = ""
    private var uid2 = ""
    private var image = ""
    private val viewModel by viewModels<HomeViewModel>()
    override fun selectedImage(imagePath: String?, code: Int) {
        imagePath?.let {
           val pairImage =  imageToBase64(imagePath)
            sendMessage(1,pairImage?.first ?: "",pairImage?.second ?: "")
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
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
        socketManager = MyApplication.instance!!.getSocketManager()!!
        if (!socketManager.isConnected() || socketManager.getmSocket() == null) {
            socketManager.init()
        }
        loaderDialog = LoaderDialog(this)
        jobId = intent.getStringExtra("id") ?: ""
        uid2 = intent.getStringExtra("uid2") ?: ""
        initListener()
        getBookingDetails()

    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun initListener() {
        setAdapter()
        binding.apply {
            iv1.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
            ivCamera.setOnClickListener {
                askStorageManagerPermission(this@ChatActivity,0,false,2)
            }
            ivSend.setOnClickListener {
                if (binding.etMessage.text.toString().trim().isEmpty()) {
                    showErrorAlert(this@ChatActivity, getString(R.string.please_enter_message))
                    return@setOnClickListener
                }
                sendMessage(0,binding.etMessage.text.toString(),"")
                binding.etMessage.setText("")
            }
        }
    }
    private fun setAdapter() {
        adapter = ChatAdapter(this, list)
        binding.rvChat.adapter = adapter
    }
    private fun getBookingDetails() {
        val map = HashMap<String,String>()
        map["booking_id"] = jobId
        viewModel.getBookingDetail(map,this).observe(this,this)
    }
    private fun getMessage() {
        val jsonObject = JSONObject()
        jsonObject.put("userId", getPreference("uid", ""))
        jsonObject.put("user2Id", uid2)
        jsonObject.put("jobid", jobId)
        socketManager.getMyChat(jsonObject)
    }
    private fun sendMessage(type: Int, message: String, extension: String) {
        val jsonObject = JSONObject()
        jsonObject.put("userId", getPreference("uid", ""))
        jsonObject.put("user2Id", uid2)
        jsonObject.put("jobid", jobId)
        jsonObject.put("message", message)
        jsonObject.put("messageType", type)
        if (type == 1){
            jsonObject.put("extension", extension)
        }
        socketManager.sendMessage(jsonObject)
    }

    override fun onError(event: String, vararg args: Any) {
    }

    override fun onResponse(event: String, vararg args: Any) {
        when (event) {
            SocketManager.SEND_MESSAGE -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    try {
                        val msgObject= args[0] as JSONObject
                        val msg = Gson().fromJson(msgObject.toString(), ChatResponse.ChatResponseItem::class.java)
                      val recId = if(msg.SenderID.toString() == getPreference("uid","")){
                          msg.ReceiverId.toString()
                      }else{
                          msg.SenderID.toString()
                      }

                       if (recId == uid2){
                           list.add(msg)
                           adapter.notifyDataSetChanged()
                           binding.rvChat.scrollToPosition(list.size-1)
                       }

                    }catch (e: Exception){
                        showErrorAlert(this@ChatActivity,args[0].toString())
                    }
                }
            }

            SocketManager.MY_CHAT -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    try {
                        val jsonArray= args[0] as JSONArray
                        val inboxList = Gson().fromJson(jsonArray.toString(), ChatResponse::class.java)
                         list.clear()
                         if (inboxList.isNotEmpty()) {
                             list.addAll(inboxList)
                             adapter.notifyDataSetChanged()
                             binding.rvChat.scrollToPosition(list.size-1)
                         }

                    }catch (e: Exception){
                        showErrorAlert(this@ChatActivity,args[0].toString())
                    }
                }
            }
        }
    }

    override fun onChanged(value: Resource<Any>) {
        when (value.status) {
            Status.SUCCESS -> {
                loaderDialog.dismiss()
                when (value.data) {
                    is BookingDetailResponse -> {
                        val res = value.data
                        with(binding){
                            tvOrderNo.text =
                                getString(R.string.order_number_1, res.body?.id.toString())
                            tvOrderTotal.text =
                                getString(R.string.order_total_2, res.body?.amount.toString())
                            tvUserName.text = res.body?.supplierfirstName.toString()+" "+res.body?.supplierLastname.toString()
                            Glide.with(this@ChatActivity).load(ApiConstants.IMAGE_BASE_URL + res.body?.supplierImage).into(ivProfile)
                            Glide.with(this@ChatActivity).load(ApiConstants.IMAGE_BASE_URL + res.body?.image).into(ivOrderImage)


                            when (res.body?.status) {
                                1->{
                                    tvStatus.text = buildString { append(getString(R.string.in_progress_1)) }
                                }
                                3 -> {
                                    tvStatus.text = buildString { append(getString(R.string.cancelled_by_client_1)) }
                                }
                                8 -> {
                                    tvStatus.text = buildString { append(getString(R.string.cancelled_by_me_1)) }
                                }
                                6 -> {
                                    tvStatus.text = buildString { append(getString(R.string.order_shipped_1)) }
                                }
                                else -> {
                                    tvStatus.text = buildString { append(getString(R.string.completed_1)) }
                                    llSendMessage.gone()
                                }
                            }

                        }
                    }
                }
            }

            Status.LOADING -> {
                loaderDialog.dismiss()
            }

            Status.ERROR -> {
                loaderDialog.dismiss()
                showErrorAlert(this, value.message.toString())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        socketManager.unRegister(this)
        socketManager.onRegister(this)
        getMessage()
    }

    override fun onDestroy() {
        super.onDestroy()
        socketManager.unRegister(this)
    }

}