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
import com.example.tugas1ppb2apkresep_maftuhalhaq.databinding.ActivityRecipeCreateBinding
import kotlinx.coroutines.launch

// ... import lain

class RecipeCreateActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecipeCreateBinding // Ganti binding
    private lateinit var recipeUseCase: RecipeUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRecipeCreateBinding.inflate(layoutInflater) // Ganti binding
        setContentView(binding.root)
        // ... kode insets

        recipeUseCase = RecipeUseCase()
        registerEvents()
    }

    private fun registerEvents() {
        binding.tombolTambah.setOnClickListener {
            saveDataToFirestore()
        }
    }

    private fun saveDataToFirestore() {
        // Ambil semua data dari form
        val recipe = Recipe(
            id = "", // ID dikosongkan karena akan dibuat otomatis
            namaResep = binding.etNamaResep.text.toString(),
            deskripsiSingkat = binding.etDeskripsi.text.toString(),
            urlGambar = binding.etUrlGambar.text.toString(),
            waktuMasak = binding.etWaktuMasak.text.toString(),
            porsi = binding.etPorsi.text.toString(),
            bahan = binding.etBahan.text.toString(),
            langkah = binding.etLangkah.text.toString()
        )

        // Validasi sederhana
        if (recipe.namaResep.isEmpty() || recipe.bahan.isEmpty() || recipe.langkah.isEmpty()) {
            Toast.makeText(this, "Nama, Bahan, dan Langkah Wajib Diisi", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                recipeUseCase.createRecipe(recipe)
                Toast.makeText(this@RecipeCreateActivity, "Resep Berhasil Ditambahkan", Toast.LENGTH_LONG).show()
                toRecipeListActivity()
            } catch (e: Exception) {
                Toast.makeText(this@RecipeCreateActivity, "Gagal: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun toRecipeListActivity() {
        // Kembali ke halaman daftar (RecipeListActivity)
        val intent = Intent(this, RecipeListActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP // Hapus tumpukan activity
        startActivity(intent)
        finish()
    }
}