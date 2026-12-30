
package com.miemprendimiento.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class Producto(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nombre: String,

    val descripcion: String = "",

    val categoria: String = "",

    val aroma: String = "",

    val presentacion: String = "",

    val codigo: String = "",

    val costo: Long = 0,

    val precioVenta: Long = 0,

    val stock: Int = 0,

    val stockMinimo: Int = 0,

    // IMAGEN OPCIONAL
    val imagenRuta: String? = null,

    val activo: Boolean = true,

    val fechaCreacion: Long = System.currentTimeMillis(),

    val fechaActualizacion: Long = System.currentTimeMillis()
)
