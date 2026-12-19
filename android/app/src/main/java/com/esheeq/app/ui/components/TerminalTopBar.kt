package com.esheeq.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esheeq.app.ui.theme.EsheeqTheme
import com.esheeq.app.ui.util.LocalIsTv
import com.esheeq.app.ui.util.TvIconButton

@Composable
fun TerminalTopBar(
    title: String = "قصة عشق",
    subTitle: String? = null,
    showBackButton: Boolean = false,
    showLiveIndicator: Boolean = false,
    onBackClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = EsheeqTheme.colors
    val isTv = LocalIsTv.current
    val horizontalPad = if (isTv) 48.dp else 16.dp
    val verticalPad = if (isTv) 14.dp else 12.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .statusBarsPadding()
            .border(
                width = 1.dp,
                color = colors.border,
                shape = RoundedCornerShape(0.dp)
            )
            .padding(horizontal = horizontalPad, vertical = verticalPad)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    TvIconButton(
                        onClick = onBackClick,
                        size = if (isTv) 44.dp else 40.dp
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "الرجوع",
                            tint = colors.blue,
                            modifier = Modifier.size(if (isTv) 22.dp else 20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = colors.blue,
                        fontSize = if (isTv) 22.sp else 20.sp
                    )
                    Text(
                        text = title,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = if (isTv) 21.sp else 19.sp
                    )
                    Text(
                        text = "]",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = colors.blue,
                        fontSize = if (isTv) 22.sp else 20.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isTv) 12.dp else 8.dp)
            ) {
                actions()
            }
        }

        if (subTitle != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subTitle,
                fontFamily = FontFamily.Monospace,
                fontSize = if (isTv) 12.sp else 11.sp,
                color = colors.textMuted
            )
        }
    }
}
