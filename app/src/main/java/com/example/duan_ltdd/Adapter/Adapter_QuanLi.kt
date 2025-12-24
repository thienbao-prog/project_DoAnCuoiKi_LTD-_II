package com.example.duan_ltdd

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.duan_ltdd.Entity.Book
import com.example.duan_ltdd.R
import java.text.FieldPosition

class Adapter_QuanLi(context: Context, val res: Int, val dsQuanLi: List<Book>) :
    ArrayAdapter<Book>(context, res, dsQuanLi) {
    override fun getView(position: Int, converView: View?, parent: ViewGroup): View {
        val view = LayoutInflater.from(context).inflate(res, null)
        val ivHinh = view.findViewById<ImageView>(R.id.ivHinh_item_QL)
        val tvTenSach = view.findViewById<TextView>(R.id.tvTieuDe_item_QL)
        val tvTenTacGia = view.findViewById<TextView>(R.id.tvTenTacGia_item_QL)
        val tvNoiDung = view.findViewById<TextView>(R.id.tvNoiDung_item_QL)
        val tvTheLoai = view.findViewById<TextView>(R.id.tvTheLoai_item_QL)
        val tvSoTrang = view.findViewById<TextView>(R.id.tvSoTrang_item_QL)
        val sp = dsQuanLi.get(position)
        ivHinh.setImageResource(sp.hinhAnhResId)
        tvTenSach.text = sp.tenSach
        tvTenTacGia.text = sp.tenTacGia
        tvNoiDung.text = rutGon(sp.noidung)
        tvTheLoai.text = sp.theLoai
        tvSoTrang.text = sp.soTrang.toString() + " trang"
        return view
    }
    fun rutGon(text: String, max: Int = 65): String {
        return if (text.length > max) text.substring(0, max) + "..." else text
    }
}