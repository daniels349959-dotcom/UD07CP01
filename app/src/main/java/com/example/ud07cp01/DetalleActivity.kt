package com.example.ud07cp01

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ud07cp01.databinding.ActivityDetalleBinding
import com.example.ud07cp01.provider.PeliculaProvider

class DetalleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(EXTRA_ID, -1)
        val pelicula = PeliculaProvider.listaCarga.firstOrNull { it.id == id }
        if (pelicula == null) {
            finish()
            return
        }

        val binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBordes(binding.root)
        binding.barra.setNavigationOnClickListener { finish() }

        binding.nombre.text = intent.getStringExtra(EXTRA_NOMBRE) ?: pelicula.nombre
        binding.poster.setImageResource(pelicula.poster)
        binding.descripcion.text = getString(R.string.descripcion_pelicula, pelicula.descripcion)
        binding.anio.text = getString(R.string.anio_pelicula, pelicula.anio)
        binding.duracion.text = resources.getQuantityString(
            R.plurals.duracion_pelicula, pelicula.duracion, pelicula.duracion
        )
        binding.nacionalidad.text = getString(R.string.nacionalidad_pelicula, pelicula.nacionalidad)
    }
}
