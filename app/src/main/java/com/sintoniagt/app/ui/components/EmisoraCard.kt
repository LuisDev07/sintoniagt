package com.sintoniagt.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sintoniagt.app.data.model.Emisora
import com.sintoniagt.app.ui.theme.colorEnVivo

/**
 * Tarjeta de una emisora en la lista. Si es la que está sonando, se resalta con
 * el color primario del tema y muestra "En vivo"; si está cargando, un spinner.
 */
@Composable
fun EmisoraCard(
    emisora: Emisora,
    esFavorita: Boolean,
    esLaActual: Boolean,
    estaSonando: Boolean,
    estaCargando: Boolean,
    onClick: () -> Unit,
    onToggleFavorito: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    val colorContenedor = if (esLaActual) colores.primaryContainer else colores.surface
    val colorTexto = if (esLaActual) colores.onPrimaryContainer else colores.onSurface
    val colorSecundario =
        if (esLaActual) colores.onPrimaryContainer.copy(alpha = 0.75f) else colores.onSurfaceVariant

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorContenedor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LogoEmisora(emisora = emisora, modifier = Modifier.size(56.dp))

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = emisora.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorTexto,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (emisora.detalle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = emisora.detalle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorSecundario,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (esLaActual && (estaSonando || estaCargando)) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (estaCargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 2.dp,
                                color = colores.primary
                            )
                        } else {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(colorEnVivo())
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (estaCargando) "Cargando…" else "En vivo",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (estaCargando) colores.primary else colorEnVivo()
                        )
                    }
                }
            }

            BotonFavorito(esFavorita = esFavorita, onClick = onToggleFavorito)
        }
    }
}
