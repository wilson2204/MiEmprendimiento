
package com.miemprendimiento.app.data.repository

import androidx.room.withTransaction
import com.miemprendimiento.app.data.entities.MovimientoStock
import com.miemprendimiento.app.data.entities.TipoMovimientoStock
import com.miemprendimiento.app.data.local.AppDatabase

class StockRepository(
    private val database: AppDatabase
) {

    private val productoDao = database.productoDao()

    private val movimientoDao = database.movimientoStockDao()

    // =====================================================
    // FLUJOS DE INFORMACIÓN
    // =====================================================

    val productos = productoDao.obtenerProductos()

    val movimientos = movimientoDao.obtenerMovimientos()

    val productosStockBajo = productoDao.obtenerStockBajo()

    val productosSinStock = productoDao.obtenerSinStock()

    val totalUnidades = productoDao.obtenerTotalUnidades()

    val valorInventario = productoDao.obtenerValorInventario()

    val valorVenta = productoDao.obtenerValorVenta()

    val gananciaPotencial = productoDao.obtenerGananciaPotencial()

    val totalIngresos = movimientoDao.obtenerTotalIngresos()

    val totalEgresos = movimientoDao.obtenerTotalEgresos()

    val totalMovimientos = movimientoDao.contarMovimientos()

    // =====================================================
    // CONSULTAS
    // =====================================================

    fun obtenerPorProducto(productoId: Long) =
        movimientoDao.obtenerPorProducto(productoId)

    fun obtenerPorTipo(tipo: String) =
        movimientoDao.obtenerPorTipo(tipo)

    fun obtenerPorFecha(desde: Long, hasta: Long) =
        movimientoDao.obtenerPorFecha(desde, hasta)

    fun obtenerUltimosMovimientos(limite: Int = 10) =
        movimientoDao.obtenerUltimosMovimientos(limite)

    fun buscarMovimientos(busqueda: String) =
        if (busqueda.isBlank()) {
            movimientos
        } else {
            movimientoDao.buscarMovimientos(busqueda.trim())
        }

    // =====================================================
    // INGRESAR STOCK
    // =====================================================

    suspend fun ingresarStock(
        productoId: Long,
        cantidad: Int,
        motivo: String,
        observaciones: String = ""
    ): Long {

        return registrarMovimiento(
            productoId = productoId,
            tipo = TipoMovimientoStock.INGRESO,
            cantidad = cantidad,
            motivo = motivo,
            observaciones = observaciones
        )
    }

    // =====================================================
    // RETIRAR STOCK
    // =====================================================

    suspend fun retirarStock(
        productoId: Long,
        cantidad: Int,
        motivo: String,
        observaciones: String = ""
    ): Long {

        return registrarMovimiento(
            productoId = productoId,
            tipo = TipoMovimientoStock.EGRESO,
            cantidad = cantidad,
            motivo = motivo,
            observaciones = observaciones
        )
    }

    // =====================================================
    // AJUSTAR INVENTARIO
    // =====================================================

    suspend fun ajustarStock(
        productoId: Long,
        nuevoStock: Int,
        motivo: String,
        observaciones: String = ""
    ): Long {

        return registrarMovimiento(
            productoId = productoId,
            tipo = TipoMovimientoStock.AJUSTE,
            cantidad = nuevoStock,
            motivo = motivo,
            observaciones = observaciones
        )
    }

    // =====================================================
    // REGISTRAR MOVIMIENTO MEDIANTE TRANSACCIÓN
    // =====================================================

    private suspend fun registrarMovimiento(
        productoId: Long,
        tipo: String,
        cantidad: Int,
        motivo: String,
        observaciones: String
    ): Long = database.withTransaction {

        require(productoId > 0) {
            "Seleccioná un producto válido"
        }

        require(motivo.isNotBlank()) {
            "Ingresá el motivo del movimiento"
        }

        val producto = productoDao.obtenerPorId(productoId)
            ?: throw IllegalArgumentException(
                "El producto no existe"
            )

        require(producto.activo) {
            "El producto ya no está disponible"
        }

        val stockAnterior = producto.stock

        val fecha = System.currentTimeMillis()

        // =================================================
        // CALCULAR NUEVO STOCK
        // =================================================

        val stockPosterior = when (tipo) {

            TipoMovimientoStock.INGRESO -> {

                require(cantidad > 0) {
                    "La cantidad debe ser mayor a cero"
                }

                val resultado =
                    stockAnterior.toLong() + cantidad.toLong()

                require(resultado <= Int.MAX_VALUE.toLong()) {
                    "Se superó el límite de unidades permitido"
                }

                resultado.toInt()
            }

            TipoMovimientoStock.EGRESO -> {

                require(cantidad > 0) {
                    "La cantidad debe ser mayor a cero"
                }

                require(cantidad <= stockAnterior) {
                    "Stock insuficiente. Disponible: $stockAnterior unidades"
                }

                stockAnterior - cantidad
            }

            TipoMovimientoStock.AJUSTE -> {

                require(cantidad >= 0) {
                    "El stock no puede ser negativo"
                }

                require(cantidad != stockAnterior) {
                    "El nuevo stock es igual al stock actual"
                }

                cantidad
            }

            else -> {

                throw IllegalArgumentException(
                    "Tipo de movimiento inválido"
                )
            }
        }

        // =================================================
        // ACTUALIZAR EXISTENCIAS
        // =================================================

        val filasActualizadas = when (tipo) {

            TipoMovimientoStock.INGRESO -> {

                productoDao.ingresarStock(
                    productoId = productoId,
                    cantidad = cantidad,
                    fecha = fecha
                )
            }

            TipoMovimientoStock.EGRESO -> {

                productoDao.retirarStock(
                    productoId = productoId,
                    cantidad = cantidad,
                    fecha = fecha
                )
            }

            TipoMovimientoStock.AJUSTE -> {

                productoDao.ajustarStock(
                    productoId = productoId,
                    nuevoStock = stockPosterior,
                    fecha = fecha
                )
            }

            else -> 0
        }

        check(filasActualizadas == 1) {
            "No se pudo actualizar el stock del producto"
        }

        // =================================================
        // CREAR REGISTRO DEL MOVIMIENTO
        // =================================================

        val movimiento = MovimientoStock(

            productoId = producto.id,

            productoNombre = producto.nombre,

            tipo = tipo,

            cantidad = kotlin.math.abs(
                stockPosterior - stockAnterior
            ),

            stockAnterior = stockAnterior,

            stockPosterior = stockPosterior,

            motivo = motivo.trim(),

            observaciones = observaciones.trim(),

            fecha = fecha
        )

        // =================================================
        // GUARDAR HISTORIAL
        // =================================================

        movimientoDao.insertar(movimiento)
    }
}
