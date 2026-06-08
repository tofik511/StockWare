package com.stockware.fragments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.stockware.R
import com.stockware.adapter.TemplateRecyclerAdapter
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoGetTemplatesResponseItem
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_template.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

/*
    *this fragment is for templates
 */

class TemplateFragment : BaseFragment() {

    val arrayList = ArrayList<PojoGetTemplatesResponseItem>()
    lateinit var adapter: TemplateRecyclerAdapter
    override fun getLayout(): Int {
        return R.layout.fragment_template
    }

    override fun endMenuTextItemClicked() {
        CommonMethods.replaceFragmentWithBackStack(requireFragmentManager(), FieldsFragment())
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.template), getString(R.string.create), true)
        setStatusBarColor()
//        LocalBroadcastManager.getInstance(requireContext())
//            .registerReceiver(
//                broadCastReceiver,
//                IntentFilter(Constants.INTENT_FILTER_TEMPLATE_ID)
//            )
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().getTemplates()
                .enqueue(object : Callback<List<PojoGetTemplatesResponseItem>> {
                    override fun onFailure(
                        call: Call<List<PojoGetTemplatesResponseItem>>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        CommonMethods.showToastMessage(requireContext(),getString(R.string.timeOutMsg))
                        Log.d("failure", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<List<PojoGetTemplatesResponseItem>>,
                        response: Response<List<PojoGetTemplatesResponseItem>>
                    ) {
                        CommonMethods.dismissProgressDialog()
                        if (response.body() != null && response.isSuccessful) {
                            Log.e("Success", Gson().toJson(response.body()))
                            arrayList.clear()
                            arrayList.addAll(response.body()!!)
                            Log.d("itemsTemplate", "${arrayList}")
                            val mLayoutManager: RecyclerView.LayoutManager =
                                LinearLayoutManager(context)
                            rvTemplate.layoutManager = mLayoutManager
                            adapter=TemplateRecyclerAdapter(requireContext(), arrayList)
                            rvTemplate.adapter =adapter
//                                TemplateRecyclerAdapter(requireContext(), arrayList)

                        } else {
                            CommonMethods.showErrorMessage(
                                context!!,
                                response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                            )
                        }
                    }
                })
        }
        btnConfirm.setOnClickListener {
            if(!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(requireContext(),getString(R.string.networkErrorMsg))
            else{
                val bundle=Bundle()
//            bundle.putInt(Constants.TYPE, 0)
               var tempalteId= adapter.getSelectedTemplate()
                bundle.putInt(Constants.TEMPLATE_ID,tempalteId)
                bundle.putString(Constants.ORDER_CREATE_DATE,requireArguments().getString(Constants.ORDER_CREATE_DATE))
//                CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
//                    NewCreateOrderFragment().apply { arguments = bundle }
//                )
                CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
                    CreateOrderScrollFragment().apply { arguments = bundle }
                )
            }

        }

    }

//    //BroadCast Receiver
//    val broadCastReceiver = object : BroadcastReceiver() {
//        override fun onReceive(contxt: Context?, intent: Intent?) {
//            templateId = intent!!.getIntExtra("templateId", -1)
//            Log.d("templateId", templateId.toString())
//        }
//    }

    override fun onDestroy() {
        super.onDestroy()
//        LocalBroadcastManager.getInstance(requireContext())
//            .unregisterReceiver(broadCastReceiver)
    }

}