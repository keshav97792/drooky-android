package com.live.drooky.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.live.drooky.R
import com.live.drooky.activities.ChatActivity
import com.live.drooky.activities.VIewModelActivity
import com.live.drooky.databinding.ItemOrderHistoryBinding
import com.live.drooky.model.BookingHistoryResponse
import com.live.drooky.utils.formatDate
import com.live.drooky.utils.getRandomAlphabetPair
import com.live.drooky.utils.gone
import com.live.drooky.utils.visible
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class InProgressOrderAdapter(
    private var context: Context,
    var list: ArrayList<BookingHistoryResponse.Body>,
    var type: Int
) : RecyclerView.Adapter<InProgressOrderAdapter.MyViewHolder>() {
    var onItemClickListener: ((pos: Int, clickType: String, model: BookingHistoryResponse.Body) -> Unit)? =
        null
    val decimalFormatSymbols = DecimalFormatSymbols(Locale.US)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding =
            ItemOrderHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SuspiciousIndentation", "SetTextI18n")
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        with(holder.binding) {
            if (!list[position].order_id.isNullOrEmpty()){
                Log.d("jhsjhsvfdsfdsfg",list[position].order_id.toString())
                tvOrderNo.text = context.getString(R.string.order_number_1) + list[position].order_id
            }else{
                tvOrderNo.text = context.getString(R.string.order_number_1)+ list[position].printer_type + formatDate(
                    list[position].createdAt ?: "", "yyyyMMdd"
                ) + getRandomAlphabetPair() + list[position].id
            }

            tv4.text = context.getString(R.string.order_type) + list[position].printer_type
            tvOrderDate.text =
                context.getString(R.string.order_date) + formatDate(list[position].createdAt ?: "", "yyyy-MM-dd")
            tvQuantity.text = context.getString(R.string.quantity_x) + list[position].print_quantity
            val decimalFormat = DecimalFormat("0.00",decimalFormatSymbols)
            val finalPrice = decimalFormat.format((list[position].amount ?: "0.0").toDouble() - (list[position].discount_price ?: "0.0").toDouble())
            tvOrderTotal.text = "€$finalPrice"
                    if (list[position].tracking.isNullOrEmpty()) {
                tvTracking.text = "---"
            } else {
                tvTracking.text = list[position].tracking
            }
            if (list[position].courier.isNullOrEmpty()) {
                tvCourier.text = "---"
            } else {
                tvCourier.text = list[position].courier
            }

            tvViewModel.setOnClickListener {
                val intent = Intent(context, VIewModelActivity::class.java)
                intent.putExtra("model", list[position].image ?: "")
                context.startActivity(intent)
            }

            when (list[position].status) {
                1 -> {
                    llInProgressChatCancel.visible()
                    tvStatus.text = buildString { append(context.getString(R.string.in_progress)) }
                    llShipmentReceived.gone()

                }

                3 -> {
                    tvStatus.text = buildString { append(context.getString(R.string.cancelled_by_me)) }
                    llInProgressChatCancel.gone()
                    llShipmentReceived.gone()
                }

                5 -> {
                    llInProgressChatCancel.gone()
                    tvStatus.text = buildString { append(context.getString(R.string.on_hold)) }
                    llShipmentReceived.gone()
                }

                8 -> {
                    llInProgressChatCancel.gone()
                    tvStatus.text = buildString { append(context.getString(R.string.cancelled_by_client)) }
                    llShipmentReceived.gone()
                }

                6 -> {
                    llInProgressChatCancel.gone()
                    tvStatus.text = buildString { append(context.getString(R.string.order_shipped)) }
                    llShipmentReceived.visible()
                }

                4 -> {
                    llInProgressChatCancel.gone()
                    tvStatus.text = buildString { append(context.getString(R.string.completed_3)) }
                    llShipmentReceived.gone()

                }

                else -> {
                    llInProgressChatCancel.visible()
                    tvStatus.text = buildString { append(context.getString(R.string.in_progress)) }
                    llShipmentReceived.gone()

                }
            }

            tvSupplierOrganization.text = list[position].supplierOrganization ?: "---"
            when (type) {
                1 -> {
                    llReOrderPrint.visibility = View.GONE
                    llOrderViewRating.visibility = View.GONE
                    tvStatus.setTextColor(ContextCompat.getColor(context, R.color.yellow))
                }

                2 -> {
                    llInProgressChatCancel.visibility = View.GONE
                    llReOrderPrint.visibility = View.GONE
                    if (list[position].is_rate == 0) {
                        viewRating.text = context.getString(R.string.rate_supplier_1)
                    } else {
                        viewRating.text = context.getString(R.string.view_rating_2)
                    }

                    llOrderViewRating.visibility = View.VISIBLE
                    tvStatus.setTextColor(ContextCompat.getColor(context, R.color.green))
                }

                3 -> {
                    llInProgressChatCancel.visibility = View.GONE
                    llReOrderPrint.visibility = View.VISIBLE
                    llOrderViewRating.visibility = View.GONE
                    tvStatus.setTextColor(ContextCompat.getColor(context, R.color.white))
                }
            }

            tvCancelOrder.setOnClickListener {
                onItemClickListener?.invoke(position, "cancel", list[position])
            }

            tvChat.setOnClickListener {
                onItemClickListener?.invoke(position, "chat", list[position])
            }

            viewRating.setOnClickListener {
                onItemClickListener?.invoke(position, "viewRating", list[position])
            }

            tvViewPrintDetails.setOnClickListener {
                onItemClickListener?.invoke(position, "print", list[position])
            }
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    class MyViewHolder(val binding: ItemOrderHistoryBinding) : RecyclerView.ViewHolder(binding.root)
}
