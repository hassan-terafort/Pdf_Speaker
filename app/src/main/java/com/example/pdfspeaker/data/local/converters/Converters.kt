package com.example.pdfspeaker.data.local.converters

import androidx.room.TypeConverter
import com.example.pdfspeaker.data.models.Gender
import com.example.pdfspeaker.data.models.VoiceType

class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) emptyList()
        else value.split(",")
    }

    @TypeConverter
    fun fromGender(gender: Gender): String {
        return gender.name
    }

    @TypeConverter
    fun toGender(value: String): Gender {
        return Gender.valueOf(value)
    }

    @TypeConverter
    fun fromVoiceType(voiceType: VoiceType): String {
        return voiceType.name
    }

    @TypeConverter
    fun toVoiceType(value: String): VoiceType {
        return VoiceType.valueOf(value)
    }
}