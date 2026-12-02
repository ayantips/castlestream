package com.kaleem.castlestream.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.kaleem.castlestream.data.CastleCatalog
import com.kaleem.castlestream.data.CricketMatch
import com.kaleem.castlestream.data.MediaCategory
import com.kaleem.castlestream.data.MediaItem
import com.kaleem.castlestream.data.WatchlistStore
import com.kaleem.castlestream.ui.components.VideoPlayerOverlay
import com.kaleem.castlestream.ui.theme.CardSurface
import com.kaleem.castlestream.ui.theme.CinemaGold
import com.kaleem.castlestream.ui.theme.CinemaGoldMuted
import com.kaleem.castlestream.ui.theme.ElevatedSurface
import com.kaleem.castlestream.ui.theme.HairlineBorder
import com.kaleem.castlestream.ui.theme.LiveCrimson
import com.kaleem.castlestream.ui.theme.LiveEmerald
import com.kaleem.castlestream.ui.theme.ObsidianBg
import com.kaleem.castlestream.ui.theme.TabularNumberStyle
import com.kaleem.castlestream.ui.theme.TextPrimary
import com.kaleem.castlestream.ui.theme.TextSecondary
import com.kaleem.castlestream.ui.theme.TextTertiary
import kotlinx.coroutines.launch

enum class AppSection(val label: String, val icon: ImageVector) {
    DISCOVER("Discover", Icons.Rounded.Home),
    SPORTS("Live Sports", Icons.Rounded.SportsCricket),
    SHORTS("Shorts", Icons.Rounded.PlayCircle),
    WATCHLIST("Watchlist", Icons.Rounded.Bookmark),
    OFFLINE("Offline Queue", Icons.Rounded.Download),
    AUDIT("Privacy & Build", Icons.Rounded.Security)
}

data class ActivePlayback(
    val title: String,
    val subtitle: String,
    val url: String,
    val isLive: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CastleStreamApp() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val store = remember { WatchlistStore(context) }

    val watchlistIds by store.watchlistIds.collectAsState()
    val offlineIds by store.offlineQueueIds.collectAsState()

    var currentSection by remember { mutableStateOf(AppSection.DISCOVER) }
    var selectedCategory by remember { mutableStateOf(MediaCategory.ALL) }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMediaDetail by remember { mutableStateOf<MediaItem?>(null) }
    var activePlayback by remember { mutableStateOf<ActivePlayback?>(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val filteredItems = remember(selectedCategory, searchQuery) {
        CastleCatalog.featuredItems.filter { item ->
            val catMatch = selectedCategory == MediaCategory.ALL || item.category == selectedCategory
            val queryMatch = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.subtitle.contains(searchQuery, ignoreCase = true) ||
                item.tags.any { it.contains(searchQuery, ignoreCase = true) }
            catMatch && queryMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = ElevatedSurface,
                    drawerContentColor = TextPrimary,
                    modifier = Modifier.width(300.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CinemaGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Movie,
                                    contentDescription = null,
                                    tint = ObsidianBg
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "CastleStream",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Clean Native • v1.0",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CinemaGold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    AppSection.entries.forEach { section ->
                        val countBadge = when (section) {
                            AppSection.WATCHLIST -> watchlistIds.size
                            AppSection.OFFLINE -> offlineIds.size
                            else -> 0
                        }
                        NavigationDrawerItem(
                            selected = currentSection == section,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentSection = section
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(section.icon, contentDescription = null) },
                            label = { Text(section.label) },
                            badge = if (countBadge > 0) {
                                {
                                    Text(
                                        text = countBadge.toString(),
                                        style = TabularNumberStyle.copy(fontSize = 12.sp),
                                        color = CinemaGold
                                    )
                                }
                            } else null,
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = CinemaGoldMuted,
                                selectedIconColor = CinemaGold,
                                selectedTextColor = TextPrimary,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        ) {
            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ElevatedSurface)
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { drawerState.open() }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Open Menu",
                                    tint = TextPrimary
                                )
                            }

                            Text(
                                text = currentSection.label,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    searchVisible = !searchVisible
                                    if (!searchVisible) searchQuery = ""
                                    if (searchVisible) currentSection = AppSection.DISCOVER
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (searchVisible) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = if (searchVisible) CinemaGold else TextPrimary
                                )
                            }
                        }

                        AnimatedVisibility(visible = searchVisible) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search movies, live streams, tags...") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CinemaGold,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = CinemaGold
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    }
                },
                bottomBar = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ElevatedSurface)
                            .navigationBarsPadding()
                    ) {
                        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = ElevatedSurface,
                            tonalElevation = 0.dp
                        ) {
                            val primaryTabs = listOf(
                                AppSection.DISCOVER,
                                AppSection.SPORTS,
                                AppSection.SHORTS,
                                AppSection.WATCHLIST
                            )
                            primaryTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentSection == tab,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentSection = tab
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CinemaGold,
                                        selectedTextColor = CinemaGold,
                                        indicatorColor = CinemaGoldMuted,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentSection) {
                        AppSection.DISCOVER -> DiscoverScreen(
                            items = filteredItems,
                            selectedCategory = selectedCategory,
                            onCategorySelected = { selectedCategory = it },
                            watchlistIds = watchlistIds,
                            onPlay = { item ->
                                activePlayback = ActivePlayback(
                                    title = item.title,
                                    subtitle = item.subtitle,
                                    url = item.streamUrl,
                                    isLive = item.isLive
                                )
                            },
                            onOpenDetail = { selectedMediaDetail = it },
                            onToggleWatchlist = { item ->
                                val added = store.toggleWatchlist(item.id)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (added) "Saved ${item.title} to Watchlist"
                                        else "Removed ${item.title} from Watchlist"
                                    )
                                }
                            }
                        )

                        AppSection.SPORTS -> SportsHubScreen(
                            matches = CastleCatalog.cricketMatches,
                            onWatchHighlights = { match ->
                                activePlayback = ActivePlayback(
                                    title = "${match.teamACode} vs ${match.teamBCode}",
                                    subtitle = match.tournament,
                                    url = match.highlightStreamUrl,
                                    isLive = match.isLive
                                )
                            }
                        )

                        AppSection.SHORTS -> ShortsScreen(
                            shorts = CastleCatalog.featuredItems.filter { it.isShort || it.category == MediaCategory.ACTION },
                            onPlay = { item ->
                                activePlayback = ActivePlayback(
                                    title = item.title,
                                    subtitle = item.subtitle,
                                    url = item.streamUrl,
                                    isLive = false
                                )
                            }
                        )

                        AppSection.WATCHLIST -> SavedCollectionScreen(
                            title = "Your Watchlist",
                            emptyMessage = "Tap Save on any movie or stream to build your personal watchlist.",
                            items = CastleCatalog.featuredItems.filter { watchlistIds.contains(it.id) },
                            onPlay = { item ->
                                activePlayback = ActivePlayback(item.title, item.subtitle, item.streamUrl, item.isLive)
                            },
                            onOpenDetail = { selectedMediaDetail = it }
                        )

                        AppSection.OFFLINE -> SavedCollectionScreen(
                            title = "Offline Queue",
                            emptyMessage = "Queue titles from the detail sheet for quick offline access.",
                            items = CastleCatalog.featuredItems.filter { offlineIds.contains(it.id) },
                            onPlay = { item ->
                                activePlayback = ActivePlayback(item.title, item.subtitle, item.streamUrl, item.isLive)
                            },
                            onOpenDetail = { selectedMediaDetail = it }
                        )

                        AppSection.AUDIT -> PrivacyAuditScreen()
                    }
                }
            }
        }

        selectedMediaDetail?.let { item ->
            ModalBottomSheet(
                onDismissRequest = { selectedMediaDetail = null },
                containerColor = ElevatedSurface,
                contentColor = TextPrimary
            ) {
                MediaDetailSheet(
                    item = item,
                    isSaved = watchlistIds.contains(item.id),
                    isQueued = offlineIds.contains(item.id),
                    onPlay = {
                        selectedMediaDetail = null
                        activePlayback = ActivePlayback(item.title, item.subtitle, item.streamUrl, item.isLive)
                    },
                    onToggleWatchlist = {
                        val added = store.toggleWatchlist(item.id)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (added) "Saved to Watchlist" else "Removed from Watchlist"
                            )
                        }
                    },
                    onToggleOffline = {
                        val added = store.toggleOfflineQueue(item.id)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (added) "Added to Offline Queue" else "Removed from Offline Queue"
                            )
                        }
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = activePlayback != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            activePlayback?.let { playback ->
                VideoPlayerOverlay(
                    title = playback.title,
                    subtitle = playback.subtitle,
                    streamUrl = playback.url,
                    isLive = playback.isLive,
                    onClose = { activePlayback = null }
                )
            }
        }
    }
}

@Composable
private fun DiscoverScreen(
    items: List<MediaItem>,
    selectedCategory: MediaCategory,
    onCategorySelected: (MediaCategory) -> Unit,
    watchlistIds: Set<String>,
    onPlay: (MediaItem) -> Unit,
    onOpenDetail: (MediaItem) -> Unit,
    onToggleWatchlist: (MediaItem) -> Unit
) {
    val hero = items.firstOrNull() ?: CastleCatalog.featuredItems.first()
    val haptic = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Featured Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
                    .clickable { onOpenDetail(hero) }
            ) {
                AsyncImage(
                    model = hero.posterUrl,
                    contentDescription = hero.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x220A0B0F), Color(0xE60A0B0F))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CinemaGold)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "FEATURED",
                                style = TabularNumberStyle.copy(fontSize = 10.sp),
                                color = ObsidianBg
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${hero.rating} • ${hero.year} • ${hero.durationText}",
                            style = TabularNumberStyle.copy(fontSize = 12.sp),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = hero.title,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = hero.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPlay(hero)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaGold,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play Now", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleWatchlist(hero)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(42.dp)
                        ) {
                            val saved = watchlistIds.contains(hero.id)
                            Icon(
                                imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (saved) "Saved" else "Watchlist", color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MediaCategory.entries) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCategorySelected(category)
                        },
                        label = { Text(category.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaGold,
                            selectedLabelColor = ObsidianBg,
                            containerColor = CardSurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = CinemaGold
                        )
                    )
                }
            }
        }

        // Catalog Cards
        item {
            Text(
                text = "STREAMING CATALOG (${items.size})",
                style = TabularNumberStyle.copy(fontSize = 12.sp),
                color = TextTertiary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        items(items, key = { it.id }) { item ->
            MediaRowCard(
                item = item,
                isSaved = watchlistIds.contains(item.id),
                onPlay = { onPlay(item) },
                onOpenDetail = { onOpenDetail(item) },
                onToggleWatchlist = { onToggleWatchlist(item) }
            )
        }
    }
}

@Composable
private fun MediaRowCard(
    item: MediaItem,
    isSaved: Boolean,
    onPlay: () -> Unit,
    onOpenDetail: () -> Unit,
    onToggleWatchlist: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
            .clickable { onOpenDetail() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(10.dp))
                .background(ElevatedSurface)
        ) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (item.isLive) LiveCrimson else Color(0xCC0A0B0F))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.durationText,
                    style = TabularNumberStyle.copy(fontSize = 10.sp),
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = CinemaGold,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${item.rating} • ${item.category.label}",
                    style = TabularNumberStyle.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
            }
        }

        IconButton(onClick = onToggleWatchlist, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = "Save to Watchlist",
                tint = if (isSaved) CinemaGold else TextSecondary
            )
        }

        IconButton(
            onClick = onPlay,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(CinemaGoldMuted)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Play",
                tint = CinemaGold
            )
        }
    }
}

@Composable
private fun SportsHubScreen(
    matches: List<CricketMatch>,
    onWatchHighlights: (CricketMatch) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "CRICKET & LIVE SPORTS CENTER",
                style = TabularNumberStyle.copy(fontSize = 12.sp),
                color = TextTertiary
            )
        }
        items(matches, key = { it.id }) { match ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match.tournament,
                        style = TabularNumberStyle.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (match.isLive) Color(0x33EF4444) else ElevatedSurface)
                            .border(
                                1.dp,
                                if (match.isLive) LiveCrimson else HairlineBorder,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (match.isLive) "● LIVE" else "UPCOMING",
                            style = TabularNumberStyle.copy(fontSize = 10.sp),
                            color = if (match.isLive) LiveCrimson else TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ScoreRow(match.teamA, match.teamAScore, match.teamAOvers, highlight = true)
                Spacer(modifier = Modifier.height(8.dp))
                ScoreRow(match.teamB, match.teamBScore, match.teamBOvers, highlight = false)

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = match.statusText,
                            style = MaterialTheme.typography.titleMedium,
                            color = LiveEmerald
                        )
                        Text(
                            text = "${match.runRate} • ${match.venue}",
                            style = TabularNumberStyle.copy(fontSize = 11.sp),
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = { onWatchHighlights(match) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaGold,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Rounded.LiveTv, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (match.isLive) "Stream" else "Preview", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreRow(team: String, score: String, overs: String, highlight: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = team,
            style = MaterialTheme.typography.titleMedium,
            color = if (highlight) TextPrimary else TextSecondary
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = score,
                style = TabularNumberStyle.copy(fontSize = 18.sp),
                color = if (highlight) CinemaGold else TextPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "($overs ov)",
                style = TabularNumberStyle.copy(fontSize = 12.sp),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ShortsScreen(
    shorts: List<MediaItem>,
    onPlay: (MediaItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "QUICK REELS & TRAILERS",
                style = TabularNumberStyle.copy(fontSize = 12.sp),
                color = TextTertiary
            )
        }
        items(shorts, key = { it.id }) { item ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
                    .clickable { onPlay(item) }
            ) {
                AsyncImage(
                    model = item.posterUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD0A0B0F))))
                )
                Icon(
                    imageVector = Icons.Rounded.PlayCircle,
                    contentDescription = "Play Short",
                    tint = CinemaGold,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(item.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${item.subtitle} • ${item.durationText}",
                        style = TabularNumberStyle.copy(fontSize = 12.sp),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedCollectionScreen(
    title: String,
    emptyMessage: String,
    items: List<MediaItem>,
    onPlay: (MediaItem) -> Unit,
    onOpenDetail: (MediaItem) -> Unit
) {
    if (items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(emptyMessage, style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { item ->
                MediaRowCard(
                    item = item,
                    isSaved = true,
                    onPlay = { onPlay(item) },
                    onOpenDetail = { onOpenDetail(item) },
                    onToggleWatchlist = { onOpenDetail(item) }
                )
            }
        }
    }
}

@Composable
private fun MediaDetailSheet(
    item: MediaItem,
    isSaved: Boolean,
    isQueued: Boolean,
    onPlay: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onToggleOffline: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(item.title, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${item.year} • ${item.category.label} • ${item.durationText} • ★ ${item.rating}",
            style = TabularNumberStyle.copy(fontSize = 12.sp),
            color = CinemaGold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(item.synopsis, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onPlay,
            colors = ButtonDefaults.buttonColors(containerColor = CinemaGold, contentColor = ObsidianBg),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Stream Now (Media3)", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onToggleWatchlist,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = CinemaGold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSaved) "Saved" else "Watchlist", color = TextPrimary)
            }

            OutlinedButton(
                onClick = onToggleOffline,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    if (isQueued) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                    contentDescription = null,
                    tint = if (isQueued) LiveEmerald else TextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isQueued) "Queued" else "Offline", color = TextPrimary)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PrivacyAuditScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "PLAY STORE COMPLIANCE & SECURITY",
                style = TabularNumberStyle.copy(fontSize = 12.sp),
                color = TextTertiary
            )
        }
        val itemsList = listOf(
            "Zero Invasive Permissions" to "Removed READ_LOGS, PACKAGE_USAGE_STATS, REQUEST_INSTALL_PACKAGES, WRITE_SETTINGS, READ_CALENDAR, and FINE_LOCATION.",
            "No Packer / Unpacked Native Code" to "Pure Kotlin + Jetpack Compose + Media3 (ExoPlayer) compiled cleanly with R8 shrinking and targetSdk 36.",
            "HTTPS-Only Transport" to "Cleartext HTTP traffic disabled; all streams & images load over TLS.",
            "No Third-Party Adware SDKs" to "Removed Vungle, InMobi, MBridge, Unity Ads, Paho MQTT, and device fingerprinting providers."
        )
        items(itemsList) { (title, desc) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = LiveEmerald)
                Spacer(modifier = Modifier.height(4.dp))
                Text(desc, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
