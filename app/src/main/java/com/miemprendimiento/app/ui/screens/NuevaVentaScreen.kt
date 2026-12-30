package com.miemprendimiento.app.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.MedioPagoVenta
import com.miemprendimiento.app.viewmodel.ProductoCarrito
import com.miemprendimiento.app.viewmodel.ResumenCarritoVenta
import com.miemprendimiento.app.viewmodel.VentaViewModel
import com.miemprendimiento.app.ui.components.SelectorClienteVenta
import com.miemprendimiento.app.utils.ImageManager
import kotlinx.coroutines.CancellationException
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val FondoNuevaVenta = Color(0xFFF8F6F0)
private val VerdeNuevaVenta = Color(0xFF344E41)
private val VerdeClaroNuevaVenta = Color(0xFFE5EBDD)
private val GrisNuevaVenta = Color(0xFF78716C)
private val BordeNuevaVenta = Color(0xFFE7E5E4)
private val RojoNuevaVenta = Color(0xFFB91C1C)
private val RojoClaroNuevaVenta = Color(0xFFFEE2E2)

// PANTALLA PRINCIPAL

@Composable
fun NuevaVentaScreen(
    onVolver: () -> Unit = {},
    onGuardado: (Long) -> Unit = {},
    ventaViewModel: VentaViewModel = viewModel()
) {

    val carrito by ventaViewModel.carrito.collectAsStateWithLifecycle()
    val productos by ventaViewModel.productosDisponibles.collectAsStateWithLifecycle()
    val productosFiltrados by ventaViewModel.productosFiltrados.collectAsStateWithLifecycle()
    val busquedaProducto by ventaViewModel.busquedaProducto.collectAsStateWithLifecycle()
    val resumen by ventaViewModel.resumenCarrito.collectAsStateWithLifecycle()

    val clienteId by ventaViewModel.clienteId.collectAsStateWithLifecycle()
    val clienteNombre by ventaViewModel.clienteNombre.collectAsStateWithLifecycle()

    val descuento by ventaViewModel.descuento.collectAsStateWithLifecycle()
    val medioPago by ventaViewModel.medioPago.collectAsStateWithLifecycle()
    val montoRecibido by ventaViewModel.montoRecibido.collectAsStateWithLifecycle()
    val observaciones by ventaViewModel.observaciones.collectAsStateWithLifecycle()
    val guardando by ventaViewModel.guardando.collectAsStateWithLifecycle()
    val error by ventaViewModel.error.collectAsStateWithLifecycle()

    var mostrarSelector by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrarConfirmacion by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrarSalir by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrarLimpiar by rememberSaveable {
        mutableStateOf(false)
    }

    var descuentoTexto by rememberSaveable {
        mutableStateOf(
            if (descuento == 0L) ""
            else centavosATextoVenta(descuento)
        )
    }

    var recibidoTexto by rememberSaveable {
        mutableStateOf(
            montoRecibido?.let {
                centavosATextoVenta(it)
            } ?: ""
        )
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val descuentoValido =
        descuentoTexto.isBlank() ||
                textoACentavosVenta(descuentoTexto) != null

    val recibidoValido =
        medioPago != MedioPagoVenta.EFECTIVO ||
                recibidoTexto.isBlank() ||
                textoACentavosVenta(recibidoTexto) != null

    val formularioValido =
        resumen.valido &&
                descuentoValido &&
                recibidoValido &&
                !guardando

    val hayCambios =
        carrito.isNotEmpty() ||
                clienteId != null ||
                (
                        clienteNombre.isNotBlank() &&
                                !clienteNombre.equals("Consumidor final", true)
                        ) ||
                observaciones.isNotBlank() ||
                descuentoTexto.isNotBlank() ||
                recibidoTexto.isNotBlank() ||
                medioPago != MedioPagoVenta.EFECTIVO

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            ventaViewModel.limpiarError()
        }
    }

    fun solicitarSalida() {

        if (guardando) return

        if (hayCambios) {
            mostrarSalir = true
        } else {
            ventaViewModel.limpiarCarrito()
            onVolver()
        }
    }

    BackHandler {
        solicitarSalida()
    }

    Scaffold(
        containerColor = FondoNuevaVenta,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        bottomBar = {

            Surface(
                color = Color.White,
                shadowElevation = 6.dp
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "${resumen.totalUnidades} unidades",
                            fontSize = 12.sp,
                            color = GrisNuevaVenta
                        )

                        Text(
                            text = dineroNuevaVenta(resumen.total),
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeNuevaVenta
                        )
                    }

                    Button(
                        onClick = {
                            mostrarConfirmacion = true
                        },
                        enabled = formularioValido,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeNuevaVenta
                        )
                    ) {

                        if (guardando) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )

                            Spacer(Modifier.width(10.dp))

                            Text("Registrando venta...")

                        } else {

                            Text(
                                "Confirmar venta",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ENCABEZADO

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = { solicitarSalida() },
                        enabled = !guardando
                    ) {
                        Text(
                            "‹",
                            fontSize = 36.sp,
                            color = VerdeNuevaVenta
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            "Nueva venta",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeNuevaVenta
                        )

                        Text(
                            "Registrá una operación",
                            fontSize = 12.sp,
                            color = GrisNuevaVenta
                        )
                    }

                    Text("🛒", fontSize = 28.sp)
                }
            }

            // AGREGAR PRODUCTOS

            item {

                Button(
                    onClick = {
                        ventaViewModel.cambiarBusquedaProducto("")
                        mostrarSelector = true
                    },
                    enabled = !guardando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeNuevaVenta
                    )
                ) {

                    Text(
                        "+ Agregar productos",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }

            // CARRITO

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            "Carrito",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeNuevaVenta
                        )

                        Text(
                            "${carrito.size} productos diferentes",
                            fontSize = 12.sp,
                            color = GrisNuevaVenta
                        )
                    }

                    if (carrito.isNotEmpty()) {

                        TextButton(
                            onClick = { mostrarLimpiar = true },
                            enabled = !guardando
                        ) {
                            Text(
                                "Vaciar",
                                color = RojoNuevaVenta
                            )
                        }
                    }
                }
            }

            if (carrito.isEmpty()) {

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
                                .padding(28.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Text("🛒", fontSize = 44.sp)

                            Text(
                                "El carrito está vacío",
                                fontWeight = FontWeight.Bold,
                                color = VerdeNuevaVenta
                            )

                            Text(
                                "Agregá los productos que vas a vender.",
                                fontSize = 13.sp,
                                color = GrisNuevaVenta,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

            } else {

                items(
                    items = carrito,
                    key = { it.producto.id }
                ) { item ->

                    val id = item.producto.id

                    val stockActual =
                        productos.find { it.id == id }?.stock ?: 0

                    TarjetaProductoCarritoVenta(
                        item = item,
                        stockDisponible = stockActual,
                        habilitado = !guardando,
                        onAumentar = {
                            ventaViewModel.aumentarCantidad(id)
                        },
                        onDisminuir = {
                            ventaViewModel.disminuirCantidad(id)
                        },
                        onCambiarCantidad = {
                            ventaViewModel.cambiarCantidad(id, it)
                        },
                        onEliminar = {
                            ventaViewModel.eliminarProducto(id)
                        },
                        onCambiarPrecio = {
                            ventaViewModel.cambiarPrecioUnitario(id, it)
                        }
                    )
                }
            }

            // DATOS DE LA VENTA

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        Text(
                            "Datos de la venta",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeNuevaVenta
                        )

                        // SELECTOR DE CLIENTES

                        SelectorClienteVenta(
                            clienteId = clienteId,
                            clienteNombre = clienteNombre,
                            onSeleccionarCliente =
                                ventaViewModel::seleccionarCliente,
                            onCambiarNombre =
                                ventaViewModel::cambiarClienteNombre,
                            habilitado = !guardando
                        )

                        // DESCUENTO

                        OutlinedTextField(
                            value = descuentoTexto,
                            onValueChange = { texto ->

                                if (entradaDineroValidaVenta(texto)) {

                                    descuentoTexto = texto

                                    if (texto.isBlank()) {
                                        ventaViewModel.cambiarDescuento(0L)
                                    } else {
                                        textoACentavosVenta(texto)?.let {
                                            ventaViewModel.cambiarDescuento(it)
                                        }
                                    }
                                }
                            },
                            label = { Text("Descuento") },
                            prefix = { Text("$ ") },
                            placeholder = { Text("0,00") },
                            isError = !descuentoValido ||
                                    descuento > resumen.subtotal,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            enabled = !guardando,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoNuevaVenta()
                        )

                        if (!descuentoValido) {

                            Text(
                                "Ingresá un descuento válido.",
                                fontSize = 12.sp,
                                color = RojoNuevaVenta
                            )
                        }

                        HorizontalDivider(color = BordeNuevaVenta)

                        // MEDIO DE PAGO

                        Text(
                            "Medio de pago",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerdeNuevaVenta
                        )

                        SelectorMedioPagoNuevaVenta(
                            seleccionado = medioPago,
                            habilitado = !guardando,
                            onSeleccionar = {
                                recibidoTexto = ""
                                ventaViewModel.cambiarMedioPago(it)
                            }
                        )

                        if (medioPago == MedioPagoVenta.EFECTIVO) {

                            OutlinedTextField(
                                value = recibidoTexto,
                                onValueChange = { texto ->

                                    if (entradaDineroValidaVenta(texto)) {

                                        recibidoTexto = texto

                                        if (texto.isBlank()) {
                                            ventaViewModel.cambiarMontoRecibido(null)
                                        } else {
                                            textoACentavosVenta(texto)?.let {
                                                ventaViewModel.cambiarMontoRecibido(it)
                                            }
                                        }
                                    }
                                },
                                label = { Text("Monto recibido") },
                                prefix = { Text("$ ") },
                                placeholder = {
                                    Text(centavosATextoVenta(resumen.total))
                                },
                                supportingText = {
                                    Text("Dejalo vacío si recibe el importe exacto.")
                                },
                                isError = !recibidoValido ||
                                        resumen.faltante > 0,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal
                                ),
                                enabled = !guardando,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = coloresCampoNuevaVenta()
                            )

                            FilaResumenNuevaVenta(
                                titulo = "Vuelto",
                                valor = dineroNuevaVenta(resumen.vuelto)
                            )

                            if (resumen.faltante > 0) {

                                Text(
                                    "Faltan ${dineroNuevaVenta(resumen.faltante)}",
                                    fontWeight = FontWeight.SemiBold,
                                    color = RojoNuevaVenta
                                )
                            }

                        } else {

                            Text(
                                "Registrá el pago una vez que hayas confirmado que fue recibido.",
                                fontSize = 12.sp,
                                color = GrisNuevaVenta
                            )
                        }

                        HorizontalDivider(color = BordeNuevaVenta)

                        // OBSERVACIONES

                        OutlinedTextField(
                            value = observaciones,
                            onValueChange =
                                ventaViewModel::cambiarObservaciones,
                            label = {
                                Text("Observaciones (opcional)")
                            },
                            enabled = !guardando,
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = coloresCampoNuevaVenta()
                        )
                    }
                }
            }

            // RESUMEN

            item {
                ResumenEconomicoNuevaVenta(resumen)
            }

            if (carrito.isNotEmpty() && resumen.ganancia < 0) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = RojoClaroNuevaVenta
                        )
                    ) {

                        Text(
                            "⚠ Esta venta está por debajo del costo de mercadería.",
                            modifier = Modifier.padding(14.dp),
                            fontSize = 13.sp,
                            color = RojoNuevaVenta
                        )
                    }
                }
            }

            if (carrito.isNotEmpty() && !resumen.valido) {

                item {

                    Text(
                        resumen.error ?: "Revisá los datos de la venta",
                        fontSize = 13.sp,
                        color = RojoNuevaVenta
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // SELECTOR DE PRODUCTOS

    if (mostrarSelector) {

        SelectorProductosNuevaVenta(
            productos = productosFiltrados,
            carrito = carrito,
            busqueda = busquedaProducto,
            onCambiarBusqueda =
                ventaViewModel::cambiarBusquedaProducto,
            onAgregar =
                ventaViewModel::agregarProducto,
            onCerrar = {
                mostrarSelector = false
            }
        )
    }

    // CONFIRMAR VENTA

    if (mostrarConfirmacion) {

        AlertDialog(
            onDismissRequest = {
                if (!guardando) {
                    mostrarConfirmacion = false
                }
            },
            title = {
                Text(
                    "Confirmar venta",
                    color = VerdeNuevaVenta,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        "Se registrará la venta y se descontarán automáticamente las existencias.",
                        color = GrisNuevaVenta
                    )

                    HorizontalDivider()

                    FilaResumenNuevaVenta(
                        "Cliente",
                        clienteNombre.ifBlank { "Consumidor final" }
                    )

                    FilaResumenNuevaVenta(
                        "Productos",
                        resumen.totalProductos.toString()
                    )

                    FilaResumenNuevaVenta(
                        "Unidades",
                        resumen.totalUnidades.toString()
                    )

                    FilaResumenNuevaVenta(
                        "Medio de pago",
                        nombrePagoNuevaVenta(medioPago)
                    )

                    FilaResumenNuevaVenta(
                        "Total",
                        dineroNuevaVenta(resumen.total),
                        destacado = true
                    )

                    if (resumen.ganancia < 0) {
                        Text(
                            "Esta operación generará una pérdida bruta.",
                            color = RojoNuevaVenta,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {

                Button(
                    onClick = {

                        mostrarConfirmacion = false

                        ventaViewModel.registrarVenta { ventaId ->
                            descuentoTexto = ""
                            recibidoTexto = ""
                            onGuardado(ventaId)
                        }
                    },
                    enabled = formularioValido,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeNuevaVenta
                    )
                ) {
                    Text("Registrar venta")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = { mostrarConfirmacion = false },
                    enabled = !guardando
                ) {
                    Text("Cancelar", color = GrisNuevaVenta)
                }
            },
            containerColor = Color.White
        )
    }

    // DESCARTAR VENTA

    if (mostrarSalir) {

        AlertDialog(
            onDismissRequest = {
                mostrarSalir = false
            },
            title = {
                Text("¿Descartar venta?")
            },
            text = {
                Text("Se perderán los productos y datos de la venta sin confirmar.")
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        mostrarSalir = false
                        ventaViewModel.limpiarCarrito()
                        onVolver()
                    }
                ) {
                    Text("Descartar", color = RojoNuevaVenta)
                }
            },
            dismissButton = {

                TextButton(
                    onClick = { mostrarSalir = false }
                ) {
                    Text("Seguir editando", color = VerdeNuevaVenta)
                }
            },
            containerColor = Color.White
        )
    }

    // VACIAR CARRITO

    if (mostrarLimpiar) {

        AlertDialog(
            onDismissRequest = {
                mostrarLimpiar = false
            },
            title = {
                Text("¿Vaciar carrito?")
            },
            text = {
                Text("Se eliminarán los productos y se reiniciarán los datos de la venta.")
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        ventaViewModel.limpiarCarrito()

                        descuentoTexto = ""
                        recibidoTexto = ""

                        mostrarLimpiar = false
                    }
                ) {
                    Text("Vaciar", color = RojoNuevaVenta)
                }
            },
            dismissButton = {

                TextButton(
                    onClick = { mostrarLimpiar = false }
                ) {
                    Text("Cancelar", color = VerdeNuevaVenta)
                }
            },
            containerColor = Color.White
        )
    }
}

// TARJETA DEL CARRITO

@Composable
private fun TarjetaProductoCarritoVenta(
    item: ProductoCarrito,
    stockDisponible: Int,
    habilitado: Boolean,
    onAumentar: () -> Unit,
    onDisminuir: () -> Unit,
    onCambiarCantidad: (Int) -> Unit,
    onEliminar: () -> Unit,
    onCambiarPrecio: (Long) -> Unit
) {

    var mostrarPrecio by rememberSaveable(item.producto.id) {
        mutableStateOf(false)
    }

    var mostrarCantidad by rememberSaveable(item.producto.id) {
        mutableStateOf(false)
    }

    val subtotal = try {
        Math.multiplyExact(
            item.precioUnitario,
            item.cantidad.toLong()
        )
    } catch (e: ArithmeticException) {
        null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                FotoProductoNuevaVenta(
                    producto = item.producto,
                    modifier = Modifier.size(58.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        item.producto.nombre,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = VerdeNuevaVenta
                    )

                    if (item.producto.presentacion.isNotBlank()) {

                        Text(
                            item.producto.presentacion,
                            fontSize = 11.sp,
                            color = GrisNuevaVenta
                        )
                    }

                    Text(
                        "Disponible: $stockDisponible",
                        fontSize = 11.sp,
                        color = if (item.cantidad > stockDisponible) {
                            RojoNuevaVenta
                        } else {
                            GrisNuevaVenta
                        }
                    )
                }

                IconButton(
                    onClick = onEliminar,
                    enabled = habilitado
                ) {
                    Text("✕", color = RojoNuevaVenta, fontSize = 20.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "${dineroNuevaVenta(item.precioUnitario)} / unidad",
                    modifier = Modifier.weight(1f),
                    color = GrisNuevaVenta,
                    fontSize = 12.sp
                )

                TextButton(
                    onClick = { mostrarPrecio = true },
                    enabled = habilitado
                ) {
                    Text("Editar precio", color = VerdeNuevaVenta)
                }
            }

            HorizontalDivider(color = BordeNuevaVenta)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                OutlinedButton(
                    onClick = onDisminuir,
                    enabled = habilitado,
                    modifier = Modifier.size(40.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("−", fontSize = 21.sp, color = VerdeNuevaVenta)
                }

                TextButton(
                    onClick = { mostrarCantidad = true },
                    enabled = habilitado,
                    contentPadding = PaddingValues(8.dp)
                ) {

                    Text(
                        item.cantidad.toString(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = VerdeNuevaVenta
                    )
                }

                OutlinedButton(
                    onClick = onAumentar,
                    enabled = habilitado && item.cantidad < stockDisponible,
                    modifier = Modifier.size(40.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("+", fontSize = 21.sp, color = VerdeNuevaVenta)
                }

                Spacer(Modifier.weight(1f))

                Text(
                    subtotal?.let {
                        dineroNuevaVenta(it)
                    } ?: "Importe inválido",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeNuevaVenta
                )
            }

            if (item.cantidad > stockDisponible) {

                Text(
                    "Stock insuficiente. Revisá la cantidad.",
                    color = RojoNuevaVenta,
                    fontSize = 12.sp
                )
            }
        }
    }

    if (mostrarPrecio) {

        EditarPrecioNuevaVentaDialog(
            precioActual = item.precioUnitario,
            onGuardar = {
                onCambiarPrecio(it)
                mostrarPrecio = false
            },
            onCerrar = {
                mostrarPrecio = false
            }
        )
    }

    if (mostrarCantidad) {

        EditarCantidadNuevaVentaDialog(
            cantidadActual = item.cantidad,
            stockDisponible = stockDisponible,
            onGuardar = {
                onCambiarCantidad(it)
                mostrarCantidad = false
            },
            onCerrar = {
                mostrarCantidad = false
            }
        )
    }
}

// SELECTOR DE PRODUCTOS

@Composable
private fun SelectorProductosNuevaVenta(
    productos: List<Producto>,
    carrito: List<ProductoCarrito>,
    busqueda: String,
    onCambiarBusqueda: (String) -> Unit,
    onAgregar: (Producto) -> Unit,
    onCerrar: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {

            Column {

                Text(
                    "Agregar productos",
                    color = VerdeNuevaVenta,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${carrito.sumOf { it.cantidad.toLong() }} unidades en el carrito",
                    fontSize = 12.sp,
                    color = GrisNuevaVenta
                )
            }
        },
        text = {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = onCambiarBusqueda,
                    placeholder = { Text("Buscar producto...") },
                    leadingIcon = { Text("🔍") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = coloresCampoNuevaVenta()
                )

                if (productos.isEmpty()) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text("📦", fontSize = 35.sp)

                        Spacer(Modifier.height(8.dp))

                        Text(
                            if (busqueda.isBlank()) {
                                "No hay productos con stock"
                            } else {
                                "No encontramos productos"
                            },
                            color = GrisNuevaVenta,
                            textAlign = TextAlign.Center
                        )
                    }

                } else {

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        items(
                            items = productos,
                            key = { it.id }
                        ) { producto ->

                            val cantidadCarrito = carrito.find {
                                it.producto.id == producto.id
                            }?.cantidad ?: 0

                            val disponible =
                                (producto.stock - cantidadCarrito)
                                    .coerceAtLeast(0)

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = FondoNuevaVenta
                                )
                            ) {

                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    FotoProductoNuevaVenta(
                                        producto = producto,
                                        modifier = Modifier.size(48.dp)
                                    )

                                    Spacer(Modifier.width(10.dp))

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            producto.nombre,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VerdeNuevaVenta
                                        )

                                        if (producto.aroma.isNotBlank()) {

                                            Text(
                                                producto.aroma,
                                                fontSize = 11.sp,
                                                color = GrisNuevaVenta
                                            )
                                        }

                                        Text(
                                            dineroNuevaVenta(producto.precioVenta),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = VerdeNuevaVenta
                                        )

                                        Text(
                                            "Disponible: $disponible",
                                            fontSize = 10.sp,
                                            color = if (disponible == 0) {
                                                RojoNuevaVenta
                                            } else {
                                                GrisNuevaVenta
                                            }
                                        )

                                        if (cantidadCarrito > 0) {

                                            Text(
                                                "En carrito: $cantidadCarrito",
                                                fontSize = 10.sp,
                                                color = VerdeNuevaVenta
                                            )
                                        }
                                    }

                                    FilledTonalIconButton(
                                        onClick = { onAgregar(producto) },
                                        enabled = disponible > 0,
                                        colors =
                                            IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = VerdeClaroNuevaVenta
                                            )
                                    ) {

                                        Text(
                                            "+",
                                            fontSize = 24.sp,
                                            color = VerdeNuevaVenta
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {

            Button(
                onClick = onCerrar,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeNuevaVenta
                )
            ) {
                Text("Listo")
            }
        },
        containerColor = Color.White
    )
}

// FOTO DEL PRODUCTO

@Composable
private fun FotoProductoNuevaVenta(
    producto: Producto,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    val bitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = producto.id,
        key2 = producto.imagenRuta
    ) {

        value = null

        value = try {

            ImageManager.cargarBitmap(
                context,
                producto.imagenRuta
            )

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(VerdeClaroNuevaVenta),
        contentAlignment = Alignment.Center
    ) {

        val imagen = bitmap

        if (imagen != null) {

            Image(
                bitmap = imagen.asImageBitmap(),
                contentDescription = producto.nombre,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

        } else {

            Text("📦", fontSize = 24.sp)
        }
    }
}

// EDITAR PRECIO

@Composable
private fun EditarPrecioNuevaVentaDialog(
    precioActual: Long,
    onGuardar: (Long) -> Unit,
    onCerrar: () -> Unit
) {

    var texto by rememberSaveable(precioActual) {
        mutableStateOf(centavosATextoVenta(precioActual))
    }

    val precio = textoACentavosVenta(texto)

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text("Editar precio")
        },
        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    "Este cambio solamente afecta a la venta actual.",
                    fontSize = 12.sp,
                    color = GrisNuevaVenta
                )

                OutlinedTextField(
                    value = texto,
                    onValueChange = {
                        if (entradaDineroValidaVenta(it)) {
                            texto = it
                        }
                    },
                    label = { Text("Precio unitario") },
                    prefix = { Text("$ ") },
                    singleLine = true,
                    isError = precio == null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    colors = coloresCampoNuevaVenta()
                )
            }
        },
        confirmButton = {

            Button(
                onClick = { precio?.let(onGuardar) },
                enabled = precio != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeNuevaVenta
                )
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {

            TextButton(onClick = onCerrar) {
                Text("Cancelar", color = GrisNuevaVenta)
            }
        },
        containerColor = Color.White
    )
}

// EDITAR CANTIDAD

@Composable
private fun EditarCantidadNuevaVentaDialog(
    cantidadActual: Int,
    stockDisponible: Int,
    onGuardar: (Int) -> Unit,
    onCerrar: () -> Unit
) {

    var texto by rememberSaveable(cantidadActual) {
        mutableStateOf(cantidadActual.toString())
    }

    val cantidad = texto.toIntOrNull()

    val valido =
        cantidad != null &&
                cantidad > 0 &&
                cantidad <= stockDisponible

    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text("Editar cantidad")
        },
        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    "Stock disponible: $stockDisponible",
                    color = GrisNuevaVenta
                )

                OutlinedTextField(
                    value = texto,
                    onValueChange = {
                        if (
                            it.length <= 10 &&
                            it.all { caracter -> caracter in '0'..'9' }
                        ) {
                            texto = it
                        }
                    },
                    label = { Text("Cantidad") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    isError = !valido,
                    colors = coloresCampoNuevaVenta()
                )
            }
        },
        confirmButton = {

            Button(
                onClick = { cantidad?.let(onGuardar) },
                enabled = valido,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeNuevaVenta
                )
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {

            TextButton(onClick = onCerrar) {
                Text("Cancelar", color = GrisNuevaVenta)
            }
        },
        containerColor = Color.White
    )
}

// MEDIOS DE PAGO

@Composable
private fun SelectorMedioPagoNuevaVenta(
    seleccionado: String,
    habilitado: Boolean,
    onSeleccionar: (String) -> Unit
) {

    val medios = listOf(
        Triple(MedioPagoVenta.EFECTIVO, "Efectivo", "💵"),
        Triple(MedioPagoVenta.TRANSFERENCIA, "Transferencia", "🏦"),
        Triple(MedioPagoVenta.MERCADO_PAGO, "Mercado Pago", "📱"),
        Triple(MedioPagoVenta.TARJETA_DEBITO, "Débito", "💳"),
        Triple(MedioPagoVenta.TARJETA_CREDITO, "Crédito", "💳"),
        Triple(MedioPagoVenta.OTRO, "Otro", "🧾")
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        medios.chunked(2).forEach { fila ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                fila.forEach { medio ->

                    val activo = seleccionado == medio.first

                    Card(
                        onClick = { onSeleccionar(medio.first) },
                        enabled = habilitado,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (activo) {
                                VerdeClaroNuevaVenta
                            } else {
                                FondoNuevaVenta
                            }
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {

                            Text(medio.third, fontSize = 24.sp)

                            Text(
                                medio.second,
                                fontSize = 12.sp,
                                fontWeight = if (activo) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                                color = VerdeNuevaVenta
                            )

                            Text(
                                if (activo) "● Seleccionado" else "○",
                                fontSize = 10.sp,
                                color = if (activo) {
                                    VerdeNuevaVenta
                                } else {
                                    GrisNuevaVenta
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// RESUMEN ECONÓMICO

@Composable
private fun ResumenEconomicoNuevaVenta(
    resumen: ResumenCarritoVenta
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                "Resumen de venta",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeNuevaVenta
            )

            FilaResumenNuevaVenta(
                "Subtotal",
                dineroNuevaVenta(resumen.subtotal)
            )

            FilaResumenNuevaVenta(
                "Descuento",
                "− ${dineroNuevaVenta(resumen.descuento)}"
            )

            HorizontalDivider(color = BordeNuevaVenta)

            FilaResumenNuevaVenta(
                "Total a cobrar",
                dineroNuevaVenta(resumen.total),
                destacado = true
            )

            HorizontalDivider(color = BordeNuevaVenta)

            FilaResumenNuevaVenta(
                "Costo de mercadería",
                dineroNuevaVenta(resumen.costoTotal)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (resumen.ganancia >= 0) {
                        VerdeClaroNuevaVenta
                    } else {
                        RojoClaroNuevaVenta
                    }
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        "Ganancia bruta estimada",
                        fontSize = 12.sp,
                        color = GrisNuevaVenta
                    )

                    Text(
                        dineroNuevaVenta(resumen.ganancia),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (resumen.ganancia >= 0) {
                            VerdeNuevaVenta
                        } else {
                            RojoNuevaVenta
                        }
                    )

                    val margen = if (resumen.total > 0) {
                        resumen.ganancia.toDouble() /
                                resumen.total.toDouble() * 100
                    } else {
                        0.0
                    }

                    Text(
                        "Margen bruto: " + String.format(
                            Locale.forLanguageTag("es-AR"),
                            "%.2f%%",
                            margen
                        ),
                        fontSize = 12.sp,
                        color = GrisNuevaVenta
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaResumenNuevaVenta(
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
            titulo,
            modifier = Modifier.weight(1f),
            fontSize = if (destacado) 16.sp else 13.sp,
            fontWeight = if (destacado) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            },
            color = if (destacado) {
                VerdeNuevaVenta
            } else {
                GrisNuevaVenta
            }
        )

        Text(
            valor,
            fontSize = if (destacado) 20.sp else 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = VerdeNuevaVenta
        )
    }
}

// COLORES DE CAMPOS

@Composable
private fun coloresCampoNuevaVenta() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VerdeNuevaVenta,
        unfocusedBorderColor = BordeNuevaVenta,
        focusedLabelColor = VerdeNuevaVenta,
        unfocusedLabelColor = GrisNuevaVenta,
        focusedTextColor = VerdeNuevaVenta,
        unfocusedTextColor = VerdeNuevaVenta,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedPlaceholderColor = GrisNuevaVenta,
        unfocusedPlaceholderColor = GrisNuevaVenta,
        cursorColor = VerdeNuevaVenta,
        errorBorderColor = RojoNuevaVenta,
        errorLabelColor = RojoNuevaVenta,
        errorTextColor = RojoNuevaVenta
    )

// MANEJO DE IMPORTES

private fun entradaDineroValidaVenta(
    texto: String
): Boolean {

    return texto.length <= 18 &&
            texto.matches(
                Regex("""[0-9]*([.,][0-9]{0,2})?""")
            )
}

private fun textoACentavosVenta(
    texto: String
): Long? {

    if (texto.isBlank()) return null
    if (!entradaDineroValidaVenta(texto)) return null

    return try {

        val importe = BigDecimal(
            texto.replace(',', '.')
        )

        if (importe.signum() < 0) {
            null
        } else {
            importe.movePointRight(2).longValueExact()
        }

    } catch (e: Exception) {
        null
    }
}

private fun centavosATextoVenta(
    centavos: Long
): String {

    return BigDecimal.valueOf(centavos, 2)
        .toPlainString()
        .replace('.', ',')
}

private fun dineroNuevaVenta(
    centavos: Long
): String {

    return NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("es-AR")
    ).format(
        BigDecimal.valueOf(centavos, 2)
    )
}

private fun nombrePagoNuevaVenta(
    medioPago: String
): String {

    return when (medioPago) {

        MedioPagoVenta.EFECTIVO -> "Efectivo"

        MedioPagoVenta.TRANSFERENCIA -> "Transferencia"

        MedioPagoVenta.MERCADO_PAGO -> "Mercado Pago"

        MedioPagoVenta.TARJETA_DEBITO -> "Tarjeta de débito"

        MedioPagoVenta.TARJETA_CREDITO -> "Tarjeta de crédito"

        MedioPagoVenta.OTRO -> "Otro"

        else -> medioPago
    }
}