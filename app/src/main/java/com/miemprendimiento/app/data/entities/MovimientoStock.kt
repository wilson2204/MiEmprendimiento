
package com.miemprendimiento.app.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "movimientos_stock",

    foreignKeys = [
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["productoId"]),
        Index(value = ["fecha"]),
        Index(value = ["tipo"])
    ]
)
data class MovimientoStock(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val productoId: Long,

    val productoNombre: String,

    val tipo: String,

    val cantidad: Int,

    val stockAnterior: Int,

    val stockPosterior: Int,

    val motivo: String = "",

    val observaciones: String = "",

    val fecha: Long = System.currentTimeMillis()
)

object TipoMovimientoStock {

    const val INGRESO = "INGRESO"

    const val EGRESO = "EGRESO"

    const val AJUSTE = "AJUSTE"

    const val VENTA = "VENTA"

    const val COMPRA = "COMPRA"

    const val DEVOLUCION = "DEVOLUCION"

    const val INICIAL = "INICIAL"
}
