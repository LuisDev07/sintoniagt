package com.sintoniagt.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sintoniagt.app.data.model.Actualizacion
import com.sintoniagt.app.data.model.Emisora
import com.sintoniagt.app.radio.PlaybackUiState
import com.sintoniagt.app.ui.components.AvisoActualizacion
import com.sintoniagt.app.ui.components.EmisoraCard
import com.sintoniagt.app.ui.theme.colorFavorito
import java.text.Normalizer

private val REGEX_ACENTOS = Regex("\\p{M}+")

/**
 * Pantalla principal: barra de búsqueda, favoritas primero (con su corazón) y
 * luego el resto de emisoras de Guatemala.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmisorasScreen(
    catalogo: List<Emisora>,
    favoritos: Set<String>,
    cargando: Boolean,
    errorCarga: String?,
    estadoReproduccion: PlaybackUiState,
    actualizacion: Actualizacion?,
    onReintentarCarga: () -> Unit,
    onEmisoraClick: (Emisora) -> Unit,
    onToggleFavorito: (String) -> Unit,
    onDescargarActualizacion: () -> Unit
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    var avisoActualizacionCerrado by rememberSaveable { mutableStateOf(false) }

    val (favoritas, resto) = remember(catalogo, favoritos, consulta) {
        filtrarYOrdenar(catalogo, favoritos, consulta)
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val hayLista = favoritas.isNotEmpty() || resto.isNotEmpty()
    // El botón aparece cuando el usuario ya bajó lo suficiente como para haber
    // perdido de vista el inicio de la lista (más de ~4 tarjetas de scroll).
    val mostrarBotonSubir by remember(listState, hayLista) {
        derivedStateOf {
            hayLista && (
                listState.firstVisibleItemIndex > 2 ||
                    (listState.firstVisibleItemIndex > 0 && listState.firstVisibleItemScrollOffset > 400) ||
                    listState.firstVisibleItemScrollOffset > 400
                )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Sintonía GT", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = mostrarBotonSubir,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                SmallFloatingActionButton(
                    onClick = {
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Subir al inicio"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (actualizacion != null && !avisoActualizacionCerrado) {
                AvisoActualizacion(
                    actualizacion = actualizacion,
                    onDescargar = onDescargarActualizacion,
                    onCerrar = { avisoActualizacionCerrado = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp)
                )
            }

            OutlinedTextField(
                value = consulta,
                onValueChange = { consulta = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar emisora o género") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (consulta.isNotEmpty()) {
                        IconButton(onClick = { consulta = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    focusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    focusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    cargando && catalogo.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    errorCarga != null && catalogo.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = errorCarga,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.size(12.dp))
                            Button(onClick = onReintentarCarga) {
                                Text("Reintentar")
                            }
                        }
                    }

                    favoritas.isEmpty() && resto.isEmpty() -> {
                        Text(
                            text = if (consulta.isBlank()) {
                                "No hay emisoras disponibles por ahora."
                            } else {
                                "No se encontró ninguna emisora para \"$consulta\"."
                            },
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    else -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (favoritas.isNotEmpty()) {
                                item(key = "encabezado_favoritas") {
                                    EncabezadoSeccion(texto = "Favoritas", conCorazon = true)
                                }
                                items(favoritas, key = { it.uuid }) { emisora ->
                                    EmisoraItem(
                                        emisora = emisora,
                                        favoritos = favoritos,
                                        estado = estadoReproduccion,
                                        onClick = onEmisoraClick,
                                        onToggleFavorito = onToggleFavorito
                                    )
                                }
                            }

                            if (resto.isNotEmpty()) {
                                if (favoritas.isNotEmpty()) {
                                    item(key = "encabezado_todas") {
                                        EncabezadoSeccion(texto = "Todas las emisoras")
                                    }
                                }
                                items(resto, key = { it.uuid }) { emisora ->
                                    EmisoraItem(
                                        emisora = emisora,
                                        favoritos = favoritos,
                                        estado = estadoReproduccion,
                                        onClick = onEmisoraClick,
                                        onToggleFavorito = onToggleFavorito
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmisoraItem(
    emisora: Emisora,
    favoritos: Set<String>,
    estado: PlaybackUiState,
    onClick: (Emisora) -> Unit,
    onToggleFavorito: (String) -> Unit
) {
    val esLaActual = estado.emisoraId == emisora.uuid
    EmisoraCard(
        emisora = emisora,
        esFavorita = emisora.uuid in favoritos,
        esLaActual = esLaActual,
        estaSonando = esLaActual && estado.isPlaying,
        estaCargando = esLaActual && estado.isBuffering,
        onClick = { onClick(emisora) },
        onToggleFavorito = { onToggleFavorito(emisora.uuid) }
    )
}

@Composable
private fun EncabezadoSeccion(texto: String, conCorazon: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (conCorazon) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = colorFavorito(),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = texto,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

private fun normalizar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replace(REGEX_ACENTOS, "")
        .lowercase()

/**
 * Filtra por nombre, departamento o género (sin distinguir acentos ni
 * mayúsculas) y separa las favoritas, que siempre van primero.
 */
private fun filtrarYOrdenar(
    emisoras: List<Emisora>,
    favoritos: Set<String>,
    consulta: String
): Pair<List<Emisora>, List<Emisora>> {
    val q = normalizar(consulta.trim())
    val filtradas = if (q.isEmpty()) {
        emisoras
    } else {
        emisoras.filter { emisora ->
            normalizar(emisora.nombre).contains(q) ||
                normalizar(emisora.departamento).contains(q) ||
                emisora.tags.any { normalizar(it).contains(q) }
        }
    }
    val (favs, resto) = filtradas.partition { it.uuid in favoritos }
    return favs.sortedByDescending { it.votos } to resto.sortedByDescending { it.votos }
}
