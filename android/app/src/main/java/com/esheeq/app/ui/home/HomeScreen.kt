package com.esheeq.app.ui.home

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.esheeq.app.data.repository.AppThemeMode
import com.esheeq.app.data.repository.AppUpdateManager
import com.esheeq.app.data.repository.FavoritesManager
import com.esheeq.app.data.repository.ThemeManager
import com.esheeq.app.ui.components.BadgeStyle
import com.esheeq.app.ui.components.FavoriteSeriesCard
import com.esheeq.app.ui.components.LatestEpisodeCard
import com.esheeq.app.ui.components.SearchBarComponent
import com.esheeq.app.ui.components.SeriesCard
import com.esheeq.app.ui.components.StatusBadge
import com.esheeq.app.ui.components.TerminalTopBar
import com.esheeq.app.ui.components.UpdateDialog
import com.esheeq.app.ui.theme.EsheeqTheme
import com.esheeq.app.ui.util.LocalIsTv
import com.esheeq.app.ui.util.TvIconButton
import com.esheeq.app.ui.util.tvClickable
import kotlinx.coroutines.launch

enum class HomeFeedTab {
    LATEST,
    FAVORITES
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onNavigateToSeries: (String) -> Unit,
    onNavigateToPlayer: (url: String, title: String, seriesId: String, episode: String) -> Unit,
    viewModel: HomeViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = EsheeqTheme.colors
    val isTv = LocalIsTv.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val gridColumns = when {
        screenWidthDp >= 1100 -> 3
        screenWidthDp >= 600 -> 2
        else -> 1
    }
    val horizontalPad = if (isTv) 48.dp else 16.dp
    val verticalPad = if (isTv) 20.dp else 16.dp

    val themeMode by ThemeManager.themeModeState.collectAsState()
    var showThemeMenu by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()
    val favoritesList by FavoritesManager.favoritesState.collectAsState()
    var selectedFeedTab by remember { mutableStateOf(HomeFeedTab.LATEST) }
    val latestUpdateInfo by AppUpdateManager.latestUpdateInfo.collectAsState()
    val downloadState by AppUpdateManager.downloadState.collectAsState()
    var showUpdateDialog by remember { mutableStateOf(false) }
    var isCheckingUpdates by remember { mutableStateOf(false) }

    val initialFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        val result = AppUpdateManager.checkForUpdates(forceCheck = true)
        result.getOrNull()?.let { info ->
            if (info.isUpdateAvailable) {
                showUpdateDialog = true
            }
        }
    }

    LaunchedEffect(isTv) {
        if (isTv) {
            try {
                initialFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        TerminalTopBar(
            title = "قصة عشق",
            actions = {
                // Theme selector (System / Light / Dark)
                Box {
                    val themeIcon = when (themeMode) {
                        AppThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                        AppThemeMode.LIGHT -> Icons.Outlined.LightMode
                        AppThemeMode.DARK -> Icons.Outlined.DarkMode
                    }
                    TvIconButton(
                        onClick = { showThemeMenu = true },
                        size = if (isTv) 44.dp else 40.dp
                    ) {
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = "مظهر التطبيق",
                            tint = colors.textMuted,
                            modifier = Modifier.size(if (isTv) 22.dp else 20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showThemeMenu,
                        onDismissRequest = { showThemeMenu = false },
                        modifier = Modifier
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(6.dp))
                    ) {
                        val options = listOf(
                            Triple(AppThemeMode.SYSTEM, "تلقائي (حسب النظام)", Icons.Outlined.BrightnessAuto),
                            Triple(AppThemeMode.LIGHT, "الوضع الفاتح", Icons.Outlined.LightMode),
                            Triple(AppThemeMode.DARK, "الوضع الداكن", Icons.Outlined.DarkMode)
                        )
                        options.forEach { (mode, label, icon) ->
                            val isSelected = themeMode == mode
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) colors.blue else colors.textPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.blue else colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = colors.blue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    ThemeManager.setThemeMode(context, mode)
                                    showThemeMenu = false
                                }
                            )
                        }
                    }
                }

                // App Update check action
                Box {
                    TvIconButton(
                        onClick = {
                            if (latestUpdateInfo?.isUpdateAvailable == true) {
                                showUpdateDialog = true
                            } else {
                                coroutineScope.launch {
                                    isCheckingUpdates = true
                                    val res = AppUpdateManager.checkForUpdates(forceCheck = true)
                                    isCheckingUpdates = false
                                    val info = res.getOrNull()
                                    if (info != null && info.isUpdateAvailable) {
                                        showUpdateDialog = true
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "أنت تستخدم أحدث إصدار (v${AppUpdateManager.getCurrentVersionName()})",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        },
                        size = if (isTv) 44.dp else 40.dp
                    ) {
                        if (isCheckingUpdates) {
                            CircularProgressIndicator(
                                color = colors.blue,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = "فحص التحديثات",
                                tint = if (latestUpdateInfo?.isUpdateAvailable == true) colors.emerald else colors.textMuted,
                                modifier = Modifier.size(if (isTv) 22.dp else 20.dp)
                            )
                        }
                    }

                    if (latestUpdateInfo?.isUpdateAvailable == true) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.emerald)
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = horizontalPad, vertical = verticalPad),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Search Bar item
            item(span = { GridItemSpan(maxLineSpan) }) {
                SearchBarComponent(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChanged,
                    onSearch = {
                        viewModel.recordSearch(context)
                    }
                )
            }

            // Recent Search History Section (Visible when query is empty and history exists)
            if (uiState.searchQuery.isEmpty() && searchHistory.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = colors.blue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "سجل البحث // RECENT",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textMuted
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .tvClickable(
                                        shape = RoundedCornerShape(4.dp),
                                        focusedBackgroundColor = colors.blueDim,
                                        focusedScale = 1.04f,
                                        onClick = { viewModel.clearHistory(context) }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "مسح الكل",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = colors.textMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            searchHistory.forEach { historyQuery ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(colors.surfaceElevated)
                                        .border(1.dp, colors.border, RoundedCornerShape(6.dp))
                                        .padding(end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .tvClickable(
                                                shape = RoundedCornerShape(6.dp),
                                                backgroundColor = Color.Transparent,
                                                focusedBackgroundColor = colors.blueDim,
                                                focusedScale = 1.03f,
                                                onClick = {
                                                    viewModel.onSearchQueryChanged(historyQuery)
                                                    viewModel.recordSearch(context, historyQuery)
                                                }
                                            )
                                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                                    ) {
                                        Text(
                                            text = "> $historyQuery",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = colors.textPrimary
                                        )
                                    }
                                    TvIconButton(
                                        onClick = { viewModel.removeHistoryItem(context, historyQuery) },
                                        size = if (isTv) 28.dp else 22.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "حذف",
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // If user is searching
            if (uiState.searchQuery.isNotBlank()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نتائج البحث // الاستعلام: \"${uiState.searchQuery}\"",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = colors.textMuted
                        )
                        if (!uiState.isSearching) {
                            Text(
                                text = "${uiState.searchResults.size} نتائج",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = colors.textMuted
                            )
                        }
                    }
                }

                if (uiState.isSearching) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colors.blue,
                                modifier = Modifier.size(32.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                } else if (uiState.searchError != null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        TerminalErrorCard(
                            message = uiState.searchError ?: "خطأ أثناء البحث",
                            onRetry = { viewModel.onSearchQueryChanged(uiState.searchQuery) }
                        )
                    }
                } else if (uiState.searchResults.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        TerminalEmptyCard(message = "لم يتم العثور على أية نتائج مطابقة للبحث")
                    }
                } else {
                    items(uiState.searchResults, key = { it.id.ifEmpty { it.url } }) { series ->
                        SeriesCard(
                            series = series,
                            onClick = {
                                viewModel.recordSearch(context)
                                onNavigateToSeries(it.id)
                            }
                        )
                    }
                }
            } else {
                // Segmented Switcher for Home Feed Tabs
                item(span = { GridItemSpan(maxLineSpan) }) {
                    HomeFeedSwitcher(
                        selectedTab = selectedFeedTab,
                        onTabSelected = { selectedFeedTab = it },
                        favoritesCount = favoritesList.size,
                        initialFocusRequester = initialFocusRequester
                    )
                }

                when (selectedFeedTab) {
                    HomeFeedTab.LATEST -> {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 4.dp, height = 18.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(colors.emerald)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "آخر الحلقات المضافة",
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                                StatusBadge(
                                    text = "${uiState.latestEpisodes.size.coerceAtLeast(5)} حلقات جديدة",
                                    style = BadgeStyle.SUCCESS,
                                    showDot = true
                                )
                            }
                        }

                        if (uiState.isLatestLoading) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = colors.emerald,
                                        modifier = Modifier.size(32.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            }
                        } else if (uiState.latestError != null) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                TerminalErrorCard(
                                    message = uiState.latestError ?: "تعذر جلب الحلقات الأخيرة",
                                    onRetry = viewModel::loadLatestEpisodes
                                )
                            }
                        } else if (uiState.latestEpisodes.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                TerminalEmptyCard(message = "لا توجد حلقات متاحة في قائمة الانتظار حالياً")
                            }
                        } else {
                            items(uiState.latestEpisodes, key = { it.id.ifEmpty { it.url } }) { episode ->
                                LatestEpisodeCard(
                                    episode = episode,
                                    onWatchClick = { ep ->
                                        val targetUrl = ep.streamLink ?: ep.url
                                        onNavigateToPlayer(targetUrl, ep.title, ep.id, ep.episode)
                                    }
                                )
                            }
                        }
                    }

                    HomeFeedTab.FAVORITES -> {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 4.dp, height = 18.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(colors.emerald)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "المسلسلات المفضلة",
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                                if (favoritesList.isNotEmpty()) {
                                    Text(
                                        text = "${favoritesList.size} عمل محفوظ",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }

                        if (favoritesList.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                TerminalEmptyCard(message = "لا توجد مسلسلات في قائمتك المفضلة حتى الآن\nاضغط على أيقونة الإشارة المرجعية في صفحة أي مسلسل لحفظه هنا")
                            }
                        } else {
                            items(favoritesList, key = { it.id }) { fav ->
                                FavoriteSeriesCard(
                                    series = fav,
                                    onClick = {
                                        val targetSlug = if (fav.id.any { it.code > 127 } && fav.url.isNotBlank()) {
                                            fav.url.trimEnd('/').substringAfterLast('/').ifBlank { fav.id }
                                        } else {
                                            fav.id
                                        }
                                        onNavigateToSeries(targetSlug)
                                    },
                                    onRemove = {
                                        FavoritesManager.removeFavorite(context, fav.id)
                                        Toast.makeText(context, "تمت إزالة \"${fav.title}\" من المفضلة", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUpdateDialog && latestUpdateInfo != null) {
        UpdateDialog(
            updateInfo = latestUpdateInfo!!,
            downloadState = downloadState,
            onStartDownload = {
                coroutineScope.launch {
                    AppUpdateManager.downloadApk(latestUpdateInfo!!)
                }
            },
            onInstallApk = { apkFile ->
                AppUpdateManager.installApk(context, apkFile)
            },
            onOpenBrowser = { url ->
                AppUpdateManager.openBrowser(context, url)
            },
            onDismiss = {
                showUpdateDialog = false
                AppUpdateManager.resetDownloadState()
            }
        )
    }
}

@Composable
private fun TerminalErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    val colors = EsheeqTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.redDim)
            .border(1.dp, colors.red.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "[!] خطأ في جلب البيانات: $message",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = colors.red
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .tvClickable(
                        shape = RoundedCornerShape(4.dp),
                        backgroundColor = colors.surface,
                        borderColor = colors.border,
                        focusedScale = 1.04f,
                        onClick = onRetry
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

@Composable
private fun TerminalEmptyCard(
    message: String
) {
    val colors = EsheeqTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "[*] $message",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = colors.textMuted
        )
    }
}

@Composable
private fun HomeFeedSwitcher(
    selectedTab: HomeFeedTab,
    onTabSelected: (HomeFeedTab) -> Unit,
    favoritesCount: Int,
    initialFocusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val colors = EsheeqTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Latest Episodes Tab
        val isLatestSelected = selectedTab == HomeFeedTab.LATEST
        Box(
            modifier = Modifier
                .weight(1f)
                .focusRequester(initialFocusRequester)
                .tvClickable(
                    shape = RoundedCornerShape(6.dp),
                    backgroundColor = if (isLatestSelected) colors.bg else Color.Transparent,
                    focusedBackgroundColor = if (isLatestSelected) colors.bg else colors.blueDim,
                    borderColor = if (isLatestSelected) colors.emerald.copy(alpha = 0.5f) else Color.Transparent,
                    borderWidth = if (isLatestSelected) 1.dp else 0.dp,
                    focusedScale = 1.015f,
                    onClick = { onTabSelected(HomeFeedTab.LATEST) }
                )
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = if (isLatestSelected) colors.emerald else colors.textMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "آخر الحلقات",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = if (isLatestSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isLatestSelected) colors.textPrimary else colors.textMuted
                )
            }
        }

        // Favorites Tab
        val isFavoritesSelected = selectedTab == HomeFeedTab.FAVORITES
        Box(
            modifier = Modifier
                .weight(1f)
                .tvClickable(
                    shape = RoundedCornerShape(6.dp),
                    backgroundColor = if (isFavoritesSelected) colors.bg else Color.Transparent,
                    focusedBackgroundColor = if (isFavoritesSelected) colors.bg else colors.blueDim,
                    borderColor = if (isFavoritesSelected) colors.emerald.copy(alpha = 0.5f) else Color.Transparent,
                    borderWidth = if (isFavoritesSelected) 1.dp else 0.dp,
                    focusedScale = 1.015f,
                    onClick = { onTabSelected(HomeFeedTab.FAVORITES) }
                )
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = if (isFavoritesSelected) colors.emerald else colors.textMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (favoritesCount > 0) "المفضلة ($favoritesCount)" else "المفضلة",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = if (isFavoritesSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isFavoritesSelected) colors.textPrimary else colors.textMuted
                )
            }
        }
    }
}
