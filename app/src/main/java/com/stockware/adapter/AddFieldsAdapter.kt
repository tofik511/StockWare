package com.stockware.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.dialog_fragments.EditFieldNameFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.item_field_recyclerview.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.collections.set


/*
    *RecyclerViewAdapter for adding fields
 */
class AddFieldsAdapter(
    var context: Context,
    var fieldsList: ArrayList<Field>? = null,
    var fields: ArrayList<FieldCreate>,
    var orderId: Int? = null
) :
    RecyclerView.Adapter<AddFieldsAdapter.MyViewHolder>() {
    var editOrder = mutableListOf<FieldOrder>()

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            itemView.ivDeleteField.setOnClickListener {
                if (fieldsList != null) {
                    if (!CommonMethods.isNetworkConnected(context))
                        CommonMethods.showToastMessage(
                            context,
                            context.getString(R.string.networkErrorMsg)
                        )
                    else {
                        CommonMethods.showProgressDialog(context)
                        val hashMap = HashMap<String, Any>()
                        if (orderId != null) {
                            hashMap["order_id"] = orderId!!
                            hashMap["field_id"] = fieldsList!![adapterPosition].field_id
                            RestClient.get().deleteFieldsEditTemplate(hashMap)
                                .enqueue(object : Callback<PojoMessageResponse> {
                                    override fun onFailure(
                                        call: Call<PojoMessageResponse>,
                                        t: Throwable
                                    ) {
                                        CommonMethods.dismissProgressDialog()
                                        CommonMethods.showToastMessage(
                                            context,
                                            context.getString(R.string.timeOutMsg)
                                        )
                                        Log.d("failure ", t.message.toString())
                                    }

                                    override fun onResponse(
                                        call: Call<PojoMessageResponse>,
                                        response: Response<PojoMessageResponse>
                                    ) {
                                        CommonMethods.dismissProgressDialog()
                                        Log.d("code", response.code().toString())
                                        if (response.body() != null && response.isSuccessful) {
                                            fieldsList!!.removeAt(adapterPosition)
                                            notifyItemRemoved(adapterPosition)
                                            CommonMethods.showToastMessage(
                                                context,
                                                response.body()!!.message
                                            )
                                            val intent =
                                                Intent(Constants.INTENT_FILTER_UPDATE_FIELDS)
                                            intent.putExtra(
                                                Constants.UPDATE_FIELDS,
                                                Constants.EDIT_TEMPLATE_ADD_FIELD
                                            )
                                            LocalBroadcastManager.getInstance(context)
                                                .sendBroadcast(intent)
                                        } else {
                                            CommonMethods.showErrorMessage(
                                                context,
                                                response.errorBody()!!,
                                                response.code().toString(),
                                                context as OrderTabActivity,
                                                (context as OrderTabActivity).supportFragmentManager
                                            )
                                        }
                                    }
                                })
                        } else {
                            hashMap["field_id"] = fieldsList!![adapterPosition].id
                            RestClient.get().deleteFields(hashMap)
                                .enqueue(object : Callback<PojoMessageResponse> {
                                    override fun onFailure(
                                        call: Call<PojoMessageResponse>,
                                        t: Throwable
                                    ) {
                                        CommonMethods.dismissProgressDialog()
                                        CommonMethods.showToastMessage(
                                            context,
                                            context.getString(R.string.timeOutMsg)
                                        )
                                        Log.d("failure ", t.message.toString())
                                    }

                                    override fun onResponse(
                                        call: Call<PojoMessageResponse>,
                                        response: Response<PojoMessageResponse>
                                    ) {
                                        CommonMethods.dismissProgressDialog()
                                        Log.d("code", response.code().toString())
                                        if (response.body() != null && response.isSuccessful) {
                                            fieldsList!!.removeAt(adapterPosition)
                                            notifyItemRemoved(adapterPosition)
                                            CommonMethods.showToastMessage(
                                                context,
                                                response.body()!!.message
                                            )
                                            val intent =
                                                Intent(Constants.INTENT_FILTER_UPDATE_FIELDS)
                                            intent.putExtra(
                                                Constants.UPDATE_FIELDS,
                                                Constants.WITH_ID
                                            )
                                            LocalBroadcastManager.getInstance(context)
                                                .sendBroadcast(intent)
                                        } else {
                                            CommonMethods.showErrorMessage(
                                                context,
                                                response.errorBody()!!,
                                                response.code().toString(),
                                                context as OrderTabActivity,
                                                (context as OrderTabActivity).supportFragmentManager
                                            )
                                        }
                                    }
                                })
                        }
                    }
                } else {
                    fields.removeAt(adapterPosition)
                    notifyItemRemoved(adapterPosition)
                }
            }
            itemView.ivEditField.setOnClickListener {
                val bundle = Bundle()
                if (fieldsList != null) {
                    bundle.putInt("field_type", fieldsList!![adapterPosition].field_type)
                    if (orderId == null) {
                        bundle.putInt(Constants.UPDATE_FIELDS, Constants.WITH_ID)
                        bundle.putInt("field_id", fieldsList!![adapterPosition].id)
                        bundle.putString("field_name", fieldsList!![adapterPosition].field_name_to_display)
                        bundle.putInt("field_width", fieldsList!![adapterPosition].field_width)
                    } else {
                        bundle.putInt(Constants.UPDATE_FIELDS, Constants.EDIT_TEMPLATE_ADD_FIELD)
                        bundle.putInt(Constants.ORDER_ID, orderId!!)
                        bundle.putString("field_id", fieldsList!![adapterPosition].field_id)
                        bundle.putString(
                            "field_name",
                            fieldsList!![adapterPosition].field_name_to_display
                        )
                        bundle.putInt("field_width", fieldsList!![adapterPosition].field_width)
                    }
                } else {
                    bundle.putInt(Constants.UPDATE_FIELDS, Constants.WITHOUT_ID)
                    bundle.putInt("position", adapterPosition)
                    bundle.putString("field_name", fields[adapterPosition].name)
                    bundle.putInt("field_type", fields[adapterPosition].field_type)
                    bundle.putInt("field_width", fields[adapterPosition].field_width)
                }
                var editWidthOnly = false
                if (fieldsList != null && fieldsList!![adapterPosition].is_locked == 1)
                    editWidthOnly = true
                else if (fields.size > 0 && fields[adapterPosition].is_locked == 1)
                    editWidthOnly = true
                bundle.putBoolean("editWidthOnly", editWidthOnly)
                val editFieldNameFragment = EditFieldNameFragment()
                editFieldNameFragment.setArguments(bundle)
                editFieldNameFragment.show(
                    (context as OrderTabActivity).supportFragmentManager,
                    "updateField"
                )
            }
        }

    }

    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_field_recyclerview, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        if (fieldsList != null)
            return fieldsList!!.size
        else
            return fields.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {

        val itemView = holder.itemView
        if (fieldsList != null) {
            itemView.tvWidth.text =
                "${context.getString(R.string.width)} ${fieldsList!![position].field_width}${
                    context.getString(R.string.px)
                }"
            itemView.tvFieldName.text = fieldsList!![position].field_name_to_display
        } else
        {
            itemView.tvFieldName.text = fields[position].name
            itemView.tvWidth.text =
                "${context.getString(R.string.width)} ${fields[position].field_width}${
                    context.getString(R.string.px)
                }"
        }

        if (fieldsList != null) {
            if (fieldsList!![position].is_locked == 1) {
                itemView.ivDeleteField.visibility = View.GONE
            }
        } else {
            if (fields[position].is_locked == 1) {
                itemView.ivDeleteField.visibility = View.GONE
            }
        }

    }

    fun swapItems(fromPosition: Int, toPosition: Int) {
        editOrder.clear()
        val intent = Intent(Constants.INTENT_FILTER_UPDATE_FIELDS)
        if (fieldsList != null) {
            if (toPosition == 0) {  //if (toPosition == 0 || toPosition == 1)
                //do nothing
            } else {
                if (fromPosition < toPosition) {
                    for (i in fromPosition until toPosition) {
                        fieldsList!![i] = fieldsList!!.set(i + 1, fieldsList!![i])
                    }
                } else {
                    for (i in fromPosition..toPosition + 1) {
                        fieldsList!![i] = fieldsList!!.set(i - 1, fieldsList!![i])
                    }
                }
                notifyItemMoved(fromPosition, toPosition)
                if (orderId != null) {
                    for (i in fieldsList!!.indices) {
                        Log.d("OrderId", "${fieldsList!![i].field_id},${i}")
                        editOrder.add(
                            FieldOrder(
                                (fieldsList!![i].field_id),
                                i + 2
                            )
                        )  //changed to 2 from 1
                        Log.d("edit", "$editOrder")
                    }
                } else {
                    for (i in fieldsList!!.indices) {
                        Log.d("OrderId", "${fieldsList!![i].id},${i}")
                        editOrder.add(FieldOrder((fieldsList!![i].id), i + 2))
                        Log.d("edit", "$editOrder")
                    }
                }
                intent.putExtra(Constants.UPDATE_FIELDS, Constants.CHANGE_ORDER_TEMPLATE)
                intent.putExtra("editOrder", Gson().toJson(editOrder.toList()))
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
            }
        } else {
            if (toPosition == 0 ) {
                //do nothing
            } else {
                if (fromPosition < toPosition) {
                    for (i in fromPosition until toPosition) {
                        fields[i] = fields.set(i + 1, fields[i])
                    }
                } else {
                    for (i in fromPosition..toPosition + 1) {
                        fields[i] = fields.set(i - 1, fields[i])
                    }
                }
                notifyItemMoved(fromPosition, toPosition)
                for (i in fields.indices) {
                    Log.d("OrderId", "${fields[i]},${i}")
                    OrderTabActivity.createFieldsList.set(
                        i,
                        FieldCreate(
                            fields[i].name,
                            i + 2,
                            fields[i].field_type,
                            fields[i].is_locked,fields[i].field_width
                        )
                    )
                    Log.d("edit", "$editOrder")
                }
            }
        }


    }

}
