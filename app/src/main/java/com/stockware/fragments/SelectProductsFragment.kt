package com.stockware.fragments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.gson.Gson
import com.stockware.R
import com.stockware.adapter.SelectProductsAdapter
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.ProductsBySupplierId
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.common_recycler_view.*
import kotlinx.android.synthetic.main.fragment_select_products.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class SelectProductsFragment : BaseRecyclerViewFragment() {

    var productsId = mutableListOf<Int>()
    lateinit var adapter: SelectProductsAdapter

    //    var selectedproducts = mutableListOf<ProductsBySupplierId>()
    var selectedproducts = ArrayList<ProductsBySupplierId>()
    val productsList = ArrayList<ProductsBySupplierId>()
    val productsListSet = mutableSetOf<ProductsBySupplierId>()
    var selectAll = false

    companion object {
        var productsListToSend = ArrayList<ProductsBySupplierId>()
    }

    override fun getLayout(): Int {
        return R.layout.fragment_select_products
    }

    override fun endMenuTextItemClicked() {
        var list = adapter.selectedProducts()
        Log.d("productsList", "$list")
        for (product in productsList)
            productsListSet.add(product)
        Log.d("productListSet", "$productsListSet")

        selectedproducts.clear()
        Log.d("lisId", "$list")
//        for (i in 0..list.size - 1) {
//            for (product in productsListSet) {
//                if (product.id == list[i])
//                    selectedproducts.add(product)
//            }
//        }
       for(i in 0 until productsListToSend.size){
           if(productsListToSend[i].isSelected)
               selectedproducts.add(productsListToSend[i])
       }


        Log.d("selectedProducts", "$selectedproducts")
        Log.d("selectedProducts", selectedproducts.size.toString())

        if (selectedproducts.size == 0)
            CommonMethods.showToastMessage(requireContext(), getString(R.string.plzSelectProduct))
        else {
            val bundle = Bundle()
            val selectedProducts = Gson().toJson(selectedproducts.toList())
            if ((requireArguments().getString("activityName").equals("OrderTabActivity")))
                bundle.putString("activityName", "OrderTabActivity")
            else
                bundle.putString("activityName", NewOrderDetailFragment::class.java.name)
            bundle.putInt(Constants.ORDER_ID, requireArguments().getInt(Constants.ORDER_ID))
            bundle.putString("selectedProducts", selectedProducts)
            bundle.putString("supplierName", requireArguments().getString("supplierName"))
            bundle.putString("supplierEmail", requireArguments().getString("supplierEmail"))
            bundle.putString(
                "supplierCompanyName",
                requireArguments().getString("supplierCompanyName")
            )

            CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
                SendMessageFragment().apply { arguments = bundle })
        }
    }

    override fun onResume() {
        super.onResume()
        selectedproducts.clear()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.selectProducts), getString(R.string.done), true)
        setMarginHorizontally(20)

        swipeRefresh.isEnabled = false
        //Api for getting products of specific order
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            swipeRefresh.isRefreshing = true
            RestClient.get().getProductsBySupplier(
                order_id = requireArguments().getInt(Constants.ORDER_ID),
                supplier_id = requireArguments().getInt(Constants.SUPPLIER_ID)
            )
                .enqueue(object : Callback<List<ProductsBySupplierId>> {
                    override fun onFailure(
                        call: Call<List<ProductsBySupplierId>>,
                        t: Throwable
                    ) {
//                        swipeRefresh.isRefreshing = false
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<List<ProductsBySupplierId>>,
                        response: Response<List<ProductsBySupplierId>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            if (response.body() != null && response.isSuccessful) {
                                Log.e("Success", Gson().toJson(response.body()))
                                productsList.clear()
                                productsList.addAll(response.body()!!)
                                productsListToSend.clear()
                                productsListToSend.addAll(response.body()!!)
//                                rvOrderList.layoutManager = mLayoutManager
                                adapter =
                                    SelectProductsAdapter(requireContext(), productsListToSend)
                                recyclerView.adapter = adapter
//                                recyclerView.adapter =
//                                    SelectProductsAdapter(requireContext(), productsList)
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
            //Registering broadcast Receiver
            LocalBroadcastManager.getInstance(requireContext())
                .registerReceiver(
                    broadCastReceiver,
                    IntentFilter(Constants.INTENT_FILTER_SELECTED_PRODUCTS)
                )
        }

        tvSelectProducts.setOnClickListener {
            if (tvSelectProducts.text.toString().trim().toLowerCase().equals("select all")) {
                for (i in 0 until productsListToSend.size) {
                    productsListToSend[i].isSelected = true
                }
                tvSelectProducts.setText(getString(R.string.unselectAll))
            } else {
                for (i in 0 until productsListToSend.size) {
                    productsListToSend[i].isSelected = false
                }
                tvSelectProducts.setText(getString(R.string.selectAll))
            }
            adapter.notifyDataSetChanged()
//            var allProductSelected = true
//            for (i in 0 until productsListToSend.size) {
//                if (!productsListToSend[i].isSelected) {
//                    allProductSelected = false
//                    break
//                } else
//                    allProductSelected = true
//            }
//            if (allProductSelected) {
//                    tvSelectProducts.setText(getString(R.string.unselectAll))
//                for (i in 0 until productsListToSend.size) {
//                    productsListToSend[i].isSelected = true
//                }
//            } else {
//                for (i in 0 until productsListToSend.size) {
//                    productsListToSend[i].isSelected = false
//                }
//                 tvSelectProducts.setText(getString(R.string.selectAll))
//            }


        }
    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            var allProductSelected = true
            for (i in 0 until productsListToSend.size) {
                if (!productsListToSend[i].isSelected) {
                    allProductSelected = false
                    break
                } else
                    allProductSelected = true
            }
            if (allProductSelected) {
                tvSelectProducts.setText(getString(R.string.unselectAll))
            } else {
                tvSelectProducts.setText(getString(R.string.selectAll))
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }

}