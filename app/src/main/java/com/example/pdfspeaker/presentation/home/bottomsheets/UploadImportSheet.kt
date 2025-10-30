package com.example.pdfspeaker.presentation.home.bottomsheets

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pdfspeaker.presentation.common.HomeCategoryItem


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadImportSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onUriSelected: (uri: Uri) -> Unit
) {


    val uriPicker =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->

            uri?.let { onUriSelected.invoke(it) }

            onDismiss.invoke()

        }


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier,
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = true,
        ),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {

            Text(
                "Document",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )

            HomeCategoryItem(
                modifier = Modifier,
                title = "Upload from Device",
                description = "PDF,ePub, DOCX, TXT & more",
                imageVector = Icons.Filled.Upload,
                onClick = {
                    uriPicker.launch(
                        input = PickVisualMediaRequest(mediaType = ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )

                }
            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Google Drive",
                description = "Upload files from Google Drive",
                imageVector = Icons.Filled.CloudUpload,
                onClick = {}
            )


        }
    }

}