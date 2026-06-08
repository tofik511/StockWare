package com.stockware.fragments

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
import com.google.gson.Gson
import com.stockware.R
import com.stockware.adapter.CategoryListRecyclerAdapter
import com.stockware.dialog_fragments.AddCategoryDialogFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoCategoryList
import com.stockware.webservices.PojoCategoryListItem
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


/*
    * This fragment is for categories
 */
class CategoryFragment : BaseRecyclerViewFragment() {
    private var isApiHit = false
    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.categories), "", false)

        setMarginHorizontally(12)
        swipeRefresh.setOnRefreshListener(OnRefreshListener {
            getCategoryListing() // your code
            swipeRefresh.setRefreshing(false)
        })
        //Registering broadcast Receiver
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_UPDATE_LIST)
            )

    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            getCategoryListing()

        }
    }


    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }

    fun getCategoryListing() {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            swipeRefresh.isRefreshing = true
            RestClient.get().getCategories()
                .enqueue(object : Callback<PojoCategoryList> {
                    override fun onFailure(
                        call: Call<PojoCategoryList>,
                        t: Throwable
                    ) {
                        swipeRefresh.isRefreshing = false
                        Log.d("failure ", t.message.toString())
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                    }

                    override fun onResponse(
                        call: Call<PojoCategoryList>,
                        response: Response<PojoCategoryList>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {

                                val arrayList = ArrayList<PojoCategoryListItem>()
                                arrayList.addAll(response.body()!!)
                                if (arrayList.size == 0) {

                                    rlAddNewCategory.visibility = View.VISIBLE

                                    cvAddNewCategoryCard.setOnClickListener {
                                        AddCategoryDialogFragment().show(
                                            fragmentManager!!,
                                            AddCategoryDialogFragment::class.java.name
                                        )
                                    }
                                } else {

                                    rlAddNewCategory.visibility = View.GONE
                                    recyclerView.adapter =
                                        CategoryListRecyclerAdapter(context!!, arrayList)
                                    tvAddNew.apply {
                                        text = getString(R.string.addNewCategory)
                                        visibility = View.VISIBLE
                                        setOnClickListener {
                                            AddCategoryDialogFragment().show(
                                                fragmentManager!!,
                                                AddCategoryDialogFragment::class.java.name
                                            )
                                        }
                                    }
                                }
                            } else {
                                CommonMethods.showErrorMessage(
                                    context!!,
                                    response.errorBody()!!,response.code().toString(),requireActivity(),requireFragmentManager()
                                )
                            }
                        }

                    }
                })
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isApiHit) {
            getCategoryListing()
            isApiHit = true
        }
    }

//    override fun onDestroyView() {
//        super.onDestroyView()
//        NotificationManagerCompat.from(requireContext()).cancelAll()
//    }
}