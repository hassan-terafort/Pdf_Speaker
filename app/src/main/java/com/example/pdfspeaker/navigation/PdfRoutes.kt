package com.example.pdfspeaker.navigation

import android.graphics.Bitmap
import android.net.Uri
import kotlinx.serialization.Serializable

interface PdfNav

@Serializable
object Home : PdfNav

@Serializable
data class Detail(val uri: String) : PdfNav

@Serializable

object Setting : PdfNav

@Serializable
object Library : PdfNav
