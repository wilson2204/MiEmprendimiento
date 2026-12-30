
package com.miemprendimiento.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.miemprendimiento.app.data.entities.MovimientoStock
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoStockDao {

    // =====================================================
    // REGISTRAR MOVIMIENTO
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(
        movimiento: MovimientoStock
    ): Long

    // =====================================================
    // OBTENER TODOS LOS MOVIMIENTOS
    // =====================================================

    @Query(
        """
        SELECT * FROM movimientos_stock
        ORDER BY fecha DESC, id DESC
        """
    )
    fun obtenerMovimientos(): Flow<List<MovimientoStock>>

    // =====================================================
    // OBTENER MOVIMIENTOS POR PRODUCTO
    // =====================================================

    @Query(
        """
        SELECT * FROM movimientos_stock
        WHERE productoId = :productoId
        ORDER BY fecha DESC, id DESC
        """
    )
    fun obtenerPorProducto(
        productoId: Long
    ): Flow<List<MovimientoStock>>

    // =====================================================
    // OBTENER MOVIMIENTOS POR TIPO
    // =====================================================

    @Query(
        """
        SELECT * FROM movimientos_stock
        WHERE tipo = :tipo
        ORDER BY fecha DESC, id DESC
        """
    )
    fun obtenerPorTipo(
        tipo: String
    ): Flow<List<MovimientoStock>>

    // =====================================================
    // OBTENER MOVIMIENTOS POR FECHA
    // =====================================================

    @Query(
        """
        SELECT * FROM movimientos_stock
        WHERE fecha BETWEEN :desde AND :hasta
        ORDER BY fecha DESC, id DESC
        """
    )
    fun obtenerPorFecha(
        desde: Long,
        hasta: Long
    ): Flow<List<MovimientoStock>>

    // =====================================================
    // BUSCAR MOVIMIENTOS
    // =====================================================

    @Query(
        """
        SELECT * FROM movimientos_stock
        WHERE productoNombre LIKE '%' || :busqueda || '%'
        OR motivo LIKE '%' || :busqueda || '%'
        OR observaciones LIKE '%' || :busqueda || '%'
        ORDER BY fecha DESC, id DESC
        """
    )
    fun buscarMovimientos(
        busqueda: String
    ): Flow<List<MovimientoStock>>

    // =====================================================
    // OBTENER MOVIMIENTO POR ID
    // =====================================================

    @Query(
        """
        SELECT * FROM movimientos_stock
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun obtenerPorId(
        id: Long
    ): MovimientoStock?

    // =====================================================
    // ÚLTIMOS MOVIMIENTOS
    // =====================================================

    @Query(
        """
        SELECT * FROM movimientos_stock
        ORDER BY fecha DESC, id DESC
        LIMIT :limite
        """
    )
    fun obtenerUltimosMovimientos(
        limite: Int = 10
    ): Flow<List<MovimientoStock>>

    // =====================================================
    // CONTAR MOVIMIENTOS
    // =====================================================

    @Query(
        """
        SELECT COUNT(*) FROM movimientos_stock
        """
    )
    fun contarMovimientos(): Flow<Int>

    // =====================================================
    // TOTAL DE UNIDADES INGRESADAS
    // =====================================================

    @Query(
        """
        SELECT COALESCE(
            SUM(stockPosterior - stockAnterior), 0
        )
        FROM movimientos_stock
        WHERE stockPosterior > stockAnterior
        """
    )
    fun obtenerTotalIngresos(): Flow<Long>

    // =====================================================
    // TOTAL DE UNIDADES RETIRADAS
    // =====================================================

    @Query(
        """
        SELECT COALESCE(
            SUM(stockAnterior - stockPosterior), 0
        )
        FROM movimientos_stock
        WHERE stockPosterior < stockAnterior
        """
    )
    fun obtenerTotalEgresos(): Flow<Long>
}
