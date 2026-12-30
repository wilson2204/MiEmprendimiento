
package com.miemprendimiento.app.data.repository

import androidx.room.withTransaction
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.MovimientoStock
import com.miemprendimiento.app.data.entities.TipoMovimientoStock
import com.miemprendimiento.app.data.local.AppDatabase
import kotlinx.coroutines.flow.Flow

class ProductoRepository(
    private val database: AppDatabase
) {

    private val productoDao = database.productoDao()

    private val movimientoDao = database.movimientoStockDao()

    // =====================================================
    // FLUJOS DE PRODUCTOS
    // =====================================================

    val productos: Flow<List<Producto>> =
        productoDao.obtenerProductos()

    val totalProductos: Flow<Int> =
        productoDao.contarProductos()

    val totalUnidades: Flow<Long> =
        productoDao.obtenerTotalUnidades()

    val valorInventario: Flow<Long> =
        productoDao.obtenerValorInventario()

    val valorVenta: Flow<Long> =
        productoDao.obtenerValorVenta()

    val gananciaPotencial: Flow<Long> =
        productoDao.obtenerGananciaPotencial()

    val productosStockBajo: Flow<List<Producto>> =
        productoDao.obtenerStockBajo()

    val productosSinStock: Flow<List<Producto>> =
        productoDao.obtenerSinStock()

    // =====================================================
    // OBTENER PRODUCTO POR ID
    // =====================================================

    suspend fun obtenerPorId(
        id: Long
    ): Producto? {

        return productoDao.obtenerPorId(id)
    }

    // =====================================================
    // CREAR PRODUCTO
    // =====================================================

    suspend fun insertar(
        producto: Producto
    ): Long = database.withTransaction {

        validarProducto(producto)

        val fecha = System.currentTimeMillis()

        val nuevoProducto = producto.copy(

            id = 0,

            nombre = producto.nombre.trim(),

            descripcion = producto.descripcion.trim(),

            categoria = producto.categoria.trim(),

            aroma = producto.aroma.trim(),

            presentacion = producto.presentacion.trim(),

            codigo = producto.codigo.trim(),

            activo = true,

            fechaCreacion = fecha,

            fechaActualizacion = fecha
        )

        // GUARDAR PRODUCTO

        val productoId = productoDao.insertar(
            nuevoProducto
        )

        check(productoId > 0) {
            "No se pudo crear el producto"
        }

        // REGISTRAR STOCK INICIAL

        if (nuevoProducto.stock > 0) {

            val movimientoInicial = MovimientoStock(

                productoId = productoId,

                productoNombre = nuevoProducto.nombre,

                tipo = TipoMovimientoStock.INICIAL,

                cantidad = nuevoProducto.stock,

                stockAnterior = 0,

                stockPosterior = nuevoProducto.stock,

                motivo = "Stock inicial",

                observaciones =
                    "Existencias registradas al crear el producto",

                fecha = fecha
            )

            movimientoDao.insertar(
                movimientoInicial
            )
        }

        productoId
    }

    // =====================================================
    // ACTUALIZAR PRODUCTO
    // =====================================================

    suspend fun actualizar(
        producto: Producto
    ) {

        database.withTransaction {

            require(producto.id > 0) {
                "El producto no tiene un ID válido"
            }

            val productoActual =
                productoDao.obtenerPorId(producto.id)
                    ?: throw IllegalArgumentException(
                        "El producto no existe"
                    )

            require(productoActual.activo) {
                "El producto ya no está disponible"
            }

            // CONSERVAR STOCK REAL DE LA BASE DE DATOS

            val productoActualizado = producto.copy(

                nombre = producto.nombre.trim(),

                descripcion = producto.descripcion.trim(),

                categoria = producto.categoria.trim(),

                aroma = producto.aroma.trim(),

                presentacion = producto.presentacion.trim(),

                codigo = producto.codigo.trim(),

                stock = productoActual.stock,

                activo = productoActual.activo,

                fechaCreacion = productoActual.fechaCreacion,

                fechaActualizacion =
                    System.currentTimeMillis()
            )

            validarProducto(productoActualizado)

            productoDao.actualizar(
                productoActualizado
            )
        }
    }

    // =====================================================
    // ELIMINACIÓN LÓGICA
    // =====================================================

    suspend fun eliminar(
        id: Long
    ) {

        database.withTransaction {

            require(id > 0) {
                "Identificador de producto inválido"
            }

            val producto =
                productoDao.obtenerPorId(id)
                    ?: throw IllegalArgumentException(
                        "El producto no existe"
                    )

            require(producto.activo) {
                "El producto ya fue eliminado"
            }

            // EVITAR ELIMINAR PRODUCTOS CON EXISTENCIAS

            require(producto.stock == 0) {
                "No podés eliminar un producto con stock disponible. " +
                        "Primero registrá un egreso o ajuste de inventario."
            }

            productoDao.eliminar(
                id = id,
                fecha = System.currentTimeMillis()
            )
        }
    }

    // =====================================================
    // BUSCAR PRODUCTOS
    // =====================================================

    fun buscarProductos(
        busqueda: String
    ): Flow<List<Producto>> {

        return if (busqueda.isBlank()) {

            productos

        } else {

            productoDao.buscarProductos(
                busqueda.trim()
            )
        }
    }

    // =====================================================
    // VALIDACIONES
    // =====================================================

    private fun validarProducto(
        producto: Producto
    ) {

        require(producto.nombre.isNotBlank()) {
            "Ingresá el nombre del producto"
        }

        require(producto.costo >= 0) {
            "El costo no puede ser negativo"
        }

        require(producto.precioVenta >= 0) {
            "El precio no puede ser negativo"
        }

        require(producto.stock >= 0) {
            "El stock no puede ser negativo"
        }

        require(producto.stockMinimo >= 0) {
            "El stock mínimo no puede ser negativo"
        }
    }
}
