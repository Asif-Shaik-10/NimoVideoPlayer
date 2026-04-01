package com.nemo.videoplayer.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wrapper around ExoPlayer providing a clean API for video playback.
 * Supports multi-format playback, speed control, audio track selection,
 * and resume from last position.
 */
@OptIn(UnstableApi::class)
@Singleton
class NemoPlayer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var _player: ExoPlayer? = null
    val player: ExoPlayer
        get() {
            if (_player == null) {
                _player = createPlayer()
            }
            return _player!!
        }

    private var trackSelector: DefaultTrackSelector? = null

    private fun createPlayer(): ExoPlayer {
        trackSelector = DefaultTrackSelector(context).apply {
            setParameters(
                buildUponParameters()
                    .setMaxVideoSizeSd()
                    .setPreferredAudioLanguage("en")
            )
        }

        return ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector!!)
            .setHandleAudioBecomingNoisy(true)
            .build().apply {
                // Configure audio focus
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                        .setUsage(C.USAGE_MEDIA)
                        .build(),
                    true // handleAudioFocus
                )
            }
    }

    /**
     * Prepares and plays a video from a file path or URI string.
     */
    fun playVideo(path: String, startPosition: Long = 0) {
        val uri = if (path.startsWith("content://") || path.startsWith("file://")) {
            Uri.parse(path)
        } else {
            Uri.parse("file://$path")
        }
        
        val mediaItem = MediaItem.fromUri(uri)
        player.apply {
            setMediaItem(mediaItem)
            prepare()
            if (startPosition > 0) {
                seekTo(startPosition)
            }
            playWhenReady = true
        }
    }

    /**
     * Plays a video from a URL (streaming).
     */
    fun playUrl(url: String, startPosition: Long = 0) {
        val mediaItem = MediaItem.Builder()
            .setUri(url)
            .build()
        player.apply {
            setMediaItem(mediaItem)
            prepare()
            if (startPosition > 0) {
                seekTo(startPosition)
            }
            playWhenReady = true
        }
    }

    /**
     * Sets playback speed (0.25x to 2.0x).
     */
    fun setSpeed(speed: Float) {
        player.playbackParameters = PlaybackParameters(speed.coerceIn(0.25f, 2.0f))
    }

    /**
     * Gets available audio tracks.
     */
    fun getAudioTracks(): List<AudioTrackInfo> {
        val tracks = mutableListOf<AudioTrackInfo>()
        val trackGroups = player.currentTracks.groups

        for (groupIndex in trackGroups.indices) {
            val group = trackGroups[groupIndex]
            if (group.type == C.TRACK_TYPE_AUDIO) {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    tracks.add(
                        AudioTrackInfo(
                            index = trackIndex,
                            groupIndex = groupIndex,
                            language = format.language ?: "Unknown",
                            label = format.label ?: "Track ${trackIndex + 1}",
                            isSelected = group.isTrackSelected(trackIndex)
                        )
                    )
                }
            }
        }
        return tracks
    }

    /**
     * Selects a specific audio track by group and track index.
     */
    fun selectAudioTrack(groupIndex: Int, trackIndex: Int) {
        val trackGroups = player.currentTracks.groups
        if (groupIndex < trackGroups.size) {
            val group = trackGroups[groupIndex]
            trackSelector?.setParameters(
                trackSelector!!.buildUponParameters()
                    .addOverride(
                        TrackSelectionOverride(
                            group.mediaTrackGroup,
                            listOf(trackIndex)
                        )
                    )
            )
        }
    }

    /**
     * Seeks forward or backward by the specified milliseconds.
     */
    fun seekBy(deltaMs: Long) {
        val newPosition = (player.currentPosition + deltaMs).coerceIn(0, player.duration)
        player.seekTo(newPosition)
    }

    /**
     * Gets current playback position.
     */
    fun getCurrentPosition(): Long = player.currentPosition

    /**
     * Gets total duration.
     */
    fun getDuration(): Long = player.duration

    /**
     * Toggles play/pause.
     */
    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    /**
     * Releases the player (call on destroy).
     */
    fun release() {
        _player?.release()
        _player = null
        trackSelector = null
    }
}

data class AudioTrackInfo(
    val index: Int,
    val groupIndex: Int,
    val language: String,
    val label: String,
    val isSelected: Boolean
)
