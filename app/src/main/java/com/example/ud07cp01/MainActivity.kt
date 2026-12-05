package com.example.ud07cp01

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ud07cp01.adapter.PeliculaAdapter
import com.example.ud07cp01.databinding.ActivityMainBinding
import com.example.ud07cp01.model.Pelicula
import com.example.ud07cp01.provider.PeliculaProvider

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PeliculaAdapter
    private lateinit var peliculas: MutableList<Pelicula>

    private val editar = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        val datos = resultado.data
        if (resultado.resultCode == RESULT_OK && datos != null) {
            aplicarEdicion(datos)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBordes(binding.root)
        setSupportActionBar(binding.barra)

        peliculas = cargarLista(savedInstanceState)
        adapter = PeliculaAdapter(
            peliculas,
            abrirDetalle = { startActivity(intentPelicula(DetalleActivity::class.java, it)) },
            editarPelicula = { editar.launch(intentPelicula(EditarActivity::class.java, it)) },
            eliminarPelicula = ::confirmarEliminar
        )
        binding.listaPeliculas.layoutManager = LinearLayoutManager(this)
        binding.listaPeliculas.adapter = adapter
        binding.recargaDeslizante.setOnRefreshListener { recargarLista() }
    }

    private fun cargarLista(estado: Bundle?): MutableList<Pelicula> {
        val nombres = estado?.getBundle(ESTADO_LISTA) ?: recuperarEstadoAnterior(estado)
        val catalogo = PeliculaProvider.listaCarga
        if (nombres == null) return catalogo.toMutableList()

        val lista = mutableListOf<Pelicula>()
        for (pelicula in catalogo) {
            val nombre = nombres.getString(pelicula.id.toString()) ?: continue
            lista.add(pelicula.copy(nombre = nombre))
        }
        return lista
    }

    private fun recuperarEstadoAnterior(estado: Bundle?): Bundle? {
        val ids = estado?.getIntArray("ids") ?: return null
        val nombres = estado.getStringArrayList("nombres") ?: return null
        val lista = Bundle()
        for ((id, nombre) in ids.zip(nombres)) {
            lista.putString(id.toString(), nombre)
        }
        return lista
    }

    private fun aplicarEdicion(datos: Intent) {
        val id = datos.getIntExtra(EXTRA_ID, -1)
        val nombre = datos.getStringExtra(EXTRA_NOMBRE) ?: return
        val posicion = peliculas.indexOfFirst { it.id == id }
        if (posicion == -1) return

        peliculas[posicion] = peliculas[posicion].copy(nombre = nombre)
        adapter.notifyItemChanged(posicion)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_principal, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.accion_recargar -> {
                recargarLista()
                true
            }
            R.id.accion_limpiar -> {
                confirmarLimpiar()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun recargarLista() {
        peliculas.clear()
        peliculas.addAll(PeliculaProvider.listaCarga)
        adapter.notifyDataSetChanged()
        binding.listaPeliculas.scrollToPosition(0)
        binding.recargaDeslizante.isRefreshing = false
    }

    private fun confirmarLimpiar() {
        AlertDialog.Builder(this)
            .setTitle(R.string.eliminar_todas)
            .setMessage(R.string.confirmar_limpiar)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                val cantidad = peliculas.size
                peliculas.clear()
                adapter.notifyItemRangeRemoved(0, cantidad)
            }
            .show()
    }

    private fun confirmarEliminar(pelicula: Pelicula) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_pelicula, pelicula.nombre))
            .setMessage(getString(R.string.confirmar_eliminar, pelicula.nombre))
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                val posicion = peliculas.indexOfFirst { it.id == pelicula.id }
                if (posicion != -1) {
                    peliculas.removeAt(posicion)
                    adapter.notifyItemRemoved(posicion)
                }
            }
            .show()
    }

    private fun intentPelicula(destino: Class<*>, pelicula: Pelicula): Intent {
        return Intent(this, destino)
            .putExtra(EXTRA_ID, pelicula.id)
            .putExtra(EXTRA_NOMBRE, pelicula.nombre)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        val nombres = Bundle()
        for (pelicula in peliculas) {
            nombres.putString(pelicula.id.toString(), pelicula.nombre)
        }
        outState.putBundle(ESTADO_LISTA, nombres)
        super.onSaveInstanceState(outState)
    }
}

private const val ESTADO_LISTA = "lista_peliculas"
internal const val EXTRA_ID = "id_pelicula"
internal const val EXTRA_NOMBRE = "nombre_pelicula"

internal fun AppCompatActivity.ajustarBordes(vista: View) {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    WindowCompat.getInsetsController(window, vista).isAppearanceLightNavigationBars = true
    ViewCompat.setOnApplyWindowInsetsListener(vista) { view, windowInsets ->
        val bordes = windowInsets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime()
        )
        view.setPadding(bordes.left, bordes.top, bordes.right, bordes.bottom)
        windowInsets
    }
}
