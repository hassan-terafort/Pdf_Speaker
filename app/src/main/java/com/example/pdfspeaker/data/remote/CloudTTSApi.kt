package com.example.pdfspeaker.data.remote

import com.example.pdfspeaker.data.models.AvailableVoiceResponse
import com.example.pdfspeaker.data.models.TTSRequest
import com.example.pdfspeaker.data.models.TTSResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST


interface CloudTTSApi {

    @POST("/v1beta1/text:synthesize")
    suspend fun synthesizeSpeech(
        @Body request: TTSRequest
    ): TTSResponse


    @GET("/v1/voices")
    suspend fun getAvailableVoices(): AvailableVoiceResponse

}