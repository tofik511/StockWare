package com.stockware.adapter

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoGetCommentsResponseItem
import kotlinx.android.synthetic.main.item_comment_list.view.*
import kotlinx.android.synthetic.main.item_user_recyclerview.view.*
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*

/*
    *RecyclerViewAdapter for adding users
 */
class CommentsRecyclerAdapter(
    var context: Context,
    private val comments: ArrayList<PojoGetCommentsResponseItem>
) : RecyclerView.Adapter<CommentsRecyclerAdapter.MyViewHolder>() {
    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_comment_list, viewGroup, false)
        )
    }

    override fun getItemCount(): Int {
        return comments.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {

        val itemView = holder.itemView
        comments[position].let {
            val dateFormat: DateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
            val date: Date = dateFormat.parse(it.created_at) //You will get date object relative to server/client timezone wherever it is parsed
            val formatter: DateFormat =
                SimpleDateFormat("yyyy-MM-dd") //If you need time just put specific format for time like 'HH:mm:ss'


            if(formatter.format(dateFormat.parse(it.created_at)).equals(formatter.format(Date()))){
                val timeFormat24 = SimpleDateFormat("HH:mm")
                val timeFormat12 = SimpleDateFormat("hh:mm a")
                itemView.tvTime.text=timeFormat12.format(timeFormat24.parse( SimpleDateFormat("HH:mm:ss").format(date)))
            }
            else
                itemView.tvTime.text =SimpleDateFormat("dd MMM yyyy").format(dateFormat.parse(it.created_at))



            itemView.tvName.text = it.name
            itemView.tvComment.text = it.comment
//            if(it.created_at.substring(0,10).equals(s.format(Date()))){
//
//            }
//            else
//                itemView.tvTime.text= SimpleDateFormat("yyyy-MM-dd").parse(it.created_at).toString()

            Log.d("tst",it.created_at.substring(0,10))
            Log.d("time",it.created_at)
            if (it.image != null) {
                itemView.tvProfilePic.visibility = View.GONE
                itemView.ivProfilePic.visibility=View.VISIBLE
                Glide.with(context).load(Constants.BASE_URL_IMAGE + it.image + Constants.IMAGE_SIZE)
                    .circleCrop()
                    .into(itemView.ivProfilePic)
            }else{
                itemView.tvProfilePic.visibility = View.VISIBLE
                itemView.ivProfilePic.visibility=View.GONE
                (itemView.tvProfilePic.getBackground() as GradientDrawable).setColor(CommonMethods.backgroundImageColor(it.name.substring(0,1),context))
                itemView.tvProfilePic.setText(it.name.substring(0,1).toUpperCase())
            }
        }

    }

    class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

    }

}
