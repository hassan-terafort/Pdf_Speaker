package com.example.pdfspeaker.presentation.myLibrary.bottomSheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pdfspeaker.presentation.common.HomeCategoryItem
import com.example.pdfspeaker.presentation.home.BottomSheetType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onChangeBottomSheetType: (BottomSheetType) -> Unit
) {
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
                "What do you want to listen today?",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )

            HomeCategoryItem(
                modifier = Modifier,
                title = "Document",
                description = "Upload files from Drive or device",
                imageVector = Icons.Filled.MailOutline,
                onClick = {
                    onChangeBottomSheetType(BottomSheetType.UploadImport)
                }
            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Scan Text",
                description = "Scanned documents or images",
                imageVector = Icons.Filled.Search,
                onClick = {
                    onChangeBottomSheetType(BottomSheetType.ScanDocument)

                }
            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Web Link",
                description = "Convert URLs to audio",
                imageVector = Icons.Filled.ShoppingCart,
                onClick = {
                    onChangeBottomSheetType(BottomSheetType.WebLink)

                }

            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Type or Paste Text",
                description = "input or paste text to listen",
                imageVector = Icons.Filled.Edit,
                onClick = {
                    onChangeBottomSheetType(BottomSheetType.InputPaste)

                }

            )
        }


    }


}