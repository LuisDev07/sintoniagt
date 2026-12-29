package com.sintoniagt.app.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sintoniagt.app.BuildConfig
import com.sintoniagt.app.data.local.CatalogoCache
import com.sintoniagt.app.data.local.CatalogoCuradoLocal
import com.sintoniagt.app.data.local.FavoritosDataStore
import com.sintoniagt.app.data.model.Actualizacion
import com.sintoniagt.app.data.model.Emisora
import com.sintoniagt.app.data.remote.RetrofitProvider
import com.sintoniagt.app.data.repository.RadioRepository
import com.sintoniagt.app.data.repository.VersionesRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RadioViewModel(
    private val repository: RadioRepository,
    private val versionesRepository: VersionesRepository
) : ViewModel() {

    private val _catalogo = MutableStateFlow<List<Emisora>>(emptyList())
    val catalogo: StateFlow<List<Emisora>> = _catalogo.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _errorCarga = MutableStateFlow<String?>(null)
    val errorCarga: StateFlow<String?> = _errorCarga.asStateFlow()

    /** Actualización disponible en GitHub, o null si está al día / no se pudo comprobar. */
    private val _actualizacion = MutableStateFlow<Actualizacion?>(null)
    val actualizacion: StateFlow<Actualizacion?> = _actualizacion.asStateFlow()

    val favoritos: StateFlow<Set<String>> = repository.favoritos
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    init {
        cargarEmisoras()
        verificarActualizacion()
    }

    /**
     * Se ejecuta al abrir la app. Si falla (sin red, 404, JSON inválido) el
     * repositorio devuelve null y no se muestra nada.
     */
    private fun verificarActualizacion() {
        viewModelScope.launch {
            _actualizacion.value = versionesRepository.buscarActualizacion(BuildConfig.VERSION_CODE)
        }
    }

    fun cargarEmisoras() {
        viewModelScope.launch {
            _cargando.value = true
            _errorCarga.value = null
            repository.obtenerEmisoras()
                .onSuccess { _catalogo.value = it }
                .onFailure { _errorCarga.value = "No se pudieron cargar las emisoras. Revisa tu conexión." }
            _cargando.value = false
        }
    }

    fun alternarFavorito(uuid: String) {
        viewModelScope.launch { repository.toggleFavorito(uuid) }
    }

    fun buscarEmisora(uuid: String): Emisora? = _catalogo.value.firstOrNull { it.uuid == uuid }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val gson = Gson()
                val repository = RadioRepository(
                    api = RetrofitProvider.crearRadioApi(),
                    cache = CatalogoCache(application, gson),
                    favoritosDataStore = FavoritosDataStore(application),
                    catalogoCurado = CatalogoCuradoLocal(application, gson)
                )
                RadioViewModel(
                    repository = repository,
                    versionesRepository = VersionesRepository()
                )
            }
        }
    }
}
