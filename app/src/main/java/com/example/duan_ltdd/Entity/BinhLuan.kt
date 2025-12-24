package com.example.duan_ltdd.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "BinhLuan")
data class BinhLuan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val bookId: String,
    val tenTK: String,
    var danhGia: Double,
    var ghiChu: String,
    var thoigiancmt: Long
): Serializable