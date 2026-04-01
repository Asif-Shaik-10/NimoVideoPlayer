package com.nemo.videoplayer.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nemo.videoplayer.domain.model.VideoItem
import com.nemo.videoplayer.domain.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val recentlyPlayed: StateFlow<List<VideoItem>> = videoRepository.getRecentlyPlayed()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favorites: StateFlow<List<VideoItem>> = videoRepository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allVideos: StateFlow<List<VideoItem>> = videoRepository.getAllVideos()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        scanVideos()
    }

    fun scanVideos() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                videoRepository.scanVideos()
            } catch (e: Exception) {
                // Handle error silently
            } finally {
                _isLoading.value = false
            }
        }
    }
}
