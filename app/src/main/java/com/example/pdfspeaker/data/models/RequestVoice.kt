package com.example.pdfspeaker.data.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class RequestVoice(
    val languageCode: String,
    val ssmlGender: Gender? = Gender.NEUTRAL,
    val name: String,
    val modelName : String? = null
): Parcelable
