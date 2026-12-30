package com.miemprendimiento.app.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.TipoMovimientoStock
import com.miemprendimiento.app.data.local.AppDatabase

import com.miemprendimiento.app.ui.screens.*
import com.miemprendimiento.app.viewmodel.ProductoViewModel
import com.miemprendimiento.app.viewmodel.StockViewModel
import com.miemprendimiento.app.viewmodel.VentaViewModel
import com.miemprendimiento.app.viewmodel.ClienteViewModel

import kotlinx.coroutines.CancellationException

// COLORES

private val FondoApp = Color(0xFFF8F6F0)
private val VerdeApp = Color(0xFF344E41)
private val VerdeClaroApp = Color(0xFFE5EBDD)
private val GrisApp = Color(0xFF78716C)

// RUTAS

private object Rutas {

    const val INICIO = "inicio"

    const val PRODUCTOS = "productos"
    const val PRODUCTO_NUEVO = "producto_nuevo"
    const val PRODUCTO_EDITAR = "producto_editar"

    const val STOCK = "stock"
    const val STOCK_MOVIMIENTO = "stock_movimiento"

    const val VENTAS = "ventas"
    const val VENTA_NUEVA = "venta_nueva"
    const val VENTA_DETALLE = "venta_detalle"

    const val CLIENTES = "clientes"
    const val CLIENTE_NUEVO = "cliente_nuevo"
    const val CLIENTE_EDITAR = "cliente_editar"
    const val CLIENTE_DETALLE = "cliente_detalle"
    const val CLIENTES_IMPORTAR = "clientes_importar"

    const val MAS = "mas"
    const val GASTOS = "gastos"
    const val INFORMES = "informes"
    const val COMPRAS = "compras"
    const val CONFIGURACION = "configuracion"
}

// NAVEGACIÓN INFERIOR

private data class ItemNavegacion(
    val ruta: String,
    val titulo: String,
    val icono: String
)

private val itemsNavegacion = listOf(
    ItemNavegacion(Rutas.INICIO, "Inicio", "⌂"),
    ItemNavegacion(Rutas.PRODUCTOS, "Productos", "📦"),
    ItemNavegacion(Rutas.STOCK, "Stock", "📋"),
    ItemNavegacion(Rutas.VENTAS, "Ventas", "🛒"),
    ItemNavegacion(Rutas.MAS, "Más", "☰")
)

// NAVEGACIÓN PRINCIPAL

@Composable
fun AppNavigation() {

    val context = LocalContext.current

    val database = remember(context.applicationContext) {
        AppDatabase.obtenerInstancia(
            context.applicationContext
        )
    }

    // VIEWMODELS

    val productoViewModel: ProductoViewModel = viewModel()
    val stockViewModel: StockViewModel = viewModel()
    val ventaViewModel: VentaViewModel = viewModel()
    val clienteViewModel: ClienteViewModel = viewModel()

    // ESTADOS DE NAVEGACIÓN

    var rutaActual by rememberSaveable {
        mutableStateOf(Rutas.INICIO)
    }

    var productoSeleccionadoId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var productoSeleccionado by remember {
        mutableStateOf<Producto?>(null)
    }

    var ventaSeleccionadaId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var clienteSeleccionadoId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var clienteParaEditarId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var clienteParaEditar by remember {
        mutableStateOf<Cliente?>(null)
    }

    var tipoMovimientoInicial by rememberSaveable {
        mutableStateOf(TipoMovimientoStock.INGRESO)
    }

    var errorProducto by remember {
        mutableStateOf<String?>(null)
    }

    var errorCliente by remember {
        mutableStateOf<String?>(null)
    }

    var origenProducto by rememberSaveable {
        mutableStateOf(Rutas.PRODUCTOS)
    }

    var origenStock by rememberSaveable {
        mutableStateOf(Rutas.STOCK)
    }

    var origenVenta by rememberSaveable {
        mutableStateOf(Rutas.VENTAS)
    }

    var origenDetalleVenta by rememberSaveable {
        mutableStateOf(Rutas.VENTAS)
    }

    var origenEditarCliente by rememberSaveable {
        mutableStateOf(Rutas.CLIENTES)
    }

    // FUNCIONES DE NAVEGACIÓN

    fun navegar(ruta: String) {
        rutaActual = ruta
    }

    // PRODUCTOS

    fun abrirNuevoProducto(origen: String) {

        origenProducto = origen

        productoSeleccionado = null
        productoSeleccionadoId = null
        errorProducto = null

        navegar(Rutas.PRODUCTO_NUEVO)
    }

    fun abrirEditarProducto(producto: Producto) {

        origenProducto = Rutas.PRODUCTOS

        productoSeleccionado = producto
        productoSeleccionadoId = producto.id
        errorProducto = null

        navegar(Rutas.PRODUCTO_EDITAR)
    }

    // STOCK

    fun abrirMovimientoStock(
        tipo: String,
        origen: String
    ) {

        origenStock = origen
        tipoMovimientoInicial = tipo

        navegar(Rutas.STOCK_MOVIMIENTO)
    }

    // VENTAS

    fun abrirNuevaVenta(origen: String) {

        origenVenta = origen

        ventaViewModel.limpiarCarrito()
        ventaViewModel.limpiarError()
        ventaViewModel.limpiarVentaSeleccionada()

        ventaSeleccionadaId = null

        navegar(Rutas.VENTA_NUEVA)
    }

    fun abrirDetalleVenta(
        ventaId: Long,
        origen: String = Rutas.VENTAS
    ) {

        if (ventaId <= 0L) return

        origenDetalleVenta = origen
        ventaSeleccionadaId = ventaId

        navegar(Rutas.VENTA_DETALLE)
    }

    fun volverDesdeDetalleVenta() {

        ventaSeleccionadaId = null

        ventaViewModel.limpiarVentaSeleccionada()

        navegar(origenDetalleVenta)
    }

    // CLIENTES

    fun abrirNuevoCliente() {

        clienteParaEditar = null
        clienteParaEditarId = null
        errorCliente = null

        navegar(Rutas.CLIENTE_NUEVO)
    }

    fun abrirDetalleCliente(id: Long) {

        if (id <= 0L) return

        clienteSeleccionadoId = id

        navegar(Rutas.CLIENTE_DETALLE)
    }

    fun abrirEditarCliente(
        cliente: Cliente,
        origen: String
    ) {

        origenEditarCliente = origen

        clienteParaEditar = cliente
        clienteParaEditarId = cliente.id
        errorCliente = null

        navegar(Rutas.CLIENTE_EDITAR)
    }

    fun volverDesdeEdicionCliente() {

        clienteParaEditar = null
        clienteParaEditarId = null
        errorCliente = null

        navegar(origenEditarCliente)
    }

    fun volverDesdeDetalleCliente() {

        clienteSeleccionadoId = null

        navegar(Rutas.CLIENTES)
    }

    // RECUPERAR PRODUCTO

    LaunchedEffect(
        rutaActual,
        productoSeleccionadoId
    ) {

        if (rutaActual == Rutas.PRODUCTO_EDITAR) {

            val id = productoSeleccionadoId

            errorProducto = null

            if (id == null) {

                errorProducto = "Producto no encontrado"

                return@LaunchedEffect
            }

            if (productoSeleccionado?.id != id) {

                productoSeleccionado = null

                try {

                    productoSeleccionado =
                        database.productoDao()
                            .obtenerPorId(id)
                            ?.takeIf { it.activo }

                    if (productoSeleccionado == null) {
                        errorProducto =
                            "El producto ya no está disponible"
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    errorProducto = e.message
                        ?: "Error al cargar el producto"
                }
            }
        }
    }

    // RECUPERAR CLIENTE

    LaunchedEffect(
        rutaActual,
        clienteParaEditarId
    ) {

        if (rutaActual == Rutas.CLIENTE_EDITAR) {

            val id = clienteParaEditarId

            errorCliente = null

            if (id == null) {

                errorCliente = "Cliente no encontrado"

                return@LaunchedEffect
            }

            if (clienteParaEditar?.id != id) {

                clienteParaEditar = null

                try {

                    clienteParaEditar =
                        database.clienteDao().obtenerPorId(id)

                    if (clienteParaEditar == null) {
                        errorCliente =
                            "El cliente ya no está disponible"
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {

                    errorCliente = e.message
                        ?: "Error al cargar el cliente"
                }
            }
        }
    }

    // PANTALLAS COMPLETAS

    val rutasPantallaCompleta = setOf(
        Rutas.PRODUCTO_NUEVO,
        Rutas.PRODUCTO_EDITAR,
        Rutas.STOCK_MOVIMIENTO,
        Rutas.VENTA_NUEVA,
        Rutas.VENTA_DETALLE,
        Rutas.CLIENTE_NUEVO,
        Rutas.CLIENTE_EDITAR,
        Rutas.CLIENTE_DETALLE,
        Rutas.CLIENTES_IMPORTAR
    )

    val mostrarBarraInferior =
        rutaActual !in rutasPantallaCompleta

    // BOTÓN ATRÁS

    BackHandler(
        enabled =
            rutaActual != Rutas.INICIO &&
                    rutaActual !in rutasPantallaCompleta
    ) {

        when (rutaActual) {

            Rutas.GASTOS,
            Rutas.INFORMES,
            Rutas.COMPRAS,
            Rutas.CLIENTES,
            Rutas.CONFIGURACION -> {
                navegar(Rutas.MAS)
            }

            else -> {
                navegar(Rutas.INICIO)
            }
        }
    }

    // CONTENEDOR PRINCIPAL

    Scaffold(
        containerColor = FondoApp,

        bottomBar = {

            if (mostrarBarraInferior) {

                BarraNavegacionApp(
                    rutaActual = rutaActual,
                    onNavegar = { ruta ->
                        navegar(ruta)
                    }
                )
            }
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .background(FondoApp)
        ) {

            when (rutaActual) {

                // DASHBOARD

                Rutas.INICIO -> {

                    DashboardScreen(
                        productoViewModel = productoViewModel,
                        stockViewModel = stockViewModel,
                        ventaViewModel = ventaViewModel,

                        onNuevaVenta = {
                            abrirNuevaVenta(Rutas.INICIO)
                        },

                        onNuevoProducto = {
                            abrirNuevoProducto(Rutas.INICIO)
                        },

                        onIngresarStock = {
                            abrirMovimientoStock(
                                TipoMovimientoStock.INGRESO,
                                Rutas.INICIO
                            )
                        },

                        onRegistrarGasto = {
                            navegar(Rutas.GASTOS)
                        },

                        onVerVentas = {
                            navegar(Rutas.VENTAS)
                        },

                        onVerStock = {
                            navegar(Rutas.STOCK)
                        },

                        onVerVenta = { ventaId ->
                            abrirDetalleVenta(ventaId)
                        }
                    )
                }

                // PRODUCTOS

                Rutas.PRODUCTOS -> {

                    ProductosScreen(
                        productoViewModel = productoViewModel,

                        onNuevoProducto = {
                            abrirNuevoProducto(Rutas.PRODUCTOS)
                        },

                        onEditarProducto = { producto ->
                            abrirEditarProducto(producto)
                        }
                    )
                }

                // NUEVO PRODUCTO

                Rutas.PRODUCTO_NUEVO -> {

                    ProductoFormScreen(
                        producto = null,
                        productoViewModel = productoViewModel,

                        onVolver = {
                            navegar(origenProducto)
                        },

                        onGuardado = {
                            navegar(Rutas.PRODUCTOS)
                        }
                    )
                }

                // EDITAR PRODUCTO

                Rutas.PRODUCTO_EDITAR -> {

                    val producto = productoSeleccionado

                    if (
                        producto != null &&
                        producto.id == productoSeleccionadoId
                    ) {

                        ProductoFormScreen(
                            producto = producto,
                            productoViewModel = productoViewModel,

                            onVolver = {
                                productoSeleccionado = null
                                productoSeleccionadoId = null

                                navegar(Rutas.PRODUCTOS)
                            },

                            onGuardado = {
                                productoSeleccionado = null
                                productoSeleccionadoId = null

                                navegar(Rutas.PRODUCTOS)
                            }
                        )

                    } else {

                        BackHandler {
                            navegar(Rutas.PRODUCTOS)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.Center
                        ) {

                            if (errorProducto == null) {

                                CircularProgressIndicator(
                                    color = VerdeApp
                                )

                                Spacer(Modifier.height(16.dp))
                            }

                            Text(
                                text = errorProducto
                                    ?: "Cargando producto...",
                                color = GrisApp
                            )

                            TextButton(
                                onClick = {
                                    navegar(Rutas.PRODUCTOS)
                                }
                            ) {

                                Text(
                                    "Volver a productos",
                                    color = VerdeApp
                                )
                            }
                        }
                    }
                }

                // STOCK

                Rutas.STOCK -> {

                    StockScreen(
                        stockViewModel = stockViewModel,

                        onVolver = {
                            navegar(Rutas.INICIO)
                        },

                        onNuevoMovimiento = { tipo ->
                            abrirMovimientoStock(
                                tipo,
                                Rutas.STOCK
                            )
                        }
                    )
                }

                // MOVIMIENTO DE STOCK

                Rutas.STOCK_MOVIMIENTO -> {

                    MovimientoStockFormScreen(
                        tipoInicial = tipoMovimientoInicial,
                        stockViewModel = stockViewModel,

                        onVolver = {
                            navegar(origenStock)
                        },

                        onGuardado = {
                            navegar(Rutas.STOCK)
                        }
                    )
                }

                // VENTAS

                Rutas.VENTAS -> {

                    VentasScreen(
                        ventaViewModel = ventaViewModel,

                        onNuevaVenta = {
                            abrirNuevaVenta(Rutas.VENTAS)
                        },

                        onVerVenta = { ventaId ->
                            abrirDetalleVenta(ventaId)
                        }
                    )
                }

                // NUEVA VENTA

                Rutas.VENTA_NUEVA -> {

                    NuevaVentaScreen(
                        ventaViewModel = ventaViewModel,

                        onVolver = {
                            navegar(origenVenta)
                        },

                        onGuardado = { ventaId ->
                            abrirDetalleVenta(ventaId)
                        }
                    )
                }

                // DETALLE DE VENTA

                Rutas.VENTA_DETALLE -> {

                    val ventaId = ventaSeleccionadaId

                    if (
                        ventaId != null &&
                        ventaId > 0L
                    ) {

                        DetalleVentaScreen(
                            ventaId = ventaId,
                            ventaViewModel = ventaViewModel,

                            onVolver = {
                                volverDesdeDetalleVenta()
                            }
                        )

                    } else {

                        BackHandler {
                            volverDesdeDetalleVenta()
                        }

                        PantallaTemporal(
                            titulo = "Venta no encontrada",
                            descripcion =
                                "No se pudo identificar la operación.",
                            icono = "🧾",
                            onVolver = {
                                volverDesdeDetalleVenta()
                            }
                        )
                    }
                }

                // LISTADO DE CLIENTES

                Rutas.CLIENTES -> {

                    ClientesScreen(
                        clienteViewModel = clienteViewModel,

                        onVolver = {
                            navegar(Rutas.MAS)
                        },

                        onNuevoCliente = {
                            abrirNuevoCliente()
                        },

                        onEditarCliente = { cliente ->

                            abrirEditarCliente(
                                cliente,
                                Rutas.CLIENTES
                            )
                        },

                        onVerCliente = { clienteId ->

                            abrirDetalleCliente(clienteId)
                        },

                        onImportarContactos = {

                            navegar(Rutas.CLIENTES_IMPORTAR)
                        }
                    )
                }

                // NUEVO CLIENTE

                Rutas.CLIENTE_NUEVO -> {

                    ClienteFormScreen(
                        cliente = null,
                        clienteViewModel = clienteViewModel,

                        onVolver = {
                            navegar(Rutas.CLIENTES)
                        },

                        onGuardado = {
                            navegar(Rutas.CLIENTES)
                        }
                    )
                }

                // EDITAR CLIENTE

                Rutas.CLIENTE_EDITAR -> {

                    val cliente = clienteParaEditar

                    if (
                        cliente != null &&
                        cliente.id == clienteParaEditarId
                    ) {

                        ClienteFormScreen(
                            cliente = cliente,
                            clienteViewModel = clienteViewModel,

                            onVolver = {
                                volverDesdeEdicionCliente()
                            },

                            onGuardado = {
                                volverDesdeEdicionCliente()
                            }
                        )

                    } else {

                        BackHandler {
                            volverDesdeEdicionCliente()
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.Center
                        ) {

                            if (errorCliente == null) {

                                CircularProgressIndicator(
                                    color = VerdeApp
                                )

                                Spacer(Modifier.height(16.dp))
                            }

                            Text(
                                text = errorCliente
                                    ?: "Cargando cliente...",
                                color = GrisApp
                            )

                            TextButton(
                                onClick = {
                                    volverDesdeEdicionCliente()
                                }
                            ) {

                                Text(
                                    "Volver",
                                    color = VerdeApp
                                )
                            }
                        }
                    }
                }

                // DETALLE DEL CLIENTE

                Rutas.CLIENTE_DETALLE -> {

                    val clienteId = clienteSeleccionadoId

                    if (
                        clienteId != null &&
                        clienteId > 0L
                    ) {

                        DetalleClienteScreen(
                            clienteId = clienteId,
                            clienteViewModel = clienteViewModel,

                            onVolver = {
                                volverDesdeDetalleCliente()
                            },

                            onEditarCliente = { cliente ->

                                abrirEditarCliente(
                                    cliente,
                                    Rutas.CLIENTE_DETALLE
                                )
                            },

                            onVerVenta = { ventaId ->

                                abrirDetalleVenta(
                                    ventaId,
                                    Rutas.CLIENTE_DETALLE
                                )
                            }
                        )

                    } else {

                        BackHandler {
                            volverDesdeDetalleCliente()
                        }

                        PantallaTemporal(
                            titulo = "Cliente no encontrado",
                            descripcion =
                                "No se pudo identificar el cliente.",
                            icono = "👥",
                            onVolver = {
                                volverDesdeDetalleCliente()
                            }
                        )
                    }
                }

                // IMPORTAR CONTACTOS

                Rutas.CLIENTES_IMPORTAR -> {

                    ImportarContactosScreen(
                        clienteViewModel = clienteViewModel,

                        onVolver = {
                            navegar(Rutas.CLIENTES)
                        },

                        onImportado = {
                            navegar(Rutas.CLIENTES)
                        }
                    )
                }

                // MÁS OPCIONES

                Rutas.MAS -> {

                    MasOpcionesScreen(
                        onNavegar = { ruta ->
                            navegar(ruta)
                        }
                    )
                }

                // GASTOS

                Rutas.GASTOS -> {

                    PantallaTemporal(
                        titulo = "Gastos",
                        descripcion =
                            "Administrá los gastos de tu emprendimiento.",
                        icono = "💸",
                        onVolver = {
                            navegar(Rutas.MAS)
                        }
                    )
                }

                // INFORMES

                Rutas.INFORMES -> {

                    PantallaTemporal(
                        titulo = "Informes",
                        descripcion =
                            "Consultá la rentabilidad y evolución de tu negocio.",
                        icono = "📊",
                        onVolver = {
                            navegar(Rutas.MAS)
                        }
                    )
                }

                // COMPRAS

                Rutas.COMPRAS -> {

                    PantallaTemporal(
                        titulo = "Compras",
                        descripcion =
                            "Registrá compras y reposiciones de mercadería.",
                        icono = "🛍",
                        onVolver = {
                            navegar(Rutas.MAS)
                        }
                    )
                }

                // CONFIGURACIÓN

                Rutas.CONFIGURACION -> {

                    PantallaTemporal(
                        titulo = "Configuración",
                        descripcion =
                            "Personalizá tu emprendimiento y tus preferencias.",
                        icono = "⚙",
                        onVolver = {
                            navegar(Rutas.MAS)
                        }
                    )
                }

                // RUTA DESCONOCIDA

                else -> {

                    LaunchedEffect(Unit) {
                        navegar(Rutas.INICIO)
                    }
                }
            }
        }
    }
}

// BARRA DE NAVEGACIÓN

@Composable
private fun BarraNavegacionApp(
    rutaActual: String,
    onNavegar: (String) -> Unit
) {

    val rutaSeleccionada = when (rutaActual) {

        Rutas.GASTOS,
        Rutas.INFORMES,
        Rutas.COMPRAS,
        Rutas.CLIENTES,
        Rutas.CONFIGURACION -> Rutas.MAS

        else -> rutaActual
    }

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 0.dp
    ) {

        itemsNavegacion.forEach { item ->

            NavigationBarItem(
                selected = rutaSeleccionada == item.ruta,

                onClick = {
                    onNavegar(item.ruta)
                },

                icon = {

                    Text(
                        text = item.icono,
                        fontSize = 23.sp,
                        color = VerdeApp
                    )
                },

                label = {

                    Text(
                        text = item.titulo,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                },

                alwaysShowLabel = true,

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VerdeApp,
                    selectedTextColor = VerdeApp,
                    unselectedIconColor = GrisApp,
                    unselectedTextColor = GrisApp,
                    indicatorColor = VerdeClaroApp
                )
            )
        }
    }
}

// MÁS OPCIONES

@Composable
private fun MasOpcionesScreen(
    onNavegar: (String) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Más opciones",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeApp
        )

        Text(
            "Administrá tu emprendimiento",
            fontSize = 13.sp,
            color = GrisApp
        )

        Spacer(Modifier.height(8.dp))

        OpcionMenuApp(
            titulo = "Stock",
            descripcion = "Existencias y movimientos",
            icono = "📦",
            onClick = {
                onNavegar(Rutas.STOCK)
            }
        )

        OpcionMenuApp(
            titulo = "Ventas",
            descripcion = "Historial y operaciones",
            icono = "🛒",
            onClick = {
                onNavegar(Rutas.VENTAS)
            }
        )

        OpcionMenuApp(
            titulo = "Compras",
            descripcion = "Reposición de mercadería",
            icono = "🛍",
            habilitado = false,
            onClick = {
                onNavegar(Rutas.COMPRAS)
            }
        )

        OpcionMenuApp(
            titulo = "Gastos",
            descripcion = "Control de egresos",
            icono = "💸",
            onClick = {
                onNavegar(Rutas.GASTOS)
            }
        )

        // CLIENTES HABILITADOS

        OpcionMenuApp(
            titulo = "Clientes",
            descripcion = "Agenda de clientes",
            icono = "👥",
            habilitado = true,
            onClick = {
                onNavegar(Rutas.CLIENTES)
            }
        )

        OpcionMenuApp(
            titulo = "Informes",
            descripcion = "Estadísticas y rentabilidad",
            icono = "📊",
            onClick = {
                onNavegar(Rutas.INFORMES)
            }
        )

        OpcionMenuApp(
            titulo = "Configuración",
            descripcion = "Preferencias y copias de seguridad",
            icono = "⚙",
            habilitado = false,
            onClick = {
                onNavegar(Rutas.CONFIGURACION)
            }
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "MiEmprendimiento",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            color = VerdeApp
        )

        Text(
            "Tus datos permanecen en tu dispositivo",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 11.sp,
            color = GrisApp
        )

        Text(
            "● Modo local",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 11.sp,
            color = VerdeApp
        )

        Spacer(Modifier.height(12.dp))
    }
}

// TARJETA DEL MENÚ

@Composable
private fun OpcionMenuApp(
    titulo: String,
    descripcion: String,
    icono: String,
    habilitado: Boolean = true,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            disabledContainerColor = Color(0xFFF0EFEB)
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        VerdeClaroApp,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = icono,
                    fontSize = 25.sp
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (habilitado) {
                        VerdeApp
                    } else {
                        GrisApp
                    }
                )

                Text(
                    text = descripcion,
                    fontSize = 12.sp,
                    color = GrisApp
                )

                if (!habilitado) {

                    Text(
                        "Próximamente",
                        fontSize = 10.sp,
                        color = GrisApp
                    )
                }
            }

            if (habilitado) {

                Text(
                    "›",
                    fontSize = 28.sp,
                    color = VerdeApp
                )
            }
        }
    }
}

// PANTALLA TEMPORAL

@Composable
private fun PantallaTemporal(
    titulo: String,
    descripcion: String,
    icono: String,
    onVolver: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(100.dp)
                .background(
                    VerdeClaroApp,
                    RoundedCornerShape(28.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = icono,
                fontSize = 48.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = titulo,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeApp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = descripcion,
            fontSize = 14.sp,
            color = GrisApp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Módulo en desarrollo",
            fontSize = 12.sp,
            color = GrisApp
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onVolver,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeApp
            )
        ) {

            Text("Volver")
        }
    }
}