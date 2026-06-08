package com.stockware.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.app.NotificationManagerCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.stockware.R
import com.stockware.adapter.NotificationRecyclerAdapter
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

/*
    *This fragment handles notifications
 */
class NotificationFragment : BaseRecyclerViewFragment() {
    private var isApiHit = false
    private var notificationList= ArrayList<PojoNotificationResponseItem>()

    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        setToolbar(getString(R.string.notification), "", false)
        setMarginHorizontally(20)
        swipeRefresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            getNotifications() // your code
            swipeRefresh.isRefreshing = false
        })

    }

    override fun onResume() {
        super.onResume()
        //clearing notifications
        NotificationManagerCompat.from(requireContext()).cancelAll()
        getNotifications()
//        if (!isApiHit) {
//            getNotifications()
//        }

    }

    fun putNotifications(){
        RestClient.get().putNotifications()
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
                    Log.d("code", response.code().toString())
                    if (response.body() != null && response.isSuccessful) {
                        Log.d("msg",response.body()!!.message)
                        ApplicationGlobal.profile!!.unseen_messsage=0
                        val intent = Intent(Constants.INTENT_FILTER_NOTIFICATION)
                        intent.putExtra(
                            Constants.FRAG_NAME,
                            NotificationFragment::class.java.name
                        )
                        LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
                    } else {
                        CommonMethods.showErrorMessage(
                            requireContext(),
                            response.errorBody()!!,response.code().toString(),requireActivity(),requireFragmentManager()
                        )
                    }
                }

            })
    }
    fun getNotifications() {
        if (!CommonMethods.isNetworkConnected(requireContext())) {
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        } else {
            swipeRefresh.isRefreshing = true
            RestClient.get().getNotifications()
                .enqueue(object : Callback<List<PojoNotificationResponseItem>>{
                    override fun onFailure(
                        call: Call<List<PojoNotificationResponseItem>>,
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
                        call: Call<List<PojoNotificationResponseItem>>,
                        response: Response<List<PojoNotificationResponseItem>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                isApiHit = true
                                Log.e("Success", Gson().toJson(response.body()))
                                notificationList.clear()
                                notificationList.addAll(response.body()!!)
//                                val notificationList = ArrayList<PojoNotificationResponseItem>()
//                                notificationList.addAll(response.body()!!)
                                Log.d("not", notificationList.size.toString())
                                if (notificationList.size == 0) {
                                    rlInfoMsg.visibility=View.VISIBLE
//                                    tvInfoMsg.visibility = View.VISIBLE
//                                    tvInfoMsg.text = getString(R.string.noNotificationsYet)
                                    tvInfoMsgRl.text = getString(R.string.noNotificationsYet)
                                } else {
                                    rlInfoMsg.visibility=View.GONE
                                    recyclerView.adapter =
                                        NotificationRecyclerAdapter(
                                            requireContext(),
                                            notificationList
                                        )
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

    override fun onPause() {
        super.onPause()
        putNotifications()
        Log.d("ondestry","true1")
    }


}