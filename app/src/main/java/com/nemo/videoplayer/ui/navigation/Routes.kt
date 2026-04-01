package com.nemo.videoplayer.ui.navigation

import java.net.URLEncoder

/**
 * Navigation route constants for the app.
 */
object Routes {
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val HOME = "home"
    const val VIDEOS = "videos"
    const val FOLDERS = "folders"
    const val SETTINGS = "settings"
    const val PLAYER = "player?videoPath={videoPath}&videoId={videoId}"
    const val FOLDER_VIDEOS = "folder_videos?folderPath={folderPath}&folderName={folderName}"
    const val SEARCH = "search"
    const val PREMIUM = "premium"

    fun player(videoPath: String, videoId: Long = 0): String {
        val encodedPath = URLEncoder.encode(videoPath, "UTF-8")
        return "player?videoPath=$encodedPath&videoId=$videoId"
    }

    fun folderVideos(folderPath: String, folderName: String): String {
        val encodedPath = URLEncoder.encode(folderPath, "UTF-8")
        val encodedName = URLEncoder.encode(folderName, "UTF-8")
        return "folder_videos?folderPath=$encodedPath&folderName=$encodedName"
    }
}
