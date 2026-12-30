package com.miemprendimiento.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.Venta
import com.miemprendimiento.app.data.entities.VentaConDetalles
import com.miemprendimiento.app.data.entities.MedioPagoVenta
import com.miemprendimiento.app.data.local.AppDatabase
import com.miemprendimiento.app.data.repository.ItemCarritoVenta
import com.miemprendimiento.app.data.repository.VentaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProductoCarrito(
    val producto: Producto,
    val cantidad: Int = 1,
    val precioUnitario: Long = producto.precioVenta
)

data class ResumenCarritoVenta(
    val subtotal: Long = 0,
    val descuento: Long = 0,
    val total: Long = 0,
    val costoTotal: Long = 0,
    val ganancia: Long = 0,
    val totalProductos: Int = 0,
    val totalUnidades: Int = 0,
    val montoRecibido: Long = 0,
    val vuelto: Long = 0,
    val faltante: Long = 0,
    val valido: Boolean = false,
    val error: String? = null
)

data class EstadisticasVentas(
    val totalVentas: Long = 0,
    val ganancia: Long = 0,
    val costoTotal: Long = 0,
    val cantidadVentas: Int = 0,
    val unidadesVendidas: Long = 0,
    val ticketPromedio: Long = 0
)

private data class DatosPagoVenta(
    val descuento: Long = 0,
    val medioPago: String = MedioPagoVenta.EFECTIVO,
    val montoRecibido: Long? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class VentaViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        AppDatabase.obtenerInstancia(application)

    private val repository = VentaRepository(database)

    // ESTADOS GENERALES

    private val _guardando = MutableStateFlow(false)
    val guardando = _guardando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    fun limpiarError() {
        _error.value = null
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    // PRODUCTOS DISPONIBLES

    val productosDisponibles =
        repository.productosDisponibles.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            emptyList<Producto>()
        )

    private val _busquedaProducto = MutableStateFlow("")
    val busquedaProducto = _busquedaProducto.asStateFlow()

    fun cambiarBusquedaProducto(valor: String) {
        _busquedaProducto.value = valor
    }

    val productosFiltrados = combine(
        productosDisponibles,
        _busquedaProducto
    ) { productos, busqueda ->

        val texto = busqueda.trim()

        productos.filter { producto ->
            texto.isBlank() ||
                    producto.nombre.contains(texto, true) ||
                    producto.codigo.contains(texto, true) ||
                    producto.categoria.contains(texto, true) ||
                    producto.aroma.contains(texto, true) ||
                    producto.presentacion.contains(texto, true)
        }

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList<Producto>()
    )

    // CARRITO

    private val _carrito =
        MutableStateFlow<List<ProductoCarrito>>(emptyList())

    val carrito = _carrito.asStateFlow()

    fun agregarProducto(producto: Producto) {

        if (_guardando.value) return

        val actual = productosDisponibles.value.find {
            it.id == producto.id
        }

        if (actual == null || actual.stock <= 0) {
            _error.value = "El producto no tiene stock disponible"
            return
        }

        val existente = _carrito.value.find {
            it.producto.id == producto.id
        }

        if (existente != null) {
            aumentarCantidad(producto.id)
            return
        }

        _carrito.update {
            it + ProductoCarrito(
                producto = actual,
                cantidad = 1,
                precioUnitario = actual.precioVenta
            )
        }

        _error.value = null
    }

    fun aumentarCantidad(productoId: Long) {

        if (_guardando.value) return

        val item = _carrito.value.find {
            it.producto.id == productoId
        } ?: return

        val stock = obtenerStockDisponible(productoId)

        if (item.cantidad >= stock) {
            _error.value =
                "No hay más stock de ${item.producto.nombre}"
            return
        }

        cambiarCantidad(productoId, item.cantidad + 1)
    }

    fun disminuirCantidad(productoId: Long) {

        if (_guardando.value) return

        val item = _carrito.value.find {
            it.producto.id == productoId
        } ?: return

        if (item.cantidad <= 1) {
            eliminarProducto(productoId)
        } else {
            cambiarCantidad(productoId, item.cantidad - 1)
        }
    }

    fun cambiarCantidad(
        productoId: Long,
        cantidad: Int
    ) {

        if (_guardando.value) return

        if (cantidad <= 0) {
            eliminarProducto(productoId)
            return
        }

        val stock = obtenerStockDisponible(productoId)

        if (cantidad > stock) {
            _error.value = "Stock insuficiente. Disponible: $stock"
            return
        }

        _carrito.update { lista ->
            lista.map {
                if (it.producto.id == productoId) {
                    it.copy(cantidad = cantidad)
                } else {
                    it
                }
            }
        }

        _error.value = null
    }

    fun cambiarPrecioUnitario(
        productoId: Long,
        precio: Long
    ) {

        if (_guardando.value) return

        if (precio < 0) {
            _error.value = "El precio no puede ser negativo"
            return
        }

        _carrito.update { lista ->
            lista.map {
                if (it.producto.id == productoId) {
                    it.copy(precioUnitario = precio)
                } else {
                    it
                }
            }
        }

        _error.value = null
    }

    fun eliminarProducto(productoId: Long) {

        if (_guardando.value) return

        _carrito.update { lista ->
            lista.filterNot {
                it.producto.id == productoId
            }
        }

        _error.value = null
    }

    fun obtenerStockDisponible(productoId: Long): Int {
        return productosDisponibles.value.find {
            it.id == productoId
        }?.stock ?: 0
    }

    // CLIENTES

    private val _clienteId = MutableStateFlow<Long?>(null)
    val clienteId = _clienteId.asStateFlow()

    private val _clienteNombre =
        MutableStateFlow("Consumidor final")

    val clienteNombre = _clienteNombre.asStateFlow()

    fun cambiarClienteNombre(nombre: String) {

        if (_guardando.value) return

        _clienteId.value = null

        _clienteNombre.value = nombre.trim().ifBlank {
            "Consumidor final"
        }
    }

    fun seleccionarCliente(
        id: Long,
        nombre: String
    ) {

        if (_guardando.value) return

        _clienteId.value = id

        _clienteNombre.value = nombre.trim().ifBlank {
            "Consumidor final"
        }
    }

    // DESCUENTOS

    private val _descuento = MutableStateFlow(0L)
    val descuento = _descuento.asStateFlow()

    fun cambiarDescuento(valor: Long) {

        if (_guardando.value) return

        if (valor < 0) {
            _error.value = "El descuento no puede ser negativo"
            return
        }

        _descuento.value = valor
        _error.value = null
    }

    // MEDIOS DE PAGO

    private val mediosPagoValidos = setOf(
        MedioPagoVenta.EFECTIVO,
        MedioPagoVenta.TRANSFERENCIA,
        MedioPagoVenta.MERCADO_PAGO,
        MedioPagoVenta.TARJETA_DEBITO,
        MedioPagoVenta.TARJETA_CREDITO,
        MedioPagoVenta.OTRO
    )

    private val _medioPago =
        MutableStateFlow(MedioPagoVenta.EFECTIVO)

    val medioPago = _medioPago.asStateFlow()

    fun cambiarMedioPago(valor: String) {

        if (_guardando.value) return

        if (valor !in mediosPagoValidos) {
            _error.value = "Medio de pago inválido"
            return
        }

        _medioPago.value = valor
        _montoRecibido.value = null
        _error.value = null
    }

    // DINERO RECIBIDO

    private val _montoRecibido = MutableStateFlow<Long?>(null)
    val montoRecibido = _montoRecibido.asStateFlow()

    fun cambiarMontoRecibido(valor: Long?) {

        if (_guardando.value) return

        if (valor != null && valor < 0) {
            _error.value = "El monto recibido no puede ser negativo"
            return
        }

        _montoRecibido.value = valor
        _error.value = null
    }

    // OBSERVACIONES

    private val _observaciones = MutableStateFlow("")
    val observaciones = _observaciones.asStateFlow()

    fun cambiarObservaciones(valor: String) {
        if (_guardando.value) return
        _observaciones.value = valor
    }

    // RESUMEN ECONÓMICO

    private val datosPago = combine(
        _descuento,
        _medioPago,
        _montoRecibido
    ) { descuento, medio, recibido ->
        DatosPagoVenta(descuento, medio, recibido)
    }

    val resumenCarrito = combine(
        _carrito,
        datosPago,
        productosDisponibles
    ) { carrito, pago, productos ->
        calcularResumen(carrito, pago, productos)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ResumenCarritoVenta()
    )

    private fun calcularResumen(
        carrito: List<ProductoCarrito>,
        pago: DatosPagoVenta,
        productos: List<Producto>
    ): ResumenCarritoVenta {

        return try {

            var subtotal = 0L
            var costoTotal = 0L
            var unidades = 0
            var errorStock: String? = null

            carrito.forEach { item ->

                val actual = productos.find {
                    it.id == item.producto.id
                }

                val stock = actual?.stock ?: 0
                val costo = actual?.costo ?: item.producto.costo

                if (item.cantidad > stock && errorStock == null) {
                    errorStock =
                        "Stock insuficiente de ${item.producto.nombre}"
                }

                subtotal = Math.addExact(
                    subtotal,
                    Math.multiplyExact(
                        item.precioUnitario,
                        item.cantidad.toLong()
                    )
                )

                costoTotal = Math.addExact(
                    costoTotal,
                    Math.multiplyExact(
                        costo,
                        item.cantidad.toLong()
                    )
                )

                unidades = Math.addExact(unidades, item.cantidad)
            }

            val total =
                (subtotal - pago.descuento).coerceAtLeast(0L)

            val ganancia = total - costoTotal

            val recibido =
                if (pago.medioPago == MedioPagoVenta.EFECTIVO) {
                    pago.montoRecibido ?: total
                } else {
                    total
                }

            val vuelto = (recibido - total).coerceAtLeast(0L)
            val faltante = (total - recibido).coerceAtLeast(0L)

            val errorValidacion = when {

                carrito.isEmpty() ->
                    "Agregá productos al carrito"

                errorStock != null ->
                    errorStock

                pago.descuento > subtotal ->
                    "El descuento supera el subtotal"

                faltante > 0 ->
                    "El monto recibido es insuficiente"

                else -> null
            }

            ResumenCarritoVenta(
                subtotal = subtotal,
                descuento = pago.descuento,
                total = total,
                costoTotal = costoTotal,
                ganancia = ganancia,
                totalProductos = carrito.size,
                totalUnidades = unidades,
                montoRecibido = recibido,
                vuelto = vuelto,
                faltante = faltante,
                valido = errorValidacion == null,
                error = errorValidacion
            )

        } catch (e: ArithmeticException) {

            ResumenCarritoVenta(
                valido = false,
                error = "Los importes superan el límite permitido"
            )
        }
    }

    // REGISTRAR VENTA

    fun registrarVenta(
        onSuccess: (Long) -> Unit = {}
    ) {

        if (_guardando.value) return

        val carritoActual = _carrito.value.toList()

        val pagoActual = DatosPagoVenta(
            descuento = _descuento.value,
            medioPago = _medioPago.value,
            montoRecibido = _montoRecibido.value
        )

        val resumen = calcularResumen(
            carritoActual,
            pagoActual,
            productosDisponibles.value
        )

        if (!resumen.valido) {
            _error.value = resumen.error
                ?: "Revisá los datos de la venta"
            return
        }

        _guardando.value = true
        _error.value = null
        _mensaje.value = null

        val clienteIdActual = _clienteId.value
        val clienteNombreActual = _clienteNombre.value
        val observacionesActuales = _observaciones.value

        viewModelScope.launch {

            val ventaId = try {

                val items = carritoActual.map {
                    ItemCarritoVenta(
                        productoId = it.producto.id,
                        cantidad = it.cantidad,
                        precioUnitario = it.precioUnitario
                    )
                }

                repository.registrarVenta(
                    items = items,
                    clienteId = clienteIdActual,
                    clienteNombre = clienteNombreActual,
                    descuento = pagoActual.descuento,
                    medioPago = pagoActual.medioPago,
                    montoRecibido = pagoActual.montoRecibido,
                    observaciones = observacionesActuales
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _error.value = e.message
                    ?: "No se pudo registrar la venta"
                null

            } finally {
                _guardando.value = false
            }

            if (ventaId != null) {

                reiniciarFormulario()

                _mensaje.value =
                    "Venta #$ventaId registrada correctamente"

                onSuccess(ventaId)
            }
        }
    }

    fun limpiarCarrito() {
        if (_guardando.value) return
        reiniciarFormulario()
    }

    private fun reiniciarFormulario() {

        _carrito.value = emptyList()
        _clienteId.value = null
        _clienteNombre.value = "Consumidor final"
        _descuento.value = 0L
        _medioPago.value = MedioPagoVenta.EFECTIVO
        _montoRecibido.value = null
        _observaciones.value = ""
        _busquedaProducto.value = ""
        _error.value = null
    }

    // HISTORIAL

    private val _busquedaVenta = MutableStateFlow("")
    val busquedaVenta = _busquedaVenta.asStateFlow()

    fun cambiarBusquedaVenta(valor: String) {
        _busquedaVenta.value = valor
    }

    private val _filtroEstado = MutableStateFlow("TODOS")
    val filtroEstado = _filtroEstado.asStateFlow()

    fun cambiarFiltroEstado(valor: String) {
        _filtroEstado.value = valor
    }

    private val _filtroMedioPago = MutableStateFlow("TODOS")
    val filtroMedioPago = _filtroMedioPago.asStateFlow()

    fun cambiarFiltroMedioPago(valor: String) {
        _filtroMedioPago.value = valor
    }

    private val ventasBuscadas =
        _busquedaVenta.flatMapLatest {
            repository.buscarVentas(it)
        }

    val ventas = combine(
        ventasBuscadas,
        _filtroEstado,
        _filtroMedioPago
    ) { lista, estado, medio ->

        lista.filter { venta ->
            (estado == "TODOS" || venta.estado == estado) &&
                    (medio == "TODOS" || venta.medioPago == medio)
        }

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList<Venta>()
    )

    val ultimasVentas =
        repository.obtenerUltimasVentas(10).stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList<Venta>()
        )

    fun limpiarFiltros() {
        _busquedaVenta.value = ""
        _filtroEstado.value = "TODOS"
        _filtroMedioPago.value = "TODOS"
    }

    // DETALLES

    private val _ventaSeleccionadaId =
        MutableStateFlow<Long?>(null)

    val ventaSeleccionadaId =
        _ventaSeleccionadaId.asStateFlow()

    val ventaSeleccionada: StateFlow<VentaConDetalles?> =
        _ventaSeleccionadaId.flatMapLatest { id ->

            if (id == null) {
                flowOf<VentaConDetalles?>(null)
            } else {
                repository.obtenerVentaConDetalles(id)
            }

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    fun seleccionarVenta(id: Long) {
        _ventaSeleccionadaId.value = id
    }

    fun limpiarVentaSeleccionada() {
        _ventaSeleccionadaId.value = null
    }

    // ANULAR VENTA

    fun anularVenta(
        ventaId: Long,
        motivo: String,
        onSuccess: () -> Unit = {}
    ) {

        if (_guardando.value) return

        if (motivo.isBlank()) {
            _error.value = "Ingresá el motivo de la anulación"
            return
        }

        _guardando.value = true
        _error.value = null
        _mensaje.value = null

        viewModelScope.launch {

            val anulada = try {

                repository.anularVenta(
                    ventaId = ventaId,
                    motivo = motivo
                )

                true

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _error.value = e.message
                    ?: "No se pudo anular la venta"

                false

            } finally {
                _guardando.value = false
            }

            if (anulada) {

                _mensaje.value =
                    "Venta anulada. Stock restaurado correctamente"

                onSuccess()
            }
        }
    }

    // ESTADÍSTICAS

    private val _rangoHoy =
        MutableStateFlow(repository.obtenerRangoHoy())

    private val _rangoMes =
        MutableStateFlow(repository.obtenerRangoMesActual())

    fun actualizarRangos() {
        _rangoHoy.value = repository.obtenerRangoHoy()
        _rangoMes.value = repository.obtenerRangoMesActual()
    }

    init {
        viewModelScope.launch {
            while (true) {
                actualizarRangos()
                delay(60_000L)
            }
        }
    }

    private fun obtenerEstadisticas(
        desde: Long,
        hasta: Long
    ): Flow<EstadisticasVentas> {

        return combine(
            repository.obtenerTotalVentas(desde, hasta),
            repository.obtenerGanancia(desde, hasta),
            repository.obtenerCostoTotal(desde, hasta),
            repository.contarVentas(desde, hasta),
            repository.obtenerUnidadesVendidas(desde, hasta)
        ) { total, ganancia, costo, cantidad, unidades ->

            EstadisticasVentas(
                totalVentas = total,
                ganancia = ganancia,
                costoTotal = costo,
                cantidadVentas = cantidad,
                unidadesVendidas = unidades,
                ticketPromedio = if (cantidad > 0) {
                    total / cantidad.toLong()
                } else {
                    0L
                }
            )
        }
    }

    val estadisticasHoy =
        _rangoHoy.flatMapLatest {
            obtenerEstadisticas(it.first, it.second)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            EstadisticasVentas()
        )

    val estadisticasMes =
        _rangoMes.flatMapLatest {
            obtenerEstadisticas(it.first, it.second)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            EstadisticasVentas()
        )

    val ventasAnuladasHoy =
        _rangoHoy.flatMapLatest {
            repository.contarVentasAnuladas(
                desde = it.first,
                hasta = it.second
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )
}