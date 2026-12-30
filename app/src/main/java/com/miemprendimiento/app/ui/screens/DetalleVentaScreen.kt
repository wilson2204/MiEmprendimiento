
package com.miemprendimiento.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.DetalleVenta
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

private val FondoDetalle = Color(0xFFF8F6F0)
private val VerdeDetalle = Color(0xFF344E41)
private val VerdeClaroDetalle = Color(0xFFE5EBDD)
private val GrisDetalle = Color(0xFF78716C)
private val RojoDetalle = Color(0xFFB91C1C)
private val RojoClaroDetalle = Color(0xFFFEE2E2)
private val BordeDetalle = Color(0xFFE7E5E4)

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@Composable
fun DetalleVentaScreen(
    ventaId: Long,
    onVolver: () -> Unit = {},
    ventaViewModel: VentaViewModel = viewModel()
) {

    val ventaConDetalles by ventaViewModel.ventaSeleccionada
        .collectAsStateWithLifecycle()

    val guardando by ventaViewModel.guardando
        .collectAsStateWithLifecycle()

    val error by ventaViewModel.error
        .collectAsStateWithLifecycle()

    val mensaje by ventaViewModel.mensaje
        .collectAsStateWithLifecycle()

    var mostrarAnulacion by rememberSaveable(ventaId) {
        mutableStateOf(false)
    }

    var motivoAnulacion by rememberSaveable(ventaId) {
        mutableStateOf("")
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // =================================================
    // CARGAR VENTA
    // =================================================

    LaunchedEffect(ventaId) {
        ventaViewModel.seleccionarVenta(ventaId)
    }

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

    fun volver() {
        if (guardando) return

        ventaViewModel.limpiarVentaSeleccionada()
        onVolver()
    }

    BackHandler {
        volver()
    }

    // Evita mostrar temporalmente una venta anterior.

    val informacion = ventaConDetalles?.takeIf {
        it.venta.id == ventaId
    }

    val venta = informacion?.venta

    val anulada = venta?.estado == EstadoVenta.ANULADA

    // =================================================
    // INTERFAZ PRINCIPAL
    // =================================================

    Scaffold(
        containerColor = FondoDetalle,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // =========================================
            // ENCABEZADO
            // =========================================

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = { volver() },
                        enabled = !guardando
                    ) {
                        Text(
                            text = "‹",
                            fontSize = 36.sp,
                            color = VerdeDetalle
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Venta #" +
                                    ventaId.toString().padStart(4, '0'),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeDetalle
                        )

                        Text(
                            text = venta?.let {
                                fechaDetalleVenta(it.fecha)
                            } ?: "Detalle de operación",
                            fontSize = 12.sp,
                            color = GrisDetalle
                        )
                    }

                    Text(
                        text = "🧾",
                        fontSize = 28.sp
                    )
                }
            }

            // =========================================
            // CARGANDO
            // =========================================

            if (venta == null || informacion == null) {

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        CircularProgressIndicator(
                            color = VerdeDetalle
                        )

                        Text(
                            text = "Cargando información de la venta...",
                            color = GrisDetalle,
                            textAlign = TextAlign.Center
                        )

                        TextButton(
                            onClick = { volver() },
                            enabled = !guardando
                        ) {
                            Text(
                                text = "Volver a ventas",
                                color = VerdeDetalle
                            )
                        }
                    }
                }

            } else {

                // =====================================
                // ESTADO DE LA VENTA
                // =====================================

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (anulada) {
                                RojoClaroDetalle
                            } else {
                                VerdeClaroDetalle
                            }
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
                                text = if (anulada) "⊘" else "✓",
                                fontSize = 42.sp,
                                color = if (anulada) {
                                    RojoDetalle
                                } else {
                                    VerdeDetalle
                                }
                            )

                            Text(
                                text = if (anulada) {
                                    "Venta anulada"
                                } else {
                                    "Venta completada"
                                },
                                fontWeight = FontWeight.SemiBold,
                                color = if (anulada) {
                                    RojoDetalle
                                } else {
                                    VerdeDetalle
                                }
                            )

                            Text(
                                text = dineroDetalleVenta(venta.total),
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (anulada) {
                                    RojoDetalle
                                } else {
                                    VerdeDetalle
                                },
                                textDecoration = if (anulada) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                }
                            )

                            Text(
                                text = nombrePagoDetalle(venta.medioPago),
                                fontSize = 13.sp,
                                color = GrisDetalle
                            )

                            if (anulada) {
                                Text(
                                    text = "Operación sin efecto en los ingresos",
                                    fontSize = 12.sp,
                                    color = RojoDetalle,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // =====================================
                // INFORMACIÓN DE LA VENTA
                // =====================================

                item {
                    TarjetaSeccionDetalle(
                        titulo = "Información de la venta"
                    ) {

                        FilaDetalleVenta(
                            titulo = "Cliente",
                            valor = venta.clienteNombre
                                .ifBlank { "Consumidor final" }
                        )

                        FilaDetalleVenta(
                            titulo = "Fecha",
                            valor = fechaDetalleVenta(venta.fecha)
                        )

                        FilaDetalleVenta(
                            titulo = "Productos diferentes",
                            valor = venta.totalProductos.toString()
                        )

                        FilaDetalleVenta(
                            titulo = "Unidades vendidas",
                            valor = venta.totalUnidades.toString()
                        )

                        FilaDetalleVenta(
                            titulo = "Medio de pago",
                            valor = nombrePagoDetalle(venta.medioPago)
                        )

                        if (
                            venta.medioPago ==
                            MedioPagoVenta.EFECTIVO
                        ) {

                            HorizontalDivider(
                                color = BordeDetalle
                            )

                            FilaDetalleVenta(
                                titulo = "Monto recibido",
                                valor = dineroDetalleVenta(
                                    venta.montoRecibido ?: venta.total
                                )
                            )

                            FilaDetalleVenta(
                                titulo = "Vuelto",
                                valor = dineroDetalleVenta(venta.vuelto)
                            )
                        }
                    }
                }

                // =====================================
                // PRODUCTOS VENDIDOS
                // =====================================

                item {
                    Column {
                        Text(
                            text = "Productos vendidos",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeDetalle
                        )

                        Text(
                            text = "${informacion.detalles.size} artículos",
                            fontSize = 12.sp,
                            color = GrisDetalle
                        )
                    }
                }

                items(
                    items = informacion.detalles,
                    key = { it.id }
                ) { detalle ->

                    TarjetaProductoDetalle(
                        detalle = detalle
                    )
                }

                // =====================================
                // RESUMEN ECONÓMICO
                // =====================================

                item {
                    TarjetaSeccionDetalle(
                        titulo = "Resumen económico"
                    ) {

                        FilaDetalleVenta(
                            titulo = "Subtotal",
                            valor = dineroDetalleVenta(venta.subtotal)
                        )

                        FilaDetalleVenta(
                            titulo = "Descuento",
                            valor = "− " +
                                    dineroDetalleVenta(venta.descuento)
                        )

                        HorizontalDivider(
                            color = BordeDetalle
                        )

                        FilaDetalleVenta(
                            titulo = "Total de la venta",
                            valor = dineroDetalleVenta(venta.total),
                            destacado = true
                        )

                        HorizontalDivider(
                            color = BordeDetalle
                        )

                        FilaDetalleVenta(
                            titulo = "Costo de mercadería",
                            valor = dineroDetalleVenta(venta.costoTotal)
                        )
                    }
                }

                // =====================================
                // GANANCIA BRUTA
                // =====================================

                item {

                    val margen = if (venta.total > 0L) {
                        venta.ganancia.toDouble() /
                                venta.total.toDouble() * 100.0
                    } else {
                        null
                    }

                    val perdida = venta.ganancia < 0L

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                anulada -> BordeDetalle
                                perdida -> RojoClaroDetalle
                                else -> VerdeClaroDetalle
                            }
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = if (anulada) {
                                    "Ganancia bruta original"
                                } else {
                                    "Ganancia bruta"
                                },
                                fontSize = 13.sp,
                                color = GrisDetalle
                            )

                            Text(
                                text = dineroDetalleVenta(
                                    venta.ganancia
                                ),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    anulada -> GrisDetalle
                                    perdida -> RojoDetalle
                                    else -> VerdeDetalle
                                },
                                textDecoration = if (anulada) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                }
                            )

                            Text(
                                text = "Margen bruto: " +
                                        if (margen != null) {
                                            String.format(
                                                Locale.forLanguageTag("es-AR"),
                                                "%.2f%%",
                                                margen
                                            )
                                        } else {
                                            "No aplicable"
                                        },
                                fontSize = 13.sp,
                                color = GrisDetalle
                            )

                            if (anulada) {
                                Text(
                                    text = "Esta ganancia no se contabiliza.",
                                    fontSize = 12.sp,
                                    color = GrisDetalle
                                )
                            }

                            if (perdida && !anulada) {
                                Text(
                                    text = "La venta se realizó por debajo del costo.",
                                    fontSize = 12.sp,
                                    color = RojoDetalle
                                )
                            }
                        }
                    }
                }

                // =====================================
                // OBSERVACIONES
                // =====================================

                if (venta.observaciones.isNotBlank()) {

                    item {
                        TarjetaSeccionDetalle(
                            titulo = "Observaciones"
                        ) {
                            Text(
                                text = venta.observaciones,
                                fontSize = 14.sp,
                                color = GrisDetalle
                            )
                        }
                    }
                }

                // =====================================
                // INFORMACIÓN DE ANULACIÓN
                // =====================================

                if (anulada) {

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = RojoClaroDetalle
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {

                                Text(
                                    text = "Información de anulación",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RojoDetalle
                                )

                                FilaDetalleVenta(
                                    titulo = "Fecha de anulación",
                                    valor = venta.fechaAnulacion?.let {
                                        fechaDetalleVenta(it)
                                    } ?: "Sin información"
                                )

                                Text(
                                    text = "Motivo",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = RojoDetalle
                                )

                                Text(
                                    text = venta.motivoAnulacion
                                        .orEmpty()
                                        .ifBlank { "Sin motivo registrado" },
                                    fontSize = 14.sp,
                                    color = RojoDetalle
                                )

                                HorizontalDivider(
                                    color = RojoDetalle.copy(alpha = 0.15f)
                                )

                                Text(
                                    text = "✓ Stock restaurado",
                                    fontWeight = FontWeight.SemiBold,
                                    color = RojoDetalle
                                )

                                Text(
                                    text = "La operación se conserva en el " +
                                            "historial, pero no se incluye en " +
                                            "los ingresos ni en las ganancias.",
                                    fontSize = 12.sp,
                                    color = RojoDetalle
                                )
                            }
                        }
                    }

                } else if (
                    venta.estado == EstadoVenta.COMPLETADA
                ) {

                    // =================================
                    // BOTÓN ANULAR VENTA
                    // =================================

                    item {

                        OutlinedButton(
                            onClick = {
                                motivoAnulacion = ""
                                mostrarAnulacion = true
                            },
                            enabled = !guardando,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                RojoDetalle
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = RojoDetalle
                            )
                        ) {

                            if (guardando) {

                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = RojoDetalle
                                )

                                Spacer(Modifier.width(10.dp))

                                Text("Anulando venta...")

                            } else {

                                Text(
                                    text = "⊘ Anular venta",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Al anular la venta, las unidades " +
                                    "regresarán automáticamente al inventario.",
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 12.sp,
                            color = GrisDetalle,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // =====================================
                // VOLVER AL HISTORIAL
                // =====================================

                item {
                    Button(
                        onClick = { volver() },
                        enabled = !guardando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeDetalle
                        )
                    ) {
                        Text("Volver a ventas")
                    }
                }

                item {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    // =================================================
    // CONFIRMACIÓN DE ANULACIÓN
    // =================================================

    if (
        mostrarAnulacion &&
        venta != null &&
        venta.estado == EstadoVenta.COMPLETADA
    ) {

        AlertDialog(
            onDismissRequest = {
                if (!guardando) {
                    mostrarAnulacion = false
                }
            },
            title = {
                Text(
                    text = "¿Anular venta #${venta.id}?",
                    fontWeight = FontWeight.Bold,
                    color = RojoDetalle
                )
            },
            text = {

                Column(
                    modifier = Modifier.imePadding(),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Esta acción no se puede deshacer.",
                        fontWeight = FontWeight.SemiBold,
                        color = RojoDetalle
                    )

                    Text(
                        text = "Se devolverán ${venta.totalUnidades} " +
                                "unidades al inventario y se excluirán " +
                                "${dineroDetalleVenta(venta.total)} " +
                                "de los ingresos por ventas.",
                        fontSize = 13.sp,
                        color = GrisDetalle
                    )

                    Text(
                        text = "Si el cliente ya pagó, deberás devolverle " +
                                "el dinero manualmente.",
                        fontSize = 12.sp,
                        color = GrisDetalle
                    )

                    OutlinedTextField(
                        value = motivoAnulacion,
                        onValueChange = {
                            motivoAnulacion = it
                        },
                        label = {
                            Text("Motivo de anulación *")
                        },
                        placeholder = {
                            Text("Ej: devolución del cliente")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !guardando,
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RojoDetalle,
                            unfocusedBorderColor = BordeDetalle,
                            focusedLabelColor = RojoDetalle,
                            focusedTextColor = VerdeDetalle,
                            unfocusedTextColor = VerdeDetalle,
                            cursorColor = RojoDetalle
                        )
                    )
                }
            },
            confirmButton = {

                Button(
                    onClick = {

                        ventaViewModel.anularVenta(
                            ventaId = venta.id,
                            motivo = motivoAnulacion.trim(),
                            onSuccess = {
                                mostrarAnulacion = false
                                motivoAnulacion = ""
                            }
                        )
                    },
                    enabled =
                        motivoAnulacion.isNotBlank() &&
                                !guardando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RojoDetalle
                    )
                ) {

                    if (guardando) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                    } else {
                        Text("Confirmar anulación")
                    }
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        mostrarAnulacion = false
                    },
                    enabled = !guardando
                ) {
                    Text(
                        text = "Cancelar",
                        color = GrisDetalle
                    )
                }
            },
            containerColor = Color.White
        )
    }
}

// =====================================================
// TARJETA DE PRODUCTO VENDIDO
// =====================================================

@Composable
private fun TarjetaProductoDetalle(
    detalle: DetalleVenta
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            VerdeClaroDetalle,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📦",
                        fontSize = 24.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = detalle.productoNombre,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeDetalle
                    )

                    if (detalle.productoAroma.isNotBlank()) {
                        Text(
                            text = detalle.productoAroma,
                            fontSize = 12.sp,
                            color = GrisDetalle
                        )
                    }

                    if (detalle.productoPresentacion.isNotBlank()) {
                        Text(
                            text = detalle.productoPresentacion,
                            fontSize = 12.sp,
                            color = GrisDetalle
                        )
                    }

                    if (detalle.productoCodigo.isNotBlank()) {
                        Text(
                            text = "Código: ${detalle.productoCodigo}",
                            fontSize = 10.sp,
                            color = GrisDetalle
                        )
                    }
                }
            }

            HorizontalDivider(
                color = BordeDetalle
            )

            FilaDetalleVenta(
                titulo = "Cantidad",
                valor = "${detalle.cantidad} unidades"
            )

            FilaDetalleVenta(
                titulo = "Precio unitario",
                valor = dineroDetalleVenta(
                    detalle.precioUnitario
                )
            )

            FilaDetalleVenta(
                titulo = "Costo unitario",
                valor = dineroDetalleVenta(
                    detalle.costoUnitario
                )
            )

            FilaDetalleVenta(
                titulo = "Costo total",
                valor = dineroDetalleVenta(
                    detalle.costoTotal
                )
            )

            HorizontalDivider(
                color = BordeDetalle
            )

            FilaDetalleVenta(
                titulo = "Subtotal",
                valor = dineroDetalleVenta(
                    detalle.subtotal
                ),
                destacado = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Ganancia antes del descuento general",
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp,
                    color = GrisDetalle
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = dineroDetalleVenta(
                        detalle.ganancia
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = if (detalle.ganancia >= 0L) {
                        VerdeDetalle
                    } else {
                        RojoDetalle
                    }
                )
            }
        }
    }
}

// =====================================================
// TARJETA DE SECCIÓN
// =====================================================

@Composable
private fun TarjetaSeccionDetalle(
    titulo: String,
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = titulo,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeDetalle
            )

            HorizontalDivider(
                color = BordeDetalle
            )

            contenido()
        }
    }
}

// =====================================================
// FILA DE INFORMACIÓN
// =====================================================

@Composable
private fun FilaDetalleVenta(
    titulo: String,
    valor: String,
    destacado: Boolean = false
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            fontSize = if (destacado) 15.sp else 13.sp,
            fontWeight = if (destacado) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            },
            color = if (destacado) {
                VerdeDetalle
            } else {
                GrisDetalle
            }
        )

        Text(
            text = valor,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            fontSize = if (destacado) 20.sp else 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = VerdeDetalle
        )
    }
}

// =====================================================
// FORMATEAR MONEDA
// =====================================================

private fun dineroDetalleVenta(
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

private fun fechaDetalleVenta(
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

// =====================================================
// MEDIOS DE PAGO
// =====================================================

private fun nombrePagoDetalle(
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

        else -> medioPago
    }
}
