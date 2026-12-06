package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// Sesuai model Sequelize "Hewan" di backend (tabel katalog hewan)
data class Hewan(
    val id: Int? = null,
    val nama: String? = null,
    val jenis: String? = null,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long? = null,
    val status: String? = null
)

// Body untuk POST /hewan dan PUT /hewan/{id}
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Long,
    val status: String
)

data class HewanListResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<Hewan>? = null
)

data class HewanResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: Hewan? = null
)

data class MessageResponse(
    val success: Boolean? = null,
    val message: String? = null
)

// Nilai ENUM kolom status di database
object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
}
