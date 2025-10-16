package com.live.drooky.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.live.drooky.R
import com.live.drooky.databinding.BannerImageSliderBinding
import com.live.drooky.model.ProductBannerModel

class ProductSliderAdapter(val context: Context, val bannerList: ArrayList<ProductBannerModel>) :
    RecyclerView.Adapter<ProductSliderAdapter.SliderAdapterVH>() {


    override fun onBindViewHolder(holder: SliderAdapterVH, position: Int) {
        with(holder.binding) {
            Glide.with(context).load(bannerList[position].image).placeholder(R.drawable.dummy_product_image1).into(ivImage)
        }
    }

    class SliderAdapterVH(val binding: BannerImageSliderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderAdapterVH {
        return SliderAdapterVH(
            BannerImageSliderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return bannerList.size
    }

}