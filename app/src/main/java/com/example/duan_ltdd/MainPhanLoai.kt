package com.example.duan_ltdd

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.duan_ltdd.Adapter.Adapter_PhanLoai
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainPhanLoai : AppCompatActivity() {
    lateinit var lvDS: ListView
    lateinit var btnSapXep: Button
    lateinit var btnTim: Button
    lateinit var btnBack: Button
    lateinit var edtTim: EditText
    lateinit var tvTieuDeTong: TextView
    lateinit var tvSoLuong: TextView
    lateinit var tvTangGiam: TextView
    val buttons: MutableList<Button> = mutableListOf()
    var tangDan = true
    var dsSach = mutableListOf<Book>()
    lateinit var db: AppDatabase
    lateinit var bookDao: BookDao
    lateinit var llPhanLoai: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_phan_loai)
        setControl()
        setEvent()
    }

    private fun setControl() {
        lvDS = findViewById(R.id.lvDS)
        btnSapXep = findViewById(R.id.btnSapXep)
        btnTim = findViewById(R.id.btnTim)
        btnBack = findViewById(R.id.btnBack)
        edtTim = findViewById(R.id.edtTim)
        tvTieuDeTong = findViewById(R.id.tvTieuDeTong)
        tvTangGiam = findViewById(R.id.tvTangGiam)
        tvSoLuong = findViewById(R.id.tvSoLuong)
        llPhanLoai = findViewById(R.id.llPhanLoai)
    }

    private fun onClickSach(item: Book) {
        val intent = Intent(this, MainChiTietSach::class.java)
        intent.putExtra("SACH", item)
        startActivity(intent)
    }

    private fun updateButtonColors(clickedButton: Button) {
        buttons.forEach { button ->
            val btnTatCa = buttons.first { it.text == "Tất cả" }
            if (button == clickedButton) {
                if (button.text.toString().lowercase() == btnTatCa.text.toString().lowercase())
                    button.setBackgroundColor(Color.parseColor("#D7BDE2"))
                else
                    button.setBackgroundColor(Color.parseColor("#F3E88E"))
            } else {
                if (button.text.toString().lowercase() == btnTatCa.text.toString().lowercase())
                    button.setBackgroundColor(Color.parseColor("#D7BDE2"))
                else
                    button.setBackgroundColor(Color.parseColor("#C4DDF1"))
            }
        }
    }

    private fun sapXep(clickedButton: Button, dsPhanLoai: List<Book>) {
        btnSapXep.setOnClickListener {
            var dsLoc = dsPhanLoai.filter {
                it.theLoai.lowercase() == clickedButton.text.toString().lowercase()
            }
            if (dsLoc.isEmpty())
                dsLoc = dsPhanLoai.sortedBy { it.tenSach.lowercase() }
            if (tangDan) {
                dsLoc = dsLoc.sortedBy { it.tenSach.lowercase() }
                tvTangGiam.text = "Tăng dần"
            } else {
                dsLoc = dsLoc.sortedByDescending { it.tenSach.lowercase() }
                tvTangGiam.text = "Giảm dần"
            }
            tangDan = !tangDan
            lvDS.adapter = Adapter_PhanLoai(this, R.layout.layout_item_sach_phanloai, dsLoc)
        }
    }

    private fun timKiem(clickedButton: Button, ds: List<Book>) {
        btnTim.setOnClickListener {
            val tuKhoa = edtTim.text.toString().lowercase().trim()
            var dsLoc = ds.filter {
                it.tenSach.lowercase()
                    .contains(tuKhoa) && it.theLoai.lowercase() == clickedButton.text.toString()
                    .lowercase()
            }
            if (dsLoc.isEmpty())
                dsLoc = ds.filter { it.tenSach.lowercase().contains(tuKhoa) }
            lvDS.adapter = Adapter_PhanLoai(this, R.layout.layout_item_sach_phanloai, dsLoc)
            tvTieuDeTong.text = "Số lượng sách tìm được: "
            tvSoLuong.text = dsLoc.size.toString()
        }
    }

    private fun setEvent() {
        db = AppDatabase.getInstances(this)
        bookDao = db.bookDao()
        var dsLoc: List<Book>
        lifecycleScope.launch {
            dsSach = bookDao.getAllBook()
            val dsTheLoai = withContext(Dispatchers.IO) {
                bookDao.getAllBook().map { it.theLoai }.distinct()
            }
            llPhanLoai.removeAllViews()
            val btnAll =
                layoutInflater.inflate(R.layout.layout_btn_all, llPhanLoai, false) as Button
            btnAll.text = "Tất cả"
            buttons.add(btnAll)
            llPhanLoai.addView(btnAll)
            for (theLoai in dsTheLoai) {
                val btn =
                    layoutInflater.inflate(R.layout.layout_btn_all, llPhanLoai, false) as Button
                btn.text = theLoai
                btn.setBackgroundColor(Color.parseColor("#C4DDF1"))
                btn.textSize = 14f
                btn.maxLines = 1
                btn.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.item_button,
                    0,
                    0,
                    0
                )
                llPhanLoai.addView(btn)
                buttons.add(btn)
            }
            //Load danh sách theo thể loại
            lvDS.adapter =
                Adapter_PhanLoai(this@MainPhanLoai, R.layout.layout_item_sach_phanloai, dsSach)
            lvDS.setOnItemClickListener { parent, view, position, id ->
                val book = parent.getItemAtPosition(position) as Book
                onClickSach(book)
            }
            tvTieuDeTong.text = "Tổng sách hiện có: "
            tvSoLuong.text = dsSach.size.toString()
            buttons.forEach { button ->
                button.setOnClickListener {
                    tvTangGiam.text = "Asc/Desc"
                    updateButtonColors(button)
                    val btnTatCa = buttons.first { it.text == "Tất cả" }
                    if (button.text.toString().lowercase() == btnTatCa.text.toString()
                            .lowercase()
                    ) {
                        dsLoc = dsSach
                        lvDS.adapter = Adapter_PhanLoai(
                            this@MainPhanLoai,
                            R.layout.layout_item_sach_phanloai,
                            dsLoc
                        )
                        tvTieuDeTong.text = "Tổng sách hiện có: "
                        tvSoLuong.text = dsSach.size.toString()
                    } else {
                        dsLoc =
                            dsSach.filter {
                                it.theLoai.lowercase() == button.text.toString().lowercase()
                            }
                        lvDS.adapter = Adapter_PhanLoai(
                            this@MainPhanLoai,
                            R.layout.layout_item_sach_phanloai,
                            dsLoc
                        )
                        tvTieuDeTong.text = "Số sách loại [${button.text}]: "
                        tvSoLuong.text = dsLoc.size.toString()
                    }
                    sapXep(button, dsLoc)
                    timKiem(button, dsLoc)
                }
            }
        }
        btnBack.setOnClickListener {
            val intent = Intent(this@MainPhanLoai, MainTrangChu_User::class.java)
            startActivity(intent)
        }
    }
}