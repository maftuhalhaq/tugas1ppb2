package com.example.tugas1ppb2apkresep_maftuhalhaq

// ... import
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ppb2_maftuhalhaq.entity.Recipe
import com.example.ppb2_maftuhalhaq.usecase.RecipeUseCase
import com.example.tugas1ppb2apkresep_maftuhalhaq.databinding.ActivityRecipeEditBinding
import kotlinx.coroutines.launch

// ... import lain

class RecipeEditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecipeEditBinding // Ganti binding
    private lateinit var recipeUseCase: RecipeUseCase
    private lateinit var recipeId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRecipeEditBinding.inflate(layoutInflater) // Ganti binding
        setContentView(binding.root)
        // ... kode insets

        recipeUseCase = RecipeUseCase()
        recipeId = intent.getStringExtra("RECIPE_ID").orEmpty() // Ambil ID dari intent

        if (recipeId.isEmpty()) {
            displayMessage("Error: ID Resep tidak ditemukan")
            finish()
            return
        }

        registerEvents()
        loadRecipeData()
    }

    private fun registerEvents() {
        binding.tombolEdit.setOnClickListener {
            // Ambil semua data dari form
            val updatedRecipe = Recipe(
                id = recipeId, // Gunakan ID yang sudah ada
                namaResep = binding.etNamaResep.text.toString(),
                deskripsiSingkat = binding.etDeskripsi.text.toString(),
                urlGambar = binding.etUrlGambar.text.toString(),
                waktuMasak = binding.etWaktuMasak.text.toString(),
                porsi = binding.etPorsi.text.toString(),
                bahan = binding.etBahan.text.toString(),
                langkah = binding.etLangkah.text.toString()
            )

            // Validasi
            if (updatedRecipe.namaResep.isEmpty() || updatedRecipe.bahan.isEmpty() || updatedRecipe.langkah.isEmpty()) {
                displayMessage("Nama, Bahan, dan Langkah Wajib Diisi")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    recipeUseCase.updateRecipe(updatedRecipe)
                    displayMessage("Resep berhasil diperbarui")
                    backToList()
                } catch (exc: Exception) {
                    displayMessage("Gagal memperbarui: ${exc.message}")
                }
            }
        }
    }

    private fun loadRecipeData() {
        lifecycleScope.launch {
            val recipe = recipeUseCase.getRecipeDetail(recipeId)
            if (recipe == null) {
                displayMessage("Data resep tidak ditemukan")
                backToList()
                return@launch
            }

            // Masukkan data ke form
            binding.etNamaResep.setText(recipe.namaResep)
            binding.etDeskripsi.setText(recipe.deskripsiSingkat)
            binding.etUrlGambar.setText(recipe.urlGambar)
            binding.etWaktuMasak.setText(recipe.waktuMasak)
            binding.etPorsi.setText(recipe.porsi)
            binding.etBahan.setText(recipe.bahan)
            binding.etLangkah.setText(recipe.langkah)
        }
    }

    private fun backToList() {
        val intent = Intent(this, RecipeListActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    private fun displayMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}