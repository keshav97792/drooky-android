package com.live.drooky.retrofit

import android.content.Context
import android.util.Log
import com.live.drooky.utils.getPreference
import okhttp3.Interceptor
import okhttp3.Response

class AppInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        val token: String = getPreference("token","")

        Log.d("Token", "intercept: $token")

        val headers = if (token.isNotEmpty()) {
            request.headers.newBuilder()
                .add("Content-Type", "application/json")
                .add("Accept", "application/json")
                .add("auth_key", token)
                .add("lang", getPreference("language",""))
            /*    .add("secret_key", ApiConstants.SECRET_KEY)
                .add("publish_key", ApiConstants.PUBLISH_KEY)*/
                .build()
        } else {
            request.headers.newBuilder()
                .add("Content-Type", "application/json")
                .add("Accept", "application/json")
                .add("lang", getPreference("language",""))

/*                .add("secret_key", ApiConstants.SECRET_KEY)
                .add("publish_key", ApiConstants.PUBLISH_KEY)*/
                .build()
        }
        request = request.newBuilder().headers(headers).build()
        return chain.proceed(request)
    }
}