package com.vpn.unlimitedvpn.proxy.data.apis

import okhttp3.ResponseBody
import retrofit2.http.GET

interface ServerLocationApi {
    @GET("api/iphone/")
    suspend fun getVpnCsv(): ResponseBody
}