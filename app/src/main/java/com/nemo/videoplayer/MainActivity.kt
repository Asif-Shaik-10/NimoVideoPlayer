package com.nemo.videoplayer

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.nemo.videoplayer.ui.NemoVideoPlayerApp
import com.nemo.videoplayer.ui.navigation.Routes
import com.nemo.videoplayer.ui.theme.NemoTheme
import com.nemo.videoplayer.util.PermissionUtil
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity — single-activity architecture.
 * Hosts the entire Compose navigation graph.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // Permissions granted
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        permissionLauncher.launch(PermissionUtil.getRequiredPermissions().toTypedArray())

        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            
            NemoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NemoVideoPlayerApp(
                        navController = navController,
                        incomingIntent = intent
                    )
                }
            }
        }
    }
}
