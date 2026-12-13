package com.example.pizzabuilder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pizzabuilder.databinding.ActivityAuthorBinding

/**
 * Дополнительный экран — сведения об авторе проекта.
 * Открывается по кнопке «i» и закрывается кнопкой «Назад» через finish().
 */
class AuthorActivity : AppCompatActivity() {

    private var _binding: ActivityAuthorBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAuthorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonBack.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
