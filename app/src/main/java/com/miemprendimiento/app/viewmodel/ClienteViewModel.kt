
package com.miemprendimiento.app.viewmodel

import android.app.Application

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.Venta
import com.miemprendimiento.app.data.entities.OrigenCliente

import com.miemprendimiento.app.data.local.AppDatabase

import com.miemprendimiento.app.data.repository.ClienteRepository
import com.miemprendimiento.app.data.repository.ResultadoImportacionContactos

import com.miemprendimiento.app.utils.ContactoAndroid
import com.miemprendimiento.app.utils.ContactosManager

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// =====================================================
// FILTROS DE CLIENTES
// =====================================================

object FiltroCliente {

    const val TODOS = "TODOS"

    const val FAVORITOS = "FAVORITOS"

    const val IMPORTADOS = "IMPORTADOS"

    const val MANUALES = "MANUALES"

    const val SIN_COMPRAS = "SIN_COMPRAS"

    const val ELIMINADOS = "ELIMINADOS"
}

// =====================================================
// ESTADÍSTICAS DEL CLIENTE
// =====================================================

data class EstadisticasCliente(

    val totalComprado: Long = 0,

    val cantidadCompras: Int = 0,

    val unidadesCompradas: Long = 0,

    val ganancia: Long = 0,

    val ultimaCompra: Long? = null,

    val ticketPromedio: Long = 0
)

// =====================================================
// CONTACTO PARA IMPORTACIÓN
// =====================================================

data class ContactoImportacion(

    val contacto: ContactoAndroid,

    val yaRegistrado: Boolean = false,

    val seleccionado: Boolean = false
)

// =====================================================
// VIEWMODEL
// =====================================================

@OptIn(ExperimentalCoroutinesApi::class)
class ClienteViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        AppDatabase.obtenerInstancia(application)

    private val repository =
        ClienteRepository(database)

    // =================================================
    // ESTADOS GENERALES
    // =================================================

    private val _guardando = MutableStateFlow(false)

    val guardando = _guardando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)

    val error = _error.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)

    val mensaje = _mensaje.asStateFlow()

    fun limpiarError() {

        _error.value = null
    }

    fun limpiarMensaje() {

        _mensaje.value = null
    }

    // =================================================
    // BUSCADOR DE CLIENTES
    // =================================================

    private val _busqueda = MutableStateFlow("")

    val busqueda = _busqueda.asStateFlow()

    fun cambiarBusqueda(valor: String) {

        _busqueda.value = valor
    }

    // =================================================
    // FILTROS
    // =================================================

    private val _filtro =
        MutableStateFlow(FiltroCliente.TODOS)

    val filtro = _filtro.asStateFlow()

    fun cambiarFiltro(valor: String) {

        _filtro.value = valor
    }

    fun limpiarFiltros() {

        _busqueda.value = ""

        _filtro.value = FiltroCliente.TODOS
    }

    // =================================================
    // TODOS LOS CLIENTES ACTIVOS
    // =================================================

    val clientesActivos = repository.clientes

        .stateIn(

            scope = viewModelScope,

            started = SharingStarted.WhileSubscribed(5000),

            initialValue = emptyList()
        )

    // =================================================
    // LISTADO FILTRADO
    // =================================================

    val clientes: StateFlow<List<Cliente>> = combine(

        repository.clientes,

        repository.clientesEliminados,

        repository.clientesSinCompras,

        _busqueda,

        _filtro

    ) { activos, eliminados, sinCompras, texto, filtroActual ->

        val lista = when (filtroActual) {

            FiltroCliente.FAVORITOS -> {

                activos.filter { it.favorito }
            }

            FiltroCliente.IMPORTADOS -> {

                activos.filter {

                    it.origen == OrigenCliente.CONTACTOS
                }
            }

            FiltroCliente.MANUALES -> {

                activos.filter {

                    it.origen == OrigenCliente.MANUAL
                }
            }

            FiltroCliente.SIN_COMPRAS -> {

                sinCompras
            }

            FiltroCliente.ELIMINADOS -> {

                eliminados
            }

            else -> activos
        }

        if (texto.isBlank()) {

            lista

        } else {

            val busquedaNormalizada =
                ContactosManager.normalizarTexto(texto)

            val numero = texto.filter {

                it in '0'..'9'
            }

            lista.filter { cliente ->

                val nombreCompleto =
                    "${cliente.nombre} ${cliente.apellido}"

                val coincideTexto = listOf(

                    nombreCompleto,

                    cliente.telefono,

                    cliente.telefonoSecundario,

                    cliente.email,

                    cliente.direccion,

                    cliente.localidad,

                    cliente.observaciones

                ).any {

                    ContactosManager
                        .normalizarTexto(it)
                        .contains(busquedaNormalizada)
                }

                val coincideTelefono =
                    numero.isNotBlank() &&

                            listOf(

                                cliente.telefono,

                                cliente.telefonoSecundario,

                                cliente.telefonoNormalizado

                            ).any {

                                it.filter { caracter ->

                                    caracter in '0'..'9'

                                }.contains(numero)
                            }

                coincideTexto || coincideTelefono
            }
        }

    }.stateIn(

        scope = viewModelScope,

        started = SharingStarted.WhileSubscribed(5000),

        initialValue = emptyList()
    )

    // =================================================
    // FAVORITOS
    // =================================================

    val favoritos = repository.favoritos

        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            emptyList()
        )

    // =================================================
    // ESTADÍSTICAS GENERALES
    // =================================================

    val totalClientes = repository.totalClientes

        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            0
        )

    val totalFavoritos = repository.totalFavoritos

        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            0
        )

    val totalImportados = repository.totalImportados

        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            0
        )

    // =================================================
    // CLIENTES NUEVOS DEL MES
    // =================================================

    private val _rangoMes =
        MutableStateFlow(repository.obtenerRangoMesActual())

    val clientesNuevosMes = _rangoMes

        .flatMapLatest { rango ->

            repository.contarClientesPorFecha(

                desde = rango.first,

                hasta = rango.second
            )
        }

        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            0
        )

    fun actualizarRangos() {

        _rangoMes.value =
            repository.obtenerRangoMesActual()
    }

    init {

        viewModelScope.launch {

            while (true) {

                actualizarRangos()

                delay(60_000L)
            }
        }
    }

    // =================================================
    // MEJORES CLIENTES
    // =================================================

    val mejoresClientes = repository

        .obtenerMejoresClientes(10)

        .stateIn(

            viewModelScope,

            SharingStarted.WhileSubscribed(5000),

            emptyList()
        )

    // =================================================
    // GUARDAR CLIENTE
    // =================================================

    fun guardarCliente(

        cliente: Cliente,

        onSuccess: () -> Unit = {}

    ) {

        ejecutarOperacion {

            if (cliente.id == 0L) {

                repository.insertar(cliente)

                _mensaje.value =
                    "Cliente registrado correctamente."

            } else {

                repository.actualizar(cliente)

                _mensaje.value =
                    "Cliente actualizado correctamente."
            }

            onSuccess()
        }
    }

    // =================================================
    // ELIMINAR CLIENTE
    // =================================================

    fun eliminarCliente(

        id: Long,

        onSuccess: () -> Unit = {}

    ) {

        ejecutarOperacion {

            repository.eliminar(id)

            _mensaje.value =
                "Cliente eliminado correctamente."

            onSuccess()
        }
    }

    // =================================================
    // RECUPERAR CLIENTE
    // =================================================

    fun recuperarCliente(

        id: Long,

        onSuccess: () -> Unit = {}

    ) {

        ejecutarOperacion {

            repository.reactivar(id)

            _mensaje.value =
                "Cliente recuperado correctamente."

            onSuccess()
        }
    }

    // =================================================
    // CAMBIAR FAVORITO
    // =================================================

    fun cambiarFavorito(

        id: Long,

        favorito: Boolean

    ) {

        ejecutarOperacion {

            repository.cambiarFavorito(

                id = id,

                favorito = favorito
            )

            _mensaje.value = if (favorito) {

                "Cliente agregado a favoritos."

            } else {

                "Cliente quitado de favoritos."
            }
        }
    }

    // =================================================
    // CLIENTE SELECCIONADO
    // =================================================

    private val _clienteSeleccionadoId =
        MutableStateFlow<Long?>(null)

    val clienteSeleccionadoId =
        _clienteSeleccionadoId.asStateFlow()

    fun seleccionarCliente(id: Long) {

        _clienteSeleccionadoId.value = id
    }

    fun limpiarClienteSeleccionado() {

        _clienteSeleccionadoId.value = null
    }

    val clienteSeleccionado: StateFlow<Cliente?> =
        _clienteSeleccionadoId

            .flatMapLatest { id ->

                if (id == null) {

                    flowOf<Cliente?>(null)

                } else {

                    repository.observarCliente(id)
                }
            }

            .stateIn(

                viewModelScope,

                SharingStarted.WhileSubscribed(5000),

                null
            )

    // =================================================
    // HISTORIAL DE VENTAS
    // =================================================

    val ventasCliente: StateFlow<List<Venta>> =
        _clienteSeleccionadoId

            .flatMapLatest { id ->

                if (id == null) {

                    flowOf(emptyList<Venta>())

                } else {

                    repository.obtenerVentasCliente(id)
                }
            }

            .stateIn(

                viewModelScope,

                SharingStarted.WhileSubscribed(5000),

                emptyList()
            )

    // =================================================
    // ESTADÍSTICAS INDIVIDUALES
    // =================================================

    val estadisticasCliente: StateFlow<EstadisticasCliente> =
        _clienteSeleccionadoId

            .flatMapLatest { id ->

                if (id == null) {

                    flowOf(EstadisticasCliente())

                } else {

                    val estadisticasBase = combine(

                        repository.obtenerTotalComprado(id),

                        repository.contarComprasCliente(id),

                        repository.obtenerUnidadesCompradas(id),

                        repository.obtenerGananciaCliente(id),

                        repository.obtenerUltimaCompra(id)

                    ) { total, compras, unidades, ganancia, ultima ->

                        EstadisticasCliente(

                            totalComprado = total,

                            cantidadCompras = compras,

                            unidadesCompradas = unidades,

                            ganancia = ganancia,

                            ultimaCompra = ultima
                        )
                    }

                    combine(

                        estadisticasBase,

                        repository.obtenerTicketPromedio(id)

                    ) { estadisticas, promedio ->

                        estadisticas.copy(

                            ticketPromedio = promedio
                        )
                    }
                }
            }

            .stateIn(

                viewModelScope,

                SharingStarted.WhileSubscribed(5000),

                EstadisticasCliente()
            )

    // =================================================
    // PERMISOS DE CONTACTOS
    // =================================================

    private val _permisoContactos = MutableStateFlow(

        ContactosManager.tienePermiso(application)
    )

    val permisoContactos =
        _permisoContactos.asStateFlow()

    fun verificarPermisoContactos(): Boolean {

        val concedido = ContactosManager.tienePermiso(

            getApplication<Application>()
        )

        _permisoContactos.value = concedido

        if (!concedido) {

            limpiarContactos()
        }

        return concedido
    }

    // =================================================
    // ESTADO DE CARGA DE CONTACTOS
    // =================================================

    private val _cargandoContactos =
        MutableStateFlow(false)

    val cargandoContactos =
        _cargandoContactos.asStateFlow()

    private var cargaContactosJob: Job? = null

    // =================================================
    // CONTACTOS DEL DISPOSITIVO
    // =================================================

    private val _contactos =
        MutableStateFlow<List<ContactoImportacion>>(emptyList())

    val contactos = _contactos.asStateFlow()

    // =================================================
    // BUSCADOR DE CONTACTOS
    // =================================================

    private val _busquedaContacto =
        MutableStateFlow("")

    val busquedaContacto =
        _busquedaContacto.asStateFlow()

    fun cambiarBusquedaContacto(valor: String) {

        _busquedaContacto.value = valor
    }

    // =================================================
    // MOSTRAR CONTACTOS YA REGISTRADOS
    // =================================================

    private val _mostrarRegistrados =
        MutableStateFlow(false)

    val mostrarRegistrados =
        _mostrarRegistrados.asStateFlow()

    fun cambiarMostrarRegistrados(valor: Boolean) {

        _mostrarRegistrados.value = valor
    }

    // =================================================
    // CONTACTOS FILTRADOS
    // =================================================

    val contactosFiltrados = combine(

        _contactos,

        _busquedaContacto,

        _mostrarRegistrados

    ) { lista, texto, mostrar ->

        val disponibles = if (mostrar) {

            lista

        } else {

            lista.filter { !it.yaRegistrado }
        }

        val idsEncontrados = ContactosManager

            .buscarContactos(

                contactos = disponibles.map {
                    it.contacto
                },

                busqueda = texto
            )

            .map { it.id }

            .toSet()

        disponibles.filter {

            it.contacto.id in idsEncontrados
        }

    }.stateIn(

        viewModelScope,

        SharingStarted.WhileSubscribed(5000),

        emptyList()
    )

    // =================================================
    // CANTIDAD DE CONTACTOS
    // =================================================

    val totalContactos = _contactos

        .map { it.size }

        .stateIn(

            viewModelScope,

            SharingStarted.Eagerly,

            0
        )

    val totalContactosRegistrados = _contactos

        .map { lista ->

            lista.count { it.yaRegistrado }
        }

        .stateIn(

            viewModelScope,

            SharingStarted.Eagerly,

            0
        )

    val totalContactosSeleccionados = _contactos

        .map { lista ->

            lista.count { it.seleccionado }
        }

        .stateIn(

            viewModelScope,

            SharingStarted.Eagerly,

            0
        )

    // =================================================
    // CARGAR CONTACTOS REALES
    // =================================================

    fun cargarContactos() {

        if (_guardando.value) return

        if (_cargandoContactos.value) return

        if (!verificarPermisoContactos()) {

            _error.value =
                "No se concedió el permiso de contactos."

            return
        }

        _cargandoContactos.value = true

        _error.value = null

        cargaContactosJob = viewModelScope.launch {

            try {

                val agenda = ContactosManager.obtenerContactos(

                    getApplication<Application>()
                )

                val lookupKeys =
                    repository.obtenerLookupKeysImportadas()

                val telefonosRegistrados =
                    repository.obtenerTelefonosRegistrados()

                _contactos.value = agenda.map { contacto ->

                    val telefono =
                        ContactosManager.normalizarTelefono(

                            contacto.telefonoPrincipal
                        )

                    val registrado =

                        (
                                contacto.lookupKey.isNotBlank() &&
                                        contacto.lookupKey in lookupKeys
                                ) ||

                                (
                                        telefono.isNotBlank() &&
                                                telefono in telefonosRegistrados
                                        )

                    ContactoImportacion(

                        contacto = contacto,

                        yaRegistrado = registrado,

                        seleccionado = false
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: SecurityException) {

                _permisoContactos.value = false

                _contactos.value = emptyList()

                _error.value =
                    "No tenemos acceso a los contactos."

            } catch (e: Exception) {

                _contactos.value = emptyList()

                _error.value = e.message
                    ?: "No se pudieron cargar los contactos."

            } finally {

                _cargandoContactos.value = false
            }
        }
    }

    // =================================================
    // SELECCIONAR CONTACTO
    // =================================================

    fun seleccionarContacto(id: Long) {

        if (_guardando.value) return

        if (_cargandoContactos.value) return

        _contactos.update { lista ->

            lista.map { item ->

                if (

                    item.contacto.id == id &&

                    !item.yaRegistrado

                ) {

                    item.copy(

                        seleccionado = !item.seleccionado
                    )

                } else {

                    item
                }
            }
        }
    }

    // =================================================
    // SELECCIONAR TODOS LOS CONTACTOS VISIBLES
    // =================================================

    fun seleccionarTodosContactos() {

        if (_guardando.value) return

        if (_cargandoContactos.value) return

        val disponibles = _contactos.value.filter {

            !it.yaRegistrado
        }

        val idsVisibles = ContactosManager

            .buscarContactos(

                disponibles.map { it.contacto },

                _busquedaContacto.value
            )

            .map { it.id }

            .toSet()

        _contactos.update { lista ->

            lista.map { item ->

                if (

                    item.contacto.id in idsVisibles &&

                    !item.yaRegistrado

                ) {

                    item.copy(seleccionado = true)

                } else {

                    item
                }
            }
        }
    }

    // =================================================
    // QUITAR SELECCIÓN
    // =================================================

    fun deseleccionarTodosContactos() {

        if (_guardando.value) return

        _contactos.update { lista ->

            lista.map {

                it.copy(seleccionado = false)
            }
        }
    }

    // =================================================
    // RESULTADO DE IMPORTACIÓN
    // =================================================

    private val _resultadoImportacion =
        MutableStateFlow<ResultadoImportacionContactos?>(null)

    val resultadoImportacion =
        _resultadoImportacion.asStateFlow()

    fun limpiarResultadoImportacion() {

        _resultadoImportacion.value = null
    }

    // =================================================
    // IMPORTAR CONTACTOS SELECCIONADOS
    // =================================================

    fun importarContactosSeleccionados(

        onSuccess: () -> Unit = {}

    ) {

        if (_guardando.value) return

        if (_cargandoContactos.value) return

        if (!verificarPermisoContactos()) {

            _error.value =
                "El permiso de contactos no está disponible."

            return
        }

        val seleccionados = _contactos.value

            .filter {

                it.seleccionado && !it.yaRegistrado
            }

            .map { it.contacto }

        if (seleccionados.isEmpty()) {

            _error.value =
                "Seleccioná al menos un contacto."

            return
        }

        _resultadoImportacion.value = null

        ejecutarOperacion {

            val resultado = repository.importarContactos(

                contactos = seleccionados,

                recuperarEliminados = false
            )

            _resultadoImportacion.value = resultado

            // Liberar la agenda temporal de la memoria.
            // Los clientes importados quedan en SQLite.

            _contactos.value = emptyList()

            _busquedaContacto.value = ""

            _mensaje.value =
                "${resultado.importados} contactos importados."

            onSuccess()
        }
    }

    // =================================================
    // LIMPIAR CONTACTOS TEMPORALES
    // =================================================

    fun limpiarContactos() {

        cargaContactosJob?.cancel()

        _contactos.value = emptyList()

        _busquedaContacto.value = ""

        _mostrarRegistrados.value = false
    }

    // =================================================
    // EJECUTAR OPERACIONES SEGURAMENTE
    // =================================================

    private fun ejecutarOperacion(

        operacion: suspend () -> Unit

    ) {

        if (_guardando.value) return

        _guardando.value = true

        _error.value = null

        _mensaje.value = null

        viewModelScope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value = e.message
                    ?: "Ocurrió un error inesperado."

            } finally {

                _guardando.value = false
            }
        }
    }
}

