package com.sintoniagt.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sintoniagt.app.data.model.Emisora
import com.sintoniagt.app.radio.PlaybackUiState
import com.sintoniagt.app.ui.components.BotonFavorito
import com.sintoniagt.app.ui.components.LogoEmisora
import com.sintoniagt.app.ui.theme.colorEnVivo

/**
 * Pantalla del reproductor: logo, nombre, corazón, estado y un único botón
 * grande de play/pausa. Al entrar ya está sonando la emisora elegida.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReproductorScreen(
    emisora: Emisora,
    esFavorita: Boolean,
    estado: PlaybackUiState,
    onToggleFavorito: () -> Unit,
    onPlayPause: () -> Unit,
    onReintentar: () -> Unit,
    onVolver: () -> Unit
) {
    val esLaActual = estado.emisoraId == emisora.uuid
    val sonando = esLaActual && estado.isPlaying
    val cargando = esLaActual && estado.isBuffering
    val elError = if (esLaActual) estado.error else null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Reproduciendo") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    BotonFavorito(
                        esFavorita = esFavorita,
                        onClick = onToggleFavorito,
                        tamanoIcono = 28.dp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LogoEmisora(
                emisora = emisora,
                modifier = Modifier.size(200.dp),
                estiloIniciales = MaterialTheme.typography.displayMedium
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = emisora.nombre,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (emisora.detalle.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = emisora.detalle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(24.dp))

            when {
                elError != null -> ErrorReproduccion(mensaje = elError, onReintentar = onReintentar)

                cargando -> {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Cargando…",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                sonando -> EstadoEnVivo()

                else -> Text(
                    text = "En pausa",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(28.dp))

            FilledIconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(88.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = if (sonando) IconoPausa else Icons.Filled.PlayArrow,
                    contentDescription = if (sonando) "Pausar" else "Reproducir",
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

/** Ícono de pausa (dos barras); no viene en material-icons-core. */
private val IconoPausa: ImageVector by lazy {
    ImageVector.Builder(
        name = "Pausa",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(-4f)
            close()
            moveTo(14f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(-4f)
            close()
        }
    }.build()
}

@Composable
private fun EstadoEnVivo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(colorEnVivo())
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "EN VIVO",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colorEnVivo()
        )
    }
}

@Composable
private fun ErrorReproduccion(mensaje: String, onReintentar: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        FilledTonalButton(onClick = onReintentar) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Reintentar")
        }
    }
}
