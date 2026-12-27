package com.sintoniagt.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sintoniagt.app.ui.theme.colorFavorito
import com.sintoniagt.app.ui.theme.colorFavoritoInactivo

@Composable
fun BotonFavorito(
    esFavorita: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tamanoIcono: Dp = 26.dp
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = if (esFavorita) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = if (esFavorita) "Quitar de favoritas" else "Añadir a favoritas",
            tint = if (esFavorita) colorFavorito() else colorFavoritoInactivo(),
            modifier = Modifier.size(tamanoIcono)
        )
    }
}
