package com.sintoniagt.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = PrimarioClaro,
    onPrimary = SobrePrimarioClaro,
    primaryContainer = PrimarioContenedorClaro,
    onPrimaryContainer = SobrePrimarioContenedorClaro,
    secondary = SecundarioClaro,
    onSecondary = SobreSecundarioClaro,
    secondaryContainer = SecundarioContenedorClaro,
    onSecondaryContainer = SobreSecundarioContenedorClaro,
    tertiary = TerciarioClaro,
    onTertiary = SobreTerciarioClaro,
    tertiaryContainer = TerciarioContenedorClaro,
    onTertiaryContainer = SobreTerciarioContenedorClaro,
    background = FondoClaro,
    onBackground = SobreFondoClaro,
    surface = SuperficieClaro,
    onSurface = SobreSuperficieClaro,
    surfaceVariant = SuperficieVarianteClaro,
    onSurfaceVariant = SobreSuperficieVarianteClaro,
    outline = ContornoClaro,
    error = ErrorClaro,
    onError = Color.White
)

private val EsquemaOscuro = darkColorScheme(
    primary = PrimarioOscuro,
    onPrimary = SobrePrimarioOscuro,
    primaryContainer = PrimarioContenedorOscuro,
    onPrimaryContainer = SobrePrimarioContenedorOscuro,
    secondary = SecundarioOscuro,
    onSecondary = SobreSecundarioOscuro,
    secondaryContainer = SecundarioContenedorOscuro,
    onSecondaryContainer = SobreSecundarioContenedorOscuro,
    tertiary = TerciarioOscuro,
    onTertiary = SobreTerciarioOscuro,
    tertiaryContainer = TerciarioContenedorOscuro,
    onTertiaryContainer = SobreTerciarioContenedorOscuro,
    background = FondoOscuro,
    onBackground = SobreFondoOscuro,
    surface = SuperficieOscuro,
    onSurface = SobreSuperficieOscuro,
    surfaceVariant = SuperficieVarianteOscuro,
    onSurfaceVariant = SobreSuperficieVarianteOscuro,
    outline = ContornoOscuro,
    error = ErrorOscuro,
    onError = Color(0xFF3B0000)
)

/**
 * Tema de Sintonía GT: paleta fija (sin color dinámico) y modo claro/oscuro
 * según la configuración del sistema.
 */
@Composable
fun SintoniaGTTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}

@Composable
fun colorFavorito(): Color = if (isSystemInDarkTheme()) FavoritoOscuro else FavoritoClaro

@Composable
fun colorFavoritoInactivo(): Color = if (isSystemInDarkTheme()) FavoritoInactivoOscuro else FavoritoInactivoClaro

@Composable
fun colorEnVivo(): Color = if (isSystemInDarkTheme()) EnVivoOscuro else EnVivoClaro
