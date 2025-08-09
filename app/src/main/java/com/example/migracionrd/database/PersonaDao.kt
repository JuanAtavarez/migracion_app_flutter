package com.example.migracionrd.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.migracionrd.database.Persona;

/**
 * DAO (Data Access Object) para la entidad Persona.
 * Aquí se definen todas las operaciones de la base de datos.
 */
@Dao
interface PersonaDao {

    /**
     * Inserta una nueva persona en la base de datos.
     * Si la persona ya existe (basado en su PrimaryKey), la reemplaza.
     * La palabra 'suspend' indica que esta función debe ser llamada desde una coroutine.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(persona: Persona)

    /**
     * Obtiene todas las personas registradas, ordenadas por ID de forma descendente (las más nuevas primero).
     * Retorna un LiveData, que permite que la UI se actualice automáticamente cuando los datos cambian.
     */
    @Query("SELECT * FROM personas_registradas ORDER BY id DESC")
    fun obtenerTodas(): LiveData<List<Persona>>

    /**
     * Elimina todas las entradas de la tabla 'personas_registradas'.
     * También es una función de suspensión.
     */
    @Query("DELETE FROM personas_registradas")
    suspend fun borrarTodo()
}
