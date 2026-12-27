package com.sintoniagt.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sintoniagt.app.data.model.Emisora

/**
 * Logo de la emisora con Coil. Si no hay URL, la imagen sigue cargando o falla,
 * muestra las iniciales del nombre sobre el color primario del tema.
 */
@Composable
fun LogoEmisora(
    emisora: Emisora,
    modifier: Modifier = Modifier,
    estiloIniciales: TextStyle = MaterialTheme.typography.titleLarge
) {
    val forma = RoundedCornerShape(16.dp)
    var cargada by remember(emisora.logoUrl) { mutableStateOf(false) }
    var fallo by remember(emisora.logoUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(forma)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (emisora.logoUrl.isNotBlank() && !fallo) {
            AsyncImage(
                model = emisora.logoUrl,
                contentDescription = "Logo de ${emisora.nombre}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onSuccess = { cargada = true },
                onError = { fallo = true }
            )
        }
        if (!cargada) {
            Iniciales(emisora, estiloIniciales)
        }
    }
}

@Composable
private fun Iniciales(emisora: Emisora, estilo: TextStyle) {
    Text(
        text = emisora.iniciales,
        style = estilo,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer
    )
}
