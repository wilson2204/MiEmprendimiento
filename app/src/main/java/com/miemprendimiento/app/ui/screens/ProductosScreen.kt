
package com.miemprendimiento.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.utils.ImageManager
import com.miemprendimiento.app.viewmodel.ProductoViewModel
import kotlinx.coroutines.CancellationException
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

// =====================================================
// COLORES
// =====================================================

private val FondoProductos = Color(0xFFF8F6F0)
private val VerdeProductos = Color(0xFF344E41)
private val VerdeClaroProductos = Color(0xFFE5EBDD)
private val GrisProductos = Color(0xFF78716C)
private val NaranjaProductos = Color(0xFFB7791F)
private val RojoProductos = Color(0xFFB91C1C)

// =====================================================
// PANTALLA PRINCIPAL DE PRODUCTOS
// =====================================================

@Composable
fun ProductosScreen(
    onNuevoProducto: () -> Unit = {},
    onEditarProducto: (Producto) -> Unit = {},
    productoViewModel: ProductoViewModel = viewModel()
) {

    val productos by productoViewModel.productos
        .collectAsStateWithLifecycle()

    val busqueda by productoViewModel.busqueda
        .collectAsStateWithLifecycle()

    val totalProductos by productoViewModel.totalProductos
        .collectAsStateWithLifecycle()

    val stockBajo by productoViewModel.productosStockBajo
        .collectAsStateWithLifecycle()

    val error by productoViewModel.error
        .collectAsStateWithLifecycle()

    val mensaje by productoViewModel.mensaje
        .collectAsStateWithLifecycle()

    val guardando by productoViewModel.guardando
        .collectAsStateWithLifecycle()

    var productoEliminar by remember {
        mutableStateOf<Producto?>(null)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // =================================================
    // NOTIFICACIONES
    // =================================================

    LaunchedEffect(error) {

        error?.let {

            snackbarHostState.showSnackbar(it)

            productoViewModel.limpiarError()
        }
    }

    LaunchedEffect(mensaje) {

        mensaje?.let {

            snackbarHostState.showSnackbar(it)

            productoViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        containerColor = FondoProductos,

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            // =========================================
            // ENCABEZADO
            // =========================================

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Productos",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeProductos
                    )

                    Text(
                        text = "Administrá tu inventario",
                        fontSize = 13.sp,
                        color = GrisProductos
                    )
                }

                Button(
                    onClick = onNuevoProducto,

                    enabled = !guardando,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeProductos,
                        contentColor = Color.White
                    ),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Text("+ Nuevo")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // =========================================
            // ESTADÍSTICAS
            // =========================================

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                TarjetaEstadisticaProducto(
                    titulo = "Total productos",
                    valor = totalProductos.toString(),
                    color = VerdeProductos,
                    modifier = Modifier.weight(1f)
                )

                TarjetaEstadisticaProducto(
                    titulo = "Stock bajo",
                    valor = stockBajo.size.toString(),
                    color = NaranjaProductos,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // =========================================
            // BUSCADOR
            // =========================================

            OutlinedTextField(
                value = busqueda,

                onValueChange = {
                    productoViewModel.cambiarBusqueda(it)
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {

                    Text(
                        text = "Buscar productos...",
                        color = GrisProductos
                    )
                },

                leadingIcon = {

                    Text("🔍")
                },

                trailingIcon = {

                    if (busqueda.isNotEmpty()) {

                        TextButton(
                            onClick = {
                                productoViewModel
                                    .cambiarBusqueda("")
                            }
                        ) {

                            Text(
                                text = "×",
                                color = VerdeProductos,
                                fontSize = 22.sp
                            )
                        }
                    }
                },

                singleLine = true,

                shape = RoundedCornerShape(14.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VerdeProductos,

                    unfocusedBorderColor =
                        Color(0xFFE7E5E4),

                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,

                    focusedTextColor = VerdeProductos,
                    unfocusedTextColor = VerdeProductos,

                    cursorColor = VerdeProductos
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // =========================================
            // LISTADO O ESTADO VACÍO
            // =========================================

            if (productos.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    contentAlignment = Alignment.Center
                ) {

                    EstadoVacioProductos(
                        buscando = busqueda.isNotBlank(),
                        onNuevoProducto = onNuevoProducto,
                        habilitado = !guardando
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp),

                    contentPadding = PaddingValues(
                        bottom = 20.dp
                    )
                ) {

                    items(
                        items = productos,
                        key = { it.id }
                    ) { producto ->

                        TarjetaProducto(
                            producto = producto,

                            habilitado = !guardando,

                            onEditar = {

                                onEditarProducto(producto)
                            },

                            onEliminar = {

                                productoEliminar = producto
                            }
                        )
                    }
                }
            }
        }
    }

    // =================================================
    // CONFIRMACIÓN DE ELIMINACIÓN
    // =================================================

    productoEliminar?.let { producto ->

        AlertDialog(
            onDismissRequest = {

                if (!guardando) {

                    productoEliminar = null
                }
            },

            title = {

                Text("Eliminar producto")
            },

            text = {

                Text(
                    "¿Querés eliminar \"${producto.nombre}\" " +
                            "del listado de productos?"
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !guardando,

                    onClick = {

                        productoViewModel.eliminarProducto(
                            id = producto.id,

                            onSuccess = {

                                productoEliminar = null
                            }
                        )
                    }
                ) {

                    if (guardando) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = RojoProductos,
                            strokeWidth = 2.dp
                        )

                    } else {

                        Text(
                            text = "Eliminar",
                            color = RojoProductos
                        )
                    }
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !guardando,

                    onClick = {

                        productoEliminar = null
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = VerdeProductos
                    )
                }
            },

            containerColor = Color.White,

            titleContentColor = VerdeProductos,

            textContentColor = GrisProductos
        )
    }
}

// =====================================================
// TARJETA DE ESTADÍSTICA
// =====================================================

@Composable
private fun TarjetaEstadisticaProducto(
    titulo: String,
    valor: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = titulo,
                fontSize = 13.sp,
                color = GrisProductos
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = valor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

// =====================================================
// TARJETA DE PRODUCTO
// =====================================================

@Composable
private fun TarjetaProducto(
    producto: Producto,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    habilitado: Boolean = true
) {

    val context = LocalContext.current

    // =================================================
    // CARGAR FOTOGRAFÍA LOCAL
    // =================================================

    val bitmapImagen by produceState<Bitmap?>(
        initialValue = null,
        key1 = producto.id,
        key2 = producto.imagenRuta
    ) {

        value = null

        value = try {

            ImageManager.cargarBitmap(
                context,
                producto.imagenRuta
            )

        } catch (e: CancellationException) {

            throw e

        } catch (_: Exception) {

            null
        }
    }

    // =================================================
    // ESTADO DEL STOCK
    // =================================================

    val sinStock = producto.stock == 0

    val stockBajo =
        producto.stock <= producto.stockMinimo

    val colorStock = when {

        sinStock -> RojoProductos

        stockBajo -> NaranjaProductos

        else -> VerdeProductos
    }

    val fondoStock = when {

        sinStock -> Color(0xFFFEE2E2)

        stockBajo -> Color(0xFFFEF3C7)

        else -> VerdeClaroProductos
    }

    val detalle = listOf(
        producto.categoria,
        producto.aroma,
        producto.presentacion
    )
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                // =====================================
                // FOTOGRAFÍA DEL PRODUCTO
                // =====================================

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VerdeClaroProductos),

                    contentAlignment = Alignment.Center
                ) {

                    val bitmap = bitmapImagen

                    if (bitmap != null) {

                        Image(
                            bitmap = bitmap.asImageBitmap(),

                            contentDescription =
                                "Imagen de ${producto.nombre}",

                            modifier = Modifier.fillMaxSize(),

                            contentScale = ContentScale.Crop
                        )

                    } else {

                        Text(
                            text = "📦",
                            fontSize = 32.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // =====================================
                // INFORMACIÓN DEL PRODUCTO
                // =====================================

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = producto.nombre,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VerdeProductos
                    )

                    if (detalle.isNotBlank()) {

                        Spacer(
                            modifier = Modifier.height(3.dp)
                        )

                        Text(
                            text = detalle,
                            fontSize = 12.sp,
                            color = GrisProductos
                        )
                    }

                    if (producto.codigo.isNotBlank()) {

                        Spacer(
                            modifier = Modifier.height(3.dp)
                        )

                        Text(
                            text = "Código: ${producto.codigo}",
                            fontSize = 11.sp,
                            color = GrisProductos
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = formatearPrecioProducto(
                            producto.precioVenta
                        ),

                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeProductos
                    )

                    Text(
                        text = "Costo: ${
                            formatearPrecioProducto(
                                producto.costo
                            )
                        }",

                        fontSize = 11.sp,
                        color = GrisProductos
                    )
                }

                // =====================================
                // ACCIONES
                // =====================================

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    IconButton(
                        onClick = onEditar,

                        enabled = habilitado,

                        modifier = Modifier.semantics {
                            contentDescription =
                                "Editar ${producto.nombre}"
                        }
                    ) {

                        Text(
                            text = "✏️",
                            fontSize = 18.sp
                        )
                    }

                    IconButton(
                        onClick = onEliminar,

                        enabled = habilitado,

                        modifier = Modifier.semantics {
                            contentDescription =
                                "Eliminar ${producto.nombre}"
                        }
                    ) {

                        Text(
                            text = "🗑️",
                            fontSize = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = Color(0xFFF0EFEB)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // =========================================
            // STOCK DISPONIBLE
            // =========================================

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Stock disponible",
                    fontSize = 12.sp,
                    color = GrisProductos
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .background(
                            fondoStock,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                ) {

                    Text(
                        text = when {

                            sinStock ->
                                "Sin stock"

                            stockBajo ->
                                "${producto.stock} u. · Stock bajo"

                            else ->
                                "${producto.stock} unidades"
                        },

                        color = colorStock,

                        fontSize = 12.sp,

                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// =====================================================
// ESTADO VACÍO
// =====================================================

@Composable
private fun EstadoVacioProductos(
    buscando: Boolean,
    onNuevoProducto: () -> Unit,
    habilitado: Boolean = true
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,

        modifier = Modifier.padding(24.dp)
    ) {

        Box(
            modifier = Modifier
                .size(84.dp)
                .background(
                    VerdeClaroProductos,
                    RoundedCornerShape(28.dp)
                ),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = if (buscando) "🔍" else "📦",
                fontSize = 38.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (buscando) {

                "No encontramos productos"

            } else {

                "Todavía no hay productos"
            },

            fontSize = 20.sp,

            fontWeight = FontWeight.Bold,

            color = VerdeProductos,

            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (buscando) {

                "Probá buscando con otro nombre o categoría."

            } else {

                "Agregá tu primer producto para comenzar " +
                        "a gestionar tu emprendimiento."
            },

            fontSize = 14.sp,

            color = GrisProductos,

            textAlign = TextAlign.Center
        )

        if (!buscando) {

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onNuevoProducto,

                enabled = habilitado,

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeProductos,
                    contentColor = Color.White
                )
            ) {

                Text("+ Agregar producto")
            }
        }
    }
}

// =====================================================
// FORMATEAR IMPORTES EN PESOS ARGENTINOS
// =====================================================

private fun formatearPrecioProducto(
    centavos: Long
): String {

    val formato = NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("es-AR")
    )

    return formato.format(
        BigDecimal.valueOf(centavos, 2)
    )
}
