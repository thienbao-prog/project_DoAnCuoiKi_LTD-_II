package com.example.duan_ltdd.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "book")
data class Book(
    @PrimaryKey
    val id: String,
    var tenSach: String,
    var tenTacGia: String,
    var theLoai: String,
    var noidung: String,
    var soTrang: Int,
    var hinhAnhResId: Int,
    var thoiDiemThem: String,
    var thoiDiemDoc: String,
    var thoiGianDoc: Long,
    var trangThai: Boolean,
    var theoDoi: Boolean,
    val tinhTrang: String
): Serializable