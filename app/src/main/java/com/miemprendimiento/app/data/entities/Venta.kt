
package com.miemprendimiento.app.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ventas",
    indices = [
        Index(value = ["fecha"]),
        Index(value = ["estado"]),
        Index(value = ["medioPago"])
    ]
)
data class Venta(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // =================================================
    // CLIENTE
    // =================================================

    val clienteId: Long? = null,

    val clienteNombre: String = "Consumidor final",

    // =================================================
    // IMPORTES EN CENTAVOS
    // =================================================

    val subtotal: Long = 0,

    val descuento: Long = 0,

    val total: Long = 0,

    val costoTotal: Long = 0,

    val ganancia: Long = 0,

    // =================================================
    // CANTIDADES
    // =================================================

    val totalProductos: Int = 0,

    val totalUnidades: Int = 0,

    // =================================================
    // PAGO
    // =================================================

    val medioPago: String = MedioPagoVenta.EFECTIVO,

    val montoRecibido: Long = 0,

    val vuelto: Long = 0,

    // =================================================
    // ESTADO
    // =================================================

    val estado: String = EstadoVenta.COMPLETADA,

    // =================================================
    // INFORMACIÓN ADICIONAL
    // =================================================

    val observaciones: String = "",

    val fecha: Long = System.currentTimeMillis(),

    // =================================================
    // ANULACIÓN
    // =================================================

    val fechaAnulacion: Long? = null,

    val motivoAnulacion: String? = null
)

// =====================================================
// MEDIOS DE PAGO
// =====================================================

object MedioPagoVenta {

    const val EFECTIVO = "EFECTIVO"

    const val TRANSFERENCIA = "TRANSFERENCIA"

    const val MERCADO_PAGO = "MERCADO_PAGO"

    const val TARJETA_DEBITO = "TARJETA_DEBITO"

    const val TARJETA_CREDITO = "TARJETA_CREDITO"

    const val OTRO = "OTRO"
}

// =====================================================
// ESTADOS DE VENTA
// =====================================================

object EstadoVenta {

    const val COMPLETADA = "COMPLETADA"

    const val ANULADA = "ANULADA"
}
