
package com.example.kaiju

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kaiju.database.KaijuDatabase
import com.example.kaiju.model.Producto
import com.example.kaiju.model.Rol
import com.example.kaiju.model.TipoMovimiento
import com.example.kaiju.model.Usuario
import com.example.kaiju.repository.InventarioRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventarioRepositoryPublicoTest {

    private lateinit var db: KaijuDatabase

    private fun producto() = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "Prueba",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 3
    )

    private val vendedor = Usuario(
        id = "1",
        nombre = "Vendedor Prueba",
        rol = Rol.VENDEDOR
    )

    @Before
    fun preparar() {
        val contexto = InstrumentationRegistry
            .getInstrumentation().targetContext

        db = Room.inMemoryDatabaseBuilder(
            contexto,
            KaijuDatabase::class.java
        ).build()
    }

    @After
    fun cerrar() {
        db.close()
    }

    @Test
    fun guardarProductoPublicoInsertaEnRoom() = runBlocking {
        InventarioRepository.guardarProducto(
            producto = producto(),
            db = db
        )

        val guardado = db.productoDao()
            .buscarPorCodigo("P001")

        assertEquals("Polera Kaiju", guardado?.nombre)
    }

    @Test
    fun buscarProductoPublicoEncuentraProducto() = runBlocking {
        db.productoDao().insertar(producto())

        val resultado = InventarioRepository.buscarProducto(
            codigo = "P001",
            db = db
        )

        assertNotNull(resultado)
        assertEquals(10000, resultado?.precio)
    }

    @Test
    fun codigoExisteDetectaDuplicados() = runBlocking {
        assertFalse(
            InventarioRepository.codigoExiste("P001", db)
        )

        db.productoDao().insertar(producto())

        assertTrue(
            InventarioRepository.codigoExiste("P001", db)
        )
    }

    @Test
    fun observadoresDevuelvenProductos() = runBlocking {
        db.productoDao().insertar(producto())

        val lista = InventarioRepository
            .observarProductos(db)
            .first()

        val detalle = InventarioRepository
            .observarProducto("P001", db)
            .first()

        assertEquals(1, lista.size)
        assertEquals("P001", detalle?.codigo)
    }

    @Test
    fun registrarMovimientoPublicoActualizaStockEHistorial() = runBlocking {
        db.productoDao().insertar(producto())

        InventarioRepository.registrarMovimiento(
            codigoProducto = "P001",
            tipo = TipoMovimiento.SALIDA_VENTA,
            cantidad = 3,
            motivo = "Venta de prueba",
            usuario = vendedor,
            db = db
        )

        val actualizado = InventarioRepository
            .buscarProducto("P001", db)

        val historial = InventarioRepository
            .observarHistorial("P001", db)
            .first()

        assertEquals(7, actualizado?.stockActual)
        assertEquals(1, historial.size)
        assertEquals(3, historial.first().cantidad)
    }

    @Test
    fun asignarFotoPublicoActualizaRuta() = runBlocking {
        db.productoDao().insertar(producto())

        InventarioRepository.asignarFoto(
            codigo = "P001",
            ruta = "imagenes/polera.jpg",
            db = db
        )

        val actualizado = InventarioRepository
            .buscarProducto("P001", db)

        assertEquals(
            "imagenes/polera.jpg",
            actualizado?.fotoPath
        )
    }
}
