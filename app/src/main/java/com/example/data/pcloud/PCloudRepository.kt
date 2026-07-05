package com.example.data.pcloud

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class PCloudRepository(private val apiService: PCloudApiService) {
    suspend fun uploadFile(accessToken: String, file: File, remotePath: String): PCloudUploadResponse {
        val requestFile = file.asRequestBody("image/png".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
        return apiService.uploadFile(accessToken, remotePath, body)
    }
}
