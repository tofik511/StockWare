package com.stockware.adapter

import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.fragments.CommentsFragment
import com.stockware.fragments.NewOrderDetailFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.utils.GlideApp
import com.stockware.webservices.PojoNotificationResponseItem
import kotlinx.android.synthetic.main.item_notification_list.view.*
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*


/*
    *RecyclerViewAdapter for adding users
 */
class NotificationRecyclerAdapter(
    val context: Context,
    val notificationList: ArrayList<PojoNotificationResponseItem>
) : RecyclerView.Adapter<NotificationRecyclerAdapter.MyViewHolder>() {

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {

            itemView.cvNotification.setOnClickListener {
                Log.d("onClick","noti")
                val intent = Intent(context, OrderTabActivity::class.java)
               if(notificationList[adapterPosition].notification_type==Constants.NOTIFICATION_CREATE_ORDER ||
                   notificationList[adapterPosition].notification_type==Constants.NOTIFICATION_ORDER_COMPLETE ||
                   notificationList[adapterPosition].notification_type==Constants.NOTIFICATION_COMMENT  ){
                   intent.putExtra(Constants.FRAG_NAME, (NewOrderDetailFragment::class.java.name))
                   intent.putExtra(Constants.ORDER_ID,notificationList[adapterPosition].order_id)
                   context.startActivity(intent)
               }
//                else if(notificationList[adapterPosition].notification_type==Constants.NOTIFICATION_COMMENT){
//                   intent.putExtra(Constants.FRAG_NAME, (CommentsFragment::class.java.name))
//                   intent.putExtra(Constants.ORDER_ID,notificationList[adapterPosition].order_id)
//                   context.startActivity(intent)
//               }
            }
        }
    }
    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_notification_list, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return notificationList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView

        notificationList[position].let {

            val dateFormat: DateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
            val formatter: DateFormat =
                SimpleDateFormat("yyyy-MM-dd") //If you need time just put specific format for time like 'HH:mm:ss'

            //to correct
            if (formatter.format(dateFormat.parse(it.created_at))
                    .equals(formatter.format(Date()))
            ) {
                val timeFormat24 = SimpleDateFormat("HH:mm")
                val timeFormat12 = SimpleDateFormat("hh:mm a")
                itemView.tvNotificationTime.text =
                    CommonMethods.getUTCtoLocalTime(
                        it.created_at,
                            "hh:mm a"
                        )

//                    timeFormat12.format(
//                    timeFormat24.parse(SimpleDateFormat("HH:mm:ss").format(dateFormat.parse(it.created_at)))
//                )
            } else
                itemView.tvNotificationTime.text =
                    SimpleDateFormat("dd MMM yyyy").format(dateFormat.parse(it.created_at))

            if (it.notification_type == Constants.NOTIFICATION_ADMIN || it.notification_type == Constants.NOTIFICATION_PLAN_RENEW) {
                itemView.tvNotificationPic.visibility = View.GONE
                GlideApp.with(context)
                    .load(R.mipmap.ic_launcher)
                    .circleCrop()
                    .into(itemView.ivNotification)

            } else if (it.image != null && it.image!="") {
                itemView.tvNotificationPic.visibility = View.GONE
                GlideApp.with(context)
                    .load(Constants.BASE_URL_IMAGE + it.image + Constants.IMAGE_SIZE)
                    .placeholder(R.drawable.circular_placeholder).circleCrop()
                    .into(itemView.ivNotification)
            } else if(it.name!=null && it.name!="") {
                itemView.tvNotificationPic.visibility = View.VISIBLE
                (itemView.tvNotificationPic.getBackground() as GradientDrawable).setColor(
                    CommonMethods.backgroundImageColor(
                       it.name.substring(
                            0,
                            1
                        ), context
                    )
                )
                itemView.tvNotificationPic.setText(
                    it.name.substring(0, 1).toUpperCase()
                )
            }
            itemView.tvNotificationHeading.text = notificationList[position].title
            itemView.tvNotificationMsg.text = notificationList[position].message

        }
        if (notificationList[position].is_seen == 0) {
            itemView.rlNotification.setBackgroundColor(
                ContextCompat.getColor(
                    context,
                    R.color.colorRed25Opacity
                )
            )
            itemView.ivNotification.background =
                ContextCompat.getDrawable(context, R.drawable.pic_bg_red_stroke)
            itemView.tvNotificationTime.setTextColor(
                ContextCompat.getColor(
                    context,
                    R.color.colorAccent
                )
            )
        } else {
            itemView.rlNotification.background =
                ContextCompat.getDrawable(context, R.drawable.profile_texts_bg)
            itemView.ivNotification.background =
                ContextCompat.getDrawable(context, R.drawable.pic_bg_grey_stroke)
            itemView.tvNotificationTime.setTextColor(
                ContextCompat.getColor(
                    context,
                    R.color.secondaryTextColor
                )
            )
        }
    }

}
