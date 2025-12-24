package com.example.duan_ltdd.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.duan_ltdd.Entity.Book

@Dao
interface BookDao{
    @Insert
    suspend fun insertBook(book: Book)

    @Insert
    suspend fun interAllBook(list: MutableList<Book>)

    @Delete
    suspend fun deleteBook(book: Book)

    @Update
    suspend fun updateBook(book: Book)

    @Query("Select * from book")
    suspend fun getAllBook(): MutableList<Book>

    @Query("Select * from book where id = :id")
    suspend fun getBookById(id: String): Book?

    @Query("Select * from book where trangThai = :trangThai")
    suspend fun getBookByTrangThai(trangThai: Boolean): MutableList<Book>?

    @Query("SELECT * FROM book WHERE theLoai = :theLoai")
    suspend fun laySachTheoPhanLoai(theLoai: String): MutableList<Book>?

    @Query("Delete from book")
    suspend fun deleteAllBook()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(Book: MutableList<Book>)

    @Query("SELECT * FROM book")
    suspend fun getAll(): MutableList<Book>

    @Query("UPDATE book SET trangThai = :trangThai, thoiGianDoc = :thoiGian WHERE id = :id")
    suspend fun updateTrangThaiDoc(id: String, trangThai: Boolean,thoiGian: Long)

    @Query("UPDATE book SET thoiGianDoc = :time WHERE id = :id")
    fun updateThoiGianDoc(id: String, time: Long)

    @Update
    suspend fun update(book: Book)

    @Query("SELECT * FROM book WHERE trangThai = :trangThai AND (:theoDoi = 0 OR theoDoi = 1)")
    suspend fun locSach(trangThai: Boolean, theoDoi: Boolean): MutableList<Book>

    @Query("SELECT * FROM book WHERE trangThai = 1 AND thoiGianDoc > 0 ORDER BY thoiGianDoc DESC")
    suspend fun getAllBookRead(): MutableList<Book>
}