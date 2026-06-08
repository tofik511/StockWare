package com.stockware.fragments

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.Toolbar
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.adapter.SelectSupplierAdapter
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.RestClient
import com.stockware.webservices.Supplier
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.common_toolbar.*
import kotlinx.android.synthetic.main.fragment_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.ArrayList


class SelectSupplierFragment() :Fragment() {
    private val supplierList = ArrayList<Supplier>()
//    override fun getLayout(): Int {
//        return R.layout.fragment_recycler_view
//    }
//
//    override fun endMenuTextItemClicked() {
//
//    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_recycler_view, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        fun Toolbar.changeToolbarFont() {
            for (i in 0 until childCount) {
                val view = getChildAt(i)
                if (view is TextView && view.text == title) {
                    view.typeface = Typeface.create(
                        ResourcesCompat.getFont(requireActivity(), R.font.proxima_nova_bold),
                        Typeface.BOLD
                    )
                    break
                }
            }
        }
        toolbar.title = getString(R.string.selectSupplier)
        tvEnd.text = ""
        toolbar.setNavigationIcon(R.drawable.back_toolbar)
        toolbar.setNavigationOnClickListener {
            if(requireArguments().containsKey(Constants.ORDER_ID))
                requireActivity().onBackPressed()
            else
                (context as OrderTabActivity).supportFragmentManager.beginTransaction().
                remove((context as OrderTabActivity).supportFragmentManager.findFragmentById(R.id.fragmentContainer)!!).commit()
        }

        val marginLayoutParams = swipeRefresh.layoutParams as ViewGroup.MarginLayoutParams
        marginLayoutParams.marginStart = CommonMethods.dpToPx(20, context!!)
        marginLayoutParams.marginEnd = CommonMethods.dpToPx(20, context!!)

//        if(requireArguments().containsKey(Constants.ORDER_ID))
//            swipeRefresh.isEnabled=true
//        else
            swipeRefresh.isEnabled=false

//        swipeRefresh.setColorSchemeResources(
//            R.color.colorAccent,
//            R.color.colorAccent,
//            R.color.colorAccent
//        )
        val mLayoutManager: RecyclerView.LayoutManager =
            LinearLayoutManager(context)
        recyclerView.layoutManager = mLayoutManager

        if(!requireArguments().containsKey(Constants.ORDER_ID)){
            activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    (context as OrderTabActivity).supportFragmentManager.beginTransaction().
                    remove((context as OrderTabActivity).supportFragmentManager.findFragmentById(R.id.fragmentContainer)!!).commit()
                }
            })
        }

        if(requireArguments().containsKey(Constants.ORDER_ID)) {
            if (!CommonMethods.isNetworkConnected(requireContext())) {
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            } else {
                CommonMethods.showProgressDialog(requireContext())
                RestClient.get().getSupplierByOrderId(requireArguments().getInt(Constants.ORDER_ID))
                    .enqueue(object : Callback<List<Supplier>> {
                        override fun onFailure(
                            call: Call<List<Supplier>>,
                            t: Throwable
                        ) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("failure ", t.message.toString())
                        }
                        override fun onResponse(
                            call: Call<List<Supplier>>,
                            response: Response<List<Supplier>>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                Log.e("Success", Gson().toJson(response.body()))
                                val suppliersList = ArrayList<Supplier>()
                                suppliersList.addAll(response.body()!!)
                                if (suppliersList.size == 0) {
                                    rlInfoMsg.visibility = View.VISIBLE
                                    tvInfoMsgRl.text = getString(R.string.noSupplier)
                                } else {
                                    var sortedByCompanyName =  suppliersList.sortedBy { it.company_name.toUpperCase() }
                                    Log.d("sortedList","$sortedByCompanyName")
                                    var arraylist=ArrayList<Supplier>()
                                    arraylist.addAll(sortedByCompanyName)
                                    rlInfoMsg.visibility = View.GONE
                                    recyclerView.adapter =
                                        SelectSupplierAdapter(
                                            requireContext(),
                                            arraylist,
                                            requireArguments().getInt(Constants.ORDER_ID),
                                            requireArguments().getString("activityName")
                                        )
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
                    })
            }
        }
        else{
            if(requireArguments().getString("IsSupplierAdded")!!.isNotEmpty())
            tvEnd.text=getString(R.string.remove)
            tvEnd.setOnClickListener {
                val intent = Intent(Constants.INTENT_FILTER_SELECTED_SUPPLIER_ID)
                intent.putExtra(Constants.SUPPLIER_ID, -1)
                intent.putExtra(
                    Constants.SUPPLIER_COMPANY,
                    ""
                )
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
                (context as OrderTabActivity).supportFragmentManager.beginTransaction().remove(
                    (context as OrderTabActivity).supportFragmentManager.findFragmentById(R.id.fragmentContainer)!!
                ).commit()
            }

            supplierList.clear()
            supplierList.addAll(
                Gson().fromJson(
                    requireArguments().getString("Suppliers"),
                    object :
                        TypeToken<List<Supplier>>() {}.type
                )
            )
            Log.d("supplierLsit","$supplierList")
            var sortedByCompanyName =  supplierList.sortedBy { it.company_name.toUpperCase() }
            Log.d("sortedList","$sortedByCompanyName")
            var arraylist=ArrayList<Supplier>()
            arraylist.addAll(sortedByCompanyName)
            if (supplierList.size == 0) {
                rlInfoMsg.visibility = View.VISIBLE
                tvInfoMsgRl.text = getString(R.string.noSupplier)
            } else {
                rlInfoMsg.visibility = View.GONE
                recyclerView.adapter =
                    SelectSupplierAdapter(
                        requireContext(),
                        arraylist,
                        null,
                        null
                    )
            }

        }
    }


}