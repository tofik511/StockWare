package com.stockware.adapter


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.utils.Constants
import com.stockware.webservices.PojoCategoryListItem
import kotlinx.android.synthetic.main.item_categories_name.view.*
import java.util.*

/*
    *RecyclerViewAdapter for adding category names
 */

class CategoryNameAdapter : RecyclerView.Adapter<CategoryNameAdapter.MyViewHolder> {
    var saveCheckedPositions = mutableListOf<Int>()
    private val context: Context
    private val categoryList: ArrayList<PojoCategoryListItem>
    var isClickable = true

    constructor(
        context: Context,
        categoryList: ArrayList<PojoCategoryListItem>, categoriesIdsSelected: ArrayList<Int>
    ) {
        this.context = context
        this.categoryList = categoryList
        saveCheckedPositions.clear()
        if (categoriesIdsSelected.size > 0)
            for (i in 0..categoryList.size - 1) {
                if (categoriesIdsSelected.contains(categoryList[i].id))
                    saveCheckedPositions.add(i)
            }
    }


    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            itemView.checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
//                    itemView.checkbox.isEnabled=false
//                    Handler(Looper.getMainLooper()).postDelayed({
//                        itemView.checkbox.isEnabled = true
//                    }, 1000)
                if (buttonView.isPressed) {
//                            if(adapterPosition!=-1)
//                           {
                    try {
                        val intent = Intent(Constants.INTENT_FILTER_SELECTED_CATEGORY)
                        intent.putExtra(Constants.CATEGORY_ID, categoryList[adapterPosition].id)
                        intent.putExtra("isChecked", isChecked)
                        LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
                        if (isChecked)
                            saveCheckedPositions.add(adapterPosition)
                        else
                            saveCheckedPositions.remove(adapterPosition)
                        notifyDataSetChanged()
                    } catch (ex: ArrayIndexOutOfBoundsException) {

                    }


                }


            }


        }
    }

    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_categories_name, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return categoryList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
        if (saveCheckedPositions != null) {
            itemView.checkbox.isChecked = saveCheckedPositions.contains(position)
        }
        itemView.tvCategoryName.text = categoryList[position].name
    }


}

