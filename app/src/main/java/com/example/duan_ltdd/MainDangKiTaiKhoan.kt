package com.example.duan_ltdd

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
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

class MainDangKiTaiKhoan : AppCompatActivity() {
    lateinit var edtHoTen: EditText
    lateinit var edtTenTK: EditText
    lateinit var edtMK: EditText
    lateinit var edtEmail: EditText
    lateinit var edtSDT: EditText
    lateinit var edtXNMK: EditText
    lateinit var btnDangKy: Button
    lateinit var tvBackLogin: TextView
    lateinit var db: AppDatabase
    lateinit var userDao: UserDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_tao_tai_khoan)
        setControl()
        setEvent()
    }

    fun setControl() {
        edtHoTen = findViewById(R.id.edtHoTen)
        edtTenTK = findViewById(R.id.edtTenTK)
        edtMK = findViewById(R.id.edtMK)
        edtEmail = findViewById(R.id.edtEmail)
        edtSDT = findViewById(R.id.edtSDT)
        edtXNMK = findViewById(R.id.edtXNMK)
        btnDangKy = findViewById(R.id.btnDangKy)
        tvBackLogin = findViewById(R.id.tvBackLogin)

    }

    fun setEvent() {
        db = AppDatabase.getInstances(this)
        userDao = db.userDao()
        btnDangKy.setOnClickListener {

            val hoTen = edtHoTen.text.toString().trim()
            val tk = edtTenTK.text.toString().trim()
            val mk = edtMK.text.toString()
            val xnmk = edtXNMK.text.toString()
            val email = edtEmail.text.toString().trim()
            val sdt = edtSDT.text.toString().trim()

            if (hoTen.isBlank() || tk.isBlank() || mk.isBlank() || xnmk.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (mk != xnmk) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val isExist = withContext(Dispatchers.IO) {
                    userDao.checkUsername(tk) > 0
                }

                if (isExist) {
                    Toast.makeText(
                        this@MainDangKiTaiKhoan,"Tên tài khoản đã tồn tại",Toast.LENGTH_SHORT).show()
                    return@launch
                }

                withContext(Dispatchers.IO) {
                    userDao.insert(
                        User(
                            hoTen = hoTen,
                            tenTK = tk,
                            mk = mk,
                            email = email,
                            sdt = sdt,
                            role = false,
                            ngayTaoTaiKhoan = System.currentTimeMillis()
                        )
                    )
                }

                // UI thread
                Toast.makeText(
                    this@MainDangKiTaiKhoan,"Đăng ký thành công",Toast.LENGTH_SHORT).show()

                startActivity(
                    Intent(this@MainDangKiTaiKhoan, MainLogIn::class.java)
                )
                finish()
            }
        }

        tvBackLogin.setOnClickListener {
            val intent = Intent(this, MainLogIn::class.java)
            startActivity(intent)
        }
    }
}