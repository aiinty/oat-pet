package com.aiinty.oatpet

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil.load

class MainActivity : AppCompatActivity() {
    private lateinit var preferences: android.content.SharedPreferences

    private var fullness = 75
    private var happiness = 75
    private var energy = 75
    private var coins = 50

    private lateinit var fullnessBar: ProgressBar
    private lateinit var happinessBar: ProgressBar
    private lateinit var energyBar: ProgressBar
    private lateinit var coinsText: TextView
    private lateinit var fullnessText: TextView
    private lateinit var happinessText: TextView
    private lateinit var energyText: TextView
    private lateinit var petImage: ImageView
    private lateinit var moodText: TextView

    companion object {
        private const val PREFERENCES_NAME = "pet_progress"
        private const val KEY_FULLNESS = "fullness"
        private const val KEY_HAPPINESS = "happiness"
        private const val KEY_ENERGY = "energy"
        private const val KEY_COINS = "coins"
        private const val FEED_COST = 10
        private const val FEED_FULLNESS = 25
        private const val FEED_HAPPINESS = 5
        private const val PLAY_ENERGY = 20
        private const val PLAY_FULLNESS = 10
        private const val PLAY_HAPPINESS = 20
        private const val SLEEP_ENERGY = 35
        private const val WORK_HAPPINESS = 15
        private const val WORK_COINS = 25


        private val PET_IMAGE_URLS = mapOf(
            PetState.HAPPY to "",
            PetState.HUNGRY to "",
            PetState.SAD to "",
            PetState.SLEEPY to ""
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
        bindViews()
        restoreState()
        displayStats()
        setupActions()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun bindViews() {
        fullnessBar = findViewById(R.id.fullnessBar)
        happinessBar = findViewById(R.id.happinessBar)
        energyBar = findViewById(R.id.energyBar)
        coinsText = findViewById(R.id.coinsText)
        fullnessText = findViewById(R.id.fullnessText)
        happinessText = findViewById(R.id.happinessText)
        energyText = findViewById(R.id.energyText)
        petImage = findViewById(R.id.petImage)
        moodText = findViewById(R.id.moodText)
    }

    private fun setupActions() {
        findViewById<Button>(R.id.feedButton).setOnClickListener {
            if (coins < FEED_COST) {
                showMessage("Не хватает монет")
            } else {
                coins -= FEED_COST
                fullness = increase(fullness, FEED_FULLNESS)
                happiness = increase(happiness, FEED_HAPPINESS)
                completeAction("Питомец вкусно поел")
            }
        }
        findViewById<Button>(R.id.playButton).setOnClickListener {
            if (energy < PLAY_ENERGY || fullness < PLAY_FULLNESS) {
                showMessage("Питомцу нужны энергия и сытость")
            } else {
                energy -= PLAY_ENERGY
                fullness -= PLAY_FULLNESS
                happiness = increase(happiness, PLAY_HAPPINESS)
                completeAction("Весёлая игра!")
            }
        }
        findViewById<Button>(R.id.sleepButton).setOnClickListener {
            energy = increase(energy, SLEEP_ENERGY)
            completeAction("Питомец отдохнул")
        }
        findViewById<Button>(R.id.workButton).setOnClickListener {
            happiness = decrease(happiness, WORK_HAPPINESS)
            coins += WORK_COINS
            completeAction("Работа принесла монеты")
        }
    }

    private fun displayStats() {
        fullnessBar.progress = fullness
        happinessBar.progress = happiness
        energyBar.progress = energy
        fullnessText.text = "$fullness / 100"
        happinessText.text = "$happiness / 100"
        energyText.text = "$energy / 100"
        coinsText.text = "🪙  Монеты: $coins"

        val state = when {
            energy < 30 -> PetState.SLEEPY
            happiness < 30 -> PetState.SAD
            fullness < 30 -> PetState.HUNGRY
            else -> PetState.HAPPY
        }

        val imageUrl = PET_IMAGE_URLS[state]
        if (imageUrl.isNullOrBlank()) {
            petImage.setImageResource(state.image)
        } else {
            petImage.load(imageUrl) {
                placeholder(state.image)
                error(state.image)
                fallback(state.image)
                crossfade(true)
            }
        }
        moodText.text = state.title
    }

    private fun saveState() {
        preferences.edit()
            .putInt(KEY_FULLNESS, fullness)
            .putInt(KEY_HAPPINESS, happiness)
            .putInt(KEY_ENERGY, energy)
            .putInt(KEY_COINS, coins)
            .apply()
    }

    private fun restoreState() {
        fullness = preferences.getInt(KEY_FULLNESS, fullness)
        happiness = preferences.getInt(KEY_HAPPINESS, happiness)
        energy = preferences.getInt(KEY_ENERGY, energy)
        coins = preferences.getInt(KEY_COINS, coins)
    }

    private fun completeAction(message: String) {
        displayStats()
        saveState()
        showMessage(message)
    }

    private fun increase(value: Int, amount: Int) = (value + amount).coerceIn(0, 100)
    private fun decrease(value: Int, amount: Int) = (value - amount).coerceIn(0, 100)
    private fun showMessage(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private enum class PetState(val title: String, val image: Int) {
        HAPPY("Питомец счастлив", R.drawable.pet_happy),
        HUNGRY("Питомец проголодался", R.drawable.pet_hungry),
        SAD("Питомцу грустно", R.drawable.pet_sad),
        SLEEPY("Питомец хочет спать", R.drawable.pet_sleepy)
    }
}
