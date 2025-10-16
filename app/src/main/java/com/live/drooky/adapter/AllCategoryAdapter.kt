package com.live.drooky.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.R
import com.live.drooky.databinding.AllCategoriesItemBinding
import com.live.drooky.databinding.ItemCategoryBinding
import com.live.drooky.model.CategoryModel
import com.live.drooky.model.CategoryResponse

class AllCategoryAdapter(
    private var context: Context,
    var list: ArrayList<CategoryResponse.Body>
) : RecyclerView.Adapter<AllCategoryAdapter.MyViewHolder>() {

    var onClick : ((pos:Int,model: CategoryResponse.Body)->Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            AllCategoriesItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[holder.absoluteAdapterPosition]
        with(holder.binding) {
            txtCategoryName.text = model.name
            root.setOnClickListener {
                onClick?.invoke(holder.absoluteAdapterPosition,model)
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class MyViewHolder(val binding: AllCategoriesItemBinding) : RecyclerView.ViewHolder(binding.root)
}
