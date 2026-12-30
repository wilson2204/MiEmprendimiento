
package com.miemprendimiento.app.ui.screens

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.Venta
import com.miemprendimiento.app.data.entities.EstadoVenta
import com.miemprendimiento.app.data.entities.OrigenCliente

import com.miemprendimiento.app.utils.ContactosManager
import com.miemprendimiento.app.viewmodel.ClienteViewModel

import kotlinx.coroutines.launch

import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// =====================================================
// COLORES
// =====================================================

private val FondoDetalleCliente = Color(0xFFF8F6F0)
private val VerdeDetalleCliente = Color(0xFF344E41)
private val VerdeClaroDetalleCliente = Color(0xFFE5EBDD)
private val GrisDetalleCliente = Color(0xFF78716C)
private val RojoDetalleCliente = Color(0xFFB91C1C)
private val DoradoDetalleCliente = Color(0xFFD97706)
private val WhatsAppDetalleCliente = Color(0xFF16A34A)

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@Composable
fun DetalleClienteScreen(

    clienteId: Long,

    onVolver: () -> Unit = {},

    onEditarCliente: (Cliente) -> Unit = {},

    onVerVenta: (Long) -> Unit = {},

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

    val clienteSeleccionado by
    clienteViewModel.clienteSeleccionado
        .collectAsStateWithLifecycle()

    val estadisticas by
    clienteViewModel.estadisticasCliente
        .collectAsStateWithLifecycle()

    val ventas by clienteViewModel.ventasCliente
        .collectAsStateWithLifecycle()

    val guardando by clienteViewModel.guardando
        .collectAsStateWithLifecycle()

    val error by clienteViewModel.error
        .collectAsStateWithLifecycle()

    val mensaje by clienteViewModel.mensaje
        .collectAsStateWithLifecycle()

    val cliente = clienteSeleccionado
        ?.takeIf { it.id == clienteId }

    var mostrarWhatsApp by remember(clienteId) {
        mutableStateOf(false)
    }

    var mostrarEliminar by remember(clienteId) {
        mutableStateOf(false)
    }

    var mostrarRecuperar by remember(clienteId) {
        mutableStateOf(false)
    }

    var mostrarAnuladas by remember(clienteId) {
        mutableStateOf(true)
    }

    // =================================================
    // CARGAR CLIENTE
    // =================================================

    LaunchedEffect(clienteId) {

        clienteViewModel.seleccionarCliente(clienteId)
    }

    DisposableEffect(clienteId) {

        onDispose {

            clienteViewModel.limpiarClienteSeleccionado()
        }
    }

    // =================================================
    // VOLVER
    // =================================================

    fun volver() {

        if (guardando) return

        clienteViewModel.limpiarClienteSeleccionado()

        onVolver()
    }

    BackHandler {

        volver()
    }

    // =================================================
    // MENSAJES
    // =================================================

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
    // INTERFAZ
    // =================================================

    Scaffold(

        containerColor = FondoDetalleCliente,

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {

            SnackbarHost(snackbarHostState)
        }

    ) { padding ->

        if (cliente == null) {

            Box(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentAlignment = Alignment.Center

            ) {

                Column(

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    CircularProgressIndicator(
                        color = VerdeDetalleCliente
                    )

                    Text(
                        text = "Cargando cliente...",
                        color = GrisDetalleCliente
                    )

                    TextButton(
                        onClick = { volver() }
                    ) {

                        Text("Volver")
                    }
                }
            }

        } else {

            val nombreCompleto =
                nombreDetalleCliente(cliente)

            val tieneTelefono =

                cliente.telefono.isNotBlank() ||

                        cliente.telefonoSecundario.isNotBlank()

            val ventasVisibles = if (mostrarAnuladas) {

                ventas

            } else {

                ventas.filter {

                    it.estado == EstadoVenta.COMPLETADA
                }
            }

            LazyColumn(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding = PaddingValues(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                // =====================================
                // ENCABEZADO
                // =====================================

                item {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        TextButton(

                            onClick = { volver() },

                            enabled = !guardando

                        ) {

                            Text(

                                text = "‹",

                                fontSize = 28.sp,

                                color = VerdeDetalleCliente
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(

                                text = "Detalle del cliente",

                                fontSize = 23.sp,

                                fontWeight = FontWeight.Bold,

                                color = VerdeDetalleCliente
                            )

                            Text(

                                text = "Perfil e historial comercial",

                                fontSize = 12.sp,

                                color = GrisDetalleCliente
                            )
                        }

                        if (cliente.activo) {

                            TextButton(

                                enabled = !guardando,

                                onClick = {

                                    onEditarCliente(cliente)
                                }

                            ) {

                                Text(
                                    "Editar",
                                    color = VerdeDetalleCliente
                                )
                            }
                        }
                    }
                }

                // =====================================
                // PERFIL
                // =====================================

                item {

                    CardDetalleCliente {

                        Column(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)

                        ) {

                            Box(

                                modifier = Modifier
                                    .size(86.dp)
                                    .background(
                                        VerdeClaroDetalleCliente,
                                        CircleShape
                                    ),

                                contentAlignment =
                                    Alignment.Center

                            ) {

                                Text(

                                    text =
                                        inicialesDetalleCliente(
                                            cliente
                                        ),

                                    fontSize = 30.sp,

                                    fontWeight = FontWeight.Bold,

                                    color = VerdeDetalleCliente
                                )
                            }

                            Text(

                                text = nombreCompleto,

                                fontSize = 23.sp,

                                fontWeight = FontWeight.Bold,

                                color = VerdeDetalleCliente,

                                textAlign = TextAlign.Center
                            )

                            Text(

                                text = "Cliente desde " +
                                        fechaDetalleCliente(
                                            cliente.fechaCreacion
                                        ),

                                fontSize = 12.sp,

                                color = GrisDetalleCliente
                            )

                            Text(

                                text = if (
                                    cliente.origen ==
                                    OrigenCliente.CONTACTOS
                                ) {

                                    "📱 Importado desde contactos"

                                } else {

                                    "Registro manual"
                                },

                                fontSize = 12.sp,

                                color = GrisDetalleCliente
                            )

                            if (cliente.activo) {

                                TextButton(

                                    enabled = !guardando,

                                    onClick = {

                                        clienteViewModel
                                            .cambiarFavorito(

                                                cliente.id,

                                                !cliente.favorito
                                            )
                                    }

                                ) {

                                    Text(

                                        text = if (
                                            cliente.favorito
                                        ) {

                                            "★ Cliente favorito"

                                        } else {

                                            "☆ Agregar a favoritos"
                                        },

                                        color = if (
                                            cliente.favorito
                                        ) {

                                            DoradoDetalleCliente

                                        } else {

                                            GrisDetalleCliente
                                        }
                                    )
                                }

                            } else {

                                Text(

                                    text = "Cliente eliminado",

                                    color = RojoDetalleCliente,

                                    fontWeight =
                                        FontWeight.SemiBold
                                )
                            }
                        }

                        if (cliente.activo) {

                            Row(

                                modifier = Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)

                            ) {

                                Button(

                                    enabled =
                                        tieneTelefono && !guardando,

                                    onClick = {

                                        val telefono =
                                            cliente.telefono.ifBlank {

                                                cliente.telefonoSecundario
                                            }

                                        val abierto =
                                            ContactosManager.llamar(
                                                context,
                                                telefono
                                            )

                                        if (!abierto) {

                                            scope.launch {

                                                snackbarHostState
                                                    .showSnackbar(
                                                        "No se pudo abrir el marcador."
                                                    )
                                            }
                                        }
                                    },

                                    modifier = Modifier.weight(1f),

                                    colors =
                                        ButtonDefaults.buttonColors(

                                            containerColor =
                                                VerdeClaroDetalleCliente,

                                            contentColor =
                                                VerdeDetalleCliente
                                        )

                                ) {

                                    Text("☎ Llamar")
                                }

                                Button(

                                    enabled =
                                        tieneTelefono && !guardando,

                                    onClick = {

                                        mostrarWhatsApp = true
                                    },

                                    modifier = Modifier.weight(1f),

                                    colors =
                                        ButtonDefaults.buttonColors(

                                            containerColor =
                                                WhatsAppDetalleCliente,

                                            contentColor = Color.White
                                        )

                                ) {

                                    Text("WhatsApp")
                                }
                            }

                        } else {

                            Button(

                                enabled = !guardando,

                                onClick = {

                                    mostrarRecuperar = true
                                },

                                modifier = Modifier.fillMaxWidth(),

                                colors =
                                    ButtonDefaults.buttonColors(

                                        containerColor =
                                            VerdeDetalleCliente
                                    )

                            ) {

                                Text("Recuperar cliente")
                            }
                        }
                    }
                }

                // =====================================
                // ESTADÍSTICAS
                // =====================================

                item {

                    TituloDetalleCliente(
                        "Resumen comercial"
                    )
                }

                item {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)

                    ) {

                        EstadisticaDetalleCliente(

                            titulo = "Total comprado",

                            valor = dineroDetalleCliente(
                                estadisticas.totalComprado
                            ),

                            icono = "💰",

                            modifier = Modifier.weight(1f)
                        )

                        EstadisticaDetalleCliente(

                            titulo = "Compras realizadas",

                            valor =
                                estadisticas.cantidadCompras
                                    .toString(),

                            icono = "🛍",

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

                        EstadisticaDetalleCliente(

                            titulo = "Ganancia generada",

                            valor = dineroDetalleCliente(
                                estadisticas.ganancia
                            ),

                            icono = "📈",

                            colorValor = if (
                                estadisticas.ganancia < 0
                            ) {

                                RojoDetalleCliente

                            } else {

                                VerdeDetalleCliente
                            },

                            modifier = Modifier.weight(1f)
                        )

                        EstadisticaDetalleCliente(

                            titulo = "Ticket promedio",

                            valor = dineroDetalleCliente(
                                estadisticas.ticketPromedio
                            ),

                            icono = "🧾",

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

                        EstadisticaDetalleCliente(

                            titulo = "Unidades compradas",

                            valor =
                                estadisticas.unidadesCompradas
                                    .toString(),

                            icono = "📦",

                            modifier = Modifier.weight(1f)
                        )

                        EstadisticaDetalleCliente(

                            titulo = "Última compra",

                            valor =
                                estadisticas.ultimaCompra
                                    ?.let {
                                        fechaDetalleCliente(it)
                                    }
                                    ?: "Sin compras",

                            icono = "📅",

                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {

                    Text(

                        text = "Las estadísticas incluyen únicamente " +
                                "ventas completadas. La ganancia corresponde " +
                                "a ventas menos costos de productos.",

                        fontSize = 11.sp,

                        color = GrisDetalleCliente
                    )
                }

                // =====================================
                // INFORMACIÓN PERSONAL
                // =====================================

                item {

                    CardDetalleCliente {

                        TituloDetalleCliente(
                            "Información personal"
                        )

                        DatoDetalleCliente(

                            titulo = "Teléfono principal",

                            valor = cliente.telefono,

                            icono = "☎"
                        )

                        DatoDetalleCliente(

                            titulo = "Teléfono secundario",

                            valor = cliente.telefonoSecundario,

                            icono = "📱"
                        )

                        DatoDetalleCliente(

                            titulo = "Correo electrónico",

                            valor = cliente.email,

                            icono = "✉"
                        )

                        DatoDetalleCliente(

                            titulo = "Dirección",

                            valor = cliente.direccion,

                            icono = "📍"
                        )

                        DatoDetalleCliente(

                            titulo = "Localidad",

                            valor = cliente.localidad,

                            icono = "🏠"
                        )

                        DatoDetalleCliente(

                            titulo = "Provincia",

                            valor = cliente.provincia,

                            icono = "📍"
                        )

                        DatoDetalleCliente(

                            titulo = "Código postal",

                            valor = cliente.codigoPostal,

                            icono = "📮"
                        )
                    }
                }

                // =====================================
                // OBSERVACIONES
                // =====================================

                item {

                    CardDetalleCliente {

                        TituloDetalleCliente(
                            "Observaciones"
                        )

                        Text(

                            text = cliente.observaciones
                                .ifBlank {

                                    "No hay observaciones registradas."
                                },

                            fontSize = 14.sp,

                            color = GrisDetalleCliente
                        )
                    }
                }

                // =====================================
                // CONTACTO ORIGINAL
                // =====================================

                val contactoId = cliente.contactoId

                val lookupKey = cliente.contactoLookupKey

                if (

                    cliente.origen == OrigenCliente.CONTACTOS &&

                    contactoId != null &&

                    !lookupKey.isNullOrBlank()

                ) {

                    item {

                        CardDetalleCliente {

                            TituloDetalleCliente(
                                "Contacto original"
                            )

                            Text(

                                text = "Este cliente fue importado " +
                                        "desde la agenda del dispositivo.",

                                fontSize = 13.sp,

                                color = GrisDetalleCliente
                            )

                            OutlinedButton(

                                modifier = Modifier.fillMaxWidth(),

                                onClick = {

                                    val abierto =
                                        ContactosManager
                                            .abrirContactoOriginal(

                                                context = context,

                                                contactoId = contactoId,

                                                lookupKey = lookupKey
                                            )

                                    if (!abierto) {

                                        scope.launch {

                                            snackbarHostState
                                                .showSnackbar(

                                                    "No se pudo abrir " +
                                                            "el contacto original."
                                                )
                                        }
                                    }
                                }

                            ) {

                                Text(

                                    text = "Abrir en Contactos",

                                    color = VerdeDetalleCliente
                                )
                            }
                        }
                    }
                }

                // =====================================
                // HISTORIAL DE COMPRAS
                // =====================================

                item {

                    TituloDetalleCliente(
                        "Historial de compras"
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Text(

                            text = "${ventasVisibles.size} ventas",

                            color = GrisDetalleCliente,

                            fontSize = 13.sp,

                            modifier = Modifier.weight(1f)
                        )

                        Text(

                            text = "Mostrar anuladas",

                            fontSize = 12.sp,

                            color = GrisDetalleCliente
                        )

                        Switch(

                            checked = mostrarAnuladas,

                            onCheckedChange = {

                                mostrarAnuladas = it
                            },

                            colors = SwitchDefaults.colors(

                                checkedTrackColor =
                                    VerdeDetalleCliente
                            )
                        )
                    }
                }

                if (ventasVisibles.isEmpty()) {

                    item {

                        CardDetalleCliente {

                            Column(

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally,

                                verticalArrangement =
                                    Arrangement.spacedBy(10.dp)

                            ) {

                                Text(
                                    "🛍",
                                    fontSize = 38.sp
                                )

                                Text(

                                    text = "No hay compras para mostrar",

                                    fontWeight =
                                        FontWeight.SemiBold,

                                    color = VerdeDetalleCliente
                                )

                                Text(

                                    text = "Las ventas vinculadas " +
                                            "a este cliente aparecerán acá.",

                                    fontSize = 13.sp,

                                    color = GrisDetalleCliente,

                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                items(

                    items = ventasVisibles,

                    key = { it.id }

                ) { venta ->

                    TarjetaVentaDetalleCliente(

                        venta = venta,

                        onClick = {

                            onVerVenta(venta.id)
                        }
                    )
                }

                // =====================================
                // ELIMINAR CLIENTE
                // =====================================

                if (cliente.activo) {

                    item {

                        OutlinedButton(

                            enabled = !guardando,

                            onClick = {

                                mostrarEliminar = true
                            },

                            modifier = Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.outlinedButtonColors(

                                    contentColor =
                                        RojoDetalleCliente
                                )

                        ) {

                            Text("Eliminar cliente")
                        }
                    }
                }

                item {

                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        if (guardando) {

            LinearProgressIndicator(

                modifier = Modifier.fillMaxWidth(),

                color = VerdeDetalleCliente,

                trackColor = VerdeClaroDetalleCliente
            )
        }
    }

    // =================================================
    // WHATSAPP
    // =================================================

    if (mostrarWhatsApp && cliente != null) {

        WhatsAppDialogDetalleCliente(

            cliente = cliente,

            onCerrar = {

                mostrarWhatsApp = false
            },

            onAbrir = { telefono, texto ->

                val abierto =
                    ContactosManager.abrirWhatsApp(

                        context = context,

                        telefono = telefono,

                        mensaje = texto
                    )

                if (abierto) {

                    mostrarWhatsApp = false

                } else {

                    scope.launch {

                        snackbarHostState.showSnackbar(

                            "No se pudo abrir WhatsApp. " +
                                    "Verificá el teléfono."
                        )
                    }
                }
            }
        )
    }

    // =================================================
    // ELIMINAR
    // =================================================

    if (mostrarEliminar && cliente != null) {

        AlertDialog(

            onDismissRequest = {

                mostrarEliminar = false
            },

            containerColor = Color.White,

            title = {

                Text(

                    "Eliminar cliente",

                    color = VerdeDetalleCliente
                )
            },

            text = {

                Text(

                    text = "¿Querés eliminar a " +
                            "${nombreDetalleCliente(cliente)}?\n\n" +
                            "Su historial de compras se conservará.",

                    color = GrisDetalleCliente
                )
            },

            confirmButton = {

                TextButton(

                    enabled = !guardando,

                    onClick = {

                        mostrarEliminar = false

                        clienteViewModel.eliminarCliente(
                            cliente.id
                        )
                    }

                ) {

                    Text(
                        "Eliminar",
                        color = RojoDetalleCliente
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrarEliminar = false
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    // =================================================
    // RECUPERAR
    // =================================================

    if (mostrarRecuperar && cliente != null) {

        AlertDialog(

            onDismissRequest = {

                mostrarRecuperar = false
            },

            containerColor = Color.White,

            title = {

                Text(
                    "Recuperar cliente",
                    color = VerdeDetalleCliente
                )
            },

            text = {

                Text(

                    text = "¿Querés volver a activar a " +
                            "${nombreDetalleCliente(cliente)}?",

                    color = GrisDetalleCliente
                )
            },

            confirmButton = {

                TextButton(

                    enabled = !guardando,

                    onClick = {

                        mostrarRecuperar = false

                        clienteViewModel.recuperarCliente(
                            cliente.id
                        )
                    }

                ) {

                    Text(
                        "Recuperar",
                        color = VerdeDetalleCliente
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrarRecuperar = false
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// =====================================================
// TARJETA GENERAL
// =====================================================

@Composable
private fun CardDetalleCliente(

    contenido: @Composable ColumnScope.() -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp),

            content = contenido
        )
    }
}

// =====================================================
// TÍTULO
// =====================================================

@Composable
private fun TituloDetalleCliente(

    titulo: String

) {

    Text(

        text = titulo,

        fontSize = 18.sp,

        fontWeight = FontWeight.Bold,

        color = VerdeDetalleCliente
    )
}

// =====================================================
// ESTADÍSTICA
// =====================================================

@Composable
private fun EstadisticaDetalleCliente(

    titulo: String,

    valor: String,

    icono: String,

    modifier: Modifier = Modifier,

    colorValor: Color = VerdeDetalleCliente

) {

    Card(

        modifier = modifier,

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier.padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Text(
                icono,
                fontSize = 22.sp
            )

            Text(

                text = valor,

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold,

                color = colorValor
            )

            Text(

                text = titulo,

                fontSize = 12.sp,

                color = GrisDetalleCliente
            )
        }
    }
}

// =====================================================
// DATO PERSONAL
// =====================================================

@Composable
private fun DatoDetalleCliente(

    titulo: String,

    valor: String,

    icono: String

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        Box(

            modifier = Modifier
                .size(38.dp)
                .background(

                    VerdeClaroDetalleCliente,

                    RoundedCornerShape(10.dp)
                ),

            contentAlignment = Alignment.Center

        ) {

            Text(
                icono,
                fontSize = 18.sp
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(

                text = titulo,

                fontSize = 11.sp,

                color = GrisDetalleCliente
            )

            Text(

                text = valor.ifBlank {
                    "Sin registrar"
                },

                fontSize = 14.sp,

                color = VerdeDetalleCliente,

                fontWeight = FontWeight.Medium
            )
        }
    }
}

// =====================================================
// TARJETA DE VENTA
// =====================================================

@Composable
private fun TarjetaVentaDetalleCliente(

    venta: Venta,

    onClick: () -> Unit

) {

    val anulada =
        venta.estado == EstadoVenta.ANULADA

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Row(

            modifier = Modifier.padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Box(

                modifier = Modifier
                    .size(44.dp)
                    .background(

                        if (anulada) {

                            Color(0xFFFEE2E2)

                        } else {

                            VerdeClaroDetalleCliente
                        },

                        RoundedCornerShape(12.dp)
                    ),

                contentAlignment = Alignment.Center

            ) {

                Text(

                    text = if (anulada) {
                        "✕"
                    } else {
                        "🛍"
                    },

                    fontSize = 22.sp,

                    color = if (anulada) {

                        RojoDetalleCliente

                    } else {

                        VerdeDetalleCliente
                    }
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                Text(

                    text = "Venta #${venta.id}",

                    fontWeight = FontWeight.Bold,

                    color = VerdeDetalleCliente
                )

                Text(

                    text = fechaDetalleCliente(
                        venta.fecha
                    ),

                    fontSize = 12.sp,

                    color = GrisDetalleCliente
                )

                Text(

                    text = "${venta.totalProductos} productos · " +
                            "${venta.totalUnidades} unidades",

                    fontSize = 11.sp,

                    color = GrisDetalleCliente
                )

                Text(

                    text = if (anulada) {

                        "Anulada"

                    } else {

                        "Completada"
                    },

                    fontSize = 11.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = if (anulada) {

                        RojoDetalleCliente

                    } else {

                        WhatsAppDetalleCliente
                    }
                )
            }

            Column(

                horizontalAlignment =
                    Alignment.End,

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                Text(

                    text = dineroDetalleCliente(
                        venta.total
                    ),

                    fontSize = 15.sp,

                    fontWeight = FontWeight.Bold,

                    color = if (anulada) {

                        RojoDetalleCliente

                    } else {

                        VerdeDetalleCliente
                    }
                )

                Text(

                    text = venta.medioPago
                        .replace("_", " ")
                        .lowercase()
                        .replaceFirstChar {
                            it.uppercase()
                        },

                    fontSize = 11.sp,

                    color = GrisDetalleCliente
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(

                text = "›",

                fontSize = 24.sp,

                color = GrisDetalleCliente
            )
        }
    }
}

// =====================================================
// WHATSAPP
// =====================================================

@Composable
private fun WhatsAppDialogDetalleCliente(

    cliente: Cliente,

    onCerrar: () -> Unit,

    onAbrir: (String, String) -> Unit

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
                "y productos disponibles.",

        "Pedido listo" to
                "¡Hola $nombre! Tu pedido ya está listo. 🛍️",

        "Mensaje personalizado" to ""
    )

    var opcion by remember(cliente.id) {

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

                    text = "WhatsApp",

                    color = WhatsAppDetalleCliente,

                    fontWeight = FontWeight.Bold
                )

                Text(

                    text = nombreDetalleCliente(cliente),

                    fontSize = 13.sp,

                    color = GrisDetalleCliente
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

                            "Seleccionar teléfono",

                            color = VerdeDetalleCliente,

                            fontWeight = FontWeight.Medium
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
                                }
                            )

                            Text(
                                telefono,
                                color = VerdeDetalleCliente
                            )
                        }
                    }
                }

                items(opciones.size) { indice ->

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                opcion = indice

                                mensaje =
                                    opciones[indice].second
                            },

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        RadioButton(

                            selected = opcion == indice,

                            onClick = {

                                opcion = indice

                                mensaje =
                                    opciones[indice].second
                            },

                            colors = RadioButtonDefaults.colors(

                                selectedColor =
                                    WhatsAppDetalleCliente
                            )
                        )

                        Text(

                            text = opciones[indice].first,

                            fontSize = 13.sp,

                            color = VerdeDetalleCliente
                        )
                    }
                }

                if (opcion != 0) {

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

                                    focusedTextColor =
                                        VerdeDetalleCliente,

                                    unfocusedTextColor =
                                        VerdeDetalleCliente,

                                    focusedBorderColor =
                                        WhatsAppDetalleCliente
                                )
                        )
                    }
                }

                item {

                    Text(

                        text = "El mensaje no se enviará " +
                                "automáticamente.",

                        fontSize = 11.sp,

                        color = GrisDetalleCliente
                    )
                }
            }
        },

        confirmButton = {

            Button(

                enabled =
                    telefonoSeleccionado.isNotBlank(),

                onClick = {

                    onAbrir(

                        telefonoSeleccionado,

                        mensaje.trim()
                    )
                },

                colors = ButtonDefaults.buttonColors(

                    containerColor =
                        WhatsAppDetalleCliente,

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

                Text("Cancelar")
            }
        }
    )
}

// =====================================================
// FUNCIONES AUXILIARES
// =====================================================

private fun nombreDetalleCliente(

    cliente: Cliente

): String {

    return listOf(

        cliente.nombre,

        cliente.apellido

    ).filter {

        it.isNotBlank()

    }.joinToString(" ")
}

private fun inicialesDetalleCliente(

    cliente: Cliente

): String {

    return nombreDetalleCliente(cliente)

        .trim()

        .split(Regex("\\s+"))

        .filter { it.isNotBlank() }

        .take(2)

        .joinToString("") {

            it.take(1).uppercase()
        }

        .ifBlank { "?" }
}

private fun dineroDetalleCliente(

    centavos: Long

): String {

    return NumberFormat

        .getCurrencyInstance(
            Locale.forLanguageTag("es-AR")
        )

        .format(
            BigDecimal.valueOf(centavos, 2)
        )
}

private fun fechaDetalleCliente(

    fecha: Long

): String {

    val formato =
        DateTimeFormatter.ofPattern(

            "dd/MM/yyyy",

            Locale.forLanguageTag("es-AR")
        )

    return Instant

        .ofEpochMilli(fecha)

        .atZone(ZoneId.systemDefault())

        .format(formato)
}
