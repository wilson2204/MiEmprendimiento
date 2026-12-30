
package com.miemprendimiento.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.Venta
import com.miemprendimiento.app.data.entities.EstadoVenta
import com.miemprendimiento.app.viewmodel.ProductoViewModel
import com.miemprendimiento.app.viewmodel.StockViewModel
import com.miemprendimiento.app.viewmodel.VentaViewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// =====================================================
// COLORES
// =====================================================

private val FondoDashboard = Color(0xFFF8F6F0)
private val VerdeDashboard = Color(0xFF344E41)
private val VerdeClaroDashboard = Color(0xFFE5EBDD)
private val GrisDashboard = Color(0xFF78716C)
private val BordeDashboard = Color(0xFFE7E5E4)

private val RojoDashboard = Color(0xFFB91C1C)
private val RojoClaroDashboard = Color(0xFFFEE2E2)

private val NaranjaDashboard = Color(0xFFB7791F)
private val NaranjaClaroDashboard = Color(0xFFFEF3C7)

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@Composable
fun DashboardScreen(

    onNuevaVenta: () -> Unit = {},

    onNuevoProducto: () -> Unit = {},

    onIngresarStock: () -> Unit = {},

    onRegistrarGasto: () -> Unit = {},

    onVerVentas: () -> Unit = {},

    onVerStock: () -> Unit = {},

    onVerVenta: (Long) -> Unit = {},

    productoViewModel: ProductoViewModel = viewModel(),

    stockViewModel: StockViewModel = viewModel(),

    ventaViewModel: VentaViewModel = viewModel()

) {

    // =================================================
    // ESTADÍSTICAS DE VENTAS
    // =================================================

    val ventasHoy by ventaViewModel.estadisticasHoy
        .collectAsStateWithLifecycle()

    val ventasMes by ventaViewModel.estadisticasMes
        .collectAsStateWithLifecycle()

    val ultimasVentas by ventaViewModel.ultimasVentas
        .collectAsStateWithLifecycle()

    // =================================================
    // PRODUCTOS
    // =================================================

    val totalProductos by productoViewModel.totalProductos
        .collectAsStateWithLifecycle()

    // =================================================
    // INVENTARIO
    // =================================================

    val totalUnidades by stockViewModel.totalUnidades
        .collectAsStateWithLifecycle()

    val valorInventario by stockViewModel.valorInventario
        .collectAsStateWithLifecycle()

    val valorVenta by stockViewModel.valorVenta
        .collectAsStateWithLifecycle()

    val gananciaPotencial by stockViewModel.gananciaPotencial
        .collectAsStateWithLifecycle()

    val productosStockBajo by stockViewModel.productosStockBajo
        .collectAsStateWithLifecycle()

    val productosSinStock by stockViewModel.productosSinStock
        .collectAsStateWithLifecycle()

    // Evitar contar dos veces los productos sin stock.

    val stockBajo = productosStockBajo.filter {
        it.stock > 0
    }

    // =================================================
    // ACTUALIZAR PERÍODOS
    // =================================================

    LaunchedEffect(Unit) {

        ventaViewModel.actualizarRangos()
    }

    // =================================================
    // CONTENIDO PRINCIPAL
    // =================================================

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(FondoDashboard),

        contentPadding = PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)

    ) {

        // =============================================
        // ENCABEZADO
        // =============================================

        item {

            EncabezadoDashboard()
        }

        // =============================================
        // VENTAS DEL DÍA
        // =============================================

        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(22.dp),

                colors = CardDefaults.cardColors(

                    containerColor = VerdeDashboard
                )

            ) {

                Column(

                    modifier = Modifier.padding(22.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Text(

                            text = "Ventas de hoy",

                            modifier = Modifier.weight(1f),

                            fontSize = 15.sp,

                            color = VerdeClaroDashboard
                        )

                        Text(

                            text = "💰",

                            fontSize = 28.sp
                        )
                    }

                    Text(

                        text = dineroDashboard(
                            ventasHoy.totalVentas
                        ),

                        fontSize = 34.sp,

                        fontWeight = FontWeight.Bold,

                        color = Color.White
                    )

                    Text(

                        text = "${ventasHoy.cantidadVentas} " +
                                "operaciones realizadas",

                        fontSize = 12.sp,

                        color = VerdeClaroDashboard
                    )

                    HorizontalDivider(

                        color = Color.White.copy(
                            alpha = 0.20f
                        )
                    )

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(16.dp)

                    ) {

                        Column(

                            modifier = Modifier.weight(1f)

                        ) {

                            Text(

                                text = "Ganancia bruta",

                                fontSize = 11.sp,

                                color = VerdeClaroDashboard
                            )

                            Text(

                                text = dineroDashboard(
                                    ventasHoy.ganancia
                                ),

                                fontSize = 19.sp,

                                fontWeight = FontWeight.Bold,

                                color = if (
                                    ventasHoy.ganancia >= 0L
                                ) {

                                    Color.White

                                } else {

                                    Color(0xFFFECACA)
                                }
                            )
                        }

                        Column(

                            modifier = Modifier.weight(1f)

                        ) {

                            Text(

                                text = "Unidades vendidas",

                                fontSize = 11.sp,

                                color = VerdeClaroDashboard
                            )

                            Text(

                                text = ventasHoy.unidadesVendidas
                                    .toString(),

                                fontSize = 19.sp,

                                fontWeight = FontWeight.Bold,

                                color = Color.White
                            )
                        }
                    }

                    TextButton(

                        onClick = onVerVentas,

                        modifier = Modifier.align(
                            Alignment.End
                        )

                    ) {

                        Text(

                            text = "Ver ventas ›",

                            color = Color.White,

                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // =============================================
        // RESUMEN DEL MES
        // =============================================

        item {

            TituloSeccionDashboard(
                titulo = "Resumen del mes"
            )
        }

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                TarjetaIndicadorDashboard(

                    titulo = "Ventas del mes",

                    valor = dineroDashboard(
                        ventasMes.totalVentas
                    ),

                    icono = "💵",

                    modifier = Modifier.weight(1f)
                )

                TarjetaIndicadorDashboard(

                    titulo = "Ganancia bruta",

                    valor = dineroDashboard(
                        ventasMes.ganancia
                    ),

                    icono = "📈",

                    color = if (
                        ventasMes.ganancia >= 0L
                    ) {

                        VerdeDashboard

                    } else {

                        RojoDashboard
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

                TarjetaIndicadorDashboard(

                    titulo = "Operaciones del mes",

                    valor = ventasMes.cantidadVentas
                        .toString(),

                    icono = "🧾",

                    modifier = Modifier.weight(1f)
                )

                TarjetaIndicadorDashboard(

                    titulo = "Ticket promedio",

                    valor = dineroDashboard(
                        ventasMes.ticketPromedio
                    ),

                    icono = "📊",

                    modifier = Modifier.weight(1f)
                )
            }
        }

        // =============================================
        // INVENTARIO ACTUAL
        // =============================================

        item {

            TituloSeccionDashboard(

                titulo = "Inventario actual",

                accion = "Ver stock",

                onAccion = onVerStock
            )
        }

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                TarjetaIndicadorDashboard(

                    titulo = "Productos activos",

                    valor = totalProductos.toString(),

                    icono = "📦",

                    modifier = Modifier.weight(1f)
                )

                TarjetaIndicadorDashboard(

                    titulo = "Unidades en stock",

                    valor = totalUnidades.toString(),

                    icono = "📋",

                    modifier = Modifier.weight(1f)
                )
            }
        }

        // =============================================
        // ACCESOS RÁPIDOS
        // =============================================

        item {

            TituloSeccionDashboard(
                titulo = "Accesos rápidos"
            )
        }

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                AccesoRapidoDashboard(

                    titulo = "Nueva venta",

                    icono = "🛒",

                    modifier = Modifier.weight(1f),

                    onClick = onNuevaVenta
                )

                AccesoRapidoDashboard(

                    titulo = "Nuevo producto",

                    icono = "📦",

                    modifier = Modifier.weight(1f),

                    onClick = onNuevoProducto
                )
            }
        }

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                AccesoRapidoDashboard(

                    titulo = "Ingresar stock",

                    icono = "📥",

                    modifier = Modifier.weight(1f),

                    onClick = onIngresarStock
                )

                AccesoRapidoDashboard(

                    titulo = "Registrar gasto",

                    icono = "💸",

                    modifier = Modifier.weight(1f),

                    habilitado = false,

                    onClick = onRegistrarGasto
                )
            }
        }

        // =============================================
        // ALERTAS DE INVENTARIO
        // =============================================

        item {

            TituloSeccionDashboard(

                titulo = "Alertas de inventario"
            )
        }

        if (
            stockBajo.isEmpty() &&
            productosSinStock.isEmpty()
        ) {

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(14.dp),

                    colors = CardDefaults.cardColors(

                        containerColor = VerdeClaroDashboard
                    )

                ) {

                    Row(

                        modifier = Modifier.padding(16.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Text(

                            text = "✓",

                            fontSize = 28.sp,

                            color = VerdeDashboard
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {

                            Text(

                                text = if (
                                    totalProductos == 0
                                ) {

                                    "Todavía no hay productos"

                                } else {

                                    "Inventario al día"
                                },

                                fontWeight = FontWeight.Bold,

                                color = VerdeDashboard
                            )

                            Text(

                                text = if (
                                    totalProductos == 0
                                ) {

                                    "Agregá productos para comenzar."

                                } else {

                                    "No hay alertas de stock."
                                },

                                fontSize = 12.sp,

                                color = GrisDashboard
                            )
                        }
                    }
                }
            }
        }

        if (stockBajo.isNotEmpty()) {

            item {

                AlertaInventarioDashboard(

                    titulo = "${stockBajo.size} " +
                            "productos con stock bajo",

                    productos = stockBajo,

                    icono = "⚠",

                    color = NaranjaDashboard,

                    fondo = NaranjaClaroDashboard,

                    onClick = onVerStock
                )
            }
        }

        if (productosSinStock.isNotEmpty()) {

            item {

                AlertaInventarioDashboard(

                    titulo = "${productosSinStock.size} " +
                            "productos sin stock",

                    productos = productosSinStock,

                    icono = "!",

                    color = RojoDashboard,

                    fondo = RojoClaroDashboard,

                    onClick = onVerStock
                )
            }
        }

        // =============================================
        // VALOR DEL INVENTARIO
        // =============================================

        item {

            TituloSeccionDashboard(
                titulo = "Valor del inventario"
            )
        }

        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(

                    containerColor = Color.White
                )

            ) {

                Column(

                    modifier = Modifier.padding(18.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)

                ) {

                    FilaImporteDashboard(

                        titulo = "Capital invertido",

                        valor = dineroDashboard(
                            valorInventario
                        )
                    )

                    FilaImporteDashboard(

                        titulo = "Valor de venta potencial",

                        valor = dineroDashboard(
                            valorVenta
                        )
                    )

                    HorizontalDivider(

                        color = BordeDashboard
                    )

                    Text(

                        text = "Ganancia potencial",

                        fontSize = 13.sp,

                        color = GrisDashboard
                    )

                    Text(

                        text = dineroDashboard(
                            gananciaPotencial
                        ),

                        fontSize = 28.sp,

                        fontWeight = FontWeight.Bold,

                        color = if (
                            gananciaPotencial >= 0L
                        ) {

                            VerdeDashboard

                        } else {

                            RojoDashboard
                        }
                    )

                    Text(

                        text = "Estimación si se vende todo el stock " +
                                "a los precios actuales, sin descuentos.",

                        fontSize = 11.sp,

                        color = GrisDashboard
                    )
                }
            }
        }

        // =============================================
        // ÚLTIMAS VENTAS
        // =============================================

        item {

            TituloSeccionDashboard(

                titulo = "Últimas ventas",

                accion = "Ver todas",

                onAccion = onVerVentas
            )
        }

        if (ultimasVentas.isEmpty()) {

            item {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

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
                            Arrangement.spacedBy(8.dp)

                    ) {

                        Text(

                            text = "🧾",

                            fontSize = 36.sp
                        )

                        Text(

                            text = "Todavía no hay ventas",

                            fontWeight = FontWeight.Bold,

                            color = VerdeDashboard
                        )

                        TextButton(

                            onClick = onNuevaVenta

                        ) {

                            Text(

                                text = "Registrar primera venta",

                                color = VerdeDashboard
                            )
                        }
                    }
                }
            }

        } else {

            items(

                items = ultimasVentas.take(5),

                key = { it.id }

            ) { venta ->

                TarjetaVentaRecienteDashboard(

                    venta = venta,

                    onClick = {

                        onVerVenta(venta.id)
                    }
                )
            }
        }

        // =============================================
        // ESTADO LOCAL
        // =============================================

        item {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                Text(

                    text = "MiEmprendimiento",

                    fontWeight = FontWeight.SemiBold,

                    color = VerdeDashboard
                )

                Text(

                    text = "Tus datos permanecen en tu dispositivo",

                    fontSize = 11.sp,

                    color = GrisDashboard
                )

                Text(

                    text = "● Modo local",

                    fontSize = 11.sp,

                    color = VerdeDashboard
                )
            }
        }
    }
}

// =====================================================
// ENCABEZADO
// =====================================================

@Composable
private fun EncabezadoDashboard() {

    val fecha = LocalDate.now().format(

        DateTimeFormatter.ofPattern(

            "EEEE d 'de' MMMM",

            Locale.forLanguageTag("es-AR")
        )
    ).replaceFirstChar {

        it.uppercase()
    }

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        Column(

            modifier = Modifier.weight(1f)

        ) {

            Text(

                text = fecha,

                fontSize = 12.sp,

                color = GrisDashboard
            )

            Spacer(Modifier.height(4.dp))

            Text(

                text = "MiEmprendimiento",

                fontSize = 25.sp,

                fontWeight = FontWeight.Bold,

                color = VerdeDashboard
            )

            Text(

                text = "Tu negocio, en un solo lugar.",

                fontSize = 12.sp,

                color = GrisDashboard
            )
        }

        Box(

            modifier = Modifier
                .size(54.dp)
                .background(

                    VerdeClaroDashboard,

                    RoundedCornerShape(18.dp)
                ),

            contentAlignment = Alignment.Center

        ) {

            Text(

                text = "🌿",

                fontSize = 30.sp
            )
        }
    }
}

// =====================================================
// TÍTULO DE SECCIÓN
// =====================================================

@Composable
private fun TituloSeccionDashboard(

    titulo: String,

    accion: String? = null,

    onAccion: () -> Unit = {}

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        Text(

            text = titulo,

            modifier = Modifier.weight(1f),

            fontSize = 19.sp,

            fontWeight = FontWeight.Bold,

            color = VerdeDashboard
        )

        if (accion != null) {

            TextButton(

                onClick = onAccion

            ) {

                Text(

                    text = "$accion ›",

                    fontSize = 12.sp,

                    color = VerdeDashboard
                )
            }
        }
    }
}

// =====================================================
// TARJETA DE INDICADOR
// =====================================================

@Composable
private fun TarjetaIndicadorDashboard(

    titulo: String,

    valor: String,

    icono: String,

    modifier: Modifier = Modifier,

    color: Color = VerdeDashboard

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
                Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = icono,

                fontSize = 25.sp
            )

            Text(

                text = titulo,

                fontSize = 12.sp,

                color = GrisDashboard
            )

            Text(

                text = valor,

                fontSize = 20.sp,

                fontWeight = FontWeight.Bold,

                color = color
            )
        }
    }
}

// =====================================================
// ACCESO RÁPIDO
// =====================================================

@Composable
private fun AccesoRapidoDashboard(

    titulo: String,

    icono: String,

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

            containerColor = VerdeClaroDashboard,

            disabledContainerColor = Color(0xFFF0EFEB)
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 110.dp)
                .padding(16.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = icono,

                fontSize = 30.sp
            )

            Text(

                text = titulo,

                fontSize = 13.sp,

                fontWeight = FontWeight.SemiBold,

                color = if (habilitado) {

                    VerdeDashboard

                } else {

                    GrisDashboard
                }
            )

            if (!habilitado) {

                Text(

                    text = "Próximamente",

                    fontSize = 10.sp,

                    color = GrisDashboard
                )
            }
        }
    }
}

// =====================================================
// ALERTA DE INVENTARIO
// =====================================================

@Composable
private fun AlertaInventarioDashboard(

    titulo: String,

    productos: List<Producto>,

    icono: String,

    color: Color,

    fondo: Color,

    onClick: () -> Unit

) {

    Card(

        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(

            containerColor = fondo
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = icono,

                    fontSize = 25.sp,

                    color = color
                )

                Spacer(Modifier.width(10.dp))

                Text(

                    text = titulo,

                    fontSize = 14.sp,

                    fontWeight = FontWeight.Bold,

                    color = color
                )
            }

            productos.take(3).forEach { producto ->

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    Text(

                        text = producto.nombre,

                        modifier = Modifier.weight(1f),

                        fontSize = 12.sp,

                        color = color,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis
                    )

                    Text(

                        text = "${producto.stock} unidades",

                        fontSize = 12.sp,

                        fontWeight = FontWeight.SemiBold,

                        color = color
                    )
                }
            }

            if (productos.size > 3) {

                Text(

                    text = "Y ${productos.size - 3} productos más",

                    fontSize = 11.sp,

                    color = color
                )
            }

            Text(

                text = "Revisar inventario ›",

                modifier = Modifier.align(Alignment.End),

                fontSize = 12.sp,

                fontWeight = FontWeight.SemiBold,

                color = color
            )
        }
    }
}

// =====================================================
// FILA DE IMPORTE
// =====================================================

@Composable
private fun FilaImporteDashboard(

    titulo: String,

    valor: String

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp),

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        Text(

            text = titulo,

            modifier = Modifier.weight(1f),

            fontSize = 13.sp,

            color = GrisDashboard
        )

        Text(

            text = valor,

            fontSize = 15.sp,

            fontWeight = FontWeight.SemiBold,

            color = VerdeDashboard
        )
    }
}

// =====================================================
// VENTA RECIENTE
// =====================================================

@Composable
private fun TarjetaVentaRecienteDashboard(

    venta: Venta,

    onClick: () -> Unit

) {

    val anulada =
        venta.estado == EstadoVenta.ANULADA

    Card(

        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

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

                            RojoClaroDashboard

                        } else {

                            VerdeClaroDashboard
                        },

                        RoundedCornerShape(12.dp)
                    ),

                contentAlignment = Alignment.Center

            ) {

                Text(

                    text = "🧾",

                    fontSize = 23.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(

                modifier = Modifier.weight(1f)

            ) {

                Text(

                    text = "Venta #" +
                            venta.id.toString().padStart(4, '0'),

                    fontSize = 14.sp,

                    fontWeight = FontWeight.Bold,

                    color = VerdeDashboard
                )

                Text(

                    text = venta.clienteNombre,

                    fontSize = 12.sp,

                    color = GrisDashboard,

                    maxLines = 1,

                    overflow = TextOverflow.Ellipsis
                )

                Text(

                    text = fechaDashboard(venta.fecha),

                    fontSize = 10.sp,

                    color = GrisDashboard
                )
            }

            Column(

                horizontalAlignment = Alignment.End

            ) {

                Text(

                    text = dineroDashboard(venta.total),

                    fontSize = 15.sp,

                    fontWeight = FontWeight.Bold,

                    color = if (anulada) {

                        RojoDashboard

                    } else {

                        VerdeDashboard
                    },

                    textDecoration = if (anulada) {

                        TextDecoration.LineThrough

                    } else {

                        TextDecoration.None
                    }
                )

                if (anulada) {

                    Text(

                        text = "Anulada",

                        fontSize = 10.sp,

                        color = RojoDashboard
                    )
                }
            }
        }
    }
}

// =====================================================
// FORMATEAR MONEDA
// =====================================================

private fun dineroDashboard(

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

private fun fechaDashboard(

    fecha: Long

): String {

    return Instant.ofEpochMilli(fecha)

        .atZone(ZoneId.systemDefault())

        .format(

            DateTimeFormatter.ofPattern(

                "dd/MM · HH:mm"
            )
        )
}
