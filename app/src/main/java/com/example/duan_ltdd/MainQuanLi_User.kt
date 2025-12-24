package com.example.duan_ltdd

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.example.duan_ltdd.Adapter.Adapter_User
import com.example.duan_ltdd.DAO.UserDAO
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.User
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainQuanLi_User : AppCompatActivity() {
    lateinit var edtHoTen: EditText
    lateinit var edtTenTK: EditText
    lateinit var edtMK: EditText
    lateinit var edtSDT: EditText
    lateinit var edtEmail: EditText
    lateinit var rdoAdmin: RadioButton
    lateinit var rdoUser: RadioButton
    lateinit var rbRole: RadioGroup
    lateinit var rvUsers: RecyclerView
    var dsUser = mutableListOf<User>()
    lateinit var db: AppDatabase
    lateinit var userDao: UserDAO
    var userSelected: User? = null
    lateinit var btnSuaTK: Button
    lateinit var btnThemTK:Button
    lateinit var btnXoaTK:Button
    lateinit var btnLamMoi:Button
    lateinit var btnThoat:Button
    private var id: Int = -1
    private var role: Boolean = false
    private var tentk: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_quan_li_user)
        setControl()
        setEvent()
    }

    fun setControl() {
        edtHoTen = findViewById(R.id.edtHoTen)
        edtTenTK = findViewById(R.id.edtTenTK)
        edtMK = findViewById(R.id.edtMK)
        edtSDT = findViewById(R.id.edtSDT)
        edtEmail = findViewById(R.id.edtEmail)
        rdoAdmin = findViewById(R.id.rdoAdmin)
        rdoUser = findViewById(R.id.rdoUser)
        rbRole = findViewById(R.id.rbRole)
        rvUsers = findViewById(R.id.rvUsers)
        btnThemTK = findViewById(R.id.btnThemTK)
        btnSuaTK = findViewById(R.id.btnSuaTK)
        btnXoaTK = findViewById(R.id.btnXoaTK)
        btnLamMoi = findViewById(R.id.btnLamMoiTK)
        btnThoat = findViewById(R.id.btnThoatTK)

    }
    fun hienThiLenForm(user: User) {
        userSelected = user
        edtHoTen.setText(user.hoTen)
        edtTenTK.setText(user.tenTK)
        edtMK.setText(user.mk)
        edtSDT.setText(user.sdt)
        edtEmail.setText(user.email)
        if (user.role) {
            rbRole.check(R.id.rdoAdmin)
        } else {
            rbRole.check(R.id.rdoUser)
        }
    }
    fun clearForm() {
        edtHoTen.setText("")
        edtTenTK.setText("")
        edtMK.setText("")
        edtSDT.setText("")
        edtEmail.setText("")
        rdoAdmin.isChecked
    }
    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        id = pref.getInt("ID", -1)
        role = pref.getBoolean("ROLE", false)
        tentk = pref.getString("USERNAME", "").toString()
    }
    fun setEvent() {
        db = AppDatabase.getInstances(this)
        userDao = db.userDao()
        lifecycleScope.launch(Dispatchers.IO) {
            dsUser = userDao.getAllUsers().toMutableList()
            rvUsers.adapter = Adapter_User(dsUser){
                item->
                hienThiLenForm(item)
            }
            rvUsers.layoutManager =
                LinearLayoutManager(this@MainQuanLi_User)
        }

        btnThemTK.setOnClickListener {

            val tenTK = edtTenTK.text.toString().trim()
            val mk = edtMK.text.toString().trim()
            val hoTen = edtHoTen.text.toString().trim()
            val sdt = edtSDT.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val role = rdoAdmin.isChecked

            if (tenTK.isBlank() || mk.isBlank() || hoTen.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val isExist = withContext(Dispatchers.IO) {
                    userDao.checkUsername(tenTK) > 0
                }

                if (isExist) {
                    Toast.makeText(
                        this@MainQuanLi_User,"Tài khoản đã tồn tại",Toast.LENGTH_SHORT ).show()
                    return@launch
                }

                withContext(Dispatchers.IO) {
                    userDao.insert(
                        User(
                            tenTK = tenTK,
                            mk = mk,
                            hoTen = hoTen,
                            sdt = sdt,
                            email = email,
                            role = role,
                            ngayTaoTaiKhoan = System.currentTimeMillis()
                        )
                    )
                }

                Toast.makeText(
                    this@MainQuanLi_User,"Thêm tài khoản thành công",Toast.LENGTH_SHORT).show()

                dsUser.clear()
                dsUser.addAll(
                    withContext(Dispatchers.IO) {
                        userDao.getAllUsers()
                    }
                )
                rvUsers.adapter?.notifyDataSetChanged()
            }
        }


        btnSuaTK.setOnClickListener {
            val user = userSelected
            if (user == null) {
                Toast.makeText(this, "Vui lòng chọn user", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            user.hoTen = edtHoTen.text.toString()
            user.mk = edtMK.text.toString()
            user.sdt = edtSDT.text.toString()
            user.email = edtEmail.text.toString()
            user.role = rdoAdmin.isChecked
            lifecycleScope.launch(Dispatchers.IO) {
                userDao.update(user)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainQuanLi_User,"Sửa thành công",Toast.LENGTH_SHORT).show()
                    rvUsers.adapter?.notifyDataSetChanged()
                }
            }
        }
        btnXoaTK.setOnClickListener {
            val user = userSelected
            if (user == null) {
                Toast.makeText(this, "Vui lòng chọn user để xóa", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                // 1. Không được xóa chính mình
                if (id == user.id) {
                    Toast.makeText(
                        this@MainQuanLi_User,
                        "Không thể xóa tài khoản của chính bạn",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                // 2. Super Admin
                if (tentk == "admin" && role) {
                    withContext(Dispatchers.IO) {
                        userDao.delete(user)
                    }

                    dsUser.remove(user)
                    rvUsers.adapter?.notifyDataSetChanged()

                    Toast.makeText(
                        this@MainQuanLi_User,
                        "Xóa thành công",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                // 3. Admin thường
                if (role) {
                    if (!user.role) {
                        withContext(Dispatchers.IO) {
                            userDao.delete(user)
                        }

                        dsUser.remove(user)
                        rvUsers.adapter?.notifyDataSetChanged()

                        Toast.makeText(
                            this@MainQuanLi_User,
                            "Xóa thành công",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@MainQuanLi_User,
                            "Bạn không có quyền xóa tài khoản admin",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                // 4. User thường
                Toast.makeText(
                    this@MainQuanLi_User,
                    "Bạn không có quyền xóa tài khoản",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        btnLamMoi.setOnClickListener {
            clearForm()
        }
        btnThoat.setOnClickListener {
            finish()
        }

    }
}