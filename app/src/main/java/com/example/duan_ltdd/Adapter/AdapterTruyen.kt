package com.example.duan_ltdd


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.duan_ltdd.Entity.Book


class AdapterTruyen (context: Context, val res: Int, val dsTruyen: List<Book>):
    ArrayAdapter<Book>(context, res, dsTruyen)
{
    override fun getView(position: Int, converView: View?, parent: ViewGroup): View
    {
        val view = LayoutInflater.from(context).inflate(res, null)
        val ivHinh = view.findViewById<ImageView>(R.id.Hinh)
        val tvTenSach = view.findViewById<TextView>(R.id.TenSach)
        val tvTacGia = view.findViewById<TextView>(R.id.TacGia)
        val sp = dsTruyen.get(position)
        ivHinh.setImageResource(sp.hinhAnhResId)
        tvTenSach.text = sp.tenSach
        tvTacGia.text = sp.tenTacGia
        return view
    }
}
