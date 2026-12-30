
package com.miemprendimiento.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.MovimientoStock
import com.miemprendimiento.app.data.entities.TipoMovimientoStock
import com.miemprendimiento.app.data.local.AppDatabase
import com.miemprendimiento.app.data.repository.StockRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StockViewModel(
    application: Application
) : AndroidViewModel(application) {

    // =====================================================
    // BASE DE DATOS Y REPOSITORIO
    // =====================================================

    private val database =
        AppDatabase.obtenerInstancia(application)

    private val repository =
        StockRepository(database)

    // =====================================================
    // PRODUCTOS DISPONIBLES
    // =====================================================

    val productos = repository.productos
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList<Producto>()
        )

    // =====================================================
    // BUSCADOR
    // =====================================================

    private val _busqueda =
        MutableStateFlow("")

    val busqueda =
        _busqueda.asStateFlow()

    fun cambiarBusqueda(valor: String) {

        _busqueda.value = valor
    }

    // =====================================================
    // FILTRO POR TIPO
    // =====================================================

    private val _filtroTipo =
        MutableStateFlow("TODOS")

    val filtroTipo =
        _filtroTipo.asStateFlow()

    fun cambiarFiltroTipo(tipo: String) {

        _filtroTipo.value = tipo
    }

    // =====================================================
    // FILTRO POR PRODUCTO
    // =====================================================

    private val _filtroProducto =
        MutableStateFlow<Long?>(null)

    val filtroProducto =
        _filtroProducto.asStateFlow()

    fun cambiarFiltroProducto(productoId: Long?) {

        _filtroProducto.value = productoId
    }

    // =====================================================
    // HISTORIAL DE MOVIMIENTOS
    // =====================================================

    val movimientos = combine(

        repository.movimientos,

        _busqueda,

        _filtroTipo,

        _filtroProducto

    ) { lista, busqueda, tipo, productoId ->

        val texto = busqueda.trim()

        lista.filter { movimiento ->

            val coincideTipo =
                tipo == "TODOS" ||
                        movimiento.tipo == tipo

            val coincideProducto =
                productoId == null ||
                        movimiento.productoId == productoId

            val coincideBusqueda =
                texto.isBlank() ||

                        movimiento.productoNombre.contains(
                            texto,
                            ignoreCase = true
                        ) ||

                        movimiento.motivo.contains(
                            texto,
                            ignoreCase = true
                        ) ||

                        movimiento.observaciones.contains(
                            texto,
                            ignoreCase = true
                        )

            coincideTipo &&
                    coincideProducto &&
                    coincideBusqueda
        }

    }.stateIn(

        viewModelScope,

        SharingStarted.WhileSubscribed(5000),

        emptyList<MovimientoStock>()
    )

    // =====================================================
    // ÚLTIMOS MOVIMIENTOS
    // =====================================================

    val ultimosMovimientos =
        repository.obtenerUltimosMovimientos(10)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList<MovimientoStock>()
            )

    // =====================================================
    // ESTADÍSTICAS DE INVENTARIO
    // =====================================================

    val totalUnidades = repository.totalUnidades
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0L
        )

    val valorInventario = repository.valorInventario
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0L
        )

    val valorVenta = repository.valorVenta
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0L
        )

    val gananciaPotencial = repository.gananciaPotencial
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0L
        )

    val totalIngresos = repository.totalIngresos
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0L
        )

    val totalEgresos = repository.totalEgresos
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0L
        )

    val totalMovimientos = repository.totalMovimientos
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    // =====================================================
    // ALERTAS DE INVENTARIO
    // =====================================================

    val productosStockBajo = repository.productosStockBajo
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList<Producto>()
        )

    val productosSinStock = repository.productosSinStock
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList<Producto>()
        )

    // =====================================================
    // ESTADOS DE LA INTERFAZ
    // =====================================================

    private val _guardando =
        MutableStateFlow(false)

    val guardando =
        _guardando.asStateFlow()

    private val _error =
        MutableStateFlow<String?>(null)

    val error =
        _error.asStateFlow()

    private val _mensaje =
        MutableStateFlow<String?>(null)

    val mensaje =
        _mensaje.asStateFlow()

    // =====================================================
    // REGISTRAR MOVIMIENTO
    // =====================================================

    fun registrarMovimiento(
        productoId: Long,
        tipo: String,
        cantidad: Int,
        motivo: String,
        observaciones: String = "",
        onSuccess: () -> Unit = {}
    ) {

        if (_guardando.value) return

        _guardando.value = true

        _error.value = null

        _mensaje.value = null

        viewModelScope.launch {

            try {

                when (tipo) {

                    TipoMovimientoStock.INGRESO -> {

                        repository.ingresarStock(

                            productoId = productoId,

                            cantidad = cantidad,

                            motivo = motivo,

                            observaciones = observaciones
                        )

                        _mensaje.value =
                            "Ingreso de stock registrado correctamente"
                    }

                    TipoMovimientoStock.EGRESO -> {

                        repository.retirarStock(

                            productoId = productoId,

                            cantidad = cantidad,

                            motivo = motivo,

                            observaciones = observaciones
                        )

                        _mensaje.value =
                            "Egreso de stock registrado correctamente"
                    }

                    TipoMovimientoStock.AJUSTE -> {

                        repository.ajustarStock(

                            productoId = productoId,

                            nuevoStock = cantidad,

                            motivo = motivo,

                            observaciones = observaciones
                        )

                        _mensaje.value =
                            "Inventario ajustado correctamente"
                    }

                    else -> {

                        throw IllegalArgumentException(
                            "Tipo de movimiento inválido"
                        )
                    }
                }

                onSuccess()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value =
                    e.message ?: "Error al registrar el movimiento"

            } finally {

                _guardando.value = false
            }
        }
    }

    // =====================================================
    // LIMPIAR FILTROS
    // =====================================================

    fun limpiarFiltros() {

        _busqueda.value = ""

        _filtroTipo.value = "TODOS"

        _filtroProducto.value = null
    }

    // =====================================================
    // LIMPIAR NOTIFICACIONES
    // =====================================================

    fun limpiarError() {

        _error.value = null
    }

    fun limpiarMensaje() {

        _mensaje.value = null
    }
}
