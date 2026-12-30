
package com.miemprendimiento.app.ui.components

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.local.AppDatabase
import com.miemprendimiento.app.utils.ContactosManager

// =====================================================
// COLORES
// =====================================================

private val VerdeSelector = Color(0xFF344E41)
private val VerdeClaroSelector = Color(0xFFE5EBDD)
private val GrisSelector = Color(0xFF78716C)
private val DoradoSelector = Color(0xFFD97706)
private val RojoSelector = Color(0xFFB91C1C)

// =====================================================
// SELECTOR DE CLIENTE
// =====================================================

@Composable
fun SelectorClienteVenta(

    clienteId: Long?,

    clienteNombre: String,

    onSeleccionarCliente: (Long, String) -> Unit,

    onCambiarNombre: (String) -> Unit,

    habilitado: Boolean = true,

    modifier: Modifier = Modifier

) {

    val context = LocalContext.current

    val database = remember(context.applicationContext) {

        AppDatabase.obtenerInstancia(
            context.applicationContext
        )
    }

    val flujoClientes = remember(database) {

        database.clienteDao().obtenerClientes()
    }

    val clientes by flujoClientes
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    var mostrarSelector by rememberSaveable {

        mutableStateOf(false)
    }

    var mostrarClienteOcasional by rememberSaveable {

        mutableStateOf(false)
    }

    var nombreOcasional by rememberSaveable {

        mutableStateOf("")
    }

    val clienteSeleccionado = clientes.find {

        it.id == clienteId
    }

    val nombreVisible = clienteSeleccionado?.let {

        nombreCompletoSelector(it)

    } ?: clienteNombre.ifBlank {

        "Consumidor final"
    }

    // =================================================
    // TARJETA PRINCIPAL
    // =================================================

    Card(

        modifier = modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Text(

                text = "Cliente",

                fontSize = 18.sp,

                fontWeight = FontWeight.Bold,

                color = VerdeSelector
            )

            Surface(

                color = VerdeClaroSelector,

                shape = RoundedCornerShape(12.dp)

            ) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    AvatarSelectorCliente(

                        nombre = nombreVisible
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(

                        modifier = Modifier.weight(1f),

                        verticalArrangement =
                            Arrangement.spacedBy(4.dp)

                    ) {

                        Text(

                            text = nombreVisible,

                            fontSize = 15.sp,

                            fontWeight =
                                FontWeight.SemiBold,

                            color = VerdeSelector
                        )

                        Text(

                            text = when {

                                clienteId != null ->
                                    "Cliente registrado"

                                clienteNombre.isBlank() ||
                                        clienteNombre.equals(
                                            "Consumidor final",
                                            ignoreCase = true
                                        ) ->
                                    "Sin cliente asociado"

                                else ->
                                    "Cliente ocasional"
                            },

                            fontSize = 11.sp,

                            color = GrisSelector
                        )
                    }

                    TextButton(

                        enabled = habilitado,

                        onClick = {

                            mostrarSelector = true
                        }

                    ) {

                        Text(

                            text = "Cambiar",

                            color = VerdeSelector
                        )
                    }
                }
            }

            if (clienteId != null) {

                Text(

                    text = "✓ La venta quedará vinculada " +
                            "al historial del cliente.",

                    fontSize = 12.sp,

                    color = VerdeSelector
                )

                if (
                    clienteSeleccionado != null &&
                    clienteSeleccionado.telefono.isNotBlank()
                ) {

                    Text(

                        text =
                            clienteSeleccionado.telefono,

                        fontSize = 12.sp,

                        color = GrisSelector
                    )
                }
            }
        }
    }

    // =================================================
    // SELECTOR DE CLIENTES
    // =================================================

    if (mostrarSelector) {

        DialogSelectorClienteVenta(

            clientes = clientes,

            clienteIdActual = clienteId,

            onCerrar = {

                mostrarSelector = false
            },

            onConsumidorFinal = {

                onCambiarNombre("Consumidor final")

                mostrarSelector = false
            },

            onClienteOcasional = {

                nombreOcasional = if (

                    clienteId == null &&

                    !clienteNombre.equals(
                        "Consumidor final",
                        ignoreCase = true
                    )

                ) {

                    clienteNombre

                } else {

                    ""
                }

                mostrarSelector = false

                mostrarClienteOcasional = true
            },

            onSeleccionar = { cliente ->

                onSeleccionarCliente(

                    cliente.id,

                    nombreCompletoSelector(cliente)
                )

                mostrarSelector = false
            }
        )
    }

    // =================================================
    // CLIENTE OCASIONAL
    // =================================================

    if (mostrarClienteOcasional) {

        AlertDialog(

            onDismissRequest = {

                mostrarClienteOcasional = false
            },

            containerColor = Color.White,

            title = {

                Text(

                    text = "Cliente ocasional",

                    color = VerdeSelector
                )
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    Text(

                        text = "El nombre se guardará en la " +
                                "venta, pero no se creará un cliente.",

                        fontSize = 13.sp,

                        color = GrisSelector
                    )

                    OutlinedTextField(

                        value = nombreOcasional,

                        onValueChange = {

                            nombreOcasional = it
                        },

                        modifier = Modifier.fillMaxWidth(),

                        label = {

                            Text("Nombre del cliente")
                        },

                        singleLine = true,

                        colors =
                            OutlinedTextFieldDefaults.colors(

                                focusedBorderColor =
                                    VerdeSelector,

                                focusedTextColor =
                                    VerdeSelector,

                                unfocusedTextColor =
                                    VerdeSelector
                            )
                    )
                }
            },

            confirmButton = {

                Button(

                    enabled = nombreOcasional.isNotBlank(),

                    onClick = {

                        onCambiarNombre(
                            nombreOcasional.trim()
                        )

                        mostrarClienteOcasional = false
                    },

                    colors = ButtonDefaults.buttonColors(

                        containerColor = VerdeSelector
                    )

                ) {

                    Text("Confirmar")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrarClienteOcasional = false
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// =====================================================
// DIÁLOGO DE SELECCIÓN
// =====================================================

@Composable
private fun DialogSelectorClienteVenta(

    clientes: List<Cliente>,

    clienteIdActual: Long?,

    onCerrar: () -> Unit,

    onConsumidorFinal: () -> Unit,

    onClienteOcasional: () -> Unit,

    onSeleccionar: (Cliente) -> Unit

) {

    var busqueda by rememberSaveable {

        mutableStateOf("")
    }

    var soloFavoritos by rememberSaveable {

        mutableStateOf(false)
    }

    val clientesFiltrados = remember(

        clientes,

        busqueda,

        soloFavoritos

    ) {

        val texto =
            ContactosManager.normalizarTexto(busqueda)

        val numeros = busqueda.filter {

            it.isDigit()
        }

        clientes.filter { cliente ->

            val coincideTexto = listOf(

                cliente.nombre,

                cliente.apellido,

                nombreCompletoSelector(cliente),

                cliente.email,

                cliente.telefono,

                cliente.telefonoSecundario

            ).any {

                ContactosManager.normalizarTexto(it)
                    .contains(texto)
            }

            val coincideTelefono =

                numeros.isNotBlank() &&

                        listOf(

                            cliente.telefono,

                            cliente.telefonoSecundario,

                            cliente.telefonoNormalizado

                        ).any {

                            it.filter { caracter ->
                                caracter.isDigit()
                            }.contains(numeros)
                        }

            cliente.activo &&

                    (!soloFavoritos || cliente.favorito) &&

                    (
                            texto.isBlank() ||
                                    coincideTexto ||
                                    coincideTelefono
                            )

        }.sortedWith(

            compareByDescending<Cliente> {

                it.favorito

            }.thenBy {

                ContactosManager.normalizarTexto(
                    nombreCompletoSelector(it)
                )
            }
        )
    }

    AlertDialog(

        onDismissRequest = onCerrar,

        containerColor = Color.White,

        title = {

            Text(

                text = "Seleccionar cliente",

                color = VerdeSelector,

                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(

                modifier = Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                OutlinedTextField(

                    value = busqueda,

                    onValueChange = {

                        busqueda = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    placeholder = {

                        Text("Nombre o teléfono...")
                    },

                    leadingIcon = {

                        Text("🔍")
                    },

                    singleLine = true,

                    shape = RoundedCornerShape(12.dp),

                    colors =
                        OutlinedTextFieldDefaults.colors(

                            focusedBorderColor =
                                VerdeSelector,

                            unfocusedBorderColor =
                                VerdeClaroSelector,

                            focusedTextColor =
                                VerdeSelector,

                            unfocusedTextColor =
                                VerdeSelector
                        )
                )

                // =====================================
                // CONSUMIDOR FINAL
                // =====================================

                Surface(

                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick = onConsumidorFinal
                        ),

                    color = VerdeClaroSelector,

                    shape = RoundedCornerShape(10.dp)

                ) {

                    Row(

                        modifier = Modifier.padding(12.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Text("👤", fontSize = 22.sp)

                        Spacer(Modifier.width(10.dp))

                        Column {

                            Text(

                                text = "Consumidor final",

                                color = VerdeSelector,

                                fontWeight =
                                    FontWeight.SemiBold
                            )

                            Text(

                                text = "Sin cliente asociado",

                                fontSize = 11.sp,

                                color = GrisSelector
                            )
                        }
                    }
                }

                // =====================================
                // CLIENTE OCASIONAL
                // =====================================

                OutlinedButton(

                    modifier = Modifier.fillMaxWidth(),

                    onClick = onClienteOcasional

                ) {

                    Text(

                        text = "+ Cliente ocasional",

                        color = VerdeSelector
                    )
                }

                HorizontalDivider(
                    color = VerdeClaroSelector
                )

                // =====================================
                // FAVORITOS
                // =====================================

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(

                        text = "★ Solo favoritos",

                        color = DoradoSelector,

                        fontSize = 13.sp,

                        modifier = Modifier.weight(1f)
                    )

                    Switch(

                        checked = soloFavoritos,

                        onCheckedChange = {

                            soloFavoritos = it
                        },

                        colors = SwitchDefaults.colors(

                            checkedTrackColor =
                                VerdeSelector
                        )
                    )
                }

                Text(

                    text = "${clientesFiltrados.size} clientes",

                    color = GrisSelector,

                    fontSize = 12.sp
                )

                // =====================================
                // LISTADO
                // =====================================

                LazyColumn(

                    modifier = Modifier.heightIn(
                        max = 260.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)

                ) {

                    if (clientesFiltrados.isEmpty()) {

                        item {

                            Text(

                                text = if (
                                    clientes.isEmpty()
                                ) {

                                    "Todavía no hay clientes registrados."

                                } else {

                                    "No encontramos coincidencias."
                                },

                                modifier = Modifier.padding(
                                    vertical = 16.dp
                                ),

                                color = GrisSelector,

                                fontSize = 13.sp
                            )
                        }
                    }

                    items(

                        items = clientesFiltrados,

                        key = { it.id }

                    ) { cliente ->

                        FilaSelectorCliente(

                            cliente = cliente,

                            seleccionado =
                                cliente.id == clienteIdActual,

                            onClick = {

                                onSeleccionar(cliente)
                            }
                        )
                    }
                }
            }
        },

        confirmButton = {

            TextButton(onClick = onCerrar) {

                Text(

                    text = "Cerrar",

                    color = VerdeSelector
                )
            }
        }
    )
}

// =====================================================
// FILA DE CLIENTE
// =====================================================

@Composable
private fun FilaSelectorCliente(

    cliente: Cliente,

    seleccionado: Boolean,

    onClick: () -> Unit

) {

    Surface(

        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        color = if (seleccionado) {

            VerdeClaroSelector

        } else {

            Color(0xFFF8F6F0)
        },

        shape = RoundedCornerShape(12.dp)

    ) {

        Row(

            modifier = Modifier.padding(10.dp),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            AvatarSelectorCliente(

                nombre = nombreCompletoSelector(cliente)
            )

            Spacer(Modifier.width(10.dp))

            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(3.dp)

            ) {

                Text(

                    text = nombreCompletoSelector(cliente),

                    fontWeight = FontWeight.SemiBold,

                    fontSize = 14.sp,

                    color = VerdeSelector,

                    maxLines = 2,

                    overflow = TextOverflow.Ellipsis
                )

                Text(

                    text = cliente.telefono.ifBlank {

                        cliente.telefonoSecundario.ifBlank {

                            "Sin teléfono"
                        }
                    },

                    fontSize = 11.sp,

                    color = GrisSelector
                )
            }

            if (cliente.favorito) {

                Text(

                    text = "★",

                    color = DoradoSelector,

                    fontSize = 18.sp
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(

                text = if (seleccionado) "✓" else "›",

                fontSize = 22.sp,

                color = VerdeSelector
            )
        }
    }
}

// =====================================================
// AVATAR
// =====================================================

@Composable
private fun AvatarSelectorCliente(

    nombre: String

) {

    val iniciales = nombre

        .trim()

        .split(Regex("\\s+"))

        .filter { it.isNotBlank() }

        .take(2)

        .joinToString("") {

            it.take(1).uppercase()
        }

        .ifBlank { "?" }

    Box(

        modifier = Modifier
            .size(42.dp)
            .background(
                Color(0xFFD5E0D0),
                CircleShape
            ),

        contentAlignment = Alignment.Center

    ) {

        Text(

            text = iniciales,

            fontSize = 15.sp,

            fontWeight = FontWeight.Bold,

            color = VerdeSelector
        )
    }
}

// =====================================================
// NOMBRE COMPLETO
// =====================================================

private fun nombreCompletoSelector(

    cliente: Cliente

): String {

    return listOf(

        cliente.nombre,

        cliente.apellido

    ).filter {

        it.isNotBlank()

    }.joinToString(" ")
}
