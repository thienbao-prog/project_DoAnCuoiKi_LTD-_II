package com.example.duan_ltdd.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "user_table")
data class User(
    @PrimaryKey(autoGenerate = true) val id:Int = 0,
    var hoTen: String,
    var tenTK: String,
    var mk: String,
    var email: String,
    var sdt: String,
    var role: Boolean,
    val ngayTaoTaiKhoan: Long
): Serializable