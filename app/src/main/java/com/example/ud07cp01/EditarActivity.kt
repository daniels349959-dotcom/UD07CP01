package com.example.ud07cp01

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ud07cp01.databinding.ActivityEditarBinding
import com.example.ud07cp01.provider.PeliculaProvider

class EditarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(EXTRA_ID, -1)
        val pelicula = PeliculaProvider.listaCarga.firstOrNull { it.id == id }
        if (pelicula == null) {
            finish()
            return
        }

        val binding = ActivityEditarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarBordes(binding.root)
        binding.barra.setNavigationOnClickListener { finish() }

        binding.poster.setImageResource(pelicula.poster)
        binding.nombre.setText(intent.getStringExtra(EXTRA_NOMBRE) ?: pelicula.nombre)
        binding.cancelar.setOnClickListener { finish() }
        binding.cambiar.setOnClickListener {
            val nuevoNombre = binding.nombre.text.toString().trim()
            if (nuevoNombre.isEmpty()) {
                binding.nombre.error = getString(R.string.nombre_obligatorio)
            } else {
                val resultado = Intent()
                    .putExtra(EXTRA_ID, id)
                    .putExtra(EXTRA_NOMBRE, nuevoNombre)
                setResult(RESULT_OK, resultado)
                finish()
            }
        }
    }
}
