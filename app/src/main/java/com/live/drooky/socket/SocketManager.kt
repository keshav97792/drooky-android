package com.live.drooky.socket

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.utils.getPreference
import io.socket.client.IO
import io.socket.client.Manager
import io.socket.client.Socket
import io.socket.emitter.Emitter
import io.socket.engineio.client.Transport
import org.json.JSONException
import org.json.JSONObject
import java.net.URISyntaxException
import java.util.*

class SocketManager {
    companion object {
        const val CONNECT_USER = "connect_user"
        const val SEND_MESSAGE = "send_message"
        const val MY_CHAT = "get_chat"
        const val GET_CHAT_LIST = "get_chat_list"
        const val READ_MESSAGE = "read_message"
        const val BOOKING_REQUEST = "booking_request"

        const val CONNECT_LISTENER = "connect_listener"
        const val SEND_MESSAGE_LISTENER = "new_message"
        const val GET_CHAT_LISTENER = "my_chat"
        const val GET_LIST_LISTENER = "get_list"
        const val BOOKING_LISTENER = "booking_listener"
        const val NO_ONE_ACCEPTED_LISTENER = "no_one_accepted_listener"
        const val ACCEPTED_LISTENER = "accepted_listener"


    }
    var t = 0
    private var mSocket: Socket? = null
    private var context: Context? = null
    private var observerList: MutableList<Observer>? = null

     fun isConnected(): Boolean {
        return mSocket != null && mSocket!!.connected()
    }

    fun getmSocket(): Socket? {
        return mSocket
    }

    private fun getSocket(): Socket? {
        run {
            try {
                mSocket = IO.socket(ApiConstants.SOCKET_BASE_URL)
            } catch (e: URISyntaxException) {
                throw RuntimeException(e)
            }
        }
        return mSocket
    }

    fun init() {
        initializeSocket()
    }


    fun readMessages(jsonObject: JSONObject?) {
        if (!mSocket!!.connected()) {
            mSocket!!.connect()
            mSocket!!.emit(READ_MESSAGE, jsonObject)

        } else {
            mSocket!!.emit(READ_MESSAGE, jsonObject)

        }
    }

    private val onConnectResponce = Emitter.Listener { args ->
        Log.d("Socket","Connected --- "+ args.toString())
        for (observerlist in observerList!!) {
        }
    }

    private val onConnect = Emitter.Listener {
        if (isConnected()) {
            try {
                val jsonObject = JSONObject()

                val userId = getPreference("uid", "")
                if (userId.isNotEmpty()) {
                    if (userId.toInt() != 0) {
                        jsonObject.put("userId", userId.toInt())
                        mSocket!!.off(CONNECT_LISTENER)
                        mSocket!!.on(CONNECT_LISTENER, onConnectResponce)
                        Handler(Looper.getMainLooper()).post {
                            mSocket!!.emit(CONNECT_USER, jsonObject)
                        }
                    }
                }
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        } else {
            initializeSocket()
        }
    }

     fun disconnect() {
        if (mSocket != null) {
            mSocket!!.off(Socket.EVENT_CONNECT, onConnect)
            mSocket!!.off(Socket.EVENT_DISCONNECT, onDisconnect)
            mSocket!!.off(Socket.EVENT_CONNECT_ERROR, onConnectError)

            mSocket!!.off(SEND_MESSAGE_LISTENER, onBodyListener)
            mSocket!!.off(GET_LIST_LISTENER, onInboxListener)
            mSocket!!.off(GET_CHAT_LISTENER, onMyChatListener)
            mSocket!!.off(NO_ONE_ACCEPTED_LISTENER, onOneAcceptedListener)
            mSocket!!.off(BOOKING_LISTENER, onBookingListener)
            mSocket!!.off(ACCEPTED_LISTENER, onAcceptedListener)
            mSocket!!.off()
            mSocket!!.disconnect()
        }
    }

    fun onRegister(observer: Observer) {
        if (observerList != null && !observerList!!.contains(observer)) {
            observerList!!.clear()
            observerList!!.add(observer)
        } else {
            observerList = ArrayList()
            observerList!!.clear()
            observerList!!.add(observer)
        }
    }

    fun unRegister(observer: Observer) {
        observerList?.let { list ->
            for (i in 0 until list.size - 1) {
                val model = list[i]
                if (model == observer) {
                    observerList?.remove(model)
                }
            }
        }
    }

    private val onDisconnect = Emitter.Listener { args ->
        mSocket!!.connect()
        for (observer in observerList!!) {
            observer.onError("errorSocket", args)
        }
    }

    private val onConnectError = Emitter.Listener { args ->
        mSocket!!.connect()
        Log.d("Socket","errorr---"+args.toString())
        for (observer in observerList!!) {
            observer.onError("errorSocket", args)
        }
    }

    fun sendMessage(jsonObject: JSONObject?) {
        if (!mSocket!!.connected()) {
            mSocket!!.connect()
            mSocket!!.off(SEND_MESSAGE_LISTENER)
            mSocket!!.on(SEND_MESSAGE_LISTENER, onBodyListener)
            mSocket!!.emit(SEND_MESSAGE, jsonObject)

        } else {
            mSocket!!.off(SEND_MESSAGE_LISTENER)
            mSocket!!.on(SEND_MESSAGE_LISTENER, onBodyListener)
            mSocket!!.emit(SEND_MESSAGE, jsonObject)

        }
    }

    fun sendBookingRequest(jsonObject: JSONObject?) {
        if (!mSocket!!.connected()) {
            mSocket!!.connect()
            mSocket!!.off(BOOKING_LISTENER)
            mSocket!!.on(BOOKING_LISTENER, onBookingListener)
            mSocket!!.emit(BOOKING_REQUEST, jsonObject)
        } else {
            mSocket!!.off(BOOKING_LISTENER)
            mSocket!!.on(BOOKING_LISTENER, onBookingListener)
            mSocket!!.emit(BOOKING_REQUEST, jsonObject)
        }
    }

    fun getInbox(jsonObject: JSONObject?) {
        if (!mSocket!!.connected()) {
            mSocket!!.connect()
            mSocket!!.off(GET_LIST_LISTENER)
            mSocket!!.on(GET_LIST_LISTENER, onInboxListener)
            mSocket!!.emit(GET_CHAT_LIST, jsonObject)

        } else {
            mSocket!!.off(GET_LIST_LISTENER)
            mSocket!!.on(GET_LIST_LISTENER, onInboxListener)
            mSocket!!.emit(GET_CHAT_LIST, jsonObject)

        }
    }

    fun getMyChat(jsonObject: JSONObject?) {
        if (!mSocket!!.connected()) {
            mSocket!!.connect()
            mSocket!!.off(GET_CHAT_LISTENER)
            mSocket!!.on(GET_CHAT_LISTENER, onMyChatListener)
            mSocket!!.emit(MY_CHAT, jsonObject)

        } else {
            mSocket!!.off(GET_CHAT_LISTENER)
            mSocket!!.on(GET_CHAT_LISTENER, onMyChatListener)
            mSocket!!.emit(MY_CHAT, jsonObject)

        }
    }

     fun activateNoOneBookingListener(){
        mSocket!!.off(NO_ONE_ACCEPTED_LISTENER)
        mSocket!!.on(NO_ONE_ACCEPTED_LISTENER, onOneAcceptedListener)
    }

     fun activateBookingListener(){
        mSocket!!.off(BOOKING_LISTENER)
        mSocket!!.on(BOOKING_LISTENER, onBookingListener)
    }

    private val onBodyListener = Emitter.Listener { args ->
        Log.d("fdshgldffdh",args.toString())
        for (observer in observerList!!) {
            observer.onResponse(SEND_MESSAGE, args[0])
        }
    }


    private val onOneAcceptedListener = Emitter.Listener { args ->
        Log.d("sfkjsgdjkdgsdgh",args.toString())
        for (observer in observerList!!) {
            observer.onResponse(NO_ONE_ACCEPTED_LISTENER, args[0])
        }
    }

    private val onBookingListener = Emitter.Listener { args ->
        Log.d("sfkjsgdjkdgsdgh",args.toString())
        for (observer in observerList!!) {
            observer.onResponse(BOOKING_REQUEST, args[0])
        }
    }

    private val onAcceptedListener = Emitter.Listener { args ->
        Log.d("sfkjsgdjkdgsdgh",args[0].toString())
        for (observer in observerList!!) {
            observer.onResponse(ACCEPTED_LISTENER, args[0])
        }
    }

    private val onMyChatListener = Emitter.Listener { args ->
        Log.d("gerghgerger",args.toString())
        for (observer in observerList!!) {
            observer.onResponse(MY_CHAT, args[0])
        }
    }

    private val onInboxListener = Emitter.Listener { args ->
        for (observer in observerList!!) {
            observer.onResponse(GET_CHAT_LIST, args[0])
        }
    }

    private fun initializeSocket() {
        if (mSocket == null) {
            mSocket = getSocket()
        }
        if (observerList == null || observerList!!.size == 0) {
            observerList = ArrayList()
        }

        mSocket!!.io().on(Manager.EVENT_TRANSPORT) { args ->
            val transport: Transport = args[0] as Transport
            transport.on(Transport.EVENT_REQUEST_HEADERS) { args ->
                println("Caught EVENT_REQUEST_HEADERS after EVENT_TRANSPORT, adding headers")
                val mHeaders = args[0] as MutableMap<String, List<String>>
                mHeaders["secret_key"] = listOf(ApiConstants.SECRET_KEY)
                mHeaders["publish_key"] = listOf(ApiConstants.PUBLISH_KEY)
            }
        }

        disconnect()
        mSocket!!.connect()
        mSocket!!.on(Socket.EVENT_CONNECT, onConnect)
        mSocket!!.on(Socket.EVENT_DISCONNECT, onDisconnect)
        mSocket!!.on(Socket.EVENT_CONNECT_ERROR, onConnectError)
        mSocket!!.on(SEND_MESSAGE_LISTENER, onBodyListener)
        mSocket!!.on(GET_LIST_LISTENER, onInboxListener)
        mSocket!!.on(GET_CHAT_LISTENER, onMyChatListener)
        mSocket!!.on(NO_ONE_ACCEPTED_LISTENER, onOneAcceptedListener)
        mSocket!!.on(BOOKING_LISTENER, onBookingListener)
        mSocket!!.on(ACCEPTED_LISTENER, onAcceptedListener)

    }

    interface Observer {
        fun onError(event: String, vararg args: Any)
        fun onResponse(event: String, vararg args: Any)
    }

}