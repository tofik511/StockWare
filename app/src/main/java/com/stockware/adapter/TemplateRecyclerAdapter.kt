package com.stockware.adapter

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.AccountTabActivity
import com.stockware.fragments.FieldsFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.item_template_list_recyclerview.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/*
    *RecyclerViewAdapter for adding templates
 */

class TemplateRecyclerAdapter(
    var context: Context,
    var fieldsList: ArrayList<PojoGetTemplatesResponseItem>
) :
    RecyclerView.Adapter<TemplateRecyclerAdapter.MyViewHolder>() {

    var checkedPosition = 0 // by default first template selected
    var selectedTemplateId=-1

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        init {
            itemView.btnDelete.setOnClickListener {
                val builder = AlertDialog.Builder(context)
                builder.setTitle(context.getString(R.string.deleteTemp))
                builder.setMessage(context.getString(R.string.deleteTemplate))

                builder.setPositiveButton(context.getString(R.string.yes)) { dialog, which ->
                    if (!CommonMethods.isNetworkConnected(context))
                        CommonMethods.showToastMessage(
                            context,
                            context.getString(R.string.networkErrorMsg)
                        )
                    else {
                        CommonMethods.showProgressDialog(context)
                        // for deletion of user
                        val hashMap = HashMap<String, Any>()
                        hashMap["id"] = fieldsList[adapterPosition].template_id
                        RestClient.get().deleteTemplate(hashMap)
                            .enqueue(object : Callback<PojoMessageResponse> {
                                override fun onFailure(
                                    call: Call<PojoMessageResponse>,
                                    t: Throwable
                                ) {
                                    CommonMethods.dismissProgressDialog()
                                    CommonMethods.showToastMessage(context,context.getString(R.string.timeOutMsg))
                                    Log.d("onFailure", t.message.toString())
                                }
                                override fun onResponse(
                                    call: Call<PojoMessageResponse>,
                                    response: Response<PojoMessageResponse>
                                ) {
                                    CommonMethods.dismissProgressDialog()
                                    if (response.body() != null && response.isSuccessful) {
                                        fieldsList.removeAt(adapterPosition)
                                        notifyDataSetChanged()


                                    } else {
                                        CommonMethods.showErrorMessage(
                                            context,
                                            response.errorBody()!!,response.code().toString(),  context as AccountTabActivity,
                                            (context as AccountTabActivity).supportFragmentManager
                                        )
                                    }
                                }

                            })
                        dialog.dismiss()
                    }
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
            itemView.btnSelect.setOnClickListener {

                if(adapterPosition>-1){
                    selectedTemplateId=fieldsList[adapterPosition].template_id

//                ApplicationGlobal.profile!!.last_template_used = fieldsList[adapterPosition].template_id
                    checkedPosition = adapterPosition
                    notifyDataSetChanged()
                }

            }
            itemView.btnEdit.setOnClickListener {
                val bundle = Bundle()
                bundle.putInt("template_id", fieldsList[adapterPosition].template_id)
                bundle.putString(Constants.FRAG_NAME,TemplateRecyclerAdapter::class.java.name)
                val fieldsFragment = FieldsFragment()
                fieldsFragment.setArguments(bundle)
                CommonMethods.replaceFragmentWithBackStack(
                    (context as AppCompatActivity).supportFragmentManager,
                    fieldsFragment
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
                .inflate(R.layout.item_template_list_recyclerview, viewGroup, false)
        )
    }

    override fun getItemCount(): Int {
        return fieldsList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView


        val headerList = mutableListOf<Field>()
        headerList.clear()
        itemView.trHeaderFields.removeAllViews()
        //adding columns to first row
        val params1 = TableRow.LayoutParams(
            TableRow.LayoutParams.WRAP_CONTENT,
            TableRow.LayoutParams.WRAP_CONTENT,
            1.0f
        )
        Log.d("fieldsList","$fieldsList")

            for (j in fieldsList[position].fields.indices) {
                headerList.add(fieldsList[position].fields[j])
                Log.d("checking","$headerList")
            }

            Log.d("headerList","$headerList")
            for (j in headerList.indices) {
                if(!headerList[j].field_name.toLowerCase().equals("category"))
              {
                  val txt1 = TextView(context)
                txt1.setPadding(66, 42, 66, 42)
                txt1.setTextAppearance(R.style.TableTextView)
                txt1.text = headerList[j].field_name
                txt1.layoutParams = params1
                //the text views have to be added to the row created
                itemView.trHeaderFields.addView(txt1)
              }
            }


        if (checkedPosition == position) {
            itemView.tvSelectText.setText(R.string.selected)
            itemView.tvSelectText.setTextColor(Color.WHITE)
            itemView.ivSelect.setImageResource(R.drawable.check_circle_selected_tamplate)
//            itemView.tvSelectText.setCompoundDrawablesWithIntrinsicBounds(
//                R.drawable.check_circle_selected_tamplate,
//                0,
//                0,
//                0
//            )
            itemView.btnSelect.setBackgroundResource(R.drawable.template_btn_solid)
            Log.d("templateId",fieldsList[position].template_id.toString())
            selectedTemplateId=fieldsList[position].template_id
//            ApplicationGlobal.profile!!.last_template_used = fieldsList[position].template_id
//            val intent = Intent(Constants.INTENT_FILTER_TEMPLATE_ID)
//            intent.putExtra(Constants.TEMPLATE_ID,fieldsList[position].template_id )
//            LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
            Log.d("templateUsed",ApplicationGlobal.profile!!.last_template_used.toString())
        } else {
            itemView.tvSelectText.setText(R.string.select)
            itemView.tvSelectText.setTextColor(context.getColor(R.color.colorAccent))
            itemView.ivSelect.setImageResource(R.drawable.check_circle_template)
//            itemView.btnSelect.setCompoundDrawablesWithIntrinsicBounds(
//                R.drawable.check_circle_template,
//                0,
//                0,
//                0
//            )
            itemView.btnSelect.setBackgroundResource(R.drawable.template_btn)
        }


    }

    fun getSelectedTemplate():Int{
        return selectedTemplateId
    }


}


