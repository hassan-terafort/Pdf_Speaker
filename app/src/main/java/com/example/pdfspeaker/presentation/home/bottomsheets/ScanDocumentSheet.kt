package com.example.pdfspeaker.presentation.home.bottomsheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pdfspeaker.presentation.common.HomeCategoryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanDocumentSheet(sheetState: SheetState, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier,
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = true,
        ),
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
                imageVector = Icons.Filled.Delete,
                onClick = {}
            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Google Drive",
                description = "Upload files from Google Drive",
                imageVector = Icons.Filled.Build,
                onClick = {}
            )
        }
    }

}