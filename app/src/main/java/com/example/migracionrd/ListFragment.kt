package com.example.migracionrd

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.migracionrd.adapter.PersonaListAdapter
import com.example.migracionrd.databinding.FragmentListBinding // Importante: el nombre se genera automáticamente
import com.example.migracionrd.viewmodel.PersonaViewModel

/**
 * Fragment que muestra la lista de personas registradas.
 */
class ListFragment : Fragment() {

    // Instancia del ViewModel, obtenida usando la delegación de ktx 'viewModels'.
    private val viewModel: PersonaViewModel by viewModels()

    // Variable para el View Binding. Es nullable para poder limpiarla en onDestroyView.
    private var _binding: FragmentListBinding? = null
    // Esta propiedad no es nullable y solo se puede usar entre onCreateView y onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflamos el layout usando View Binding.
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Creamos una instancia de nuestro adaptador.
        val adapter = PersonaListAdapter()

        // 2. Configuramos el RecyclerView.
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // 3. Observamos el LiveData del ViewModel.
        //    Este bloque se ejecutará cada vez que los datos en la base de datos cambien.
        viewModel.todasLasPersonas.observe(viewLifecycleOwner) { personas ->
            // Cuando la lista de personas cambie, la enviamos al adaptador.
            // El ListAdapter se encargará de actualizar la UI de forma eficiente.
            personas?.let {
                adapter.submitList(it)
            }
        }

        // 4. Configuramos el clic del FloatingActionButton.
        binding.fabAdd.setOnClickListener {
            // Usamos el NavController para navegar a AddFragment según la acción definida en nav_graph.xml.
            findNavController().navigate(R.id.action_listFragment_to_addFragment)
        }

        // Indicamos que este fragmento tiene un menú de opciones.
        setHasOptionsMenu(true)
    }

    // Este método se llama para inflar el menú de opciones en la barra de la aplicación.
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.main_menu, menu)
    }

    // Este método se llama cuando se selecciona un elemento del menú.
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_about -> {
                // Navegar a la pantalla "Acerca de"
                findNavController().navigate(R.id.action_listFragment_to_aboutFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    /**
     * Limpiamos la referencia al binding cuando la vista del fragmento se destruye
     * para evitar fugas de memoria.
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
