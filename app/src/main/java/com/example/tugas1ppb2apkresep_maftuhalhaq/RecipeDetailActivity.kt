package com.example.tugas1ppb2apkresep_maftuhalhaq // Nama package sudah benar

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.ppb2_maftuhalhaq.usecase.RecipeUseCase
// ===> PERBAIKI IMPORT USECASE <===
 // Ganti nama package di sini
import com.example.tugas1ppb2apkresep_maftuhalhaq.databinding.ActivityRecipeDetailBinding
import kotlinx.coroutines.launch

class RecipeDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecipeDetailBinding
    private lateinit var recipeUseCase: RecipeUseCase
    private var recipeId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        recipeUseCase = RecipeUseCase()
        recipeId = intent.getStringExtra("RECIPE_ID")
        Log.d("RecipeDetail", "Menerima ID: [$recipeId]") // Log ID dengan kurung

        // ===> PERBAIKI PENGECEKAN ID <===
        if (recipeId.isNullOrEmpty()) { // Gunakan isNullOrEmpty()
            Toast.makeText(this, "Error: ID Resep tidak valid", Toast.LENGTH_LONG).show()
            finish()
        } else {
            loadRecipeData()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadRecipeData() {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.contentScrollView.visibility = View.GONE
            try {
                Log.d("RecipeDetail", "Memuat detail untuk ID: $recipeId")
                val recipe = recipeUseCase.getRecipeDetail(recipeId!!) // Force unwrap karena sudah dicek
                Log.d("RecipeDetail", "Hasil dari use case: $recipe")

                if (recipe != null) {
                    binding.collapsingToolbar.title = recipe.namaResep
                    binding.ivDetailGambar.load(recipe.urlGambar) { crossfade(true) }
                    binding.tvDetailNamaResep.text = recipe.namaResep
                    binding.tvDetailDeskripsi.text = recipe.deskripsiSingkat
                    binding.tvDetailWaktu.text = recipe.waktuMasak
                    binding.tvDetailPorsi.text = recipe.porsi
                    binding.tvDetailBahan.text = recipe.bahan.replace("\\n", "\n")
                    binding.tvDetailLangkah.text = recipe.langkah.replace("\\n", "\n")

                    binding.progressBar.visibility = View.GONE
                    binding.contentScrollView.visibility = View.VISIBLE
                } else {
                    Log.e("RecipeDetail", "Resep dengan ID $recipeId tidak ditemukan di Firestore.")
                    Toast.makeText(this@RecipeDetailActivity, "Resep tidak ditemukan", Toast.LENGTH_LONG).show()
                    finish()
                }
            } catch (e: Exception) {
                Log.e("RecipeDetail", "Error saat memuat data: ", e)
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@RecipeDetailActivity, "Gagal memuat detail: ${e.message}", Toast.LENGTH_LONG).show()
                // Pertimbangkan untuk tidak finish() di sini agar pengguna bisa melihat error
            }
        }
    }
}