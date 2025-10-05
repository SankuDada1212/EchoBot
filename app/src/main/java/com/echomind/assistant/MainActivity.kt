package com.echomind.assistant

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.echomind.assistant.data.database.AppDatabase
import com.echomind.assistant.data.repository.MessageRepository
import com.echomind.assistant.ui.HomeScreen
import com.echomind.assistant.ui.SettingsScreen
import com.echomind.assistant.viewmodel.AssistantViewModel
import com.echomind.assistant.viewmodel.AssistantViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: AssistantViewModel by viewModels {
        AssistantViewModelFactory(
            MessageRepository(
                AppDatabase.getDatabase(this).messageDao()
            )
        )
    }

    // Permission request launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            // Permissions granted, we can proceed
            // No specific method in ViewModel for this yet, but we can start listening if needed
        } else {
            // Handle denied permissions
            val deniedPermissions = permissions.filter { !it.value }.keys
            println("Denied permissions: $deniedPermissions")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check and request permissions
        checkPermissions()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EchoMindApp(
                        viewModel = viewModel,
                        onRequestPermissions = ::requestPermissions
                    )
                }
            }
        }
    }

    private fun checkPermissions() {
        val requiredPermissions = getRequiredPermissions()

        if (!hasAllPermissions(requiredPermissions)) {
            // Request permissions
            requestPermissions()
        }
    }

    private fun requestPermissions() {
        val permissions = getRequiredPermissions()
        permissionLauncher.launch(permissions)
    }

    private fun getRequiredPermissions(): Array<String> {
        return arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE
        )
    }

    private fun hasAllPermissions(permissions: Array<String>): Boolean {
        return permissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun hasAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up resources through ViewModel
        // ViewModel's onCleared will handle service cleanup
    }
}

@Composable
fun EchoMindApp(
    viewModel: AssistantViewModel,
    onRequestPermissions: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToSettings = {
                    navController.navigate("settings")
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}