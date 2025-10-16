package com.live.drooky.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.databinding.ItemLayoutProductFilesBinding
import com.live.drooky.model.LibraryDetailResponse
import com.live.drooky.utils.gone
import com.live.drooky.utils.visible

class ProductFilesAdapter(
    private var context: Context,
    val filesList: ArrayList<LibraryDetailResponse.Body.Folder>,
) : RecyclerView.Adapter<ProductFilesAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemLayoutProductFilesBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = filesList[holder.absoluteAdapterPosition]
        val adapter = ProductFilesInnerAdapter(context,model.files ?: ArrayList())
        holder.binding.rvInProgress.adapter = adapter

        with(holder.binding){
            tvFileName.text = model.folder_name ?: ""
            tvTotalFiles.text = buildString {
                append((model.files?.size ?: 0))
                if ((model.files?.size ?: 0 )> 1){
                    append(" Files")
                }else{
                    append(" File")
                }
            }
            if (model.isSelected){
                holder.binding.rvInProgress.visible()
            }else{
                holder.binding.rvInProgress.gone()
            }
        }
        holder.binding.root.setOnClickListener {
            model.isSelected = !model.isSelected
            notifyItemChanged(holder.absoluteAdapterPosition)
        }
    }

    override fun getItemCount(): Int {
        return filesList.size
    }

    class MyViewHolder(val binding: ItemLayoutProductFilesBinding) : RecyclerView.ViewHolder(binding.root)
}
