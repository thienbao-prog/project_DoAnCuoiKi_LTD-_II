package com.example.duan_ltdd

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Adapter.Adapter_LichSuDoc
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainLichSuDoc : AppCompatActivity() {

    private lateinit var rvDanhSachSach: RecyclerView
    private lateinit var imgThoat: ImageView
    private lateinit var bookDao: BookDao
    private lateinit var adapter: Adapter_LichSuDoc

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_lich_su_doc)

        setControl()
        setEvent()
    }

    private fun setControl() {
        bookDao = AppDatabase.getInstances(this).bookDao()

        rvDanhSachSach = findViewById(R.id.rvDanhSachSach)
        imgThoat = findViewById(R.id.imgThoat)

        rvDanhSachSach.layoutManager = LinearLayoutManager(this)

        loadLichSuDoc()
        enableSwipeDelete()
    }

    private fun setEvent() {
        imgThoat.setOnClickListener {
            finish()
        }
    }

    private fun loadLichSuDoc() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dsLichSu = bookDao.getAllBookRead()

            withContext(Dispatchers.Main) {
                adapter = Adapter_LichSuDoc(
                    dsLichSu!!.toMutableList()
                ) { book ->
                    moSach(book)
                }
                rvDanhSachSach.adapter = adapter
            }
        }
    }

    private fun moSach(book: Book) {
        val time = System.currentTimeMillis()

        lifecycleScope.launch(Dispatchers.IO) {
            bookDao.updateThoiGianDoc(book.id, time)
        }

        val intent = Intent(this, MainChiTietSach::class.java)
        intent.putExtra("SACH", book)
        startActivity(intent)
    }

    private fun enableSwipeDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.adapterPosition
                val book = adapter.getItem(pos)

                lifecycleScope.launch(Dispatchers.IO) {
                    bookDao.updateThoiGianDoc(book.id, 0)
                }

                adapter.removeAt(pos)
            }
        }

        ItemTouchHelper(callback).attachToRecyclerView(rvDanhSachSach)
    }
}
