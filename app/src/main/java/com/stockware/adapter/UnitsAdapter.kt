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
import com.stockware.dialog_fragments.AddUnitFragment
import com.stockware.dialog_fragments.EditUnitFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.PojoUnitsResponeItem
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.item_units.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

/*
    *RecyclerViewAdapter for Units
 */
class UnitsAdapter(
    val context: Context,
    var unitsList: ArrayList<PojoUnitsResponeItem>
) : RecyclerView.Adapter<UnitsAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_units, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return unitsList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
        itemView.tvUnitName.text = unitsList[position].unit
    }

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {

            itemView.ivEditUnit.setOnClickListener {
//                val bundle = Bundle()
//                bundle.putInt("category_id", categoryList[adapterPosition].id)
//                bundle.putString("image", categoryList[adapterPosition].image)
//                bundle.putString("name", categoryList[adapterPosition].name)
//                val editCategoryDialogFragment = EditCategoryDialogFragment()
//                editCategoryDialogFragment.setArguments(bundle)
//                editCategoryDialogFragment.show(
//                    (context as MainActivity).supportFragmentManager,
//                    "addCategory"
//                )
                val bundle = Bundle()
                bundle.putString(Constants.UNIT_NAME, unitsList[adapterPosition].unit)
                bundle.putInt(Constants.UNIT_ID, unitsList[adapterPosition].id)
                val editUnitFragment = EditUnitFragment()
                editUnitFragment.arguments = bundle
                editUnitFragment.show(
                    (context as AccountTabActivity).supportFragmentManager,
                    "addUnit"
                )
            }
            itemView.ivDelete.setOnClickListener {
                val builder = AlertDialog.Builder(context)
                builder.setTitle(context.getString(R.string.deleteUnit))
                builder.setMessage(context.getString(R.string.sureDeleteUnitMsg))
                builder.setPositiveButton(context.getString(R.string.del)) { dialog, which ->
                    CommonMethods.showProgressDialog(context)

                    RestClient.get().deleteUnit(unitsList[adapterPosition].id).enqueue(object :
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
                                unitsList.removeAt(adapterPosition)
                                notifyDataSetChanged()

                                if(unitsList.size==0)
                                {
                                    val intent = Intent(Constants.INTENT_FILTER_ADD_UNIT)
                                    LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
                                }

                                Log.d("suplierList",unitsList.size.toString())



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
                builder.setNegativeButton(R.string.cancel,
                    DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
                val dialog = builder.create()
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                        .setTextColor(ContextCompat.getColor(context, R.color.secondaryTextColor))
                }
                dialog.show()
            }

        }
    }
}


