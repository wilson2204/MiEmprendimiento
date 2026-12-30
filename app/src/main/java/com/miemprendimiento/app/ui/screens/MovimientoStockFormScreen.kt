
package com.miemprendimiento.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.TipoMovimientoStock
import com.miemprendimiento.app.viewmodel.StockViewModel

// =====================================================
// COLORES
// =====================================================

private val FondoMovimiento = Color(0xFFF8F6F0)
private val VerdeMovimiento = Color(0xFF344E41)
private val VerdeClaroMovimiento = Color(0xFFE5EBDD)
private val GrisMovimiento = Color(0xFF78716C)
private val RojoMovimiento = Color(0xFFB91C1C)
private val RojoClaroMovimiento = Color(0xFFFEE2E2)
private val NaranjaMovimiento = Color(0xFFB7791F)
private val NaranjaClaroMovimiento = Color(0xFFFEF3C7)

// =====================================================
// FORMULARIO PRINCIPAL
// =====================================================

@Composable
fun MovimientoStockFormScreen(
    tipoInicial: String = TipoMovimientoStock.INGRESO,
    onVolver: () -> Unit = {},
    onGuardado: () -> Unit = {},
    stockViewModel: StockViewModel = viewModel()
) {

    val productos by stockViewModel.productos
        .collectAsStateWithLifecycle()

    val guardando by stockViewModel.guardando
        .collectAsStateWithLifecycle()

    val error by stockViewModel.error
        .collectAsStateWithLifecycle()

    // =================================================
    // ESTADOS DEL FORMULARIO
    // =================================================

    var tipo by rememberSaveable(tipoInicial) {

        mutableStateOf(tipoInicial)
    }

    var productoId by rememberSaveable {

        mutableStateOf<Long?>(null)
    }

    var cantidad by rememberSaveable {

        mutableStateOf("")
    }

    var motivo by rememberSaveable {

        mutableStateOf("")
    }

    var observaciones by rememberSaveable {

        mutableStateOf("")
    }

    var mostrarSelector by rememberSaveable {

        mutableStateOf(false)
    }

    var mostrarConfirmacion by rememberSaveable {

        mutableStateOf(false)
    }

    var mostrarSalir by rememberSaveable {

        mutableStateOf(false)
    }

    val snackbarHostState = remember {

        SnackbarHostState()
    }

    // =================================================
    // PRODUCTO SELECCIONADO
    // =================================================

    val productoSeleccionado = productos.find {

        it.id == productoId
    }

    val stockActual =
        productoSeleccionado?.stock ?: 0

    val cantidadNumerica =
        cantidad.toIntOrNull()

    // =================================================
    // CALCULAR STOCK RESULTANTE
    // =================================================

    val stockResultante: Long? =

        if (
            cantidadNumerica != null &&
            productoSeleccionado != null
        ) {

            when (tipo) {

                TipoMovimientoStock.INGRESO -> {

                    stockActual.toLong() +
                            cantidadNumerica.toLong()
                }

                TipoMovimientoStock.EGRESO -> {

                    stockActual.toLong() -
                            cantidadNumerica.toLong()
                }

                TipoMovimientoStock.AJUSTE -> {

                    cantidadNumerica.toLong()
                }

                else -> null
            }

        } else {

            null
        }

    // =================================================
    // VALIDACIONES
    // =================================================

    val errorCantidad = when {

        cantidad.isBlank() -> null

        cantidadNumerica == null ->

            "Ingresá una cantidad válida"

        cantidadNumerica < 0 ->

            "La cantidad no puede ser negativa"

        tipo != TipoMovimientoStock.AJUSTE &&
                cantidadNumerica == 0 ->

            "La cantidad debe ser mayor a cero"

        productoSeleccionado == null -> null

        stockResultante != null &&
                stockResultante < 0 ->

            "Stock insuficiente"

        stockResultante != null &&
                stockResultante > Int.MAX_VALUE.toLong() ->

            "Se superó el límite de unidades"

        tipo == TipoMovimientoStock.AJUSTE &&
                cantidadNumerica == stockActual ->

            "El nuevo stock es igual al actual"

        else -> null
    }

    val formularioValido =

        productoSeleccionado != null &&

                cantidadNumerica != null &&

                cantidad.isNotBlank() &&

                motivo.isNotBlank() &&

                errorCantidad == null &&

                stockResultante != null &&

                stockResultante >= 0 &&

                stockResultante <= Int.MAX_VALUE.toLong()

    // =================================================
    // COLORES SEGÚN TIPO
    // =================================================

    val colorTipo = when (tipo) {

        TipoMovimientoStock.EGRESO ->
            RojoMovimiento

        TipoMovimientoStock.AJUSTE ->
            NaranjaMovimiento

        else ->
            VerdeMovimiento
    }

    val fondoTipo = when (tipo) {

        TipoMovimientoStock.EGRESO ->
            RojoClaroMovimiento

        TipoMovimientoStock.AJUSTE ->
            NaranjaClaroMovimiento

        else ->
            VerdeClaroMovimiento
    }

    val titulo = when (tipo) {

        TipoMovimientoStock.EGRESO ->
            "Egreso de stock"

        TipoMovimientoStock.AJUSTE ->
            "Ajuste de inventario"

        else ->
            "Ingreso de stock"
    }

    // =================================================
    // MOTIVOS SUGERIDOS
    // =================================================

    val motivosSugeridos = when (tipo) {

        TipoMovimientoStock.INGRESO -> listOf(

            "Reposición de mercadería",

            "Devolución de cliente",

            "Producción propia",

            "Mercadería recibida"
        )

        TipoMovimientoStock.EGRESO -> listOf(

            "Producto dañado",

            "Pérdida de mercadería",

            "Uso personal",

            "Producto vencido",

            "Muestra o regalo"
        )

        else -> listOf(

            "Conteo de inventario",

            "Corrección de existencias",

            "Diferencia de inventario"
        )
    }

    // =================================================
    // NOTIFICACIONES
    // =================================================

    LaunchedEffect(error) {

        error?.let {

            snackbarHostState.showSnackbar(it)

            stockViewModel.limpiarError()
        }
    }

    // =================================================
    // SALIR DEL FORMULARIO
    // =================================================

    val solicitarSalida: () -> Unit = {

        if (!guardando) {

            if (
                productoId != null ||
                cantidad.isNotBlank() ||
                motivo.isNotBlank() ||
                observaciones.isNotBlank()
            ) {

                mostrarSalir = true

            } else {

                onVolver()
            }
        }
    }

    BackHandler(enabled = true) {

        solicitarSalida()
    }

    // =================================================
    // INTERFAZ PRINCIPAL
    // =================================================

    Scaffold(

        containerColor = FondoMovimiento,

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {

            SnackbarHost(snackbarHostState)
        },

        bottomBar = {

            Surface(

                color = Color.White,

                shadowElevation = 6.dp
            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {

                    Button(

                        onClick = {

                            mostrarConfirmacion = true
                        },

                        enabled =
                            formularioValido && !guardando,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),

                        shape = RoundedCornerShape(14.dp),

                        colors = ButtonDefaults.buttonColors(

                            containerColor = colorTipo,

                            contentColor = Color.White
                        )
                    ) {

                        if (guardando) {

                            CircularProgressIndicator(

                                modifier = Modifier.size(22.dp),

                                color = Color.White,

                                strokeWidth = 2.dp
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text("Registrando...")

                        } else {

                            Text(

                                text = "Confirmar movimiento",

                                fontSize = 15.sp,

                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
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

                IconButton(

                    onClick = solicitarSalida,

                    enabled = !guardando
                ) {

                    Text(

                        text = "‹",

                        fontSize = 34.sp,

                        color = VerdeMovimiento
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = titulo,

                        fontSize = 25.sp,

                        fontWeight = FontWeight.Bold,

                        color = colorTipo
                    )

                    Text(

                        text = "Registrá un movimiento de inventario",

                        fontSize = 12.sp,

                        color = GrisMovimiento
                    )
                }
            }

            // =========================================
            // TIPO DE MOVIMIENTO
            // =========================================

            Text(

                text = "Tipo de movimiento",

                fontSize = 15.sp,

                fontWeight = FontWeight.SemiBold,

                color = VerdeMovimiento
            )

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                val opciones = listOf(

                    TipoMovimientoStock.INGRESO to "Ingreso",

                    TipoMovimientoStock.EGRESO to "Egreso",

                    TipoMovimientoStock.AJUSTE to "Ajuste"
                )

                opciones.forEach { opcion ->

                    val seleccionado =
                        tipo == opcion.first

                    val colorOpcion = when (opcion.first) {

                        TipoMovimientoStock.EGRESO ->
                            RojoMovimiento

                        TipoMovimientoStock.AJUSTE ->
                            NaranjaMovimiento

                        else ->
                            VerdeMovimiento
                    }

                    Card(

                        onClick = {

                            tipo = opcion.first

                            cantidad = ""

                            motivo = ""
                        },

                        enabled = !guardando,

                        modifier = Modifier.weight(1f),

                        shape = RoundedCornerShape(12.dp),

                        colors = CardDefaults.cardColors(

                            containerColor =
                                if (seleccionado) {
                                    colorOpcion
                                } else {
                                    Color.White
                                }
                        )
                    ) {

                        Box(

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),

                            contentAlignment =
                                Alignment.Center
                        ) {

                            Text(

                                text = opcion.second,

                                fontSize = 13.sp,

                                fontWeight =
                                    FontWeight.SemiBold,

                                color = if (seleccionado) {
                                    Color.White
                                } else {
                                    colorOpcion
                                }
                            )
                        }
                    }
                }
            }

            // =========================================
            // SELECTOR DE PRODUCTO
            // =========================================

            Text(

                text = "Producto *",

                fontSize = 15.sp,

                fontWeight = FontWeight.SemiBold,

                color = VerdeMovimiento
            )

            Card(

                onClick = {

                    mostrarSelector = true
                },

                enabled = !guardando,

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp),

                colors = CardDefaults.cardColors(

                    containerColor = Color.White
                )
            ) {

                Row(

                    modifier = Modifier.padding(16.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(

                        text = "📦",

                        fontSize = 27.sp
                    )

                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = productoSeleccionado?.nombre
                                ?: "Seleccionar producto",

                            fontSize = 15.sp,

                            fontWeight =
                                FontWeight.SemiBold,

                            color = VerdeMovimiento
                        )

                        Text(

                            text = if (
                                productoSeleccionado != null
                            ) {

                                "Stock: $stockActual unidades"

                            } else {

                                "Elegí un producto del inventario"
                            },

                            fontSize = 12.sp,

                            color = GrisMovimiento
                        )
                    }

                    Text(

                        text = "⌄",

                        fontSize = 24.sp,

                        color = VerdeMovimiento
                    )
                }
            }

            // =========================================
            // STOCK ACTUAL
            // =========================================

            if (productoSeleccionado != null) {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(

                        containerColor =
                            VerdeClaroMovimiento
                    )
                ) {

                    Column(

                        modifier = Modifier.padding(18.dp)
                    ) {

                        Text(

                            text = "Stock disponible",

                            fontSize = 13.sp,

                            color = VerdeMovimiento
                        )

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(

                            text = "$stockActual unidades",

                            fontSize = 29.sp,

                            fontWeight = FontWeight.Bold,

                            color = VerdeMovimiento
                        )

                        Text(

                            text = "Stock mínimo: " +
                                    "${productoSeleccionado.stockMinimo} unidades",

                            fontSize = 12.sp,

                            color = VerdeMovimiento
                        )
                    }
                }
            }

            // =========================================
            // CANTIDAD
            // =========================================

            OutlinedTextField(

                value = cantidad,

                onValueChange = { valor ->

                    if (
                        valor.length <= 10 &&
                        valor.all { it in '0'..'9' }
                    ) {

                        cantidad = valor
                    }
                },

                modifier = Modifier.fillMaxWidth(),

                enabled = !guardando,

                label = {

                    Text(

                        if (tipo == TipoMovimientoStock.AJUSTE) {

                            "Nuevo stock real *"

                        } else {

                            "Cantidad de unidades *"
                        }
                    )
                },

                placeholder = {

                    Text("0")
                },

                keyboardOptions = KeyboardOptions(

                    keyboardType = KeyboardType.Number
                ),

                singleLine = true,

                isError = errorCantidad != null,

                supportingText = {

                    if (errorCantidad != null) {

                        Text(errorCantidad)

                    } else if (
                        tipo == TipoMovimientoStock.AJUSTE
                    ) {

                        Text(
                            "Ingresá la cantidad total que tenés actualmente."
                        )
                    }
                },

                shape = RoundedCornerShape(14.dp),

                colors = coloresCampoMovimiento()
            )

            // =========================================
            // MOTIVO
            // =========================================

            OutlinedTextField(

                value = motivo,

                onValueChange = {

                    motivo = it
                },

                modifier = Modifier.fillMaxWidth(),

                enabled = !guardando,

                label = {

                    Text("Motivo del movimiento *")
                },

                placeholder = {

                    Text("Ingresá un motivo")
                },

                singleLine = true,

                shape = RoundedCornerShape(14.dp),

                colors = coloresCampoMovimiento()
            )

            // =========================================
            // MOTIVOS SUGERIDOS
            // =========================================

            Text(

                text = "Motivos frecuentes",

                fontSize = 12.sp,

                color = GrisMovimiento
            )

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                motivosSugeridos.forEach { sugerencia ->

                    FilterChip(

                        selected = motivo == sugerencia,

                        onClick = {

                            motivo = sugerencia
                        },

                        enabled = !guardando,

                        label = {

                            Text(sugerencia)
                        },

                        colors = FilterChipDefaults
                            .filterChipColors(

                                containerColor =
                                    Color.White,

                                labelColor =
                                    GrisMovimiento,

                                selectedContainerColor =
                                    fondoTipo,

                                selectedLabelColor =
                                    colorTipo
                            )
                    )
                }
            }

            // =========================================
            // OBSERVACIONES
            // =========================================

            OutlinedTextField(

                value = observaciones,

                onValueChange = {

                    observaciones = it
                },

                modifier = Modifier.fillMaxWidth(),

                enabled = !guardando,

                label = {

                    Text("Observaciones (opcional)")
                },

                placeholder = {

                    Text("Información adicional...")
                },

                minLines = 3,

                maxLines = 5,

                shape = RoundedCornerShape(14.dp),

                colors = coloresCampoMovimiento()
            )

            // =========================================
            // VISTA PREVIA DEL MOVIMIENTO
            // =========================================

            if (
                productoSeleccionado != null &&
                stockResultante != null
            ) {

                ResumenMovimiento(

                    stockAnterior = stockActual,

                    stockPosterior = stockResultante,

                    color = colorTipo,

                    fondo = fondoTipo,

                    valido = errorCantidad == null
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }
    }

    // =================================================
    // DIÁLOGO PARA SELECCIONAR PRODUCTO
    // =================================================

    if (mostrarSelector) {

        SelectorProductoMovimiento(

            productos = productos,

            productoSeleccionadoId = productoId,

            onSeleccionar = { producto ->

                productoId = producto.id

                cantidad = ""

                mostrarSelector = false
            },

            onCerrar = {

                mostrarSelector = false
            }
        )
    }

    // =================================================
    // CONFIRMAR MOVIMIENTO
    // =================================================

    if (mostrarConfirmacion) {

        AlertDialog(

            onDismissRequest = {

                if (!guardando) {

                    mostrarConfirmacion = false
                }
            },

            title = {

                Text(

                    text = "Confirmar movimiento",

                    color = VerdeMovimiento
                )
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(

                        text = productoSeleccionado?.nombre
                            ?: "Producto no disponible",

                        fontWeight = FontWeight.Bold,

                        color = VerdeMovimiento
                    )

                    Text(

                        text = titulo,

                        color = colorTipo
                    )

                    Text(

                        text = "Stock anterior: $stockActual unidades",

                        color = GrisMovimiento
                    )

                    Text(

                        text = "Stock posterior: " +
                                "${stockResultante ?: 0} unidades",

                        color = VerdeMovimiento,

                        fontWeight = FontWeight.SemiBold
                    )

                    Text(

                        text = "El movimiento quedará registrado " +
                                "en el historial de inventario.",

                        fontSize = 12.sp,

                        color = GrisMovimiento
                    )
                }
            },

            confirmButton = {

                TextButton(

                    enabled =
                        formularioValido && !guardando,

                    onClick = {

                        val id = productoId

                        val unidades = cantidadNumerica

                        if (
                            id != null &&
                            unidades != null &&
                            formularioValido
                        ) {

                            mostrarConfirmacion = false

                            stockViewModel.registrarMovimiento(

                                productoId = id,

                                tipo = tipo,

                                cantidad = unidades,

                                motivo = motivo,

                                observaciones = observaciones,

                                onSuccess = onGuardado
                            )
                        }
                    }
                ) {

                    Text(

                        text = "Confirmar",

                        color = colorTipo,

                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(

                    enabled = !guardando,

                    onClick = {

                        mostrarConfirmacion = false
                    }
                ) {

                    Text(

                        text = "Cancelar",

                        color = GrisMovimiento
                    )
                }
            },

            containerColor = Color.White
        )
    }

    // =================================================
    // CONFIRMAR SALIDA
    // =================================================

    if (mostrarSalir) {

        AlertDialog(

            onDismissRequest = {

                mostrarSalir = false
            },

            title = {

                Text(

                    text = "Descartar movimiento",

                    color = VerdeMovimiento
                )
            },

            text = {

                Text(

                    text = "Los datos ingresados no se guardarán. " +
                            "¿Querés salir del formulario?",

                    color = GrisMovimiento
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        mostrarSalir = false

                        onVolver()
                    }
                ) {

                    Text(

                        text = "Descartar",

                        color = RojoMovimiento
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        mostrarSalir = false
                    }
                ) {

                    Text(

                        text = "Continuar editando",

                        color = VerdeMovimiento
                    )
                }
            },

            containerColor = Color.White
        )
    }
}

// =====================================================
// SELECTOR DE PRODUCTOS
// =====================================================

@Composable
private fun SelectorProductoMovimiento(
    productos: List<Producto>,
    productoSeleccionadoId: Long?,
    onSeleccionar: (Producto) -> Unit,
    onCerrar: () -> Unit
) {

    var busqueda by rememberSaveable {

        mutableStateOf("")
    }

    val productosFiltrados = productos.filter { producto ->

        val texto = busqueda.trim()

        texto.isBlank() ||

                producto.nombre.contains(
                    texto,
                    ignoreCase = true
                ) ||

                producto.categoria.contains(
                    texto,
                    ignoreCase = true
                ) ||

                producto.aroma.contains(
                    texto,
                    ignoreCase = true
                ) ||

                producto.codigo.contains(
                    texto,
                    ignoreCase = true
                )
    }

    AlertDialog(

        onDismissRequest = onCerrar,

        title = {

            Text(

                text = "Seleccionar producto",

                color = VerdeMovimiento
            )
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(

                    value = busqueda,

                    onValueChange = {

                        busqueda = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    placeholder = {

                        Text("Buscar producto...")
                    },

                    leadingIcon = {

                        Text("🔍")
                    },

                    singleLine = true,

                    shape = RoundedCornerShape(12.dp),

                    colors = coloresCampoMovimiento()
                )

                if (productosFiltrados.isEmpty()) {

                    Text(

                        text = if (productos.isEmpty()) {

                            "Todavía no hay productos registrados."

                        } else {

                            "No encontramos productos."
                        },

                        color = GrisMovimiento,

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),

                        textAlign = TextAlign.Center
                    )

                } else {

                    LazyColumn(

                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        items(

                            items = productosFiltrados,

                            key = { it.id }

                        ) { producto ->

                            val seleccionado =
                                producto.id ==
                                        productoSeleccionadoId

                            Card(

                                onClick = {

                                    onSeleccionar(producto)
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                shape =
                                    RoundedCornerShape(12.dp),

                                colors = CardDefaults.cardColors(

                                    containerColor =
                                        if (seleccionado) {

                                            VerdeClaroMovimiento

                                        } else {

                                            FondoMovimiento
                                        }
                                )
                            ) {

                                Row(

                                    modifier =
                                        Modifier.padding(12.dp),

                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(

                                        text = "📦",

                                        fontSize = 24.sp
                                    )

                                    Spacer(

                                        modifier =
                                            Modifier.width(10.dp)
                                    )

                                    Column(

                                        modifier =
                                            Modifier.weight(1f)
                                    ) {

                                        Text(

                                            text = producto.nombre,

                                            fontWeight =
                                                FontWeight.SemiBold,

                                            color = VerdeMovimiento
                                        )

                                        val detalle = listOf(

                                            producto.categoria,

                                            producto.aroma,

                                            producto.presentacion

                                        ).filter {

                                            it.isNotBlank()

                                        }.joinToString(" · ")

                                        if (detalle.isNotBlank()) {

                                            Text(

                                                text = detalle,

                                                fontSize = 11.sp,

                                                color = GrisMovimiento
                                            )
                                        }

                                        Text(

                                            text = "${producto.stock} unidades",

                                            fontSize = 12.sp,

                                            color =
                                                if (producto.stock == 0) {

                                                    RojoMovimiento

                                                } else {

                                                    VerdeMovimiento
                                                }
                                        )
                                    }

                                    if (seleccionado) {

                                        Text(

                                            text = "✓",

                                            fontSize = 20.sp,

                                            color = VerdeMovimiento
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(onClick = onCerrar) {

                Text(

                    text = "Cerrar",

                    color = VerdeMovimiento
                )
            }
        },

        containerColor = Color.White
    )
}

// =====================================================
// RESUMEN DEL MOVIMIENTO
// =====================================================

@Composable
private fun ResumenMovimiento(
    stockAnterior: Int,
    stockPosterior: Long,
    color: Color,
    fondo: Color,
    valido: Boolean
) {

    val diferencia =
        stockPosterior - stockAnterior.toLong()

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = Color.White
        )
    ) {

        Column(

            modifier = Modifier.padding(18.dp)
        ) {

            Text(

                text = "Resumen del movimiento",

                fontSize = 16.sp,

                fontWeight = FontWeight.Bold,

                color = VerdeMovimiento
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(

                    modifier = Modifier.weight(1f),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(

                        text = "Anterior",

                        fontSize = 12.sp,

                        color = GrisMovimiento
                    )

                    Text(

                        text = stockAnterior.toString(),

                        fontSize = 28.sp,

                        fontWeight = FontWeight.Bold,

                        color = VerdeMovimiento
                    )
                }

                Text(

                    text = "→",

                    fontSize = 27.sp,

                    color = GrisMovimiento
                )

                Column(

                    modifier = Modifier.weight(1f),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(

                        text = "Posterior",

                        fontSize = 12.sp,

                        color = GrisMovimiento
                    )

                    Text(

                        text = stockPosterior.toString(),

                        fontSize = 28.sp,

                        fontWeight = FontWeight.Bold,

                        color = if (valido) {

                            color

                        } else {

                            RojoMovimiento
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Box(

                modifier = Modifier
                    .fillMaxWidth()
                    .background(

                        if (valido) {
                            fondo
                        } else {
                            RojoClaroMovimiento
                        },

                        RoundedCornerShape(10.dp)
                    )
                    .padding(12.dp),

                contentAlignment = Alignment.Center
            ) {

                Text(

                    text = if (!valido) {

                        "Movimiento no permitido"

                    } else {

                        val signo = if (diferencia > 0) {
                            "+"
                        } else {
                            ""
                        }

                        "Variación: $signo$diferencia unidades"
                    },

                    fontSize = 14.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = if (valido) {

                        color

                    } else {

                        RojoMovimiento
                    }
                )
            }
        }
    }
}

// =====================================================
// COLORES DE LOS CAMPOS
// =====================================================

@Composable
private fun coloresCampoMovimiento() =

    OutlinedTextFieldDefaults.colors(

        focusedBorderColor = VerdeMovimiento,

        unfocusedBorderColor = Color(0xFFE7E5E4),

        focusedContainerColor = Color.White,

        unfocusedContainerColor = Color.White,

        focusedTextColor = VerdeMovimiento,

        unfocusedTextColor = VerdeMovimiento,

        focusedLabelColor = VerdeMovimiento,

        unfocusedLabelColor = GrisMovimiento,

        cursorColor = VerdeMovimiento,

        errorBorderColor = RojoMovimiento,

        errorLabelColor = RojoMovimiento,

        errorSupportingTextColor = RojoMovimiento
    )
