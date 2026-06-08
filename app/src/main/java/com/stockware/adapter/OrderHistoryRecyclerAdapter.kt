package com.stockware.adapter


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnTouchListener
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.fragments.CommentsFragment
import com.stockware.fragments.NewOrderDetailFragment
import com.stockware.fragments.SelectSupplierFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoGetOrdersResponseItem
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.item_order_list.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


/*
    *RecyclerViewAdapter for orderHistory
 */
class OrderHistoryRecyclerAdapter(
    val context: Context,
    private val ordersList: ArrayList<PojoGetOrdersResponseItem>
) : RecyclerView.Adapter<OrderHistoryRecyclerAdapter.MyViewHolder>() {

    var isClicked=false
    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        @SuppressLint("ClickableViewAccessibility")
        fun init() {
                      itemView.tvComments.setOnClickListener {
                val intent = Intent(context, OrderTabActivity::class.java)
                intent.putExtra(Constants.ORDER_ID,ordersList[adapterPosition].id)
                intent.putExtra(Constants.FRAG_NAME, (CommentsFragment::class.java.name))
                context.startActivity(intent)
            }

            itemView.tvSendSupplier.setOnClickListener {
                val intent = Intent(context, OrderTabActivity::class.java)
                intent.putExtra(Constants.ORDER_ID,ordersList[adapterPosition].id)
//                intent.putExtra(Constants.FRAG_NAME, (SelectProductsFragment::class.java.name))
                intent.putExtra(Constants.FRAG_NAME, (SelectSupplierFragment::class.java.name))
                context.startActivity(intent)
            }

//            itemView.switchOrderToggle.setOnClickListener{
//                isClicked=true
//                if (itemView.switchOrderToggle.isChecked) {
//                    itemView.tvSendSupplier.visibility = View.GONE
//                    itemView.tvStatusValue.text = context.resources.getString(R.string.completed)
//                    itemView.tvStatusValue.setTextColor(context.getColor(R.color.greenColor))
//                    itemView.tvToggleText.text = context.resources.getString(R.string.yes)
//                    if(isClicked){
//                        changeStatus(ordersList[adapterPosition].id,ordersList[adapterPosition].order_number,Constants.RECEIVED)
//                        isClicked=false
//                    }
//                } else if (!itemView.switchOrderToggle.isChecked) {
//                    if(ordersList[adapterPosition].supplier == 1)
//                    itemView.tvSendSupplier.visibility = View.VISIBLE
//                    itemView.tvStatusValue.text = context.resources.getString(R.string.inProgress)
//                    itemView.tvStatusValue.setTextColor(context.getColor(R.color.yellowColor))
//                    itemView.tvToggleText.text = context.resources.getString(R.string.no)
//                    if(isClicked){
//                        changeStatus(ordersList[adapterPosition].id,ordersList[adapterPosition].order_number,Constants.IN_PROGRESS)
//                        isClicked=false
//                    }
//                }
//            }
//          itemView.switchOrderToggle.setOnCheckedChangeListener { buttonView, isChecked ->
//              isClicked=true
//              if (itemView.switchOrderToggle.isChecked) {
//                  itemView.tvSendSupplier.visibility = View.GONE
//                  itemView.tvStatusValue.text = context.resources.getString(R.string.completed)
//                  itemView.tvStatusValue.setTextColor(context.getColor(R.color.greenColor))
//                  itemView.tvToggleText.text = context.resources.getString(R.string.yes)
//                  if(isClicked){
//                      changeStatus(ordersList[adapterPosition].id,ordersList[adapterPosition].order_number,Constants.RECEIVED)
//                      isClicked=false
//                  }
//              } else if (!itemView.switchOrderToggle.isChecked) {
//                  if(ordersList[adapterPosition].supplier == 1)
//                      itemView.tvSendSupplier.visibility = View.VISIBLE
//                  itemView.tvStatusValue.text = context.resources.getString(R.string.inProgress)
//                  itemView.tvStatusValue.setTextColor(context.getColor(R.color.yellowColor))
//                  itemView.tvToggleText.text = context.resources.getString(R.string.no)
//                  if(isClicked){
//                      changeStatus(ordersList[adapterPosition].id,ordersList[adapterPosition].order_number,Constants.IN_PROGRESS)
//                      isClicked=false
//                  }
//              }
//          }
            itemView.switchOrderToggle.setOnTouchListener(OnTouchListener { view, motionEvent ->
                isClicked = true
                false
            })

            itemView.switchOrderToggle.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
                if (isClicked) {
                    isClicked = false
                    if (isChecked) {
                        itemView.tvSendSupplier.visibility = View.GONE
                        itemView.tvStatusValue.text = context.resources.getString(R.string.completed)
                        itemView.tvStatusValue.setTextColor(context.getColor(R.color.greenColor))
                        itemView.tvToggleText.text = context.resources.getString(R.string.yes)
                        changeStatus(ordersList[adapterPosition].id,ordersList[adapterPosition].order_number,Constants.RECEIVED)

                    } else {
                        if(ordersList[adapterPosition].supplier == 1)
                            itemView.tvSendSupplier.visibility = View.VISIBLE
                        itemView.tvStatusValue.text = context.resources.getString(R.string.inProgress)
                        itemView.tvStatusValue.setTextColor(context.getColor(R.color.yellowColor))
                        itemView.tvToggleText.text = context.resources.getString(R.string.no)
                        changeStatus(ordersList[adapterPosition].id,ordersList[adapterPosition].order_number,Constants.IN_PROGRESS)

                    }
                }
            })
            itemView.rlOrderDetails.setOnClickListener {
                val intent = Intent(context, OrderTabActivity::class.java)
                intent.putExtra(Constants.ORDER_ID,ordersList[adapterPosition].id)
                intent.putExtra(Constants.ORDER_DATE,ordersList[adapterPosition].created_at)
                intent.putExtra(Constants.COMMENT_COUNT,ordersList[adapterPosition].comment_count)
                intent.putExtra(Constants.ORDER_STATUS,ordersList[adapterPosition].status)
                intent.putExtra(Constants.ORDER_NUMBER,ordersList[adapterPosition].order_number)
//                intent.putExtra(Constants.FRAG_NAME, (OrderDetailFragment::class.java.name))
                intent.putExtra(Constants.FRAG_NAME, (NewOrderDetailFragment::class.java.name))
                context.startActivity(intent)
            }

        }
    }


    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_order_list, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return ordersList.size
    }
    

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView

        if(ordersList[position].ordered_at!=null)
        itemView.tvDate.text = CommonMethods.getUTCtoLocalTime(ordersList[position].ordered_at,context.getString(R.string.datePattern))

        if(ordersList[position].comment_count==0)
            itemView.tvComments.text=context.getString(R.string.addComment)
        else if(ordersList[position].comment_count==1)
            itemView.tvComments.text=  ordersList[position].comment_count.toString()+ context.getString(R.string.comment)
       else
        itemView.tvComments.text = ordersList[position].comment_count.toString()+context.getString(R.string.comments)

        if(ordersList[position].supplier == 1)
            itemView.tvSendSupplier.visibility=View.VISIBLE
        else
            itemView.tvSendSupplier.visibility=View.GONE

        if (ordersList[position].status == 0) {
            itemView.switchOrderToggle.isChecked = false
            itemView.tvStatusValue.text = context.resources.getString(R.string.inProgress)
            itemView.tvStatusValue.setTextColor(context.getColor(R.color.yellowColor))
            itemView.tvToggleText.text = context.resources.getString(R.string.no)
        } else if (ordersList[position].status == 1) {
            itemView.tvSendSupplier.visibility = View.GONE
            itemView.switchOrderToggle.isChecked = true
            itemView.tvStatusValue.text = context.resources.getString(R.string.completed)
            itemView.tvStatusValue.setTextColor(context.getColor(R.color.greenColor))
            itemView.tvToggleText.text = context.resources.getString(R.string.yes)
        }


    }

fun changeStatus(orderId:Int,orderNumber:String,status:Int){
    if (!CommonMethods.isNetworkConnected(context)) {
        CommonMethods.showToastMessage(
            context,
            context.getString(R.string.networkErrorMsg)
        )
    }
    else {
        val hashMap = HashMap<String, Any>()
        hashMap["order_id"] = orderId
        hashMap["status"] = status

        CommonMethods.showProgressDialog(context)
        RestClient.get().editOrder(hashMap)
            .enqueue(object : Callback<PojoMessageResponse> {
                override fun onFailure(
                    call: Call<PojoMessageResponse>,
                    t: Throwable
                ) {
                    CommonMethods.dismissProgressDialog()
                    Log.d("failure ", t.message.toString())
                }

                override fun onResponse(
                    call: Call<PojoMessageResponse>,
                    response: Response<PojoMessageResponse>
                ) {
                    CommonMethods.dismissProgressDialog()
                    Log.d("code", response.code().toString())
                    if (response.body() != null && response.isSuccessful) {
                        if(status==Constants.RECEIVED)
                        CommonMethods.showToastMessage(
                            context,
                            context.getString(R.string.orderReceived)
                        )
                        else
                            CommonMethods.showToastMessage(
                                context,
                                context.getString(R.string.orderInProgress)
                            )
                        val intent = Intent(Constants.INTENT_FILTER_MY_ORDERS)
                        intent.putExtra(Constants.ORDER_STATUS, "updatedStatus")
                        LocalBroadcastManager.getInstance(context).sendBroadcast(intent)

                    } else {
                        CommonMethods.dismissProgressDialog()
                        CommonMethods.showErrorMessage(
                            context,
                            response.errorBody()!!,response.code().toString(),  context as OrderTabActivity,
                            (context).supportFragmentManager
                        )
                    }
                }
            })
    }
}

}
