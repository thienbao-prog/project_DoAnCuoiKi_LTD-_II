package com.example.duan_ltdd

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.duan_ltdd.DAO.UserDAO
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainQuenMatKhau : AppCompatActivity() {
    lateinit var edtTenTK_LLMK: EditText
    lateinit var edtSDT_LLMK: EditText
    lateinit var edtMK_LLMK: EditText
    lateinit var edtMKM_LLMK: EditText
    lateinit var llLLMK: LinearLayout
    lateinit var btnDoi_LLMK: Button
    lateinit var btnQuayLai_LLMK: Button
    lateinit var db: AppDatabase
    lateinit var userDao: UserDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_quen_mat_khau)
        setControl()
        setEvent()
    }
    fun setControl(){
        edtTenTK_LLMK = findViewById(R.id.edtTenTK_LLMK)
        edtSDT_LLMK = findViewById(R.id.edtSDT_LLMK)
        edtMK_LLMK = findViewById(R.id.edtMK_LLMK)
        edtMKM_LLMK = findViewById(R.id.edtMKM_LLMK)
        llLLMK = findViewById(R.id.llLLMK)
        edtTenTK_LLMK = findViewById(R.id.edtTenTK_LLMK)
        btnDoi_LLMK = findViewById(R.id.btnDoi_LLMK)
        btnQuayLai_LLMK = findViewById(R.id.btnQuayLai_LLMK)
    }
    fun setEvent(){
        db = AppDatabase.getInstances(this)
        userDao = db.userDao()
        btnDoi_LLMK.setOnClickListener {
            val tk = edtTenTK_LLMK.text.toString().trim()
            val sdt = edtSDT_LLMK.text.toString().trim()
            val mk = edtMK_LLMK.text.toString().trim()
            val mkCheck = edtMKM_LLMK.text.toString().trim()

            if (tk.isBlank() || sdt.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = withContext(Dispatchers.IO) {
                    userDao.layLaiMatKhau(tk, sdt)
                }
                if (user == null) {
                    llLLMK.visibility = View.GONE
                    btnDoi_LLMK.text = "Kiểm Tra"
                    Toast.makeText(this@MainQuenMatKhau, "Tài khoản không tồn tại!", Toast.LENGTH_SHORT).show()
                } else {
                    btnDoi_LLMK.text = "Cập nhật"
                    llLLMK.visibility = View.VISIBLE
                    if (mk.isBlank() || mkCheck.isBlank()) {
                        Toast.makeText(this@MainQuenMatKhau, "Vui lòng nhập mật khẩu mới và xác nhận", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    if (mk != mkCheck) {
                        Toast.makeText(this@MainQuenMatKhau, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    withContext(Dispatchers.Main) {
                        user.mk = mkCheck
                        userDao.update(user)
                        startActivity(
                            Intent(this@MainQuenMatKhau, MainLogIn::class.java)
                        )
                    }
                    Toast.makeText(this@MainQuenMatKhau, "Thay đổi mật khẩu thành công", Toast.LENGTH_SHORT).show()
                }
            }
        }
        btnQuayLai_LLMK.setOnClickListener {
            finish()
        }
    }
}