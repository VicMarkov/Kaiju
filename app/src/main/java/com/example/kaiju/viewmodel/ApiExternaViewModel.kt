
package com.example.kaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kaiju.model.GatoApi
import com.example.kaiju.repository.CatRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ApiExternaEstado(
    val cargando: Boolean = false,
    val gato: GatoApi? = null,
    val error: String? = null
)

class ApiExternaViewModel(
    private val repository: CatRepository = CatRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(ApiExternaEstado())
    val estado = _estado.asStateFlow()

    fun consultarGato() {
        if (_estado.value.cargando) return

        viewModelScope.launch {
            _estado.value = ApiExternaEstado(cargando = true)

            try {
                val gato = repository.obtenerGatoAleatorio()
                _estado.value = ApiExternaEstado(gato = gato)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = ApiExternaEstado(
                    error = "No se pudo consultar The Cat API"
                )
            }
        }
    }
}
