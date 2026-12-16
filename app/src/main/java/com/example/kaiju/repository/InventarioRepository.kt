
package com.example.kaiju.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.kaiju.database.KaijuDatabase
import com.example.kaiju.model.Movimiento
import com.example.kaiju.model.Producto
import com.example.kaiju.model.ReglasMovimiento
import com.example.kaiju.model.TipoMovimiento
import com.example.kaiju.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object InventarioRepository {

    private var base: KaijuDatabase? = null

    private val usuarios = mutableListOf<Usuario>()

    fun inicializar(contextoAplicacion: Context) {
        val contextoLimpio = contextoAplicacion.applicationContext

        runBlocking(Dispatchers.IO) {
            val db = KaijuDatabase.obtener(contextoLimpio)
            base = db

            if (db.productoDao().contar() == 0) {
                db.usuarioDao().insertarTodos(DatosDePrueba.usuarios)
                db.productoDao().insertarTodos(DatosDePrueba.productos)
                db.movimientoDao().insertarTodos(DatosDePrueba.movimientos)
            }

            usuarios.clear()
            usuarios.addAll(db.usuarioDao().todos())
        }
    }


    fun observarProducto(
        codigo: String,
        db: KaijuDatabase = checkNotNull(base) {
            "La base de datos no está inicializada"
        }
    ): Flow<Producto?> =
        db.productoDao().observarPorCodigo(codigo)

    fun observarHistorial(
        codigo: String,
        db: KaijuDatabase = checkNotNull(base) {
            "La base de datos no está inicializada"
        }
    ): Flow<List<Movimiento>> =
        db.movimientoDao().observarHistorial(codigo)

    fun observarProductos(
        db: KaijuDatabase = checkNotNull(base) {
            "InventarioRepository debe inicializarse antes de observar productos"
        }
    ): Flow<List<Producto>> =
        db.productoDao().observarTodos()

    suspend fun buscarProducto(
        codigo: String,
        db: KaijuDatabase = checkNotNull(base) {
            "La base de datos no está inicializada"
        }
    ): Producto? =
        db.productoDao().buscarPorCodigo(codigo)

    suspend fun codigoExiste(
        codigo: String,
        db: KaijuDatabase = checkNotNull(base) {
            "La base de datos no está inicializada"
        }
    ): Boolean =
        db.productoDao().contarPorCodigo(codigo) > 0


    fun usuarios(): List<Usuario> = usuarios.toList()

    fun usuario(id: String): Usuario? =
        usuarios.find { it.id == id }


    suspend fun guardarProducto(
        producto: Producto,
        codigoOriginal: String? = null,
        db: KaijuDatabase = checkNotNull(base) {
            "La base de datos no está inicializada"
        }
    ) {
        guardarProductoEnBase(
            db = db,
            producto = producto,
            codigoOriginal = codigoOriginal
        )
    }

    internal suspend fun guardarProductoEnBase(
        db: KaijuDatabase,
        producto: Producto,
        codigoOriginal: String? = null


    ) {
        require(producto.precio > 0) {
            "El precio debe ser mayor que cero"
        }

        require(producto.stockMinimo > 0) {
            "El stock mínimo debe ser mayor que cero"
        }

        val dao = db.productoDao()

        if (codigoOriginal == null) {
            require(dao.contarPorCodigo(producto.codigo) == 0) {
                "El código ya existe"
            }

            dao.insertar(producto)
        } else {
            require(producto.codigo == codigoOriginal) {
                "No se permite modificar el código del producto"
            }

            val anterior = dao.buscarPorCodigo(codigoOriginal)
                ?: throw IllegalArgumentException(
                    "El producto no existe"
                )

            val actualizado = producto.copy(
                stockActual = anterior.stockActual,
                fotoPath = anterior.fotoPath
            )

            val filas = dao.actualizar(actualizado)

            check(filas == 1) {
                "No se pudo actualizar el producto"
            }
        }
    }


    suspend fun registrarMovimiento(
        codigoProducto: String,
        tipo: TipoMovimiento,
        cantidad: Int,
        motivo: String,
        usuario: Usuario,
        db: KaijuDatabase = checkNotNull(base) {
            "La base de datos no está inicializada"
        }
    ) {
        registrarMovimientoEnBase(
            db = db,
            codigoProducto = codigoProducto,
            tipo = tipo,
            cantidad = cantidad,
            motivo = motivo,
            usuario = usuario
        )
    }

    internal suspend fun registrarMovimientoEnBase(
        db: KaijuDatabase,
        codigoProducto: String,
        tipo: TipoMovimiento,
        cantidad: Int,
        motivo: String,
        usuario: Usuario
    ) {
        val error = ReglasMovimiento.validar(
            tipo = tipo,
            cantidad = cantidad,
            motivo = motivo,
            rol = usuario.rol
        )

        require(error == null) {
            error ?: "Movimiento inválido"
        }

        val variacion = ReglasMovimiento.calcularVariacion(
            tipo = tipo,
            cantidad = cantidad
        )

        val fecha = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        val movimiento = Movimiento(
            id = UUID.randomUUID().toString(),
            codigoProducto = codigoProducto,
            tipo = tipo,
            cantidad = cantidad,
            motivo = motivo.trim(),
            fecha = fecha,
            usuario = usuario.nombre
        )

        db.withTransaction {
            val filasActualizadas =
                db.productoDao().modificarStock(
                    codigo = codigoProducto,
                    variacion = variacion
                )

            require(filasActualizadas == 1) {
                "El producto no existe o el stock es insuficiente"
            }

            db.movimientoDao().insertar(movimiento)
        }
    }


    suspend fun asignarFoto(
        codigo: String,
        ruta: String,
        db: KaijuDatabase = checkNotNull(base) {
            "La base de datos no está inicializada"
        }
    ) {
        asignarFotoEnBase(
            db = db,
            codigo = codigo,
            ruta = ruta
        )
    }

    internal suspend fun asignarFotoEnBase(
        db: KaijuDatabase,
        codigo: String,
        ruta: String
    ) {
        val filas = db.productoDao().actualizarFoto(
            codigo = codigo,
            ruta = ruta
        )

        check(filas == 1) {
            "No se pudo guardar la fotografía"
        }
    }

}
