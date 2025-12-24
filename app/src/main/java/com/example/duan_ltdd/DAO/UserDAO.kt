package com.example.duan_ltdd.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.duan_ltdd.Entity.User

@Dao
interface UserDAO {

    @Query("SELECT COUNT(*) FROM user_table WHERE tenTK = :tenTK")
    suspend fun checkUsername(tenTK: String): Int

    @Insert
    suspend fun insert(user: User)

    @Query("SELECT * FROM user_table")
    suspend fun getAllUsers(): List<User>

    @Update
    suspend fun update(user: User)

    @Delete
    suspend fun delete(user: User)

    @Query("SELECT * FROM user_table where tenTK == 'admin'")
    suspend fun kiemTraAdmin(): User?

    @Query ("SELECT role FROM user_table WHERE tenTK = :username AND mk = :password LIMIT 1")
    suspend fun layRole(username: String, password: String):Boolean?

    @Query("SELECT * FROM user_table WHERE id = :id LIMIT 1")
    fun getUserById(id: Int): User?

    @Query("SELECT * FROM user_table WHERE tenTK = :tk AND mk = :mk AND role = :role LIMIT 1")
    suspend fun login(tk: String, mk: String, role: Boolean): User?

    @Query("SELECT * FROM user_table WHERE tenTK = :tk AND sdt = :sdt LIMIT 1")
    suspend fun layLaiMatKhau(tk: String, sdt: String): User?
}
