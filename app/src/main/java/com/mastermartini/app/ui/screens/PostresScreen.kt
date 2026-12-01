package com.mastermartini.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.mastermartini.app.model.PostreDetalle
import com.mastermartini.app.ui.components.MainScaffold
import com.mastermartini.app.viewmodel.EstadoDetalle
import com.mastermartini.app.viewmodel.EstadoPostres
import com.mastermartini.app.viewmodel.PostresViewModel

/**
 * "Postres del mundo": recetas obtenidas de la API externa TheMealDB.
 * Muestra una grilla con buscador y, al tocar un postre, su receta completa.
 */
@Composable
fun PostresScreen(
    anchoVentana: WindowWidthSizeClass,
    navController: NavController,
    viewModel: PostresViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val ctx = LocalContext.current
    val compacto = anchoVentana == WindowWidthSizeClass.Compact

    MainScaffold(navController, "Postres del mundo", anchoVentana) {
        when (val lista = estado.lista) {
            EstadoPostres.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            is EstadoPostres.Error -> Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.CloudOff, contentDescription = null, modifier = Modifier.size(56.dp))
                Text(lista.mensaje, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
                Button(onClick = viewModel::cargarPostres, modifier = Modifier.padding(top = 16.dp)) {
                    Text("Reintentar")
                }
            }

            is EstadoPostres.Exito -> LazyVerticalGrid(
                columns = GridCells.Fixed(if (compacto) 2 else 4),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    OutlinedTextField(
                        value = estado.busqueda,
                        onValueChange = viewModel::onBusquedaChange,
                        placeholder = { Text("Buscar postres (en inglés)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = if (estado.busqueda.isNotEmpty()) {
                            {
                                IconButton(onClick = { viewModel.onBusquedaChange("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                                }
                            }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                val filtrados = estado.postresFiltrados
                if (filtrados.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("No encontramos postres con ese nombre.", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                items(filtrados, key = { it.id }) { postre ->
                    Card(onClick = { viewModel.abrirDetalle(postre.id) }, modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = postre.imagen,
                            contentDescription = postre.nombre,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                        Text(
                            postre.nombre,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    when (val detalle = estado.detalle) {
        EstadoDetalle.Cerrado -> Unit
        EstadoDetalle.Cargando -> AlertDialog(
            onDismissRequest = viewModel::cerrarDetalle,
            confirmButton = { TextButton(onClick = viewModel::cerrarDetalle) { Text("Cancelar") } },
            text = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        )

        is EstadoDetalle.Error -> AlertDialog(
            onDismissRequest = viewModel::cerrarDetalle,
            title = { Text("Ups") },
            text = { Text(detalle.mensaje) },
            confirmButton = { TextButton(onClick = viewModel::cerrarDetalle) { Text("Cerrar") } }
        )

        is EstadoDetalle.Listo -> DetallePostre(
            postre = detalle.postre,
            onCerrar = viewModel::cerrarDetalle,
            onVerVideo = { url ->
                try {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (e: ActivityNotFoundException) {
                    // No hay app para abrir el enlace.
                }
            }
        )
    }
}

@Composable
private fun DetallePostre(postre: PostreDetalle, onCerrar: () -> Unit, onVerVideo: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(postre.nombre) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = postre.imagen,
                    contentDescription = postre.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.5f)
                )
                Text("Origen: ${postre.origen}", style = MaterialTheme.typography.labelLarge)
                Text("Ingredientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                postre.ingredientes.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                Text("Preparación", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(postre.instrucciones, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } },
        dismissButton = if (postre.urlYoutube != null) {
            { TextButton(onClick = { onVerVideo(postre.urlYoutube) }) { Text("Ver video") } }
        } else null
    )
}
