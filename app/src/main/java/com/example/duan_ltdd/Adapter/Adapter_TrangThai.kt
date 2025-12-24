package com.example.duan_ltdd.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import com.example.duan_ltdd.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Adapter_TrangThai(
    private val dsSach: MutableList<Book>,
    private val onClick: (Book) -> Unit
) : RecyclerView.Adapter<Adapter_TrangThai.ViewHolder>() {

    inner class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val img: ImageView = v.findViewById(R.id.imgSach)
        val ten: TextView = v.findViewById(R.id.tvTenSach)
        val tacGia: TextView = v.findViewById(R.id.tvTacGia)
        val iconTheoDoi: ImageView = v.findViewById(R.id.imgTheoDoi)
    }

    override fun onCreateViewHolder(p: ViewGroup, v: Int): ViewHolder {
        val view = LayoutInflater.from(p.context)
            .inflate(R.layout.item_trang_thai_sach, p, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(h: ViewHolder, i: Int) {
        val b = dsSach[i]

        h.img.setImageResource(b.hinhAnhResId)
        h.ten.text = b.tenSach
        h.tacGia.text = b.tenTacGia

        // Hiển thị icon theo dõi
        capNhatIcon(h.iconTheoDoi, b.theoDoi)

        // Click toàn item
        h.itemView.setOnClickListener {
            onClick(b)
        }

        // ✅ CLICK ICON THEO DÕI
        h.iconTheoDoi.setOnClickListener {
            b.theoDoi = !b.theoDoi

            capNhatIcon(h.iconTheoDoi, b.theoDoi)

            // Cập nhật DB
            val context = h.itemView.context
            val dao = AppDatabase.getInstances(context).bookDao()

            CoroutineScope(Dispatchers.IO).launch {
                dao.update(b)
            }
        }
    }

    override fun getItemCount() = dsSach.size

    private fun capNhatIcon(img: ImageView, theoDoi: Boolean) {
        img.setImageResource(
            if (theoDoi) R.drawable.theodoi_c
            else R.drawable.theodoi_k
        )
    }
}
