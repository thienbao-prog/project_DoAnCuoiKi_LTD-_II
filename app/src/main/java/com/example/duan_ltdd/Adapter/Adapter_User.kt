package com.example.duan_ltdd.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.duan_ltdd.Entity.User
import com.example.duan_ltdd.R

class Adapter_User(
    private val dsUser: MutableList<User>,
    private val onItemClick: (User) -> Unit
) : RecyclerView.Adapter<Adapter_User.TCVH>() {

    inner class TCVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHoTen: TextView = itemView.findViewById(R.id.tvHoTen)
        val tvTK: TextView = itemView.findViewById(R.id.tvTenTK)
        val tvMK: TextView = itemView.findViewById(R.id.tvMK)
        val tvSDT: TextView = itemView.findViewById(R.id.tvSDT)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val tvRole: TextView = itemView.findViewById(R.id.tvRole)
        init {
            itemView.setOnClickListener {
                val pos = adapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
                val sach = dsUser[pos]
                sach.hoTen = tvHoTen.text.toString()
                sach.tenTK = tvTK.text.toString()
                sach.mk = tvMK.text.toString()
                sach.sdt = tvSDT.text.toString()
                sach.email = tvEmail.text.toString()
                sach.role = if(tvRole.text.toString() == "Admin") true else false
                onItemClick(sach)
                notifyItemChanged(pos)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TCVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.layout_item_user, parent, false)
        return TCVH(view)
    }

    override fun onBindViewHolder(holder: TCVH, position: Int) {
        val user = dsUser[position]

        holder.tvHoTen.text = user.hoTen
        holder.tvTK.text = user.tenTK
        holder.tvMK.text = user.mk
        holder.tvSDT.text = user.sdt
        holder.tvEmail.text = user.email
        holder.tvRole.text = if (user.role) "Admin" else "User"
    }

    override fun getItemCount(): Int = dsUser.size
}

