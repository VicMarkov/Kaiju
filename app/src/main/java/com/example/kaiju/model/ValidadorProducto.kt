
package com.example.kaiju.model

object ValidadorProducto {

    fun validar(
        estado: FormularioProductoEstado,
        codigoOriginal: String? = null,
        productos: List<Producto> = emptyList()
    ): FormularioProductoErrores {

        val codigo = estado.codigo.trim()

        val errorCodigo = when {
            codigo.isEmpty() ->
                "El código es obligatorio"

            codigoOriginal != null && codigo != codigoOriginal ->
                "No se puede modificar el código de un producto"

            productos.any {
                it.codigo.equals(codigo, ignoreCase = true) &&
                        it.codigo != codigoOriginal
            } ->
                "Ese código ya existe en el catálogo"

            else -> null
        }

        val nombre = estado.nombre.trim()

        val errorNombre = when {
            nombre.isEmpty() ->
                "El nombre es obligatorio"

            nombre.length < 3 ->
                "Debe tener al menos 3 caracteres"

            else -> null
        }

        val errorCategoria = if (estado.categoria.isBlank()) {
            "Elige una categoría"
        } else {
            null
        }

        val precio = estado.precio.trim().toIntOrNull()

        val errorPrecio = when {
            estado.precio.isBlank() ->
                "El precio es obligatorio"

            precio == null ->
                "Escribe un número entero"

            precio <= 0 ->
                "Debe ser mayor que cero"

            else -> null
        }

        val stockMinimo = estado.stockMinimo.trim().toIntOrNull()

        val errorStockMinimo = when {
            estado.stockMinimo.isBlank() ->
                "El stock mínimo es obligatorio"

            stockMinimo == null ->
                "Escribe un número entero"

            stockMinimo <= 0 ->
                "Debe ser mayor que cero"

            else -> null
        }

        return FormularioProductoErrores(
            codigo = errorCodigo,
            nombre = errorNombre,
            categoria = errorCategoria,
            precio = errorPrecio,
            stockMinimo = errorStockMinimo
        )
    }
}
