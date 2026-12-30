
package com.miemprendimiento.app.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "clientes",
    indices = [
        Index(value = ["nombre"]),
        Index(value = ["telefonoNormalizado"]),
        Index(value = ["contactoLookupKey"]),
        Index(value = ["activo"])
    ]
)
data class Cliente(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Datos personales
    val nombre: String,
    val apellido: String = "",
    val telefono: String = "",
    val telefonoSecundario: String = "",
    val telefonoNormalizado: String = "",
    val email: String = "",

    // Dirección
    val direccion: String = "",
    val localidad: String = "",
    val provincia: String = "",
    val codigoPostal: String = "",

    // Información adicional
    val observaciones: String = "",
    val favorito: Boolean = false,

    // Contactos de Android
    val contactoId: Long? = null,
    val contactoLookupKey: String? = null,
    val origen: String = OrigenCliente.MANUAL,

    // Estado
    val activo: Boolean = true,

    // Fechas
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaActualizacion: Long = System.currentTimeMillis()
)

// =====================================================
// ORIGEN DEL CLIENTE
// =====================================================

object OrigenCliente {

    const val MANUAL = "MANUAL"
    const val CONTACTOS = "CONTACTOS"
}
