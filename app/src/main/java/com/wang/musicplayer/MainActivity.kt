package com.wang.musicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wang.musicplayer.data.AppDatabase
import com.wang.musicplayer.data.Song
import com.wang.musicplayer.ui.theme.MusicPlayerTheme
import com.wang.musicplayer.views.MusicListView
import com.wang.musicplayer.views.SettingsView
import com.wang.musicplayer.views.YoutubeSearchView
import kotlinx.coroutines.launch

enum class Screen {
    MusicPlayer,
    YoutubeSearch,
    Settings
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusicPlayerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MusicPlayerApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicPlayerApp() {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val songDao = remember { db.songDao() }
    val scope = rememberCoroutineScope()

    val songs by songDao.getAllSongs().collectAsState(initial = emptyList())

    // Populate DB with sample data if empty
    LaunchedEffect(Unit) {
        scope.launch {
            if (songs.isEmpty()) {
                val sampleSongs = listOf(
                    Song(title = "Bohemian Rhapsody", artist = "Queen", filePath = "/path/to/song1.mp3", coverRes = android.R.drawable.ic_menu_gallery),
                    Song(title = "Imagine", artist = "John Lennon", filePath = "/path/to/song2.mp3", coverRes = android.R.drawable.ic_menu_gallery),
                    Song(title = "Stayin' Alive", artist = "Bee Gees", filePath = "/path/to/song3.mp3", coverRes = android.R.drawable.ic_menu_gallery),
                    Song(title = "Hotel California", artist = "Eagles", filePath = "/path/to/song4.mp3", coverRes = android.R.drawable.ic_menu_gallery),
                    Song(title = "Billie Jean", artist = "Michael Jackson", filePath = "/path/to/song5.mp3", coverRes = android.R.drawable.ic_menu_gallery),
                    Song(title = "Like a Rolling Stone", artist = "Bob Dylan", filePath = "/path/to/song6.mp3", coverRes = android.R.drawable.ic_menu_gallery),
                    Song(title = "Smells Like Teen Spirit", artist = "Nirvana", filePath = "/path/to/song7.mp3", coverRes = android.R.drawable.ic_menu_gallery),
                    Song(title = "Purple Haze", artist = "Jimi Hendrix", filePath = "/path/to/song8.mp3", coverRes = android.R.drawable.ic_menu_gallery)
                )
                songDao.insertSongs(sampleSongs)
            }
        }
    }

    var selectedSong by remember { mutableStateOf<Song?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isFilterExpanded by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf(Screen.MusicPlayer) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                NavigationDrawerItem(
                    icon = { 
                        Icon(
                            painter = painterResource(id = R.drawable.music_note_2_24px), 
                            contentDescription = null 
                        ) 
                    },
                    label = { Text("Music Player") },
                    selected = currentScreen == Screen.MusicPlayer,
                    onClick = {
                        currentScreen = Screen.MusicPlayer
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("YouTube Search") },
                    selected = currentScreen == Screen.YoutubeSearch,
                    onClick = {
                        currentScreen = Screen.YoutubeSearch
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Settings") },
                    selected = currentScreen == Screen.Settings,
                    onClick = {
                        currentScreen = Screen.Settings
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                Surface(shadowElevation = 4.dp) {
                    Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                        CenterAlignedTopAppBar(
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                                }
                            },
                            title = {
                                when (currentScreen) {
                                    Screen.MusicPlayer -> {
                                        TextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            placeholder = { Text("Search music...") },
                                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                            singleLine = true,
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = Color.Transparent,
                                                unfocusedContainerColor = Color.Transparent,
                                                disabledContainerColor = Color.Transparent,
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent,
                                            )
                                        )
                                    }
                                    Screen.YoutubeSearch -> {
                                        Text("YouTube Search")
                                    }
                                    Screen.Settings -> {
                                        Text("Settings")
                                    }
                                }
                            },
                            actions = {
                                if (currentScreen == Screen.MusicPlayer) {
                                    IconButton(onClick = { isFilterExpanded = !isFilterExpanded }) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.filter_list_24px),
                                            contentDescription = "Filters"
                                        )
                                    }
                                }
                            }
                        )
                        if (currentScreen == Screen.MusicPlayer) {
                            AnimatedVisibility(visible = isFilterExpanded) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(selected = false, onClick = { }, label = { Text("Genre") })
                                    FilterChip(selected = false, onClick = { }, label = { Text("Author") })
                                    FilterChip(selected = false, onClick = { }, label = { Text("Album") })
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                BottomControlBar(
                    selectedSong = selectedSong,
                    isPlaying = isPlaying,
                    onPlayPauseToggle = { isPlaying = !isPlaying }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                when (currentScreen) {
                    Screen.MusicPlayer -> {
                        MusicListView(
                            songs = songs,
                            searchQuery = searchQuery,
                            onSongClick = { song ->
                                selectedSong = song
                                isPlaying = true
                            }
                        )
                    }
                    Screen.YoutubeSearch -> {
                        YoutubeSearchView()
                    }
                    Screen.Settings -> {
                        SettingsView()
                    }
                }
            }
        }
    }
}

@Composable
fun BottomControlBar(
    selectedSong: Song?,
    isPlaying: Boolean,
    onPlayPauseToggle: () -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .navigationBarsPadding()
                .height(64.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedSong != null) {
                Image(
                    painter = painterResource(id = selectedSong.coverRes ?: android.R.drawable.ic_menu_gallery),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surface),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedSong.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selectedSong.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = stringResource(id = R.string.select_music),
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { /* Previous logic */ }) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_media_previous),
                        contentDescription = stringResource(id = R.string.prev_track)
                    )
                }

                IconButton(onClick = onPlayPauseToggle) {
                    Icon(
                        painter = painterResource(
                            id = if (isPlaying) android.R.drawable.ic_media_pause
                            else android.R.drawable.ic_media_play
                        ),
                        contentDescription = stringResource(id = R.string.play_pause)
                    )
                }

                IconButton(onClick = { /* Next logic */ }) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_media_next),
                        contentDescription = stringResource(id = R.string.next_track)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MusicPlayerTheme {
        MusicPlayerApp()
    }
}
