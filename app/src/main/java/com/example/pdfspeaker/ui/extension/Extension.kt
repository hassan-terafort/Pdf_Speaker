package com.example.pdfspeaker.ui.extension


import android.annotation.SuppressLint
import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.pdfspeaker.data.models.Gender
import com.example.pdfspeaker.data.models.Voice
import com.example.pdfspeaker.data.models.VoiceData
import com.example.pdfspeaker.data.models.VoiceType


@SuppressLint("NewApi")
fun Uri.toBitmap(contentResolver: ContentResolver, uri: Uri): Bitmap? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        MediaStore.Images.Media.getBitmap(contentResolver, uri).copy(Bitmap.Config.ARGB_8888, false)
    } else {
        val source = ImageDecoder.createSource(contentResolver, uri)
        ImageDecoder.decodeBitmap(source).copy(Bitmap.Config.ARGB_8888, false)
    }

}

fun Bitmap.rotate(degrees: Float): Bitmap {
    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}


fun VoiceData.detectVoiceType(): VoiceType {
    return when {
        name.contains("-Standard-", ignoreCase = true) -> VoiceType.STANDARD
        name.contains("-Wavenet-", ignoreCase = true) -> VoiceType.WAVENET
        name.contains("-Neural2-", ignoreCase = true) -> VoiceType.NEURAL2
        name.contains("-Studio-", ignoreCase = true) -> VoiceType.STUDIO
        name.contains("-Chirp-HD-", ignoreCase = true) -> VoiceType.CHIRP_HD
        name.contains("-Chirp3-HD-", ignoreCase = true) -> VoiceType.CHIRP3_HD
        name.contains("-News-", ignoreCase = true) -> VoiceType.NEWS
        name.contains("-Polyglot-", ignoreCase = true) -> VoiceType.POLYGLOT
        name.contains("-Casual-", ignoreCase = true) -> VoiceType.CASUAL
        // For the star/planet named voices (Achernar, Achird, etc.)
        name.matches(Regex("[a-zA-Z]+")) -> VoiceType.CHIRP3_HD
        else -> VoiceType.STANDARD
    }
}

// List extension functions for easy filtering
fun List<Voice>.filterByGender(gender: Gender): List<Voice> {
    return filter { it.ssmlGender == gender }
}

fun List<Voice>.filterByVoiceType(voiceType: VoiceType): List<Voice> {
    return filter { it.voiceType == voiceType }
}

fun List<Voice>.filterByLanguage(languageCode: String): List<Voice> {
    return filter {
        it.languageCodes?.let {
            it.contains(languageCode)
        } == true
    }
}

fun List<Voice>.getByVoiceName(name: String): Voice? {
    return find { it.name == name }
}

// Grouping functions
fun List<Voice>.groupByGender(): Map<Gender, List<Voice>> {
    return groupBy { it.ssmlGender!! }
}

fun List<Voice>.groupByVoiceType(): Map<VoiceType, List<Voice>> {
    return groupBy { it.voiceType!! }
}

fun List<Voice>.groupByLanguage(): Map<String, List<Voice>> {
    return flatMap { voice ->
        voice.languageCodes!!.map { languageCode -> languageCode to voice }
    }.groupBy({ it.first }, { it.second })
}

val Voice.isPremium: Boolean
    get() = voiceType == VoiceType.NEURAL2 ||
            voiceType == VoiceType.WAVENET ||
            voiceType == VoiceType.STUDIO