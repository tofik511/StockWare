package com.stockware.adapter

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.fragments.NewOrderDetailFragment
import com.stockware.fragments.SelectProductsFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.Supplier
import kotlinx.android.synthetic.main.item_select_supplier.view.*
import java.util.*


/*
    *RecyclerViewAdapter for selecting suppliers
 */

class SelectSupplierAdapter(
    val context: Context,
    val suppliers: ArrayList<Supplier>,
    val orderId: Int?,
    val string: String?
) : RecyclerView.Adapter<SelectSupplierAdapter.MyViewHolder>() {
    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            itemView.llSelectSupplier.setOnClickListener {
                Log.d("onclick", "yes")
                if (orderId != null) {
                    if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                            .equals(Constants.ENTERPRISE_SUBSCRIPTION) && suppliers[adapterPosition].email.isNullOrEmpty()
                    ) {
                        CommonMethods.showToastMessage(context, "Email not added of Supplier")
                    } else {
                        val bundle = Bundle()
                        bundle.putInt(Constants.ORDER_ID, orderId)
                        bundle.putInt(Constants.SUPPLIER_ID, suppliers[adapterPosition].id)
                        bundle.putString("supplierName", suppliers[adapterPosition].name)
                        bundle.putString("supplierCompanyName", suppliers[adapterPosition].company_name)
                        bundle.putString("supplierEmail", suppliers[adapterPosition].email)
                        if ((string.equals("OrderTabActivity")))
                            bundle.putString("activityName", "OrderTabActivity")
                        else
                            bundle.putString("activityName", NewOrderDetailFragment::class.java.name)
                        val selectProductsFragment = SelectProductsFragment()
                        selectProductsFragment.arguments = bundle
                        CommonMethods.replaceFragmentWithBackStack(
                            (context as OrderTabActivity).supportFragmentManager,
                            SelectProductsFragment().apply { arguments = bundle }
                        )
                    }
                } else {
                    //for order creation screen
                    val intent = Intent(Constants.INTENT_FILTER_SELECTED_SUPPLIER_ID)
                    intent.putExtra(Constants.SUPPLIER_ID, suppliers[adapterPosition].id)
                    intent.putExtra(
                        Constants.SUPPLIER_COMPANY,
                        suppliers[adapterPosition].company_name
                    )
                    LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
                    (context as OrderTabActivity).supportFragmentManager.beginTransaction().remove(
                        (context).supportFragmentManager.findFragmentById(R.id.fragmentContainer)!!
                    ).commit()
//                    getSupportFragmentManager().beginTransaction().
//                    remove(getSupportFragmentManager().findFragmentById(R.id.frame)).commit();
//                    (context as OrderTabActivity).onBackPressed()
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
                .inflate(R.layout.item_select_supplier, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return suppliers.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
        suppliers[position].let {
            itemView.tvSupplierCompanyName.text = it.company_name
            itemView.tvSupplierName.text = it.name
//            itemView.tvSupplierMobileNo.text = it.phone
        }

    }


}
