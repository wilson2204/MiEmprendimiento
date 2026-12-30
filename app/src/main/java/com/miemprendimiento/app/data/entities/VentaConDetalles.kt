
package com.miemprendimiento.app.data.entities

import androidx.room.Embedded
import androidx.room.Relation

data class VentaConDetalles(

    @Embedded
    val venta: Venta,

    @Relation(

        parentColumn = "id",

        entityColumn = "ventaId"

    )
    val detalles: List<DetalleVenta>
)
