package com.live.drooky.controller

import android.app.Application
import android.os.StrictMode
import com.live.drooky.modelviewer.Model
import com.live.drooky.socket.SocketManager
import com.live.drop.controller.AppLifecycleHandler
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application(), AppLifecycleHandler.AppLifecycleDelegates {
    companion object{
        var instance: MyApplication? = null
        var mSocketManager: SocketManager? = null
        var currentModel: Model? = null
    }

    private var lifecycleHandler: AppLifecycleHandler? = null
    override fun onCreate() {
        super.onCreate()

        instance = this
        val builder = StrictMode.VmPolicy.Builder()
        StrictMode.setVmPolicy(builder.build())
        lifecycleHandler = AppLifecycleHandler(this)
        registerLifecycleHandler(lifecycleHandler!!)
        mSocketManager = getSocketManager()
    }

    private fun registerLifecycleHandler(lifecycleHandler: AppLifecycleHandler) {
        registerActivityLifecycleCallbacks(lifecycleHandler)
        registerComponentCallbacks(lifecycleHandler)
    }

    fun getSocketManager(): SocketManager? {
        mSocketManager = if (mSocketManager == null) {
            SocketManager()
        } else {
            return mSocketManager
        }
        return mSocketManager
    }
    override fun onAppForegrounded() {
    }
    override fun onAppBackgrounded() {
    }

}