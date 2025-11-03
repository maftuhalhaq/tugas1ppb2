package com.example.ppb2_maftuhalhaq.entity

// Gunakan nilai default agar lebih aman saat mapping data dari Firestore
data class Recipe(
    val id: String = "",
    val namaResep: String = "",
    val deskripsiSingkat: String = "",
    val urlGambar: String = "",
    val bahan: String = "",
    val langkah: String = "",
    val waktuMasak: String = "",
    val porsi: String = ""
)