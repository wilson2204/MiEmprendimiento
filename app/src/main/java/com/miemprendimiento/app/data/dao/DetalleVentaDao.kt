
package com.miemprendimiento.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.miemprendimiento.app.data.entities.DetalleVenta
import kotlinx.coroutines.flow.Flow

@Dao
interface DetalleVentaDao {

    // =====================================================
    // INSERTAR DETALLE
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(
        detalle: DetalleVenta
    ): Long

    // =====================================================
    // INSERTAR TODOS LOS PRODUCTOS DE UNA VENTA
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarDetalles(
        detalles: List<DetalleVenta>
    ): List<Long>

    // =====================================================
    // OBTENER DETALLES DE UNA VENTA
    // =====================================================

    @Query("""
        SELECT * FROM detalles_venta
        WHERE ventaId = :ventaId
        ORDER BY id ASC
    """)
    fun obtenerPorVenta(
        ventaId: Long
    ): Flow<List<DetalleVenta>>

    // =====================================================
    // CONSULTA DIRECTA PARA TRANSACCIONES
    // =====================================================

    @Query("""
        SELECT * FROM detalles_venta
        WHERE ventaId = :ventaId
        ORDER BY id ASC
    """)
    suspend fun obtenerDetallesDirectos(
        ventaId: Long
    ): List<DetalleVenta>

    // =====================================================
    // HISTORIAL DE UN PRODUCTO
    // =====================================================

    @Query("""
        SELECT detalles_venta.*
        FROM detalles_venta
        INNER JOIN ventas
        ON ventas.id = detalles_venta.ventaId
        WHERE detalles_venta.productoId = :productoId
        ORDER BY ventas.fecha DESC,
                 detalles_venta.id DESC
    """)
    fun obtenerPorProducto(
        productoId: Long
    ): Flow<List<DetalleVenta>>

    // =====================================================
    // UNIDADES VENDIDAS DE UN PRODUCTO
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(detalles_venta.cantidad), 0)
        FROM detalles_venta
        INNER JOIN ventas
        ON ventas.id = detalles_venta.ventaId
        WHERE detalles_venta.productoId = :productoId
        AND ventas.estado = 'COMPLETADA'
        AND ventas.fecha >= :desde
        AND ventas.fecha < :hasta
    """)
    fun obtenerUnidadesVendidas(
        productoId: Long,
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // IMPORTE BRUTO VENDIDO POR PRODUCTO
    // ANTES DEL DESCUENTO GENERAL
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(detalles_venta.subtotal), 0)
        FROM detalles_venta
        INNER JOIN ventas
        ON ventas.id = detalles_venta.ventaId
        WHERE detalles_venta.productoId = :productoId
        AND ventas.estado = 'COMPLETADA'
        AND ventas.fecha >= :desde
        AND ventas.fecha < :hasta
    """)
    fun obtenerImporteBrutoProducto(
        productoId: Long,
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // GANANCIA POR PRODUCTO
    // ANTES DEL DESCUENTO GENERAL
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(detalles_venta.ganancia), 0)
        FROM detalles_venta
        INNER JOIN ventas
        ON ventas.id = detalles_venta.ventaId
        WHERE detalles_venta.productoId = :productoId
        AND ventas.estado = 'COMPLETADA'
        AND ventas.fecha >= :desde
        AND ventas.fecha < :hasta
    """)
    fun obtenerGananciaBrutaProducto(
        productoId: Long,
        desde: Long,
        hasta: Long
    ): Flow<Long>
}
