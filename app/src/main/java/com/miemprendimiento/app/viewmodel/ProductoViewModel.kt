
package com.miemprendimiento.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.local.AppDatabase
import com.miemprendimiento.app.data.repository.ProductoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModel(
    application: Application
) : AndroidViewModel(application) {

    // =====================================================
    // BASE DE DATOS Y REPOSITORIO
    // =====================================================

    private val database =
        AppDatabase.obtenerInstancia(application)

    private val repository =
        ProductoRepository(database)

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
    // LISTADO DE PRODUCTOS
    // =====================================================

    val productos = _busqueda
        .flatMapLatest { busqueda ->

            repository.buscarProductos(busqueda)
        }
        .stateIn(

            scope = viewModelScope,

            started = SharingStarted.WhileSubscribed(5000),

            initialValue = emptyList<Producto>()
        )

    // =====================================================
    // ESTADÍSTICAS
    // =====================================================

    val totalProductos = repository.totalProductos
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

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
    // GUARDAR PRODUCTO
    // =====================================================

    fun guardarProducto(
        producto: Producto,
        onSuccess: () -> Unit = {}
    ) {

        if (_guardando.value) return

        _guardando.value = true

        _error.value = null

        _mensaje.value = null

        viewModelScope.launch {

            try {

                if (producto.id == 0L) {

                    repository.insertar(producto)

                    _mensaje.value =
                        "Producto creado correctamente"

                } else {

                    repository.actualizar(producto)

                    _mensaje.value =
                        "Producto actualizado correctamente"
                }

                onSuccess()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value =
                    e.message ?: "Error al guardar el producto"

            } finally {

                _guardando.value = false
            }
        }
    }

    // =====================================================
    // ELIMINAR PRODUCTO
    // =====================================================

    fun eliminarProducto(
        id: Long,
        onSuccess: () -> Unit = {}
    ) {

        if (_guardando.value) return

        _guardando.value = true

        _error.value = null

        _mensaje.value = null

        viewModelScope.launch {

            try {

                repository.eliminar(id)

                _mensaje.value =
                    "Producto eliminado correctamente"

                onSuccess()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value =
                    e.message ?: "Error al eliminar el producto"

            } finally {

                _guardando.value = false
            }
        }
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
