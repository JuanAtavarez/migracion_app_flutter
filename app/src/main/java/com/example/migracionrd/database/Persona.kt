package com.example.migracionrd.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personas_registradas")
data class Persona(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String?,
    val edadEstimada: Int,
    val nacionalidad: String?,
    val fechaHora: String,
    val ubicacionGps: String?,
    val descripcion: String,
    val fotoUri: String?, // Guardaremos la ruta (URI) de la foto
    val notaVozPath: String? // Guardaremos la ruta del archivo de audio
)