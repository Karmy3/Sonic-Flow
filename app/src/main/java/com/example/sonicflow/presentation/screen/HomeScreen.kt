package com.example.sonicflow.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.presentation.viewmodel.HomeViewModel
import com.example.sonicflow.presentation.viewmodel.PlayerViewModel
import coil.compose.AsyncImage
import com.example.sonicflow.presentation.screen.components.OptionItem
import com.example.sonicflow.presentation.viewmodel.PlaylistViewModel
import com.example.sonicflow.presentation.viewmodel.SortOrder

val BackgroundDark = Color(0xFF0F0E13)
val SurfaceDark = Color(0xFF1C1B21)
val PurpleMain = Color(0xFF9D84FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel,
    playerViewModel: PlayerViewModel,
    playlistViewModel: PlaylistViewModel,
    currentTrack: Track?,
    isPlaying: Boolean,
    onTrackClick: (Track) -> Unit,
    onMiniPlayerClick: () -> Unit,
    onSortSelected: (SortOrder) -> Unit,
) {
    val tracks = viewModel.tracks.observeAsState(emptyList())
    var showMenu by remember { mutableStateOf(false) }
    var selectedTrackForMenu by remember { mutableStateOf<Track?>(null) }
    val sheetState = rememberModalBottomSheetState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    var isSearchActive by remember { mutableStateOf(false) }
    val user by viewModel.currentUser.collectAsState()
    var showCreateSheet by remember { mutableStateOf(false) }
    val filteredPlaylists by playlistViewModel.allPlaylists.collectAsState()

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isSearchActive) {
                        // ÉTAT NORMAL : Titre + Icône Loupe
                        Text(
                            text = "Library",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            // Menu de Tri
                            SortDropdownMenu(
                                currentSortOrder = viewModel.currentSortOrder,
                                onSortSelected = onSortSelected
                            )

                            //Bouton loupe
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Ouvrir la recherche",
                                    tint = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // L'AVATAR
                            UserAvatar(
                                user = user,
                                onSettingsClick = { /* ... */ },
                                onLogoutClick = {
                                    navController.navigate("sign_out_confirm")
                                }
                            )
                        }
                    } else {
                        // ÉTAT RECHERCHE : Champ de texte + Icône Fermer
                        TextField(
                            value = viewModel.searchQuery,
                            onValueChange = {
                                viewModel.onSearchQueryChange(it)
                                playlistViewModel.onSearchQueryChanged(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search ...", color = Color.Gray) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceDark,
                                unfocusedContainerColor = SurfaceDark,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = PurpleMain,
                                focusedIndicatorColor = PurpleMain
                            ),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                            },
                            trailingIcon = {
                                IconButton(onClick = {
                                    isSearchActive = false
                                    viewModel.onSearchQueryChange("")
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Fermer", tint = Color.White)
                                }
                            }
                        )
                    }
                }

                // On affiche les onglets (Tracks, Albums...) seulement si on ne cherche pas
                if (!isSearchActive) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.padding(16.dp)) {
                        // Onglet Tracks
                        Text(
                            text = "Tracks",
                            modifier = Modifier.clickable {  viewModel.onTabSelected("Tracks")},
                            color = if (selectedTab == "Tracks") PurpleMain else Color.Gray,
                            fontWeight = if (selectedTab == "Tracks") FontWeight.Bold else FontWeight.Normal
                        )

                        Spacer(modifier = Modifier.width(20.dp))
                        Text(
                            text = "Albums",
                            modifier = Modifier.clickable { viewModel.onTabSelected("Albums") },
                            color = if (selectedTab == "Albums") PurpleMain else Color.Gray,
                            fontWeight = if (selectedTab == "Albums") FontWeight.Bold else FontWeight.Normal
                        )

                        Spacer(modifier = Modifier.width(20.dp))

                        // Onglet Playlists
                        Text(
                            text = "Playlists",
                            modifier = Modifier.clickable { viewModel.onTabSelected("Playlists") },
                            color = if (selectedTab == "Playlists") PurpleMain else Color.Gray,
                            fontWeight = if (selectedTab == "Playlists") FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        },
        bottomBar = {
            // On affiche le MiniPlayer seulement si une piste est chargée
            if (currentTrack != null) {
                MiniPlayer(
                    track = currentTrack,
                    isPlaying = isPlaying,
                    onTogglePlay = { playerViewModel.togglePlayPause() },
                    onClick = onMiniPlayerClick
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (selectedTab) {
                "Tracks" -> {
                    // Si l'onglet est Tracks, on affiche la liste des musiques
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(tracks.value?.size ?: 0) { index ->
                            val track = tracks.value!![index]
                            TrackItem(
                                track = track,
                                onClick = {
                                    viewModel.playTrack(track)
                                    onMiniPlayerClick()
                                },
                                onMenuClick = {
                                    selectedTrackForMenu = track
                                    showMenu = true
                                }
                            )
                        }
                    }
                }
                "Albums" -> {
                    // 1. On récupère la liste d'albums depuis le ViewModel
                    val albumList by viewModel.albums.observeAsState(emptyList())

                    // 2. On l'affiche
                    AlbumsContent(
                        albums = albumList,
                        onAlbumClick = { album ->
                            println("Clic sur l'album : ${album.name}")
                        }
                    )
                }

                "Playlists" -> {
                    PlaylistsContent(
                        playlists = filteredPlaylists,
                        onCreateClick = {showCreateSheet = true },
                        onPlaylistClick = { playlist ->
                            navController.navigate("playlist_detail/${playlist.id}/${playlist.name}")}
                    )

                    if (showCreateSheet) {
                        CreatePlaylistSheet(
                            onDismiss = { showCreateSheet = false },
                            onCreate = { playlistName ->
                                // Appelle la fonction du ViewModel avec le callback de navigation
                                playlistViewModel.createPlaylist(playlistName) { newId ->
                                    showCreateSheet = false
                                    // Navigue direct vers l'écran de détail après création
                                    navController.navigate("playlist_detail/$newId/$playlistName")
                                }
                            }
                        )
                    }
                }
            }
        }

    }

    if (showMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMenu = false },
            sheetState = sheetState,
            containerColor = SurfaceDark,
            contentColor = Color.White
        ) {
            // Liste des actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, top = 8.dp)
            ) {
                OptionItem(
                    icon = Icons.Default.QueueMusic,
                    label = "Ajouter à la file d'attente"
                ) {
                    playerViewModel.addToQueue(selectedTrackForMenu!!)
                    showMenu = false
                }

                OptionItem(Icons.Default.Favorite, "Ajouter aux favoris") { /* Action */ }
                OptionItem(Icons.Default.PlaylistAdd, "Ajouter à une playlist") { /* Action */ }
                OptionItem(Icons.Default.Share, "Partager le morceau") { /* Action */ }
                OptionItem(Icons.Default.Info, "Détails de la piste") { showMenu = false }
            }
        }
    }

}

@Composable
fun MiniPlayer(
    track: Track,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .height(70.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        color = SurfaceDark.copy(alpha = 0.9f), // Un peu de transparence comme sur ton image
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image de l'album (ou icône)
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BackgroundDark),
                contentAlignment = Alignment.Center
            ) {
                TrackImage(track = track, modifier = Modifier.fillMaxSize())
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Titre et Artiste
            Column(modifier = Modifier.weight(1f)) {
                Text(track.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(track.artist, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
            }

            // Bouton Favoris (Optionnel, comme sur ton image)
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp).padding(end = 16.dp)
            )

            // Bouton Play/Pause
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun SortDropdownMenu(
    currentSortOrder: SortOrder,
    onSortSelected: (SortOrder) -> Unit
) {
    var showSortMenu by remember { mutableStateOf(false) }

    val options = listOf(
        SortOrder.ARTIST_AZ to "A to Z",
        SortOrder.ARTIST_ZA to "Z to A",
        SortOrder.DATE_NEWEST to "Newest first",
        SortOrder.DATE_OLDEST to "Oldest first"
    )

    Box {
        IconButton(onClick = { showSortMenu = true }) {
            Icon(
                imageVector = Icons.Default.Sort,
                contentDescription = "Sort Music",
                tint = Color.White
            )

            DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false },
                modifier = Modifier.background(SurfaceDark)
            ) {
                options.forEach { (order, label) ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(label, color = Color.White, modifier = Modifier.weight(1f))
                                if (currentSortOrder == order) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = PurpleMain,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSortSelected(order)
                            showSortMenu = false
                        }
                    )
                }
            }
        }
    }
}