package com.live.drooky.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.live.drooky.activities.ChatActivity
import com.live.drooky.databinding.ItemMessageBinding
import com.live.drooky.databinding.ItemMySavedLocationsBinding
import com.live.drooky.model.InboxResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.utils.convertTimestampToTime
import com.live.drooky.utils.formatTimestampTo12Hour
import com.live.drooky.utils.getPreference

class MessagesAdapter(private var context : Context, var list: ArrayList<InboxResponse.InboxResponseItem>) : RecyclerView.Adapter<MessagesAdapter.MyViewHolder>() {
    var onItemClickListener: ((pos: Int, type: String) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[position]
        with(holder.binding){
            tvName.text = model.userName
            if(model.msgType == 1){
                tvMsg.text = "Image"
            }else{
                tvMsg.text = model.lastMessage
            }
            tvTime.text = model.updatedAt?.let { formatTimestampTo12Hour(it) }
            Glide.with(context).load(ApiConstants.IMAGE_BASE_URL+model.userImage).into(ivExercise)
        }
        holder.itemView.setOnClickListener {

            val uid = if(getPreference("uid","") == model.userid.toString()){
                model.user2Id.toString()
            }else{
                model.userid.toString()

            }
            context.startActivity(Intent(context, ChatActivity::class.java).apply {
                putExtra("id",model.jobid.toString())
                putExtra("uid2",uid)
            })
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class MyViewHolder(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)
}
