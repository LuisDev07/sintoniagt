package com.sintoniagt.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sintoniagt.app.radio.PlaybackConnection
import com.sintoniagt.app.ui.navigation.AppNavHost
import com.sintoniagt.app.ui.theme.SintoniaGTTheme
import com.sintoniagt.app.viewmodel.RadioViewModel

class MainActivity : ComponentActivity() {

    private lateinit var playback: PlaybackConnection

    private val permisoNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Si se rechaza, la radio igual suena; solo no se muestra la notificación */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        playback = PlaybackConnection(applicationContext).also { it.conectar() }
        solicitarPermisoNotificaciones()

        setContent {
            SintoniaGTTheme {
                val radioViewModel: RadioViewModel = viewModel(
                    factory = RadioViewModel.factory(application)
                )
                AppNavHost(viewModel = radioViewModel, playback = playback)
            }
        }
    }

    override fun onDestroy() {
        playback.liberar()
        super.onDestroy()
    }

    private fun solicitarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
