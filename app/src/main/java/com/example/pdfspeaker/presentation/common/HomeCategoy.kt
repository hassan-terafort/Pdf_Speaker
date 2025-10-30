package com.example.pdfspeaker.presentation.common

import android.view.RoundedCorner
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pdfspeaker.ui.theme.DarkYellow
import com.example.pdfspeaker.ui.theme.PdfSpeakerTheme
import com.example.pdfspeaker.ui.theme.Yellow

@Composable
fun HomeCategoryItem(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    imageVector: ImageVector? = null,
    @DrawableRes drawableRes: Int = 0,
    onClick: () -> Unit
) {


    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp),)
            .clickable(enabled = true, onClick = onClick, indication = ripple(bounded = true, color = DarkYellow), interactionSource =  remember { MutableInteractionSource() })
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(16.dp)
            )
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)

        ,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        CustomIconButton(
            modifier = Modifier,
            imageVector = imageVector,
            drawableRes = drawableRes
        )

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "${title}",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "${description}",
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

    }


}


@Composable
fun CustomIconButton(
    modifier: Modifier = Modifier,
    imageVector: ImageVector? = null,
    @DrawableRes drawableRes: Int = 0
) {

    Box(
        modifier = modifier
            .clip(shape = RoundedCornerShape(8.dp))
            .background(Yellow.copy(alpha = 0.15f))
            .minimumInteractiveComponentSize(),
    ) {

        if (imageVector != null) {
            Image(
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                alignment = Alignment.Center,
                colorFilter = ColorFilter.tint(color = DarkYellow)
            )
        } else {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                alignment = Alignment.Center,
                colorFilter = ColorFilter.tint(color = DarkYellow)
            )

        }

    }
}


@PreviewLightDark
@Composable
fun HomeCategoryItemPreview(modifier: Modifier = Modifier) {

    PdfSpeakerTheme {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HomeCategoryItem(modifier, "", "") {}

        }
    }
}