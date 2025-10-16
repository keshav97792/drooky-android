package com.live.drooky.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.R
import com.live.drooky.activities.ViewProfileActivity
import com.live.drooky.databinding.ItemCartOuterBinding
import com.live.drooky.databinding.ItemCategoryBinding
import com.live.drooky.model.CartListResponse
import com.live.drooky.model.CategoryModel

class CartMainAdapter(
    private var context: Context,
    private val cartList: ArrayList<CartListResponse.Body>
) : RecyclerView.Adapter<CartMainAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemCartOuterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        with(holder.binding) {
            val model = cartList[holder.absoluteAdapterPosition]
            val adapter = CartInsideAdapter(context,model.cartDetail ?: ArrayList())
            holder.binding.rvItems.adapter = adapter

            tvName.text= buildString {
                append(model.fname ?: "")
                append(" ")
                append(model.lname ?: "")
            }

            if (model.isSelected) {
                ivSeletecdAll.setImageResource(R.drawable.selected_radio)
            } else {
                ivSeletecdAll.setImageResource(R.drawable.unseletected_radio)
            }

            txtViewProfile.setOnClickListener {
                val id = if (!model.cartDetail?.firstOrNull()?.library?.author_override.isNullOrEmpty()){
                    model.cartDetail?.firstOrNull()?.library?.author_override.toString()
                }else{
                    model.cartDetail?.firstOrNull()?.library?.userId.toString()
                }
                val name= if (!model.author_override.isNullOrEmpty()){
                    model.author_override ?: ""
                }else{
                    model.username ?: ""
                }

                context.startActivity(
                    Intent(
                        context,
                        ViewProfileActivity::class.java
                    ).apply {
                        putExtra("userId", id)
                        putExtra(
                            "name",name)
                       /* putExtra(
                            "name",
                            (model.fname
                                ?: "") + " " + (model.lname ?: "")
                        )*/
                    })
            }

            ivSeletecdAll.setOnClickListener {
                model.isSelected = !model.isSelected
                model.cartDetail?.forEach {
                    it.isSelected =  model.isSelected
                }
                notifyItemChanged(holder.absoluteAdapterPosition)
            }
        }
    }

    override fun getItemCount(): Int {
        return cartList.size
    }

    class MyViewHolder(val binding: ItemCartOuterBinding) : RecyclerView.ViewHolder(binding.root)
}
