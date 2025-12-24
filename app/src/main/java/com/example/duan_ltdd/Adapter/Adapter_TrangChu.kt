package com.example.duan_ltdd.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Entity.Book
import com.example.duan_ltdd.R

class Adapter_TrangChu(
    private val dsSach: MutableList<Book>,
    private val onItemClick: (Book) -> Unit
) : RecyclerView.Adapter<Adapter_TrangChu.TCVH>() {

    inner class TCVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivHinh: ImageView = itemView.findViewById(R.id.ivHinh)
        val tvTieuDe: TextView = itemView.findViewById(R.id.tvTenSach)
        val tvTrang: TextView = itemView.findViewById(R.id.tvTrang)
        val tvTrangThaiDoc: TextView = itemView.findViewById(R.id.tvTrangThai)
        init {
            itemView.setOnClickListener {
                val pos = adapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
                onItemClick(dsSach[pos])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TCVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.layout_item_sach_trangchu, parent, false)
        return TCVH(view)
    }

    fun rutGon(text: String, max: Int): String {
        return if (text.length > max) text.substring(0, max) + "..." else text
    }
    override fun onBindViewHolder(holder: TCVH, position: Int) {
        val sach = dsSach[position]
        holder.ivHinh.setImageResource(sach.hinhAnhResId)
        holder.tvTieuDe.text = rutGon(sach.tenSach,20)
        holder.tvTrang.text ="Page: " + sach.soTrang
        holder.tvTrangThaiDoc.text =
            if (sach.trangThai) "Đã đọc" else "Chưa đọc"
    }
    override fun getItemCount(): Int = dsSach.size
}