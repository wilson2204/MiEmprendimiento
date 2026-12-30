
package com.miemprendimiento.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.miemprendimiento.app.utils.ContactosManager
import com.miemprendimiento.app.viewmodel.ClienteViewModel
import com.miemprendimiento.app.viewmodel.ContactoImportacion

// =====================================================
// COLORES
// =====================================================

private val FondoImportar = Color(0xFFF8F6F0)
private val VerdeImportar = Color(0xFF344E41)
private val VerdeClaroImportar = Color(0xFFE5EBDD)
private val GrisImportar = Color(0xFF78716C)
private val RojoImportar = Color(0xFFB91C1C)
private val ExitoImportar = Color(0xFF16A34A)
private val NaranjaImportar = Color(0xFFD97706)

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@Composable
fun ImportarContactosScreen(

    onVolver: () -> Unit = {},

    onImportado: () -> Unit = {},

    clienteViewModel: ClienteViewModel = viewModel()

) {

    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current

    val snackbarHostState = remember {

        SnackbarHostState()
    }

    // =================================================
    // ESTADOS
    // =================================================

    val permiso by clienteViewModel.permisoContactos
        .collectAsStateWithLifecycle()

    val cargando by clienteViewModel.cargandoContactos
        .collectAsStateWithLifecycle()

    val guardando by clienteViewModel.guardando
        .collectAsStateWithLifecycle()

    val contactos by clienteViewModel.contactosFiltrados
        .collectAsStateWithLifecycle()

    val busqueda by clienteViewModel.busquedaContacto
        .collectAsStateWithLifecycle()

    val mostrarRegistrados by
    clienteViewModel.mostrarRegistrados
        .collectAsStateWithLifecycle()

    val totalContactos by clienteViewModel.totalContactos
        .collectAsStateWithLifecycle()

    val totalRegistrados by
    clienteViewModel.totalContactosRegistrados
        .collectAsStateWithLifecycle()

    val totalSeleccionados by
    clienteViewModel.totalContactosSeleccionados
        .collectAsStateWithLifecycle()

    val resultado by clienteViewModel.resultadoImportacion
        .collectAsStateWithLifecycle()

    val error by clienteViewModel.error
        .collectAsStateWithLifecycle()

    var permisoSolicitado by rememberSaveable {

        mutableStateOf(false)
    }

    var mostrarConfirmacion by rememberSaveable {

        mutableStateOf(false)
    }

    var mostrarDescartar by rememberSaveable {

        mutableStateOf(false)
    }

    // =================================================
    // SOLICITAR PERMISO
    // =================================================

    val launcherPermiso =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts.RequestPermission()

        ) { concedido ->

            permisoSolicitado = true

            clienteViewModel.verificarPermisoContactos()

            if (concedido) {

                clienteViewModel.cargarContactos()
            }
        }

    // =================================================
    // CARGA INICIAL
    // =================================================

    LaunchedEffect(Unit) {

        clienteViewModel.limpiarError()

        clienteViewModel.limpiarResultadoImportacion()

        if (
            clienteViewModel.verificarPermisoContactos()
        ) {

            clienteViewModel.cargarContactos()
        }
    }

    // =================================================
    // VERIFICAR PERMISO AL REGRESAR A LA APP
    // =================================================

    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, evento ->

            if (evento == Lifecycle.Event.ON_RESUME) {

                val permisoAnterior =
                    clienteViewModel.permisoContactos.value

                val permisoActual =
                    clienteViewModel.verificarPermisoContactos()

                if (
                    permisoActual &&
                    !permisoAnterior
                ) {

                    clienteViewModel.cargarContactos()
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {

            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // =================================================
    // LIMPIAR AGENDA AL SALIR
    // =================================================

    DisposableEffect(Unit) {

        onDispose {

            clienteViewModel.limpiarContactos()
        }
    }

    // =================================================
    // MENSAJES DE ERROR
    // =================================================

    LaunchedEffect(error) {

        error?.let {

            snackbarHostState.showSnackbar(it)

            clienteViewModel.limpiarError()
        }
    }

    // =================================================
    // ABRIR CONFIGURACIÓN DE ANDROID
    // =================================================

    fun abrirConfiguracion() {

        val intent = Intent(

            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,

            Uri.fromParts(

                "package",

                context.packageName,

                null
            )
        )

        context.startActivity(intent)
    }

    // =================================================
    // VOLVER
    // =================================================

    fun solicitarVolver() {

        if (guardando) return

        if (resultado != null) {

            clienteViewModel.limpiarResultadoImportacion()

            clienteViewModel.limpiarContactos()

            onImportado()

        } else if (totalSeleccionados > 0) {

            mostrarDescartar = true

        } else {

            clienteViewModel.limpiarContactos()

            onVolver()
        }
    }

    BackHandler {

        solicitarVolver()
    }

    // =================================================
    // INTERFAZ
    // =================================================

    Scaffold(

        containerColor = FondoImportar,

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {

            SnackbarHost(snackbarHostState)
        },

        // =============================================
        // BOTÓN INFERIOR
        // =============================================

        bottomBar = {

            if (permiso && resultado == null) {

                Surface(

                    color = Color.White,

                    shadowElevation = 6.dp

                ) {

                    Column(

                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        if (guardando) {

                            LinearProgressIndicator(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                color = VerdeImportar,

                                trackColor = VerdeClaroImportar
                            )
                        }

                        Button(

                            onClick = {

                                mostrarConfirmacion = true
                            },

                            enabled =

                                totalSeleccionados > 0 &&

                                        !guardando &&

                                        !cargando,

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),

                            shape = RoundedCornerShape(14.dp),

                            colors =
                                ButtonDefaults.buttonColors(

                                    containerColor =
                                        VerdeImportar,

                                    contentColor = Color.White
                                )

                        ) {

                            Text(

                                text = when {

                                    guardando ->
                                        "Importando..."

                                    totalSeleccionados == 1 ->
                                        "Importar 1 contacto"

                                    else ->
                                        "Importar " +
                                                "$totalSeleccionados contactos"
                                },

                                fontWeight =
                                    FontWeight.SemiBold,

                                fontSize = 15.sp
                            )
                        }

                        Text(

                            text = "Solo se guardarán los " +
                                    "contactos seleccionados.",

                            color = GrisImportar,

                            fontSize = 11.sp,

                            modifier = Modifier.fillMaxWidth(),

                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)

        ) {

            // =========================================
            // ENCABEZADO
            // =========================================

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                TextButton(

                    onClick = {

                        solicitarVolver()
                    },

                    enabled = !guardando

                ) {

                    Text(

                        text = "‹",

                        fontSize = 28.sp,

                        color = VerdeImportar
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = "Importar contactos",

                        fontSize = 24.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeImportar
                    )

                    Text(

                        text = "Desde la agenda de tu celular",

                        fontSize = 12.sp,

                        color = GrisImportar
                    )
                }

                Text(

                    text = "📱",

                    fontSize = 26.sp
                )
            }

            // =========================================
            // ESTADOS DE LA PANTALLA
            // =========================================

            when {

                // =====================================
                // SIN PERMISO
                // =====================================

                !permiso -> {

                    PantallaPermisoContactos(

                        permisoSolicitado =
                            permisoSolicitado,

                        onSolicitarPermiso = {

                            launcherPermiso.launch(

                                ContactosManager
                                    .PERMISO_CONTACTOS
                            )
                        },

                        onAbrirConfiguracion = {

                            abrirConfiguracion()
                        },

                        onVolver = {

                            solicitarVolver()
                        }
                    )
                }

                // =====================================
                // CARGANDO CONTACTOS
                // =====================================

                cargando -> {

                    Box(

                        modifier = Modifier.fillMaxSize(),

                        contentAlignment = Alignment.Center

                    ) {

                        Column(

                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.spacedBy(16.dp)

                        ) {

                            CircularProgressIndicator(

                                color = VerdeImportar
                            )

                            Text(

                                text = "Cargando contactos...",

                                fontWeight =
                                    FontWeight.SemiBold,

                                color = VerdeImportar
                            )

                            Text(

                                text = "Leyendo la agenda del dispositivo",

                                fontSize = 12.sp,

                                color = GrisImportar
                            )
                        }
                    }
                }

                // =====================================
                // LISTADO DE CONTACTOS
                // =====================================

                else -> {

                    LazyColumn(

                        modifier = Modifier.fillMaxSize(),

                        contentPadding =
                            PaddingValues(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)

                    ) {

                        // =============================
                        // ESTADÍSTICAS
                        // =============================

                        item {

                            Row(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)

                            ) {

                                EstadisticaImportacion(

                                    titulo = "Contactos",

                                    valor =
                                        totalContactos.toString(),

                                    modifier =
                                        Modifier.weight(1f)
                                )

                                EstadisticaImportacion(

                                    titulo = "Registrados",

                                    valor =
                                        totalRegistrados.toString(),

                                    modifier =
                                        Modifier.weight(1f)
                                )

                                EstadisticaImportacion(

                                    titulo = "Seleccionados",

                                    valor =
                                        totalSeleccionados.toString(),

                                    destacado = true,

                                    modifier =
                                        Modifier.weight(1f)
                                )
                            }
                        }

                        // =============================
                        // BUSCADOR
                        // =============================

                        item {

                            OutlinedTextField(

                                value = busqueda,

                                onValueChange =
                                    clienteViewModel
                                    ::cambiarBusquedaContacto,

                                enabled = !guardando,

                                modifier =
                                    Modifier.fillMaxWidth(),

                                placeholder = {

                                    Text("Buscar contacto...")
                                },

                                leadingIcon = {

                                    Text("🔍")
                                },

                                trailingIcon = {

                                    if (busqueda.isNotBlank()) {

                                        TextButton(

                                            onClick = {

                                                clienteViewModel
                                                    .cambiarBusquedaContacto("")
                                            }

                                        ) {

                                            Text("✕")
                                        }
                                    }
                                },

                                singleLine = true,

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        focusedBorderColor =
                                            VerdeImportar,

                                        unfocusedBorderColor =
                                            VerdeClaroImportar,

                                        focusedContainerColor =
                                            Color.White,

                                        unfocusedContainerColor =
                                            Color.White,

                                        focusedTextColor =
                                            VerdeImportar,

                                        unfocusedTextColor =
                                            VerdeImportar,

                                        cursorColor =
                                            VerdeImportar
                                    )
                            )
                        }

                        // =============================
                        // MOSTRAR REGISTRADOS
                        // =============================

                        item {

                            Card(

                                colors =
                                    CardDefaults.cardColors(

                                        containerColor =
                                            Color.White
                                    ),

                                shape =
                                    RoundedCornerShape(12.dp)

                            ) {

                                Row(

                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),

                                    verticalAlignment =
                                        Alignment.CenterVertically

                                ) {

                                    Column(

                                        modifier =
                                            Modifier.weight(1f)

                                    ) {

                                        Text(

                                            text =
                                                "Mostrar registrados",

                                            fontWeight =
                                                FontWeight.Medium,

                                            color = VerdeImportar,

                                            fontSize = 14.sp
                                        )

                                        Text(

                                            text = "Contactos que ya " +
                                                    "existen como clientes",

                                            color = GrisImportar,

                                            fontSize = 11.sp
                                        )
                                    }

                                    Switch(

                                        checked =
                                            mostrarRegistrados,

                                        onCheckedChange =
                                            clienteViewModel
                                            ::cambiarMostrarRegistrados,

                                        enabled = !guardando,

                                        colors =
                                            SwitchDefaults.colors(

                                                checkedTrackColor =
                                                    VerdeImportar,

                                                checkedThumbColor =
                                                    Color.White
                                            )
                                    )
                                }
                            }
                        }

                        // =============================
                        // SELECCIÓN MÚLTIPLE
                        // =============================

                        item {

                            Row(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.SpaceBetween,

                                verticalAlignment =
                                    Alignment.CenterVertically

                            ) {

                                TextButton(

                                    enabled = !guardando &&

                                            contactos.any {

                                                !it.yaRegistrado &&
                                                        !it.seleccionado
                                            },

                                    onClick = {

                                        clienteViewModel
                                            .seleccionarTodosContactos()
                                    }

                                ) {

                                    Text(

                                        text =
                                            "Seleccionar visibles",

                                        color = VerdeImportar,

                                        fontSize = 12.sp
                                    )
                                }

                                TextButton(

                                    enabled =

                                        !guardando &&

                                                totalSeleccionados > 0,

                                    onClick = {

                                        clienteViewModel
                                            .deseleccionarTodosContactos()
                                    }

                                ) {

                                    Text(

                                        text = "Limpiar",

                                        color = GrisImportar,

                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // =============================
                        // RESULTADOS
                        // =============================

                        item {

                            Row(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.SpaceBetween,

                                verticalAlignment =
                                    Alignment.CenterVertically

                            ) {

                                Text(

                                    text =
                                        "${contactos.size} contactos",

                                    fontWeight =
                                        FontWeight.SemiBold,

                                    color = VerdeImportar
                                )

                                TextButton(

                                    enabled = !guardando,

                                    onClick = {

                                        if (
                                            totalSeleccionados > 0
                                        ) {

                                            mostrarDescartar = true

                                        } else {

                                            clienteViewModel
                                                .cargarContactos()
                                        }
                                    }

                                ) {

                                    // La actualización con selección
                                    // se gestiona debajo.

                                    Text(

                                        text = "Actualizar",

                                        color = VerdeImportar
                                    )
                                }
                            }
                        }

                        // =============================
                        // SIN RESULTADOS
                        // =============================

                        if (contactos.isEmpty()) {

                            item {

                                EstadoVacioImportacion(

                                    totalContactos =
                                        totalContactos,

                                    totalRegistrados =
                                        totalRegistrados,

                                    busqueda = busqueda,

                                    onLimpiarBusqueda = {

                                        clienteViewModel
                                            .cambiarBusquedaContacto("")
                                    },

                                    onMostrarRegistrados = {

                                        clienteViewModel
                                            .cambiarMostrarRegistrados(
                                                true
                                            )
                                    }
                                )
                            }
                        }

                        // =============================
                        // CONTACTOS
                        // =============================

                        items(

                            items = contactos,

                            key = { it.contacto.id }

                        ) { item ->

                            TarjetaContactoImportacion(

                                item = item,

                                habilitado = !guardando,

                                onSeleccionar = {

                                    clienteViewModel
                                        .seleccionarContacto(
                                            item.contacto.id
                                        )
                                }
                            )
                        }

                        item {

                            Spacer(
                                Modifier.height(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // =================================================
    // CONFIRMAR IMPORTACIÓN
    // =================================================

    if (mostrarConfirmacion) {

        AlertDialog(

            onDismissRequest = {

                mostrarConfirmacion = false
            },

            containerColor = Color.White,

            title = {

                Text(

                    text = "Importar contactos",

                    color = VerdeImportar
                )
            },

            text = {

                Text(

                    text = "Se importarán " +
                            "$totalSeleccionados contactos " +
                            "como clientes.\n\n" +
                            "Los contactos originales no se " +
                            "modificarán y los duplicados " +
                            "se omitirán.",

                    color = GrisImportar
                )
            },

            confirmButton = {

                Button(

                    enabled = !guardando &&

                            totalSeleccionados > 0,

                    onClick = {

                        mostrarConfirmacion = false

                        clienteViewModel
                            .importarContactosSeleccionados()
                    },

                    colors = ButtonDefaults.buttonColors(

                        containerColor = VerdeImportar,

                        contentColor = Color.White
                    )

                ) {

                    Text("Importar")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrarConfirmacion = false
                    }

                ) {

                    Text(

                        text = "Cancelar",

                        color = GrisImportar
                    )
                }
            }
        )
    }

    // =================================================
    // DESCARTAR SELECCIÓN
    // =================================================

    if (mostrarDescartar) {

        AlertDialog(

            onDismissRequest = {

                mostrarDescartar = false
            },

            containerColor = Color.White,

            title = {

                Text(

                    text = "Contactos seleccionados",

                    color = VerdeImportar
                )
            },

            text = {

                Text(

                    text = "Tenés contactos seleccionados " +
                            "que todavía no fueron importados.",

                    color = GrisImportar
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        mostrarDescartar = false

                        clienteViewModel.limpiarContactos()

                        onVolver()
                    }

                ) {

                    Text(

                        text = "Descartar y salir",

                        color = RojoImportar
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrarDescartar = false
                    }

                ) {

                    Text(

                        text = "Continuar",

                        color = VerdeImportar
                    )
                }
            }
        )
    }

    // =================================================
    // RESULTADO DE IMPORTACIÓN
    // =================================================

    resultado?.let { resumen ->

        AlertDialog(

            onDismissRequest = {},

            containerColor = Color.White,

            title = {

                Column(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalAlignment =
                        Alignment.CenterHorizontally

                ) {

                    Box(

                        modifier = Modifier
                            .size(70.dp)
                            .background(
                                VerdeClaroImportar,
                                CircleShape
                            ),

                        contentAlignment = Alignment.Center

                    ) {

                        Text(

                            text = "✓",

                            fontSize = 38.sp,

                            color = VerdeImportar,

                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(

                        text = "Importación finalizada",

                        color = VerdeImportar,

                        fontWeight = FontWeight.Bold,

                        textAlign = TextAlign.Center
                    )
                }
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    Text(

                        text = "${resumen.totalSeleccionados} " +
                                "contactos procesados",

                        color = GrisImportar
                    )

                    FilaResultadoImportacion(

                        titulo = "Importados",

                        cantidad = resumen.importados,

                        color = ExitoImportar
                    )

                    FilaResultadoImportacion(

                        titulo = "Duplicados",

                        cantidad = resumen.duplicados,

                        color = NaranjaImportar
                    )

                    FilaResultadoImportacion(

                        titulo = "Recuperados",

                        cantidad = resumen.reactivados,

                        color = VerdeImportar
                    )

                    FilaResultadoImportacion(

                        titulo = "Omitidos",

                        cantidad = resumen.omitidos,

                        color = GrisImportar
                    )

                    HorizontalDivider(
                        color = VerdeClaroImportar
                    )

                    Text(

                        text = "Los clientes importados " +
                                "ya están disponibles en tu " +
                                "base de datos local.",

                        fontSize = 12.sp,

                        color = GrisImportar
                    )
                }
            },

            confirmButton = {

                Button(

                    onClick = {

                        clienteViewModel
                            .limpiarResultadoImportacion()

                        clienteViewModel.limpiarContactos()

                        onImportado()
                    },

                    colors = ButtonDefaults.buttonColors(

                        containerColor = VerdeImportar,

                        contentColor = Color.White
                    )

                ) {

                    Text("Volver a clientes")
                }
            }
        )
    }
}

// =====================================================
// PANTALLA DE PERMISOS
// =====================================================

@Composable
private fun PantallaPermisoContactos(

    permisoSolicitado: Boolean,

    onSolicitarPermiso: () -> Unit,

    onAbrirConfiguracion: () -> Unit,

    onVolver: () -> Unit

) {

    Box(

        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        contentAlignment = Alignment.Center

    ) {

        Column(

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            Box(

                modifier = Modifier
                    .size(100.dp)
                    .background(
                        VerdeClaroImportar,
                        CircleShape
                    ),

                contentAlignment = Alignment.Center

            ) {

                Text(

                    text = "📱",

                    fontSize = 48.sp
                )
            }

            Text(

                text = "Acceso a tus contactos",

                fontSize = 23.sp,

                fontWeight = FontWeight.Bold,

                color = VerdeImportar,

                textAlign = TextAlign.Center
            )

            Text(

                text = "MiEmprendimiento necesita permiso " +
                        "para leer tu agenda y permitirte " +
                        "seleccionar tus clientes.",

                color = GrisImportar,

                fontSize = 14.sp,

                textAlign = TextAlign.Center
            )

            Card(

                colors = CardDefaults.cardColors(

                    containerColor = VerdeClaroImportar
                )

            ) {

                Column(

                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    Text(

                        text = "🔒 Tus datos permanecen en tu celular.",

                        color = VerdeImportar,

                        fontSize = 13.sp
                    )

                    Text(

                        text = "✓ No modificamos tu agenda.",

                        color = VerdeImportar,

                        fontSize = 13.sp
                    )

                    Text(

                        text = "✓ Solo importamos los contactos que elijas.",

                        color = VerdeImportar,

                        fontSize = 13.sp
                    )
                }
            }

            Button(

                onClick = onSolicitarPermiso,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                colors = ButtonDefaults.buttonColors(

                    containerColor = VerdeImportar,

                    contentColor = Color.White
                )

            ) {

                Text(

                    if (permisoSolicitado) {

                        "Solicitar permiso nuevamente"

                    } else {

                        "Permitir acceso"
                    }
                )
            }

            if (permisoSolicitado) {

                TextButton(

                    onClick = onAbrirConfiguracion

                ) {

                    Text(

                        text = "Abrir configuración de Android",

                        color = VerdeImportar
                    )
                }
            }

            TextButton(

                onClick = onVolver

            ) {

                Text(

                    text = "Ahora no",

                    color = GrisImportar
                )
            }
        }
    }
}

// =====================================================
// ESTADÍSTICAS
// =====================================================

@Composable
private fun EstadisticaImportacion(

    titulo: String,

    valor: String,

    modifier: Modifier = Modifier,

    destacado: Boolean = false

) {

    Card(

        modifier = modifier,

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(

            containerColor = if (destacado) {

                VerdeImportar

            } else {

                Color.White
            }
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 4.dp,
                    vertical = 14.dp
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(6.dp)

        ) {

            Text(

                text = valor,

                fontSize = 24.sp,

                fontWeight = FontWeight.Bold,

                color = if (destacado) {

                    Color.White

                } else {

                    VerdeImportar
                }
            )

            Text(

                text = titulo,

                fontSize = 10.sp,

                color = if (destacado) {

                    VerdeClaroImportar

                } else {

                    GrisImportar
                },

                textAlign = TextAlign.Center
            )
        }
    }
}

// =====================================================
// TARJETA DE CONTACTO
// =====================================================

@Composable
private fun TarjetaContactoImportacion(

    item: ContactoImportacion,

    habilitado: Boolean,

    onSeleccionar: () -> Unit

) {

    val contacto = item.contacto

    val disponible =

        habilitado && !item.yaRegistrado

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .clickable(

                enabled = disponible,

                onClick = onSeleccionar
            ),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(

            containerColor = if (item.seleccionado) {

                VerdeClaroImportar

            } else {

                Color.White
            }
        )

    ) {

        Row(

            modifier = Modifier.padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Box(

                modifier = Modifier
                    .size(46.dp)
                    .background(

                        if (item.seleccionado) {

                            VerdeImportar

                        } else {

                            VerdeClaroImportar
                        },

                        CircleShape
                    ),

                contentAlignment = Alignment.Center

            ) {

                Text(

                    text = inicialesContactoImportar(
                        contacto.nombre
                    ),

                    color = if (item.seleccionado) {

                        Color.White

                    } else {

                        VerdeImportar
                    },

                    fontWeight = FontWeight.Bold,

                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                Text(

                    text = contacto.nombre,

                    fontSize = 15.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = VerdeImportar,

                    maxLines = 2,

                    overflow = TextOverflow.Ellipsis
                )

                Text(

                    text = contacto.telefonoPrincipal

                        .ifBlank { "Sin teléfono" },

                    fontSize = 12.sp,

                    color = GrisImportar
                )

                if (contacto.telefonos.size > 1) {

                    Text(

                        text = "+${contacto.telefonos.size - 1} " +
                                "teléfono(s) adicional(es)",

                        fontSize = 11.sp,

                        color = GrisImportar
                    )
                }

                if (contacto.emailPrincipal.isNotBlank()) {

                    Text(

                        text = contacto.emailPrincipal,

                        fontSize = 11.sp,

                        color = GrisImportar,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.yaRegistrado) {

                    Text(

                        text = "✓ Ya registrado",

                        fontSize = 11.sp,

                        fontWeight = FontWeight.Medium,

                        color = ExitoImportar
                    )
                }
            }

            Checkbox(

                checked =

                    item.seleccionado ||

                            item.yaRegistrado,

                enabled = disponible,

                onCheckedChange = {

                    onSeleccionar()
                },

                colors = CheckboxDefaults.colors(

                    checkedColor = VerdeImportar,

                    uncheckedColor = GrisImportar,

                    checkmarkColor = Color.White
                )
            )
        }
    }
}

// =====================================================
// ESTADO VACÍO
// =====================================================

@Composable
private fun EstadoVacioImportacion(

    totalContactos: Int,

    totalRegistrados: Int,

    busqueda: String,

    onLimpiarBusqueda: () -> Unit,

    onMostrarRegistrados: () -> Unit

) {

    val todosRegistrados =

        totalContactos > 0 &&

                totalContactos == totalRegistrados

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Text(

                text = if (todosRegistrados) {

                    "✓"

                } else {

                    "📱"
                },

                fontSize = 42.sp,

                color = VerdeImportar
            )

            Text(

                text = when {

                    busqueda.isNotBlank() ->
                        "No encontramos coincidencias"

                    totalContactos == 0 ->
                        "No hay contactos disponibles"

                    todosRegistrados ->
                        "Todos tus contactos están registrados"

                    else ->
                        "No hay contactos para mostrar"
                },

                color = VerdeImportar,

                fontWeight = FontWeight.Bold,

                textAlign = TextAlign.Center
            )

            Text(

                text = when {

                    busqueda.isNotBlank() ->
                        "Probá con otro nombre o teléfono."

                    totalContactos == 0 ->
                        "Agregá contactos a tu agenda " +
                                "o actualizá el listado."

                    else ->
                        "Podés mostrar los contactos " +
                                "que ya fueron registrados."
                },

                fontSize = 13.sp,

                color = GrisImportar,

                textAlign = TextAlign.Center
            )

            if (busqueda.isNotBlank()) {

                TextButton(

                    onClick = onLimpiarBusqueda

                ) {

                    Text(

                        text = "Limpiar búsqueda",

                        color = VerdeImportar
                    )
                }

            } else if (totalRegistrados > 0) {

                TextButton(

                    onClick = onMostrarRegistrados

                ) {

                    Text(

                        text = "Mostrar registrados",

                        color = VerdeImportar
                    )
                }
            }
        }
    }
}

// =====================================================
// FILA DE RESULTADO
// =====================================================

@Composable
private fun FilaResultadoImportacion(

    titulo: String,

    cantidad: Int,

    color: Color

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        Text(

            text = titulo,

            color = GrisImportar,

            fontSize = 14.sp
        )

        Text(

            text = cantidad.toString(),

            color = color,

            fontSize = 20.sp,

            fontWeight = FontWeight.Bold
        )
    }
}

// =====================================================
// INICIALES
// =====================================================

private fun inicialesContactoImportar(

    nombre: String

): String {

    return nombre

        .trim()

        .split(Regex("\\s+"))

        .filter { it.isNotBlank() }

        .take(2)

        .joinToString("") {

            it.take(1).uppercase()
        }

        .ifBlank { "?" }
}
