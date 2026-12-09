
package com.example.kaiju

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kaiju.database.KaijuDatabase
import com.example.kaiju.model.Movimiento
import com.example.kaiju.model.Producto
import com.example.kaiju.model.TipoMovimiento
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MovimientoRoomTest {

    private lateinit var database: KaijuDatabase

    private fun productoPrueba() = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "Producto de prueba",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 3
    )

    private fun movimientoPrueba() = Movimiento(
        id = "MOV001",
        codigoProducto = "P001",
        tipo = TipoMovimiento.SALIDA_VENTA,
        cantidad = 4,
        motivo = "Venta de prueba",
        fecha = "08/12/2026 18:00",
        usuario = "Administrador"
    )

    @Before
    fun configurar() {
        val contexto = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            contexto,
            KaijuDatabase::class.java
        ).build()
    }

    @After
    fun cerrar() {
        database.close()
    }

    @Test
    fun movimientoActualizaStockYGuardaHistorial() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        database.withTransaction {
            val filas = database.productoDao().modificarStock(
                codigo = "P001",
                variacion = -4
            )

            require(filas == 1)

            database.movimientoDao().insertar(
                movimientoPrueba()
            )
        }

        val producto = database.productoDao()
            .buscarPorCodigo("P001")

        val historial = database.movimientoDao()
            .observarHistorial("P001")
            .first()

        assertEquals(6, producto?.stockActual)
        assertEquals(1, historial.size)
        assertEquals(
            TipoMovimiento.SALIDA_VENTA,
            historial.first().tipo
        )
        assertEquals(4, historial.first().cantidad)
    }

    @Test
    fun stockInsuficienteNoRegistraMovimiento() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        var rechazado = false

        try {
            database.withTransaction {
                val filas = database.productoDao().modificarStock(
                    codigo = "P001",
                    variacion = -15
                )

                require(filas == 1) {
                    "Stock insuficiente"
                }

                database.movimientoDao().insertar(
                    movimientoPrueba()
                )
            }
        } catch (e: IllegalArgumentException) {
            rechazado = true
        }

        val producto = database.productoDao()
            .buscarPorCodigo("P001")

        val historial = database.movimientoDao()
            .observarHistorial("P001")
            .first()

        assertTrue(rechazado)
        assertEquals(10, producto?.stockActual)
        assertTrue(historial.isEmpty())
    }

    @Test
    fun errorEnTransaccionRevierteCambioDeStock() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        var falloDetectado = false

        try {
            database.withTransaction {
                database.productoDao().modificarStock(
                    codigo = "P001",
                    variacion = -4
                )

                throw IllegalStateException(
                    "Error simulado durante el registro"
                )
            }
        } catch (e: IllegalStateException) {
            falloDetectado = true
        }

        val producto = database.productoDao()
            .buscarPorCodigo("P001")

        val historial = database.movimientoDao()
            .observarHistorial("P001")
            .first()

        assertTrue(falloDetectado)
        assertEquals(10, producto?.stockActual)
        assertTrue(historial.isEmpty())
    }
}
