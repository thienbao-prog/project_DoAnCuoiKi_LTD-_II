package com.example.duan_ltdd

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class MainTimKiem : AppCompatActivity() {
    lateinit var spTheLoai: Spinner
    lateinit var spNoiBat: Spinner
    private lateinit var edtTimSach: EditText
    private lateinit var LstDanhSach: ListView
    private lateinit var tvTapValue: TextView
    private lateinit var tvTinhTrangValue: TextView
    private lateinit var tvNgayDangValue: TextView
    private lateinit var tvTenTruyenValue: TextView
    private var truyenDangChon: Book? = null
    lateinit var db: AppDatabase
    lateinit var bookDao: BookDao
    lateinit var tvBack: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_tim_kiem)
        db = AppDatabase.getInstances(this)
        bookDao = db.bookDao()
        setControl()
        setEvent()
        lifecycleScope.launch {
            insertFromTxtIfEmpty()
            loadDataFromDB()
        }
        setupSpinnerTheLoai()
        setupSpinnerNoiBat()
        setupTimKiem()
    }

    private fun setControl() {
        spTheLoai = findViewById(R.id.spTheLoai)
        spNoiBat = findViewById(R.id.spNoiBat)
        edtTimSach = findViewById(R.id.edtTimSach)
        LstDanhSach = findViewById(R.id.LstDanhSach)
        tvTapValue = findViewById(R.id.tvTapValue)
        tvTinhTrangValue = findViewById(R.id.tvTinhTrangValue)
        tvNgayDangValue = findViewById(R.id.tvNgayDangValue)
        tvTenTruyenValue = findViewById(R.id.tvTenTruyenValue)
        tvBack = findViewById(R.id.tvBack)
    }

    //Tạo danh sách để lưu dữ liệu từ Data class Truyen
    val dsTruyen = mutableListOf<Book>()


    //Tạo dsDangHienThi để lưu lại list Truyen trong dsTruyen
    private var dsDangHienThi: List<Book> = dsTruyen


    //Hàm sự kiện tạo các item truyện lưu vào và hiện thị trên màn hình
    private fun setEvent() {
        tvBack.setOnClickListener {
            val intent = Intent(this, MainTrangChu_User::class.java)
            startActivity(intent)
        }
        //Hiện thị list item Truyen dựa vào thiết kế của layout_item_sach.xml
        LstDanhSach.setOnItemClickListener { _, _, position, _ ->
            val truyen = dsDangHienThi[position]
            showDetail(truyen)
        }
        if (dsTruyen.isNotEmpty()) {
            showDetail(dsTruyen[0])
        }
    }


    //Tạo các thể loại (itemlist) trong spinner Thể loại
    private fun setupSpinnerTheLoai() {
        val dsTheLoai = mutableListOf("<Chọn thể loại>")

        dsTheLoai.addAll(
            dsTruyen.map { it.theLoai }.distinct()
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            dsTheLoai
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spTheLoai.adapter = adapter
    }


    //Tạo các nổi bật (itemlist) trong spinner nổi bật
    private fun setupSpinnerNoiBat() {
        val dsNoiBat = listOf("<Chọn nổi bật>", "Mới nhất", "Lâu nhất")
        val adapterNoiBat = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            dsNoiBat
        )
        adapterNoiBat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spNoiBat.adapter = adapterNoiBat
    }


    //Định dạng thời gian theo ngày/tháng/năm
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())


    //Hàm chức năng tìm kiếm theo tên hoặc thể loại, nổi bật
    private fun TimKiem(dsTruyen: MutableList<Book>) {
        val tuKhoaRaw = edtTimSach.text.toString().trim()
        val tuKhoa = tuKhoaRaw.lowercase()
        val theLoaiChon = spTheLoai.selectedItem.toString()
        val noiBatChon = spNoiBat.selectedItem.toString()


        //Tìm kiếm dựa trên tên Thể loại và nổi bật
        if (tuKhoa.isEmpty() && theLoaiChon == "<Chọn thể loại>" && noiBatChon == "<Chọn nổi bật>") {
            dsDangHienThi = dsTruyen
            LstDanhSach.adapter = AdapterTruyen(this, R.layout.layout_item_truyen, dsDangHienThi)
            return
        }


        //Tạo ds lọc theo tên và thể loại
        var dsloc = dsTruyen.filter { truyen ->
            val matchTuKhoa =
                tuKhoa.isEmpty() ||
                        truyen.tenSach.lowercase().contains(tuKhoa) ||
                        truyen.tenTacGia.lowercase().contains(tuKhoa)


            val matchTheLoai =
                theLoaiChon == "<Chọn thể loại>" ||
                        truyen.theLoai == theLoaiChon


            matchTuKhoa && matchTheLoai
        }


        //Tạo ds lọc theo nổi bật và sắp xếp theo thời gian
        dsloc = when (noiBatChon) {
            "Mới nhất" -> dsloc.sortedByDescending { it.id }
            "Lâu nhất" -> dsloc.sortedBy { it.id }
            else -> dsloc
        }




        dsDangHienThi = dsloc
        LstDanhSach.adapter = AdapterTruyen(this, R.layout.layout_item_truyen, dsDangHienThi)
    }


    // Người dùng nhấn vào icon tìm kiếm nằm bên phải EditText
    private fun setupTimKiem() {
        edtTimSach.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER
                        && event.action == KeyEvent.ACTION_DOWN)
            ) {
                TimKiem(dsTruyen)
                true
            } else {
                false
            }
        }


        edtTimSach.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val drawableRight = 2
                val drawable = edtTimSach.compoundDrawables[drawableRight]
                if (drawable != null &&
                    event.rawX >= (edtTimSach.right - drawable.bounds.width())
                ) {
                    TimKiem(dsTruyen)
                    return@setOnTouchListener true
                }
            }
            false
        }
    }

    private suspend fun insertFromTxtIfEmpty() {
        if (bookDao.getAll().isNotEmpty()) return

        val list = mutableListOf<Book>()

        assets.open("danhSach.txt").bufferedReader().useLines { lines ->
            lines.forEach { line ->
                val parts = line.split("|")
                val trangthai = parts[10].trim().equals("Đã đọc", ignoreCase = true)
                if (parts.size >= 9) {
                    list.add(
                        Book(
                            id = parts[0],
                            tenSach = parts[1],
                            tenTacGia = parts[2],
                            theLoai = parts[3],
                            noidung = parts[4],
                            soTrang = parts[5].toInt(),
                            hinhAnhResId = resources.getIdentifier(
                                parts[6],
                                "drawable",
                                packageName
                            ),
                            thoiDiemThem = parts[7],
                            thoiDiemDoc = parts[8],
                            thoiGianDoc = parts[9].toLong(),
                            trangThai = trangthai,
                            theoDoi = false,
                            tinhTrang = parts[11]
                        )
                    )
                }
            }
        }

        bookDao.insertAll(list)
    }
    //Hàm hiện thị thông tin trong class Data Truyen lên 1 TextView
    private fun showDetail(book: Book) {
        truyenDangChon = book


        tvTapValue.text = book.soTrang.toString()
        tvTinhTrangValue.text = book.tinhTrang
        tvNgayDangValue.text = book.thoiDiemThem
        tvTenTruyenValue.text = book.tenSach
    }

    private fun loadDataFromDB() {
        lifecycleScope.launch {
            val dataFromDB = bookDao.getAll()
            dsTruyen.clear()
            dsTruyen.addAll(
                dataFromDB.map {
                    Book(
                        id = it.id,
                        hinhAnhResId = it.hinhAnhResId,
                        tenSach = it.tenSach,
                        tenTacGia = it.tenTacGia,
                        theLoai = it.theLoai,
                        soTrang = it.soTrang,
                        tinhTrang = it.tinhTrang,
                        thoiDiemThem = it.thoiDiemThem,
                        noidung = it.noidung,
                        trangThai = it.trangThai,
                        thoiDiemDoc = it.thoiDiemDoc,
                        thoiGianDoc = it.thoiGianDoc,
                        theoDoi = it.theoDoi
                    )
                }
            )

            dsDangHienThi = dsTruyen
            LstDanhSach.adapter =
                AdapterTruyen(this@MainTimKiem, R.layout.layout_item_truyen, dsDangHienThi)

            setupSpinnerTheLoai()

            if (dsTruyen.isNotEmpty()) {
                showDetail(dsTruyen[0])
            }
        }
    }
}

