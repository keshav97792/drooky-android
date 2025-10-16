package com.live.drooky.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.live.drooky.ProductDetailActivity
import com.live.drooky.R
import com.live.drooky.databinding.ItemCategoryBinding
import com.live.drooky.databinding.ItemModelBinding
import com.live.drooky.fragment.LoginBottomSheetFragment
import com.live.drooky.model.CategoryModel
import com.live.drooky.model.LibraryItemsResponse
import com.live.drooky.model.ProductBannerModel
import com.live.drooky.model.ProductModel
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.utils.formatCountSafe
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.isNonStlImage

class ProductAdapter(
    private var context: Context,
    var list: ArrayList<LibraryItemsResponse.Body>
) : RecyclerView.Adapter<ProductAdapter.MyViewHolder>() {
    var likeUnlikeListener: ((model: LibraryItemsResponse.Body, pos: Int) -> Unit)? = null
    var loginListener: ((model: LibraryItemsResponse.Body, pos: Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemModelBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[holder.absoluteAdapterPosition]
        with(holder.binding) {
            val folderImageKeys: List<String> = model.folder
                ?.flatMap { folder ->
                    folder.files.orEmpty()
                        .filter { isNonStlImage(it) }
                        .mapNotNull { it.storage_key }
                } ?: emptyList()

            Glide.with(context)
                .load(folderImageKeys.firstOrNull() ?: "")
                .placeholder(R.drawable.dummy_product_image1)
                .into(ivModel)
            tvTitle.text = model.title
            tvLike.text = formatCountSafe((model.totalLikes ?: "0").toString().toLong())
            tvPrice.text = buildString {
                append("€")
                append(model.price ?: "")
            }
            root.setOnClickListener {
                context.startActivity(Intent(context, ProductDetailActivity::class.java).apply {
                    putExtra("id", model.id.toString())
                })
            }
            if (model.isLike == 1) {
                ivLike.imageTintList = ContextCompat.getColorStateList(context, R.color.blue)
            } else {
                ivLike.imageTintList = ContextCompat.getColorStateList(context, R.color.unlikeColor)
            }

            llLike.setOnClickListener {
                if (getPreference("isLogin", false)) {
                    if (model.isLike == 1) {
                        model.isLike = 0
                        model.totalLikes = (model.totalLikes ?: 0) - 1
                    } else {
                        model.totalLikes = (model.totalLikes ?: 0) + 1
                        model.isLike = 1
                    }
                    notifyItemChanged(holder.absoluteAdapterPosition)
                    likeUnlikeListener?.invoke(model, holder.absoluteAdapterPosition)
                } else {
                    loginListener?.invoke(model, holder.absoluteAdapterPosition)
                }

            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class MyViewHolder(val binding: ItemModelBinding) : RecyclerView.ViewHolder(binding.root)
}
