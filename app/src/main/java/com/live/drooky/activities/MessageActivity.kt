package com.live.drooky.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.live.drooky.R
import com.live.drooky.adapter.MessagesAdapter
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.ActivityMessageBinding
import com.live.drooky.model.InboxResponse
import com.live.drooky.retrofit.LoaderDialog
import com.live.drooky.socket.SocketManager
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.gone
import com.live.drooky.utils.showErrorAlert
import com.live.drooky.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@AndroidEntryPoint
class MessageActivity : AppCompatActivity(), SocketManager.Observer {

    private lateinit var binding: ActivityMessageBinding
    private lateinit var adapter: MessagesAdapter
    private val list = ArrayList<InboxResponse.InboxResponseItem>()
    private lateinit var socketManager: SocketManager
    lateinit var loaderDialog: LoaderDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMessageBinding.inflate(layoutInflater)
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

        socketManager = MyApplication.instance!!.getSocketManager()!!
        if (!socketManager.isConnected() || socketManager.getmSocket() == null) {
            socketManager.init()
        }

        initListener()
    }

    private fun getInbox() {
        val jsonObject = JSONObject()
        jsonObject.put("userId", getPreference("uid", ""))
        socketManager.getInbox(jsonObject)
    }


    private fun initListener() {
        setAdapter(list)

        binding.apply {
            ivBack.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
            etSearch.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s.toString().trim().isNotEmpty()) {
                        val filterList =
                            list.filter { it.userName?.contains(s.toString(),true) == true}  as ArrayList
                        setAdapter(filterList)
                        if (filterList.isNotEmpty()){
                            tvNoDataFound.gone()
                        }else{
                            tvNoDataFound.visible()
                        }
                    }else{
                        tvNoDataFound.gone()
                        setAdapter(list)
                        if (list.isEmpty()){
                            tvNoDataFound.visible()
                        }else{
                            tvNoDataFound.gone()
                        }
                    }
                }

                override fun afterTextChanged(s: Editable?) {

                }

            })
        }
    }

    private fun setAdapter(list: ArrayList<InboxResponse.InboxResponseItem>) {
        adapter = MessagesAdapter(this, list)
        binding.rvMessage.adapter = adapter
    }

    override fun onError(event: String, vararg args: Any) {

    }

    override fun onResponse(event: String, vararg args: Any) {
        when (event) {
            SocketManager.GET_CHAT_LIST -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    loaderDialog.dismiss()
                    try {
                        val jsonArray = args[0] as JSONArray
                        Log.d("sdfsdsddsfd", jsonArray.toString())
                        val inboxList =
                            Gson().fromJson(jsonArray.toString(), InboxResponse::class.java)
                        list.clear()
                        if (inboxList.isNotEmpty()) {
                            list.addAll(inboxList)
                            adapter.notifyDataSetChanged()
                        }
                        if (list.isEmpty()){
                            binding.tvNoDataFound.visible()
                        }else{
                            binding.tvNoDataFound.gone()
                        }

                    } catch (e: Exception) {
                        showErrorAlert(this@MessageActivity, args[0].toString())
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        socketManager.unRegister(this)
        socketManager.onRegister(this)
        loaderDialog.show()
        getInbox()
    }

    override fun onDestroy() {
        super.onDestroy()
        socketManager.unRegister(this)
    }
}