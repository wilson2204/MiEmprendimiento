
package com.miemprendimiento.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import androidx.room.OnConflictStrategy

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.Venta

import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    // =====================================================
    // OBTENER CLIENTES
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE activo = 1
        ORDER BY nombre COLLATE NOCASE ASC,
                 apellido COLLATE NOCASE ASC
    """)
    fun obtenerClientes(): Flow<List<Cliente>>

    @Query("""
        SELECT * FROM clientes
        WHERE id = :id
        LIMIT 1
    """)
    suspend fun obtenerPorId(id: Long): Cliente?

    @Query("""
        SELECT * FROM clientes
        WHERE id = :id
        LIMIT 1
    """)
    fun observarCliente(id: Long): Flow<Cliente?>

    // =====================================================
    // CREAR CLIENTE
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(cliente: Cliente): Long

    // =====================================================
    // ACTUALIZAR CLIENTE
    // =====================================================

    @Update
    suspend fun actualizar(cliente: Cliente)

    // =====================================================
    // ELIMINACIÓN LÓGICA
    // =====================================================

    @Query("""
        UPDATE clientes
        SET activo = 0,
            fechaActualizacion = :fecha
        WHERE id = :id
    """)
    suspend fun eliminar(
        id: Long,
        fecha: Long = System.currentTimeMillis()
    )

    // =====================================================
    // REACTIVAR CLIENTE
    // =====================================================

    @Query("""
        UPDATE clientes
        SET activo = 1,
            fechaActualizacion = :fecha
        WHERE id = :id
    """)
    suspend fun reactivar(
        id: Long,
        fecha: Long = System.currentTimeMillis()
    )

    // =====================================================
    // BUSCADOR
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE activo = 1
        AND (
            nombre LIKE '%' || :busqueda || '%'
            OR apellido LIKE '%' || :busqueda || '%'
            OR (nombre || ' ' || apellido)
                LIKE '%' || :busqueda || '%'
            OR telefono LIKE '%' || :busqueda || '%'
            OR telefonoSecundario LIKE '%' || :busqueda || '%'
            OR (
                :telefonoBusqueda != ''
                AND telefonoNormalizado
                    LIKE '%' || :telefonoBusqueda || '%'
            )
            OR email LIKE '%' || :busqueda || '%'
            OR direccion LIKE '%' || :busqueda || '%'
            OR localidad LIKE '%' || :busqueda || '%'
        )
        ORDER BY nombre COLLATE NOCASE ASC,
                 apellido COLLATE NOCASE ASC
    """)
    fun buscarClientes(
        busqueda: String,
        telefonoBusqueda: String = ""
    ): Flow<List<Cliente>>

    // =====================================================
    // CLIENTES FAVORITOS
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE activo = 1
        AND favorito = 1
        ORDER BY nombre COLLATE NOCASE ASC
    """)
    fun obtenerFavoritos(): Flow<List<Cliente>>

    @Query("""
        UPDATE clientes
        SET favorito = :favorito,
            fechaActualizacion = :fecha
        WHERE id = :id
        AND activo = 1
    """)
    suspend fun cambiarFavorito(
        id: Long,
        favorito: Boolean,
        fecha: Long = System.currentTimeMillis()
    )

    // =====================================================
    // DETECTAR TELÉFONOS DUPLICADOS
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE telefonoNormalizado = :telefono
        AND :telefono != ''
        AND id != :excluirId
        ORDER BY activo DESC, id ASC
        LIMIT 1
    """)
    suspend fun buscarPorTelefono(
        telefono: String,
        excluirId: Long = 0
    ): Cliente?

    // =====================================================
    // DETECTAR CONTACTOS YA IMPORTADOS
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE contactoLookupKey = :lookupKey
        AND :lookupKey != ''
        ORDER BY activo DESC, id ASC
        LIMIT 1
    """)
    suspend fun buscarPorContactoLookupKey(
        lookupKey: String
    ): Cliente?

    @Query("""
        SELECT * FROM clientes
        WHERE contactoId = :contactoId
        ORDER BY activo DESC, id ASC
        LIMIT 1
    """)
    suspend fun buscarPorContactoId(
        contactoId: Long
    ): Cliente?

    // =====================================================
    // CONTACTOS IMPORTADOS
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE activo = 1
        AND origen = 'CONTACTOS'
        ORDER BY nombre COLLATE NOCASE ASC
    """)
    fun obtenerClientesImportados(): Flow<List<Cliente>>

    @Query("""
        SELECT contactoLookupKey FROM clientes
        WHERE contactoLookupKey IS NOT NULL
        AND contactoLookupKey != ''
    """)
    suspend fun obtenerLookupKeysImportadas(): List<String>

    @Query("""
        SELECT telefonoNormalizado FROM clientes
        WHERE telefonoNormalizado != ''
    """)
    suspend fun obtenerTelefonosRegistrados(): List<String>

    // =====================================================
    // ESTADÍSTICAS GENERALES
    // =====================================================

    @Query("""
        SELECT COUNT(*) FROM clientes
        WHERE activo = 1
    """)
    fun contarClientes(): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM clientes
        WHERE activo = 1
        AND favorito = 1
    """)
    fun contarFavoritos(): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM clientes
        WHERE activo = 1
        AND origen = 'CONTACTOS'
    """)
    fun contarImportados(): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM clientes
        WHERE activo = 1
        AND fechaCreacion >= :desde
        AND fechaCreacion < :hasta
    """)
    fun contarClientesPorFecha(
        desde: Long,
        hasta: Long
    ): Flow<Int>

    // =====================================================
    // HISTORIAL DE VENTAS DEL CLIENTE
    // =====================================================

    @Query("""
        SELECT * FROM ventas
        WHERE clienteId = :clienteId
        ORDER BY fecha DESC, id DESC
    """)
    fun obtenerVentasCliente(
        clienteId: Long
    ): Flow<List<Venta>>

    // =====================================================
    // TOTAL COMPRADO
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(total), 0)
        FROM ventas
        WHERE clienteId = :clienteId
        AND estado = 'COMPLETADA'
    """)
    fun obtenerTotalComprado(
        clienteId: Long
    ): Flow<Long>

    // =====================================================
    // CANTIDAD DE COMPRAS
    // =====================================================

    @Query("""
        SELECT COUNT(*) FROM ventas
        WHERE clienteId = :clienteId
        AND estado = 'COMPLETADA'
    """)
    fun contarComprasCliente(
        clienteId: Long
    ): Flow<Int>

    // =====================================================
    // UNIDADES COMPRADAS
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(totalUnidades), 0)
        FROM ventas
        WHERE clienteId = :clienteId
        AND estado = 'COMPLETADA'
    """)
    fun obtenerUnidadesCompradas(
        clienteId: Long
    ): Flow<Long>

    // =====================================================
    // GANANCIA GENERADA POR EL CLIENTE
    // =====================================================

    @Query("""
        SELECT COALESCE(SUM(ganancia), 0)
        FROM ventas
        WHERE clienteId = :clienteId
        AND estado = 'COMPLETADA'
    """)
    fun obtenerGananciaCliente(
        clienteId: Long
    ): Flow<Long>

    // =====================================================
    // ÚLTIMA COMPRA
    // =====================================================

    @Query("""
        SELECT MAX(fecha) FROM ventas
        WHERE clienteId = :clienteId
        AND estado = 'COMPLETADA'
    """)
    fun obtenerUltimaCompra(
        clienteId: Long
    ): Flow<Long?>

    // =====================================================
    // TICKET PROMEDIO DEL CLIENTE
    // =====================================================

    @Query("""
        SELECT COALESCE(
            SUM(total) / NULLIF(COUNT(*), 0),
            0
        )
        FROM ventas
        WHERE clienteId = :clienteId
        AND estado = 'COMPLETADA'
    """)
    fun obtenerTicketPromedio(
        clienteId: Long
    ): Flow<Long>

    // =====================================================
    // CLIENTES CON MAYOR VOLUMEN DE COMPRAS
    // =====================================================

    @Query("""
        SELECT clientes.*
        FROM clientes
        INNER JOIN ventas
            ON ventas.clienteId = clientes.id
        WHERE clientes.activo = 1
        AND ventas.estado = 'COMPLETADA'
        GROUP BY clientes.id
        ORDER BY SUM(ventas.total) DESC,
                 clientes.id ASC
        LIMIT :limite
    """)
    fun obtenerMejoresClientes(
        limite: Int = 10
    ): Flow<List<Cliente>>

    // =====================================================
    // CLIENTES SIN COMPRAS
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE activo = 1
        AND NOT EXISTS (
            SELECT 1 FROM ventas
            WHERE ventas.clienteId = clientes.id
            AND ventas.estado = 'COMPLETADA'
        )
        ORDER BY nombre COLLATE NOCASE ASC
    """)
    fun obtenerClientesSinCompras(): Flow<List<Cliente>>

    // =====================================================
    // CLIENTES ELIMINADOS
    // =====================================================

    @Query("""
        SELECT * FROM clientes
        WHERE activo = 0
        ORDER BY fechaActualizacion DESC
    """)
    fun obtenerClientesEliminados(): Flow<List<Cliente>>
}
