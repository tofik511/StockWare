package com.stockware.adapter


import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.item_sort_by.view.*


/*
    *RecyclerViewAdapter for adding templates
 */

class SortByAdapter(var context: Context, var sortByList: Array<String>) :
    RecyclerView.Adapter<SortByAdapter.MyViewHolder>() {
    var checkedPosition = 0 // by default first selected
//    var default = false
    val intent = Intent(Constants.INTENT_FILTER_APPLY_FILTERS)

  inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
       fun init(){
           itemView.radiobtn.setOnClickListener(View.OnClickListener {

             Log.d("str",sortByList[adapterPosition].toString())

               if(sortByList[adapterPosition].equals(context.getString(R.string.catAsc)))
                intent.putExtra(Constants.SORT, Constants.CATEGORY_ASCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.catDsc)))
                   intent.putExtra(Constants.SORT, Constants.CATEGORY_DESCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.proAsc)))
                   intent.putExtra(Constants.SORT, Constants.PRODUCT_ASCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.proDsc)))
                   intent.putExtra(Constants.SORT, Constants.PRODUCT_DESCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.recAsc)))
                   intent.putExtra(Constants.SORT, Constants.RECEIVED_ASCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.recDsc)))
                   intent.putExtra(Constants.SORT, Constants.RECEIVED_DESCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.purAsc)))
                   intent.putExtra(Constants.SORT, Constants.PURCHASED_ASCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.purDsc)))
                   intent.putExtra(Constants.SORT, Constants.PURCHASED_DESCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.reqAsc)))
                   intent.putExtra(Constants.SORT, Constants.REQUIRED_ASCENDING)
               else if(sortByList[adapterPosition].equals(context.getString(R.string.reqDsc)))
                   intent.putExtra(Constants.SORT, Constants.RECEIVED_DESCENDING)

               LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
               checkedPosition = adapterPosition
               notifyDataSetChanged()
           })
        }
    }

    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_sort_by, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return sortByList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
        itemView.tvCategory.text = sortByList[position]
        itemView.radiobtn.isChecked = checkedPosition == position

//        if(!default){
//            intent.putExtra(Constants.SORT, Constants.CATEGORY_ASCENDING)
//            LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
//            default=true
//        }
    }


}


