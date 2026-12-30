
package com.miemprendimiento.app.data.local

import android.content.Context

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// =====================================================
// DAO
// =====================================================

import com.miemprendimiento.app.data.dao.ProductoDao
import com.miemprendimiento.app.data.dao.MovimientoStockDao
import com.miemprendimiento.app.data.dao.VentaDao
import com.miemprendimiento.app.data.dao.DetalleVentaDao
import com.miemprendimiento.app.data.dao.ClienteDao

// =====================================================
// ENTIDADES
// =====================================================

import com.miemprendimiento.app.data.entities.Producto
import com.miemprendimiento.app.data.entities.MovimientoStock
import com.miemprendimiento.app.data.entities.Venta
import com.miemprendimiento.app.data.entities.DetalleVenta
import com.miemprendimiento.app.data.entities.Cliente

@Database(
    entities = [
        Producto::class,
        MovimientoStock::class,
        Venta::class,
        DetalleVenta::class,
        Cliente::class
    ],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    // =====================================================
    // DAO DISPONIBLES
    // =====================================================

    abstract fun productoDao(): ProductoDao

    abstract fun movimientoStockDao(): MovimientoStockDao

    abstract fun ventaDao(): VentaDao

    abstract fun detalleVentaDao(): DetalleVentaDao

    abstract fun clienteDao(): ClienteDao

    companion object {

        private const val DATABASE_NAME =
            "mi_emprendimiento.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // =================================================
        // MIGRACIÓN 1 -> 2
        // FOTOGRAFÍAS DE PRODUCTOS
        // =================================================

        private val MIGRATION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                        ALTER TABLE productos
                        ADD COLUMN imagenRuta TEXT DEFAULT NULL
                        """.trimIndent()
                    )
                }
            }

        // =================================================
        // MIGRACIÓN 2 -> 3
        // MOVIMIENTOS DE STOCK
        // =================================================

        private val MIGRATION_2_3 =
            object : Migration(2, 3) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS movimientos_stock (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            productoId INTEGER NOT NULL,
                            productoNombre TEXT NOT NULL,
                            tipo TEXT NOT NULL,
                            cantidad INTEGER NOT NULL,
                            stockAnterior INTEGER NOT NULL,
                            stockPosterior INTEGER NOT NULL,
                            motivo TEXT NOT NULL,
                            observaciones TEXT NOT NULL,
                            fecha INTEGER NOT NULL,

                            FOREIGN KEY(productoId)
                            REFERENCES productos(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT
                        )
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_movimientos_stock_productoId
                        ON movimientos_stock(productoId)
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_movimientos_stock_fecha
                        ON movimientos_stock(fecha)
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_movimientos_stock_tipo
                        ON movimientos_stock(tipo)
                        """.trimIndent()
                    )

                    // Registrar existencias iniciales.

                    db.execSQL(
                        """
                        INSERT INTO movimientos_stock (
                            productoId,
                            productoNombre,
                            tipo,
                            cantidad,
                            stockAnterior,
                            stockPosterior,
                            motivo,
                            observaciones,
                            fecha
                        )
                        SELECT
                            id,
                            nombre,
                            'INICIAL',
                            stock,
                            0,
                            stock,
                            'Saldo inicial de inventario',
                            'Existencias al incorporar el historial de stock',
                            ?
                        FROM productos
                        WHERE activo = 1
                        AND stock > 0
                        """.trimIndent(),

                        arrayOf<Any>(
                            System.currentTimeMillis()
                        )
                    )
                }
            }

        // =================================================
        // MIGRACIÓN 3 -> 4
        // VENTAS Y DETALLES
        // =================================================

        private val MIGRATION_3_4 =
            object : Migration(3, 4) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    // =====================================
                    // TABLA VENTAS
                    // =====================================

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS ventas (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            clienteId INTEGER,
                            clienteNombre TEXT NOT NULL,
                            subtotal INTEGER NOT NULL,
                            descuento INTEGER NOT NULL,
                            total INTEGER NOT NULL,
                            costoTotal INTEGER NOT NULL,
                            ganancia INTEGER NOT NULL,
                            totalProductos INTEGER NOT NULL,
                            totalUnidades INTEGER NOT NULL,
                            medioPago TEXT NOT NULL,
                            montoRecibido INTEGER NOT NULL,
                            vuelto INTEGER NOT NULL,
                            estado TEXT NOT NULL,
                            observaciones TEXT NOT NULL,
                            fecha INTEGER NOT NULL,
                            fechaAnulacion INTEGER,
                            motivoAnulacion TEXT
                        )
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_ventas_fecha
                        ON ventas(fecha)
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_ventas_estado
                        ON ventas(estado)
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_ventas_medioPago
                        ON ventas(medioPago)
                        """.trimIndent()
                    )

                    // =====================================
                    // TABLA DETALLES DE VENTA
                    // =====================================

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS detalles_venta (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            ventaId INTEGER NOT NULL,
                            productoId INTEGER NOT NULL,
                            productoNombre TEXT NOT NULL,
                            productoCodigo TEXT NOT NULL,
                            productoCategoria TEXT NOT NULL,
                            productoAroma TEXT NOT NULL,
                            productoPresentacion TEXT NOT NULL,
                            cantidad INTEGER NOT NULL,
                            costoUnitario INTEGER NOT NULL,
                            precioUnitario INTEGER NOT NULL,
                            subtotal INTEGER NOT NULL,
                            costoTotal INTEGER NOT NULL,
                            ganancia INTEGER NOT NULL,

                            FOREIGN KEY(ventaId)
                            REFERENCES ventas(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT,

                            FOREIGN KEY(productoId)
                            REFERENCES productos(id)
                            ON UPDATE NO ACTION
                            ON DELETE RESTRICT
                        )
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_detalles_venta_ventaId
                        ON detalles_venta(ventaId)
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_detalles_venta_productoId
                        ON detalles_venta(productoId)
                        """.trimIndent()
                    )
                }
            }

        // =================================================
        // MIGRACIÓN 4 -> 5
        // CLIENTES Y CONTACTOS
        // =================================================

        private val MIGRATION_4_5 =
            object : Migration(4, 5) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    // =====================================
                    // CREAR TABLA CLIENTES
                    // =====================================

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS clientes (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,

                            nombre TEXT NOT NULL,
                            apellido TEXT NOT NULL,
                            telefono TEXT NOT NULL,
                            telefonoSecundario TEXT NOT NULL,
                            telefonoNormalizado TEXT NOT NULL,
                            email TEXT NOT NULL,

                            direccion TEXT NOT NULL,
                            localidad TEXT NOT NULL,
                            provincia TEXT NOT NULL,
                            codigoPostal TEXT NOT NULL,

                            observaciones TEXT NOT NULL,
                            favorito INTEGER NOT NULL,

                            contactoId INTEGER,
                            contactoLookupKey TEXT,
                            origen TEXT NOT NULL,

                            activo INTEGER NOT NULL,

                            fechaCreacion INTEGER NOT NULL,
                            fechaActualizacion INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )

                    // =====================================
                    // ÍNDICE DE NOMBRE
                    // =====================================

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_clientes_nombre
                        ON clientes(nombre)
                        """.trimIndent()
                    )

                    // =====================================
                    // ÍNDICE DE TELÉFONO
                    // =====================================

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_clientes_telefonoNormalizado
                        ON clientes(telefonoNormalizado)
                        """.trimIndent()
                    )

                    // =====================================
                    // ÍNDICE DE CONTACTOS ANDROID
                    // =====================================

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_clientes_contactoLookupKey
                        ON clientes(contactoLookupKey)
                        """.trimIndent()
                    )

                    // =====================================
                    // ÍNDICE DE CLIENTES ACTIVOS
                    // =====================================

                    db.execSQL(
                        """
                        CREATE INDEX IF NOT EXISTS
                        index_clientes_activo
                        ON clientes(activo)
                        """.trimIndent()
                    )
                }
            }

        // =================================================
        // INSTANCIA ÚNICA DE LA BASE DE DATOS
        // =================================================

        fun obtenerInstancia(
            context: Context
        ): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(

                    context.applicationContext,

                    AppDatabase::class.java,

                    DATABASE_NAME

                ).addMigrations(

                    MIGRATION_1_2,

                    MIGRATION_2_3,

                    MIGRATION_3_4,

                    MIGRATION_4_5

                ).build().also {

                    INSTANCE = it
                }
            }
        }
    }
}
