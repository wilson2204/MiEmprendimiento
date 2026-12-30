
package com.miemprendimiento.app.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.utils.ImageManager
import com.miemprendimiento.app.viewmodel.ProductoViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val FondoForm = Color(0xFFF8F6F0)
private val VerdeForm = Color(0xFF344E41)
private val VerdeClaroForm = Color(0xFFE5EBDD)
private val GrisForm = Color(0xFF78716C)
private val RojoForm = Color(0xFFB91C1C)

@Composable
fun ProductoFormScreen(
    producto: Producto? = null,
    onVolver: () -> Unit = {},
    onGuardado: () -> Unit = {},
    productoViewModel: ProductoViewModel = viewModel()
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val editando = producto != null

    val guardando by productoViewModel.guardando
        .collectAsStateWithLifecycle()

    val errorViewModel by productoViewModel.error
        .collectAsStateWithLifecycle()

    // =====================================================
    // CAMPOS DEL FORMULARIO
    // =====================================================

    var nombre by rememberSaveable(producto?.id) {
        mutableStateOf(producto?.nombre ?: "")
    }

    var descripcion by rememberSaveable(producto?.id) {
        mutableStateOf(producto?.descripcion ?: "")
    }

    var categoria by rememberSaveable(producto?.id) {
        mutableStateOf(producto?.categoria ?: "")
    }

    var aroma by rememberSaveable(producto?.id) {
        mutableStateOf(producto?.aroma ?: "")
    }

    var presentacion by rememberSaveable(producto?.id) {
        mutableStateOf(producto?.presentacion ?: "")
    }

    var codigo by rememberSaveable(producto?.id) {
        mutableStateOf(producto?.codigo ?: "")
    }

    var costo by rememberSaveable(producto?.id) {
        mutableStateOf(
            producto?.costo?.let {
                BigDecimal.valueOf(it, 2).toPlainString()
            } ?: ""
        )
    }

    var precio by rememberSaveable(producto?.id) {
        mutableStateOf(
            producto?.precioVenta?.let {
                BigDecimal.valueOf(it, 2).toPlainString()
            } ?: ""
        )
    }

    var stock by rememberSaveable(producto?.id) {
        mutableStateOf(
            producto?.stock?.toString() ?: "0"
        )
    }

    var stockMinimo by rememberSaveable(producto?.id) {
        mutableStateOf(
            producto?.stockMinimo?.toString() ?: "0"
        )
    }

    var imagenRuta by rememberSaveable(producto?.id) {
        mutableStateOf(producto?.imagenRuta)
    }

    var procesandoImagen by remember {
        mutableStateOf(false)
    }

    var errorLocal by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var mostrarCancelar by remember {
        mutableStateOf(false)
    }

    val ocupado = guardando || procesandoImagen

    // =====================================================
    // RENTABILIDAD
    // =====================================================

    val costoCentavos = convertirCentavos(costo)
    val precioCentavos = convertirCentavos(precio)

    val ganancia =
        (precioCentavos ?: 0L) - (costoCentavos ?: 0L)

    val margen = if ((precioCentavos ?: 0L) > 0L) {
        ganancia.toDouble() /
                precioCentavos!!.toDouble() * 100
    } else {
        0.0
    }

    // =====================================================
    // VISTA PREVIA DE IMAGEN
    // =====================================================

    val bitmapImagen by produceState<Bitmap?>(
        initialValue = null,
        key1 = imagenRuta
    ) {

        value = null

        value = try {

            ImageManager.cargarBitmap(
                context,
                imagenRuta
            )

        } catch (e: CancellationException) {

            throw e

        } catch (_: Exception) {

            null
        }
    }

    // =====================================================
    // REEMPLAZAR IMAGEN TEMPORAL
    // =====================================================

    suspend fun reemplazarImagen(nuevaRuta: String?) {

        val anterior = imagenRuta

        imagenRuta = nuevaRuta

        if (
            anterior != null &&
            anterior != producto?.imagenRuta &&
            anterior != nuevaRuta
        ) {

            ImageManager.eliminarImagen(
                context,
                anterior
            )
        }
    }

    // =====================================================
    // GALERÍA
    // =====================================================

    val galeriaLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.PickVisualMedia()
        ) { uri ->

            if (uri != null) {

                procesandoImagen = true
                errorLocal = null

                scope.launch {

                    try {

                        val ruta =
                            ImageManager.guardarDesdeUri(
                                context,
                                uri
                            )

                        reemplazarImagen(ruta)

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        errorLocal =
                            e.message ?: "Error al cargar imagen"

                    } finally {

                        procesandoImagen = false
                    }
                }
            }
        }

    // =====================================================
    // CÁMARA
    // =====================================================

    val camaraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            if (bitmap != null) {

                procesandoImagen = true
                errorLocal = null

                scope.launch {

                    try {

                        val ruta =
                            ImageManager.guardarDesdeBitmap(
                                context,
                                bitmap
                            )

                        reemplazarImagen(ruta)

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        errorLocal =
                            e.message ?: "Error al guardar foto"

                    } finally {

                        bitmap.recycle()
                        procesandoImagen = false
                    }
                }
            }
        }

    // =====================================================
    // CANCELAR FORMULARIO
    // =====================================================

    fun cancelarFormulario() {

        if (ocupado) return

        mostrarCancelar = false
        procesandoImagen = true

        scope.launch {

            try {

                if (
                    imagenRuta != null &&
                    imagenRuta != producto?.imagenRuta
                ) {

                    ImageManager.eliminarImagen(
                        context,
                        imagenRuta
                    )
                }

                productoViewModel.limpiarError()

                onVolver()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorLocal =
                    e.message ?: "Error al cancelar"

            } finally {

                procesandoImagen = false
            }
        }
    }

    // =====================================================
    // GUARDAR PRODUCTO
    // =====================================================

    fun guardarProducto() {

        if (ocupado) return

        errorLocal = null
        productoViewModel.limpiarError()

        if (nombre.isBlank()) {

            errorLocal =
                "Ingresá el nombre del producto"

            return
        }

        if (costoCentavos == null || costoCentavos < 0) {

            errorLocal = "Ingresá un costo válido"
            return
        }

        if (precioCentavos == null || precioCentavos < 0) {

            errorLocal = "Ingresá un precio válido"
            return
        }

        val stockNumero = stock.toIntOrNull()

        val stockMinimoNumero =
            stockMinimo.toIntOrNull()

        if (stockNumero == null || stockNumero < 0) {

            errorLocal = "Ingresá un stock válido"
            return
        }

        if (
            stockMinimoNumero == null ||
            stockMinimoNumero < 0
        ) {

            errorLocal =
                "Ingresá un stock mínimo válido"

            return
        }

        val nuevoProducto = (
                producto ?: Producto(nombre = "")
                ).copy(

                nombre = nombre.trim(),
                descripcion = descripcion.trim(),
                categoria = categoria.trim(),
                aroma = aroma.trim(),
                presentacion = presentacion.trim(),
                codigo = codigo.trim(),

                costo = costoCentavos,
                precioVenta = precioCentavos,

                stock = stockNumero,
                stockMinimo = stockMinimoNumero,

                imagenRuta = imagenRuta,

                fechaActualizacion =
                    System.currentTimeMillis()
            )

        productoViewModel.guardarProducto(
            producto = nuevoProducto,

            onSuccess = {

                scope.launch {

                    try {

                        if (
                            producto?.imagenRuta != null &&
                            producto.imagenRuta != imagenRuta
                        ) {

                            ImageManager.eliminarImagen(
                                context,
                                producto.imagenRuta
                            )
                        }

                    } catch (e: CancellationException) {

                        throw e

                    } catch (_: Exception) {

                        // El producto ya fue guardado.
                        // No se cancela por un error de limpieza.
                    }

                    onGuardado()
                }
            }
        )
    }

    // =====================================================
    // INTERFAZ
    // =====================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoForm)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // ENCABEZADO

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            TextButton(
                enabled = !ocupado,
                onClick = {
                    mostrarCancelar = true
                }
            ) {

                Text(
                    text = "←",
                    color = VerdeForm,
                    fontSize = 26.sp
                )
            }

            Column {

                Text(
                    text = if (editando) {
                        "Editar producto"
                    } else {
                        "Nuevo producto"
                    },
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeForm
                )

                Text(
                    text = "Completá los datos del producto",
                    fontSize = 13.sp,
                    color = GrisForm
                )
            }
        }

        // =================================================
        // FOTOGRAFÍA
        // =================================================

        SeccionFormulario("📷 Fotografía del producto") {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(VerdeClaroForm),

                contentAlignment = Alignment.Center
            ) {

                val bitmap = bitmapImagen

                when {

                    procesandoImagen -> {

                        CircularProgressIndicator(
                            color = VerdeForm
                        )
                    }

                    bitmap != null -> {

                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription =
                                "Fotografía del producto",

                            modifier = Modifier.fillMaxSize(),

                            contentScale = ContentScale.Fit
                        )
                    }

                    else -> {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "📷",
                                fontSize = 42.sp
                            )

                            Text(
                                text = "Sin fotografía",
                                color = VerdeForm,
                                fontWeight =
                                    FontWeight.SemiBold
                            )

                            Text(
                                text = "Opcional",
                                color = GrisForm,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = !ocupado,

                    onClick = {

                        try {

                            camaraLauncher.launch(null)

                        } catch (_: Exception) {

                            errorLocal =
                                "No se pudo abrir la cámara"
                        }
                    }
                ) {

                    Text(
                        text = "📷 Cámara",
                        color = VerdeForm
                    )
                }

                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = !ocupado,

                    onClick = {

                        try {

                            galeriaLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts
                                        .PickVisualMedia
                                        .ImageOnly
                                )
                            )

                        } catch (_: Exception) {

                            errorLocal =
                                "No se pudo abrir la galería"
                        }
                    }
                ) {

                    Text(
                        text = "🖼️ Galería",
                        color = VerdeForm
                    )
                }
            }

            if (imagenRuta != null) {

                TextButton(
                    enabled = !ocupado,

                    onClick = {

                        procesandoImagen = true

                        scope.launch {

                            try {

                                reemplazarImagen(null)

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                errorLocal =
                                    "No se pudo quitar la imagen"

                            } finally {

                                procesandoImagen = false
                            }
                        }
                    }
                ) {

                    Text(
                        text = "Quitar fotografía",
                        color = RojoForm
                    )
                }
            }
        }

        // =================================================
        // INFORMACIÓN GENERAL
        // =================================================

        SeccionFormulario("📦 Información general") {

            CampoProducto(
                valor = nombre,
                onCambio = { nombre = it },
                etiqueta = "Nombre del producto *",
                ejemplo = "Ej: Aromatizante textil"
            )

            CampoProducto(
                valor = descripcion,
                onCambio = { descripcion = it },
                etiqueta = "Descripción",
                ejemplo = "Descripción opcional",
                multilinea = true
            )

            CampoProducto(
                valor = categoria,
                onCambio = { categoria = it },
                etiqueta = "Categoría",
                ejemplo = "Ej: Aromatizantes"
            )

            CampoProducto(
                valor = aroma,
                onCambio = { aroma = it },
                etiqueta = "Aroma",
                ejemplo = "Ej: Lavanda"
            )

            CampoProducto(
                valor = presentacion,
                onCambio = { presentacion = it },
                etiqueta = "Presentación",
                ejemplo = "Ej: 250 ml"
            )

            CampoProducto(
                valor = codigo,
                onCambio = { codigo = it },
                etiqueta = "Código del producto",
                ejemplo = "Opcional"
            )
        }

        // =================================================
        // PRECIOS
        // =================================================

        SeccionFormulario("💰 Precios y rentabilidad") {

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                CampoProducto(
                    valor = costo,
                    onCambio = { costo = it },
                    etiqueta = "Costo ($)",
                    ejemplo = "0,00",
                    tipo = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )

                CampoProducto(
                    valor = precio,
                    onCambio = { precio = it },
                    etiqueta = "Venta ($)",
                    ejemplo = "0,00",
                    tipo = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        VerdeClaroForm,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(16.dp)
            ) {

                Text(
                    text = "Ganancia bruta por unidad",
                    color = GrisForm,
                    fontSize = 13.sp
                )

                Text(
                    text = formatearDinero(ganancia),
                    color = if (ganancia >= 0) {
                        VerdeForm
                    } else {
                        RojoForm
                    },
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Margen bruto: ${
                        String.format(
                            Locale.forLanguageTag("es-AR"),
                            "%.2f",
                            margen
                        )
                    }%",
                    color = VerdeForm,
                    fontSize = 13.sp
                )
            }
        }

        // =================================================
        // INVENTARIO
        // =================================================

        SeccionFormulario("📋 Inventario") {

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                CampoProducto(
                    valor = stock,

                    onCambio = { valor ->

                        if (valor.all { it.isDigit() }) {
                            stock = valor
                        }
                    },

                    etiqueta = if (editando) {
                        "Stock actual"
                    } else {
                        "Stock inicial"
                    },

                    ejemplo = "0",
                    tipo = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                    habilitado = !editando
                )

                CampoProducto(
                    valor = stockMinimo,

                    onCambio = { valor ->

                        if (valor.all { it.isDigit() }) {
                            stockMinimo = valor
                        }
                    },

                    etiqueta = "Stock mínimo",
                    ejemplo = "0",
                    tipo = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Te avisaremos cuando el stock " +
                        "sea igual o inferior al mínimo.",
                fontSize = 12.sp,
                color = GrisForm
            )
        }

        // =================================================
        // MENSAJES DE ERROR
        // =================================================

        val error = errorLocal ?: errorViewModel

        if (error != null) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFFEE2E2),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(14.dp)
            ) {

                Text(
                    text = error,
                    color = RojoForm,
                    fontSize = 14.sp
                )
            }
        }

        // =================================================
        // BOTONES
        // =================================================

        Button(
            onClick = { guardarProducto() },
            enabled = !ocupado,

            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),

            shape = RoundedCornerShape(14.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeForm,
                contentColor = Color.White
            )
        ) {

            if (guardando) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text = if (editando) {
                        "Guardar cambios"
                    } else {
                        "Guardar producto"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        OutlinedButton(
            enabled = !ocupado,

            onClick = {
                mostrarCancelar = true
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),

            shape = RoundedCornerShape(14.dp)
        ) {

            Text(
                text = "Cancelar",
                color = VerdeForm
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    // =====================================================
    // CONFIRMACIÓN DE CANCELACIÓN
    // =====================================================

    if (mostrarCancelar) {

        AlertDialog(
            onDismissRequest = {
                mostrarCancelar = false
            },

            title = {
                Text("Descartar cambios")
            },

            text = {
                Text(
                    "Los cambios que no hayas guardado " +
                            "se perderán."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        cancelarFormulario()
                    }
                ) {

                    Text(
                        text = "Descartar",
                        color = RojoForm
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        mostrarCancelar = false
                    }
                ) {

                    Text("Seguir editando")
                }
            }
        )
    }

    // BOTÓN ATRÁS DEL CELULAR

    androidx.activity.compose.BackHandler(
        enabled = true
    ) {

        if (!ocupado) {
            mostrarCancelar = true
        }
    }
}

// =========================================================
// SECCIÓN DEL FORMULARIO
// =========================================================

@Composable
private fun SeccionFormulario(
    titulo: String,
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

            Text(
                text = titulo,
                color = VerdeForm,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            contenido()
        }
    }
}

// =========================================================
// CAMPO REUTILIZABLE
// =========================================================

@Composable
private fun CampoProducto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    ejemplo: String = "",
    tipo: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier.fillMaxWidth(),
    multilinea: Boolean = false,
    habilitado: Boolean = true
) {

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = modifier,
        enabled = habilitado,

        label = {
            Text(etiqueta)
        },

        placeholder = {
            Text(ejemplo)
        },

        singleLine = !multilinea,

        minLines = if (multilinea) 3 else 1,

        keyboardOptions = KeyboardOptions(
            keyboardType = tipo
        ),

        shape = RoundedCornerShape(12.dp),

        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VerdeForm,
            unfocusedBorderColor = Color(0xFFD6D3D1),
            focusedLabelColor = VerdeForm,
            unfocusedLabelColor = GrisForm,
            focusedTextColor = VerdeForm,
            unfocusedTextColor = VerdeForm,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = VerdeForm
        )
    )
}

// =========================================================
// CONVERTIR PESOS A CENTAVOS
// =========================================================

private fun convertirCentavos(valor: String): Long? {

    if (valor.isBlank()) return 0L

    return try {

        BigDecimal(
            valor.trim().replace(",", ".")
        )
            .movePointRight(2)
            .longValueExact()

    } catch (_: Exception) {

        null
    }
}

// =========================================================
// FORMATEAR DINERO
// =========================================================

private fun formatearDinero(centavos: Long): String {

    return NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("es-AR")
    ).format(
        BigDecimal.valueOf(centavos, 2)
    )
}
