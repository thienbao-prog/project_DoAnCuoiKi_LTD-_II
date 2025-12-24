package com.example.duan_ltdd

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.duan_ltdd.Adapter_QuanLi
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainQuanLi_Sach : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var bookDao: BookDao
    lateinit var lvDS: ListView
    lateinit var btnThem: Button
    lateinit var btnSua: Button
    lateinit var btnXoa: Button
    lateinit var btnLamMoi: Button
    lateinit var edtIdSach: EditText
    lateinit var edtTenSach: EditText
    lateinit var edtTenTacGia: EditText
    lateinit var edtNoiDung: EditText
    lateinit var edtSoTrang: EditText
    lateinit var ivHinhAnh: ImageView
    lateinit var spHinhAnh: Spinner
    lateinit var spTinhTrang: Spinner
    lateinit var edtTheLoai: EditText
    lateinit var tvBack_QuanLi_Sach: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_quan_li_sach)
        setControl()
        setEvent()
    }

    private fun setControl() {
        //gọi database, gọi BookDao để thực hiện truy vấn
        db = AppDatabase.getInstances(this)
        bookDao = db.bookDao()
        lvDS = findViewById(R.id.lvDS);
        btnThem = findViewById(R.id.btnThem)
        btnSua = findViewById(R.id.btnSua)
        btnXoa = findViewById(R.id.btnXoa)
        btnLamMoi = findViewById(R.id.btnLamMoi)
        edtIdSach = findViewById(R.id.edtIdSach)
        edtTenSach = findViewById(R.id.edtTenSach)
        edtTenTacGia = findViewById(R.id.edtTenTacGia)
        edtTheLoai = findViewById(R.id.edtTheLoai)
        edtNoiDung = findViewById(R.id.edtNoiDung)
        edtSoTrang = findViewById(R.id.edtSoTrang)
        ivHinhAnh = findViewById(R.id.ivHinhAnh)
        tvBack_QuanLi_Sach = findViewById(R.id.tvBack_QuanLi_Sach)
        spHinhAnh = findViewById(R.id.spHinhAnh)
        spTinhTrang = findViewById(R.id.spTinhTrang)
    }

    private fun setEvent() {
        capNhapDS()
        //Thêm danh sách hình ảnh
        lifecycleScope.launch(Dispatchers.IO) {
            val dsQuanLi = bookDao.getAllBook()
            if(!dsQuanLi.isEmpty())
            {
                withContext(Dispatchers.Main){
                    val dsAnhSach = dsQuanLi.map { resources.getResourceEntryName(it.hinhAnhResId) }
                    val adapterHinhAnh = ArrayAdapter(this@MainQuanLi_Sach, android.R.layout.simple_spinner_item, dsAnhSach)
                    spHinhAnh.adapter = adapterHinhAnh
                }
            }
        }
        //Thêm danh sách tình trạng
        val dsTinhTrang = listOf(
            "Còn Tiếp",
            "Đã Kết Thúc"
        )
        val adapterTinhTrang = ArrayAdapter(this, android.R.layout.simple_spinner_item, dsTinhTrang)
        spTinhTrang.adapter = adapterTinhTrang
        //Set điều kiện đổi ảnh và gán res id cho ivHinhAnh
        spHinhAnh.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val tenAnh = parent.getItemAtPosition(position).toString()
                val resID = resources.getIdentifier(tenAnh, "drawable", packageName)
                ivHinhAnh.setImageResource(resID)
                ivHinhAnh.tag = resID
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
            }
        }
        //Hiển thị dữ liệu khi nhấn cho người dùng
        lvDS.onItemClickListener =
            AdapterView.OnItemClickListener { parent, view, position, id ->
                val book = parent.getItemAtPosition(position) as Book
                edtIdSach.setText(book.id)
                edtTenSach.setText(book.tenSach)
                edtTenTacGia.setText(book.tenTacGia)
                edtNoiDung.setText(book.noidung)
                edtSoTrang.setText(book.soTrang.toString())
                edtTheLoai.setText(book.theLoai)
                ivHinhAnh.setImageResource(book.hinhAnhResId)
                val tenAnh = resources.getResourceEntryName(book.hinhAnhResId)
                val posSpinner = (spHinhAnh.adapter as ArrayAdapter<String>)
                    .getPosition(tenAnh)
                spHinhAnh.setSelection(posSpinner)
                val tinhTrangSpinner = (spTinhTrang.adapter as ArrayAdapter<String>).getPosition(book.tinhTrang)
                spTinhTrang.setSelection(tinhTrangSpinner)
            }
        //Sự kiện thêm
        btnThem.setOnClickListener {
            val check = check()
            if (check) return@setOnClickListener
            val idSach = edtIdSach.text.trim().toString()
            val tenSach = edtTenSach.text.trim().toString()
            val tenTacGia = edtTenTacGia.text.trim().toString()
            val theLoai = edtTheLoai.text.trim().toString()
            val noiDung = edtNoiDung.text.trim().toString()
            val soTrang = edtSoTrang.text.toString().trim().toInt()
            //Tag -> điểm neo, như bộ nhớ tạm
            val hinhAnhResId = ivHinhAnh.tag as? Int ?: R.drawable.dr_stone;
            val thoiDiemThem = SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
            ).format(Date())
            lifecycleScope.launch(Dispatchers.IO) {
                //Kiểm tra đã có id sách trước khi thêm
                val checkBook = bookDao.getBookById(idSach)
                if(checkBook == null){
                    val book = Book(
                        id = idSach,
                        tenSach = tenSach,
                        tenTacGia = tenTacGia,
                        theLoai = theLoai,
                        noidung = noiDung,
                        soTrang = soTrang,
                        hinhAnhResId = hinhAnhResId,
                        thoiGianDoc = 0,
                        thoiDiemDoc = "",
                        thoiDiemThem = thoiDiemThem,
                        trangThai = false,
                        theoDoi = false,
                        tinhTrang = spTinhTrang.selectedItem.toString()
                    )
                    bookDao.insertBook(book)
                    withContext(Dispatchers.Main){
                        clear()
                        capNhapDS()
                    }
                }
                else {
                    withContext(Dispatchers.Main){
                        edtIdSach.setError("Đã có id sách này")
                        edtIdSach.requestFocus()
                    }
                }

            }

        }
        //Sự kiện sửa
        btnSua.setOnClickListener {
            val check = check()
            if (check) return@setOnClickListener
            val idSach = edtIdSach.text.trim().toString()
            val tenSach = edtTenSach.text.trim().toString()
            val tenTacGia = edtTenTacGia.text.trim().toString()
            val noiDung = edtNoiDung.text.trim().toString()
            val soTrang = edtSoTrang.text.toString().trim().toInt()
            //Tag -> điểm neo, như bộ nhớ tạm
            val hinhAnhResId = ivHinhAnh.tag as? Int ?: R.drawable.dr_stone;
            val theLoai = edtTheLoai.text.trim().toString()
            val thoiDiemThem = SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
            ).format(Date())
            lifecycleScope.launch(Dispatchers.IO) {
                val book = bookDao.getBookById(idSach)
                //Kiểm tra nếu không có sách báo lỗi
                if (book == null) {
                    withContext(Dispatchers.Main){
                        edtIdSach.setError("Không tìm thấy sách có id này")
                        edtIdSach.requestFocus()
                    }
                    //trực tiếp ngắt sự kiện sửa
                    return@launch
                }
                val bookUpdate = book.copy(
                    tenSach = tenSach,
                    tenTacGia = tenTacGia,
                    noidung = noiDung,
                    theLoai = theLoai,
                    soTrang = soTrang,
                    hinhAnhResId = hinhAnhResId,
                    thoiDiemThem = thoiDiemThem,
                    tinhTrang = spTinhTrang.selectedItem.toString()
                )
                bookDao.updateBook(bookUpdate)
                withContext(Dispatchers.Main){
                    clear()
                    capNhapDS()
                }
            }
        }
        //Sự kiện sửa
        btnXoa.setOnClickListener {
            val check = check()
            if (check) return@setOnClickListener
            val idSach = edtIdSach.text.trim().toString()
            lifecycleScope.launch(Dispatchers.IO) {
                //Nếu không có id báo lỗi
                val book = bookDao.getBookById(idSach)
                if (book == null) {
                    withContext(Dispatchers.Main) {
                        edtIdSach.setError("Không tìm thấy sách có id này")
                        edtIdSach.requestFocus()
                    }
                    return@launch
                }
                bookDao.deleteBook(book)
                withContext(Dispatchers.Main){
                    clear()
                    capNhapDS()
                }
            }



        }
        //Xóa dữ liệu
        btnLamMoi.setOnClickListener {
            clear()
        }
        //Quay lại main
        tvBack_QuanLi_Sach.setOnClickListener {
            finish()
        }
    }
    //Hàm kiểm tra rỗng

    private fun check(): Boolean {
        var check = false
        var editFirst: EditText? = null
        var dsEditText = listOf<EditText>(
            edtIdSach,
            edtTheLoai,
            edtTenSach,
            edtTenTacGia,
            edtNoiDung,
            edtSoTrang
        )
        for (edt in dsEditText) {
            if (edt.text.isNullOrBlank()) {
                edt.error = "Nội dung không được để trống"
                if (check != true) editFirst = edt
                check = true
            }
        }
        editFirst?.requestFocus()
        return check;
    }
    //Hàm xóa dữ liệu edit text

    private fun clear() {
        var dsEditText =
            listOf<EditText>(edtIdSach, edtTenSach, edtTenTacGia, edtNoiDung, edtSoTrang, edtTheLoai)
        for (edt in dsEditText) {
            edt.text.clear()
        }
        spHinhAnh.setSelection(0)
        spTinhTrang.setSelection(0)
        edtIdSach.requestFocus()
    }
    //Hàm cập nhật danh sách hiển thị
    private fun capNhapDS(){
        lifecycleScope.launch(Dispatchers.IO) {
            val dsQuanLi = bookDao.getAllBook()
            if(dsQuanLi != null)
            {
                withContext(Dispatchers.Main){
                    val adapterQuanLi = Adapter_QuanLi(this@MainQuanLi_Sach, R.layout.layout_item_quan_li, dsQuanLi)
                    lvDS.adapter = adapterQuanLi
                }
            }
        }
    }


}