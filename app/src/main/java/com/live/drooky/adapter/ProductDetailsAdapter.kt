package com.live.drooky.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.R
import com.live.drooky.databinding.ItemCategoryBinding
import com.live.drooky.databinding.ItemLayoutProductFilesBinding
import com.live.drooky.databinding.ItemProductDetailBinding
import com.live.drooky.model.CategoryModel

class ProductDetailsAdapter(
    private var context: Context,
) : RecyclerView.Adapter<ProductDetailsAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemProductDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {

        with(holder.binding){
            when (position){
                0->{
                    tvDes.text = "Škoda 130 RS – 3D Printable Model of the Czechoslovak Motorsport Legend"
                }
                1->{
                    tvDes.text = "Bring a piece of motorsport history to your shelf with this detailed 3D printable model of the Škoda 130 RS, one of the most iconic rally cars of the 1970s and 80s."
                }
                2->{
                    tvDes.text = "Nicknamed the “Porsche of the East”, the Škoda 130 RS made its debut in 1975 and quickly became a legend on both sides of the Iron Curtain. With its lightweight body, rear-wheel drive, and a powerful 1.3-litre engine, it dominated touring car championships and rallied its way to international fame — including a double class victory at the 1977 Monte Carlo Rally."
                }
                else->{
                    tvDes.text = "Nicknamed the “Porsche of the East”, the Škoda 130 RS made its debut in 1975 and quickly became a legend on both sides of the Iron Curtain. With its lightweight body, rear-wheel drive, and a powerful 1.3-litre engine, it dominated touring car championships and rallied its way to international fame — including a double class victory at the 1977 Monte Carlo Rally."
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return 4
    }

    class MyViewHolder(val binding: ItemProductDetailBinding) : RecyclerView.ViewHolder(binding.root)
}
