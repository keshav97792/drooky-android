package com.live.drooky.model

class InboxResponse : ArrayList<InboxResponse.InboxResponseItem>(){
    data class InboxResponseItem(
        val blockstatus: Int? = null,
        val created: Int? = null,
        val createdAt: String? = null,
        val delete_id: Int? = null,
        val deletedId: Int? = null,
        val id: Int? = null,
        val is_organization_enable: Int? = null,
        val jobid: Int? = null,
        val lastMessage: String? = null,
        val lastMsgId: Int? = null,
        val lastName: String? = null,
        val msgType: Int? = null,
        val onlinestatus: Int? = null,
        val organization: String? = null,
        val typing: Int? = null,
        val unreadcount: Int? = null,
        val updatedAt: String? = null,
        val user2Id: Int? = null,
        val userEmail: String? = null,
        val userImage: String? = null,
        val userName: String? = null,
        val user_id: Int? = null,
        val userid: Int? = null,
        val usertype: Int? = null
    )
}