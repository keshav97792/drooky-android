package com.live.drooky.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.R
import com.live.drooky.databinding.ItemCategoryBinding
import com.live.drooky.model.CategoryModel
import com.live.drooky.model.CategoryResponse

class CategoryAdapter(
    private var context: Context,
    var list: ArrayList<CategoryResponse.Body>
) : RecyclerView.Adapter<CategoryAdapter.MyViewHolder>() {
    var clickListener: ((model: CategoryResponse.Body, pos: Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[holder.absoluteAdapterPosition]
        with(holder.binding) {
            tvTitle.text = model.name
            if (model.isSelected) {
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.white))
                cvLayout.setCardBackgroundColor(
                    ContextCompat.getColor(
                        context,
                        R.color.card_cat_color
                    )
                )
                cvLayout.strokeColor = ContextCompat.getColor(context, R.color.card_selected_color)

            } else {
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.unelected_text_color))
                cvLayout.setCardBackgroundColor(ContextCompat.getColor(context, R.color.app_color))
                cvLayout.strokeColor = ContextCompat.getColor(context, R.color.card_selected_color)
            }

            root.setOnClickListener {
                list.forEach {
                    it.isSelected = false
                }
                model.isSelected = true
                notifyDataSetChanged()
                clickListener?.invoke(model, holder.absoluteAdapterPosition)
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class MyViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)
}
