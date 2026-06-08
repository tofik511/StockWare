package com.stockware.fragments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.AccountTabActivity
import com.stockware.adapter.UnitsAdapter
import com.stockware.dialog_fragments.AddUnitFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoUnitsResponeItem
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class UnitsListFragment : BaseRecyclerViewFragment() {

    override fun endMenuTextItemClicked() {

    }

    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.units), "", true)
        setMarginHorizontally(20)
        getUnits()
        swipeRefresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
//            recyclerView.isClickable=false
            getUnits() // your code
            swipeRefresh.isRefreshing = false
        })

//        if(swipeRefresh.isRefreshing)
//            recyclerView.isClickable=false
        //Registering broadcast Receiver
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_ADD_UNIT)
            )
    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            Handler(Looper.getMainLooper()).postDelayed({
                getUnits()
            }, 500)

        }
    }

    fun getUnits() {
        if (!CommonMethods.isNetworkConnected(requireContext())) {
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        } else {
            swipeRefresh.isRefreshing = true
            RestClient.get().getUnits()
                .enqueue(object : Callback<List<PojoUnitsResponeItem>> {
                    override fun onFailure(
                        call: Call<List<PojoUnitsResponeItem>>,
                        t: Throwable
                    ) {
                        if (swipeRefresh != null)
                        swipeRefresh.isRefreshing = false
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure ", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<List<PojoUnitsResponeItem>>,
                        response: Response<List<PojoUnitsResponeItem>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                Log.e("Success", Gson().toJson(response.body()))
                                val arrayList = ArrayList<PojoUnitsResponeItem>()
                                arrayList.addAll(response.body()!!)
                                Log.d("items", "${arrayList}")
                                if(arrayList.size==0){
                                    tvInfoMsg.visibility = View.VISIBLE
                                    tvInfoMsg.text = getString(R.string.noUnitAdded)
                                    recyclerView.visibility=View.GONE
                                }
                                else{
                                    tvInfoMsg.visibility = View.GONE
                                    recyclerView.visibility=View.VISIBLE
                                    recyclerView.adapter =
                                        UnitsAdapter(context!!, arrayList)
                                }
                                tvInfoMsg.visibility = View.GONE
                                recyclerView.adapter =
                                    UnitsAdapter(context!!, arrayList)
                                btnAdd.apply {
                                    text = getString(R.string.addUnit)
                                    visibility = View.VISIBLE
                                    setOnClickListener {
                                        AddUnitFragment().show(
                                            (context as AccountTabActivity).supportFragmentManager,
                                            "addUnit"
                                        )
                                    }
                                }
                            } else {
                                CommonMethods.showErrorMessage(
                                    context!!,
                                    response.errorBody()!!,
                                    response.code().toString(),
                                    requireActivity(),
                                    requireFragmentManager()
                                )
                            }
                        }
                    }
                })
        }
    }
}