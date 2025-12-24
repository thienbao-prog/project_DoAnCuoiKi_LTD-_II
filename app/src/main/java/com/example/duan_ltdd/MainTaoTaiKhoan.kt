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

class MainTaoTaiKhoan : AppCompatActivity() {
    lateinit var edtHoTen: EditText
    lateinit var edtTenTK: EditText
    lateinit var rdoAdmin: RadioButton
    lateinit var rdoUser: RadioButton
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
        rdoAdmin = findViewById(R.id.rdoAdmin)
        rdoUser = findViewById(R.id.rdoUser)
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
            val hoTen = edtHoTen.text.toString()
            val tk = edtTenTK.text.toString()
            val mk = edtMK.text.toString()
            val xnmk = edtXNMK.text.toString()
            val email = edtEmail.text.toString()
            val sdt = edtSDT.text.toString()
            val role: Boolean
            if (rdoAdmin.isChecked) role = true
            else role = false
            if (tk.isNotBlank() && hoTen.isNotBlank() && (mk == xnmk)) {
                lifecycleScope.launch(Dispatchers.IO)
                {
                    val newUser = User(
                        hoTen = hoTen,
                        tenTK = tk,
                        mk = mk,
                        email = email,
                        sdt = sdt,
                        role = role,
                        ngayTaoTaiKhoan = 0
                    )
                    userDao.insert(newUser)
                    //userDao.insert(User(7,"Hanh","admin","1","1","1",true))
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@MainTaoTaiKhoan,
                            "Đăng ký thành công",
                            Toast.LENGTH_SHORT
                        ).show()
                        startActivity(
                            Intent(this@MainTaoTaiKhoan, MainLogIn::class.java)
                        )
                        finish()
                    }
                }
            }
        }
        tvBackLogin.setOnClickListener {
            val intent = Intent(this, MainLogIn::class.java)
            startActivity(intent)
        }
    }
}