package com.stockware.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.TextView
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.adapter.OrderHistoryRecyclerAdapter
import com.stockware.dialog_fragments.AddCategoryDialogFragment
import com.stockware.dialog_fragments.SelectDateDialogFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoGetOrdersResponseItem
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import kotlinx.android.synthetic.main.fragment_select_date_dialog.*
import kotlinx.android.synthetic.main.order_create_date.*
import kotlinx.android.synthetic.main.order_create_date.view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


/*
    * This fragment handles orders
 */

class OrderFragment : BaseRecyclerViewFragment(), View.OnClickListener {
    lateinit var alertDialog: AlertDialog
    private var isApiHit = false
    var count = 0 //for checking which filter is applied from All/in-progress/received
    var startDate: String? = null
    var endDate: String? = null
    var filterBy: Int? = null
    var isDeleted = false
    val ordersList = ArrayList<PojoGetOrdersResponseItem>()
    private var cal = Calendar.getInstance()
    var displayDateFormat: SimpleDateFormat? = null
    val sendDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
   lateinit var startDateTextView:TextView
   var orderCreateDate: String? = null
    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun endMenuTextItemClicked() {

        showDialog()

//        val intent = Intent(context, OrderTabActivity::class.java)
//
//        if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
//                .equals(Constants.ENTERPRISE_SUBSCRIPTION) && ApplicationGlobal.profile!!.last_template_used != 0
//        )
//            intent.putExtra(Constants.FRAG_NAME, (CreateOrderScrollFragment::class.java.name))
//        else
//            intent.putExtra(Constants.FRAG_NAME, (TemplateFragment::class.java.name))
//        startActivity(intent)

    }
    private fun showDialog() {
        val builder = AlertDialog.Builder(requireContext())
        val inflater =layoutInflater
        val dialogView = inflater.inflate(R.layout.order_create_date, null)
        builder.setView(dialogView)
        alertDialog = builder.create()
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        startDateTextView = dialogView.findViewById(R.id.btnSelectDate)
        displayDateFormat = SimpleDateFormat(getString(R.string.datePattern), Locale.ENGLISH)
        startDateTextView.text =
            SimpleDateFormat(getString(R.string.datePattern)).format(System.currentTimeMillis())
        orderCreateDate =
            sendDateFormat.format(displayDateFormat!!.parse(startDateTextView.text.toString()))

        dialogView.btnSelectDate.setOnClickListener {
            var year=CommonMethods.getPattern(orderCreateDate!!,"yyyy")
            var month=CommonMethods.getPattern(orderCreateDate!!,"MM")
            var day=CommonMethods.getPattern(orderCreateDate!!,"dd")
            DatePickerDialog(
                requireContext(), dateSetListener,
                year!!.toInt(),
                (month!!.toInt()-1),
                day!!.toInt()
            ).show()
        }
        dialogView.btnDone.setOnClickListener {
                    val intent = Intent(context, OrderTabActivity::class.java)

        if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                .equals(Constants.ENTERPRISE_SUBSCRIPTION) && ApplicationGlobal.profile!!.last_template_used != 0
        )
        {
            intent.putExtra(Constants.FRAG_NAME, (CreateOrderScrollFragment::class.java.name))
            intent.putExtra(Constants.ORDER_CREATE_DATE,orderCreateDate)
        }
        else
        {
            intent.putExtra(Constants.FRAG_NAME, (TemplateFragment::class.java.name))
            intent.putExtra(Constants.ORDER_CREATE_DATE,orderCreateDate)
        }
        startActivity(intent)
            alertDialog.dismiss()
        }
        dialogView.ivCancelDialog.setOnClickListener {
            alertDialog.dismiss()
        }
        alertDialog.show()
    }
    private val dateSetListener =
        DatePickerDialog.OnDateSetListener {  view, year, monthOfYear, dayOfMonth ->
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, monthOfYear)
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            displayDateFormat = SimpleDateFormat(getString(R.string.datePattern), Locale.US)
            startDateTextView.text = displayDateFormat!!.format(cal.time)
            orderCreateDate =
                    sendDateFormat.format(displayDateFormat!!.parse(startDateTextView.text.toString()))
        }
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.myOrders), getString(R.string.create), false)
        Log.d("hereOrder", "onActivity")
        //setting onClickListener
        tvSelectDates.setOnClickListener(this)
        tvAll.setOnClickListener(this)
        setMarginHorizontally(20)
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_MY_ORDERS)
            )

        swipeRefresh.setOnRefreshListener {
            refreshAction()
        }

    }

    fun refreshAction() {
//        swipeRefresh.isRefreshing=true
        if (count == 0)
            getOrders(null, null, null) // your code
        else if (count == 1)
            getOrders(null, startDate, endDate)
        else if (count == 2)
            getOrders(Constants.IN_PROGRESS, startDate, endDate)
        else if (count == 3)
            getOrders(Constants.RECEIVED, startDate, endDate)
//        swipeRefresh.isRefreshing = false
    }

    override fun onResume() {
        super.onResume()
        Log.d("hereOrder", "onResume")
        if (!isApiHit) {
            getOrders(filterBy, startDate, endDate)
            isApiHit = true
        }
    }

    override fun onClick(v: View?) {
        if (v == tvSelectDates){
            val bundle=Bundle()
            bundle.putString("startDate",startDate)
            bundle.putString("endDate",endDate)
            var selectDateFragment=SelectDateDialogFragment()
            selectDateFragment.arguments=bundle
            selectDateFragment.show(requireFragmentManager(), "selectDates")
//            SelectDateDialogFragment().show(requireFragmentManager(), "selectDates").apply { arguments = bundle }
        }
        else if (v == tvAll) {
            val fieldType: Array<String> = resources.getStringArray(R.array.orderHistoryType)
            val listPopupWindow = ListPopupWindow(
                requireContext()
            )
            listPopupWindow.setAdapter(
                ArrayAdapter<Any?>(
                    requireContext(),
                    R.layout.list_popup_item, fieldType
                )
            )
            listPopupWindow.anchorView = tvAll
            listPopupWindow.isModal = true

            listPopupWindow.setOnItemClickListener(AdapterView.OnItemClickListener { arg0, view, position, id3 ->
                //do what you need to do when you click on a popup list item
                tvAll.text = arg0.adapter.getItem(position).toString()
                if (position == 0) {
                    count = 0
                    getOrders(null, startDate, startDate)
                } else if (position == 1) {
                    count = 2
                    filterBy = Constants.IN_PROGRESS
                    getOrders(Constants.IN_PROGRESS, startDate, endDate)
                } else if (position == 2) {
                    count = 3
                    filterBy = Constants.RECEIVED
                    getOrders(Constants.RECEIVED, startDate, endDate)
                }

                listPopupWindow.dismiss()
            })
            listPopupWindow.show()
        }

    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            if (intent?.getStringExtra(Constants.FRAG_NAME)
                    .equals(NewOrderDetailFragment::class.java.name)
            ) {
                isDeleted = true
                swipeRefresh.isRefreshing = true
                refreshAction()
            } else
                if (intent?.getStringExtra("commentCount").equals("updated")) {
                    swipeRefresh.isRefreshing = true
                    refreshAction()
                } else if (intent?.getStringExtra("updateList").equals("updateOrderList")) {
                    swipeRefresh.isRefreshing = true
                    refreshAction()
                } else if (intent?.getStringExtra(Constants.ORDER_STATUS).equals("updatedStatus")) {
                    if (filterBy != null || startDate != null || endDate != null)
                        getOrders(filterBy, startDate, endDate)
                } else {
                    count = 1
                    startDate = intent!!.getStringExtra("startDate")
                    endDate = intent.getStringExtra("endDate")
                    if (startDate == "" && endDate == "")
                        getOrders(filterBy, null, null)
                    else
                        getOrders(filterBy, startDate, endDate)
                }
            if(intent?.getStringExtra(Constants.FRAG_NAME).equals(CreateOrderScrollFragment::class.java.name)){
                swipeRefresh.isRefreshing = true
                refreshAction()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }

    fun getOrders(filter_by: Int?, start_date: String?, end_date: String?) {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            swipeRefresh.isRefreshing = true
            RestClient.get().getOrders(filter_by, start_date, end_date)
                .enqueue(object : Callback<List<PojoGetOrdersResponseItem>> {
                    override fun onFailure(
                        call: Call<List<PojoGetOrdersResponseItem>>,
                        t: Throwable
                    ) {
                        swipeRefresh.isRefreshing = false
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<List<PojoGetOrdersResponseItem>>,
                        response: Response<List<PojoGetOrdersResponseItem>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            if (response.body() != null && response.isSuccessful) {
                                Log.e("Success", Gson().toJson(response.body()))
                                ordersList.clear()
                                ordersList.addAll(response.body()!!)
                                if (ordersList.size == 0) {
                                    rlInfoMsg.visibility = View.VISIBLE

                                    if (tvAll.visibility == View.VISIBLE  && !isDeleted) {
                                        tvInfoMsgRl.text = getString(R.string.youHaveNoOrder)
                                        startDate = null
                                        endDate = null
                                        filterBy = null
                                        count = 0
                                        recyclerView.adapter =
                                            OrderHistoryRecyclerAdapter(
                                                requireContext(),
                                                ordersList
                                            )
                                    } else
                                        tvInfoMsgRl.text = getString(R.string.noOrderYet)
                                } else {
                                    rlInfoMsg.visibility = View.GONE
                                    recyclerView.adapter =
                                        OrderHistoryRecyclerAdapter(requireContext(), ordersList)
                                    tvAll.visibility = View.VISIBLE
                                    rlSelectDates.apply {
                                        visibility = View.VISIBLE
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