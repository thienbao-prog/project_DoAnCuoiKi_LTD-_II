package com.example.duan_ltdd.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.duan_ltdd.Entity.BinhLuan

@Dao
interface BinhLuanDao {

    @Insert
    suspend fun insertBinhLuan(binhLuan: BinhLuan)

    @Query(
        """
        SELECT * FROM BinhLuan 
        WHERE bookId = :bookid 
        ORDER BY thoigiancmt DESC
    """
    )
    suspend fun selectBinhLuanByBook(bookid: String): List<BinhLuan>

    @Delete
    suspend fun deleteBinhLuan(binhLuan: BinhLuan)

    @Query(
        """
        SELECT * FROM BinhLuan
        WHERE bookId = :bookId
        AND tenTK = :tenTK
        AND ghiChu = ''
        LIMIT 1
    """
    )
    suspend fun getDanhGiaCuaUser(
        bookId: String,
        tenTK: String
    ): BinhLuan?

}