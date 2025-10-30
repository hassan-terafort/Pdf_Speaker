package com.example.pdfspeaker.data.models

data class CategorizedVoices(
    val byGender: Map<Gender, List<Voice>>,
    val byLanguage: Map<String, List<Voice>>,
    val byVoiceType: Map<VoiceType, List<Voice>>
)