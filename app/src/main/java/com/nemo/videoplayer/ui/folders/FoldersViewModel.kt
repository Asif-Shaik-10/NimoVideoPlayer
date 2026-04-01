package com.nemo.videoplayer.ui.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nemo.videoplayer.domain.model.VideoFolder
import com.nemo.videoplayer.domain.model.VideoItem
import com.nemo.videoplayer.domain.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class FoldersViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    val folders: StateFlow<List<VideoFolder>> = videoRepository.getFolders()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getVideosByFolder(folderPath: String): Flow<List<VideoItem>> {
        return videoRepository.getVideosByFolder(folderPath)
    }
}
