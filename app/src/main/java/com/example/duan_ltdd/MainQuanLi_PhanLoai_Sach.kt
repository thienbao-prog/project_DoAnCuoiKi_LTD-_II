package com.example.duan_ltdd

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
import androidx.lifecycle.lifecycleScope
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainQuanLi_PhanLoai_Sach : AppCompatActivity() {
    lateinit var sp_PL_PhanLoai: Spinner
    lateinit var sp_PL_TinhTrang: Spinner
    lateinit var sp_PL_HinhAnh: Spinner
    lateinit var edtId_PL_Sach: EditText
    lateinit var edt_PL_TenSach: EditText
    lateinit var edtTenTacGia_PL: EditText
    lateinit var edt_PL_SoTrang: EditText
    lateinit var edt_PL_NoiDung: EditText
    lateinit var btn_PL_Them: Button
    lateinit var btn_PL_Xoa: Button
    lateinit var btn_PL_Sua: Button
    lateinit var btn_PL_LamMoi: Button
    lateinit var btnBack_QuanLi_PL_Sach: Button
    lateinit var iv_PL_HinhAnh: ImageView
    lateinit var lvDS_PL_Sach: ListView
    private lateinit var db: AppDatabase
    private lateinit var bookDao: BookDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_quan_li_phan_loai_sach)
        setControl()
        setEvent()
    }
    //Ánh xạ
    fun setControl() {
        db = AppDatabase.getInstances(this)
        bookDao = db.bookDao()
        sp_PL_PhanLoai = findViewById(R.id.sp_PL_PhanLoai)
        sp_PL_TinhTrang = findViewById(R.id.sp_PL_TinhTrang)
        sp_PL_HinhAnh = findViewById(R.id.sp_PL_HinhAnh)
        edtId_PL_Sach = findViewById(R.id.edtId_PL_Sach)
        edt_PL_TenSach = findViewById(R.id.edt_PL_TenSach)
        edtTenTacGia_PL = findViewById(R.id.edtTenTacGia_PL)
        edt_PL_SoTrang = findViewById(R.id.edt_PL_SoTrang)
        edt_PL_NoiDung = findViewById(R.id.edt_PL_NoiDung)
        btn_PL_Them = findViewById(R.id.btn_PL_Them)
        btn_PL_Xoa = findViewById(R.id.btn_PL_Xoa)
        btn_PL_Sua = findViewById(R.id.btn_PL_Sua)
        btnBack_QuanLi_PL_Sach = findViewById(R.id.btnBack_QuanLi_PL_Sach)
        btn_PL_LamMoi = findViewById(R.id.btn_PL_LamMoi)
        iv_PL_HinhAnh = findViewById(R.id.iv_PL_HinhAnh)
        lvDS_PL_Sach = findViewById(R.id.lvDS_PL_Sach)
    }

    // Tạo sự kiện
    fun setEvent() {
        //Lấy danh sách thể loại
        capNhatTheLoai()
        //Lấy danh sách tên hình ảnh
        lifecycleScope.launch(Dispatchers.IO) {
            val dsQuanLi = bookDao.getAllBook()
            if (!dsQuanLi.isEmpty()) {
                withContext(Dispatchers.Main) {
                    val dsAnhSach = dsQuanLi.map { resources.getResourceEntryName(it.hinhAnhResId) }.distinct().toMutableList()
                    val adapterHinhAnh = ArrayAdapter(
                        this@MainQuanLi_PhanLoai_Sach,
                        android.R.layout.simple_spinner_item,
                        dsAnhSach
                    )
                    sp_PL_HinhAnh.adapter = adapterHinhAnh
                }
            }
        }
        //Tạo danh sách tình trạng
        val dsTinhTrang = listOf(
            "Còn Tiếp",
            "Đã Kết Thúc"
        )
        val adapterTinhTrang = ArrayAdapter(this, android.R.layout.simple_spinner_item, dsTinhTrang)
        sp_PL_TinhTrang.adapter = adapterTinhTrang
        //Tạo sự kiện đổi hình ảnh, gắn res id lên tag
        sp_PL_HinhAnh.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val tenAnh = parent.getItemAtPosition(position).toString()
                val resID = resources.getIdentifier(tenAnh, "drawable", packageName)
                iv_PL_HinhAnh.setImageResource(resID)
                iv_PL_HinhAnh.tag = resID
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
            }
        }
        //Tạo sự kiện đổi danh sách theo thể loại
        sp_PL_PhanLoai.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    capNhapDS()
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
        //Hiện dữ liệu lên cho người dùng khi nhấn
        lvDS_PL_Sach.onItemClickListener =
            AdapterView.OnItemClickListener { parent, view, position, id ->
                val book = parent.getItemAtPosition(position) as Book
                edtId_PL_Sach.setText(book.id)
                edt_PL_TenSach.setText(book.tenSach)
                edtTenTacGia_PL.setText(book.tenTacGia)
                edt_PL_NoiDung.setText(book.noidung)
                edt_PL_SoTrang.setText(book.soTrang.toString())
                val theloai = (sp_PL_PhanLoai.adapter as ArrayAdapter<String>)
                    .getPosition(book.theLoai)
                sp_PL_PhanLoai.setSelection(theloai)
                iv_PL_HinhAnh.setImageResource(book.hinhAnhResId)
                val tenAnh = resources.getResourceEntryName(book.hinhAnhResId)
                val hinhAnhSpinner = (sp_PL_HinhAnh.adapter as ArrayAdapter<String>)
                    .getPosition(tenAnh)
                sp_PL_HinhAnh.setSelection(hinhAnhSpinner)
                val tinhTrangSpinner =
                    (sp_PL_TinhTrang.adapter as ArrayAdapter<String>).getPosition(book.tinhTrang)
                sp_PL_TinhTrang.setSelection(tinhTrangSpinner)
            }
        //Sự kiện thêm
        btn_PL_Them.setOnClickListener {
            val check = check()
            if (check) return@setOnClickListener
            val idSach = edtId_PL_Sach.text.trim().toString()
            val tenSach = edt_PL_TenSach.text.trim().toString()
            val tenTacGia = edtTenTacGia_PL.text.trim().toString()
            val theLoai = sp_PL_PhanLoai.selectedItem.toString()
            val noiDung = edt_PL_NoiDung.text.trim().toString()
            //Tag -> điểm neo, như bộ nhớ tạm
            val soTrang = edt_PL_SoTrang.text.toString().trim().toInt()
            val hinhAnhResId = iv_PL_HinhAnh.tag as? Int ?: R.drawable.dr_stone;
            val thoiDiemThem = SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
            ).format(Date())
            lifecycleScope.launch(Dispatchers.IO) {
                //Kiểm tra nếu chưa có id thì thêm
                val checkBook = bookDao.getBookById(idSach)
                if(checkBook == null)
                {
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
                        tinhTrang = sp_PL_TinhTrang.selectedItem.toString()
                    )
                    bookDao.insertBook(book)
                    withContext(Dispatchers.Main){
                        clear()
                        capNhapDS()
                    }
                }
                else {
                    withContext(Dispatchers.Main){
                        edtId_PL_Sach.setError("Id không được trùng")
                        edtId_PL_Sach.requestFocus()
                    }
                }
            }
        }
        //Sự kiện sửa
        btn_PL_Sua.setOnClickListener {
            val check = check()
            if (check) return@setOnClickListener
            val idSach = edtId_PL_Sach.text.trim().toString()
            val tenSach = edt_PL_TenSach.text.trim().toString()
            val tenTacGia = edtTenTacGia_PL.text.trim().toString()
            val noiDung = edt_PL_NoiDung.text.trim().toString()
            val soTrang = edt_PL_SoTrang.text.toString().trim().toInt()
            //Tag -> điểm neo, như bộ nhớ tạm
            val hinhAnhResId = iv_PL_HinhAnh.tag as? Int ?: R.drawable.dr_stone;
            val theLoai = sp_PL_PhanLoai.selectedItem.toString()
            val thoiDiemThem = SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
            ).format(Date())
            lifecycleScope.launch(Dispatchers.IO) {
                val book = bookDao.getBookById(idSach)
                //Kiểm tra nếu không có id sách thì báo lỗi
                if (book == null) {
                    withContext(Dispatchers.Main) {
                        edtId_PL_Sach.setError("Không tìm thấy sách có id này")
                        edtId_PL_Sach.requestFocus()
                    }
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
                    tinhTrang = sp_PL_TinhTrang.selectedItem.toString()
                )
                bookDao.updateBook(bookUpdate)
                withContext(Dispatchers.Main){
                    clear()
                    capNhapDS()
                }
            }
        }
        //Sự kiện xóa
        btn_PL_Xoa.setOnClickListener {
            val check = check()
            if (check) return@setOnClickListener
            val idSach = edtId_PL_Sach.text.trim().toString()
            lifecycleScope.launch(Dispatchers.IO) {
                val book = bookDao.getBookById(idSach)
                //Kiểm tra nếu không tìm thấy id sách này thì báo lỗi
                if (book == null) {
                    withContext(Dispatchers.Main) {
                        edtId_PL_Sach.setError("Không tìm thấy sách có id này")
                        edtId_PL_Sach.requestFocus()
                    }
                    return@launch
                }
                bookDao.deleteBook(book)
                withContext(Dispatchers.Main) {
                    clear()
                    capNhapDS()
                }
            }


        }
        //Làm mới danh sách
        btn_PL_LamMoi.setOnClickListener {
            clear()
        }
        //Quay lại main
        btnBack_QuanLi_PL_Sach.setOnClickListener {
            finish()
        }
    }

    //Truy vấn lấy danh sách thể loại
    private fun capNhatTheLoai() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dsSach = bookDao.getAllBook()
            withContext(Dispatchers.Main) {
                var dsPhanLoai = dsSach.map { it.theLoai }.distinct()
                val adapterTheLoai = ArrayAdapter(
                    this@MainQuanLi_PhanLoai_Sach,
                    android.R.layout.simple_spinner_item,
                    dsPhanLoai
                )
                sp_PL_PhanLoai.adapter = adapterTheLoai
            }
        }
    }

    //Cập nhật danh sách hiển thị
    private fun capNhapDS() {
        lifecycleScope.launch(Dispatchers.IO) {
            var phanLoai = sp_PL_PhanLoai.selectedItem?.toString() ?: return@launch
            val dsQuanLi = bookDao.laySachTheoPhanLoai(phanLoai)
            runOnUiThread {
                if (!dsQuanLi.isNullOrEmpty()) {
                    lvDS_PL_Sach.adapter = Adapter_QuanLi(
                        this@MainQuanLi_PhanLoai_Sach,
                        R.layout.layout_item_quan_li,
                        dsQuanLi
                    )
                } else {
                    lvDS_PL_Sach.adapter = null
                }
            }
        }
    }

    //Kiểm tra dữ liệu rỗng
    private fun check(): Boolean {
        var check = false
        var editFirst: EditText? = null
        var dsEditText =
            listOf<EditText>(
                edtId_PL_Sach,
                edt_PL_TenSach,
                edtTenTacGia_PL,
                edt_PL_SoTrang,
                edt_PL_NoiDung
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

    //Xóa dữ liệu
    private fun clear() {
        var dsEditText =
            listOf<EditText>(
                edtId_PL_Sach,
                edt_PL_TenSach,
                edtTenTacGia_PL,
                edt_PL_SoTrang,
                edt_PL_NoiDung
            )
        for (edt in dsEditText) {
            edt.text.clear()
        }
        sp_PL_HinhAnh.setSelection(0)
        sp_PL_TinhTrang.setSelection(0)
        edtId_PL_Sach.requestFocus()
    }

}