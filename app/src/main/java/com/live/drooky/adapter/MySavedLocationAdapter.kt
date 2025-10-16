package com.live.drooky.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.activities.AddAddressActivity
import com.live.drooky.databinding.ItemMySavedLocationsBinding
import com.live.drooky.model.MyAddressResponse
import com.live.drooky.utils.gone
import com.live.drooky.utils.visible

class MySavedLocationAdapter(val ctx:Context,val list: ArrayList<MyAddressResponse.Body>,var from :String ="") : RecyclerView.Adapter<MySavedLocationAdapter.MyViewHolder>() {
    var onItemClickListener: ((pos: Int, type: String) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemMySavedLocationsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    @SuppressLint("SuspiciousIndentation", "SetTextI18n")
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[position]
        with(holder.binding){

            tv2.text = model.address ?: ""
            tvStreetName.text = model.street_name ?: ""
            tvCity.text = model.city ?: ""
            tvCountry.text = model.country ?: ""
            tvPostalCode.text = model.postal_code ?: ""
            tvHouseNo.text = model.house_number ?: ""
            if (model.make_default == 1){
                tvDefault.visible()
            }else{
                tvDefault.gone()
            }
        }
        holder.itemView.setOnClickListener {
            if (from == "upload"){
                onItemClickListener?.invoke(holder.absoluteAdapterPosition,"0")
            }else{
                ctx.startActivity(Intent(ctx,AddAddressActivity::class.java).apply {
                    putExtra("model",model)
                })
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class MyViewHolder(val binding: ItemMySavedLocationsBinding) : RecyclerView.ViewHolder(binding.root)
}
