package com.example.duan_ltdd.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Entity.Book
import com.example.duan_ltdd.R

class Adapter_LichSuDoc(
    private val dsSach: MutableList<Book>,
    private val onItemClick: (Book) -> Unit
) : RecyclerView.Adapter<Adapter_LichSuDoc.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgSach: ImageView = view.findViewById(R.id.imgSach)
        val tvTenSach: TextView = view.findViewById(R.id.tvTenSach)
        val tvTacGia: TextView = view.findViewById(R.id.tvTacGia)
        val tvThoiGian: TextView = view.findViewById(R.id.tvThoiGian)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lich_su_doc, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val book = dsSach[position]

        holder.tvTenSach.text = book.tenSach
        holder.tvTacGia.text = book.tenTacGia
        holder.imgSach.setImageResource(book.hinhAnhResId)
        holder.tvThoiGian.text = formatTime(book.thoiGianDoc)

        holder.itemView.setOnClickListener {
            onItemClick(book)
        }
    }

    override fun getItemCount(): Int = dsSach.size

    fun getItem(position: Int): Book {
        return dsSach[position]
    }

    fun removeAt(position: Int) {
        dsSach.removeAt(position)
        notifyItemRemoved(position)
    }

    private fun formatTime(time: Long): String {
        return android.text.format.DateFormat.format(
            "HH:mm dd/MM/yyyy",
            time
        ).toString()
    }
}
