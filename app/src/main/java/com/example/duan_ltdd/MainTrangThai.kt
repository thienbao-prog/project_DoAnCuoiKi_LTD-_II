package com.example.duan_ltdd

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Adapter.Adapter_TrangThai
import com.example.duan_ltdd.Database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainTrangThai : AppCompatActivity() {

    lateinit var rvSach: RecyclerView
    lateinit var btnChuaDoc: Button
    lateinit var btnDaDoc: Button
    lateinit var cbTheoDoi: CheckBox
    lateinit var imgThoat: ImageView

    var dangLocDaDoc = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_trang_thai)

        setControl()
        setEvent()
    }

    private fun setControl() {
        rvSach = findViewById(R.id.rvSach)
        btnChuaDoc = findViewById(R.id.btnChuaDoc)
        btnDaDoc = findViewById(R.id.btnDaDoc)
        cbTheoDoi = findViewById(R.id.cbTheoDoi)
        imgThoat = findViewById(R.id.imgThoat)

        rvSach.layoutManager = LinearLayoutManager(this)

        capNhatTrangThaiButton()
        loadData()
    }

    private fun setEvent() {

        btnChuaDoc.setOnClickListener {
            dangLocDaDoc = false
            capNhatTrangThaiButton()
            loadData()
        }

        btnDaDoc.setOnClickListener {
            dangLocDaDoc = true
            capNhatTrangThaiButton()
            loadData()
        }

        cbTheoDoi.setOnCheckedChangeListener { _, _ ->
            loadData()
        }

        imgThoat.setOnClickListener {
            finish()
        }
    }

    private fun capNhatTrangThaiButton() {
        if (dangLocDaDoc) {
            // Đã đọc đang được chọn
            btnDaDoc.setBackgroundResource(R.drawable.btn_right_rainbow)
            btnChuaDoc.setBackgroundResource(R.color.sach_khong_duoc_chon_bg)
        } else {
            // Chưa đọc đang được chọn
            btnChuaDoc.setBackgroundResource(R.drawable.btn_left_rainbow)
            btnDaDoc.setBackgroundResource(R.color.sach_khong_duoc_chon_bg)
        }
    }

    private fun loadData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dao = AppDatabase.getInstances(this@MainTrangThai).bookDao()

            val ds = dao.locSach(
                trangThai = dangLocDaDoc,
                theoDoi = cbTheoDoi.isChecked
            )

            withContext(Dispatchers.Main) {
                rvSach.adapter = Adapter_TrangThai(ds) { book ->
                    val i = Intent(this@MainTrangThai, MainChiTietSach::class.java)
                    i.putExtra("SACH", book)
                    startActivity(i)
                }
            }
        }
    }
}
