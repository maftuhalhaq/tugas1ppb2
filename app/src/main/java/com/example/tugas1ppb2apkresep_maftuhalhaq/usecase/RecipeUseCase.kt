package com.example.ppb2_maftuhalhaq.usecase

// ===> 1. PINDAHKAN IMPORT KE SINI <===
import com.example.ppb2_maftuhalhaq.entity.Recipe
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot // Pastikan 'com', bukan 'org'
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class RecipeUseCase {
    private val db = Firebase.firestore
    private val collectionName = "resep" // Nama koleksi BARU di Firestore

    // Fungsi untuk membuat payload (data) yang akan dikirim ke Firestore
    private fun createRecipePayload(recipe: Recipe): Map<String, Any> {
        return hashMapOf(
            "namaResep" to recipe.namaResep,
            "deskripsiSingkat" to recipe.deskripsiSingkat,
            "urlGambar" to recipe.urlGambar,
            "bahan" to recipe.bahan,
            "langkah" to recipe.langkah,
            "waktuMasak" to recipe.waktuMasak,
            "porsi" to recipe.porsi
        )
    }

    // Fungsi untuk mengubah data dari Firestore (Document) menjadi objek Recipe
    // ===> 2. PERBAIKI TIPE PARAMETER INI <===
    private fun mapDocumentToRecipe(doc: DocumentSnapshot): Recipe {
        return Recipe(
            id = doc.id,
            namaResep = doc.getString("namaResep").orEmpty(),
            deskripsiSingkat = doc.getString("deskripsiSingkat").orEmpty(),
            urlGambar = doc.getString("urlGambar").orEmpty(),
            bahan = doc.getString("bahan").orEmpty(),
            langkah = doc.getString("langkah").orEmpty(),
            waktuMasak = doc.getString("waktuMasak").orEmpty(),
            porsi = doc.getString("porsi").orEmpty()
        )
    }

    // [READ] Mengambil semua resep
    suspend fun getRecipes(): List<Recipe> {
        return try {
            val data = db.collection(collectionName).get().await()
            if (!data.isEmpty) {
                data.documents.map { mapDocumentToRecipe(it) }
            } else {
                emptyList()
            }
        } catch (exc: Exception) {
            throw Exception("Gagal mengambil resep: ${exc.message}")
        }
    }

    // [READ] Mengambil satu resep untuk halaman edit/detail
    suspend fun getRecipeDetail(id: String): Recipe? {
        // Perbaikan kecil: Langsung cek data.exists()
        return try {
            val data = db.collection(collectionName).document(id).get().await()
            if (data.exists()) {
                mapDocumentToRecipe(data)
            } else {
                null
            }
        } catch (exc: Exception) {
            throw Exception("Gagal mengambil detail resep: ${exc.message}")
        }
    }

    // [CREATE] Membuat resep baru
    suspend fun createRecipe(recipe: Recipe): Recipe {
        val payload = createRecipePayload(recipe)
        return try {
            val docRef = db.collection(collectionName).add(payload).await()
            recipe.copy(id = docRef.id)
        } catch (exc: Exception) {
            throw Exception("Gagal membuat resep: ${exc.message}")
        }
    }

    // [DELETE] Menghapus resep
    suspend fun deleteRecipe(id: String) {
        try {
            db.collection(collectionName).document(id).delete().await()
        } catch (exc: Exception) {
            throw Exception("Gagal menghapus resep: ${exc.message}")
        }
    }

    // [UPDATE] Memperbarui resep
    suspend fun updateRecipe(recipe: Recipe) {
        val payload = createRecipePayload(recipe)
        try {
            // Pastikan recipe.id tidak kosong sebelum update
            if (recipe.id.isEmpty()) throw IllegalArgumentException("ID resep tidak boleh kosong saat update")
            db.collection(collectionName).document(recipe.id).set(payload).await()
        } catch (exc: Exception) {
            throw Exception("Gagal memperbarui resep: ${exc.message}")
        }
    }
}