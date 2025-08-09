package com.example.migracionrd.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load // Importamos la librería Coil para cargar imágenes
import com.example.migracionrd.R
import com.example.migracionrd.database.Persona;

class PersonaListAdapter : ListAdapter<Persona, PersonaListAdapter.PersonaViewHolder>(PersonasComparator()) {

    /**
     * Crea nuevas vistas (invocado por el layout manager).
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item, parent, false)
        return PersonaViewHolder(view)
    }

    /**
     * Reemplaza el contenido de una vista (invocado por el layout manager).
     * Aquí es donde conectamos los datos de la 'Persona' con las vistas del ViewHolder.
     */
    override fun onBindViewHolder(holder: PersonaViewHolder, position: Int) {
        val personaActual = getItem(position)
        holder.bind(personaActual)
    }

    /**
     * ViewHolder describe una vista de elemento y metadatos sobre su lugar dentro del RecyclerView.
     */
    class PersonaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nombreTextView: TextView = itemView.findViewById(R.id.tv_nombre)
        private val fechaTextView: TextView = itemView.findViewById(R.id.tv_fecha)
        private val fotoImageView: ImageView = itemView.findViewById(R.id.iv_persona_foto)

        fun bind(persona: Persona) {
            // Si el nombre es nulo o vacío, mostramos "Desconocido".
            nombreTextView.text = if (persona.nombre.isNullOrEmpty()) "Nombre Desconocido" else persona.nombre
            fechaTextView.text = persona.fechaHora

            // Usamos la librería Coil para cargar la imagen desde su URI.
            // Si la URI es nula o vacía, mostramos una imagen por defecto (placeholder).
            if (!persona.fotoUri.isNullOrEmpty()) {
                fotoImageView.load(Uri.parse(persona.fotoUri)) {
                    crossfade(true) // Animación suave
                    placeholder(R.drawable.ic_person_placeholder) // Imagen mientras carga
                    error(R.drawable.ic_person_placeholder) // Imagen si hay un error
                }
            } else {
                fotoImageView.setImageResource(R.drawable.ic_person_placeholder)
            }
        }
    }

    /**
     * PersonasComparator calcula la diferencia entre dos listas para las actualizaciones.
     * Esto permite al ListAdapter animar los cambios de manera eficiente.
     */
    class PersonasComparator : DiffUtil.ItemCallback<Persona>() {
        override fun areItemsTheSame(oldItem: Persona, newItem: Persona): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Persona, newItem: Persona): Boolean {
            return oldItem == newItem
        }
    }
}
