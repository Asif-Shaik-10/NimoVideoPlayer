package com.nemo.videoplayer.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nemo.videoplayer.domain.repository.VideoRepository
import com.nemo.videoplayer.player.NemoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    val nemoPlayer: NemoPlayer
) : ViewModel() {

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _isControlsVisible = MutableStateFlow(true)
    val isControlsVisible: StateFlow<Boolean> = _isControlsVisible.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _brightnessPercent = MutableStateFlow(-1)
    val brightnessPercent: StateFlow<Int> = _brightnessPercent.asStateFlow()

    private val _volumePercent = MutableStateFlow(-1)
    val volumePercent: StateFlow<Int> = _volumePercent.asStateFlow()

    private val _seekIndicator = MutableStateFlow<String?>(null)
    val seekIndicator: StateFlow<String?> = _seekIndicator.asStateFlow()

    private var videoId: Long = 0

    fun playVideo(path: String, id: Long) {
        videoId = id
        viewModelScope.launch {
            val startPosition = if (id > 0) {
                videoRepository.getPlaybackPosition(id)
            } else 0L

            nemoPlayer.playVideo(path, startPosition)
            startPositionUpdater()
        }
    }

    fun playUrl(url: String) {
        nemoPlayer.playUrl(url)
        startPositionUpdater()
    }

    private fun startPositionUpdater() {
        viewModelScope.launch {
            while (true) {
                val player = nemoPlayer.player
                _isPlaying.value = player.isPlaying
                _currentPosition.value = player.currentPosition.coerceAtLeast(0)
                _duration.value = player.duration.coerceAtLeast(0)
                delay(500)
            }
        }
    }

    fun togglePlayPause() {
        nemoPlayer.togglePlayPause()
        _isPlaying.value = nemoPlayer.player.isPlaying
    }

    fun seekTo(position: Long) {
        nemoPlayer.player.seekTo(position)
        _currentPosition.value = position
    }

    fun seekForward(ms: Long = 10000) {
        nemoPlayer.seekBy(ms)
        showSeekIndicator("+${ms / 1000}s")
    }

    fun seekBackward(ms: Long = 10000) {
        nemoPlayer.seekBy(-ms)
        showSeekIndicator("-${ms / 1000}s")
    }

    fun setSpeed(speed: Float) {
        _playbackSpeed.value = speed
        nemoPlayer.setSpeed(speed)
    }

    fun toggleControls() {
        if (!_isLocked.value) {
            _isControlsVisible.value = !_isControlsVisible.value
        }
    }

    fun toggleLock() {
        _isLocked.value = !_isLocked.value
        if (_isLocked.value) {
            _isControlsVisible.value = false
        }
    }

    fun showBrightnessIndicator(percent: Int) {
        _brightnessPercent.value = percent
        viewModelScope.launch {
            delay(1500)
            _brightnessPercent.value = -1
        }
    }

    fun showVolumeIndicator(percent: Int) {
        _volumePercent.value = percent
        viewModelScope.launch {
            delay(1500)
            _volumePercent.value = -1
        }
    }

    private fun showSeekIndicator(text: String) {
        _seekIndicator.value = text
        viewModelScope.launch {
            delay(800)
            _seekIndicator.value = null
        }
    }

    fun savePosition() {
        if (videoId > 0) {
            viewModelScope.launch {
                videoRepository.savePlaybackPosition(videoId, nemoPlayer.getCurrentPosition())
                videoRepository.addToHistory(videoId, nemoPlayer.getCurrentPosition())
            }
        }
    }

    override fun onCleared() {
        savePosition()
        nemoPlayer.release()
        super.onCleared()
    }
}
