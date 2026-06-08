package com.stockware.adapter

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.AccountTabActivity
import com.stockware.activities.OrderTabActivity
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.PojoUserListItem
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_account.*
import kotlinx.android.synthetic.main.item_user_recyclerview.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/*
    *RecyclerViewAdapter for adding users
 */
class UserListRecyclerAdapter(val context: Context, var usersList: ArrayList<PojoUserListItem>) :
    RecyclerView.Adapter<UserListRecyclerAdapter.MyViewHolder>() {
    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder(
            LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.item_user_recyclerview, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return usersList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
            usersList[position].let {
                itemView.tvPhone.text=""
                itemView.tvUserName.text = it.name
                itemView.tvUserEmail.text = it.email
                if(it.phone!=null && it.phone!="")
                    itemView.tvPhone.text=it.country_code+it.phone
                if (it.image!=null && it.image!="") {
                    itemView.tvUser.visibility = View.GONE
                    Glide.with(context).load(Constants.BASE_URL_IMAGE + it.image + Constants.IMAGE_SIZE)
                        .placeholder(R.drawable.circular_placeholder).circleCrop()
                        .into(itemView.ivUser)
                }
                else{
                    itemView.tvUser.visibility = View.VISIBLE
                    (itemView.tvUser.getBackground() as GradientDrawable).setColor(CommonMethods.backgroundImageColor(it.name.substring(0,1),context))
                    itemView.tvUser.setText(it.name.substring(0,1).toUpperCase())
                }
            }
    }

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            itemView.ivDelete.setOnClickListener {
                val builder = AlertDialog.Builder(context)
                builder.setTitle(context.getString(R.string.deleteUser))
                builder.setMessage(context.getString(R.string.deleteMsg)+
                        usersList[adapterPosition].name+context.getString(R.string.fromUserList))
                builder.setPositiveButton(context.getString(R.string.yes)) { dialog, which ->
                    if (!CommonMethods.isNetworkConnected(context))
                        CommonMethods.showToastMessage(
                            context,
                            context.getString(R.string.networkErrorMsg)
                        )
                    else {
                        CommonMethods.showProgressDialog(context)
                        // for deletion of user
                        RestClient.get().deleteUser(usersList[adapterPosition].id)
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
                                        usersList.removeAt(adapterPosition)
                                        notifyDataSetChanged()
                                        if(usersList.size==0){
                                            val intent = Intent(Constants.INTENT_FILTER_UPDATE_USER_LIST)
                                            LocalBroadcastManager.getInstance(context).sendBroadcast(intent)
                                        }

                                        //getting and updating data from api for changing text on account frag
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
        }
    }

}
