
package com.miemprendimiento.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(

    tableName = "detalles_venta",

    foreignKeys = [

        ForeignKey(

            entity = Venta::class,

            parentColumns = ["id"],

            childColumns = ["ventaId"],

            onDelete = ForeignKey.RESTRICT
        ),

        ForeignKey(

            entity = Producto::class,

            parentColumns = ["id"],

            childColumns = ["productoId"],

            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [

        Index(value = ["ventaId"]),

        Index(value = ["productoId"])
    ]
)
data class DetalleVenta(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // =================================================
    // RELACIONES
    // =================================================

    val ventaId: Long,

    val productoId: Long,

    // =================================================
    // INFORMACIÓN HISTÓRICA DEL PRODUCTO
    // =================================================

    val productoNombre: String,

    val productoCodigo: String = "",

    val productoCategoria: String = "",

    val productoAroma: String = "",

    val productoPresentacion: String = "",

    // =================================================
    // CANTIDAD
    // =================================================

    val cantidad: Int,

    // =================================================
    // IMPORTES EN CENTAVOS
    // =================================================

    val costoUnitario: Long,

    val precioUnitario: Long,

    val subtotal: Long,

    val costoTotal: Long,

    // Ganancia de la línea antes del descuento general

    val ganancia: Long
)
