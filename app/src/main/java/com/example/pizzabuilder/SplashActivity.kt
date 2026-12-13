package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.pizzabuilder.databinding.ActivitySplashBinding

/**
 * Экран 1 — заставка.
 * Показывает логотип и через две секунды открывает главный экран.
 */
class SplashActivity : AppCompatActivity() {

    // ViewBinding с backing property — обязательное требование методички.
    private var _binding: ActivitySplashBinding? = null
    private val binding get() = _binding!!

    private val handler = Handler(Looper.getMainLooper())

    // Переход на главный экран выполняем через Runnable,
    // чтобы в onDestroy можно было отменить отложенный вызов.
    private val openMainRunnable = Runnable {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Кнопка «i» открывает экран автора.
        binding.buttonAuthor.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }

        handler.postDelayed(openMainRunnable, SPLASH_DELAY_MS)
    }

    override fun onDestroy() {
        // Отменяем переход, если экран был закрыт раньше времени.
        handler.removeCallbacks(openMainRunnable)
        super.onDestroy()
        _binding = null
    }

    companion object {
        private const val SPLASH_DELAY_MS = 2000L
    }
}
