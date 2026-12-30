
package com.miemprendimiento.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.OrigenCliente
import com.miemprendimiento.app.utils.ContactosManager
import com.miemprendimiento.app.viewmodel.ClienteViewModel
import com.miemprendimiento.app.viewmodel.FiltroCliente

import kotlinx.coroutines.launch

// =====================================================
// COLORES
// =====================================================

private val FondoClientes = Color(0xFFF8F6F0)
private val VerdeClientes = Color(0xFF344E41)
private val VerdeClaroClientes = Color(0xFFE5EBDD)
private val GrisClientes = Color(0xFF78716C)
private val RojoClientes = Color(0xFFB91C1C)
private val DoradoClientes = Color(0xFFD97706)
private val VerdeWhatsApp = Color(0xFF16A34A)

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@Composable
fun ClientesScreen(

    onVolver: () -> Unit = {},

    onNuevoCliente: () -> Unit = {},

    onEditarCliente: (Cliente) -> Unit = {},

    onVerCliente: (Long) -> Unit = {},

    onImportarContactos: () -> Unit = {},

    clienteViewModel: ClienteViewModel = viewModel()

) {

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // =================================================
    // ESTADOS
    // =================================================

    val clientes by clienteViewModel.clientes
        .collectAsStateWithLifecycle()

    val busqueda by clienteViewModel.busqueda
        .collectAsStateWithLifecycle()

    val filtro by clienteViewModel.filtro
        .collectAsStateWithLifecycle()

    val totalClientes by clienteViewModel.totalClientes
        .collectAsStateWithLifecycle()

    val totalFavoritos by clienteViewModel.totalFavoritos
        .collectAsStateWithLifecycle()

    val totalImportados by clienteViewModel.totalImportados
        .collectAsStateWithLifecycle()

    val clientesNuevosMes by clienteViewModel.clientesNuevosMes
        .collectAsStateWithLifecycle()

    val guardando by clienteViewModel.guardando
        .collectAsStateWithLifecycle()

    val error by clienteViewModel.error
        .collectAsStateWithLifecycle()

    val mensaje by clienteViewModel.mensaje
        .collectAsStateWithLifecycle()

    var clienteEliminar by remember {
        mutableStateOf<Cliente?>(null)
    }

    var clienteRecuperar by remember {
        mutableStateOf<Cliente?>(null)
    }

    var clienteWhatsApp by remember {
        mutableStateOf<Cliente?>(null)
    }

    // =================================================
    // MENSAJES
    // =================================================

    LaunchedEffect(Unit) {

        clienteViewModel.actualizarRangos()
    }

    LaunchedEffect(error) {

        error?.let {

            snackbarHostState.showSnackbar(it)

            clienteViewModel.limpiarError()
        }
    }

    LaunchedEffect(mensaje) {

        mensaje?.let {

            snackbarHostState.showSnackbar(it)

            clienteViewModel.limpiarMensaje()
        }
    }

    // =================================================
    // CONTENIDO
    // =================================================

    Scaffold(

        containerColor = FondoClientes,

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {

            SnackbarHost(snackbarHostState)
        }

    ) { padding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(16.dp),

            verticalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            // =========================================
            // ENCABEZADO
            // =========================================

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment = Alignment.CenterVertically

                ) {

                    TextButton(
                        onClick = onVolver
                    ) {

                        Text(
                            text = "‹",
                            fontSize = 28.sp,
                            color = VerdeClientes
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = "Clientes",

                            fontSize = 28.sp,

                            fontWeight = FontWeight.Bold,

                            color = VerdeClientes
                        )

                        Text(

                            text = "Administrá tu cartera de clientes",

                            fontSize = 13.sp,

                            color = GrisClientes
                        )
                    }

                    Text(
                        text = "👥",
                        fontSize = 28.sp
                    )
                }
            }

            // =========================================
            // ESTADÍSTICAS
            // =========================================

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    TarjetaEstadisticaCliente(

                        titulo = "Total de clientes",

                        valor = totalClientes.toString(),

                        icono = "👥",

                        modifier = Modifier.weight(1f)
                    )

                    TarjetaEstadisticaCliente(

                        titulo = "Nuevos del mes",

                        valor = clientesNuevosMes.toString(),

                        icono = "📅",

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    TarjetaEstadisticaCliente(

                        titulo = "Favoritos",

                        valor = totalFavoritos.toString(),

                        icono = "⭐",

                        modifier = Modifier.weight(1f)
                    )

                    TarjetaEstadisticaCliente(

                        titulo = "Importados",

                        valor = totalImportados.toString(),

                        icono = "📱",

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // =========================================
            // NUEVO CLIENTE
            // =========================================

            item {

                Button(

                    onClick = onNuevoCliente,

                    enabled = !guardando,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(

                        containerColor = VerdeClientes,

                        contentColor = Color.White
                    )

                ) {

                    Text(

                        text = "+  Nuevo cliente",

                        fontSize = 15.sp,

                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // =========================================
            // IMPORTAR CONTACTOS
            // =========================================

            item {

                Button(

                    onClick = onImportarContactos,

                    enabled = !guardando,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(

                        containerColor = VerdeClaroClientes,

                        contentColor = VerdeClientes
                    )

                ) {

                    Text(

                        text = "📱  Importar contactos",

                        fontSize = 15.sp,

                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // =========================================
            // BUSCADOR
            // =========================================

            item {

                OutlinedTextField(

                    value = busqueda,

                    onValueChange =
                        clienteViewModel::cambiarBusqueda,

                    modifier = Modifier.fillMaxWidth(),

                    placeholder = {

                        Text("Buscar nombre o teléfono...")
                    },

                    leadingIcon = {

                        Text("🔍")
                    },

                    trailingIcon = {

                        if (busqueda.isNotBlank()) {

                            TextButton(

                                onClick = {

                                    clienteViewModel
                                        .cambiarBusqueda("")
                                }

                            ) {

                                Text("✕")
                            }
                        }
                    },

                    singleLine = true,

                    shape = RoundedCornerShape(14.dp),

                    colors = OutlinedTextFieldDefaults.colors(

                        focusedBorderColor = VerdeClientes,

                        unfocusedBorderColor =
                            VerdeClaroClientes,

                        focusedContainerColor = Color.White,

                        unfocusedContainerColor = Color.White,

                        focusedTextColor = VerdeClientes,

                        unfocusedTextColor = VerdeClientes,

                        cursorColor = VerdeClientes,

                        focusedPlaceholderColor = GrisClientes,

                        unfocusedPlaceholderColor = GrisClientes
                    )
                )
            }

            // =========================================
            // FILTROS
            // =========================================

            item {

                FiltrosClientes(

                    filtroActual = filtro,

                    onFiltroSeleccionado =
                        clienteViewModel::cambiarFiltro
                )
            }

            // =========================================
            // CANTIDAD DE RESULTADOS
            // =========================================

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween

                ) {

                    Text(

                        text = if (
                            filtro == FiltroCliente.ELIMINADOS
                        ) {

                            "Clientes eliminados"

                        } else {

                            "Listado de clientes"
                        },

                        fontSize = 18.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeClientes
                    )

                    Text(

                        text = "${clientes.size} resultados",

                        fontSize = 12.sp,

                        color = GrisClientes
                    )
                }
            }

            // =========================================
            // ESTADO VACÍO
            // =========================================

            if (clientes.isEmpty()) {

                item {

                    EstadoVacioClientes(

                        busqueda = busqueda,

                        filtro = filtro,

                        onNuevoCliente = onNuevoCliente,

                        onImportarContactos =
                            onImportarContactos,

                        onLimpiarFiltros = {

                            clienteViewModel.limpiarFiltros()
                        }
                    )
                }
            }

            // =========================================
            // LISTADO
            // =========================================

            items(

                items = clientes,

                key = { it.id }

            ) { cliente ->

                TarjetaCliente(

                    cliente = cliente,

                    habilitado = !guardando,

                    onVer = {

                        onVerCliente(cliente.id)
                    },

                    onEditar = {

                        onEditarCliente(cliente)
                    },

                    onEliminar = {

                        clienteEliminar = cliente
                    },

                    onRecuperar = {

                        clienteRecuperar = cliente
                    },

                    onFavorito = {

                        clienteViewModel.cambiarFavorito(

                            id = cliente.id,

                            favorito = !cliente.favorito
                        )
                    },

                    onLlamar = {

                        val telefono = cliente.telefono
                            .ifBlank {
                                cliente.telefonoSecundario
                            }

                        val abierto = ContactosManager.llamar(

                            context,

                            telefono
                        )

                        if (!abierto) {

                            scope.launch {

                                snackbarHostState.showSnackbar(

                                    "No se pudo abrir el marcador."
                                )
                            }
                        }
                    },

                    onWhatsApp = {

                        clienteWhatsApp = cliente
                    }
                )
            }

            item {

                Spacer(Modifier.height(12.dp))
            }
        }

        if (guardando) {

            LinearProgressIndicator(

                modifier = Modifier.fillMaxWidth(),

                color = VerdeClientes,

                trackColor = VerdeClaroClientes
            )
        }
    }

    // =================================================
    // CONFIRMAR ELIMINACIÓN
    // =================================================

    clienteEliminar?.let { cliente ->

        AlertDialog(

            onDismissRequest = {

                if (!guardando) {
                    clienteEliminar = null
                }
            },

            containerColor = Color.White,

            title = {

                Text(
                    "Eliminar cliente",
                    color = VerdeClientes
                )
            },

            text = {

                Text(

                    text = "¿Querés eliminar a " +
                            "${nombreCompletoCliente(cliente)}?\n\n" +
                            "Su historial de ventas se conservará.",

                    color = GrisClientes
                )
            },

            confirmButton = {

                TextButton(

                    enabled = !guardando,

                    onClick = {

                        clienteEliminar = null

                        clienteViewModel.eliminarCliente(
                            cliente.id
                        )
                    }

                ) {

                    Text(
                        "Eliminar",
                        color = RojoClientes
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        clienteEliminar = null
                    }

                ) {

                    Text(
                        "Cancelar",
                        color = VerdeClientes
                    )
                }
            }
        )
    }

    // =================================================
    // RECUPERAR CLIENTE
    // =================================================

    clienteRecuperar?.let { cliente ->

        AlertDialog(

            onDismissRequest = {

                clienteRecuperar = null
            },

            containerColor = Color.White,

            title = {

                Text(
                    "Recuperar cliente",
                    color = VerdeClientes
                )
            },

            text = {

                Text(

                    text = "¿Querés volver a activar a " +
                            "${nombreCompletoCliente(cliente)}?",

                    color = GrisClientes
                )
            },

            confirmButton = {

                TextButton(

                    enabled = !guardando,

                    onClick = {

                        clienteRecuperar = null

                        clienteViewModel.recuperarCliente(
                            cliente.id
                        )
                    }

                ) {

                    Text(
                        "Recuperar",
                        color = VerdeClientes
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        clienteRecuperar = null
                    }

                ) {

                    Text(
                        "Cancelar",
                        color = GrisClientes
                    )
                }
            }
        )
    }

    // =================================================
    // WHATSAPP
    // =================================================

    clienteWhatsApp?.let { cliente ->

        DialogoWhatsAppCliente(

            cliente = cliente,

            onCerrar = {

                clienteWhatsApp = null
            },

            onAbrirWhatsApp = { telefono, texto ->

                val abierto =
                    ContactosManager.abrirWhatsApp(

                        context = context,

                        telefono = telefono,

                        mensaje = texto
                    )

                if (abierto) {

                    clienteWhatsApp = null

                } else {

                    scope.launch {

                        snackbarHostState.showSnackbar(

                            "No se pudo abrir WhatsApp. " +
                                    "Verificá el número de teléfono."
                        )
                    }
                }
            }
        )
    }
}

// =====================================================
// TARJETA DE ESTADÍSTICAS
// =====================================================

@Composable
private fun TarjetaEstadisticaCliente(

    titulo: String,

    valor: String,

    icono: String,

    modifier: Modifier = Modifier

) {

    Card(

        modifier = modifier,

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier.padding(14.dp),

            verticalArrangement = Arrangement.spacedBy(6.dp)

        ) {

            Text(
                text = icono,
                fontSize = 22.sp
            )

            Text(

                text = valor,

                fontSize = 26.sp,

                fontWeight = FontWeight.Bold,

                color = VerdeClientes
            )

            Text(

                text = titulo,

                fontSize = 12.sp,

                color = GrisClientes
            )
        }
    }
}

// =====================================================
// FILTROS
// =====================================================

@Composable
private fun FiltrosClientes(

    filtroActual: String,

    onFiltroSeleccionado: (String) -> Unit

) {

    val filtros = listOf(

        FiltroCliente.TODOS to "Todos",

        FiltroCliente.FAVORITOS to "Favoritos",

        FiltroCliente.IMPORTADOS to "Importados",

        FiltroCliente.MANUALES to "Manuales",

        FiltroCliente.SIN_COMPRAS to "Sin compras",

        FiltroCliente.ELIMINADOS to "Eliminados"
    )

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),

        horizontalArrangement = Arrangement.spacedBy(8.dp)

    ) {

        filtros.forEach { (valor, nombre) ->

            FilterChip(

                selected = filtroActual == valor,

                onClick = {

                    onFiltroSeleccionado(valor)
                },

                label = {

                    Text(nombre)
                },

                colors = FilterChipDefaults.filterChipColors(

                    containerColor = Color.White,

                    labelColor = VerdeClientes,

                    selectedContainerColor = VerdeClientes,

                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

// =====================================================
// TARJETA DE CLIENTE
// =====================================================

@Composable
private fun TarjetaCliente(

    cliente: Cliente,

    habilitado: Boolean,

    onVer: () -> Unit,

    onEditar: () -> Unit,

    onEliminar: () -> Unit,

    onRecuperar: () -> Unit,

    onFavorito: () -> Unit,

    onLlamar: () -> Unit,

    onWhatsApp: () -> Unit

) {

    val tieneTelefono =

        cliente.telefono.isNotBlank() ||

                cliente.telefonoSecundario.isNotBlank()

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier.padding(14.dp),

            verticalArrangement = Arrangement.spacedBy(10.dp)

        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onVer),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Box(

                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            VerdeClaroClientes,
                            CircleShape
                        ),

                    contentAlignment = Alignment.Center

                ) {

                    Text(

                        text = inicialesCliente(cliente),

                        color = VerdeClientes,

                        fontSize = 18.sp,

                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(3.dp)

                ) {

                    Text(

                        text = nombreCompletoCliente(cliente),

                        fontSize = 16.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeClientes,

                        maxLines = 2,

                        overflow = TextOverflow.Ellipsis
                    )

                    Text(

                        text = cliente.telefono
                            .ifBlank {
                                cliente.telefonoSecundario
                            }
                            .ifBlank {
                                "Sin teléfono"
                            },

                        fontSize = 13.sp,

                        color = GrisClientes
                    )

                    if (cliente.email.isNotBlank()) {

                        Text(

                            text = cliente.email,

                            fontSize = 12.sp,

                            color = GrisClientes,

                            maxLines = 1,

                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(

                        text = when {

                            !cliente.activo ->
                                "Cliente eliminado"

                            cliente.origen ==
                                    OrigenCliente.CONTACTOS ->
                                "Importado desde contactos"

                            else ->
                                "Registro manual"
                        },

                        fontSize = 11.sp,

                        color = if (cliente.activo) {

                            VerdeClientes

                        } else {

                            RojoClientes
                        }
                    )
                }

                if (cliente.activo) {

                    IconButton(

                        enabled = habilitado,

                        onClick = onFavorito

                    ) {

                        Text(

                            text = if (cliente.favorito) {
                                "★"
                            } else {
                                "☆"
                            },

                            fontSize = 28.sp,

                            color = if (cliente.favorito) {
                                DoradoClientes
                            } else {
                                GrisClientes
                            }
                        )
                    }
                }
            }

            HorizontalDivider(
                color = VerdeClaroClientes
            )

            if (cliente.activo) {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(4.dp)

                ) {

                    AccionCliente(

                        icono = "☎",

                        titulo = "Llamar",

                        color = VerdeClientes,

                        habilitado =
                            habilitado && tieneTelefono,

                        onClick = onLlamar,

                        modifier = Modifier.weight(1f)
                    )

                    AccionCliente(

                        icono = "💬",

                        titulo = "WhatsApp",

                        color = VerdeWhatsApp,

                        habilitado =
                            habilitado && tieneTelefono,

                        onClick = onWhatsApp,

                        modifier = Modifier.weight(1f)
                    )

                    AccionCliente(

                        icono = "✎",

                        titulo = "Editar",

                        color = VerdeClientes,

                        habilitado = habilitado,

                        onClick = onEditar,

                        modifier = Modifier.weight(1f)
                    )

                    AccionCliente(

                        icono = "🗑",

                        titulo = "Eliminar",

                        color = RojoClientes,

                        habilitado = habilitado,

                        onClick = onEliminar,

                        modifier = Modifier.weight(1f)
                    )
                }

            } else {

                OutlinedButton(

                    onClick = onRecuperar,

                    enabled = habilitado,

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(

                        text = "Recuperar cliente",

                        color = VerdeClientes
                    )
                }
            }
        }
    }
}

// =====================================================
// ACCIONES DE CLIENTE
// =====================================================

@Composable
private fun AccionCliente(

    icono: String,

    titulo: String,

    color: Color,

    habilitado: Boolean,

    onClick: () -> Unit,

    modifier: Modifier = Modifier

) {

    Column(

        modifier = modifier
            .heightIn(min = 52.dp)
            .clickable(
                enabled = habilitado,
                onClick = onClick
            )
            .padding(vertical = 6.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center

    ) {

        Text(

            text = icono,

            fontSize = 21.sp,

            color = if (habilitado) {

                color

            } else {

                Color.LightGray
            }
        )

        Spacer(Modifier.height(4.dp))

        Text(

            text = titulo,

            fontSize = 10.sp,

            fontWeight = FontWeight.Medium,

            color = if (habilitado) {

                color

            } else {

                GrisClientes
            },

            maxLines = 1
        )
    }
}

// =====================================================
// DIÁLOGO DE WHATSAPP
// =====================================================

@Composable
private fun DialogoWhatsAppCliente(

    cliente: Cliente,

    onCerrar: () -> Unit,

    onAbrirWhatsApp: (String, String) -> Unit

) {

    val nombre = cliente.nombre
        .trim()
        .substringBefore(" ")

    val telefonos = listOf(

        cliente.telefono,

        cliente.telefonoSecundario

    ).filter {

        it.isNotBlank()

    }.distinct()

    var telefonoSeleccionado by remember(cliente.id) {

        mutableStateOf(
            telefonos.firstOrNull().orEmpty()
        )
    }

    val opciones = listOf(

        "Abrir conversación" to "",

        "Consultar al cliente" to
                "¡Hola $nombre! 😊 ¿Cómo estás? " +
                "Quería saber si necesitás algún producto.",

        "Agradecer compra" to
                "¡Muchas gracias por tu compra, $nombre! ❤️ " +
                "Espero que disfrutes tus productos.",

        "Nuevos productos" to
                "¡Hola $nombre! Tenemos nuevos aromas " +
                "y productos disponibles. " +
                "¿Te gustaría conocerlos?",

        "Pedido listo" to
                "¡Hola $nombre! Tu pedido ya está listo. 🛍️",

        "Mensaje personalizado" to ""
    )

    var opcionSeleccionada by remember(cliente.id) {

        mutableIntStateOf(0)
    }

    var mensaje by remember(cliente.id) {

        mutableStateOf("")
    }

    AlertDialog(

        onDismissRequest = onCerrar,

        containerColor = Color.White,

        title = {

            Column {

                Text(

                    text = "💬 WhatsApp",

                    color = VerdeWhatsApp,

                    fontWeight = FontWeight.Bold
                )

                Text(

                    text = nombreCompletoCliente(cliente),

                    fontSize = 14.sp,

                    color = GrisClientes
                )
            }
        },

        text = {

            LazyColumn(

                modifier = Modifier.heightIn(max = 440.dp),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                if (telefonos.size > 1) {

                    item {

                        Text(

                            text = "Seleccionar teléfono",

                            color = VerdeClientes,

                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    items(telefonos) { telefono ->

                        Row(

                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    telefonoSeleccionado =
                                        telefono
                                },

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            RadioButton(

                                selected =
                                    telefonoSeleccionado ==
                                            telefono,

                                onClick = {

                                    telefonoSeleccionado =
                                        telefono
                                },

                                colors =
                                    RadioButtonDefaults.colors(

                                        selectedColor =
                                            VerdeWhatsApp
                                    )
                            )

                            Text(
                                telefono,
                                color = VerdeClientes
                            )
                        }
                    }
                }

                item {

                    Text(

                        text = "Elegí un mensaje",

                        fontWeight = FontWeight.SemiBold,

                        color = VerdeClientes
                    )
                }

                items(opciones.size) { indice ->

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                opcionSeleccionada = indice

                                mensaje =
                                    opciones[indice].second
                            },

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        RadioButton(

                            selected =
                                opcionSeleccionada == indice,

                            onClick = {

                                opcionSeleccionada = indice

                                mensaje =
                                    opciones[indice].second
                            },

                            colors =
                                RadioButtonDefaults.colors(

                                    selectedColor =
                                        VerdeWhatsApp
                                )
                        )

                        Text(

                            text = opciones[indice].first,

                            color = VerdeClientes,

                            fontSize = 13.sp
                        )
                    }
                }

                if (opcionSeleccionada != 0) {

                    item {

                        OutlinedTextField(

                            value = mensaje,

                            onValueChange = {
                                mensaje = it
                            },

                            modifier = Modifier.fillMaxWidth(),

                            label = {

                                Text("Mensaje")
                            },

                            minLines = 3,

                            maxLines = 5,

                            colors =
                                OutlinedTextFieldDefaults.colors(

                                    focusedBorderColor =
                                        VerdeWhatsApp,

                                    unfocusedBorderColor =
                                        VerdeClaroClientes,

                                    focusedTextColor =
                                        VerdeClientes,

                                    unfocusedTextColor =
                                        VerdeClientes,

                                    focusedLabelColor =
                                        VerdeWhatsApp,

                                    unfocusedLabelColor =
                                        GrisClientes
                                )
                        )
                    }
                }

                item {

                    Text(

                        text = "El mensaje no se enviará " +
                                "automáticamente.",

                        fontSize = 11.sp,

                        color = GrisClientes
                    )
                }
            }
        },

        confirmButton = {

            Button(

                enabled =
                    telefonoSeleccionado.isNotBlank(),

                onClick = {

                    onAbrirWhatsApp(

                        telefonoSeleccionado,

                        mensaje.trim()
                    )
                },

                colors = ButtonDefaults.buttonColors(

                    containerColor = VerdeWhatsApp,

                    contentColor = Color.White
                )

            ) {

                Text("Abrir WhatsApp")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onCerrar
            ) {

                Text(
                    "Cancelar",
                    color = GrisClientes
                )
            }
        }
    )
}

// =====================================================
// ESTADO VACÍO
// =====================================================

@Composable
private fun EstadoVacioClientes(

    busqueda: String,

    filtro: String,

    onNuevoCliente: () -> Unit,

    onImportarContactos: () -> Unit,

    onLimpiarFiltros: () -> Unit

) {

    val sinFiltros =

        busqueda.isBlank() &&

                filtro == FiltroCliente.TODOS

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Text(

                text = if (sinFiltros) {
                    "👥"
                } else {
                    "🔍"
                },

                fontSize = 44.sp
            )

            Text(

                text = if (sinFiltros) {

                    "Todavía no hay clientes"

                } else {

                    "No se encontraron clientes"
                },

                fontWeight = FontWeight.Bold,

                fontSize = 17.sp,

                color = VerdeClientes
            )

            Text(

                text = if (sinFiltros) {

                    "Registrá tu primer cliente o " +
                            "importalo desde tu agenda."

                } else {

                    "Probá con otra búsqueda o filtro."
                },

                color = GrisClientes,

                fontSize = 13.sp
            )

            if (sinFiltros) {

                Button(

                    onClick = onNuevoCliente,

                    colors = ButtonDefaults.buttonColors(

                        containerColor = VerdeClientes
                    )

                ) {

                    Text("Crear cliente")
                }

                TextButton(
                    onClick = onImportarContactos
                ) {

                    Text(

                        "Importar desde contactos",

                        color = VerdeClientes
                    )
                }

            } else {

                TextButton(
                    onClick = onLimpiarFiltros
                ) {

                    Text(

                        "Limpiar filtros",

                        color = VerdeClientes
                    )
                }
            }
        }
    }
}

// =====================================================
// FUNCIONES AUXILIARES
// =====================================================

private fun nombreCompletoCliente(
    cliente: Cliente
): String {

    return listOf(

        cliente.nombre,

        cliente.apellido

    ).filter {

        it.isNotBlank()

    }.joinToString(" ")
}

private fun inicialesCliente(
    cliente: Cliente
): String {

    return nombreCompletoCliente(cliente)

        .split(Regex("\\s+"))

        .filter { it.isNotBlank() }

        .take(2)

        .joinToString("") {

            it.take(1).uppercase()
        }

        .ifBlank { "?" }
}

