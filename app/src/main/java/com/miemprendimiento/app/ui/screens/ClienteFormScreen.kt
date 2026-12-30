
package com.miemprendimiento.app.ui.screens

import android.util.Patterns

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.OrigenCliente
import com.miemprendimiento.app.utils.ContactosManager
import com.miemprendimiento.app.viewmodel.ClienteViewModel

// =====================================================
// COLORES
// =====================================================

private val FondoClienteForm = Color(0xFFF8F6F0)
private val VerdeClienteForm = Color(0xFF344E41)
private val VerdeClaroClienteForm = Color(0xFFE5EBDD)
private val GrisClienteForm = Color(0xFF78716C)
private val RojoClienteForm = Color(0xFFB91C1C)
private val DoradoClienteForm = Color(0xFFD97706)

// =====================================================
// FORMULARIO
// =====================================================

@Composable
fun ClienteFormScreen(

    cliente: Cliente? = null,

    onVolver: () -> Unit = {},

    onGuardado: () -> Unit = {},

    clienteViewModel: ClienteViewModel = viewModel()

) {

    val editando = cliente != null

    val guardando by clienteViewModel.guardando
        .collectAsStateWithLifecycle()

    val error by clienteViewModel.error
        .collectAsStateWithLifecycle()

    val snackbarHostState = remember {

        SnackbarHostState()
    }

    // =================================================
    // DATOS PERSONALES
    // =================================================

    var nombre by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.nombre.orEmpty())
    }

    var apellido by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.apellido.orEmpty())
    }

    var telefono by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.telefono.orEmpty())
    }

    var telefonoSecundario by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.telefonoSecundario.orEmpty())
    }

    var email by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.email.orEmpty())
    }

    // =================================================
    // DIRECCIÓN
    // =================================================

    var direccion by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.direccion.orEmpty())
    }

    var localidad by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.localidad.orEmpty())
    }

    var provincia by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.provincia.orEmpty())
    }

    var codigoPostal by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.codigoPostal.orEmpty())
    }

    // =================================================
    // INFORMACIÓN ADICIONAL
    // =================================================

    var observaciones by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.observaciones.orEmpty())
    }

    var favorito by rememberSaveable(cliente?.id) {

        mutableStateOf(cliente?.favorito ?: false)
    }

    // =================================================
    // DIÁLOGOS
    // =================================================

    var mostrarDescartar by rememberSaveable(cliente?.id) {

        mutableStateOf(false)
    }

    var mostrarConfirmacion by rememberSaveable(cliente?.id) {

        mutableStateOf(false)
    }

    var intentoGuardar by rememberSaveable(cliente?.id) {

        mutableStateOf(false)
    }

    // =================================================
    // VALIDACIONES
    // =================================================

    val nombreValido = nombre.isNotBlank()

    val emailValido =

        email.isBlank() ||

                Patterns.EMAIL_ADDRESS
                    .matcher(email.trim())
                    .matches()

    val telefonoNormalizado = remember(telefono) {

        ContactosManager.normalizarTelefono(telefono)
    }

    val telefonoSecundarioNormalizado =
        remember(telefonoSecundario) {

            ContactosManager.normalizarTelefono(
                telefonoSecundario
            )
        }

    val telefonoValido =

        telefono.isBlank() ||

                telefonoNormalizado.isNotBlank()

    val telefonoSecundarioValido =

        telefonoSecundario.isBlank() ||

                telefonoSecundarioNormalizado.isNotBlank()

    val telefonosDuplicados =

        telefonoNormalizado.isNotBlank() &&

                telefonoSecundarioNormalizado.isNotBlank() &&

                telefonoNormalizado ==
                telefonoSecundarioNormalizado

    val formularioValido =

        nombreValido &&

                emailValido &&

                telefonoValido &&

                telefonoSecundarioValido &&

                !telefonosDuplicados

    // =================================================
    // DETECTAR CAMBIOS
    // =================================================

    val hayCambios =

        nombre != cliente?.nombre.orEmpty() ||

                apellido != cliente?.apellido.orEmpty() ||

                telefono != cliente?.telefono.orEmpty() ||

                telefonoSecundario !=
                cliente?.telefonoSecundario.orEmpty() ||

                email != cliente?.email.orEmpty() ||

                direccion != cliente?.direccion.orEmpty() ||

                localidad != cliente?.localidad.orEmpty() ||

                provincia != cliente?.provincia.orEmpty() ||

                codigoPostal != cliente?.codigoPostal.orEmpty() ||

                observaciones != cliente?.observaciones.orEmpty() ||

                favorito != (cliente?.favorito ?: false)

    // =================================================
    // VOLVER
    // =================================================

    fun solicitarVolver() {

        if (guardando) return

        if (hayCambios) {

            mostrarDescartar = true

        } else {

            onVolver()
        }
    }

    BackHandler {

        solicitarVolver()
    }

    // =================================================
    // ERRORES
    // =================================================

    LaunchedEffect(error) {

        error?.let {

            snackbarHostState.showSnackbar(it)

            clienteViewModel.limpiarError()
        }
    }

    // =================================================
    // GUARDAR CLIENTE
    // =================================================

    fun guardarCliente() {

        if (guardando || !formularioValido) return

        val fecha = System.currentTimeMillis()

        val clienteGuardar = (

                cliente ?: Cliente(
                    nombre = nombre.trim()
                )

                ).copy(

                nombre = nombre.trim(),

                apellido = apellido.trim(),

                telefono = telefono.trim(),

                telefonoSecundario =
                    telefonoSecundario.trim(),

                telefonoNormalizado =
                    telefonoNormalizado,

                email = email.trim(),

                direccion = direccion.trim(),

                localidad = localidad.trim(),

                provincia = provincia.trim(),

                codigoPostal = codigoPostal.trim(),

                observaciones = observaciones.trim(),

                favorito = favorito,

                fechaActualizacion = fecha
            )

        clienteViewModel.guardarCliente(

            cliente = clienteGuardar,

            onSuccess = {

                onGuardado()
            }
        )
    }

    // =================================================
    // INTERFAZ
    // =================================================

    Scaffold(

        containerColor = FondoClienteForm,

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {

            SnackbarHost(snackbarHostState)
        },

        // =============================================
        // BOTÓN INFERIOR
        // =============================================

        bottomBar = {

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

                            modifier = Modifier.fillMaxWidth(),

                            color = VerdeClienteForm,

                            trackColor = VerdeClaroClienteForm
                        )
                    }

                    Button(

                        onClick = {

                            intentoGuardar = true

                            if (formularioValido) {

                                mostrarConfirmacion = true
                            }
                        },

                        enabled = !guardando,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),

                        shape = RoundedCornerShape(14.dp),

                        colors = ButtonDefaults.buttonColors(

                            containerColor = VerdeClienteForm,

                            contentColor = Color.White
                        )

                    ) {

                        Text(

                            text = when {

                                guardando ->
                                    "Guardando..."

                                editando ->
                                    "Guardar cambios"

                                else ->
                                    "Guardar cliente"
                            },

                            fontSize = 16.sp,

                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (intentoGuardar && !formularioValido) {

                        Text(

                            text = "Revisá los campos marcados.",

                            color = RojoClienteForm,

                            fontSize = 12.sp,

                            modifier = Modifier.align(
                                Alignment.CenterHorizontally
                            )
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            // =========================================
            // ENCABEZADO
            // =========================================

            Row(

                modifier = Modifier.fillMaxWidth(),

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

                        color = VerdeClienteForm
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = if (editando) {

                            "Editar cliente"

                        } else {

                            "Nuevo cliente"
                        },

                        fontSize = 26.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeClienteForm
                    )

                    Text(

                        text = "Completá la información",

                        fontSize = 13.sp,

                        color = GrisClienteForm
                    )
                }
            }

            // =========================================
            // AVATAR
            // =========================================

            Column(

                modifier = Modifier.fillMaxWidth(),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                Box(

                    modifier = Modifier
                        .size(86.dp)
                        .background(
                            VerdeClaroClienteForm,
                            CircleShape
                        ),

                    contentAlignment = Alignment.Center

                ) {

                    Text(

                        text = inicialesClienteForm(
                            nombre,
                            apellido
                        ),

                        fontSize = 30.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeClienteForm
                    )
                }

                Text(

                    text = listOf(nombre, apellido)

                        .filter { it.isNotBlank() }

                        .joinToString(" ")

                        .ifBlank { "Nuevo cliente" },

                    fontSize = 18.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = VerdeClienteForm
                )

                if (
                    cliente?.origen ==
                    OrigenCliente.CONTACTOS
                ) {

                    Surface(

                        color = VerdeClaroClienteForm,

                        shape = RoundedCornerShape(20.dp)

                    ) {

                        Text(

                            text = "📱 Importado desde contactos",

                            color = VerdeClienteForm,

                            fontSize = 12.sp,

                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                        )
                    }
                }
            }

            // =========================================
            // DATOS PERSONALES
            // =========================================

            SeccionClienteForm(

                titulo = "Datos personales",

                icono = "👤"

            ) {

                CampoClienteForm(

                    valor = nombre,

                    onValueChange = { nombre = it },

                    etiqueta = "Nombre *",

                    habilitado = !guardando,

                    esError =
                        intentoGuardar && !nombreValido,

                    mensajeError =
                        "El nombre es obligatorio."
                )

                CampoClienteForm(

                    valor = apellido,

                    onValueChange = { apellido = it },

                    etiqueta = "Apellido",

                    habilitado = !guardando
                )

                CampoClienteForm(

                    valor = telefono,

                    onValueChange = { telefono = it },

                    etiqueta = "Teléfono principal",

                    placeholder = "+54 9 11...",

                    tipoTeclado = KeyboardType.Phone,

                    habilitado = !guardando,

                    esError =
                        intentoGuardar && !telefonoValido,

                    mensajeError =
                        "Ingresá un número de teléfono."
                )

                CampoClienteForm(

                    valor = telefonoSecundario,

                    onValueChange = {

                        telefonoSecundario = it
                    },

                    etiqueta = "Teléfono secundario",

                    tipoTeclado = KeyboardType.Phone,

                    habilitado = !guardando,

                    esError = intentoGuardar &&

                            (
                                    telefonosDuplicados ||
                                            !telefonoSecundarioValido
                                    ),

                    mensajeError = if (telefonosDuplicados) {

                        "Los teléfonos no pueden ser iguales."

                    } else {

                        "Ingresá un número de teléfono."
                    }
                )

                CampoClienteForm(

                    valor = email,

                    onValueChange = { email = it },

                    etiqueta = "Correo electrónico",

                    placeholder = "cliente@correo.com",

                    tipoTeclado = KeyboardType.Email,

                    habilitado = !guardando,

                    esError =
                        intentoGuardar && !emailValido,

                    mensajeError =
                        "El correo electrónico no es válido."
                )

                Text(

                    text = "* Campo obligatorio",

                    fontSize = 11.sp,

                    color = GrisClienteForm
                )
            }

            // =========================================
            // DIRECCIÓN
            // =========================================

            SeccionClienteForm(

                titulo = "Dirección",

                icono = "📍"

            ) {

                CampoClienteForm(

                    valor = direccion,

                    onValueChange = { direccion = it },

                    etiqueta = "Calle y número",

                    habilitado = !guardando
                )

                CampoClienteForm(

                    valor = localidad,

                    onValueChange = { localidad = it },

                    etiqueta = "Localidad",

                    habilitado = !guardando
                )

                CampoClienteForm(

                    valor = provincia,

                    onValueChange = { provincia = it },

                    etiqueta = "Provincia",

                    habilitado = !guardando
                )

                CampoClienteForm(

                    valor = codigoPostal,

                    onValueChange = { codigoPostal = it },

                    etiqueta = "Código postal",

                    habilitado = !guardando
                )
            }

            // =========================================
            // INFORMACIÓN ADICIONAL
            // =========================================

            SeccionClienteForm(

                titulo = "Información adicional",

                icono = "📝"

            ) {

                CampoClienteForm(

                    valor = observaciones,

                    onValueChange = { observaciones = it },

                    etiqueta = "Observaciones",

                    placeholder =
                        "Aromas favoritos, preferencias, " +
                                "indicaciones de entrega...",

                    multilinea = true,

                    habilitado = !guardando
                )

                HorizontalDivider(
                    color = VerdeClaroClienteForm
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(

                        text = if (favorito) {
                            "★"
                        } else {
                            "☆"
                        },

                        fontSize = 30.sp,

                        color = if (favorito) {

                            DoradoClienteForm

                        } else {

                            GrisClienteForm
                        }
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = "Cliente favorito",

                            fontWeight = FontWeight.SemiBold,

                            color = VerdeClienteForm
                        )

                        Text(

                            text = "Encontralo rápidamente " +
                                    "desde el filtro Favoritos.",

                            fontSize = 12.sp,

                            color = GrisClienteForm
                        )
                    }

                    Switch(

                        checked = favorito,

                        onCheckedChange = {

                            favorito = it
                        },

                        enabled = !guardando,

                        colors = SwitchDefaults.colors(

                            checkedThumbColor = Color.White,

                            checkedTrackColor =
                                VerdeClienteForm,

                            uncheckedThumbColor =
                                GrisClienteForm,

                            uncheckedTrackColor =
                                VerdeClaroClienteForm
                        )
                    )
                }
            }

            // =========================================
            // PRIVACIDAD
            // =========================================

            Surface(

                color = VerdeClaroClienteForm,

                shape = RoundedCornerShape(14.dp)

            ) {

                Row(

                    modifier = Modifier.padding(14.dp),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(
                        text = "🔒",
                        fontSize = 24.sp
                    )

                    Spacer(Modifier.width(12.dp))

                    Column {

                        Text(

                            text = "Información privada",

                            fontWeight = FontWeight.SemiBold,

                            color = VerdeClienteForm,

                            fontSize = 13.sp
                        )

                        Text(

                            text = "Los datos se guardan en " +
                                    "este dispositivo. Editar un " +
                                    "cliente no modifica tu agenda.",

                            color = VerdeClienteForm,

                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    // =================================================
    // CONFIRMAR GUARDADO
    // =================================================

    if (mostrarConfirmacion) {

        AlertDialog(

            onDismissRequest = {

                mostrarConfirmacion = false
            },

            containerColor = Color.White,

            title = {

                Text(

                    text = if (editando) {

                        "Guardar cambios"

                    } else {

                        "Registrar cliente"
                    },

                    color = VerdeClienteForm
                )
            },

            text = {

                Text(

                    text = if (editando) {

                        "¿Querés guardar los cambios de " +
                                "${nombre.trim()}?"

                    } else {

                        "¿Querés registrar a " +
                                "${nombre.trim()} como cliente?"
                    },

                    color = GrisClienteForm
                )
            },

            confirmButton = {

                Button(

                    enabled = !guardando,

                    onClick = {

                        mostrarConfirmacion = false

                        guardarCliente()
                    },

                    colors = ButtonDefaults.buttonColors(

                        containerColor = VerdeClienteForm,

                        contentColor = Color.White
                    )

                ) {

                    Text("Confirmar")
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

                        color = GrisClienteForm
                    )
                }
            }
        )
    }

    // =================================================
    // DESCARTAR CAMBIOS
    // =================================================

    if (mostrarDescartar) {

        AlertDialog(

            onDismissRequest = {

                mostrarDescartar = false
            },

            containerColor = Color.White,

            title = {

                Text(

                    text = "Descartar cambios",

                    color = VerdeClienteForm
                )
            },

            text = {

                Text(

                    text = "Tenés cambios sin guardar. " +
                            "¿Querés salir del formulario?",

                    color = GrisClienteForm
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        mostrarDescartar = false

                        onVolver()
                    }

                ) {

                    Text(

                        text = "Descartar",

                        color = RojoClienteForm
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

                        text = "Seguir editando",

                        color = VerdeClienteForm
                    )
                }
            }
        )
    }
}

// =====================================================
// SECCIÓN DEL FORMULARIO
// =====================================================

@Composable
private fun SeccionClienteForm(

    titulo: String,

    icono: String,

    contenido: @Composable ColumnScope.() -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = icono,

                    fontSize = 22.sp
                )

                Spacer(Modifier.width(10.dp))

                Text(

                    text = titulo,

                    fontSize = 17.sp,

                    fontWeight = FontWeight.Bold,

                    color = VerdeClienteForm
                )
            }

            HorizontalDivider(
                color = VerdeClaroClienteForm
            )

            contenido()
        }
    }
}

// =====================================================
// CAMPO REUTILIZABLE
// =====================================================

@Composable
private fun CampoClienteForm(

    valor: String,

    onValueChange: (String) -> Unit,

    etiqueta: String,

    placeholder: String = "",

    tipoTeclado: KeyboardType = KeyboardType.Text,

    multilinea: Boolean = false,

    habilitado: Boolean = true,

    esError: Boolean = false,

    mensajeError: String = ""

) {

    OutlinedTextField(

        value = valor,

        onValueChange = onValueChange,

        modifier = Modifier.fillMaxWidth(),

        enabled = habilitado,

        label = {

            Text(etiqueta)
        },

        placeholder = {

            if (placeholder.isNotBlank()) {

                Text(placeholder)
            }
        },

        keyboardOptions = KeyboardOptions(

            keyboardType = tipoTeclado
        ),

        singleLine = !multilinea,

        minLines = if (multilinea) 3 else 1,

        maxLines = if (multilinea) 6 else 1,

        isError = esError,

        supportingText = if (esError) {

            {

                Text(

                    text = mensajeError,

                    color = RojoClienteForm
                )
            }

        } else {

            null
        },

        shape = RoundedCornerShape(12.dp),

        colors = OutlinedTextFieldDefaults.colors(

            focusedBorderColor = VerdeClienteForm,

            unfocusedBorderColor = VerdeClaroClienteForm,

            focusedLabelColor = VerdeClienteForm,

            unfocusedLabelColor = GrisClienteForm,

            focusedTextColor = VerdeClienteForm,

            unfocusedTextColor = VerdeClienteForm,

            focusedContainerColor = Color.White,

            unfocusedContainerColor = Color.White,

            cursorColor = VerdeClienteForm,

            errorBorderColor = RojoClienteForm,

            errorLabelColor = RojoClienteForm
        )
    )
}

// =====================================================
// INICIALES DEL CLIENTE
// =====================================================

private fun inicialesClienteForm(

    nombre: String,

    apellido: String

): String {

    return "$nombre $apellido"

        .trim()

        .split(Regex("\\s+"))

        .filter { it.isNotBlank() }

        .take(2)

        .joinToString("") {

            it.take(1).uppercase()
        }

        .ifBlank { "+" }
}
