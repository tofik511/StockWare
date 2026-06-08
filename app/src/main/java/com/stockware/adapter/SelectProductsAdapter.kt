package com.stockware.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.fragments.SelectProductsFragment
import com.stockware.utils.Constants
import com.stockware.webservices.ProductsBySupplierId
import com.stockware.webservices.SelectProducts
import kotlinx.android.synthetic.main.item_categories_name.view.*
import kotlinx.android.synthetic.main.item_select_products.view.*
import kotlinx.android.synthetic.main.item_select_products.view.checkbox

/*
    *RecyclerViewAdapter for selecting products
 */
class SelectProductsAdapter(
    val context: Context,
    val productsList: ArrayList<ProductsBySupplierId>
) : RecyclerView.Adapter<SelectProductsAdapter.MyViewHolder>() {
    var saveCheckedPositions = ArrayList<Int>()
    var saveCheckedPositionsView = mutableListOf<Int>()
    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {

        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_select_products, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return productsList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
        if (saveCheckedPositionsView!= null) {
            itemView.checkbox.isChecked = saveCheckedPositionsView.contains(position)
        }
        productsList[position].let {
            itemView.tvProductName.text = it.name
            if(it.is_email_sent!=null && it.is_email_sent==1)
                itemView.tvProductName.setTextColor(ContextCompat.getColor(context, R.color.greenColor))
       else
                itemView.tvProductName.setTextColor(ContextCompat.getColor(context, R.color.primaryTextColor))

            if(SelectProductsFragment.productsListToSend[position].isSelected){
                itemView.checkbox.isChecked=true
                if(!saveCheckedPositions.contains(SelectProductsFragment.productsListToSend[position].id))
                    saveCheckedPositions.add(SelectProductsFragment.productsListToSend[position].id)
                if(!saveCheckedPositionsView.contains(position))
                saveCheckedPositionsView.add(position)
            }
            else{
                itemView.checkbox.isChecked=false
            }
        }
    }

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            val intent = Intent(Constants.INTENT_FILTER_SELECTED_PRODUCTS)
            itemView.tvProductName.setOnClickListener {
                if (itemView.checkbox.isChecked) {
                    itemView.checkbox.isChecked = false
                    saveCheckedPositionsView.remove(adapterPosition)
                    saveCheckedPositions.remove(productsList[adapterPosition].id)
                    SelectProductsFragment.productsListToSend[adapterPosition].isSelected=false
//
                } else {
                    itemView.checkbox.isChecked = true
                    saveCheckedPositionsView.add(adapterPosition)
                    saveCheckedPositions.add(productsList[adapterPosition].id)
                    SelectProductsFragment.productsListToSend[adapterPosition].isSelected=true
                }
//                intent.putExtra(Constants.PRODUCTS_ID, productsList[adapterPosition].id)
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
            }

            itemView.checkbox.setOnClickListener {
                //have to check getting is checked as true logically(check)
                if (itemView.checkbox.isChecked) {
                    itemView.checkbox.isChecked = true
                    saveCheckedPositionsView.add(adapterPosition)
                    saveCheckedPositions.add(productsList[adapterPosition].id)
                    SelectProductsFragment.productsListToSend[adapterPosition].isSelected=true
                } else {
                    itemView.checkbox.isChecked = false
                    intent.putExtra("isChecked", "false")
                    saveCheckedPositionsView.remove(adapterPosition)
                    saveCheckedPositions.remove(productsList[adapterPosition].id)
                    SelectProductsFragment.productsListToSend[adapterPosition].isSelected=false
                }
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
            }

        }

    }

    fun selectedProducts(): List<Int> {
        var list = ArrayList<Int>()
        list = saveCheckedPositions
        return list
    }


}
