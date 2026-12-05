package com.example.ud07cp01.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ud07cp01.R
import com.example.ud07cp01.databinding.ItemPeliculaBinding
import com.example.ud07cp01.model.Pelicula

class PeliculaAdapter(
    private val peliculas: List<Pelicula>,
    private val abrirDetalle: (Pelicula) -> Unit,
    private val editarPelicula: (Pelicula) -> Unit,
    private val eliminarPelicula: (Pelicula) -> Unit
) : RecyclerView.Adapter<PeliculaAdapter.PeliculaViewHolder>() {

    class PeliculaViewHolder(val binding: ItemPeliculaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeliculaViewHolder {
        val binding = ItemPeliculaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PeliculaViewHolder(binding)
    }

    override fun getItemCount() = peliculas.size

    override fun onBindViewHolder(holder: PeliculaViewHolder, position: Int) {
        val pelicula = peliculas[position]
        val binding = holder.binding
        binding.nombre.text = pelicula.nombre
        binding.poster.setImageResource(pelicula.poster)
        binding.root.setOnClickListener { abrirDetalle(pelicula) }
        binding.root.setOnCreateContextMenuListener { menu, _, _ ->
            menu.setHeaderTitle(pelicula.nombre)
            menu.add(R.string.eliminar).setOnMenuItemClickListener {
                eliminarPelicula(pelicula)
                true
            }
            menu.add(R.string.editar).setOnMenuItemClickListener {
                editarPelicula(pelicula)
                true
            }
        }
    }
}
