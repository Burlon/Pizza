package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.pizzabuilder.databinding.ActivityMainBinding

/**
 * Экран 2 — выбор размера пиццы.
 * Карточки меняют состояние selected, а кнопка «Далее» активируется только после выбора.
 */
class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    // null означает, что пользователь ещё не выбрал размер.
    private var selectedSize: PizzaSize? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Кнопка в углу — переход на экран автора.
        binding.buttonAuthor.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }

        // Назад — возврат в главное меню.
        binding.buttonBack.setOnClickListener { finish() }

        // Клики по карточкам размеров.
        binding.cardSmall.setOnClickListener { selectSize(PizzaSize.SMALL) }
        binding.cardMedium.setOnClickListener { selectSize(PizzaSize.MEDIUM) }
        binding.cardLarge.setOnClickListener { selectSize(PizzaSize.LARGE) }

        // Переход к выбору теста передаёт выбранный размер через Intent.
        binding.buttonNext.setOnClickListener {
            val size = selectedSize ?: return@setOnClickListener
            val intent = Intent(this, DoughActivity::class.java)
            intent.putExtra(ExtraKeys.SIZE, size)
            startActivity(intent)
        }

        updateNextButton()
    }

    /**
     * Выделяет выбранную карточку и сбрасывает остальные.
     * Здесь же динамически меняются текст, видимость галочек и доступность кнопки.
     */
    private fun selectSize(size: PizzaSize) {
        selectedSize = size

        binding.cardSmall.isSelected = size == PizzaSize.SMALL
        binding.cardMedium.isSelected = size == PizzaSize.MEDIUM
        binding.cardLarge.isSelected = size == PizzaSize.LARGE

        binding.checkSmall.isVisible = size == PizzaSize.SMALL
        binding.checkMedium.isVisible = size == PizzaSize.MEDIUM
        binding.checkLarge.isVisible = size == PizzaSize.LARGE

        binding.textSelection.text = getString(
            R.string.main_selected_size_format,
            getString(size.titleRes),
            getString(size.diameterRes)
        )
        binding.textSelection.isVisible = true

        updateNextButton()
    }

    /** Кнопка «Далее» активна только при наличии выбора. */
    private fun updateNextButton() {
        val hasSelection = selectedSize != null
        binding.buttonNext.isEnabled = hasSelection
        binding.buttonNext.alpha = if (hasSelection) 1f else DISABLED_BUTTON_ALPHA
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        private const val DISABLED_BUTTON_ALPHA = 0.5f
    }
}
