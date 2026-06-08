package com.stockware.fragments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.stockware.R
import com.stockware.adapter.SupplierListRecyclerAdapter
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.common_toolbar.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.ArrayList

/*
    *this fragment is for suppliers list
 */
class SupplierListFragment : BaseRecyclerViewFragment() {
    private var isApiHit = false
    override fun endMenuTextItemClicked() {

    }

    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.suppliers), "", true)
        toolbar.setNavigationOnClickListener { requireActivity().finish() }
        setMarginHorizontally(20)

        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_UPDATE_SUPPLIER_LIST)
            )
        swipeRefresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            getSupplierList() // your code
            swipeRefresh.isRefreshing = false
        })

    }

    override fun onResume() {
        super.onResume()
        getSupplierList()
    }

    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
//            if(intent== IntentFilter(Constants.INTENT_FILTER_UPDATE_LIST))
            tvInfoMsg.text = getString(R.string.noSupplierYet)
            tvInfoMsg.visibility = View.VISIBLE


        }
    }

    fun getSupplierList() {
        if (!CommonMethods.isNetworkConnected(requireContext())) {
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        } else {
            swipeRefresh.isRefreshing = true
            RestClient.get().getSuppliers()
                .enqueue(object : Callback<List<Supplier>> {
                    override fun onFailure(
                        call: Call<List<Supplier>>,
                        t: Throwable
                    ) {
                        swipeRefresh.isRefreshing = false
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure ", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<List<Supplier>>,
                        response: Response<List<Supplier>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                Log.e("Success", Gson().toJson(response.body()))
                                val arrayList = ArrayList<Supplier>()
                                arrayList.addAll(response.body()!!)
                                var sortedBySupplierCompanyName = arrayList.sortedBy { it.company_name.toUpperCase() }
                                val supplierList=ArrayList<Supplier>()
                                supplierList.addAll(sortedBySupplierCompanyName)
                                Log.d("items", "${arrayList}")
                                tvInfoMsg.visibility = View.GONE
                                recyclerView.adapter =
                                    SupplierListRecyclerAdapter(context!!,supplierList)
                                btnAdd.apply {
                                    text = getString(R.string.addSupplier)
                                    visibility = View.VISIBLE
                                    setOnClickListener {
                                        CommonMethods.replaceFragmentWithBackStack(
                                            fragmentManager!!,
                                            AddSupplierFragment()
                                        )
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

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }
}

