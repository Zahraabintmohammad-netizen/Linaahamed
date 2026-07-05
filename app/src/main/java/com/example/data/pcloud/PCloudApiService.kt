package com.example.data.pcloud

import okhttp3.MultipartBody
import retrofit2.http.POST
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Query

interface PCloudApiService {
    @Multipart
    @POST("uploadfile")
    suspend fun uploadFile(
        @Query("access_token") accessToken: String,
        @Query("path") path: String,
        @Part file: MultipartBody.Part
    ): PCloudUploadResponse
}

data class PCloudUploadResponse(val result: String, val fileid: Long)
