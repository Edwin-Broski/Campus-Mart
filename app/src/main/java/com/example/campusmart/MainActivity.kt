package com.example.campusmart

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.campusmart.data.SupabaseModule
import com.example.campusmart.ui.navigation.CampusMartNavHost
import com.example.campusmart.ui.theme.CampusMartTheme
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.annotations.SupabaseInternal

class MainActivity : ComponentActivity() {
    @OptIn(SupabaseInternal::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install the splash screen before calling super.onCreate()
        installSplashScreen()

        super.onCreate(savedInstanceState)
        
        // Handle deep link when app is first opened
        SupabaseModule.client.handleDeeplinks(intent)

        enableEdgeToEdge()
        setContent {
            // Removed the top-level Scaffold here because it's handled in the NavHost
            CampusMartTheme(darkTheme = false) {
                CampusMartNavHost()
            }
        }
    }

    @OptIn(SupabaseInternal::class)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Handle deep link when app is already running
        SupabaseModule.client.handleDeeplinks(intent)
    }
}
