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
import com.stockware.R
import com.stockware.adapter.UserListRecyclerAdapter
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoUserListItem
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.common_toolbar.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


/*
    *this fragment is for adding users
 */
class UserListFragment : BaseRecyclerViewFragment() {

    val usersList = ArrayList<PojoUserListItem>()
    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.users), "", true)
        toolbar.setNavigationOnClickListener { requireActivity().finish() }
        //Api for getting list of users
        setMarginHorizontally(20)

        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_UPDATE_USER_LIST)
            )
        swipeRefresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            getUsersList() // your code
            swipeRefresh.isRefreshing = false
        })

    }

    override fun onResume() {
        super.onResume()
        getUsersList()
    }

    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            tvInfoMsg.text = resources.getString(R.string.noUsersYet)
            tvInfoMsg.visibility = View.VISIBLE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }

    fun getUsersList() {
        if (!CommonMethods.isNetworkConnected(requireContext())) {
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        } else {
            swipeRefresh.isRefreshing = true
            RestClient.get().getUsers()
                .enqueue(object : Callback<List<PojoUserListItem>> {
                    override fun onFailure(
                        call: Call<List<PojoUserListItem>>,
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
                        call: Call<List<PojoUserListItem>>,
                        response: Response<List<PojoUserListItem>>
                    ) {
                        if (swipeRefresh != null) {

                            swipeRefresh.isRefreshing = false
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                usersList.clear()
                                usersList.addAll(response.body()!!)
                                if (usersList.size != 0) {
                                    tvInfoMsg.visibility = View.GONE
                                    recyclerView.adapter =
                                        UserListRecyclerAdapter(context!!, usersList)

                                }
                                ApplicationGlobal.profile!!.has_sub_users = usersList.size
                                btnAdd.apply {
                                    text = getString(R.string.addAUser)
                                    visibility = View.VISIBLE
                                    setOnClickListener {
                                        Log.d("userList", usersList.size.toString())
                                        if (ApplicationGlobal.prefsManager.getPlanId()
                                                .equals(Constants.ENTERPRISE_SUBSCRIPTION) && usersList.size >= 3
                                        ) {
                                            CommonMethods.showToastMessage(
                                                requireContext(),
                                                getString(R.string.upgradePlanToAddUser)
                                            )
                                        } else
                                            CommonMethods.replaceFragmentWithBackStack(
                                                requireActivity().supportFragmentManager,
                                                AddUserFragment()
                                            )
                                    }
                                }
                            } else {
                                CommonMethods.showErrorMessage(
                                    context!!,
                                    response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                )
                            }
                        }
                    }
                })
        }
    }

}