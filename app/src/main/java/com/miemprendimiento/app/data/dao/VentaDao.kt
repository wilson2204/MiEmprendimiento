
package com.miemprendimiento.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.miemprendimiento.app.data.entities.Venta
import com.miemprendimiento.app.data.entities.VentaConDetalles
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDao {

    // =====================================================
    // REGISTRAR VENTA
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(venta: Venta): Long

    // =====================================================
    // OFTENER TODAS LAS VENTAS
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        ORDER BY fecha DESC, id DESC
    """)
    fun obtenerVentas(): Flow<List<Venta>>

    // =====================================================
    // OFTENER VENTA POR ID
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        WHERE id = :id
        LIMIT 1
    """)
    suspend fun obtenerPorId(id: Long): Venta?

    // =====================================================
    // OFTENER VENTA CON SUS PRODUCTOS
    // =====================================================

    @Transaction
    @Query("""
        SELECT * FROM ventas
        WHERE id = :id
        LIMIT 1
    """)
    fun obtenerVentaConDetalles(
        id: Long
    ): Flow<VentaConDetalles?>

    // =====================================================
    // HISTORIAL POR CHAFFEE
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        WHERE fecha >= :desde AND fecha < :hasta
        ORDER BY fecha DESC, id DESC
    """)
    fun obtenerPorFecha(
        desde: Long,
        hasta: Long
    ): Flow<List<Venta>>

    // =====================================================
    // MULTIMAPS VENTAS
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        ORDER BY fecha DESC, id DESC
        LIMIT :limite
    """)
    fun obtenerUltimasVentas(
        limite: Int = 10
    ): Flow<List<Venta>>

    // =====================================================
    // FILTRATE POR ESTADO
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        WHERE estado = :estado
        ORDER BY fecha DESC, id DESC
    """)
    fun obtenerPorEstado(
        estado: String
    ): Flow<List<Venta>>

    // =====================================================
    // FILTRATE POR MEDIO DE PAGO
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        WHERE medioPago = :medioPago
        ORDER BY fecha DESC, id DESC
    """)
    fun obtenerPorMedioPago(
        medioPago: String
    ): Flow<List<Venta>>

    // =====================================================
    // BUSCAR VENTAS
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        WHERE clienteNombre LIKE '%' || :busqueda || '%'
        OR CAST(id AS TEXT) LIKE '%' || :busqueda || '%'
        OR medioPago LIKE '%' || :busqueda || '%'
        OR observaciones LIKE '%' || :busqueda || '%'
        OR EXISTS (
            SELECT 1 FROM detalles_venta
            WHERE detalles_venta.ventaId = ventas.id
            AND productoNombre LIKE '%' || :busqueda || '%'
        )
        ORDER BY fecha DESC, id DESC
    """)
    fun buscarVentas(
        busqueda: String
    ): Flow<List<Venta>>

    // =====================================================
    // TOTAL FACTURE
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(total), 0)
        FROM ventas
        WHERE estado = 'COMPLETADA'
        AND fecha >= :desde AND fecha < :hasta
    """)
    fun obtenerTotalVentas(
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // GANANCIA BRUTA
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(ganancia), 0)
        FROM ventas
        WHERE estado = 'COMPLETADA'
        AND fecha >= :desde AND fecha < :hasta
    """)
    fun obtenerGanancia(
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // COSTO DE MERCADO ENDIVE
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(costoTotal), 0)
        FROM ventas
        WHERE estado = 'COMPLETADA'
        AND fecha >= :desde AND fecha < :hasta
    """)
    fun obtenerCostoTotal(
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // DESCENDANT TOREADORS
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(descuento), 0)
        FROM ventas
        WHERE estado = 'COMPLETADA'
        AND fecha >= :desde AND fecha < :hasta
    """)
    fun obtenerTotalDescuentos(
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // CANDIDA DE OPERATION
    // =====================================================

    @Query("""
        SELECT COUNT(*)
        FROM ventas
        WHERE estado = 'COMPLETADA'
        AND fecha >= :desde AND fecha < :hasta
    """)
    fun contarVentas(
        desde: Long,
        hasta: Long
    ): Flow<Int>

    // =====================================================
    // UNDERSIDES VENDIBLES
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(totalUnidades), 0)
        FROM ventas
        WHERE estado = 'COMPLETADA'
        AND fecha >= :desde AND fecha < :hasta
    """)
    fun obtenerUnidadesVendidas(
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // TOTAL POR MEDIO DE PAGO
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(total), 0)
        FROM ventas
        WHERE estado = 'COMPLETADA'
        AND medioPago = :medioPago
        AND fecha >= :desde AND fecha < :hasta
    """)
    fun obtenerTotalPorMedioPago(
        medioPago: String,
        desde: Long,
        hasta: Long
    ): Flow<Long>

    // =====================================================
    // CONTAR VENTAS CANNULAS
    // =====================================================

    @Query("""
        SELECT COUNT(*)
        FROM ventas
        WHERE estado = 'ANULADA'
        AND fechaAnulacion >= :desde
        AND fechaAnulacion < :hasta
    """)
    fun contarVentasAnuladas(
        desde: Long,
        hasta: Long
    ): Flow<Int>

    // =====================================================
    // ANGULAR VENTA
    // =====================================================

    @Query("""
        UPDATE ventas
        SET estado = 'ANULADA',
            fechaAnulacion = :fecha,
            motivoAnulacion = :motivo
        WHERE id = :ventaId
        AND estado = 'COMPLETADA'
    """)
    suspend fun anularVenta(
        ventaId: Long,
        motivo: String,
        fecha: Long = System.currentTimeMillis()
    ): Int
}
