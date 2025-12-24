package com.example.duan_ltdd

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Adapter.Adapter_TrangChu
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Entity.Book
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainTrangChu_User : AppCompatActivity() {
    lateinit var imgHinh_SDD: ImageView
    lateinit var tvTenSach_SDD: TextView
    lateinit var tvNoiDung_SDD: TextView
    lateinit var tvSoTrang_SDD: TextView
    lateinit var pbTienDo: ProgressBar
    lateinit var tvTienDo: TextView
    lateinit var tvSachChuaDoc: TextView
    lateinit var tvDaDoc: TextView
    lateinit var tvTongSach: TextView
    lateinit var tvThoiGianDoc: TextView
    lateinit var btnTTUser: Button
    lateinit var btnTim: Button
    lateinit var btnPhanLoai: Button
    lateinit var btnLichSuDoc: Button
    lateinit var btnQuanTri: Button
    lateinit var btnDanhGia: Button
    lateinit var btnDocTiep: Button
    lateinit var rvSach_KKD: RecyclerView
    lateinit var rvSach_MCN: RecyclerView
    lateinit var rvSach_DDQ: RecyclerView
    var dsSach = mutableListOf<Book>()
    lateinit var buttons: List<Button>
    lateinit var db: AppDatabase
    lateinit var bookDao: BookDao
    lateinit var drawer: DrawerLayout
    lateinit var imvMenu: ImageView
    lateinit var navView: NavigationView
    private var role: Boolean = false
    private var name: String = ""
    private var idBook: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_trang_chu_user)
        setControl()
        setEvent()
    }

    fun docDanhSachTuAssets(
        context: Context,
        tenFile: String = "danhSach.txt"
    ): MutableList<Book> {
        val ds = mutableListOf<Book>()
        try {
            context.assets.open(tenFile).bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    if (line.isBlank()) return@forEach
                    val parts = line.split("|")
                    val trangthai = parts[10].trim().equals("Đã đọc", ignoreCase = true)
                    val book = Book(
                        id = parts[0],
                        tenSach = parts[1],
                        tenTacGia = parts[2],
                        theLoai = parts[3],
                        noidung = parts[4],
                        soTrang = parts[5].toInt(),
                        hinhAnhResId = resources.getIdentifier(parts[6], "drawable", packageName),
                        thoiDiemThem = parts[7],
                        thoiDiemDoc = parts[8],
                        thoiGianDoc = parts[9].toLong(),
                        trangThai = trangthai,
                        theoDoi = false,
                        tinhTrang = parts[11]
                    )
                    ds.add(book)
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ds
    }

    fun setControl() {
        imgHinh_SDD = findViewById(R.id.imgHinh_SDD)
        tvTenSach_SDD = findViewById(R.id.tvTenSach_SDD)
        tvSoTrang_SDD = findViewById(R.id.tvSoTrang_SDD)
        tvNoiDung_SDD = findViewById(R.id.tvNoiDung_SDD)
        tvTongSach = findViewById(R.id.tvTongSach)
        tvDaDoc = findViewById(R.id.tvDaDoc)
        tvThoiGianDoc = findViewById(R.id.tvThoiGianDoc)
        tvTienDo = findViewById(R.id.tvTienDo)
        tvSachChuaDoc = findViewById(R.id.tvSachChuaDoc)
        btnTTUser = findViewById(R.id.btnTTUser)
        pbTienDo = findViewById(R.id.pbTienDo)
        btnTim = findViewById(R.id.btnTim)
        btnPhanLoai = findViewById(R.id.btnPhanLoai)
        btnLichSuDoc = findViewById(R.id.btnLichSuDoc)
        btnDanhGia = findViewById(R.id.btnDanhGia)
        btnQuanTri = findViewById(R.id.btnQuanTri)
        rvSach_KKD = findViewById(R.id.rvSach_KKD)
        rvSach_MCN = findViewById(R.id.rvSach_MCN)
        rvSach_DDQ = findViewById(R.id.rvSach_DDQ)
        drawer = findViewById(R.id.drawer_layout_main_user)
        imvMenu = findViewById(R.id.imvMenu_user)
        navView = findViewById(R.id.nav_view_main_user)
        btnDocTiep = findViewById(R.id.btnDocTiep)
    }


    fun tongThoiGianDoc(ds: MutableList<Book>): Long {
        var tongMillis = 0L
        if (!ds.isEmpty()) {
            val danhSachThoiGian = ds
                .filter { it.trangThai && it.thoiGianDoc > 0 }
                .map { it.thoiGianDoc }
            if (danhSachThoiGian.size < 2) return 0L
            val thoiGianLanDau = danhSachThoiGian.minOrNull()!!
            val thoiGianLanCuoi = danhSachThoiGian.maxOrNull()!!
            tongMillis = (thoiGianLanCuoi - thoiGianLanDau) / (1000 * 60)
        }
        return tongMillis
    }

    private fun onClickSach(item: Book) {
        val intent = Intent(this, MainChiTietSach::class.java)
        intent.putExtra("SACH", item)
        startActivity(intent)
    }

    private fun updateSachDaDoc(book: Book) {
        val index = dsSach.indexOfFirst { it.id == book.id }
        dsSach[index].trangThai = book.trangThai
    }

    private fun thongKe() {
        if (!dsSach.isEmpty()) {
            val soSachDaDoc = dsSach.count { it.trangThai }
            tvDaDoc.text = soSachDaDoc.toString()
            tvThoiGianDoc.text = tongThoiGianDoc(dsSach.filter { it.trangThai == true }
                .toMutableList()).toString() + "m"
            tvTienDo.text = "Tiến độ đọc [${soSachDaDoc * 100 / dsSach.size}%]: "
            pbTienDo.progress = soSachDaDoc * 100 / dsSach.size
            tvSachChuaDoc.text = dsSach.count { it.trangThai == false }.toString()
            tvTongSach.text = "Tổng sách hiện có: " + dsSach.size.toString()
            //Sách đang đọc gần nhất
            dsSach.filter { it.trangThai && it.thoiGianDoc > 0 }
                .maxByOrNull { it.thoiGianDoc }
                ?.let { sach ->
                    idBook = sach.id
                    imgHinh_SDD.setImageResource(sach.hinhAnhResId)
                    tvTenSach_SDD.text = sach.tenSach
                    tvNoiDung_SDD.text = sach.noidung
                    tvSoTrang_SDD.text = "Số trang: ${sach.soTrang}"
                }
        }
    }

    private fun refreshSachDaDoc() {
        val dsSach_DDQ = dsSach
            .filter { it.trangThai }
            .toMutableList()
        rvSach_DDQ.adapter = Adapter_TrangChu(dsSach_DDQ) { item ->
            onClickSach(item)
        }
    }
    private fun refreshTatCaDanhSach() {
        refreshSachDaDoc()
        refreshSachKKD()
    }
    private fun refreshSachKKD() {
        val dsSach_KKD = dsSach.filter { !it.trangThai }.take(6)
        rvSach_KKD.adapter = Adapter_TrangChu(dsSach_KKD.toMutableList()) {
            xuLyClickSachVaCapNhat(it)
        }
    }

    private fun xuLyClickSachVaCapNhat(item: Book) {

        // Nếu sách CHƯA đọc → mới cập nhật
        if (!item.trangThai) {
            idBook = item.id
            item.trangThai = true
            item.thoiGianDoc = System.currentTimeMillis()

            lifecycleScope.launch(Dispatchers.IO) {
                bookDao.updateTrangThaiDoc(
                    item.id,
                    true,
                    item.thoiGianDoc
                )

                // Quay lại Main thread để update UI
                launch(Dispatchers.Main) {
                    updateSachDaDoc(item)
                    thongKe()
                    refreshSachDaDoc()
                    refreshTatCaDanhSach()
                }
            }
        }

        // Luôn mở chi tiết sách
        onClickSach(item)
    }
    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        role = pref.getBoolean("ROLE", false)
        name = pref.getString("USERNAME", "") ?: ""
        xuLyPhanQuyen(role)
    }

    private fun xuLyPhanQuyen(role: Boolean) {
        btnQuanTri.visibility =
            if (role) View.VISIBLE else View.GONE
    }

    fun setEvent() {
        db = AppDatabase.getInstances(this)
        bookDao = db.bookDao()
        lifecycleScope.launch(Dispatchers.IO) {
            dsSach = bookDao.getAllBook()
            if (dsSach.isEmpty()) {
                val dsAllSach = docDanhSachTuAssets(this@MainTrangChu_User)
                bookDao.insertAll(dsAllSach.filter { it.id.isNotBlank() }.toMutableList())
                dsSach = bookDao.getAllBook()
            }
            thongKe()
            launch(Dispatchers.Main) {
                //Sách Đề xuất
                var dsSach_KKD: MutableList<Book> =
                    dsSach.filter { it.trangThai == false }.take(6).toMutableList()
                dsSach_KKD = if (dsSach_KKD.size == 0)
                    dsSach.shuffled().take(6).toMutableList()
                else
                    dsSach.filter { it.trangThai == false }.take(6).toMutableList()
                rvSach_KKD.layoutManager = GridLayoutManager(this@MainTrangChu_User, 3)
                rvSach_KKD.adapter = Adapter_TrangChu(dsSach_KKD) { item ->
                    xuLyClickSachVaCapNhat(item)
                }
                //Sách mới cập nhật
                var dsSach_MCN = dsSach.takeLast(5).toMutableList()
                rvSach_MCN.adapter = Adapter_TrangChu(dsSach_MCN){ item ->
                    xuLyClickSachVaCapNhat(item)
                }
                rvSach_MCN.layoutManager =
                    LinearLayoutManager(
                        this@MainTrangChu_User,
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )

                //Sách đã đọc qua
                var dsSach_DDQ = dsSach.filter { it.trangThai == true }.toMutableList()
                rvSach_DDQ.adapter =
                    Adapter_TrangChu(dsSach_DDQ) { item ->
                        xuLyClickSachVaCapNhat(item)
                    }
                rvSach_DDQ.layoutManager =
                    LinearLayoutManager(
                        this@MainTrangChu_User,
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )
                rvSach_DDQ.layoutManager = GridLayoutManager(this@MainTrangChu_User, 3)
            }
        }
        buttons = listOf(btnQuanTri, btnTim, btnLichSuDoc, btnDanhGia, btnPhanLoai, btnTTUser)
        buttons.forEach { button ->
            button.setOnClickListener {
                val cls = when (button.id) {
                    R.id.btnPhanLoai -> MainPhanLoai::class.java
                    R.id.btnTim -> MainTimKiem::class.java
                    R.id.btnQuanTri -> MainTrangChu_Admin::class.java
                    R.id.btnTTUser -> MainThongTinUser::class.java
                    R.id.btnLichSuDoc -> MainLichSuDoc::class.java
                    R.id.btnDanhGia -> MainTrangThai::class.java
                    else -> null
                }
                cls?.let {
                    startActivity(Intent(this, it))
                }
            }
        }
        btnDocTiep.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                var itemBook = bookDao.getBookById(idBook)
                if (itemBook != null)
                    onClickSach(itemBook)
            }
        }
        val menu = navView.menu
        val itemMainAdmin = menu.findItem(R.id.nav_main_user_ToAdmin)
        imvMenu.setOnClickListener {
            drawer.openDrawer(GravityCompat.START)
            val tvXinChao = findViewById<TextView>(R.id.tvXinChao)
            if (role) {
                tvXinChao.text = "Xin Chào, Quản Trị Viên\n${name.uppercase()}"
                tvXinChao.gravity = Gravity.CENTER
                tvXinChao.textAlignment = View.TEXT_ALIGNMENT_CENTER
                itemMainAdmin.setVisible(true)
            } else {
                tvXinChao.text = "Xin Chào Người Dùng\n${name.uppercase()}"
                tvXinChao.gravity = Gravity.CENTER
                tvXinChao.textAlignment = View.TEXT_ALIGNMENT_CENTER
                itemMainAdmin.setVisible(false)
            }
        }
        navView.setNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.nav_main_user_ToAdmin -> {
                    startActivity(Intent(this, MainTrangChu_Admin::class.java))
                }

                R.id.nav_main_user_TimKiem -> {
                    startActivity(Intent(this, MainTimKiem::class.java))
                }

                R.id.nav_main_user_PhanLoai -> {
                    startActivity(Intent(this, MainPhanLoai::class.java))
                }

                R.id.nav_main_user_LichSuDoc -> {
                    startActivity(Intent(this, MainLichSuDoc::class.java))
                }

                R.id.nav_main_user_DanhGia -> {
                    startActivity(Intent(this, MainTrangThai::class.java))
                }

                R.id.nav_main_user_TTUser -> {
                    startActivity(Intent(this, MainThongTinUser::class.java))
                }

                R.id.nav_main_user_LogOut -> {
                    val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
                    pref.edit().clear().apply()
                    startActivity(
                        Intent(this, MainLogIn::class.java)
                    )
                    finishAffinity()
                }
            }
            drawer.closeDrawer(GravityCompat.START)
            true
        }
    }
}