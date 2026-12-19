package com.esheeq.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.esheeq.app.data.model.DownloadState
import com.esheeq.app.data.model.UpdateInfo
import com.esheeq.app.ui.theme.EsheeqTheme
import com.esheeq.app.ui.util.LocalIsTv
import com.esheeq.app.ui.util.TvIconButton
import com.esheeq.app.ui.util.tvClickable

@Composable
fun UpdateDialog(
    updateInfo: UpdateInfo,
    downloadState: DownloadState,
    onStartDownload: () -> Unit,
    onInstallApk: (java.io.File) -> Unit,
    onOpenBrowser: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsheeqTheme.colors
    val isTv = LocalIsTv.current
    val primaryActionFocus = remember { FocusRequester() }

    LaunchedEffect(isTv, downloadState::class) {
        if (isTv && downloadState !is DownloadState.Downloading) {
            try {
                primaryActionFocus.requestFocus()
            } catch (_: Exception) {}
        }
    }

    Dialog(
        onDismissRequest = {
            if (downloadState !is DownloadState.Downloading) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = downloadState !is DownloadState.Downloading,
            dismissOnClickOutside = downloadState !is DownloadState.Downloading
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                .padding(if (isTv) 20.dp else 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (isTv) 12.dp else 16.dp)
            ) {
                // Header with update icon and dismiss button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.emeraldDim)
                                .border(1.dp, colors.emerald.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = colors.emerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "تحديث جديد متاح",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "NEW_VERSION_AVAILABLE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = colors.textMuted
                            )
                        }
                    }

                    if (downloadState !is DownloadState.Downloading) {
                        TvIconButton(
                            onClick = onDismiss,
                            size = if (isTv) 36.dp else 30.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق",
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Version Delta Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.bg)
                        .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Current version
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "الإصدار الحالي",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                        Text(
                            text = "v${updateInfo.currentVersionName}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMuted
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = colors.blue,
                        modifier = Modifier.size(18.dp)
                    )

                    // Latest version
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "الإصدار الجديد",
                            fontSize = 11.sp,
                            color = colors.emerald
                        )
                        Text(
                            text = "v${updateInfo.latestVersionName}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.emerald
                        )
                    }

                    // Size readout
                    if (updateInfo.formattedSize.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.blueDim)
                                .border(1.dp, colors.blue.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = updateInfo.formattedSize,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.blue
                            )
                        }
                    }
                }

                // Changelog / Release Notes
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "ما الجديد في هذا التحديث:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )

                    val scrollState = rememberScrollState()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = if (isTv) 104.dp else 140.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.bg)
                            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                            .verticalScroll(scrollState)
                    ) {
                        Text(
                            text = updateInfo.releaseNotes.ifBlank { "تحسينات عامة وإصلاحات في الأداء." },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = colors.textPrimary
                        )
                    }
                }

                // Download Progress or Status State
                when (downloadState) {
                    is DownloadState.Downloading -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.bg)
                                .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "جاري تنزيل التحديث...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${(downloadState.progress * 100).toInt()}%",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.emerald
                                )
                            }

                            LinearProgressIndicator(
                                progress = { downloadState.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = colors.emerald,
                                trackColor = colors.surfaceElevated
                            )
                        }
                    }

                    is DownloadState.ReadyToInstall -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.emeraldDim)
                                .border(1.dp, colors.emerald.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = colors.emerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "تم تنزيل حزمة التحديث بنجاح! جاهز للتثبيت.",
                                fontSize = 12.sp,
                                color = colors.emerald
                            )
                        }
                    }

                    is DownloadState.Error -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.redDim)
                                .border(1.dp, colors.red.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = colors.red,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = downloadState.message,
                                fontSize = 11.sp,
                                color = colors.red
                            )
                        }
                    }

                    DownloadState.Idle -> {}
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (downloadState) {
                        is DownloadState.Idle -> {
                            // Later button
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .tvClickable(
                                        shape = RoundedCornerShape(8.dp),
                                        backgroundColor = colors.surfaceElevated,
                                        focusedBackgroundColor = colors.blueDim,
                                        borderColor = colors.border,
                                        focusedScale = 1.03f,
                                        onClick = onDismiss
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "لاحقاً",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textMuted
                                )
                            }

                            // Update Now button
                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(42.dp)
                                    .focusRequester(primaryActionFocus)
                                    .tvClickable(
                                        shape = RoundedCornerShape(8.dp),
                                        backgroundColor = colors.emerald,
                                        focusedBorderColor = colors.blue,
                                        focusedScale = 1.03f,
                                        onClick = onStartDownload
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "تحديث الآن",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onAccent
                                )
                            }
                        }

                        is DownloadState.Downloading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.surfaceElevated)
                                    .border(1.dp, colors.border, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = colors.emerald,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "جاري التنزيل...",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }

                        is DownloadState.ReadyToInstall -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .focusRequester(primaryActionFocus)
                                    .tvClickable(
                                        shape = RoundedCornerShape(8.dp),
                                        backgroundColor = colors.emerald,
                                        focusedBorderColor = colors.blue,
                                        focusedScale = 1.03f,
                                        onClick = { onInstallApk(downloadState.apkFile) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "تثبيت التحديث الآن",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onAccent
                                )
                            }
                        }

                        is DownloadState.Error -> {
                            // Retry button
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .focusRequester(primaryActionFocus)
                                    .tvClickable(
                                        shape = RoundedCornerShape(8.dp),
                                        backgroundColor = colors.surfaceElevated,
                                        focusedBackgroundColor = colors.blueDim,
                                        borderColor = colors.border,
                                        focusedScale = 1.03f,
                                        onClick = onStartDownload
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "إعادة المحاولة",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                            }

                            // Open Browser fallback button
                            Box(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(42.dp)
                                    .tvClickable(
                                        shape = RoundedCornerShape(8.dp),
                                        backgroundColor = colors.blue,
                                        focusedBorderColor = colors.emerald,
                                        focusedScale = 1.03f,
                                        onClick = { onOpenBrowser(updateInfo.htmlUrl) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.OpenInBrowser,
                                        contentDescription = null,
                                        tint = colors.onAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "تنزيل من المتصفح",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // External link helper
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tvClickable(
                            shape = RoundedCornerShape(6.dp),
                            backgroundColor = Color.Transparent,
                            focusedBackgroundColor = colors.blueDim,
                            focusedScale = 1.015f,
                            onClick = { onOpenBrowser(updateInfo.htmlUrl) }
                        )
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInBrowser,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "عرض ملاحظات الإصدار على GitHub",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }
    }
}
