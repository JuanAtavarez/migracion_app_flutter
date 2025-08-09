package com.example.migracionrd.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.migracionrd.database.AppDatabase
import com.example.migracionrd.database.Persona
import com.example.migracionrd.repository.PersonaRepository
import kotlinx.coroutines.launch

/**
 * El ViewModel proporciona datos a la UI y sobrevive a los cambios de configuración.
 * Actúa como el centro de comunicación entre el Repositorio y la UI.
 */
class PersonaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PersonaRepository
    val todasLasPersonas: LiveData<List<Persona>>

    // El bloque init se ejecuta cuando se crea una instancia del ViewModel.
    init {
        // Obtenemos una instancia del DAO a través de nuestra clase AppDatabase.
        val personaDao = AppDatabase.getDatabase(application).personaDao()
        // Inicializamos el Repositorio con el DAO.
        repository = PersonaRepository(personaDao)
        // Obtenemos la lista de personas desde el Repositorio.
        todasLasPersonas = repository.todasLasPersonas
    }

    /**
     * Lanza una nueva coroutine para insertar los datos de forma no bloqueante.
     * Llama a la función 'insertar' del Repositorio.
     */
    fun insertar(persona: Persona) = viewModelScope.launch {
        repository.insertar(persona)
    }

    /**
     * Lanza una nueva coroutine para borrar todos los datos.
     * Llama a la función 'borrarTodo' del Repositorio.
     */
    fun borrarTodo() = viewModelScope.launch {
        repository.borrarTodo()
    }
}
