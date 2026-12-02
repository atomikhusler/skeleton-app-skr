package com.studio.skeleton

import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.studio.skeleton.core.navigation.AppNavHost
import com.studio.skeleton.core.ui.components.AppScaffold
import com.studio.skeleton.core.ui.theme.AppTheme
import com.studio.skeleton.core.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(
            ColorDrawable(ContextCompat.getColor(this, R.color.splash_background)),
        )
        enableEdgeToEdge()
        setContent {
            AppTheme {
                SkeletonApp()
            }
        }
    }
}

@Composable
private fun SkeletonApp() {
    AppScaffold { innerPadding ->
        AppNavHost(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun SkeletonAppLightPreview() {
    AppTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        SkeletonApp()
    }
}

@Preview(showBackground = true, name = "Pure AMOLED Dark")
@Composable
private fun SkeletonAppAmoledPreview() {
    AppTheme(themeMode = ThemeMode.AMOLED_DARK, useDynamicColor = false) {
        SkeletonApp()
    }
}
