package com.esheeq.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.esheeq.app.data.model.LatestEpisode
import com.esheeq.app.data.repository.PlaybackHistoryManager
import com.esheeq.app.ui.theme.EsheeqTheme
import com.esheeq.app.ui.theme.TerminalEmerald
import com.esheeq.app.ui.util.LocalIsTv
import com.esheeq.app.ui.util.tvClickable

@Composable
fun LatestEpisodeCard(
    episode: LatestEpisode,
    onWatchClick: (LatestEpisode) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = EsheeqTheme.colors
    val isTv = LocalIsTv.current
    val historyMap by PlaybackHistoryManager.historyState.collectAsState()
    val targetUrl = episode.streamLink ?: episode.url
    val watchProgress = historyMap[targetUrl]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Episode Poster (True 3:4 portrait ratio for TV series)
            Box(
                modifier = Modifier
                    .size(width = 64.dp, height = 88.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.bg)
                    .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                    .then(
                        if (!isTv) Modifier.clickable { onWatchClick(episode) } else Modifier
                    )
            ) {
                if (episode.thumb.isNotEmpty()) {
                    AsyncImage(
                        model = episode.thumb,
                        contentDescription = episode.title,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Scrim gradient for contrast over poster imagery
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xB3000000)),
                                startY = 40f
                            )
                        )
                )

                if (episode.episode.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = if (watchProgress != null && watchProgress.progressFraction > 0.03f) 5.dp else 3.dp, end = 3.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xD90D1117))
                            .border(0.5.dp, TerminalEmerald.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "حـ${episode.episode}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TerminalEmerald
                        )
                    }
                }

                // Progress bar along bottom of poster
                if (watchProgress != null && watchProgress.progressFraction > 0.03f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .align(Alignment.BottomCenter)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(watchProgress.progressFraction)
                                .fillMaxHeight()
                                .background(if (watchProgress.isCompleted) colors.blue else colors.emerald)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info Column in the center (non-focusable on TV to avoid duplicate focus stops)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (!isTv) Modifier.clickable { onWatchClick(episode) } else Modifier
                    )
            ) {
                Text(
                    text = episode.seriesTitle.ifEmpty { episode.title },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge(
                        text = if (episode.episode.isNotEmpty()) "الحلقة ${episode.episode}" else "حلقة جديدة",
                        style = BadgeStyle.PRIMARY
                    )

                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    Text(
                        text = "1080p FHD",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "سيرفر سريع • جودة أصلية",
                    fontSize = 11.sp,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Direct Actions Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Watch CTA (Primary action)
                Box(
                    modifier = Modifier
                        .width(if (isTv) 96.dp else 88.dp)
                        .height(if (isTv) 38.dp else 36.dp)
                        .tvClickable(
                            shape = RoundedCornerShape(6.dp),
                            backgroundColor = colors.emerald,
                            focusedBorderColor = colors.blue,
                            focusedScale = 1.05f,
                            onClick = { onWatchClick(episode) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = colors.onAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "مشاهدة",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onAccent
                        )
                    }
                }

                // Copy CTA (Secondary action)
                Box(
                    modifier = Modifier
                        .width(if (isTv) 96.dp else 88.dp)
                        .height(if (isTv) 34.dp else 32.dp)
                        .tvClickable(
                            shape = RoundedCornerShape(6.dp),
                            backgroundColor = colors.surfaceElevated,
                            focusedBackgroundColor = colors.blueDim,
                            borderColor = colors.border,
                            focusedScale = 1.05f,
                            onClick = {
                                val linkToCopy = episode.streamLink ?: episode.url
                                copyToClipboard(context, linkToCopy)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = colors.blue,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "نسخ الرابط",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.blue
                        )
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Esheeq Episode Link", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "تم نسخ الرابط بنجاح للحافظة", Toast.LENGTH_SHORT).show()
}
