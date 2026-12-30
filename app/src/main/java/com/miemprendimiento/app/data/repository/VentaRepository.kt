package com.miemprendimiento.app.data.repository

import androidx.room.withTransaction
import com.miemprendimiento.app.data.entities.*
import com.miemprendimiento.app.data.local.AppDatabase
import java.time.LocalDate
import java.time.ZoneId

data class ItemCarritoVenta(
    val productoId: Long,
    val cantidad: Int,
    val precioUnitario: Long
)

class VentaRepository(
    private val database: AppDatabase
) {

    private val productoDao = database.productoDao()
    private val ventaDao = database.ventaDao()
    private val detalleVentaDao = database.detalleVentaDao()
    private val movimientoStockDao = database.movimientoStockDao()
    private val clienteDao = database.clienteDao()

    val productosDisponibles =
        productoDao.obtenerProductosDisponibles()

    val ventas = ventaDao.obtenerVentas()

    // CONSULTAS

    fun obtenerVentas() =
        ventaDao.obtenerVentas()

    suspend fun obtenerPorId(id: Long) =
        ventaDao.obtenerPorId(id)

    suspend fun obtenerVentaPorId(id: Long) =
        ventaDao.obtenerPorId(id)

    fun obtenerVentaConDetalles(id: Long) =
        ventaDao.obtenerVentaConDetalles(id)

    fun obtenerUltimasVentas(limite: Int = 10) =
        ventaDao.obtenerUltimasVentas(limite)

    fun obtenerPorFecha(desde: Long, hasta: Long) =
        ventaDao.obtenerPorFecha(desde, hasta)

    fun obtenerVentasPorFecha(desde: Long, hasta: Long) =
        obtenerPorFecha(desde, hasta)

    fun obtenerPorEstado(estado: String) =
        ventaDao.obtenerPorEstado(estado)

    fun obtenerVentasPorEstado(estado: String) =
        obtenerPorEstado(estado)

    fun obtenerPorMedioPago(medioPago: String) =
        ventaDao.obtenerPorMedioPago(medioPago)

    fun obtenerVentasPorMedioPago(medioPago: String) =
        obtenerPorMedioPago(medioPago)

    fun buscarVentas(busqueda: String) =
        ventaDao.buscarVentas(busqueda.trim())

    // ESTADÍSTICAS

    fun obtenerTotalVentas(desde: Long, hasta: Long) =
        ventaDao.obtenerTotalVentas(desde, hasta)

    fun obtenerGanancia(desde: Long, hasta: Long) =
        ventaDao.obtenerGanancia(desde, hasta)

    fun obtenerCostoTotal(desde: Long, hasta: Long) =
        ventaDao.obtenerCostoTotal(desde, hasta)

    fun obtenerTotalDescuentos(desde: Long, hasta: Long) =
        ventaDao.obtenerTotalDescuentos(desde, hasta)

    fun contarVentas(desde: Long, hasta: Long) =
        ventaDao.contarVentas(desde, hasta)

    fun obtenerUnidadesVendidas(desde: Long, hasta: Long) =
        ventaDao.obtenerUnidadesVendidas(desde, hasta)

    fun obtenerTotalPorMedioPago(
        medioPago: String,
        desde: Long,
        hasta: Long
    ) = ventaDao.obtenerTotalPorMedioPago(
        medioPago, desde, hasta
    )

    fun contarVentasAnuladas(desde: Long, hasta: Long) =
        ventaDao.contarVentasAnuladas(desde, hasta)

    // FECHAS

    fun obtenerRangoHoy(): Pair<Long, Long> {

        val zona = ZoneId.systemDefault()
        val hoy = LocalDate.now(zona)

        return hoy.atStartOfDay(zona)
            .toInstant().toEpochMilli() to
                (hoy.plusDays(1)
                    .atStartOfDay(zona)
                    .toInstant().toEpochMilli() - 1)
    }

    fun obtenerRangoMesActual(): Pair<Long, Long> {

        val zona = ZoneId.systemDefault()
        val inicio = LocalDate.now(zona).withDayOfMonth(1)

        return inicio.atStartOfDay(zona)
            .toInstant().toEpochMilli() to
                (inicio.plusMonths(1)
                    .atStartOfDay(zona)
                    .toInstant().toEpochMilli() - 1)
    }

    // REGISTRAR VENTA

    suspend fun registrarVenta(
        items: List<ItemCarritoVenta>,
        clienteId: Long? = null,
        clienteNombre: String = "Consumidor final",
        descuento: Long = 0,
        medioPago: String = MedioPagoVenta.EFECTIVO,
        montoRecibido: Long? = null,
        observaciones: String = ""
    ): Long = database.withTransaction {

        require(items.isNotEmpty()) {
            "Agregá productos a la venta"
        }

        require(descuento >= 0) {
            "El descuento no puede ser negativo"
        }

        require(montoRecibido == null || montoRecibido >= 0) {
            "El monto recibido no puede ser negativo"
        }

        require(
            items.map { it.productoId }.distinct().size == items.size
        ) {
            "Hay productos duplicados en la venta"
        }

        require(
            medioPago in setOf(
                MedioPagoVenta.EFECTIVO,
                MedioPagoVenta.TRANSFERENCIA,
                MedioPagoVenta.MERCADO_PAGO,
                MedioPagoVenta.TARJETA_DEBITO,
                MedioPagoVenta.TARJETA_CREDITO,
                MedioPagoVenta.OTRO
            )
        ) {
            "Medio de pago inválido"
        }

        // VALIDAR CLIENTE

        val clienteRegistrado = clienteId?.let { id ->

            val cliente = clienteDao.obtenerPorId(id)
                ?: error("El cliente seleccionado no existe")

            check(cliente.activo) {
                "El cliente seleccionado está inactivo"
            }

            cliente
        }

        val nombreClienteDefinitivo =
            if (clienteRegistrado != null) {

                listOfNotNull(
                    clienteRegistrado.nombre,
                    clienteRegistrado.apellido
                )
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .ifBlank { "Consumidor final" }

            } else {

                clienteNombre.trim().ifBlank {
                    "Consumidor final"
                }
            }

        val fecha = System.currentTimeMillis()

        val productos = mutableMapOf<Long, Producto>()
        val detalles = mutableListOf<DetalleVenta>()

        var subtotal = 0L
        var costoTotal = 0L
        var totalUnidades = 0

        // VALIDAR PRODUCTOS Y CALCULAR IMPORTES

        items.forEach { item ->

            require(item.cantidad > 0) {
                "Cantidad inválida"
            }

            require(item.precioUnitario >= 0) {
                "Precio inválido"
            }

            val producto =
                productoDao.obtenerPorId(item.productoId)
                    ?: error("No se encontró el producto")

            check(producto.activo) {
                "El producto ${producto.nombre} está inactivo"
            }

            check(producto.stock >= item.cantidad) {
                "Stock insuficiente de ${producto.nombre}"
            }

            check(producto.costo >= 0) {
                "Costo inválido de ${producto.nombre}"
            }

            val subtotalItem = Math.multiplyExact(
                item.precioUnitario,
                item.cantidad.toLong()
            )

            val costoItem = Math.multiplyExact(
                producto.costo,
                item.cantidad.toLong()
            )

            subtotal = Math.addExact(subtotal, subtotalItem)
            costoTotal = Math.addExact(costoTotal, costoItem)

            totalUnidades = Math.addExact(
                totalUnidades,
                item.cantidad
            )

            productos[producto.id] = producto

            detalles.add(
                DetalleVenta(
                    ventaId = 0L,
                    productoId = producto.id,
                    productoNombre = producto.nombre,
                    productoCodigo = producto.codigo,
                    productoCategoria = producto.categoria,
                    productoAroma = producto.aroma,
                    productoPresentacion = producto.presentacion,
                    cantidad = item.cantidad,
                    costoUnitario = producto.costo,
                    precioUnitario = item.precioUnitario,
                    subtotal = subtotalItem,
                    costoTotal = costoItem,
                    ganancia = subtotalItem - costoItem
                )
            )
        }

        // VALIDAR PAGO

        require(descuento <= subtotal) {
            "El descuento supera el subtotal"
        }

        val total = subtotal - descuento

        val recibido =
            if (medioPago == MedioPagoVenta.EFECTIVO) {
                montoRecibido ?: total
            } else {
                total
            }

        require(recibido >= total) {
            "El monto recibido es insuficiente"
        }

        // GUARDAR CABECERA

        val ventaId = ventaDao.insertar(
            Venta(
                clienteId = clienteRegistrado?.id,
                clienteNombre = nombreClienteDefinitivo,
                subtotal = subtotal,
                descuento = descuento,
                total = total,
                costoTotal = costoTotal,
                ganancia = total - costoTotal,
                totalProductos = items.size,
                totalUnidades = totalUnidades,
                medioPago = medioPago,
                montoRecibido = recibido,
                vuelto = recibido - total,
                estado = EstadoVenta.COMPLETADA,
                observaciones = observaciones.trim(),
                fecha = fecha
            )
        )

        check(ventaId > 0) {
            "No se pudo guardar la venta"
        }

        // GUARDAR DETALLES

        detalleVentaDao.insertarDetalles(
            detalles.map {
                it.copy(ventaId = ventaId)
            }
        )

        // DESCONTAR STOCK

        items.forEach { item ->

            val producto =
                productos.getValue(item.productoId)

            val filas = productoDao.retirarStock(
                producto.id,
                item.cantidad,
                fecha
            )

            check(filas == 1) {
                "No se pudo descontar el stock de ${producto.nombre}"
            }

            movimientoStockDao.insertar(
                MovimientoStock(
                    productoId = producto.id,
                    productoNombre = producto.nombre,
                    tipo = TipoMovimientoStock.VENTA,
                    cantidad = item.cantidad,
                    stockAnterior = producto.stock,
                    stockPosterior = producto.stock - item.cantidad,
                    motivo = "Venta #$ventaId",
                    observaciones = observaciones.trim(),
                    fecha = fecha
                )
            )
        }

        ventaId
    }

    // ANULAR VENTA

    suspend fun anularVenta(
        ventaId: Long,
        motivo: String
    ) {

        database.withTransaction {

            require(motivo.isNotBlank()) {
                "Ingresá el motivo de la anulación"
            }

            val venta = ventaDao.obtenerPorId(ventaId)
                ?: error("La venta no existe")

            check(venta.estado == EstadoVenta.COMPLETADA) {
                "La venta ya está anulada"
            }

            val detalles =
                detalleVentaDao.obtenerDetallesDirectos(ventaId)

            check(detalles.isNotEmpty()) {
                "No se encontraron los productos de la venta"
            }

            val fecha = System.currentTimeMillis()

            detalles.forEach { detalle ->

                val producto =
                    productoDao.obtenerPorId(detalle.productoId)
                        ?: error(
                            "No se encontró el producto ${detalle.productoNombre}"
                        )

                check(detalle.cantidad > 0) {
                    "Cantidad inválida en la venta"
                }

                val stockNuevo = Math.addExact(
                    producto.stock,
                    detalle.cantidad
                )

                if (!producto.activo) {

                    productoDao.actualizar(
                        producto.copy(
                            activo = true,
                            fechaActualizacion = fecha
                        )
                    )
                }

                val filas = productoDao.ingresarStock(
                    producto.id,
                    detalle.cantidad,
                    fecha
                )

                check(filas == 1) {
                    "No se pudo restaurar el stock de ${producto.nombre}"
                }

                movimientoStockDao.insertar(
                    MovimientoStock(
                        productoId = producto.id,
                        productoNombre = producto.nombre,
                        tipo = TipoMovimientoStock.DEVOLUCION,
                        cantidad = detalle.cantidad,
                        stockAnterior = producto.stock,
                        stockPosterior = stockNuevo,
                        motivo = "Anulación de venta #$ventaId",
                        observaciones = motivo.trim(),
                        fecha = fecha
                    )
                )
            }

            check(
                ventaDao.anularVenta(
                    ventaId,
                    motivo.trim(),
                    fecha
                ) == 1
            ) {
                "No se pudo anular la venta"
            }
        }
    }
}