package com.live.drooky.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.R
import com.live.drooky.databinding.ItemCartInsideBinding
import com.live.drooky.databinding.ItemCartOuterBinding
import com.live.drooky.databinding.ItemCategoryBinding
import com.live.drooky.model.CartListResponse
import com.live.drooky.model.CategoryModel

class CartInsideAdapter(
    private var context: Context,
    private val list: ArrayList<CartListResponse.Body.CartDetail>
) : RecyclerView.Adapter<CartInsideAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemCartInsideBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        with(holder.binding) {
            val model = list[holder.absoluteAdapterPosition]

            if (model.isSelected) {
                ivSelectUnselect.setImageResource(R.drawable.selected_radio)
            } else {
                ivSelectUnselect.setImageResource(R.drawable.unseletected_radio)
            }

            ivSelectUnselect.setOnClickListener {
                model.isSelected = !model.isSelected
                notifyItemChanged(holder.absoluteAdapterPosition)
            }

            tvTitle.text = model.library?.title ?: ""
            tvDesc.text = model.library?.description ?: ""
            tvPrice.text = buildString {
                append("€")
                append(model.amount ?: "")
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class MyViewHolder(val binding: ItemCartInsideBinding) : RecyclerView.ViewHolder(binding.root)
}
