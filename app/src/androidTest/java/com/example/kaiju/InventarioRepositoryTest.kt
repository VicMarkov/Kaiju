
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventarioRepositoryTest {

    private lateinit var database: KaijuDatabase

    private val vendedor = Usuario(
        id = "1",
        nombre = "Vendedor Prueba",
        rol = Rol.VENDEDOR
    )

    private val administrador = Usuario(
        id = "2",
        nombre = "Administrador Prueba",
        rol = Rol.ADMINISTRADOR
    )

    private fun producto() = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "Prueba de inventario",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 3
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
    fun ventaActualizaStockYRegistraMovimiento() = runBlocking {
        database.productoDao().insertar(producto())

        InventarioRepository.registrarMovimientoEnBase(
            db = database,
            codigoProducto = "P001",
            tipo = TipoMovimiento.SALIDA_VENTA,
            cantidad = 4,
            motivo = "Venta",
            usuario = vendedor
        )

        val actualizado = database.productoDao()
            .buscarPorCodigo("P001")

        val historial = database.movimientoDao()
            .observarHistorial("P001")
            .first()

        assertEquals(6, actualizado?.stockActual)
        assertEquals(1, historial.size)
        assertEquals(4, historial.first().cantidad)
        assertEquals("Vendedor Prueba", historial.first().usuario)
        assertEquals(
            TipoMovimiento.SALIDA_VENTA,
            historial.first().tipo
        )
    }

    @Test
    fun stockInsuficienteNoModificaInventario() = runBlocking {
        database.productoDao().insertar(producto())

        var rechazado = false

        try {
            InventarioRepository.registrarMovimientoEnBase(
                db = database,
                codigoProducto = "P001",
                tipo = TipoMovimiento.SALIDA_VENTA,
                cantidad = 15,
                motivo = "Venta",
                usuario = vendedor
            )
        } catch (e: IllegalArgumentException) {
            rechazado = true
        }

        val actualizado = database.productoDao()
            .buscarPorCodigo("P001")

        val historial = database.movimientoDao()
            .observarHistorial("P001")
            .first()

        assertTrue(rechazado)
        assertEquals(10, actualizado?.stockActual)
        assertTrue(historial.isEmpty())
    }

    @Test
    fun usuarioSinPermisosNoPuedeRegistrarVenta() = runBlocking {
        database.productoDao().insertar(producto())

        var rechazado = false

        try {
            InventarioRepository.registrarMovimientoEnBase(
                db = database,
                codigoProducto = "P001",
                tipo = TipoMovimiento.SALIDA_VENTA,
                cantidad = 2,
                motivo = "Venta",
                usuario = administrador
            )
        } catch (e: IllegalArgumentException) {
            assertEquals(
                "Tu perfil no permite registrar este movimiento",
                e.message
            )
            rechazado = true
        }

        val actualizado = database.productoDao()
            .buscarPorCodigo("P001")

        val historial = database.movimientoDao()
            .observarHistorial("P001")
            .first()

        assertTrue(rechazado)
        assertEquals(10, actualizado?.stockActual)
        assertTrue(historial.isEmpty())
    }

    @Test
    fun entradaAumentaStockYGeneraHistorial() = runBlocking {
        database.productoDao().insertar(producto())

        InventarioRepository.registrarMovimientoEnBase(
            db = database,
            codigoProducto = "P001",
            tipo = TipoMovimiento.ENTRADA,
            cantidad = 5,
            motivo = "Reposición",
            usuario = administrador
        )

        val actualizado = database.productoDao()
            .buscarPorCodigo("P001")

        val historial = database.movimientoDao()
            .observarHistorial("P001")
            .first()

        assertEquals(15, actualizado?.stockActual)
        assertEquals(1, historial.size)
        assertEquals("Reposición", historial.first().motivo)
    }
}
