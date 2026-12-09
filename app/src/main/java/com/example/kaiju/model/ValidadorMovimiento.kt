
package com.example.kaiju.model

object ValidadorMovimiento {

    fun validar(
        estado: FormularioMovimientoEstado
    ): FormularioMovimientoErrores {

        val codigo = estado.codigoProducto.trim()
        val tipo = TipoMovimiento.entries.find {
            it.name == estado.tipo
        }
        val cantidad = estado.cantidad.trim().toIntOrNull()

        val errorProducto = when {
            codigo.isBlank() -> "Selecciona un producto"
            else -> null
        }

        val errorTipo = if (tipo == null) {
            "Selecciona un tipo de movimiento"
        } else {
            null
        }

        val errorCantidad = when {
            estado.cantidad.isBlank() ->
                "Ingresa una cantidad"

            cantidad == null ->
                "Ingresa un número entero válido"

            cantidad == 0 ->
                "La cantidad debe ser distinta de cero"

            cantidad == Int.MIN_VALUE ->
                "La cantidad está fuera del rango permitido"

            tipo != null &&
                    tipo != TipoMovimiento.AJUSTE &&
                    cantidad < 0 ->
                "La cantidad debe ser mayor que cero"

            else -> null
        }

        val errorMotivo = if (
            tipo == TipoMovimiento.AJUSTE &&
            estado.motivo.isBlank()
        ) {
            "Debes indicar el motivo del ajuste"
        } else {
            null
        }

        return FormularioMovimientoErrores(
            codigoProducto = errorProducto,
            tipo = errorTipo,
            cantidad = errorCantidad,
            motivo = errorMotivo
        )
    }
}
