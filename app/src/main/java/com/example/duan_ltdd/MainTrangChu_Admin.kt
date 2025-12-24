package com.example.duan_ltdd

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Adapter.Adapter_TrangChu
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainTrangChu_Admin : AppCompatActivity() {
    lateinit var tvSachChuaDoc_Admin: TextView
    lateinit var tvDaDoc_Admin: TextView
    lateinit var tvThoiGianDoc_Admin: TextView
    lateinit var tvTienDo_Admin: TextView
    lateinit var pbTienDo_Admin: ProgressBar
    lateinit var tvTongSach_Admin: TextView
    lateinit var rvTongSach_Admin: RecyclerView
    lateinit var btnQLTK_Admin: Button
    lateinit var btnPLSach_Admin: Button
    lateinit var btnThongKe_Admin: Button
    var dsSach = mutableListOf<Book>()
    lateinit var buttons: List<Button>
    lateinit var db: AppDatabase
    lateinit var bookDao: BookDao
    lateinit var btnUser: Button
    lateinit var btnQLSach_Admin:Button
    lateinit var trangChuAdapter: Adapter_TrangChu
    lateinit var drawer: DrawerLayout
    lateinit var imvMenu: ImageView
    lateinit var navView: NavigationView
    private var role: Boolean = false
    private var name: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_trang_chu_admin)
        setControl()
        setEvent()
    }

    fun setControl() {
        tvSachChuaDoc_Admin = findViewById(R.id.tvSachChuaDoc_Admin)
        tvDaDoc_Admin = findViewById(R.id.tvDaDoc_Admin)
        tvThoiGianDoc_Admin = findViewById(R.id.tvThoiGianDoc_Admin)
        tvTienDo_Admin = findViewById(R.id.tvTienDo_Admin)
        tvTongSach_Admin = findViewById(R.id.tvTongSach_Admin)
        pbTienDo_Admin = findViewById(R.id.pbTienDo_Admin)
        rvTongSach_Admin = findViewById(R.id.rvTongSach_Admin)
        btnQLTK_Admin = findViewById(R.id.btnQLTK_Admin)
        btnPLSach_Admin = findViewById(R.id.btnPLSach_Admin)
        btnThongKe_Admin = findViewById(R.id.btnThongKe_Admin)
        btnUser = findViewById(R.id.btnUser)
        btnQLSach_Admin = findViewById(R.id.btnQLSach_Admin)
        drawer = findViewById(R.id.drawer_layout_main_admin)
        imvMenu = findViewById(R.id.imvMenu_admin)
        navView = findViewById(R.id.nav_view_main_admin)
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
    fun tongThoiGianDoc(ds: List<Book>): Long {
        var tongMillis = 0L
        if(!ds.isEmpty())
        {
            val danhSachThoiGian = ds
                .filter { it.trangThai && it.thoiGianDoc > 0 }
                .map { it.thoiGianDoc }
            if (danhSachThoiGian.size < 2) return 0L
            val thoiGianLanDau = danhSachThoiGian.minOrNull()!!
            val thoiGianLanCuoi = danhSachThoiGian.maxOrNull()!!
            tongMillis = (thoiGianLanCuoi - thoiGianLanDau)  / (1000 * 60)
        }
        return tongMillis
    }

    private fun onClickSach(item: Book) {
        val intent = Intent(this, MainChiTietSach::class.java)
        intent.putExtra("SACH", item)
        startActivity(intent)
    }
    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        role = pref.getBoolean("ROLE", false)
        name = pref.getString("USERNAME", "") ?: ""
    }
    private fun thongKe() {
        if(!dsSach.isEmpty())
        {
            val soSachDaDoc = dsSach.count { it.trangThai }
            tvDaDoc_Admin.text = soSachDaDoc.toString()
            tvThoiGianDoc_Admin.text = tongThoiGianDoc(dsSach.filter { it.trangThai == true }
                .toMutableList()).toString() + "m"
            tvTienDo_Admin.text =
                "Tiến độ đọc [${soSachDaDoc * 100 / dsSach.size}%]: "
            pbTienDo_Admin.progress = soSachDaDoc * 100 / dsSach.size
            tvSachChuaDoc_Admin.text = dsSach.count { it.trangThai == false }.toString()
            tvTongSach_Admin.text = "Tổng sách hiện có: " + dsSach.size.toString()
        }
    }

    private fun xuLyClickSach(item: Book) {
        if (item.trangThai) return
        val time = System.currentTimeMillis()
        item.trangThai = true
        item.thoiGianDoc = time

        lifecycleScope.launch(Dispatchers.IO) {
            bookDao.updateTrangThaiDoc(item.id, true, time)
            launch(Dispatchers.Main) {
                thongKe()
                trangChuAdapter.notifyDataSetChanged()
            }
        }
    }

    fun setEvent() {
        db = AppDatabase.getInstances(this)
        bookDao = db.bookDao()
        lifecycleScope.launch(Dispatchers.IO) {
            dsSach = bookDao.getAllBook()
            if(dsSach.isEmpty()){
                var dsAllBook = docDanhSachTuAssets(this@MainTrangChu_Admin)
                bookDao.insertAll(dsAllBook)
                dsSach = bookDao.getAllBook()
            }
            thongKe()
            launch(Dispatchers.Main) {
                trangChuAdapter = Adapter_TrangChu(dsSach) { item ->
                    xuLyClickSach(item)
                    onClickSach(item)
                }
                rvTongSach_Admin.layoutManager = GridLayoutManager(this@MainTrangChu_Admin, 3)
                rvTongSach_Admin.adapter = trangChuAdapter
            }
        }
        buttons = listOf(btnQLSach_Admin,btnQLTK_Admin,btnPLSach_Admin,btnThongKe_Admin,btnUser)
        buttons.forEach { button ->
            button.setOnClickListener {
                val cls = when (button.id) {
                    R.id.btnQLTK_Admin -> MainQuanLi_User::class.java
                    R.id.btnQLSach_Admin -> MainQuanLi_Sach::class.java
                    R.id.btnUser -> MainTrangChu_User::class.java
                    R.id.btnThongKe_Admin -> MainThongKe::class.java
                    R.id.btnPLSach_Admin -> MainQuanLi_PhanLoai_Sach::class.java
                    else -> null
                }
                cls?.let {
                    startActivity(Intent(this, it))
                }
            }
        }

        imvMenu.setOnClickListener{
            drawer.openDrawer(GravityCompat.START)
            val tvXinChao = findViewById<TextView>(R.id.tvXinChao)
            tvXinChao.text = "Xin Chào Quản Trị Viên ${name}"
        }
        navView.setNavigationItemSelectedListener {
            when(it.itemId)
            {
                R.id.nav_main_admin_ToUser -> {
                    startActivity(Intent(this, MainTrangChu_User::class.java))
                }
                R.id.nav_main_admin_QLTaiKhoan -> {
                    startActivity(Intent(this, MainQuanLi_User::class.java))
                }
                R.id.nav_main_admin_QLSach -> {
                    startActivity(Intent(this, MainQuanLi_Sach::class.java))
                }
                R.id.nav_main_admin_QLPhanLoaiSach -> {
                    startActivity(Intent(this, MainQuanLi_PhanLoai_Sach::class.java))
                }
                R.id.nav_main_admin_ThongKe -> {
                    startActivity(Intent(this, MainThongKe::class.java))
                }
                R.id.nav_main_admin_TTUser ->{
                    startActivity(Intent(this, MainThongTinUser::class.java))
                }
                R.id.nav_main_admin_LogOut->{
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