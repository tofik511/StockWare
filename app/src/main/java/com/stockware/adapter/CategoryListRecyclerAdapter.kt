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
import com.stockware.R
import com.stockware.activities.MainActivity
import com.stockware.activities.OrderTabActivity
import com.stockware.activities.ProductTabActivity
import com.stockware.dialog_fragments.EditCategoryDialogFragment
import com.stockware.fragments.InventoryFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.utils.GlideApp
import com.stockware.webservices.PojoCategoryListItem
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.item_category_recyclerview.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/*
    *RecyclerViewAdapter for adding categories
 */

class CategoryListRecyclerAdapter(
    val context: Context,
    var categoryList: ArrayList<PojoCategoryListItem>
) :
    RecyclerView.Adapter<CategoryListRecyclerAdapter.MyViewHolder>() {

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            //prompting dialog for delete category
            itemView.ivDeleteCategory.setOnClickListener {
                val builder = AlertDialog.Builder(context)
                builder.setTitle(context.getString(R.string.deleteCategory))
                builder.setMessage(context.getString(R.string.deleteCategoryMsg))

                builder.setPositiveButton(context.getString(R.string.yes)) { dialog, which ->
                    if (!CommonMethods.isNetworkConnected(context))
                        CommonMethods.showToastMessage(
                            context,
                            context.getString(R.string.networkErrorMsg)
                        )
                    else {
                        CommonMethods.showProgressDialog(context)
                        val hashMap = HashMap<String, Int>()
                        hashMap["id"] = categoryList[adapterPosition].id
                        RestClient.get().deleteCategory(hashMap)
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
                                        categoryList.removeAt(adapterPosition)
                                        notifyDataSetChanged()
                                        if (categoryList.size == 0) {
                                            val intent = Intent(Constants.INTENT_FILTER_UPDATE_LIST)
                                            LocalBroadcastManager.getInstance(context)
                                                .sendBroadcast(intent)

                                        }
                                    } else {
                                        CommonMethods.showErrorMessage(
                                            context,
                                            response.errorBody()!!, response.code().toString(),  context as ProductTabActivity,
                                            (context).supportFragmentManager
                                        )
                                    }
                                }
                            })
                    }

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

            //onClick for editing category
            itemView.ivEditCategory.setOnClickListener {
                val bundle = Bundle()
                bundle.putInt("category_id", categoryList[adapterPosition].id)
                bundle.putString("image", categoryList[adapterPosition].image)
                bundle.putString("name", categoryList[adapterPosition].name)
                val editCategoryDialogFragment = EditCategoryDialogFragment()
                editCategoryDialogFragment.setArguments(bundle)
                editCategoryDialogFragment.show(
                    (context as MainActivity).supportFragmentManager,
                    "addCategory"
                )

            }

            //onClick for viewing products
            itemView.btnViewProducts.setOnClickListener {
                val intent = Intent(context, ProductTabActivity::class.java)
                intent.putExtra(Constants.FRAG_NAME, (InventoryFragment::class.java.name))
                intent.putExtra("category_id", categoryList[adapterPosition].id)
                intent.putExtra("categoryName", categoryList[adapterPosition].name)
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
                .inflate(R.layout.item_category_recyclerview, viewGroup, false)
        ).apply { init() }
    }

    override fun getItemCount(): Int {
        return categoryList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val itemView = holder.itemView
        Log.d("pos", position.toString())
        val params = holder.itemView.layoutParams as RecyclerView.LayoutParams
        if (position == 0) {
            Log.d("pos", position.toString())
            params.topMargin = 60
        } else
            if (position == categoryList.lastIndex) {
                params.bottomMargin = 30
            }
        holder.itemView.layoutParams = params

        categoryList[position].let {
            itemView.tvCategoryTitle.text = it.name
            if (it.image != null && it.image != "") {
//                itemView.ivCategory.visibility = View.VISIBLE
                itemView.tvImage.visibility = View.GONE
                GlideApp.with(context)
                    .load(Constants.BASE_URL_IMAGE + it.image + Constants.IMAGE_SIZE)
                    .placeholder(R.drawable.rectangle_placeholder)
                    .into(itemView.ivCategory)
            } else {
//                itemView.ivCategory.visibility = View.GONE
                itemView.tvImage.visibility = View.VISIBLE
                itemView.tvImage.setBackgroundColor(
                    CommonMethods.backgroundImageColor(
                        it.name.substring(
                            0,
                            1
                        ), context
                    )
                )
                itemView.tvImage.setText(it.name.substring(0, 1).toUpperCase())
            }
        }
    }

}

