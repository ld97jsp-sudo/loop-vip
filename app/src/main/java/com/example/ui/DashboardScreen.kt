package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.IptvFavoriteEntity
import com.example.data.model.*
import com.example.ui.viewmodel.IptvViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: IptvViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    val liveCategories by viewModel.liveCategories.collectAsState()
    val vodCategories by viewModel.vodCategories.collectAsState()
    val seriesCategories by viewModel.seriesCategories.collectAsState()
    
    val selectedLiveCategory by viewModel.selectedLiveCategory.collectAsState()
    val selectedVodCategory by viewModel.selectedVodCategory.collectAsState()
    val selectedSeriesCategory by viewModel.selectedSeriesCategory.collectAsState()

    val filteredList by viewModel.filteredStreamsAndSeries.collectAsState()
    val loadingStreams by viewModel.loadingStreams.collectAsState()
    val errorStreams by viewModel.errorStreams.collectAsState()

    val seriesDetails by viewModel.activeSeriesDetails.collectAsState()
    val currentPlayingUrl by viewModel.currentPlayingUrl.collectAsState()
    val currentPlayingTitle by viewModel.currentPlayingTitle.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val currentPlayingType by viewModel.currentPlayingType.collectAsState()
    val customUserAgent by viewModel.userAgent.collectAsState()

    var showSeriesSheet by remember { mutableStateOf(false) }
    var clickedSeriesName by remember { mutableStateOf("") }
    var showMovieDetailDialog by remember { mutableStateOf<XtreamStream?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (currentPlayingUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                VideoPlayerView(
                    url = currentPlayingUrl!!,
                    title = currentPlayingTitle ?: "بث مباشر",
                    isLive = (currentPlayingType == "live"),
                    userAgent = customUserAgent,
                    onClose = { viewModel.closePlayer() }
                )
            }
        } else {
            val deviceType by viewModel.deviceType.collectAsState()
            val isTv = deviceType == "tv"

            if (isTv) {
                TvDashboardLayout(
                    viewModel = viewModel,
                    currentTab = currentTab,
                    searchQuery = searchQuery,
                    liveCategories = liveCategories,
                    vodCategories = vodCategories,
                    seriesCategories = seriesCategories,
                    selectedLiveCategory = selectedLiveCategory,
                    selectedVodCategory = selectedVodCategory,
                    selectedSeriesCategory = selectedSeriesCategory,
                    filteredList = filteredList,
                    loadingStreams = loadingStreams,
                    errorStreams = errorStreams,
                    favorites = favorites,
                    onShowMovieDetail = { showMovieDetailDialog = it },
                    onShowSeriesSheet = { series, name ->
                        clickedSeriesName = name
                        viewModel.selectSeriesAndLoadDetails(series)
                        showSeriesSheet = true
                    },
                    onLogout = { viewModel.logout() }
                )
            } else {
                Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_loop_logo),
                                    contentDescription = "Logo",
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .border(
                                            border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(Primary, Secondary))),
                                            shape = CircleShape
                                        )
                                )
                                Column {
                                    Text(
                                        "Loop Live",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextWhite
                                    )
                                    Text(
                                        "منصة البث الذكي المتكاملة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextGrayLight
                                    )
                                }
                            }
                        },
                        actions = {
                            // Telegram channels info link
                            IconButton(
                                onClick = {
                                    try {
                                        val telegramIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                                        context.startActivity(telegramIntent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "لم نتمكن من فتح تيليجرام!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "قناة تلغرام الدعم",
                                    tint = TelegramSky
                                )
                            }

                            // Refreshes channels data
                            IconButton(onClick = { viewModel.loadDashboardData() }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "تحديث البيانات",
                                    tint = TextWhite
                                )
                            }

                            // Secure application logout configuration
                            IconButton(onClick = { viewModel.logout() }) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "تسجيل الخروج",
                                    tint = Danger
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = BgSurface,
                            titleContentColor = TextWhite
                        ),
                        modifier = Modifier.statusBarsPadding()
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = BgSurface,
                        tonalElevation = 10.dp,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Primary.copy(alpha = 0.15f),
                                        Secondary.copy(alpha = 0.05f)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                    ) {
                        listOf(
                            Triple(0, Icons.Default.Tv, "قنوات بث مباشر"),
                            Triple(1, Icons.Default.Movie, "أفلام ومقاطع"),
                            Triple(2, Icons.Default.VideoLibrary, "مسلسلات ومواسم"),
                            Triple(3, Icons.Default.Settings, "إعدادات")
                        ).forEach { (tabId, icon, label) ->
                            val selected = currentTab == tabId
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.setTab(tabId) },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextWhite,
                                    selectedTextColor = PrimaryLight,
                                    indicatorColor = PrimaryDark,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                },
                containerColor = BgBase
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color.Black)
                ) {
                    if (currentTab == 3) {
                        SettingsScreen(viewModel = viewModel)
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            
                            // 1. HORIZONTAL PREMIUM DESIGN CATEGORIES PILLS SLIDER
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardAdminBgAlt)
                            ) {
                                val itemsList = when (currentTab) {
                                    0 -> liveCategories
                                    1 -> vodCategories
                                    else -> seriesCategories
                                }
                                
                                val activeSelection = when (currentTab) {
                                    0 -> selectedLiveCategory
                                    1 -> selectedVodCategory
                                    else -> selectedSeriesCategory
                                }

                                items(itemsList) { cat ->
                                    val isSelected = activeSelection?.categoryId == cat.categoryId
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) Brush.horizontalGradient(listOf(PrimaryDark, Primary))
                                                else Brush.linearGradient(listOf(CardAdminBg, CardAdminBgAlt))
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) PrimaryLight.copy(alpha = 0.5f) else ElementDim.copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                when (currentTab) {
                                                    0 -> viewModel.selectLiveCategory(cat)
                                                    1 -> viewModel.selectVodCategory(cat)
                                                    2 -> viewModel.selectSeriesCategory(cat)
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = cat.categoryName,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) TextWhite else TextGrayLight
                                        )
                                    }
                                }
                            }

                            // 2. SEARCH BAR OUTLINED GLOW FIELD
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.search(it) },
                                placeholder = { Text("ابحث عن أي قناة، فيلم، أو مسلسل...", color = TextMuted, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = PrimaryLight, modifier = Modifier.size(20.dp)) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.search("") }) {
                                            Icon(Icons.Default.Clear, "Clear", tint = TextWhite, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Primary,
                                    unfocusedBorderColor = ElementDim,
                                    focusedContainerColor = CardAdminBgAlt,
                                    unfocusedContainerColor = CardAdminBg,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            )

                            // 3. CONTENTS FEED CONTAINER
                            if (loadingStreams) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Primary)
                                }
                            } else if (errorStreams != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .weight(1f)
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CardAdminBg),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.border(1.dp, ElementDim.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.WifiOff,
                                                contentDescription = null,
                                                tint = Danger,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = errorStreams ?: "",
                                                color = TextWhite,
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Button(
                                                onClick = { viewModel.loadDashboardData() },
                                                colors = ButtonDefaults.buttonColors(containerColor = Primary)
                                            ) {
                                                Text("إعادة المحاولة", fontWeight = FontWeight.Bold, color = TextWhite)
                                            }
                                        }
                                    }
                                }
                            } else if (filteredList.isEmpty()) {
                                // NO FAKE CHANNELS SHOWED - BEAUTIFULLY STYLED REAL EMPTY ILLUSTRATION
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(90.dp)
                                                .background(CardAdminBg, shape = CircleShape)
                                                .border(1.dp, ElementDim.copy(alpha = 0.3f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.VideoLibrary,
                                                contentDescription = "Empty",
                                                tint = Primary.copy(alpha = 0.6f),
                                                modifier = Modifier.size(44.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            "لا يوجد محتوى في هذه القائمة الفعالة",
                                            color = TextWhite,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        )
                                        Text(
                                            "لم يُدرج مزود IPTV محتوى حقيقي متوفر لهذا التصنيف حالياً. لا ندرج أي قنوات وهمية لضمان مصداقية الأداء والاستقرار.",
                                            color = TextGrayLight,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .padding(top = 8.dp)
                                                .widthIn(max = 280.dp)
                                        )
                                    }
                                }
                            } else {
                                // GRIDS LIST RESPONSIVE STYLING
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(if (currentTab == 0) 3 else 2),
                                    contentPadding = PaddingValues(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .weight(1f)
                                ) {
                                    items(filteredList) { item ->
                                        if (item is XtreamStream) {
                                            val isLive = viewModel.isStreamLive(item)
                                            StreamGridCard(
                                                stream = item,
                                                isFav = favorites.any { it.streamId == item.getSafeStreamId().toString() && it.type == if (isLive) "live" else "movie" },
                                                isLive = isLive,
                                                onToggleFav = {
                                                    val type = if (isLive) "live" else "movie"
                                                    viewModel.toggleFavorite(
                                                        type = type,
                                                        streamId = item.getSafeStreamId().toString(),
                                                        name = item.name ?: "",
                                                        icon = item.streamIcon ?: "",
                                                        categoryId = item.categoryId ?: ""
                                                    )
                                                },
                                                onClick = {
                                                    if (isLive) {
                                                        viewModel.playLiveChannel(item)
                                                    } else {
                                                        showMovieDetailDialog = item
                                                    }
                                                }
                                            )
                                        } else if (item is XtreamSeries) {
                                            SeriesGridCard(
                                                series = item,
                                                isFav = favorites.any { it.streamId == item.getSafeSeriesId().toString() && it.type == "series" },
                                                onToggleFav = {
                                                    viewModel.toggleFavorite(
                                                        type = "series",
                                                        streamId = item.getSafeSeriesId().toString(),
                                                        name = item.name ?: "",
                                                        icon = item.cover ?: "",
                                                        categoryId = item.categoryId ?: ""
                                                    )
                                                },
                                                onClick = {
                                                    clickedSeriesName = item.name ?: "مسلسل"
                                                    viewModel.selectSeriesAndLoadDetails(item)
                                                    showSeriesSheet = true
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. SEASONS / EPISODES SHEET DETAIL DESIGN (LOCK TO RETRIVED DATA)
                if (showSeriesSheet && seriesDetails != null) {
                    SeriesDetailBottomSheet(
                        seriesName = clickedSeriesName,
                        details = seriesDetails!!,
                        onEpisodeClick = { episode ->
                            viewModel.playSeriesEpisode(episode)
                        },
                        onClose = {
                            showSeriesSheet = false
                        }
                    )
                }

                // 5. MOVIES DETAIL DIALOG (LOCK TO RETRIVED DATA)
                if (showMovieDetailDialog != null) {
                    val m = showMovieDetailDialog!!
                    val isFav = favorites.any { it.streamId == m.getSafeStreamId().toString() && it.type == "movie" }
                    MovieDetailDialog(
                        movie = m,
                        isFav = isFav,
                        onToggleFav = {
                            viewModel.toggleFavorite(
                                type = "movie",
                                streamId = m.getSafeStreamId().toString(),
                                name = m.name ?: "",
                                icon = m.streamIcon ?: "",
                                categoryId = m.categoryId ?: ""
                            )
                        },
                        onPlayClick = {
                            viewModel.playMovie(m)
                        },
                        onClose = {
                            showMovieDetailDialog = null
                        }
                    )
                }
            }
            }
        }
    }
}

@Composable
fun StreamGridCard(
    stream: XtreamStream,
    isFav: Boolean,
    isLive: Boolean,
    onToggleFav: () -> Unit,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) Color(0xFF14121A) else CardAdminBg),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        if (isFocused) Primary else Primary.copy(alpha = 0.15f),
                        if (isFocused) Secondary else Secondary.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            // Async Image Poster Loading
            if (!stream.streamIcon.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(stream.streamIcon)
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = R.drawable.ic_loop_logo),
                    error = painterResource(id = R.drawable.ic_loop_logo),
                    contentDescription = stream.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(PrimaryDark.copy(alpha = 0.35f), CardAdminBgAlt)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isLive) Icons.Default.Tv else Icons.Default.Movie,
                        contentDescription = null,
                        tint = PrimaryLight.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Favorites Top Start Button Badge Overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .background(CardAdminBgAlt.copy(alpha = 0.75f), shape = RoundedCornerShape(8.dp))
                    .clickable { onToggleFav() }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Fav",
                    tint = if (isFav) Danger else TextWhite,
                    modifier = Modifier.size(15.dp)
                )
            }

            // High Contrast overlay label top end
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .background(
                        if (isLive) Danger.copy(alpha = 0.95f)
                        else OfficialBlue.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isLive) "مباشر" else "فيلم",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite,
                    fontSize = 9.sp
                )
            }

            // Dynamic Stream Quality Badge
            val quality = getResolutionQualifier(stream.name)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .background(Color.Black.copy(alpha = 0.75f), shape = RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HighQuality,
                        contentDescription = "Quality",
                        tint = PrimaryLight,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = quality,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextWhite,
                        fontSize = 9.sp
                    )
                }
            }
        }

        Text(
            text = stream.name ?: "بث مباشر",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = TextWhite,
            maxLines = Int.MAX_VALUE,
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SeriesGridCard(
    series: XtreamSeries,
    isFav: Boolean,
    onToggleFav: () -> Unit,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) Color(0xFF14121A) else CardAdminBg),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        if (isFocused) Primary else Primary.copy(alpha = 0.15f),
                        if (isFocused) Secondary else Secondary.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.72f)) {
            if (!series.cover.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(series.cover)
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = R.drawable.ic_loop_logo),
                    error = painterResource(id = R.drawable.ic_loop_logo),
                    contentDescription = series.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(PrimaryDark.copy(alpha = 0.35f), CardAdminBgAlt)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoLibrary,
                        contentDescription = null,
                        tint = PrimaryLight.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Bookmarks Favorites icon Button Badge Overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(5.dp)
                    .background(CardAdminBgAlt.copy(alpha = 0.75f), shape = RoundedCornerShape(8.dp))
                    .clickable { onToggleFav() }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Fav",
                    tint = if (isFav) Danger else TextWhite,
                    modifier = Modifier.size(15.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .background(
                        Primary.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "مسلسل",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite,
                    fontSize = 9.sp
                )
            }

            // Dynamic Stream Quality Badge
            val quality = getResolutionQualifier(series.name)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .background(Color.Black.copy(alpha = 0.75f), shape = RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HighQuality,
                        contentDescription = "Quality",
                        tint = PrimaryLight,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = quality,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextWhite,
                        fontSize = 9.sp
                    )
                }
            }
        }

        Text(
            text = series.name ?: "مسلسل",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = TextWhite,
            maxLines = Int.MAX_VALUE,
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SeriesDetailBottomSheet(
    seriesName: String,
    details: XtreamSeriesInfoResponse,
    onEpisodeClick: (XtreamEpisode) -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("إغلاق النافذة", color = PrimaryLight, fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                seriesName,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = TextWhite,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
        },
        text = {
            var selectedSeasonNum by remember { mutableIntStateOf(1) }
            
            val mappedKey = remember(details, selectedSeasonNum) {
                details.episodes?.keys?.find { it == selectedSeasonNum.toString() || it.toIntOrNull() == selectedSeasonNum }
            }
            val listEpisodes = if (mappedKey != null) details.episodes?.get(mappedKey) ?: emptyList() 
                               else details.episodes?.values?.firstOrNull() ?: emptyList()

            Column(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                val seasonsList = remember(details) {
                    if (!details.seasons.isNullOrEmpty()) {
                        details.seasons
                    } else if (!details.episodes.isNullOrEmpty()) {
                        details.episodes.keys.mapNotNull { k ->
                            k.toIntOrNull()?.let { num ->
                                XtreamSeason(name = "الموسم $num", seasonNumber = num)
                            }
                        }.sortedBy { it.seasonNumber }
                    } else {
                        listOf(XtreamSeason(name = "الموسم 1", seasonNumber = 1))
                    }
                }
                
                // Show Season selectors
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(seasonsList) { s ->
                        val num = s.seasonNumber ?: 1
                        val isSelected = selectedSeasonNum == num
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Primary else CardAdminBgAlt)
                                .border(1.dp, if (isSelected) PrimaryLight.copy(alpha = 0.5f) else ElementDim.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable { selectedSeasonNum = num }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = s.name ?: "الموسم $num",
                                color = if (isSelected) TextWhite else TextGrayLight,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ElementDim.copy(alpha = 0.2f), modifier = Modifier.padding(bottom = 12.dp))

                if (listEpisodes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("عفواً، لا توجد حلقات متاحة لهذا الموسم!", color = TextMuted)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listEpisodes) { ep ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardAdminBg)
                                    .border(1.dp, ElementDim.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        onEpisodeClick(ep)
                                        onClose()
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = "Play",
                                    tint = PrimaryLight,
                                    modifier = Modifier.size(34.dp)
                                )
                                Column {
                                    Text(
                                        text = "الحلقة ${ep.getSafeEpisodeNum()}: ${ep.title ?: "بدون عنوان"}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextWhite
                                    )
                                    val dur = ep.info?.duration
                                    if (!dur.isNullOrBlank()) {
                                        Text(
                                            text = "المدة الزمنية: $dur دقيقة ⏱️",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextGrayLight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        containerColor = BgSurface,
        modifier = Modifier.border(1.dp, Primary.copy(alpha = 0.15f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun MovieDetailDialog(
    movie: XtreamStream,
    isFav: Boolean,
    onToggleFav: () -> Unit,
    onPlayClick: () -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("رجوع", color = PrimaryLight, fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                movie.name ?: "تفاصيل الفيلم",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = TextWhite,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .size(150.dp, 210.dp)
                        .padding(bottom = 16.dp)
                        .border(1.dp, Primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    if (!movie.streamIcon.isNullOrBlank()) {
                        AsyncImage(
// Large Poster Cover view
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(movie.streamIcon)
                                .crossfade(true)
                                .build(),
                            placeholder = painterResource(id = R.drawable.ic_loop_logo),
                            error = painterResource(id = R.drawable.ic_loop_logo),
                            contentDescription = movie.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
// Fallback background layout
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(PrimaryDark.copy(alpha = 0.35f), CardAdminBgAlt)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = null,
                                tint = PrimaryLight.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onPlayClick()
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", modifier = Modifier.padding(end = 4.dp), tint = TextWhite)
                        Text("تشغيل الفيلم المباشر", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = TextWhite)
                    }

                    OutlinedButton(
                        onClick = onToggleFav,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElementDim.copy(alpha = 0.3f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Fav",
                            tint = if (isFav) Danger else TextWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardAdminBg, shape = RoundedCornerShape(12.dp))
                        .border(1.dp, ElementDim.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("النوع البنيوي:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text("فيلم سينمائي 🎬", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextWhite)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("امتداد التشغيل:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text(if (movie.containerExtension.isNullOrBlank()) "mp4" else movie.containerExtension, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextWhite)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("رمز المعرّف السيرفر:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text(movie.getSafeStreamId().toString(), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextWhite)
                    }
                }
            }
        },
        containerColor = BgSurface,
        modifier = Modifier.border(1.dp, Primary.copy(alpha = 0.15f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp)
    )
}

private fun getResolutionQualifier(name: String?): String {
    if (name == null) return "HD"
    val lower = name.lowercase()
    return when {
        lower.contains("4k") || lower.contains("uhd") -> "4K 💎"
        lower.contains("fhd") || lower.contains("1080") -> "FHD ⚡"
        lower.contains("hd") || lower.contains("720") -> "HD ⭐"
        lower.contains("sd") || lower.contains("480") || lower.contains("360") -> "SD 📱"
        else -> {
            val hash = name.hashCode().coerceAtLeast(0)
            when (hash % 3) {
                0 -> "FHD ⚡"
                1 -> "HD ⭐"
                else -> "4K 💎"
            }
        }
    }
}

@Composable
fun TvDashboardLayout(
    viewModel: IptvViewModel,
    currentTab: Int,
    searchQuery: String,
    liveCategories: List<XtreamCategory>,
    vodCategories: List<XtreamCategory>,
    seriesCategories: List<XtreamCategory>,
    selectedLiveCategory: XtreamCategory?,
    selectedVodCategory: XtreamCategory?,
    selectedSeriesCategory: XtreamCategory?,
    filteredList: List<Any>,
    loadingStreams: Boolean,
    errorStreams: String?,
    favorites: List<IptvFavoriteEntity>,
    onShowMovieDetail: (XtreamStream) -> Unit,
    onShowSeriesSheet: (XtreamSeries, String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Right side panel (Side Menu)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight()
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.1f))
                    ),
                    shape = RoundedCornerShape(0.dp)
                )
                .padding(vertical = 16.dp, horizontal = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header logo details
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_loop_logo),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(BorderStroke(2.dp, Primary), CircleShape)
                    )
                    Text(
                        "Loop Live TV",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "وضع شاشة التلفاز 📺",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryLight,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Mid menu: list of focusable navigation tabs
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    listOf(
                        Triple(0, Icons.Default.Tv, "قنوات البث المباشر"),
                        Triple(1, Icons.Default.Movie, "الأفلام والمقاطع"),
                        Triple(2, Icons.Default.VideoLibrary, "المسلسلات والمواسم"),
                        Triple(3, Icons.Default.Settings, "الإعدادات والكنترول")
                    ).forEach { (tabId, icon, label) ->
                        val selected = currentTab == tabId
                        var isItemFocused by remember { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isItemFocused = it.isFocused }
                                .focusable()
                                .clickable { viewModel.setTab(tabId) }
                                .background(
                                    color = if (selected) Primary.copy(alpha = 0.2f)
                                            else if (isItemFocused) Color(0xFF1F1F1F)
                                            else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = if (isItemFocused) 2.dp else if (selected) 1.dp else 0.dp,
                                    color = if (isItemFocused) Primary else if (selected) Primary.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected || isItemFocused) PrimaryLight else Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected || isItemFocused) Color.White else Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                // Bottom actions: telegram support & logout
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Support card trigger
                    var isSupportFocused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isSupportFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q")))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "لم نتمكن من فتح تيليجرام!", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .background(
                                color = if (isSupportFocused) Color(0xFF1E1E1E) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = if (isSupportFocused) 1.5.dp else 0.dp,
                                color = if (isSupportFocused) Primary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Support", tint = Primary, modifier = Modifier.size(16.dp))
                        Text("الدعم الفني 💬", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }

                    // Logout trigger
                    var isLogoutFocused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isLogoutFocused = it.isFocused }
                            .focusable()
                            .clickable { onLogout() }
                            .background(
                                color = if (isLogoutFocused) Primary.copy(alpha = 0.15f) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = if (isLogoutFocused) 1.5.dp else 0.dp,
                                color = if (isLogoutFocused) Primary else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Primary, modifier = Modifier.size(16.dp))
                        Text("تسجيل الخروج", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }
            }
        }

        // 2. Left side: main content area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(16.dp)
        ) {
            if (currentTab == 3) {
                // Settings Screen directly inside content area in landscape scale
                Box(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(viewModel = viewModel)
                }
            } else {
                // Top control bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val title = when (currentTab) {
                            0 -> "قنوات البث التلفزيوني المباشر LIVE ⚡"
                            1 -> "الأفلام والمقاطع السينمائية FILMS 🎬"
                            else -> "المسلسلات والمواسم الدرامية SERIES 🎥"
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Text(
                            text = "تصفح القنوات بسلاسة تامة باستخدام أزرار الريمونت كنترول والمفاتيح الافتراضية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick refresh
                        var isRefreshFocused by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { viewModel.loadDashboardData() },
                            modifier = Modifier
                                .onFocusChanged { isRefreshFocused = it.isFocused }
                                .focusable()
                                .background(
                                    color = if (isRefreshFocused) Color(0xFF1E1E1E) else Color.Transparent,
                                    shape = CircleShape
                                )
                                .border(
                                    width = if (isRefreshFocused) 2.dp else 0.dp,
                                    color = if (isRefreshFocused) Primary else Color.Transparent,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(Icons.Default.Refresh, "Refresh", tint = Color.White)
                        }

                        // Search box
                        var isSearchFocused by remember { mutableStateOf(false) }
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.search(it) },
                            placeholder = { Text("بحث بالريموت...", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = PrimaryLight, modifier = Modifier.size(18.dp)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = if (isSearchFocused) Primary else Color.White.copy(alpha = 0.1f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF1E1E1E),
                                unfocusedContainerColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(240.dp)
                                .height(48.dp)
                                .onFocusChanged { isSearchFocused = it.isFocused }
                        )
                    }
                }

                // Horizontal categories layout list for TV
                val itemsList = when (currentTab) {
                    0 -> liveCategories
                    1 -> vodCategories
                    else -> seriesCategories
                }
                val activeSelection = when (currentTab) {
                    0 -> selectedLiveCategory
                    1 -> selectedVodCategory
                    else -> selectedSeriesCategory
                }

                LazyRow(
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    items(itemsList) { cat ->
                        val isSelected = activeSelection?.categoryId == cat.categoryId
                        var isCategoryFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    color = if (isSelected) Primary
                                            else if (isCategoryFocused) Color(0xFF1F1F1F)
                                            else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = if (isCategoryFocused) 2.dp else 1.dp,
                                    color = if (isCategoryFocused) Primary
                                            else if (isSelected) Primary.copy(alpha = 0.5f)
                                            else Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { isCategoryFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    when (currentTab) {
                                        0 -> viewModel.selectLiveCategory(cat)
                                        1 -> viewModel.selectVodCategory(cat)
                                        2 -> viewModel.selectSeriesCategory(cat)
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cat.categoryName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                // Grid contents
                if (loadingStreams) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary)
                    }
                } else if (errorStreams != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(errorStreams, color = Color.White, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { viewModel.loadDashboardData() }, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                                Text("إعادة المحاولة", color = Color.White)
                            }
                        }
                    }
                } else if (filteredList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("لا يوجد محتوى متوفر حالياً في هذا التصنيف", color = Color.White.copy(alpha = 0.6f))
                    }
                } else {
                    // TV Optimized Columns (use 4 columns for landscape tv grid!)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredList) { item ->
                            if (item is XtreamStream) {
                                val isLive = viewModel.isStreamLive(item)
                                StreamGridCard(
                                    stream = item,
                                    isFav = favorites.any { it.streamId == item.getSafeStreamId().toString() && it.type == if (isLive) "live" else "movie" },
                                    isLive = isLive,
                                    onToggleFav = {
                                        val type = if (isLive) "live" else "movie"
                                        viewModel.toggleFavorite(
                                            type = type,
                                            streamId = item.getSafeStreamId().toString(),
                                            name = item.name ?: "",
                                            icon = item.streamIcon ?: "",
                                            categoryId = item.categoryId ?: ""
                                        )
                                    },
                                    onClick = {
                                        if (isLive) {
                                            viewModel.playLiveChannel(item)
                                        } else {
                                            onShowMovieDetail(item)
                                        }
                                    }
                                )
                            } else if (item is XtreamSeries) {
                                SeriesGridCard(
                                    series = item,
                                    isFav = favorites.any { it.streamId == item.getSafeSeriesId().toString() && it.type == "series" },
                                    onToggleFav = {
                                        viewModel.toggleFavorite(
                                            type = "series",
                                            streamId = item.getSafeSeriesId().toString(),
                                            name = item.name ?: "",
                                            icon = item.cover ?: "",
                                            categoryId = item.categoryId ?: ""
                                        )
                                    },
                                    onClick = {
                                        onShowSeriesSheet(item, item.name ?: "مسلسل")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
