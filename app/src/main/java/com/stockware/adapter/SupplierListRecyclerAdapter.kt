package com.stockware.adapter

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.AccountTabActivity
import com.stockware.fragments.AddSupplierFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.Supplier
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.item_supplier_recyclerview.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

/*
    *RecyclerViewAdapter for adding suppliers
 */
class SupplierListRecyclerAdapter(
    val context: Context,
    var suppliersList: ArrayList<Supplier>
) : RecyclerView.Adapter<SupplierListRecyclerAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_supplier_recyclerview, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return suppliersList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
        if(suppliersList.size==0)
            itemView.tvNoSupplierAdded.visibility=View.VISIBLE
        else{
            suppliersList[position].let {
                itemView.tvSupplierCompanyName.text = it.company_name
                itemView.tvSupplierCompany.text = it.name
                itemView.tvSupplierEmail.text = it.email

//                if(!it.phone.substring(0,3).equals("+61") || !it.phone.substring(0,1).equals("0") )
//                    itemView.tvPhone.text="0" + it.phone
//                else
                if(it.phone.isNullOrEmpty() || it.phone.equals(""))
                    itemView.tvPhone.visibility=View.INVISIBLE
                else{
                    itemView.tvPhone.visibility=View.VISIBLE
                    itemView.tvPhone.text = it.country_code+it.phone
                }

            }
        }


    }

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            itemView.ivDelete.setOnClickListener {
                val builder = AlertDialog.Builder(context)
                builder.setTitle(context.getString(R.string.deleteSupplier))
                builder.setMessage(context.getString(R.string.deleteMsg)+
                        suppliersList[adapterPosition].name+context.getString(R.string.fromSupplierList))
                builder.setPositiveButton(context.getString(R.string.yes)) { dialog, which ->
                    CommonMethods.showProgressDialog(context)

                    RestClient.get().deleteSupplier(suppliersList[adapterPosition].id).enqueue(object :
                        Callback<PojoMessageResponse> {
                        override fun onFailure(call: Call<PojoMessageResponse>, t: Throwable) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("onFailure", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<PojoMessageResponse>,
                            response: Response<PojoMessageResponse>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            if (response.body() != null && response.isSuccessful) {
                                suppliersList.removeAt(adapterPosition)
                                notifyDataSetChanged()

                                if(suppliersList.size==0)
                                  {
                                      val intent = Intent(Constants.INTENT_FILTER_UPDATE_SUPPLIER_LIST)
                                      LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
                                  }

                                Log.d("suplierList",suppliersList.size.toString())
                                //getting and updating data from api
                                RestClient.get().getProfile()
                                    .enqueue(object : Callback<PojoProfile> {
                                        override fun onFailure(
                                            call: Call<PojoProfile>,
                                            t: Throwable
                                        ) {
                                            Log.d("failure", t.message.toString())
                                        }
                                        override fun onResponse(
                                            call: Call<PojoProfile>,
                                            response: Response<PojoProfile>
                                        ) {
                                            if (response.body() != null && response.isSuccessful) {
                                                Log.d("code", response.code().toString())

                                                ApplicationGlobal.prefsManager.setProfile(
                                                    Gson().toJson(
                                                        response.body()
                                                    )
                                                )
                                                ApplicationGlobal.profile = response.body()
                                            } else {
                                                CommonMethods.showErrorMessage(
                                                    context,
                                                    response.errorBody()!!,response.code().toString(),  context as AccountTabActivity,
                                                    (context).supportFragmentManager
                                                )
                                            }
                                        }
                                    })

                            } else {
                                CommonMethods.showErrorMessage(
                                    context,
                                    response.errorBody()!!,response.code().toString(),  context as AccountTabActivity,
                                    (context).supportFragmentManager
                                )
                            }
                        }

                    })
                    dialog.dismiss()
                }
                builder.setNegativeButton(R.string.no,
                    DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
                val dialog = builder.create()
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                        .setTextColor(ContextCompat.getColor(context, R.color.secondaryTextColor))
                }
                dialog.show()
            }
            itemView.ivEditSupplier.setOnClickListener {
                val bundle=Bundle()
                bundle.putInt(Constants.SUPPLIER_ID,suppliersList[adapterPosition].id)
//                val addSupplierFragment = AddSupplierFragment()
//                addSupplierFragment.arguments = bundle
                CommonMethods.replaceFragmentWithBackStack(
                    (context as AccountTabActivity).supportFragmentManager,
                    AddSupplierFragment().apply { arguments=bundle }
                )
            }

        }
    }
}


