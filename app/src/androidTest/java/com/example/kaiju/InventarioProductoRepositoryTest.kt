
package com.example.kaiju

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kaiju.database.KaijuDatabase
import com.example.kaiju.model.Producto
import com.example.kaiju.repository.InventarioRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventarioProductoRepositoryTest {

    private lateinit var database: KaijuDatabase

    private fun productoPrueba() = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "Producto de prueba",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 3,
        fotoPath = "foto-original.jpg"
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
    fun crearProductoGuardaSusDatos() = runBlocking {
        InventarioRepository.guardarProductoEnBase(
            db = database,
            producto = productoPrueba()
        )

        val guardado = database.productoDao()
            .buscarPorCodigo("P001")

        assertNotNull(guardado)
        assertEquals("Polera Kaiju", guardado?.nombre)
        assertEquals(10000, guardado?.precio)
        assertEquals(10, guardado?.stockActual)
    }

    @Test
    fun codigoDuplicadoEsRechazado() = runBlocking {
        InventarioRepository.guardarProductoEnBase(
            database,
            productoPrueba()
        )

        try {
            InventarioRepository.guardarProductoEnBase(
                database,
                productoPrueba()
            )
            fail("Debe rechazar el código duplicado")
        } catch (e: IllegalArgumentException) {
            assertEquals("El código ya existe", e.message)
        }

        assertEquals(
            1,
            database.productoDao().contar()
        )
    }

    @Test
    fun editarProductoMantieneStockYFotografia() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        val editado = productoPrueba().copy(
            nombre = "Polera actualizada",
            precio = 15000,
            stockActual = 999,
            fotoPath = "otra-foto.jpg"
        )

        InventarioRepository.guardarProductoEnBase(
            db = database,
            producto = editado,
            codigoOriginal = "P001"
        )

        val resultado = database.productoDao()
            .buscarPorCodigo("P001")

        assertEquals("Polera actualizada", resultado?.nombre)
        assertEquals(15000, resultado?.precio)
        assertEquals(10, resultado?.stockActual)
        assertEquals("foto-original.jpg", resultado?.fotoPath)
    }

    @Test
    fun modificarCodigoDuranteEdicionEsRechazado() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        try {
            InventarioRepository.guardarProductoEnBase(
                db = database,
                producto = productoPrueba().copy(codigo = "P002"),
                codigoOriginal = "P001"
            )
            fail("No debe permitir cambiar el código")
        } catch (e: IllegalArgumentException) {
            assertEquals(
                "No se permite modificar el código del producto",
                e.message
            )
        }

        assertNull(
            database.productoDao().buscarPorCodigo("P002")
        )
    }

    @Test
    fun editarProductoInexistenteEsRechazado() = runBlocking {
        try {
            InventarioRepository.guardarProductoEnBase(
                db = database,
                producto = productoPrueba(),
                codigoOriginal = "P001"
            )
            fail("Debe rechazar un producto inexistente")
        } catch (e: IllegalArgumentException) {
            assertEquals("El producto no existe", e.message)
        }
    }

    @Test
    fun asignarFotografiaActualizaRuta() = runBlocking {
        database.productoDao().insertar(productoPrueba())

        InventarioRepository.asignarFotoEnBase(
            db = database,
            codigo = "P001",
            ruta = "nueva-fotografia.jpg"
        )

        val producto = database.productoDao()
            .buscarPorCodigo("P001")

        assertEquals(
            "nueva-fotografia.jpg",
            producto?.fotoPath
        )
    }

    @Test
    fun asignarFotoAProductoInexistenteFalla() = runBlocking {
        try {
            InventarioRepository.asignarFotoEnBase(
                db = database,
                codigo = "NO-EXISTE",
                ruta = "foto.jpg"
            )
            fail("Debe rechazar el producto inexistente")
        } catch (e: IllegalStateException) {
            assertEquals(
                "No se pudo guardar la fotografía",
                e.message
            )
        }
    }
}
