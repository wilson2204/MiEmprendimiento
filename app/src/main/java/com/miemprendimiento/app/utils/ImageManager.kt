
package com.miemprendimiento.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

object ImageManager {

    private const val CARPETA = "productos"
    private const val TAMANO_MAXIMO = 1200
    private const val CALIDAD = 85

    // =====================================================
    // OBTENER CARPETA DE IMÁGENES
    // =====================================================

    private fun obtenerCarpeta(context: Context): File {

        val carpeta = File(context.filesDir, CARPETA)

        if (!carpeta.exists() && !carpeta.mkdirs()) {
            throw IOException(
                "No se pudo crear la carpeta de imágenes"
            )
        }

        return carpeta
    }

    // =====================================================
    // GUARDAR IMAGEN DESDE GALERÍA
    // =====================================================

    suspend fun guardarDesdeUri(
        context: Context,
        uri: Uri
    ): String = withContext(Dispatchers.IO) {

        val bitmap = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        ) {

            val source = ImageDecoder.createSource(
                context.contentResolver,
                uri
            )

            ImageDecoder.decodeBitmap(source) {
                    decoder, info, _ ->

                decoder.allocator =
                    ImageDecoder.ALLOCATOR_SOFTWARE

                val ancho = info.size.width
                val alto = info.size.height

                val escala = minOf(
                    1f,
                    TAMANO_MAXIMO.toFloat() /
                            maxOf(ancho, alto)
                )

                decoder.setTargetSize(
                    (ancho * escala).toInt().coerceAtLeast(1),
                    (alto * escala).toInt().coerceAtLeast(1)
                )
            }

        } else {

            val opciones = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            context.contentResolver
                .openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(
                        it,
                        null,
                        opciones
                    )
                }

            if (
                opciones.outWidth <= 0 ||
                opciones.outHeight <= 0
            ) {
                throw IOException("Imagen no válida")
            }

            var muestra = 1

            while (
                maxOf(
                    opciones.outWidth,
                    opciones.outHeight
                ) / muestra > TAMANO_MAXIMO * 2
            ) {
                muestra *= 2
            }

            opciones.inJustDecodeBounds = false
            opciones.inSampleSize = muestra

            context.contentResolver
                .openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(
                        it,
                        null,
                        opciones
                    )
                } ?: throw IOException(
                "No se pudo abrir la imagen"
            )
        }

        try {

            guardarBitmapInterno(context, bitmap)

        } finally {

            bitmap.recycle()
        }
    }

    // =====================================================
    // GUARDAR IMAGEN DESDE CÁMARA
    // =====================================================

    suspend fun guardarDesdeBitmap(
        context: Context,
        bitmap: Bitmap
    ): String = withContext(Dispatchers.IO) {

        guardarBitmapInterno(context, bitmap)
    }

    // =====================================================
    // COMPRIMIR Y GUARDAR
    // =====================================================

    private fun guardarBitmapInterno(
        context: Context,
        bitmap: Bitmap
    ): String {

        val imagen = redimensionar(bitmap)

        val nombre = "producto_${UUID.randomUUID()}.jpg"

        val archivo = File(
            obtenerCarpeta(context),
            nombre
        )

        try {

            archivo.outputStream().use { salida ->

                val guardado = imagen.compress(
                    Bitmap.CompressFormat.JPEG,
                    CALIDAD,
                    salida
                )

                if (!guardado) {
                    throw IOException(
                        "No se pudo guardar la imagen"
                    )
                }
            }

            return "$CARPETA/$nombre"

        } catch (e: Exception) {

            archivo.delete()
            throw e

        } finally {

            if (imagen !== bitmap) {
                imagen.recycle()
            }
        }
    }

    // =====================================================
    // REDIMENSIONAR IMAGEN
    // =====================================================

    private fun redimensionar(bitmap: Bitmap): Bitmap {

        val ancho = bitmap.width
        val alto = bitmap.height

        if (
            ancho <= TAMANO_MAXIMO &&
            alto <= TAMANO_MAXIMO
        ) {
            return bitmap
        }

        val escala = TAMANO_MAXIMO.toFloat() /
                maxOf(ancho, alto)

        return Bitmap.createScaledBitmap(
            bitmap,
            (ancho * escala).toInt().coerceAtLeast(1),
            (alto * escala).toInt().coerceAtLeast(1),
            true
        )
    }

    // =====================================================
    // OBTENER ARCHIVO
    // =====================================================

    fun obtenerArchivo(
        context: Context,
        ruta: String?
    ): File? {

        if (ruta.isNullOrBlank()) return null

        val carpeta = File(
            context.filesDir,
            CARPETA
        ).canonicalFile

        val archivo = File(
            context.filesDir,
            ruta
        ).canonicalFile

        return if (
            archivo.parentFile == carpeta &&
            archivo.isFile
        ) {
            archivo
        } else {
            null
        }
    }

    // =====================================================
    // CARGAR IMAGEN
    // =====================================================

    suspend fun cargarBitmap(
        context: Context,
        ruta: String?
    ): Bitmap? = withContext(Dispatchers.IO) {

        val archivo = obtenerArchivo(
            context,
            ruta
        ) ?: return@withContext null

        BitmapFactory.decodeFile(
            archivo.absolutePath
        )
    }

    // =====================================================
    // ELIMINAR IMAGEN
    // =====================================================

    suspend fun eliminarImagen(
        context: Context,
        ruta: String?
    ): Boolean = withContext(Dispatchers.IO) {

        obtenerArchivo(context, ruta)?.delete() ?: false
    }
}
