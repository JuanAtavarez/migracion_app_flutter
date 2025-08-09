package com.example.migracionrd.repository

import androidx.lifecycle.LiveData
import com.example.migracionrd.database.Persona
import com.example.migracionrd.database.PersonaDao

/**
 * El Repositorio gestiona las fuentes de datos.
 * Actúa como un intermediario entre el ViewModel y el DAO.
 * Esto permite que el ViewModel no sepa de dónde vienen los datos (base de datos, red, etc.).
 */
class PersonaRepository(private val personaDao: PersonaDao) {

    // Obtiene la lista de todas las personas desde el DAO.
    // Como el DAO devuelve LiveData, cualquier cambio en la base de datos
    // se reflejará automáticamente aquí.
    val todasLasPersonas: LiveData<List<Persona>> = personaDao.obtenerTodas()

    /**
     * Función de suspensión para insertar una nueva persona.
     * Llama al método correspondiente en el DAO.
     */
    suspend fun insertar(persona: Persona) {
        personaDao.insertar(persona)
    }

    /**
     * Función de suspensión para borrar todos los datos.
     * Llama al método correspondiente en el DAO.
     */
    suspend fun borrarTodo() {
        personaDao.borrarTodo()
    }
}