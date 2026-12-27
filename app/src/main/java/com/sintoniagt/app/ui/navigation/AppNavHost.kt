package com.sintoniagt.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sintoniagt.app.data.remote.ConfiguracionGitHub
import com.sintoniagt.app.radio.PlaybackConnection
import com.sintoniagt.app.ui.screens.EmisorasScreen
import com.sintoniagt.app.ui.screens.ReproductorScreen
import com.sintoniagt.app.viewmodel.RadioViewModel

private object Rutas {
    const val LISTA = "lista"
    const val REPRODUCTOR = "reproductor/{id}"
    fun reproductor(id: String) = "reproductor/$id"
}

@Composable
fun AppNavHost(
    viewModel: RadioViewModel,
    playback: PlaybackConnection
) {
    val navController = rememberNavController()
    val uriHandler = LocalUriHandler.current

    val catalogo by viewModel.catalogo.collectAsStateWithLifecycle()
    val favoritos by viewModel.favoritos.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val errorCarga by viewModel.errorCarga.collectAsStateWithLifecycle()
    val estadoReproduccion by playback.estado.collectAsStateWithLifecycle()
    val actualizacion by viewModel.actualizacion.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = Rutas.LISTA) {
        composable(Rutas.LISTA) {
            EmisorasScreen(
                catalogo = catalogo,
                favoritos = favoritos,
                cargando = cargando,
                errorCarga = errorCarga,
                estadoReproduccion = estadoReproduccion,
                actualizacion = actualizacion,
                onReintentarCarga = viewModel::cargarEmisoras,
                onToggleFavorito = viewModel::alternarFavorito,
                // URL fija y HTTPS de GitHub Releases; se abre el navegador para
                // que el usuario descargue e instale el APK manualmente.
                onDescargarActualizacion = {
                    try {
                        uriHandler.openUri(ConfiguracionGitHub.URL_ULTIMA_RELEASE)
                    } catch (_: Exception) {
                        // Si no hay navegador disponible, el aviso simplemente no hace nada.
                    }
                },
                onEmisoraClick = { emisora ->
                    playback.reproducir(emisora)
                    navController.navigate(Rutas.reproductor(emisora.uuid))
                }
            )
        }

        composable(
            route = Rutas.REPRODUCTOR,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entrada ->
            val id = entrada.arguments?.getString("id").orEmpty()
            val emisora = catalogo.firstOrNull { it.uuid == id }

            if (emisora == null) {
                // Si la emisora ya no está en el catálogo, volvemos a la lista.
                LaunchedEffect(id, cargando) {
                    if (!cargando) navController.popBackStack()
                }
            } else {
                ReproductorScreen(
                    emisora = emisora,
                    esFavorita = emisora.uuid in favoritos,
                    estado = estadoReproduccion,
                    onToggleFavorito = { viewModel.alternarFavorito(emisora.uuid) },
                    onPlayPause = {
                        if (estadoReproduccion.emisoraId == emisora.uuid) {
                            playback.alternarPlayPause()
                        } else {
                            playback.reproducir(emisora)
                        }
                    },
                    onReintentar = playback::reintentar,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}
