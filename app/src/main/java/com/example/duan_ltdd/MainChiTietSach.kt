package com.example.duan_ltdd

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.BinhLuan
import com.example.duan_ltdd.Entity.Book

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainChiTietSach : AppCompatActivity() {
    lateinit var imvHinh: ImageView
    lateinit var tvTenSach: TextView
    lateinit var tvTenTacGia: TextView
    lateinit var tvNgayDang: TextView
    lateinit var tvSoTap: TextView
    lateinit var tvNoiDung: TextView
    lateinit var imgThoat: ImageView
    lateinit var btnNoidung: Button
    lateinit var btnBinhLuan: Button
    lateinit var layoutBinhLuan: LinearLayout
    lateinit var edtCmt: EditText
    lateinit var btnGui: Button
    lateinit var layoutDanhSachCmt: LinearLayout
    lateinit var ratingBarSach: RatingBar
    lateinit var tvDanhGia: TextView
    var tenTKDangNhap: String = ""
    var role: Boolean = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_chi_tiet)
        setcontrol()
        setEvent()
    }

    fun setcontrol() {

        imvHinh = findViewById(R.id.imvHinh)
        tvTenSach = findViewById(R.id.tvTenSach)
        tvTenTacGia = findViewById(R.id.tvTenTacGia)
        tvNgayDang = findViewById(R.id.tvNgayDang)
        tvSoTap = findViewById(R.id.tvSoTap)
        tvNoiDung = findViewById(R.id.tvNoiDung)
        imgThoat = findViewById(R.id.imgThoat)
        btnNoidung = findViewById(R.id.btnNoiDung)
        btnBinhLuan = findViewById(R.id.btnBinhLuan)
        layoutBinhLuan = findViewById(R.id.layoutBinhLuan)
        edtCmt = findViewById(R.id.edtCmt)
        btnGui = findViewById(R.id.btnGui)
        layoutDanhSachCmt = findViewById(R.id.layoutDanhSachCmt)
        ratingBarSach = findViewById(R.id.ratingBarSach)
        tvDanhGia = findViewById(R.id.tvDanhGia)


    }

    private fun loadDanhGiaUser(bookId: String) {
        lifecycleScope.launch {
            val binhLuan = AppDatabase.getInstances(this@MainChiTietSach)
                .binhLuanDao()
                .getDanhGiaCuaUser(bookId, tenTKDangNhap)

            withContext(Dispatchers.Main) {
                if (binhLuan != null) {
                    ratingBarSach.rating = binhLuan.danhGia.toFloat()
                    tvDanhGia.text = String.format("%.1f/5", binhLuan.danhGia)
                } else {
                    // mặc định khi user chưa đánh
                    ratingBarSach.rating = 5f
                    tvDanhGia.text = "5/5"
                }
            }
        }
    }


    private fun addCommentToLayout(cmt: BinhLuan) {
        val view = layoutInflater.inflate(R.layout.layout_binhluan, null)

        val tvTen = view.findViewById<TextView>(R.id.tvTenNguoiDung)
        val tvNoiDung = view.findViewById<TextView>(R.id.tvNoiDungCmt)
        val tvTime = view.findViewById<TextView>(R.id.tvThoiGian)
        val imgXoa = view.findViewById<ImageView>(R.id.imgXoa)

        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())

        tvTen.text =
            if (cmt.tenTK.trim() == tenTKDangNhap.trim()) "Bạn" else cmt.tenTK

        tvNoiDung.text = cmt.ghiChu
        tvTime.text = sdf.format(Date(cmt.thoigiancmt))

        // chỉ cho xóa comment của mình
        if (cmt.tenTK.trim() == tenTKDangNhap.trim()) {
            imgXoa.visibility = View.VISIBLE
            imgXoa.setOnClickListener {
                lifecycleScope.launch {
                    AppDatabase.getInstances(this@MainChiTietSach)
                        .binhLuanDao()
                        .deleteBinhLuan(cmt)
                    withContext(Dispatchers.Main) {
                        loadComments(cmt.bookId)
                    }
                }
            }
        } else {
            imgXoa.visibility = View.GONE
        }

        // chỉ cho xóa comment của mình
        if (cmt.tenTK.trim() == tenTKDangNhap.trim()) {
            imgXoa.visibility = View.VISIBLE
            imgXoa.setOnClickListener {
                lifecycleScope.launch {
                    AppDatabase.getInstances(this@MainChiTietSach)
                        .binhLuanDao()
                        .deleteBinhLuan(cmt)

                    withContext(Dispatchers.Main) {
                        loadComments(cmt.bookId)
                    }
                }
            }
        } else {
            imgXoa.visibility = View.GONE
        }

        layoutDanhSachCmt.addView(view)
    }

    private fun loadComments(bookId: String) {
        lifecycleScope.launch {
            val listCmt = AppDatabase.getInstances(this@MainChiTietSach)
                .binhLuanDao()
                .selectBinhLuanByBook(bookId)

            withContext(Dispatchers.Main) {
                layoutDanhSachCmt.removeAllViews()

                for (cmt in listCmt) {
                    if (cmt.ghiChu.isNotBlank()) {
                        addCommentToLayout(cmt)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        tenTKDangNhap = pref.getString("NAME", "").toString()
        role = pref.getBoolean("ROLE", false)
        val sach = intent.getSerializableExtra("SACH") as? Book
        sach?.let {
            loadComments(it.id)
            loadDanhGiaUser(it.id)
        }
    }

    fun setEvent() {
        val sach =
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                intent.getSerializableExtra("SACH", Book::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra("SACH") as? Book
            }

        if (sach == null) {
            Toast.makeText(this, "Không nhận được dữ liệu sách", Toast.LENGTH_SHORT).show()
            finish()
            return
        }


        if (sach.hinhAnhResId != 0) {
            imvHinh.setImageResource(sach.hinhAnhResId)
        }
        tvTenSach.text = sach.tenSach
        tvNgayDang.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            .format(Date(sach.thoiGianDoc))
        tvSoTap.text = sach.soTrang.toString()
        tvNoiDung.text = sach.noidung.replace(". ", ".\n \t")
        tvNoiDung.movementMethod = ScrollingMovementMethod()
        imgThoat.setOnClickListener {
            finish()
        }
        btnNoidung.setOnClickListener {
            tvNoiDung.visibility = View.VISIBLE
            layoutBinhLuan.visibility = View.GONE
        }

        btnBinhLuan.setOnClickListener {
            tvNoiDung.visibility = View.GONE
            layoutBinhLuan.visibility = View.VISIBLE
        }
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        btnGui.setOnClickListener {
            val noiDung = edtCmt.text.toString().trim()

            if (noiDung.isEmpty()) {
                Toast.makeText(this, "memaybeo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Inflate layout comment
            val binhLuan = BinhLuan(
                bookId = sach.id,
                tenTK = tenTKDangNhap,
                danhGia = 0.0,
                ghiChu = noiDung,
                thoigiancmt = System.currentTimeMillis()
            )

            lifecycleScope.launch {
                AppDatabase.getInstances(this@MainChiTietSach)
                    .binhLuanDao()
                    .insertBinhLuan(binhLuan)

                withContext(Dispatchers.Main) {
                    edtCmt.setText("")
                    loadComments(sach.id)
                }
            }
        }

        ratingBarSach.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (!fromUser) return@setOnRatingBarChangeListener

            tvDanhGia.text = String.format("%.1f/5", rating)

            val sach =
                intent.getSerializableExtra("SACH") as? Book ?: return@setOnRatingBarChangeListener

            lifecycleScope.launch {
                val dao = AppDatabase.getInstances(this@MainChiTietSach).binhLuanDao()
                val old = dao.getDanhGiaCuaUser(sach.id, tenTKDangNhap)

                if (old != null) {
                    // Update rating cũ
                    dao.deleteBinhLuan(old)
                }

                val newCmt = BinhLuan(
                    bookId = sach.id,
                    tenTK = tenTKDangNhap,
                    danhGia = rating.toDouble(),
                    ghiChu = "",
                    thoigiancmt = System.currentTimeMillis()
                )
                dao.insertBinhLuan(newCmt)
            }
        }

    }
}