package com.example.duan_ltdd.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.duan_ltdd.Entity.Book
import com.example.duan_ltdd.R

class Adapter_PhanLoai(context: Context, val res: Int, val dsPhanLoai: List<Book>) :
    ArrayAdapter<Book>(context, res, dsPhanLoai) {
    override fun getView(position: Int, converView: View?, parent: ViewGroup): View {
        val view = LayoutInflater.from(context).inflate(res, null)
        val ivHinh = view.findViewById<ImageView>(R.id.ivHinh_item_PL)
        val tvTieuDe = view.findViewById<TextView>(R.id.tvTieuDe_item_PL)
        val tvNoiDung = view.findViewById<TextView>(R.id.tvNoiDung_item_PL)
        val tvThoiGianDoc = view.findViewById<TextView>(R.id.tvThoiGianDoc_item_PL)
        val tvLoai = view.findViewById<TextView>(R.id.tvLoai_item_PL)
        val sp = dsPhanLoai.get(position)
        ivHinh.setImageResource(sp.hinhAnhResId)
        tvTieuDe.text = sp.tenSach
        tvNoiDung.text = sp.noidung
        tvThoiGianDoc.text = "Cập nhật ${(System.currentTimeMillis() - sp.thoiGianDoc)/ (60 * 60 * 1000)} phút..."
        tvLoai.text = sp.theLoai
        return view
    }
}