
package com.live.drooky.adapter
import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.live.drooky.databinding.ItemChatBinding
import com.live.drooky.model.ChatResponse
import com.live.drooky.retrofit.ApiConstants
import com.live.drooky.utils.convertTimestampToTime
import com.live.drooky.utils.getPreference
import com.live.drooky.utils.gone
import com.live.drooky.utils.visible

class ChatAdapter(var context : Context, val list:ArrayList<ChatResponse.ChatResponseItem>): RecyclerView.Adapter<ChatAdapter.HomeViewHolder>() {

    inner class HomeViewHolder(val binding: ItemChatBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
        return HomeViewHolder(ItemChatBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {
        val model = list[position]
        with(holder.binding) {
            if (model.SenderID.toString() == getPreference("uid", "")) {
                clUser.visible()
                clReceiver.gone()
                if (model.msgType == 0) {
                    tvMsg.text = model.message
                    llMsg.gone()
                    tvMsg.visible()
                } else {
                    Glide.with(context).load(ApiConstants.IMAGE_CHAT_URL + model.message).into(tvMsgImage)
                    llMsg.visible()
                    tvMsg.gone()
                }
                tvTime.text = model.createdAt?.let { convertTimestampToTime(it) }
            }
            else {
                clUser.gone()
                clReceiver.visible()
                if (model.msgType == 0) {
                    tvReceiverMsg.text = model.message
                    llReceiverMsg.gone()
                    tvReceiverMsg.visible()
                } else {
                    Glide.with(context).load(ApiConstants.IMAGE_CHAT_URL + model.message).into(tvReceiverImage)
                    llReceiverMsg.visible()
                    tvReceiverMsg.gone()
                }
                tvReceiverTime.text = model.createdAt?.let { convertTimestampToTime(it) }
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
