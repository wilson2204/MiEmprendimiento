
package com.miemprendimiento.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.Venta
import com.miemprendimiento.app.data.entities.EstadoVenta
import com.miemprendimiento.app.data.entities.MedioPagoVenta
import com.miemprendimiento.app.viewmodel.VentaViewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// =====================================================
// COLORES
// =====================================================

private val FondoVentas = Color(0xFFF8F6F0)
private val VerdeVentas = Color(0xFF344E41)
private val VerdeClaroVentas = Color(0xFFE5EBDD)
private val GrisVentas = Color(0xFF78716C)
private val RojoVentas = Color(0xFFB91C1C)
private val RojoClaroVentas = Color(0xFFFEE2E2)
private val AzulVentas = Color(0xFF2563EB)
private val AzulClaroVentas = Color(0xFFDBEAFE)
private val NaranjaVentas = Color(0xFFB7791F)
private val NaranjaClaroVentas = Color(0xFFFEF3C7)

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@Composable
fun VentasScreen(

    onNuevaVenta: () -> Unit = {},

    onVerVenta: (Long) -> Unit = {},

    ventaViewModel: VentaViewModel = viewModel()

) {

    // =================================================
    // DATOS DEL VIEWMODEL
    // =================================================

    val ventas by ventaViewModel.ventas
        .collectAsStateWithLifecycle()

    val estadisticasHoy by ventaViewModel.estadisticasHoy
        .collectAsStateWithLifecycle()

    val estadisticasMes by ventaViewModel.estadisticasMes
        .collectAsStateWithLifecycle()

    val ventasAnuladasHoy by ventaViewModel.ventasAnuladasHoy
        .collectAsStateWithLifecycle()

    val busqueda by ventaViewModel.busquedaVenta
        .collectAsStateWithLifecycle()

    val filtroEstado by ventaViewModel.filtroEstado
        .collectAsStateWithLifecycle()

    val filtroMedioPago by ventaViewModel.filtroMedioPago
        .collectAsStateWithLifecycle()

    val guardando by ventaViewModel.guardando
        .collectAsStateWithLifecycle()

    val error by ventaViewModel.error
        .collectAsStateWithLifecycle()

    val mensaje by ventaViewModel.mensaje
        .collectAsStateWithLifecycle()

    // =================================================
    // ESTADOS LOCALES
    // =================================================

    var periodo by rememberSaveable {

        mutableStateOf("HOY")
    }

    var mostrarFiltros by rememberSaveable {

        mutableStateOf(false)
    }

    val estadisticas =

        if (periodo == "HOY") {

            estadisticasHoy

        } else {

            estadisticasMes
        }

    val snackbarHostState = remember {

        SnackbarHostState()
    }

    // =================================================
    // ACTUALIZAR FECHAS
    // =================================================

    LaunchedEffect(Unit) {

        ventaViewModel.actualizarRangos()
    }

    // =================================================
    // NOTIFICACIONES
    // =================================================

    LaunchedEffect(error) {

        error?.let {

            snackbarHostState.showSnackbar(it)

            ventaViewModel.limpiarError()
        }
    }

    LaunchedEffect(mensaje) {

        mensaje?.let {

            snackbarHostState.showSnackbar(it)

            ventaViewModel.limpiarMensaje()
        }
    }

    // =================================================
    // INTERFAZ PRINCIPAL
    // =================================================

    Scaffold(

        containerColor = FondoVentas,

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

            verticalArrangement =
                Arrangement.spacedBy(14.dp)

        ) {

            // =========================================
            // ENCABEZADO
            // =========================================

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Column(

                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = "Ventas",

                            fontSize = 28.sp,

                            fontWeight = FontWeight.Bold,

                            color = VerdeVentas
                        )

                        Text(

                            text = "Administrá tus operaciones",

                            fontSize = 12.sp,

                            color = GrisVentas
                        )
                    }

                    Button(

                        onClick = onNuevaVenta,

                        enabled = !guardando,

                        shape = RoundedCornerShape(12.dp),

                        contentPadding = PaddingValues(

                            horizontal = 14.dp,

                            vertical = 12.dp
                        ),

                        colors = ButtonDefaults.buttonColors(

                            containerColor = VerdeVentas
                        )
                    ) {

                        Text(

                            text = "+ Nueva venta",

                            fontSize = 12.sp,

                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }
                }
            }

            // =========================================
            // SELECTOR DE PERÍODO
            // =========================================

            item {

                SelectorPeriodoVentas(

                    periodo = periodo,

                    onCambiarPeriodo = {

                        periodo = it

                        ventaViewModel.actualizarRangos()
                    }
                )
            }

            // =========================================
            // ESTADÍSTICAS PRINCIPALES
            // =========================================

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    TarjetaEstadisticaVenta(

                        titulo = "Total vendido",

                        valor = formatearDineroVentas(
                            estadisticas.totalVentas
                        ),

                        icono = "💰",

                        color = VerdeVentas,

                        modifier = Modifier.weight(1f)
                    )

                    TarjetaEstadisticaVenta(

                        titulo = "Ganancia bruta",

                        valor = formatearDineroVentas(
                            estadisticas.ganancia
                        ),

                        icono = "📈",

                        color = if (
                            estadisticas.ganancia >= 0
                        ) {

                            VerdeVentas

                        } else {

                            RojoVentas
                        },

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

                    TarjetaEstadisticaVenta(

                        titulo = "Operaciones",

                        valor = estadisticas
                            .cantidadVentas
                            .toString(),

                        icono = "🧾",

                        color = AzulVentas,

                        modifier = Modifier.weight(1f)
                    )

                    TarjetaEstadisticaVenta(

                        titulo = "Unidades vendidas",

                        valor = estadisticas
                            .unidadesVendidas
                            .toString(),

                        icono = "📦",

                        color = NaranjaVentas,

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // =========================================
            // TICKET PROMEDIO
            // =========================================

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(

                        containerColor =
                            VerdeClaroVentas
                    )
                ) {

                    Row(

                        modifier = Modifier.padding(18.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(

                            text = "📊",

                            fontSize = 30.sp
                        )

                        Spacer(
                            modifier = Modifier.width(14.dp)
                        )

                        Column(

                            modifier = Modifier.weight(1f)
                        ) {

                            Text(

                                text = "Ticket promedio",

                                fontSize = 13.sp,

                                color = VerdeVentas
                            )

                            Text(

                                text = formatearDineroVentas(
                                    estadisticas.ticketPromedio
                                ),

                                fontSize = 25.sp,

                                fontWeight = FontWeight.Bold,

                                color = VerdeVentas
                            )
                        }
                    }
                }
            }

            // =========================================
            // COSTO Y MARGEN
            // =========================================

            item {

                val margen =

                    if (estadisticas.totalVentas > 0) {

                        estadisticas.ganancia.toDouble() /
                                estadisticas.totalVentas.toDouble() *
                                100.0

                    } else {

                        0.0
                    }

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(14.dp),

                    colors = CardDefaults.cardColors(

                        containerColor = Color.White
                    )
                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(

                                text = "Costo de mercadería",

                                fontSize = 13.sp,

                                color = GrisVentas
                            )

                            Text(

                                text = formatearDineroVentas(
                                    estadisticas.costoTotal
                                ),

                                fontWeight =
                                    FontWeight.SemiBold,

                                color = VerdeVentas
                            )
                        }

                        HorizontalDivider(

                            color = Color(0xFFE7E5E4)
                        )

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(

                                text = "Margen bruto",

                                fontSize = 13.sp,

                                color = GrisVentas
                            )

                            Text(

                                text = String.format(

                                    Locale.forLanguageTag(
                                        "es-AR"
                                    ),

                                    "%.2f%%",

                                    margen
                                ),

                                fontWeight =
                                    FontWeight.Bold,

                                color = if (margen >= 0) {

                                    VerdeVentas

                                } else {

                                    RojoVentas
                                }
                            )
                        }
                    }
                }
            }

            // =========================================
            // VENTAS ANULADAS
            // =========================================

            if (
                periodo == "HOY" &&
                ventasAnuladasHoy > 0
            ) {

                item {

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp),

                        colors = CardDefaults.cardColors(

                            containerColor =
                                RojoClaroVentas
                        )
                    ) {

                        Row(

                            modifier = Modifier.padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(

                                text = "⚠",

                                fontSize = 23.sp,

                                color = RojoVentas
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Column {

                                Text(

                                    text = "$ventasAnuladasHoy ventas anuladas hoy",

                                    fontSize = 13.sp,

                                    fontWeight =
                                        FontWeight.SemiBold,

                                    color = RojoVentas
                                )

                                Text(

                                    text = "No se incluyen en los ingresos.",

                                    fontSize = 11.sp,

                                    color = RojoVentas
                                )
                            }
                        }
                    }
                }
            }

            // =========================================
            // HISTORIAL
            // =========================================

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(

                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = "Historial de ventas",

                            fontSize = 20.sp,

                            fontWeight = FontWeight.Bold,

                            color = VerdeVentas
                        )

                        Text(

                            text = "${ventas.size} operaciones encontradas",

                            fontSize = 12.sp,

                            color = GrisVentas
                        )
                    }

                    TextButton(

                        onClick = {

                            mostrarFiltros = true
                        }
                    ) {

                        Text(

                            text = "⚙ Filtros",

                            color = VerdeVentas,

                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }
                }
            }

            // =========================================
            // BUSCADOR
            // =========================================

            item {

                OutlinedTextField(

                    value = busqueda,

                    onValueChange = {

                        ventaViewModel.cambiarBusquedaVenta(it)
                    },

                    modifier = Modifier.fillMaxWidth(),

                    placeholder = {

                        Text("Buscar venta, cliente o producto...")
                    },

                    leadingIcon = {

                        Text("🔍")
                    },

                    trailingIcon = {

                        if (busqueda.isNotBlank()) {

                            IconButton(

                                onClick = {

                                    ventaViewModel
                                        .cambiarBusquedaVenta("")
                                }
                            ) {

                                Text(

                                    text = "✕",

                                    color = GrisVentas
                                )
                            }
                        }
                    },

                    singleLine = true,

                    shape = RoundedCornerShape(14.dp),

                    colors = OutlinedTextFieldDefaults.colors(

                        focusedBorderColor = VerdeVentas,

                        unfocusedBorderColor =
                            Color(0xFFE7E5E4),

                        focusedContainerColor = Color.White,

                        unfocusedContainerColor = Color.White,

                        focusedTextColor = VerdeVentas,

                        unfocusedTextColor = VerdeVentas,

                        focusedPlaceholderColor = GrisVentas,

                        unfocusedPlaceholderColor = GrisVentas,

                        cursorColor = VerdeVentas
                    )
                )
            }

            // =========================================
            // FILTROS POR ESTADO
            // =========================================

            item {

                LazyRow(

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    val opciones = listOf(

                        "TODOS" to "Todas",

                        EstadoVenta.COMPLETADA to "Completadas",

                        EstadoVenta.ANULADA to "Anuladas"
                    )

                    items(opciones) { opcion ->

                        FilterChip(

                            selected =
                                filtroEstado == opcion.first,

                            onClick = {

                                ventaViewModel
                                    .cambiarFiltroEstado(
                                        opcion.first
                                    )
                            },

                            label = {

                                Text(opcion.second)
                            },

                            colors = FilterChipDefaults
                                .filterChipColors(

                                    containerColor =
                                        Color.White,

                                    labelColor =
                                        GrisVentas,

                                    selectedContainerColor =
                                        VerdeClaroVentas,

                                    selectedLabelColor =
                                        VerdeVentas
                                )
                        )
                    }
                }
            }

            // =========================================
            // FILTROS ACTIVOS
            // =========================================

            if (
                filtroEstado != "TODOS" ||
                filtroMedioPago != "TODOS" ||
                busqueda.isNotBlank()
            ) {

                item {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(

                            text = if (
                                filtroMedioPago != "TODOS"
                            ) {

                                "Pago: " +
                                        nombreMedioPagoVentas(
                                            filtroMedioPago
                                        )

                            } else {

                                "Filtros activos"
                            },

                            modifier = Modifier.weight(1f),

                            fontSize = 12.sp,

                            color = GrisVentas
                        )

                        TextButton(

                            onClick = {

                                ventaViewModel.limpiarFiltros()
                            }
                        ) {

                            Text(

                                text = "Limpiar filtros",

                                color = VerdeVentas
                            )
                        }
                    }
                }
            }

            // =========================================
            // LISTADO DE VENTAS
            // =========================================

            if (ventas.isEmpty()) {

                item {

                    EstadoVacioVentas(

                        hayFiltros =

                            busqueda.isNotBlank() ||

                                    filtroEstado != "TODOS" ||

                                    filtroMedioPago != "TODOS",

                        onNuevaVenta = onNuevaVenta,

                        onLimpiarFiltros = {

                            ventaViewModel.limpiarFiltros()
                        }
                    )
                }

            } else {

                items(

                    items = ventas,

                    key = { it.id }

                ) { venta ->

                    TarjetaVenta(

                        venta = venta,

                        onClick = {

                            onVerVenta(venta.id)
                        }
                    )
                }
            }

            item {

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }
        }
    }

    // =================================================
    // DIÁLOGO DE FILTROS
    // =================================================

    if (mostrarFiltros) {

        FiltrosVentasDialog(

            medioPagoActual = filtroMedioPago,

            onSeleccionar = {

                ventaViewModel.cambiarFiltroMedioPago(it)

                mostrarFiltros = false
            },

            onCerrar = {

                mostrarFiltros = false
            }
        )
    }
}

// =====================================================
// SELECTOR DE PERÍODO
// =====================================================

@Composable
private fun SelectorPeriodoVentas(

    periodo: String,

    onCambiarPeriodo: (String) -> Unit
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .background(

                Color.White,

                RoundedCornerShape(14.dp)
            )
            .padding(4.dp),

        horizontalArrangement =
            Arrangement.spacedBy(4.dp)
    ) {

        val opciones = listOf(

            "HOY" to "Hoy",

            "MES" to "Este mes"
        )

        opciones.forEach { opcion ->

            val seleccionado =
                periodo == opcion.first

            Card(

                onClick = {

                    onCambiarPeriodo(opcion.first)
                },

                modifier = Modifier.weight(1f),

                shape = RoundedCornerShape(10.dp),

                colors = CardDefaults.cardColors(

                    containerColor =

                        if (seleccionado) {

                            VerdeVentas

                        } else {

                            Color.White
                        }
                )
            ) {

                Box(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(

                        text = opcion.second,

                        fontSize = 14.sp,

                        fontWeight =
                            FontWeight.SemiBold,

                        color = if (seleccionado) {

                            Color.White

                        } else {

                            GrisVentas
                        }
                    )
                }
            }
        }
    }
}

// =====================================================
// TARJETA DE ESTADÍSTICAS
// =====================================================

@Composable
private fun TarjetaEstadisticaVenta(

    titulo: String,

    valor: String,

    icono: String,

    color: Color,

    modifier: Modifier = Modifier
) {

    Card(

        modifier = modifier.heightIn(min = 120.dp),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )
    ) {

        Column(

            modifier = Modifier.padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(7.dp)
        ) {

            Text(

                text = icono,

                fontSize = 25.sp
            )

            Text(

                text = titulo,

                fontSize = 12.sp,

                color = GrisVentas
            )

            Text(

                text = valor,

                fontSize = 21.sp,

                fontWeight = FontWeight.Bold,

                color = color
            )
        }
    }
}

// =====================================================
// TARJETA DE VENTA
// =====================================================

@Composable
private fun TarjetaVenta(

    venta: Venta,

    onClick: () -> Unit
) {

    val anulada =
        venta.estado == EstadoVenta.ANULADA

    Card(

        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )
    ) {

        Column(

            modifier = Modifier.padding(15.dp)
        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(

                    modifier = Modifier
                        .size(46.dp)
                        .background(

                            if (anulada) {

                                RojoClaroVentas

                            } else {

                                VerdeClaroVentas
                            },

                            RoundedCornerShape(12.dp)
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(

                        text = "🧾",

                        fontSize = 25.sp
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(

                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = "Venta #" +
                                venta.id.toString().padStart(4, '0'),

                        fontSize = 15.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeVentas
                    )

                    Text(

                        text = venta.clienteNombre,

                        fontSize = 12.sp,

                        color = GrisVentas,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis
                    )

                    Text(

                        text = formatearFechaVentas(
                            venta.fecha
                        ),

                        fontSize = 11.sp,

                        color = GrisVentas
                    )
                }

                Column(

                    horizontalAlignment =
                        Alignment.End
                ) {

                    Text(

                        text = formatearDineroVentas(
                            venta.total
                        ),

                        fontSize = 16.sp,

                        fontWeight = FontWeight.Bold,

                        color = if (anulada) {

                            RojoVentas

                        } else {

                            VerdeVentas
                        },

                        textDecoration = if (anulada) {

                            TextDecoration.LineThrough

                        } else {

                            TextDecoration.None
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Box(

                        modifier = Modifier
                            .background(

                                if (anulada) {

                                    RojoClaroVentas

                                } else {

                                    VerdeClaroVentas
                                },

                                RoundedCornerShape(6.dp)
                            )
                            .padding(

                                horizontal = 8.dp,

                                vertical = 4.dp
                            )
                    ) {

                        Text(

                            text = if (anulada) {

                                "Anulada"

                            } else {

                                "Completada"
                            },

                            fontSize = 10.sp,

                            fontWeight =
                                FontWeight.SemiBold,

                            color = if (anulada) {

                                RojoVentas

                            } else {

                                VerdeVentas
                            }
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            HorizontalDivider(

                color = Color(0xFFF0EFEB)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column {

                    Text(

                        text = nombreMedioPagoVentas(
                            venta.medioPago
                        ),

                        fontSize = 12.sp,

                        fontWeight =
                            FontWeight.Medium,

                        color = VerdeVentas
                    )

                    Text(

                        text = "${venta.totalUnidades} unidades",

                        fontSize = 11.sp,

                        color = GrisVentas
                    )
                }

                if (!anulada) {

                    Column(

                        horizontalAlignment =
                            Alignment.End
                    ) {

                        Text(

                            text = "Ganancia bruta",

                            fontSize = 10.sp,

                            color = GrisVentas
                        )

                        Text(

                            text = formatearDineroVentas(
                                venta.ganancia
                            ),

                            fontSize = 13.sp,

                            fontWeight =
                                FontWeight.SemiBold,

                            color = if (
                                venta.ganancia >= 0
                            ) {

                                VerdeVentas

                            } else {

                                RojoVentas
                            }
                        )
                    }

                } else {

                    Text(

                        text = "Stock devuelto",

                        fontSize = 11.sp,

                        color = RojoVentas
                    )
                }
            }
        }
    }
}

// =====================================================
// ESTADO VACÍO
// =====================================================

@Composable
private fun EstadoVacioVentas(

    hayFiltros: Boolean,

    onNuevaVenta: () -> Unit,

    onLimpiarFiltros: () -> Unit
) {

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
                .padding(30.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(

                text = if (hayFiltros) {
                    "🔍"
                } else {
                    "🛒"
                },

                fontSize = 48.sp
            )

            Text(

                text = if (hayFiltros) {

                    "No encontramos ventas"

                } else {

                    "Todavía no hay ventas"
                },

                fontSize = 19.sp,

                fontWeight = FontWeight.Bold,

                color = VerdeVentas,

                textAlign = TextAlign.Center
            )

            Text(

                text = if (hayFiltros) {

                    "Probá cambiando los filtros de búsqueda."

                } else {

                    "Registrá tu primera venta y empezá " +
                            "a controlar los ingresos de tu emprendimiento."
                },

                fontSize = 13.sp,

                color = GrisVentas,

                textAlign = TextAlign.Center
            )

            Button(

                onClick = if (hayFiltros) {

                    onLimpiarFiltros

                } else {

                    onNuevaVenta
                },

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(

                    containerColor = VerdeVentas
                )
            ) {

                Text(

                    text = if (hayFiltros) {

                        "Limpiar filtros"

                    } else {

                        "+ Registrar primera venta"
                    }
                )
            }
        }
    }
}

// =====================================================
// DIÁLOGO DE FILTROS
// =====================================================

@Composable
private fun FiltrosVentasDialog(

    medioPagoActual: String,

    onSeleccionar: (String) -> Unit,

    onCerrar: () -> Unit
) {

    var seleccionado by rememberSaveable(
        medioPagoActual
    ) {

        mutableStateOf(medioPagoActual)
    }

    val medios = listOf(

        "TODOS" to "Todos los medios",

        MedioPagoVenta.EFECTIVO to "Efectivo",

        MedioPagoVenta.TRANSFERENCIA to "Transferencia",

        MedioPagoVenta.MERCADO_PAGO to "Mercado Pago",

        MedioPagoVenta.TARJETA_DEBITO to "Tarjeta de débito",

        MedioPagoVenta.TARJETA_CREDITO to "Tarjeta de crédito",

        MedioPagoVenta.OTRO to "Otro"
    )

    AlertDialog(

        onDismissRequest = onCerrar,

        title = {

            Text(

                text = "Filtrar ventas",

                color = VerdeVentas,

                fontWeight = FontWeight.Bold
            )
        },

        text = {

            LazyColumn(

                modifier = Modifier.heightIn(max = 380.dp)
            ) {

                item {

                    Text(

                        text = "Medio de pago",

                        fontSize = 13.sp,

                        color = GrisVentas
                    )
                }

                items(medios) { medio ->

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        RadioButton(

                            selected =
                                seleccionado == medio.first,

                            onClick = {

                                seleccionado = medio.first
                            },

                            colors = RadioButtonDefaults.colors(

                                selectedColor = VerdeVentas
                            )
                        )

                        Text(

                            text = medio.second,

                            fontSize = 14.sp,

                            color = VerdeVentas
                        )
                    }
                }
            }
        },

        confirmButton = {

            TextButton(

                onClick = {

                    onSeleccionar(seleccionado)
                }
            ) {

                Text(

                    text = "Aplicar filtros",

                    color = VerdeVentas,

                    fontWeight = FontWeight.Bold
                )
            }
        },

        dismissButton = {

            TextButton(

                onClick = onCerrar
            ) {

                Text(

                    text = "Cancelar",

                    color = GrisVentas
                )
            }
        },

        containerColor = Color.White
    )
}

// =====================================================
// FORMATEAR MEDIO DE PAGO
// =====================================================

private fun nombreMedioPagoVentas(

    medioPago: String

): String {

    return when (medioPago) {

        MedioPagoVenta.EFECTIVO ->
            "Efectivo"

        MedioPagoVenta.TRANSFERENCIA ->
            "Transferencia"

        MedioPagoVenta.MERCADO_PAGO ->
            "Mercado Pago"

        MedioPagoVenta.TARJETA_DEBITO ->
            "Tarjeta de débito"

        MedioPagoVenta.TARJETA_CREDITO ->
            "Tarjeta de crédito"

        MedioPagoVenta.OTRO ->
            "Otro"

        else ->
            medioPago
    }
}

// =====================================================
// FORMATEAR DINERO
// =====================================================

private fun formatearDineroVentas(

    centavos: Long

): String {

    return NumberFormat.getCurrencyInstance(

        Locale.forLanguageTag("es-AR")

    ).format(

        BigDecimal.valueOf(centavos, 2)
    )
}

// =====================================================
// FORMATEAR FECHA
// =====================================================

private fun formatearFechaVentas(

    fecha: Long

): String {

    val formato = DateTimeFormatter.ofPattern(

        "dd/MM/yyyy · HH:mm",

        Locale.forLanguageTag("es-AR")
    )

    return Instant.ofEpochMilli(fecha)

        .atZone(ZoneId.systemDefault())

        .format(formato)
}
