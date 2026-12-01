package com.mastermartini.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.Rol
import com.mastermartini.app.model.TipoContenido
import com.mastermartini.app.util.ValidadorContenido
import com.mastermartini.app.viewmodel.ContenidoViewModel
import com.mastermartini.app.viewmodel.FormularioContenidoState

/**
 * Diálogos de gestión del catálogo: formulario de agregar/editar (Chef y Administrador)
 * y confirmación de eliminación (solo Administrador). Se muestran según el estado del ViewModel.
 */
@Composable
fun GestionContenidoHost(viewModel: ContenidoViewModel, rol: Rol) {
    val estado by viewModel.uiState.collectAsState()

    estado.formulario?.let { form ->
        FormularioContenidoDialog(form, viewModel, rol)
    }

    estado.porEliminar?.let { contenido ->
        AlertDialog(
            onDismissRequest = viewModel::cancelarEliminar,
            title = { Text("Eliminar contenido") },
            text = { Text("¿Seguro que quieres eliminar \"${contenido.titulo}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmarEliminar(rol) }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = viewModel::cancelarEliminar) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FormularioContenidoDialog(
    form: FormularioContenidoState,
    viewModel: ContenidoViewModel,
    rol: Rol
) {
    AlertDialog(
        onDismissRequest = { if (!form.guardando) viewModel.cerrarFormulario() },
        title = { Text(if (form.esEdicion) "Editar contenido" else "Agregar contenido") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoTexto(
                    valor = form.titulo, onCambio = viewModel::onTituloChange,
                    etiqueta = "Título", iconoInicial = Icons.Filled.Title, error = form.tituloError
                )
                CampoTexto(
                    valor = form.descripcion, onCambio = viewModel::onDescripcionChange,
                    etiqueta = "Descripción", iconoInicial = Icons.Filled.Description,
                    error = form.descripcionError, variasLineas = true
                )
                CampoSeleccion(
                    valor = form.tipo?.etiqueta.orEmpty(),
                    etiqueta = "Tipo", iconoInicial = Icons.Filled.ViewList,
                    opciones = TipoContenido.entries.map { it.etiqueta },
                    onSeleccion = { viewModel.onTipoFormChange(TipoContenido.entries[it]) },
                    error = form.tipoError
                )
                CampoSeleccion(
                    valor = form.categoria?.etiqueta.orEmpty(),
                    etiqueta = "Categoría", iconoInicial = Icons.Filled.Category,
                    opciones = Categoria.entries.map { it.etiqueta },
                    onSeleccion = { viewModel.onCategoriaChange(Categoria.entries[it]) },
                    error = form.categoriaError
                )
                CampoTexto(
                    valor = form.duracion, onCambio = viewModel::onDuracionChange,
                    etiqueta = "Duración", iconoInicial = Icons.Filled.Schedule,
                    error = form.duracionError, ayuda = "Ej: 25 min o 6 clases"
                )
                CampoSeleccion(
                    valor = form.nivel,
                    etiqueta = "Nivel", iconoInicial = Icons.Filled.SignalCellularAlt,
                    opciones = ValidadorContenido.NIVELES,
                    onSeleccion = { viewModel.onNivelChange(ValidadorContenido.NIVELES[it]) },
                    error = form.nivelError
                )
                CampoTexto(
                    valor = form.aprenderas, onCambio = viewModel::onAprenderasChange,
                    etiqueta = "Qué aprenderás", iconoInicial = Icons.Filled.Checklist,
                    ayuda = "Un punto por línea (opcional)", variasLineas = true
                )
                CampoTexto(
                    valor = form.urlVideo, onCambio = viewModel::onUrlVideoChange,
                    etiqueta = "Enlace de YouTube", iconoInicial = Icons.Filled.Link,
                    error = form.urlVideoError, ayuda = "Opcional", imeAction = androidx.compose.ui.text.input.ImeAction.Done
                )
            }
        },
        confirmButton = {
            Button(onClick = { viewModel.guardar(rol) }, enabled = !form.guardando) {
                if (form.guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = viewModel::cerrarFormulario, enabled = !form.guardando) { Text("Cancelar") }
        }
    )
}
