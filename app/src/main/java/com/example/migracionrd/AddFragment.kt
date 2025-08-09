package com.example.migracionrd

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.migracionrd.database.Persona;
import com.example.migracionrd.databinding.FragmentAddBinding
import com.example.migracionrd.viewmodel.PersonaViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*


class AddFragment : Fragment() {

    private val viewModel: PersonaViewModel by viewModels()
    private var _binding: FragmentAddBinding? = null
    private val binding get() = _binding!!

    // Variable para guardar la URI de la imagen capturada
    private var imageUri: Uri? = null

    // --- ActivityResultLaunchers para manejar permisos y resultados de la cámara ---

    // Launcher para el resultado de la cámara
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            // Si la foto se tomó correctamente, la mostramos en la vista previa
            binding.ivFotoPreview.setImageURI(imageUri)
        }
    }

    // Launcher para solicitar el permiso de la cámara
    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            // Si el permiso fue concedido, lanzamos la cámara
            lanzarCamara()
        } else {
            // Si el permiso fue denegado, mostramos un mensaje
            Toast.makeText(requireContext(), "Permiso de cámara denegado.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnGuardar.setOnClickListener {
            insertarDatosEnLaBaseDeDatos()
        }

        binding.btnTomarFoto.setOnClickListener {
            solicitarPermisoDeCamara()
        }

        binding.btnGps.setOnClickListener {
            Toast.makeText(requireContext(), "Función de GPS no implementada aún.", Toast.LENGTH_SHORT).show()
        }
        binding.btnVoz.setOnClickListener {
            Toast.makeText(requireContext(), "Función de voz no implementada aún.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun solicitarPermisoDeCamara() {
        when {
            // Comprobamos si el permiso ya está concedido
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                lanzarCamara()
            }
            // Si no está concedido, lo solicitamos
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun lanzarCamara() {
        // Creamos una URI segura para el archivo de la imagen usando el FileProvider
        imageUri = createImageUri()
        // Lanzamos la cámara, pasándole la URI donde debe guardar la foto
        takePictureLauncher.launch(imageUri)
    }

    private fun createImageUri(): Uri {
        // Creamos un archivo de imagen temporal
        val imageFile = File(requireContext().getExternalFilesDir(null), "IMG_${System.currentTimeMillis()}.jpg")
        // Obtenemos la URI para ese archivo a través del FileProvider
        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            imageFile
        )
    }

    private fun insertarDatosEnLaBaseDeDatos() {
        val nombre = binding.etNombre.text.toString()
        val edadStr = binding.etEdad.text.toString()
        val nacionalidad = binding.etNacionalidad.text.toString()
        val descripcion = binding.etDescripcion.text.toString()

        if (validarCampos(edadStr, descripcion)) {
            val edad = edadStr.toInt()
            val fechaHora = obtenerFechaHoraActual()

            val nuevaPersona = Persona(
                id = 0,
                nombre = nombre,
                edadEstimada = edad,
                nacionalidad = nacionalidad,
                fechaHora = fechaHora,
                ubicacionGps = null, // TODO: Implementar GPS
                descripcion = descripcion,
                fotoUri = imageUri?.toString(), // Guardamos la URI de la imagen como String
                notaVozPath = null // TODO: Implementar nota de voz
            )

            viewModel.insertar(nuevaPersona)
            Toast.makeText(requireContext(), "Registro guardado exitosamente.", Toast.LENGTH_LONG).show()
            findNavController().navigate(R.id.action_addFragment_to_listFragment)
        } else {
            Toast.makeText(requireContext(), "Por favor, complete los campos requeridos.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validarCampos(edad: String, descripcion: String): Boolean {
        if (edad.isEmpty()) {
            binding.tilEdad.error = "La edad es requerida"
            return false
        }
        if (descripcion.isEmpty()) {
            binding.tilDescripcion.error = "La descripción es requerida"
            return false
        }
        binding.tilEdad.error = null
        binding.tilDescripcion.error = null
        return true
    }

    private fun obtenerFechaHoraActual(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy - hh:mm a", Locale.getDefault())
        return sdf.format(Date())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}