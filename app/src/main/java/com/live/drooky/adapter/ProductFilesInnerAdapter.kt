package com.live.drooky.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.activities.VIewModelActivity
import com.live.drooky.databinding.ItemLayoutProductInnerFilesBinding
import com.live.drooky.model.LibraryDetailResponse
import com.live.drooky.retrofit.ApiConstants
import java.util.ArrayList

class ProductFilesInnerAdapter(
    private var context: Context,
    val files: ArrayList<LibraryDetailResponse.Body.Folder.File>,
) : RecyclerView.Adapter<ProductFilesInnerAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemLayoutProductInnerFilesBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = files[holder.absoluteAdapterPosition]
        with(holder.binding) {
            tvFileName.text = model.original_name ?: ""

            root.setOnClickListener {
                Log.d("dfsgdggds",model.storage_key ?: "")
                context.startActivity(Intent(context, VIewModelActivity::class.java).apply {
                    putExtra("model", model.storage_key ?: "")
                })
            }
        }
    }

    override fun getItemCount(): Int {
        return files.size
    }

    class MyViewHolder(val binding: ItemLayoutProductInnerFilesBinding) :
        RecyclerView.ViewHolder(binding.root)
}
