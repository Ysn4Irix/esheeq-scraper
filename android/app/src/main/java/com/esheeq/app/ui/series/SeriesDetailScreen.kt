package com.esheeq.app.ui.series

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.esheeq.app.data.model.DailyLink
import com.esheeq.app.data.model.SeriesDetails
import com.esheeq.app.data.model.toFavorite
import com.esheeq.app.data.repository.FavoritesManager
import com.esheeq.app.data.repository.PlaybackHistoryManager
import com.esheeq.app.ui.components.BadgeStyle
import com.esheeq.app.ui.components.StatusBadge
import com.esheeq.app.ui.components.TerminalTopBar
import com.esheeq.app.ui.theme.EsheeqTheme
import com.esheeq.app.ui.theme.TerminalBlue
import com.esheeq.app.ui.util.LocalIsTv
import com.esheeq.app.ui.util.TvIconButton
import com.esheeq.app.ui.util.tvClickable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeriesDetailScreen(
    seriesId: String,
    onBackClick: () -> Unit,
    onNavigateToPlayer: (url: String, title: String, seriesId: String, episode: String) -> Unit,
    viewModel: SeriesViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val colors = EsheeqTheme.colors
    val isTv = LocalIsTv.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val episodeColumns = when {
        screenWidthDp >= 1150 -> 3
        screenWidthDp >= 840 -> 2
        else -> 1
    }
    val horizontalPad = if (isTv) 48.dp else 16.dp
    val verticalPad = if (isTv) 20.dp else 16.dp

    val favoritesList by FavoritesManager.favoritesState.collectAsState()
    val isFavorite = favoritesList.any { it.id == seriesId || (uiState.series != null && it.id == uiState.series?.id) }
    val firstActionFocus = remember { FocusRequester() }
    val retryFocus = remember { FocusRequester() }

    LaunchedEffect(seriesId) {
        viewModel.loadSeries(seriesId)
    }

    LaunchedEffect(isTv, uiState.series?.id, uiState.error) {
        if (isTv) {
            if (uiState.series != null) {
                try {
                    firstActionFocus.requestFocus()
                } catch (_: Exception) {}
            } else if (uiState.error != null) {
                try {
                    retryFocus.requestFocus()
                } catch (_: Exception) {}
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        TerminalTopBar(
            title = "قصة عشق",
            subTitle = "فهرس المسلسلات // بيانات العمل",
            showBackButton = true,
            onBackClick = onBackClick,
            actions = {
                val details = uiState.series
                if (details != null) {
                    TvIconButton(
                        onClick = {
                            val isNowFav = FavoritesManager.toggleFavorite(context, details.toFavorite(seriesId = seriesId), alternateId = seriesId)
                            val msg = if (isNowFav) "تمت إضافة \"${details.title}\" إلى المفضلة" else "تمت إزالة \"${details.title}\" من المفضلة"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        size = if (isTv) 44.dp else 40.dp
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                            tint = if (isFavorite) colors.emerald else colors.textMuted
                        )
                    }
                }
            }
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = colors.blue,
                            modifier = Modifier.size(36.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "[*] جاري استخراج بيانات العمل والحلقات...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = colors.textMuted
                        )
                    }
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPad, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.redDim)
                            .border(1.dp, colors.red.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "[!] خطأ: ${uiState.error}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = colors.red
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .focusRequester(retryFocus)
                                .tvClickable(
                                    shape = RoundedCornerShape(4.dp),
                                    backgroundColor = colors.surface,
                                    borderColor = colors.border,
                                    focusedScale = 1.04f,
                                    onClick = { viewModel.loadSeries(seriesId) }
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "إعادة المحاولة",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }

            uiState.series != null -> {
                val series = uiState.series!!

                LazyVerticalGrid(
                    columns = GridCells.Fixed(episodeColumns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = horizontalPad, vertical = verticalPad),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Card
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SeriesInfoCard(
                            series = series,
                            isFavorite = isFavorite,
                            favoriteFocusRequester = if (series.dailyLinks.isEmpty()) firstActionFocus else null,
                            onToggleFavorite = {
                                val isNowFav = FavoritesManager.toggleFavorite(context, series.toFavorite(seriesId = seriesId), alternateId = seriesId)
                                val msg = if (isNowFav) "تمت إضافة \"${series.title}\" إلى المفضلة" else "تمت إزالة \"${series.title}\" من المفضلة"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    // Bulk Copy Bar
                    if (series.dailyLinks.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            BulkCopyBanner(
                                series = series,
                                onCopyAll = {
                                    copyAllLinks(context, series)
                                }
                            )
                        }
                    }

                    // Episodes Section Header
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "فهرس الحلقات // المشاهدة المباشرة",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )

                            StatusBadge(
                                text = "${series.dailyLinks.size} حلقة",
                                style = BadgeStyle.PRIMARY
                            )
                        }
                    }

                    // Episodes List / Grid
                    itemsIndexed(
                        items = series.dailyLinks,
                        key = { _, item -> item.episode }
                    ) { index, item ->
                        EpisodeRowItem(
                            dailyLink = item,
                            watchFocusRequester = if (index == 0) firstActionFocus else null,
                            onWatchClick = { url ->
                                val playerSeriesId = if (series.id.none { it.code > 127 }) series.id else seriesId
                                onNavigateToPlayer(url, "${series.title} - الحلقة ${item.episode}", playerSeriesId, item.episode)
                            },
                            onCopyClick = { url ->
                                copySingleLink(context, url)
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeriesInfoCard(
    series: SeriesDetails,
    isFavorite: Boolean,
    favoriteFocusRequester: FocusRequester?,
    onToggleFavorite: () -> Unit
) {
    val colors = EsheeqTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Poster
                Box(
                    modifier = Modifier
                        .size(width = 90.dp, height = 128.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.bg)
                        .border(1.dp, colors.border, RoundedCornerShape(6.dp))
                ) {
                    if (series.cover.isNotEmpty()) {
                        AsyncImage(
                            model = series.cover,
                            contentDescription = series.title,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Dark scrim badge over poster photo for guaranteed readability
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .background(Color(0xD90D1117), RoundedCornerShape(topStart = 4.dp))
                            .border(1.dp, TerminalBlue.copy(alpha = 0.5f), RoundedCornerShape(topStart = 4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "1080p",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TerminalBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Metadata Column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = series.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusBadge(
                            text = "● مكتمل",
                            style = BadgeStyle.SUCCESS
                        )
                        StatusBadge(
                            text = "${series.dailyLinks.size} حلقة",
                            style = BadgeStyle.PRIMARY
                        )
                        Text(
                            text = "مسلسل تركي",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .then(
                                if (favoriteFocusRequester != null) {
                                    Modifier.focusRequester(favoriteFocusRequester)
                                } else Modifier
                            )
                            .tvClickable(
                                shape = RoundedCornerShape(6.dp),
                                backgroundColor = if (isFavorite) colors.emeraldDim else colors.surfaceElevated,
                                borderColor = if (isFavorite) colors.emerald.copy(alpha = 0.5f) else colors.border,
                                focusedScale = 1.04f,
                                onClick = onToggleFavorite
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = if (isFavorite) colors.emerald else colors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isFavorite) "في المفضلة" else "إضافة للمفضلة",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFavorite) colors.emerald else colors.textPrimary
                        )
                    }
                }
            }

            // Synopsis
            if (series.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.bg)
                        .border(1.dp, colors.border, RoundedCornerShape(4.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = series.description,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = colors.textMuted
                    )
                }
            }

            // Cast list
            if (series.actors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "طاقم العمل والتمثيل:",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    series.actors.filter { it.isNotBlank() }.take(8).forEach { actor ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.surfaceElevated)
                                .border(1.dp, colors.border, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = actor.trim(),
                                fontSize = 11.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BulkCopyBanner(
    series: SeriesDetails,
    onCopyAll: () -> Unit
) {
    val colors = EsheeqTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .tvClickable(
                shape = RoundedCornerShape(8.dp),
                backgroundColor = colors.emeraldDim,
                borderColor = colors.emerald.copy(alpha = 0.5f),
                focusedScale = 1.015f,
                onClick = onCopyAll
            )
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "⚡",
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "نسخ جميع الروابط دفعة واحدة (${series.dailyLinks.size} حلقة)",
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.emerald
            )
        }
    }
}

@Composable
private fun EpisodeRowItem(
    dailyLink: DailyLink,
    watchFocusRequester: FocusRequester?,
    onWatchClick: (String) -> Unit,
    onCopyClick: (String) -> Unit
) {
    val colors = EsheeqTheme.colors
    val isTv = LocalIsTv.current
    val historyMap by PlaybackHistoryManager.historyState.collectAsState()
    val watchProgress = dailyLink.link?.let { historyMap[it] }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(colors.surface)
            .border(
                1.dp,
                if (watchProgress?.isCompleted == true) colors.blue.copy(alpha = 0.5f) else colors.border,
                RoundedCornerShape(6.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = if (isTv) 12.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    StatusBadge(
                        text = "حـ${dailyLink.episode}",
                        style = if (watchProgress?.isCompleted == true) BadgeStyle.PRIMARY else BadgeStyle.SUCCESS
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "الحلقة ${dailyLink.episode}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (watchProgress != null && watchProgress.isCompleted) {
                            Text(
                                text = "✓ تمت المشاهدة",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = colors.blue
                            )
                        } else if (watchProgress != null && watchProgress.isResumeEligible) {
                            val remaining = watchProgress.durationMs - watchProgress.positionMs
                            Text(
                                text = if (remaining > 0) "متبقي ${PlaybackHistoryManager.formatTime(remaining)}" else "تمت المشاهدة جزئياً",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = colors.emerald
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Watch CTA
                    Box(
                        modifier = Modifier
                            .then(
                                if (watchFocusRequester != null) {
                                    Modifier.focusRequester(watchFocusRequester)
                                } else Modifier
                            )
                            .tvClickable(
                                shape = RoundedCornerShape(6.dp),
                                backgroundColor = if (watchProgress?.isResumeEligible == true) colors.blue else colors.emerald,
                                focusedBorderColor = if (watchProgress?.isResumeEligible == true) colors.emerald else colors.blue,
                                focusedScale = 1.05f,
                                onClick = {
                                    val link = dailyLink.link ?: ""
                                    if (link.isNotBlank()) onWatchClick(link)
                                }
                            )
                            .padding(horizontal = if (isTv) 14.dp else 12.dp, vertical = if (isTv) 8.dp else 6.dp),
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
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (watchProgress?.isResumeEligible == true) "استئناف" else "مشاهدة",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onAccent
                            )
                        }
                    }

                    // Copy CTA
                    Box(
                        modifier = Modifier
                            .tvClickable(
                                shape = RoundedCornerShape(6.dp),
                                backgroundColor = colors.surfaceElevated,
                                focusedBackgroundColor = colors.blueDim,
                                borderColor = colors.border,
                                focusedScale = 1.05f,
                                onClick = {
                                    val link = dailyLink.link ?: ""
                                    if (link.isNotBlank()) onCopyClick(link)
                                }
                            )
                            .padding(horizontal = if (isTv) 12.dp else 10.dp, vertical = if (isTv) 8.dp else 6.dp),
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
                                text = "نسخ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.blue
                            )
                        }
                    }
                }
            }

            // Slim progress bar along bottom
            if (watchProgress != null && watchProgress.progressFraction > 0.03f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(colors.border)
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
    }
}

private fun copySingleLink(context: Context, link: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Esheeq Episode Link", link)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "تم نسخ رابط الحلقة بنجاح", Toast.LENGTH_SHORT).show()
}

private fun copyAllLinks(context: Context, series: SeriesDetails) {
    val builder = StringBuilder()
    builder.append("مسلسل: ${series.title}\n")
    builder.append("=========================\n")
    series.dailyLinks.forEach { item ->
        builder.append("الحلقة ${item.episode}: ${item.link ?: "غير متوفر"}\n")
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("All Esheeq Episodes", builder.toString())
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "تم نسخ جميع روابط المسلسل (${series.dailyLinks.size} حلقة) بنجاح!", Toast.LENGTH_LONG).show()
}
