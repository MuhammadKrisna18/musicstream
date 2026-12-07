package com.example.p5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.p5.ui.components.SplashOverlay
import com.example.p5.ui.theme.P5AppTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val appContainer = (application as MusicApplication).container
    val themeRepository = appContainer.themeRepository

    enableEdgeToEdge()
    setContent {
      val currentTheme by themeRepository.currentTheme.collectAsStateWithLifecycle()
      var showSplash by rememberSaveable { mutableStateOf(true) }

      P5AppTheme(themeId = currentTheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
          Box(modifier = Modifier.fillMaxSize()) {
            MainNavigation()
            SplashOverlay(
              visible = showSplash,
              onFinished = { showSplash = false }
            )
          }
        }
      }
    }
  }
}
