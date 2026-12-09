
package com.example.kaiju

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kaiju.database.KaijuDatabase
import com.example.kaiju.model.Producto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventarioRoomTest {

    private lateinit var database: KaijuDatabase

    private fun productoPrueba() = Producto(
        codigo = "TEST-001",
        nombre = "Polera de prueba",
        descripcion = "Producto para pruebas Room",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 3
    )

    @Before
    fun configurarBaseDeDatos() {
        val contexto = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            contexto,
            KaijuDatabase::class.java
        ).build()
    }

    @After
    fun cerrarBaseDeDatos() {
        database.close()
    }

    @Test
    fun productoSeGuardaCorrectamente() = runBlocking {
        val producto = productoPrueba()

        database.productoDao().insertar(producto)

        val recuperado = database.productoDao()
            .buscarPorCodigo("TEST-001")

        assertNotNull(recuperado)
        assertEquals("Polera de prueba", recuperado?.nombre)
        assertEquals(10, recuperado?.stockActual)
    }

    @Test
    fun salidaNoPermiteStockNegativo() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        val filas = database.productoDao().modificarStock(
            codigo = "TEST-001",
            variacion = -15
        )

        val producto = database.productoDao()
            .buscarPorCodigo("TEST-001")

        assertEquals(0, filas)
        assertEquals(10, producto?.stockActual)
    }

    @Test
    fun productoApareceEnFlujoDeRoom() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        val productos = database.productoDao()
            .observarTodos()
            .first()

        assertEquals(1, productos.size)
        assertEquals("TEST-001", productos.first().codigo)
    }

    @Test
    fun productoPersisteAlCerrarYAbrirBaseDeDatos() = runBlocking {
        val contexto = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val nombreBase = "kaiju_prueba_persistencia.db"

        contexto.deleteDatabase(nombreBase)

        var baseDisco = Room.databaseBuilder(
            contexto,
            KaijuDatabase::class.java,
            nombreBase
        ).build()

        try {
            baseDisco.productoDao().insertar(productoPrueba())
            baseDisco.close()

            baseDisco = Room.databaseBuilder(
                contexto,
                KaijuDatabase::class.java,
                nombreBase
            ).build()

            val recuperado = baseDisco.productoDao()
                .buscarPorCodigo("TEST-001")

            assertNotNull(recuperado)
            assertEquals(10, recuperado?.stockActual)
        } finally {
            baseDisco.close()
            contexto.deleteDatabase(nombreBase)
        }
    }
}
