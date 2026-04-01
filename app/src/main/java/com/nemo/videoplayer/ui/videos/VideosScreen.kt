package com.nemo.videoplayer.ui.videos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nemo.videoplayer.ui.components.VideoGridItem
import com.nemo.videoplayer.ui.components.VideoListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosScreen(
    onVideoClick: (String, Long) -> Unit,
    onSearchClick: () -> Unit,
    viewModel: VideosViewModel = hiltViewModel()
) {

    val videos by viewModel.videos.collectAsStateWithLifecycle(emptyList())
    val isGridView by viewModel.isGridView.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadVideos()
    }

    Column(modifier = Modifier.fillMaxSize()) {

        TopAppBar(
            title = {
                Text("Videos", fontWeight = FontWeight.Bold)
            },
            actions = {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Filled.Search, contentDescription = null)
                }

                IconButton(onClick = { viewModel.toggleGridView() }) {
                    Icon(
                        if (isGridView) Icons.Filled.ViewList else Icons.Filled.GridView,
                        contentDescription = null
                    )
                }
            }
        )

        if (videos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No videos found")
            }
        }

        else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(videos) { video ->
                    VideoGridItem(
                        video = video,
                        onVideoClick = {
                            onVideoClick(video.path, video.id)
                        }
                    )
                }
            }
        }

        else {
            LazyColumn {
                items(videos) { video ->
                    VideoListItem(
                        video = video,
                        isFavorite = video.id in favoriteIds,
                        onVideoClick = {
                            onVideoClick(video.path, video.id)
                        },
                        onFavoriteClick = {
                            viewModel.toggleFavorite(video.id)
                        }
                    )
                }
            }
        }
    }
}