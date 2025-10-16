package com.live.drooky.model

class ChatResponse : ArrayList<ChatResponse.ChatResponseItem>(){
    data class ChatResponseItem(
        val ReceiverId: Int? = null,
        val ReceiverImage: String? = null,
        val ReceiverName: String? = null,
        val SenderID: Int? = null,
        val SenderImage: String? = null,
        val SenderName: String? = null,
        val createdAt: Long? = null,
        val id: Int? = null,
        val message: String? = null,
        val msgType: Int? = null,
        val receiver_is_organization_enable: Int? = null,
        val receiver_organization : String? = null,
        val sender_is_organization_enable: Int? = null,
        val sender_organization : String? = null
    )
}