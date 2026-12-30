
package com.miemprendimiento.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import androidx.room.OnConflictStrategy
import com.miemprendimiento.app.data.entities.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    // =====================================================
    // OBTENER PRODUCTOS ACTIVOS
    // =====================================================

    @Query(
        """
        SELECT * FROM productos
        WHERE activo = 1
        ORDER BY nombre ASC
        """
    )
    fun obtenerProductos(): Flow<List<Producto>>

    // =====================================================
    // OBTENER PRODUCTO POR ID
    // =====================================================

    @Query(
        """
        SELECT * FROM productos
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun obtenerPorId(
        id: Long
    ): Producto?

    // =====================================================
    // INSERTAR PRODUCTO
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(
        producto: Producto
    ): Long

    // =====================================================
    // ACTUALIZAR PRODUCTO
    // =====================================================

    @Update
    suspend fun actualizar(
        producto: Producto
    )

    // =====================================================
    // ELIMINACIÓN LÓGICA
    // =====================================================

    @Query(
        """
        UPDATE productos
        SET activo = 0,
            fechaActualizacion = :fecha
        WHERE id = :id
        """
    )
    suspend fun eliminar(
        id: Long,
        fecha: Long = System.currentTimeMillis()
    )

    // =====================================================
    // BUSCAR PRODUCTOS
    // =====================================================

    @Query(
        """
        SELECT * FROM productos
        WHERE activo = 1
        AND (
            nombre LIKE '%' || :busqueda || '%'
            OR categoria LIKE '%' || :busqueda || '%'
            OR aroma LIKE '%' || :busqueda || '%'
            OR codigo LIKE '%' || :busqueda || '%'
            OR presentacion LIKE '%' || :busqueda || '%'
        )
        ORDER BY nombre ASC
        """
    )
    fun buscarProductos(
        busqueda: String
    ): Flow<List<Producto>>

    // =====================================================
    // PRODUCTOS CON STOCK BAJO
    // =====================================================

    @Query(
        """
        SELECT * FROM productos
        WHERE activo = 1
        AND stock <= stockMinimo
        ORDER BY stock ASC
        """
    )
    fun obtenerStockBajo(): Flow<List<Producto>>

    // =====================================================
    // PRODUCTOS SIN STOCK
    // =====================================================

    @Query(
        """
        SELECT * FROM productos
        WHERE activo = 1
        AND stock = 0
        ORDER BY nombre ASC
        """
    )
    fun obtenerSinStock(): Flow<List<Producto>>

    // =====================================================
    // CONTAR PRODUCTOS
    // =====================================================

    @Query(
        """
        SELECT COUNT(*) FROM productos
        WHERE activo = 1
        """
    )
    fun contarProductos(): Flow<Int>

    // =====================================================
    // TOTAL DE UNIDADES
    // =====================================================

    @Query(
        """
        SELECT COALESCE(SUM(stock), 0)
        FROM productos
        WHERE activo = 1
        """
    )
    fun obtenerTotalUnidades(): Flow<Long>

    // =====================================================
    // VALOR DEL INVENTARIO AL COSTO
    // =====================================================

    @Query(
        """
        SELECT COALESCE(SUM(costo * stock), 0)
        FROM productos
        WHERE activo = 1
        """
    )
    fun obtenerValorInventario(): Flow<Long>

    // =====================================================
    // VALOR POTENCIAL DE VENTA
    // =====================================================

    @Query(
        """
        SELECT COALESCE(SUM(precioVenta * stock), 0)
        FROM productos
        WHERE activo = 1
        """
    )
    fun obtenerValorVenta(): Flow<Long>

    // =====================================================
    // GANANCIA POTENCIAL DEL INVENTARIO
    // =====================================================

    @Query(
        """
        SELECT COALESCE(
            SUM((precioVenta - costo) * stock), 0
        )
        FROM productos
        WHERE activo = 1
        """
    )
    fun obtenerGananciaPotencial(): Flow<Long>

    // =====================================================
    // OBTENER STOCK ACTUAL
    // =====================================================

    @Query(
        """
        SELECT stock FROM productos
        WHERE id = :productoId
        AND activo = 1
        LIMIT 1
        """
    )
    suspend fun obtenerStockActual(
        productoId: Long
    ): Int?

    // =====================================================
    // INGRESAR STOCK
    // =====================================================

    @Query(
        """
        UPDATE productos
        SET stock = stock + :cantidad,
            fechaActualizacion = :fecha
        WHERE id = :productoId
        AND activo = 1
        AND :cantidad > 0
        AND stock + :cantidad <= 2147483647
        """
    )
    suspend fun ingresarStock(
        productoId: Long,
        cantidad: Int,
        fecha: Long = System.currentTimeMillis()
    ): Int

    // =====================================================
    // RETIRAR STOCK
    // =====================================================

    @Query(
        """
        UPDATE productos
        SET stock = stock - :cantidad,
            fechaActualizacion = :fecha
        WHERE id = :productoId
        AND activo = 1
        AND :cantidad > 0
        AND stock >= :cantidad
        """
    )
    suspend fun retirarStock(
        productoId: Long,
        cantidad: Int,
        fecha: Long = System.currentTimeMillis()
    ): Int

    // =====================================================
    // AJUSTAR STOCK
    // =====================================================

    @Query(
        """
        UPDATE productos
        SET stock = :nuevoStock,
            fechaActualizacion = :fecha
        WHERE id = :productoId
        AND activo = 1
        AND :nuevoStock >= 0
        """
    )
    suspend fun ajustarStock(
        productoId: Long,
        nuevoStock: Int,
        fecha: Long = System.currentTimeMillis()
    ): Int

    // =====================================================
    // PRODUCTOS DISPONIBLES PARA VENTAS
    // =====================================================

    @Query(
        """
        SELECT * FROM productos
        WHERE activo = 1
        AND stock > 0
        ORDER BY nombre ASC
        """
    )
    fun obtenerProductosDisponibles(): Flow<List<Producto>>
}
