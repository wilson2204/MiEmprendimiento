
package com.miemprendimiento.app.data.repository

import androidx.room.withTransaction

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.OrigenCliente
import com.miemprendimiento.app.data.local.AppDatabase

import com.miemprendimiento.app.utils.ContactoAndroid
import com.miemprendimiento.app.utils.ContactosManager

import java.time.LocalDate
import java.time.ZoneId

// =====================================================
// RESULTADO DE IMPORTACIÓN
// =====================================================

data class ResultadoImportacionContactos(

    val totalSeleccionados: Int = 0,

    val importados: Int = 0,

    val duplicados: Int = 0,

    val reactivados: Int = 0,

    val omitidos: Int = 0
)

// =====================================================
// REPOSITORY
// =====================================================

class ClienteRepository(
    private val database: AppDatabase
) {

    private val clienteDao = database.clienteDao()

    // =====================================================
    // CLIENTES Y ESTADÍSTICAS
    // =====================================================

    val clientes =
        clienteDao.obtenerClientes()

    val favoritos =
        clienteDao.obtenerFavoritos()

    val clientesImportados =
        clienteDao.obtenerClientesImportados()

    val clientesEliminados =
        clienteDao.obtenerClientesEliminados()

    val clientesSinCompras =
        clienteDao.obtenerClientesSinCompras()

    val totalClientes =
        clienteDao.contarClientes()

    val totalFavoritos =
        clienteDao.contarFavoritos()

    val totalImportados =
        clienteDao.contarImportados()

    // =====================================================
    // OBTENER CLIENTE
    // =====================================================

    suspend fun obtenerPorId(
        id: Long
    ): Cliente? {

        return clienteDao.obtenerPorId(id)
    }

    fun observarCliente(id: Long) =
        clienteDao.observarCliente(id)

    // =====================================================
    // BUSCAR CLIENTES
    // =====================================================

    fun buscarClientes(busqueda: String) =

        if (busqueda.isBlank()) {

            clientes

        } else {

            clienteDao.buscarClientes(

                busqueda = busqueda.trim(),

                telefonoBusqueda = busqueda.filter {
                    it in '0'..'9'
                }
            )
        }

    // =====================================================
    // VALIDAR CLIENTE
    // =====================================================

    private fun validarCliente(cliente: Cliente) {

        require(cliente.nombre.isNotBlank()) {

            "El nombre del cliente es obligatorio."
        }

        require(
            cliente.origen == OrigenCliente.MANUAL ||
                    cliente.origen == OrigenCliente.CONTACTOS
        ) {

            "El origen del cliente no es válido."
        }

        if (cliente.email.isNotBlank()) {

            require(
                android.util.Patterns.EMAIL_ADDRESS
                    .matcher(cliente.email)
                    .matches()
            ) {

                "El correo electrónico no es válido."
            }
        }
    }

    // =====================================================
    // LIMPIAR Y NORMALIZAR DATOS
    // =====================================================

    private fun prepararCliente(
        cliente: Cliente
    ): Cliente {

        return cliente.copy(

            nombre = cliente.nombre.trim(),

            apellido = cliente.apellido.trim(),

            telefono = cliente.telefono.trim(),

            telefonoSecundario =
                cliente.telefonoSecundario.trim(),

            telefonoNormalizado =
                ContactosManager.normalizarTelefono(
                    cliente.telefono
                ),

            email = cliente.email.trim(),

            direccion = cliente.direccion.trim(),

            localidad = cliente.localidad.trim(),

            provincia = cliente.provincia.trim(),

            codigoPostal = cliente.codigoPostal.trim(),

            observaciones = cliente.observaciones.trim(),

            contactoLookupKey = cliente.contactoLookupKey
                ?.trim()
                ?.takeIf { it.isNotBlank() },

            fechaActualizacion = System.currentTimeMillis()
        )
    }

    // =====================================================
    // BUSCAR CLIENTE DUPLICADO
    // =====================================================

    private suspend fun buscarDuplicado(

        cliente: Cliente,

        excluirId: Long = 0

    ): Cliente? {

        // Primero verificar la referencia de Android.

        val lookupKey = cliente.contactoLookupKey

        if (!lookupKey.isNullOrBlank()) {

            val existente =
                clienteDao.buscarPorContactoLookupKey(
                    lookupKey
                )

            if (
                existente != null &&
                existente.id != excluirId
            ) {

                return existente
            }
        }

        // Comparar el teléfono principal normalizado.

        if (cliente.telefonoNormalizado.isNotBlank()) {

            val existente =
                clienteDao.buscarPorTelefono(

                    telefono = cliente.telefonoNormalizado,

                    excluirId = excluirId
                )

            if (existente != null) {

                return existente
            }
        }

        return null
    }

    // =====================================================
    // CREAR CLIENTE
    // =====================================================

    suspend fun insertar(
        cliente: Cliente
    ): Long = database.withTransaction {

        val preparado = prepararCliente(cliente)

        validarCliente(preparado)

        val duplicado = buscarDuplicado(preparado)

        require(duplicado == null) {

            if (duplicado?.activo == false) {

                "Ya existe un cliente eliminado con estos datos. " +
                        "Podés recuperarlo."

            } else {

                "Ya existe un cliente registrado con estos datos."
            }
        }

        val fecha = System.currentTimeMillis()

        clienteDao.insertar(

            preparado.copy(

                id = 0,

                activo = true,

                fechaCreacion = fecha,

                fechaActualizacion = fecha
            )
        )
    }

    // =====================================================
    // ACTUALIZAR CLIENTE
    // =====================================================

    suspend fun actualizar(
        cliente: Cliente
    ) = database.withTransaction {

        val existente =
            clienteDao.obtenerPorId(cliente.id)

                ?: throw IllegalArgumentException(
                    "El cliente no existe."
                )

        require(existente.activo) {

            "El cliente está eliminado."
        }

        val preparado = prepararCliente(

            cliente.copy(

                id = existente.id,

                activo = existente.activo,

                origen = existente.origen,

                contactoId = existente.contactoId,

                contactoLookupKey =
                    existente.contactoLookupKey,

                fechaCreacion = existente.fechaCreacion
            )
        )

        validarCliente(preparado)

        val duplicado = buscarDuplicado(

            cliente = preparado,

            excluirId = existente.id
        )

        require(duplicado == null) {

            "Otro cliente ya tiene registrados estos datos."
        }

        clienteDao.actualizar(preparado)
    }

    // =====================================================
    // ELIMINAR CLIENTE
    // =====================================================

    suspend fun eliminar(
        id: Long
    ) = database.withTransaction {

        val cliente = clienteDao.obtenerPorId(id)

            ?: throw IllegalArgumentException(
                "El cliente no existe."
            )

        require(cliente.activo) {

            "El cliente ya está eliminado."
        }

        clienteDao.eliminar(id)
    }

    // =====================================================
    // RECUPERAR CLIENTE
    // =====================================================

    suspend fun reactivar(
        id: Long
    ) = database.withTransaction {

        val cliente = clienteDao.obtenerPorId(id)

            ?: throw IllegalArgumentException(
                "El cliente no existe."
            )

        require(!cliente.activo) {

            "El cliente ya está activo."
        }

        val duplicado = buscarDuplicado(

            cliente = cliente,

            excluirId = cliente.id
        )

        require(duplicado?.activo != true) {

            "Ya existe un cliente activo con estos datos."
        }

        clienteDao.reactivar(id)
    }

    // =====================================================
    // FAVORITOS
    // =====================================================

    suspend fun cambiarFavorito(

        id: Long,

        favorito: Boolean

    ) = database.withTransaction {

        val cliente = clienteDao.obtenerPorId(id)

            ?: throw IllegalArgumentException(
                "El cliente no existe."
            )

        require(cliente.activo) {

            "El cliente está eliminado."
        }

        clienteDao.cambiarFavorito(

            id = id,

            favorito = favorito
        )
    }

    // =====================================================
    // IMPORTAR CONTACTOS
    // =====================================================

    suspend fun importarContactos(

        contactos: List<ContactoAndroid>,

        recuperarEliminados: Boolean = false

    ): ResultadoImportacionContactos =
        database.withTransaction {

            var importados = 0

            var duplicados = 0

            var reactivados = 0

            var omitidos = 0

            contactos.forEach { contacto ->

                val cliente = prepararCliente(

                    ContactosManager.convertirACliente(
                        contacto
                    )
                )

                // Omitir contactos sin nombre.

                if (cliente.nombre.isBlank()) {

                    omitidos++

                    return@forEach
                }

                val duplicado = buscarDuplicado(cliente)

                // =========================================
                // CONTACTO YA REGISTRADO
                // =========================================

                if (duplicado != null) {

                    if (
                        !duplicado.activo &&
                        recuperarEliminados
                    ) {

                        val otroDuplicado = buscarDuplicado(
                            cliente = duplicado,
                            excluirId = duplicado.id
                        )

                        if (otroDuplicado?.activo == true) {

                            duplicados++

                        } else {

                            clienteDao.reactivar(
                                duplicado.id
                            )

                            reactivados++
                        }

                    } else {

                        duplicados++
                    }

                    return@forEach
                }

                // =========================================
                // NUEVO CLIENTE IMPORTADO
                // =========================================

                val fecha = System.currentTimeMillis()

                clienteDao.insertar(

                    cliente.copy(

                        id = 0,

                        activo = true,

                        origen = OrigenCliente.CONTACTOS,

                        fechaCreacion = fecha,

                        fechaActualizacion = fecha
                    )
                )

                importados++
            }

            ResultadoImportacionContactos(

                totalSeleccionados = contactos.size,

                importados = importados,

                duplicados = duplicados,

                reactivados = reactivados,

                omitidos = omitidos
            )
        }

    // =====================================================
    // IDENTIFICAR CONTACTOS REGISTRADOS
    // =====================================================

    suspend fun obtenerLookupKeysImportadas(): Set<String> {

        return clienteDao
            .obtenerLookupKeysImportadas()
            .toSet()
    }

    suspend fun obtenerTelefonosRegistrados(): Set<String> {

        return clienteDao
            .obtenerTelefonosRegistrados()
            .toSet()
    }

    // =====================================================
    // HISTORIAL COMERCIAL
    // =====================================================

    fun obtenerVentasCliente(clienteId: Long) =

        clienteDao.obtenerVentasCliente(clienteId)

    fun obtenerTotalComprado(clienteId: Long) =

        clienteDao.obtenerTotalComprado(clienteId)

    fun contarComprasCliente(clienteId: Long) =

        clienteDao.contarComprasCliente(clienteId)

    fun obtenerUnidadesCompradas(clienteId: Long) =

        clienteDao.obtenerUnidadesCompradas(clienteId)

    fun obtenerGananciaCliente(clienteId: Long) =

        clienteDao.obtenerGananciaCliente(clienteId)

    fun obtenerUltimaCompra(clienteId: Long) =

        clienteDao.obtenerUltimaCompra(clienteId)

    fun obtenerTicketPromedio(clienteId: Long) =

        clienteDao.obtenerTicketPromedio(clienteId)

    // =====================================================
    // MEJORES CLIENTES
    // =====================================================

    fun obtenerMejoresClientes(limite: Int = 10) =

        clienteDao.obtenerMejoresClientes(
            limite.coerceAtLeast(1)
        )

    // =====================================================
    // CLIENTES NUEVOS POR PERÍODO
    // =====================================================

    fun contarClientesPorFecha(

        desde: Long,

        hasta: Long

    ) = clienteDao.contarClientesPorFecha(

        desde,

        hasta
    )

    // =====================================================
    // RANGO DEL MES ACTUAL
    // =====================================================

    fun obtenerRangoMesActual(): Pair<Long, Long> {

        val zona = ZoneId.systemDefault()

        val inicioMes = LocalDate.now(zona)
            .withDayOfMonth(1)

        val inicioMesSiguiente =
            inicioMes.plusMonths(1)

        val desde = inicioMes
            .atStartOfDay(zona)
            .toInstant()
            .toEpochMilli()

        val hasta = inicioMesSiguiente
            .atStartOfDay(zona)
            .toInstant()
            .toEpochMilli()

        return Pair(desde, hasta)
    }
}
