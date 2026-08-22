package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.app.AlertDialog
import android.content.Context
import android.widget.ScrollView
import android.widget.TextView

import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainScreen
import com.example.ui.WorshipViewModel
import com.example.ui.components.AppSplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.NotificationHelper

import com.example.ui.theme.AppStrings
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.getStringsForLanguage
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        android.util.Log.i("AppStartup", "MainActivity: onCreate started")
        
        super.onCreate(savedInstanceState)
        
        val crashPrefs = getSharedPreferences("CrashPrefs", Context.MODE_PRIVATE)
        val lastCrash = crashPrefs.getString("LAST_CRASH", null)
        if (lastCrash != null) {
            crashPrefs.edit().remove("LAST_CRASH").apply()
            
            val scrollView = ScrollView(this)
            val textView = TextView(this).apply {
                text = lastCrash
                textSize = 10f
                setPadding(32, 32, 32, 32)
            }
            scrollView.addView(textView)
            
            AlertDialog.Builder(this)
                .setTitle("Önceki Çökme Raporu (Lütfen Kopyalayın)")
                .setView(scrollView)
                .setPositiveButton("Tamam", null)
                .show()
        }

        enableEdgeToEdge()
        try {
            NotificationHelper.createNotificationChannels(this)
        } catch (e: Exception) {
            android.util.Log.e("AppStartup", "MainActivity: Failed to create channels", e)
        }

        android.util.Log.i("AppStartup", "MainActivity: About to call setContent")
        try {
            setContent {
            val viewModel: WorshipViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val appStrings = getStringsForLanguage(uiState.userProfile.language)

            CompositionLocalProvider(LocalAppStrings provides appStrings) {
                MyApplicationTheme(
                    selectedTheme = uiState.selectedTheme,
                    fontScale = uiState.fontScale
                ) {
                    val context = LocalContext.current
                var showSplash by remember { mutableStateOf(true) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val locGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (locGranted) {
                        viewModel.fetchCurrentLocation(context)
                    }
                }

                LaunchedEffect(Unit) {
                    val permissionsToRequest = mutableListOf<String>()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    val fineLocationGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val coarseLocationGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    
                    if (!fineLocationGranted && !coarseLocationGranted) {
                        permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
                        permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    } else {
                        viewModel.fetchCurrentLocation(context)
                    }
                    
                    if (permissionsToRequest.isNotEmpty()) {
                        try {
                            permissionLauncher.launch(permissionsToRequest.toTypedArray())
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "splashTransition"
                ) { isSplash ->
                    if (isSplash) {
                        AppSplashScreen(
                            onSplashFinished = { showSplash = false }
                        )
                    } else {
                        MainScreen(viewModel = viewModel)
                    }
                }
                } // End of MyApplicationTheme
            } // End of CompositionLocalProvider
        }
        } catch (e: Exception) {
            android.util.Log.e("AppStartup", "MainActivity: FATAL ERROR IN SETCONTENT", e)
        }
    }
}
