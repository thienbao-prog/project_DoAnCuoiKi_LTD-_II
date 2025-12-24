package com.example.duan_ltdd

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.DAO.UserDAO
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import com.example.duan_ltdd.Entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainThongTinUser : AppCompatActivity() {
    lateinit var tvHoTen_User: TextView
    lateinit var tvEmail_User: TextView
    lateinit var tvRole_User: TextView
    lateinit var tvNgayThamGia_User: TextView
    lateinit var tvSDT_User: TextView
    lateinit var tvTongSach_User: TextView
    lateinit var tvSachDaDoc_User: TextView
    lateinit var tvSachChuaDoc_User: TextView
    lateinit var btnLogOut: Button
    lateinit var btnBack_User: Button
    lateinit var btnLamMoi_User: Button
    lateinit var btnSuaThongTin_User: Button
    lateinit var edtSuaHoTen: EditText
    lateinit var edtSuaEmail: EditText
    lateinit var edtSuaSDT: EditText
    lateinit var edtSuaMK: EditText
    lateinit var edtSuaXNMK: EditText
    private var id: Int = -1
    private var role: Boolean = false
    private var hoTen: String = ""
    private var email: String = ""
    private var sdt: String = ""
    private var ngayTaoTaiKhoan: Long = 0L
    lateinit var db: AppDatabase
    lateinit var userDao: UserDAO
    lateinit var bookDao: BookDao
    var dsSach = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_thong_tin_user)
        setControl()
        setEvent()
    }

    fun setControl() {
        edtSuaHoTen = findViewById(R.id.edtSuaHoTen)
        edtSuaEmail = findViewById(R.id.edtSuaEmail)
        edtSuaSDT = findViewById(R.id.edtSuaSDT)
        edtSuaMK = findViewById(R.id.edtSuaMK)
        edtSuaXNMK = findViewById(R.id.edtSuaXNMK)
        tvHoTen_User = findViewById(R.id.tvHoTen_User)
        tvEmail_User = findViewById(R.id.tvEmail_User)
        tvNgayThamGia_User = findViewById(R.id.tvNgayThamGia_User)
        tvRole_User = findViewById(R.id.tvRole_User)
        tvSDT_User = findViewById(R.id.tvSDT_User)
        tvTongSach_User = findViewById(R.id.tvTongSach_User)
        tvSachDaDoc_User = findViewById(R.id.tvSachDaDoc_User)
        tvSachChuaDoc_User = findViewById(R.id.tvSachChuaDoc_User)
        btnBack_User = findViewById(R.id.btnBack_User)
        btnSuaThongTin_User = findViewById(R.id.btnSuaThongTin_User)
        btnLamMoi_User = findViewById(R.id.btnLamMoi_User)
        btnLogOut = findViewById(R.id.btnLogout_User)
    }

    fun clearForm() {
        edtSuaHoTen.setText("")
        edtSuaEmail.setText("")
        edtSuaSDT.setText("")
        edtSuaMK.setText("")
        edtSuaXNMK.setText("")
    }

    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        id = pref.getInt("ID", -1)
        role = pref.getBoolean("ROLE", false)
        hoTen = pref.getString("NAME", "").toString()
        email = pref.getString("EMAIL", "").toString()
        sdt = pref.getString("PHONE", "").toString()
        ngayTaoTaiKhoan = pref.getLong("DATECREATE", 0L)
        //Đưa dữ liệu
        tvHoTen_User.text = hoTen
        tvEmail_User.text = email
        tvRole_User.text = if (role) "Quản trị viên" else "Người dùng"
        tvNgayThamGia_User.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            .format(Date(ngayTaoTaiKhoan))
        tvSDT_User.text = sdt
    }

    fun setEvent() {
        db = AppDatabase.getInstances(this)
        userDao = db.userDao()
        bookDao = db.bookDao()
        lifecycleScope.launch(Dispatchers.IO) {
            dsSach = bookDao.getAllBook()
            launch(Dispatchers.Main) {
                tvTongSach_User.text = dsSach.size.toString()
                tvSachDaDoc_User.text = dsSach.count { it.trangThai }.toString()
                tvSachChuaDoc_User.text = dsSach.count { !it.trangThai }.toString()
            }
        }
        btnSuaThongTin_User.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                val user = userDao.getUserById(id)
                if (user == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@MainThongTinUser,
                            "Người dùng không tồn tại",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }
                val hoTenMoi: String
                val emailMoi: String
                val sdtMoi: String
                val mkMoi: String
                val xnMk: String
                withContext(Dispatchers.Main) {
                    hoTenMoi = edtSuaHoTen.text.toString()
                    emailMoi = edtSuaEmail.text.toString()
                    sdtMoi = edtSuaSDT.text.toString()
                    mkMoi = edtSuaMK.text.toString()
                    xnMk = edtSuaXNMK.text.toString()
                }
                if (mkMoi != xnMk) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@MainThongTinUser,
                            "Mật khẩu không khớp",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }
                user.hoTen = hoTenMoi
                user.email = emailMoi
                user.sdt = sdtMoi
                if (mkMoi.isNotEmpty()) {
                    user.mk = mkMoi
                }
                userDao.update(user)
                withContext(Dispatchers.Main) {
                    val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
                    pref.edit()
                        .putString("NAME", user.hoTen)
                        .putString("EMAIL", user.email)
                        .putString("PHONE", user.sdt)
                        .apply()
                    tvHoTen_User.text = user.hoTen
                    tvEmail_User.text = user.email
                    tvSDT_User.text = user.sdt
                    Toast.makeText(
                        this@MainThongTinUser,
                        "Sửa thành công",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        btnLamMoi_User.setOnClickListener {
            clearForm()
        }
        btnLogOut.setOnClickListener {
            val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
            pref.edit().clear().apply()
            startActivity(
                Intent(this, MainLogIn::class.java)
            )
            finishAffinity()
        }
        btnBack_User.setOnClickListener {
            finish()
        }
    }
}