
package com.miemprendimiento.app.utils

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils

import androidx.core.content.ContextCompat

import com.miemprendimiento.app.data.entities.Cliente
import com.miemprendimiento.app.data.entities.OrigenCliente

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

import java.text.Normalizer
import java.util.Locale

// =====================================================
// MODELO DE CONTACTO ANDROID
// =====================================================

data class ContactoAndroid(

    val id: Long,

    val lookupKey: String,

    val nombre: String,

    val telefonos: List<String> = emptyList(),

    val emails: List<String> = emptyList()

) {

    val telefonoPrincipal: String
        get() = telefonos.firstOrNull().orEmpty()

    val telefonoSecundario: String
        get() = telefonos.getOrNull(1).orEmpty()

    val emailPrincipal: String
        get() = emails.firstOrNull().orEmpty()
}

// =====================================================
// ADMINISTRADOR DE CONTACTOS
// =====================================================

object ContactosManager {

    const val PERMISO_CONTACTOS =
        Manifest.permission.READ_CONTACTS

    // =================================================
    // VERIFICAR PERMISO
    // =================================================

    fun tienePermiso(context: Context): Boolean {

        return ContextCompat.checkSelfPermission(

            context,

            PERMISO_CONTACTOS

        ) == PackageManager.PERMISSION_GRANTED
    }

    // =================================================
    // OBTENER CONTACTOS DEL DISPOSITIVO
    // =================================================

    suspend fun obtenerContactos(
        context: Context
    ): List<ContactoAndroid> = withContext(Dispatchers.IO) {

        if (!tienePermiso(context)) {

            throw SecurityException(
                "No se concedió el permiso de contactos."
            )
        }

        val resolver = context.contentResolver

        val contactos =
            linkedMapOf<Long, ContactoAndroid>()

        val telefonos =
            mutableMapOf<Long, MutableList<String>>()

        val emails =
            mutableMapOf<Long, MutableList<String>>()

        // =============================================
        // LEER NOMBRES
        // =============================================

        val columnasContactos = arrayOf(

            ContactsContract.Contacts._ID,

            ContactsContract.Contacts.LOOKUP_KEY,

            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
        )

        resolver.query(

            ContactsContract.Contacts.CONTENT_URI,

            columnasContactos,

            null,

            null,

            "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC"

        )?.use { cursor ->

            val columnaId = cursor.getColumnIndexOrThrow(
                ContactsContract.Contacts._ID
            )

            val columnaLookup = cursor.getColumnIndexOrThrow(
                ContactsContract.Contacts.LOOKUP_KEY
            )

            val columnaNombre = cursor.getColumnIndexOrThrow(
                ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
            )

            while (cursor.moveToNext()) {

                currentCoroutineContext().ensureActive()

                val id = cursor.getLong(columnaId)

                val lookupKey = cursor
                    .getString(columnaLookup)
                    .orEmpty()

                val nombre = cursor
                    .getString(columnaNombre)
                    .orEmpty()
                    .trim()

                contactos[id] = ContactoAndroid(

                    id = id,

                    lookupKey = lookupKey,

                    nombre = nombre
                )
            }
        }

        // =============================================
        // LEER TELÉFONOS
        // =============================================

        val columnasTelefonos = arrayOf(

            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,

            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        resolver.query(

            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,

            columnasTelefonos,

            null,

            null,

            "${ContactsContract.CommonDataKinds.Phone.IS_SUPER_PRIMARY} DESC, " +
                    "${ContactsContract.CommonDataKinds.Phone.IS_PRIMARY} DESC"

        )?.use { cursor ->

            val columnaId = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID
            )

            val columnaNumero = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )

            while (cursor.moveToNext()) {

                currentCoroutineContext().ensureActive()

                val contactoId = cursor.getLong(columnaId)

                val numero = cursor
                    .getString(columnaNumero)
                    .orEmpty()
                    .trim()

                if (
                    numero.isNotBlank() &&
                    contactos.containsKey(contactoId)
                ) {

                    telefonos
                        .getOrPut(contactoId) {
                            mutableListOf()
                        }
                        .add(numero)
                }
            }
        }

        // =============================================
        // LEER CORREOS ELECTRÓNICOS
        // =============================================

        val columnasEmails = arrayOf(

            ContactsContract.CommonDataKinds.Email.CONTACT_ID,

            ContactsContract.CommonDataKinds.Email.ADDRESS
        )

        resolver.query(

            ContactsContract.CommonDataKinds.Email.CONTENT_URI,

            columnasEmails,

            null,

            null,

            "${ContactsContract.CommonDataKinds.Email.IS_SUPER_PRIMARY} DESC, " +
                    "${ContactsContract.CommonDataKinds.Email.IS_PRIMARY} DESC"

        )?.use { cursor ->

            val columnaId = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Email.CONTACT_ID
            )

            val columnaEmail = cursor.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Email.ADDRESS
            )

            while (cursor.moveToNext()) {

                currentCoroutineContext().ensureActive()

                val contactoId = cursor.getLong(columnaId)

                val email = cursor
                    .getString(columnaEmail)
                    .orEmpty()
                    .trim()

                if (
                    email.isNotBlank() &&
                    contactos.containsKey(contactoId)
                ) {

                    emails
                        .getOrPut(contactoId) {
                            mutableListOf()
                        }
                        .add(email)
                }
            }
        }

        // =============================================
        // COMBINAR INFORMACIÓN
        // =============================================

        contactos.values.mapNotNull { contacto ->

            val numeros = telefonos[contacto.id]
                .orEmpty()
                .distinctBy {

                    normalizarTelefono(it)
                        .ifBlank { it }
                }

            val correos = emails[contacto.id]
                .orEmpty()
                .distinctBy {

                    it.lowercase(Locale.ROOT)
                }

            val nombreFinal = contacto.nombre.ifBlank {

                numeros.firstOrNull()
                    ?: correos.firstOrNull()
                    ?: ""
            }

            if (nombreFinal.isBlank()) {

                null

            } else {

                contacto.copy(

                    nombre = nombreFinal,

                    telefonos = numeros,

                    emails = correos
                )
            }

        }.sortedBy {

            normalizarTexto(it.nombre)
        }
    }

    // =================================================
    // NORMALIZAR TELÉFONO
    // =================================================

    fun normalizarTelefono(
        telefono: String,
        pais: String = "AR"
    ): String {

        if (telefono.isBlank()) return ""

        val numero = telefono.trim()

        // Convertir prefijo internacional 00 a +.

        val preparado = if (numero.startsWith("00")) {

            "+" + numero.drop(2)

        } else {

            numero
        }

        // Android intenta convertir el número a E.164.

        val internacional = PhoneNumberUtils
            .formatNumberToE164(
                preparado,
                pais.uppercase(Locale.ROOT)
            )

        if (!internacional.isNullOrBlank()) {

            return internacional.filter {
                it in '0'..'9'
            }
        }

        // Si no puede interpretarlo, conservar sus dígitos.

        return PhoneNumberUtils
            .normalizeNumber(preparado)
            .filter { it in '0'..'9' }
    }

    // =================================================
    // NORMALIZAR TEXTO
    // =================================================

    fun normalizarTexto(texto: String): String {

        return Normalizer.normalize(

            texto,

            Normalizer.Form.NFD

        ).replace(

            Regex("\\p{M}+"),

            ""

        ).lowercase(

            Locale.ROOT

        ).trim()
    }

    // =================================================
    // BUSCAR CONTACTOS
    // =================================================

    fun buscarContactos(

        contactos: List<ContactoAndroid>,

        busqueda: String

    ): List<ContactoAndroid> {

        if (busqueda.isBlank()) return contactos

        val texto = normalizarTexto(busqueda)

        val numero = busqueda.filter {
            it in '0'..'9'
        }

        return contactos.filter { contacto ->

            val coincideNombre = normalizarTexto(
                contacto.nombre
            ).contains(texto)

            val coincideTelefono =
                numero.isNotBlank() &&
                        contacto.telefonos.any {

                            normalizarTelefono(it)
                                .contains(numero) ||

                                    it.filter { caracter ->
                                        caracter in '0'..'9'
                                    }.contains(numero)
                        }

            val coincideEmail = contacto.emails.any {

                normalizarTexto(it).contains(texto)
            }

            coincideNombre ||
                    coincideTelefono ||
                    coincideEmail
        }
    }

    // =================================================
    // CONVERTIR CONTACTO A CLIENTE
    // =================================================

    fun convertirACliente(
        contacto: ContactoAndroid
    ): Cliente {

        val fecha = System.currentTimeMillis()

        return Cliente(

            nombre = contacto.nombre.trim(),

            apellido = "",

            telefono = contacto.telefonoPrincipal,

            telefonoSecundario =
                contacto.telefonoSecundario,

            telefonoNormalizado = normalizarTelefono(
                contacto.telefonoPrincipal
            ),

            email = contacto.emailPrincipal,

            contactoId = contacto.id,

            contactoLookupKey = contacto.lookupKey
                .takeIf { it.isNotBlank() },

            origen = OrigenCliente.CONTACTOS,

            activo = true,

            fechaCreacion = fecha,

            fechaActualizacion = fecha
        )
    }

    // =================================================
    // ABRIR MARCADOR TELEFÓNICO
    // =================================================

    fun llamar(
        context: Context,
        telefono: String
    ): Boolean {

        if (telefono.isBlank()) return false

        return try {

            val intent = Intent(

                Intent.ACTION_DIAL,

                Uri.fromParts(
                    "tel",
                    telefono,
                    null
                )
            ).apply {

                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)

            true

        } catch (e: Exception) {

            false
        }
    }

    // =================================================
    // ABRIR WHATSAPP
    // =================================================

    fun abrirWhatsApp(

        context: Context,

        telefono: String,

        mensaje: String = "",

        pais: String = "AR"

    ): Boolean {

        val preparado = telefono.trim().let {

            if (it.startsWith("00")) {

                "+" + it.drop(2)

            } else {

                it
            }
        }

        val internacional = PhoneNumberUtils
            .formatNumberToE164(
                preparado,
                pais.uppercase(Locale.ROOT)
            ) ?: return false

        val numero = internacional.filter {
            it in '0'..'9'
        }

        if (numero.isBlank()) return false

        return try {

            val uri = Uri.Builder()

                .scheme("https")

                .authority("wa.me")

                .appendPath(numero)

                .apply {

                    if (mensaje.isNotBlank()) {

                        appendQueryParameter(
                            "text",
                            mensaje
                        )
                    }
                }

                .build()

            val intent = Intent(

                Intent.ACTION_VIEW,

                uri

            ).apply {

                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)

            true

        } catch (e: Exception) {

            false
        }
    }

    // =================================================
    // ABRIR CONTACTO ORIGINAL
    // =================================================

    fun abrirContactoOriginal(

        context: Context,

        contactoId: Long,

        lookupKey: String

    ): Boolean {

        if (
            contactoId <= 0 ||
            lookupKey.isBlank()
        ) return false

        return try {

            val uri = ContactsContract.Contacts
                .getLookupUri(
                    contactoId,
                    lookupKey
                )

            val intent = Intent(

                Intent.ACTION_VIEW,

                uri

            ).apply {

                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)

            true

        } catch (e: Exception) {

            false
        }
    }
}
