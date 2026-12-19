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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.esheeq.app.data.model.FavoriteSeries
import com.esheeq.app.data.model.SearchResult
import com.esheeq.app.ui.theme.EsheeqTheme
import com.esheeq.app.ui.util.TvIconButton
import com.esheeq.app.ui.util.tvClickable

@Composable
fun SeriesCard(
    series: SearchResult,
    onClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsheeqTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .tvClickable(
                shape = RoundedCornerShape(10.dp),
                backgroundColor = colors.surface,
                borderColor = colors.border,
                focusedScale = 1.02f,
                onClick = { onClick(series) }
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Poster (True 3:4 portrait ratio)
            Box(
                modifier = Modifier
                    .size(width = 60.dp, height = 84.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.bg)
                    .border(1.dp, colors.border, RoundedCornerShape(8.dp))
            ) {
                if (series.cover.isNotEmpty()) {
                    AsyncImage(
                        model = series.cover,
                        contentDescription = series.title,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = series.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "مسلسل تركي",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = colors.emerald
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
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "عرض التفاصيل",
                tint = colors.blue,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun FavoriteSeriesCard(
    series: FavoriteSeries,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EsheeqTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .tvClickable(
                    shape = RoundedCornerShape(10.dp),
                    backgroundColor = colors.surface,
                    focusedBackgroundColor = colors.blueDim.copy(alpha = 0.35f),
                    focusedBorderWidth = 2.dp,
                    focusedScale = 1.0f,
                    onClick = onClick
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Poster (True 3:4 portrait ratio)
            Box(
                modifier = Modifier
                    .size(width = 60.dp, height = 84.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.bg)
                    .border(1.dp, colors.border, RoundedCornerShape(8.dp))
            ) {
                if (series.cover.isNotEmpty()) {
                    AsyncImage(
                        model = series.cover,
                        contentDescription = series.title,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = series.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "مسلسل تركي",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = colors.emerald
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
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "عرض التفاصيل",
                tint = colors.blue,
                modifier = Modifier.size(24.dp)
            )
        }

        Box(modifier = Modifier.padding(end = 8.dp)) {
            TvIconButton(
                onClick = onRemove,
                size = 38.dp,
                focusedBackgroundColor = colors.redDim,
                focusedBorderColor = colors.red
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkRemove,
                    contentDescription = "إزالة من المفضلة",
                    tint = colors.red,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
