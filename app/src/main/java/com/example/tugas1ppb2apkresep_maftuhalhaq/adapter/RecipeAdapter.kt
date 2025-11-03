package com.example.tugas1ppb2apkresep_maftuhalhaq.adapter // Nama package sudah benar

import android.annotation.SuppressLint
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.ppb2_maftuhalhaq.entity.Recipe
// ===> PERBAIKI IMPORT ENTITY <=== // Ganti nama package di sini
import com.example.tugas1ppb2apkresep_maftuhalhaq.R
import com.example.tugas1ppb2apkresep_maftuhalhaq.RecipeDetailActivity
import com.example.tugas1ppb2apkresep_maftuhalhaq.databinding.ItemRecipeBinding

class RecipeAdapter(
    private val dataset: MutableList<Recipe>,
    private val events: RecipeItemEvents,
): RecyclerView.Adapter<RecipeAdapter.CustomViewHolder>() {

    interface RecipeItemEvents {
        fun onDelete(recipe: Recipe)
        fun onEdit(recipe: Recipe)
    }

    inner class CustomViewHolder(val view: ItemRecipeBinding) : RecyclerView.ViewHolder(view.root) {

        fun bindData(item: Recipe) {
            view.tvNamaResep.text = item.namaResep
            view.tvDeskripsiSingkat.text = item.deskripsiSingkat
            view.ivGambarResep.load(item.urlGambar) {
                crossfade(true)
                placeholder(R.drawable.ic_launcher_background) // Sesuaikan jika perlu
                error(R.drawable.ic_launcher_background)     // Sesuaikan jika perlu
            }

            val clickableViews = listOf(view.ivGambarResep, view.tvNamaResep, view.tvDeskripsiSingkat)
            clickableViews.forEach { clickable ->
                clickable.setOnClickListener {
                    Log.d("RecipeAdapter", "Mengirim ID: [${item.id}] untuk ${item.namaResep}") // Log ID
                    val context = view.root.context
                    val intent = Intent(context, RecipeDetailActivity::class.java).apply {
                        putExtra("RECIPE_ID", item.id)
                    }
                    context.startActivity(intent)
                }
            }
            view.root.setOnClickListener(null)

            view.btnEditRecipe.setOnClickListener {
                events.onEdit(item)
            }

            view.btnDeleteRecipe.setOnClickListener {
                events.onDelete(item)
            }

            view.root.setOnLongClickListener(null)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CustomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomViewHolder, position: Int) {
        holder.bindData(dataset[position])
    }

    override fun getItemCount() = dataset.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newData: List<Recipe>) {
        dataset.clear()
        dataset.addAll(newData)
        notifyDataSetChanged()
    }
}