package com.example.pdfspeaker.data.models

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize


@Entity(tableName = "voice")
@Keep
@Parcelize
data class Voice(
    @PrimaryKey(autoGenerate = true) val id: Int =0,
    val name: String,
    val languageCodes: List<String>? = emptyList(),
    val ssmlGender: Gender?,
    val naturalSampleRateHertz: Int? = 0,
    val voiceType: VoiceType?
) : Parcelable