package com.example.tugas1ppb2apkresep_maftuhalhaq

// ... import
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ppb2_maftuhalhaq.entity.Recipe
import com.example.ppb2_maftuhalhaq.usecase.RecipeUseCase
import com.example.tugas1ppb2apkresep_maftuhalhaq.adapter.RecipeAdapter
import com.example.tugas1ppb2apkresep_maftuhalhaq.databinding.ActivityRecipeListBinding
import kotlinx.coroutines.launch

// ... import lain

class RecipeListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecipeListBinding
    private lateinit var recipeUseCase: RecipeUseCase
    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRecipeListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // ... kode insets

        recipeUseCase = RecipeUseCase()
        setupRecyclerView()
        registerEvents()
    }

    override fun onStart() {
        super.onStart()
        initializeData()
    }

    private fun registerEvents() {
        // Event klik FAB untuk pindah ke halaman Create
        binding.TombolCreateTodo.setOnClickListener {
            startActivity(Intent(this, RecipeCreateActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(mutableListOf(), object : RecipeAdapter.RecipeItemEvents {
            // Event klik Edit (dari adapter)
            override fun onEdit(recipe: Recipe) {
                val intent = Intent(this@RecipeListActivity, RecipeEditActivity::class.java)
                intent.putExtra("RECIPE_ID", recipe.id) // Kirim ID resep
                startActivity(intent)
            }

            // Event klik Hapus (dari adapter)
            override fun onDelete(recipe: Recipe) {
                val builder = AlertDialog.Builder(this@RecipeListActivity)
                builder.setTitle("Konfirmasi Hapus")
                builder.setMessage("Yakin ingin menghapus resep '${recipe.namaResep}'?")

                builder.setPositiveButton("Ya") { dialog, _ ->
                    lifecycleScope.launch {
                        try {
                            recipeUseCase.deleteRecipe(recipe.id)
                            displayMessage("Resep berhasil dihapus")
                            initializeData() // Muat ulang data
                        } catch (exc: Exception) {
                            displayMessage("Gagal menghapus: ${exc.message}")
                        }
                    }
                }
                builder.setNegativeButton("Tidak") { dialog, _ ->
                    dialog.dismiss()
                }
                builder.show()
            }
        })

        binding.container.apply {
            adapter = recipeAdapter
            layoutManager = LinearLayoutManager(this@RecipeListActivity)
        }
    }

    private fun initializeData() {
        lifecycleScope.launch {
            binding.container.visibility = View.GONE
            binding.uiLoading.visibility = View.VISIBLE
            try {
                val recipeList = recipeUseCase.getRecipes()
                binding.uiLoading.visibility = View.GONE
                binding.container.visibility = View.VISIBLE
                recipeAdapter.updateData(recipeList)
            } catch (e: Exception) {
                displayMessage("Gagal memuat data: ${e.message}")
            }
        }
    }

    private fun displayMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}