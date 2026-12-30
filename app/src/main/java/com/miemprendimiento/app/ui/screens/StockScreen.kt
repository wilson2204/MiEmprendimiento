
package com.miemprendimiento.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.MovimientoStock
import com.miemprendimiento.app.data.entities.TipoMovimientoStock
import com.miemprendimiento.app.viewmodel.StockViewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================
// COLORES
// =====================================================

private val FondoStock = Color(0xFFF8F6F0)
private val VerdeStock = Color(0xFF344E41)
private val VerdeClaroStock = Color(0xFFE5EBDD)
private val GrisStock = Color(0xFF78716C)
private val RojoStock = Color(0xFFB91C1C)
private val RojoClaroStock = Color(0xFFFEE2E2)
private val NaranjaStock = Color(0xFFB7791F)
private val NaranjaClaroStock = Color(0xFFFEF3C7)
private val AzulStock = Color(0xFF2563EB)
private val AzulClaroStock = Color(0xFFDBEAFE)

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@Composable
fun StockScreen(
    onVolver: () -> Unit = {},
    onNuevoMovimiento: (String) -> Unit = {},
    stockViewModel: StockViewModel = viewModel()
) {

    val movimientos by stockViewModel.movimientos
        .collectAsStateWithLifecycle()

    val totalUnidades by stockViewModel.totalUnidades
        .collectAsStateWithLifecycle()

    val valorInventario by stockViewModel.valorInventario
        .collectAsStateWithLifecycle()

    val valorVenta by stockViewModel.valorVenta
        .collectAsStateWithLifecycle()

    val gananciaPotencial by stockViewModel.gananciaPotencial
        .collectAsStateWithLifecycle()

    val totalIngresos by stockViewModel.totalIngresos
        .collectAsStateWithLifecycle()

    val totalEgresos by stockViewModel.totalEgresos
        .collectAsStateWithLifecycle()

    val totalMovimientos by stockViewModel.totalMovimientos
        .collectAsStateWithLifecycle()

    val stockBajo by stockViewModel.productosStockBajo
        .collectAsStateWithLifecycle()

    val sinStock by stockViewModel.productosSinStock
        .collectAsStateWithLifecycle()

    val busqueda by stockViewModel.busqueda
        .collectAsStateWithLifecycle()

    val filtroTipo by stockViewModel.filtroTipo
        .collectAsStateWithLifecycle()

    val filtroProducto by stockViewModel.filtroProducto
        .collectAsStateWithLifecycle()

    val error by stockViewModel.error
        .collectAsStateWithLifecycle()

    val mensaje by stockViewModel.mensaje
        .collectAsStateWithLifecycle()

    val guardando by stockViewModel.guardando
        .collectAsStateWithLifecycle()

    var mostrarAlertas by remember {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // =================================================
    // NOTIFICACIONES
    // =================================================

    LaunchedEffect(error) {

        error?.let {

            snackbarHostState.showSnackbar(it)

            stockViewModel.limpiarError()
        }
    }

    LaunchedEffect(mensaje) {

        mensaje?.let {

            snackbarHostState.showSnackbar(it)

            stockViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        containerColor = FondoStock,

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }

    ) { padding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 24.dp
            ),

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
                        Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = onVolver
                    ) {

                        Text(
                            text = "‹",
                            fontSize = 34.sp,
                            color = VerdeStock
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Stock",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeStock
                        )

                        Text(
                            text = "Administrá tus existencias",
                            fontSize = 13.sp,
                            color = GrisStock
                        )
                    }

                    Text(
                        text = "📦",
                        fontSize = 32.sp
                    )
                }
            }

            // =========================================
            // ESTADÍSTICAS PRINCIPALES
            // =========================================

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    TarjetaIndicadorStock(

                        titulo = "Total unidades",

                        valor = totalUnidades.toString(),

                        icono = "📦",

                        color = VerdeStock,

                        modifier = Modifier.weight(1f)
                    )

                    TarjetaIndicadorStock(

                        titulo = "Stock bajo",

                        valor = stockBajo.size.toString(),

                        icono = "⚠️",

                        color = NaranjaStock,

                        modifier = Modifier.weight(1f),

                        onClick = {
                            mostrarAlertas = true
                        }
                    )
                }
            }

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    TarjetaIndicadorStock(

                        titulo = "Unidades ingresadas",

                        valor = totalIngresos.toString(),

                        icono = "↙",

                        color = VerdeStock,

                        modifier = Modifier.weight(1f)
                    )

                    TarjetaIndicadorStock(

                        titulo = "Unidades retiradas",

                        valor = totalEgresos.toString(),

                        icono = "↗",

                        color = RojoStock,

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // =========================================
            // VALORACIÓN ECONÓMICA
            // =========================================

            item {

                Text(
                    text = "Valoración del inventario",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeStock
                )
            }

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    TarjetaIndicadorStock(

                        titulo = "Valor al costo",

                        valor = formatearDineroStock(
                            valorInventario
                        ),

                        icono = "💰",

                        color = VerdeStock,

                        modifier = Modifier.weight(1f),

                        importe = true
                    )

                    TarjetaIndicadorStock(

                        titulo = "Valor de venta",

                        valor = formatearDineroStock(
                            valorVenta
                        ),

                        icono = "🏷️",

                        color = AzulStock,

                        modifier = Modifier.weight(1f),

                        importe = true
                    )
                }
            }

            // =========================================
            // GANANCIA POTENCIAL
            // =========================================

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = VerdeClaroStock
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(
                            text = "Ganancia potencial bruta",
                            fontSize = 13.sp,
                            color = VerdeStock
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = formatearDineroStock(
                                gananciaPotencial
                            ),

                            fontSize = 27.sp,

                            fontWeight = FontWeight.Bold,

                            color = if (gananciaPotencial >= 0) {
                                VerdeStock
                            } else {
                                RojoStock
                            }
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "Si se vende todo el inventario, " +
                                    "antes de descontar otros gastos.",

                            fontSize = 12.sp,

                            color = VerdeStock
                        )
                    }
                }
            }

            // =========================================
            // ALERTAS DE INVENTARIO
            // =========================================

            if (sinStock.isNotEmpty()) {

                item {

                    Card(
                        onClick = {
                            mostrarAlertas = true
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(14.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = RojoClaroStock
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = "⚠️",
                                fontSize = 24.sp
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = "${sinStock.size} productos sin stock",

                                    fontSize = 14.sp,

                                    fontWeight =
                                        FontWeight.SemiBold,

                                    color = RojoStock
                                )

                                Text(
                                    text = "Revisá las existencias",
                                    fontSize = 12.sp,
                                    color = RojoStock
                                )
                            }

                            Text(
                                text = "›",
                                fontSize = 25.sp,
                                color = RojoStock
                            )
                        }
                    }
                }
            }

            // =========================================
            // ACCIONES RÁPIDAS
            // =========================================

            item {

                Text(
                    text = "Nuevo movimiento",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeStock
                )
            }

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    AccionStock(

                        titulo = "Ingreso",

                        icono = "↙",

                        color = VerdeStock,

                        fondo = VerdeClaroStock,

                        modifier = Modifier.weight(1f),

                        habilitado = !guardando,

                        onClick = {

                            onNuevoMovimiento(
                                TipoMovimientoStock.INGRESO
                            )
                        }
                    )

                    AccionStock(

                        titulo = "Egreso",

                        icono = "↗",

                        color = RojoStock,

                        fondo = RojoClaroStock,

                        modifier = Modifier.weight(1f),

                        habilitado = !guardando,

                        onClick = {

                            onNuevoMovimiento(
                                TipoMovimientoStock.EGRESO
                            )
                        }
                    )

                    AccionStock(

                        titulo = "Ajuste",

                        icono = "⚙",

                        color = NaranjaStock,

                        fondo = NaranjaClaroStock,

                        modifier = Modifier.weight(1f),

                        habilitado = !guardando,

                        onClick = {

                            onNuevoMovimiento(
                                TipoMovimientoStock.AJUSTE
                            )
                        }
                    )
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

                    Text(
                        text = "Historial de movimientos",

                        fontSize = 18.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeStock,

                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = totalMovimientos.toString(),

                        fontSize = 13.sp,

                        fontWeight = FontWeight.SemiBold,

                        color = VerdeStock,

                        modifier = Modifier
                            .background(
                                VerdeClaroStock,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            )
                    )
                }
            }

            // =========================================
            // BUSCADOR
            // =========================================

            item {

                OutlinedTextField(

                    value = busqueda,

                    onValueChange = {
                        stockViewModel.cambiarBusqueda(it)
                    },

                    modifier = Modifier.fillMaxWidth(),

                    placeholder = {

                        Text(
                            text = "Buscar movimientos...",
                            color = GrisStock
                        )
                    },

                    leadingIcon = {
                        Text("🔍")
                    },

                    trailingIcon = {

                        if (busqueda.isNotBlank()) {

                            TextButton(
                                onClick = {

                                    stockViewModel
                                        .cambiarBusqueda("")
                                }
                            ) {

                                Text(
                                    text = "×",
                                    color = VerdeStock,
                                    fontSize = 22.sp
                                )
                            }
                        }
                    },

                    singleLine = true,

                    shape = RoundedCornerShape(14.dp),

                    colors = OutlinedTextFieldDefaults.colors(

                        focusedBorderColor = VerdeStock,

                        unfocusedBorderColor =
                            Color(0xFFE7E5E4),

                        focusedContainerColor = Color.White,

                        unfocusedContainerColor = Color.White,

                        focusedTextColor = VerdeStock,

                        unfocusedTextColor = VerdeStock,

                        cursorColor = VerdeStock
                    )
                )
            }

            // =========================================
            // FILTROS
            // =========================================

            item {

                val filtros = listOf(

                    "TODOS" to "Todos",

                    TipoMovimientoStock.INGRESO to "Ingresos",

                    TipoMovimientoStock.EGRESO to "Egresos",

                    TipoMovimientoStock.AJUSTE to "Ajustes",

                    TipoMovimientoStock.INICIAL to "Inicial",

                    TipoMovimientoStock.VENTA to "Ventas",

                    TipoMovimientoStock.COMPRA to "Compras",

                    TipoMovimientoStock.DEVOLUCION to "Devoluciones"
                )

                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    items(filtros) { filtro ->

                        FilterChip(

                            selected =
                                filtroTipo == filtro.first,

                            onClick = {

                                stockViewModel
                                    .cambiarFiltroTipo(
                                        filtro.first
                                    )
                            },

                            label = {
                                Text(filtro.second)
                            },

                            colors = FilterChipDefaults
                                .filterChipColors(

                                    containerColor =
                                        Color.White,

                                    labelColor = GrisStock,

                                    selectedContainerColor =
                                        VerdeStock,

                                    selectedLabelColor =
                                        Color.White
                                )
                        )
                    }
                }
            }

            // =========================================
            // RESULTADOS Y LIMPIAR FILTROS
            // =========================================

            if (
                busqueda.isNotBlank() ||
                filtroTipo != "TODOS" ||
                filtroProducto != null
            ) {

                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "${movimientos.size} resultados",

                            fontSize = 12.sp,

                            color = GrisStock,

                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                stockViewModel.limpiarFiltros()
                            }
                        ) {

                            Text(
                                text = "Limpiar filtros",
                                color = VerdeStock
                            )
                        }
                    }
                }
            }

            // =========================================
            // LISTADO DE MOVIMIENTOS
            // =========================================

            if (movimientos.isEmpty()) {

                item {

                    EstadoVacioStock(

                        filtrando =
                            busqueda.isNotBlank() ||
                                    filtroTipo != "TODOS" ||
                                    filtroProducto != null,

                        onNuevoMovimiento = {

                            onNuevoMovimiento(
                                TipoMovimientoStock.INGRESO
                            )
                        },

                        onLimpiarFiltros = {

                            stockViewModel.limpiarFiltros()
                        }
                    )
                }

            } else {

                items(

                    items = movimientos,

                    key = { it.id }

                ) { movimiento ->

                    TarjetaMovimientoStock(
                        movimiento = movimiento
                    )
                }
            }
        }
    }

    // =================================================
    // DIÁLOGO DE ALERTAS
    // =================================================

    if (mostrarAlertas) {

        AlertDialog(

            onDismissRequest = {
                mostrarAlertas = false
            },

            title = {

                Text(
                    text = "Alertas de inventario",
                    color = VerdeStock
                )
            },

            text = {

                if (stockBajo.isEmpty()) {

                    Text(
                        text = "Todos los productos tienen " +
                                "existencias por encima del mínimo.",

                        color = GrisStock
                    )

                } else {

                    LazyColumn(

                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        items(
                            items = stockBajo,
                            key = { it.id }
                        ) { producto ->

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (producto.stock == 0) {
                                            RojoClaroStock
                                        } else {
                                            NaranjaClaroStock
                                        },

                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(12.dp)
                            ) {

                                Text(
                                    text = producto.nombre,

                                    fontWeight =
                                        FontWeight.SemiBold,

                                    color = VerdeStock
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text = if (producto.stock == 0) {

                                        "Sin stock"

                                    } else {

                                        "Disponible: ${producto.stock} u."
                                    },

                                    fontSize = 12.sp,

                                    color = if (producto.stock == 0) {
                                        RojoStock
                                    } else {
                                        NaranjaStock
                                    }
                                )

                                Text(
                                    text = "Stock mínimo: ${producto.stockMinimo}",

                                    fontSize = 12.sp,

                                    color = GrisStock
                                )
                            }
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        mostrarAlertas = false
                    }
                ) {

                    Text(
                        text = "Cerrar",
                        color = VerdeStock
                    )
                }
            },

            containerColor = Color.White
        )
    }
}

// =====================================================
// TARJETA DE INDICADOR
// =====================================================

@Composable
private fun TarjetaIndicadorStock(
    titulo: String,
    valor: String,
    icono: String,
    color: Color,
    modifier: Modifier = Modifier,
    importe: Boolean = false,
    onClick: (() -> Unit)? = null
) {

    if (onClick != null) {

        Card(
            onClick = onClick,

            modifier = modifier,

            shape = RoundedCornerShape(16.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            ContenidoIndicadorStock(
                titulo = titulo,
                valor = valor,
                icono = icono,
                color = color,
                importe = importe
            )
        }

    } else {

        Card(
            modifier = modifier,

            shape = RoundedCornerShape(16.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            ContenidoIndicadorStock(
                titulo = titulo,
                valor = valor,
                icono = icono,
                color = color,
                importe = importe
            )
        }
    }
}

@Composable
private fun ContenidoIndicadorStock(
    titulo: String,
    valor: String,
    icono: String,
    color: Color,
    importe: Boolean
) {

    Column(
        modifier = Modifier.padding(14.dp)
    ) {

        Text(
            text = icono,
            fontSize = 24.sp,
            color = color
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = titulo,
            fontSize = 12.sp,
            color = GrisStock
        )

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(
            text = valor,

            fontSize = if (importe) {
                19.sp
            } else {
                27.sp
            },

            fontWeight = FontWeight.Bold,

            color = color
        )
    }
}

// =====================================================
// ACCIÓN RÁPIDA
// =====================================================

@Composable
private fun AccionStock(
    titulo: String,
    icono: String,
    color: Color,
    fondo: Color,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    onClick: () -> Unit
) {

    Card(

        onClick = onClick,

        enabled = habilitado,

        modifier = modifier,

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = fondo
        )

    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 8.dp,
                    vertical = 18.dp
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = icono,

                fontSize = 30.sp,

                fontWeight = FontWeight.Bold,

                color = color
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = titulo,

                fontSize = 13.sp,

                fontWeight = FontWeight.SemiBold,

                color = color
            )
        }
    }
}

// =====================================================
// TARJETA DE MOVIMIENTO
// =====================================================

@Composable
private fun TarjetaMovimientoStock(
    movimiento: MovimientoStock
) {

    val diferencia =
        movimiento.stockPosterior.toLong() -
                movimiento.stockAnterior.toLong()

    val color = when {

        diferencia > 0 -> VerdeStock

        diferencia < 0 -> RojoStock

        else -> GrisStock
    }

    val fondo = when (movimiento.tipo) {

        TipoMovimientoStock.AJUSTE ->
            NaranjaClaroStock

        TipoMovimientoStock.INICIAL ->
            AzulClaroStock

        else -> {

            if (diferencia >= 0) {
                VerdeClaroStock
            } else {
                RojoClaroStock
            }
        }
    }

    val icono = when (movimiento.tipo) {

        TipoMovimientoStock.INGRESO -> "↙"

        TipoMovimientoStock.EGRESO -> "↗"

        TipoMovimientoStock.AJUSTE -> "⚙"

        TipoMovimientoStock.INICIAL -> "📦"

        TipoMovimientoStock.VENTA -> "🛒"

        TipoMovimientoStock.COMPRA -> "📥"

        TipoMovimientoStock.DEVOLUCION -> "↩"

        else -> "📋"
    }

    val cantidadTexto = if (diferencia > 0) {

        "+$diferencia"

    } else {

        diferencia.toString()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            fondo,
                            RoundedCornerShape(12.dp)
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = icono,
                        fontSize = 24.sp,
                        color = color
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = movimiento.productoNombre,

                        fontSize = 15.sp,

                        fontWeight = FontWeight.SemiBold,

                        color = VerdeStock
                    )

                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        text = nombreTipoMovimiento(
                            movimiento.tipo
                        ),

                        fontSize = 12.sp,

                        color = GrisStock
                    )

                    Text(
                        text = formatearFechaStock(
                            movimiento.fecha
                        ),

                        fontSize = 11.sp,

                        color = GrisStock
                    )
                }

                Text(
                    text = "$cantidadTexto u.",

                    fontSize = 19.sp,

                    fontWeight = FontWeight.Bold,

                    color = color
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            HorizontalDivider(
                color = Color(0xFFF0EFEB)
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Stock anterior",
                    fontSize = 12.sp,
                    color = GrisStock
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = movimiento.stockAnterior.toString(),

                    fontSize = 13.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = VerdeStock
                )
            }

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Stock posterior",
                    fontSize = 12.sp,
                    color = GrisStock
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = movimiento.stockPosterior.toString(),

                    fontSize = 13.sp,

                    fontWeight = FontWeight.Bold,

                    color = color
                )
            }

            if (movimiento.motivo.isNotBlank()) {

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = "Motivo: ${movimiento.motivo}",

                    fontSize = 12.sp,

                    color = GrisStock
                )
            }

            if (movimiento.observaciones.isNotBlank()) {

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = movimiento.observaciones,

                    fontSize = 12.sp,

                    color = GrisStock
                )
            }
        }
    }
}

// =====================================================
// ESTADO VACÍO
// =====================================================

@Composable
private fun EstadoVacioStock(
    filtrando: Boolean,
    onNuevoMovimiento: () -> Unit,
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
                .padding(28.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(
                        VerdeClaroStock,
                        RoundedCornerShape(24.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = if (filtrando) {
                        "🔍"
                    } else {
                        "📋"
                    },

                    fontSize = 34.sp
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = if (filtrando) {

                    "No encontramos movimientos"

                } else {

                    "Todavía no hay movimientos"
                },

                fontSize = 18.sp,

                fontWeight = FontWeight.Bold,

                color = VerdeStock,

                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = if (filtrando) {

                    "Probá modificando los filtros de búsqueda."

                } else {

                    "Registrá tu primer movimiento para " +
                            "comenzar a controlar el inventario."
                },

                fontSize = 13.sp,

                color = GrisStock,

                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Button(

                onClick = if (filtrando) {

                    onLimpiarFiltros

                } else {

                    onNuevoMovimiento
                },

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeStock,
                    contentColor = Color.White
                )
            ) {

                Text(
                    text = if (filtrando) {

                        "Limpiar filtros"

                    } else {

                        "+ Nuevo movimiento"
                    }
                )
            }
        }
    }
}

// =====================================================
// NOMBRES DE MOVIMIENTOS
// =====================================================

private fun nombreTipoMovimiento(
    tipo: String
): String {

    return when (tipo) {

        TipoMovimientoStock.INGRESO ->
            "Ingreso de stock"

        TipoMovimientoStock.EGRESO ->
            "Egreso de stock"

        TipoMovimientoStock.AJUSTE ->
            "Ajuste de inventario"

        TipoMovimientoStock.INICIAL ->
            "Stock inicial"

        TipoMovimientoStock.VENTA ->
            "Venta"

        TipoMovimientoStock.COMPRA ->
            "Compra"

        TipoMovimientoStock.DEVOLUCION ->
            "Devolución"

        else -> tipo
    }
}

// =====================================================
// FORMATEAR DINERO
// =====================================================

private fun formatearDineroStock(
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

private fun formatearFechaStock(
    fecha: Long
): String {

    val formato = SimpleDateFormat(
        "dd/MM/yyyy · HH:mm",
        Locale.forLanguageTag("es-AR")
    )

    return formato.format(Date(fecha))
}
