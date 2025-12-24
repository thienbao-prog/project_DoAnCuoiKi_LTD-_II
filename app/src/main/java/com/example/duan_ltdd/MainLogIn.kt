package com.example.duan_ltdd

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.duan_ltdd.DAO.UserDAO
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainLogIn : AppCompatActivity() {
    lateinit var edtTenTK: EditText
    lateinit var edtMK: EditText
    lateinit var btnDangNhap: Button
    lateinit var btnTaoTK: Button
    lateinit var db: AppDatabase
    lateinit var userDao: UserDAO
    lateinit var rdoAdmin_Login: RadioButton
    lateinit var rgRole_Login: RadioGroup
    lateinit var tvQuenMK: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_log_in)
        setControl()
        setEvent()
    }

    fun setControl() {
        edtTenTK = findViewById(R.id.edtTenTK)
        edtMK = findViewById(R.id.edtMK)
        btnDangNhap = findViewById(R.id.btnDangNhap)
        btnTaoTK = findViewById(R.id.btnTaoTK)
        rdoAdmin_Login = findViewById(R.id.rdoAdmin_Login)
        rgRole_Login = findViewById(R.id.rgRole_Login)
        tvQuenMK = findViewById(R.id.tvQuenMK)
    }

    fun setEvent() {
        db = AppDatabase.getInstances(this)
        userDao = db.userDao()
        lifecycleScope.launch(Dispatchers.IO) {
            var checkUser = userDao.kiemTraAdmin()
            if (checkUser == null) {
                var admin = User(
                    tenTK = "admin",
                    mk = "1",
                    email = "admin@gmail.com",
                    hoTen = "admin",
                    role = true,
                    sdt = "0987654321",
                    ngayTaoTaiKhoan = System.currentTimeMillis()
                )
                userDao.insert(admin)
            }
        }
        btnDangNhap.setOnClickListener {
            val tk = edtTenTK.text.toString().trim()
            val mk = edtMK.text.toString().trim()
            if (tk.isBlank() || mk.isBlank()) {
                Toast.makeText(this, "Không được để trống", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (rgRole_Login.checkedRadioButtonId == -1) {
                Toast.makeText(this, "Vui lòng chọn quyền đăng nhập", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            var role = when (rgRole_Login.checkedRadioButtonId) {
                R.id.rdoAdmin_Login -> true
                else -> false
            }
            lifecycleScope.launch(Dispatchers.IO) {
                val user = userDao.login(tk, mk, role)
                withContext(Dispatchers.Main) {
                    if (user != null) {
                        val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
                        pref.edit()
                            .putBoolean("ROLE", user.role)
                            .putInt("ID", user.id)
                            .putString("USERNAME",user.tenTK)
                            .putString("NAME", user.hoTen)
                            .putString("PASSWORK", user.mk)
                            .putString("PHONE", user.sdt)
                            .putString("EMAIL", user.email)
                            .putLong("DATECREATE", user.ngayTaoTaiKhoan)
                            .apply()
                        if (user.role == true) {
                            startActivity(
                                Intent(this@MainLogIn, MainTrangChu_Admin::class.java)
                            )
                        } else {
                            startActivity(
                                Intent(this@MainLogIn, MainTrangChu_User::class.java)
                            )
                        }
                        finish()
                    } else {
                        Toast.makeText(
                            this@MainLogIn,
                            "Tài khoản không hợp lệ!!!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
        tvQuenMK.setOnClickListener {
            val intent = Intent(this, MainQuenMatKhau::class.java)
            startActivity(intent)
        }
        btnTaoTK.setOnClickListener {
            val intent = Intent(this, MainDangKiTaiKhoan::class.java)
            startActivity(intent)
        }
    }
}