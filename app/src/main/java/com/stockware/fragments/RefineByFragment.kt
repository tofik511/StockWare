package com.stockware.fragments

import android.os.Bundle
import android.util.Log
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.stockware.R
import com.stockware.adapter.RefineByOrderAdapter
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.Field
import com.stockware.webservices.RefineData
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.common_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/*
    **This fragment is used for selecting from given categories and suppliers
    * registered a receiver to listen clear filters event

 */

class RefineByFragment : BaseRecyclerViewFragment() {

    //using companion so adapter functions can be accessed
    companion object {
        lateinit var adapter: RefineByOrderAdapter
        val categories = mutableSetOf<RefineData>()
        val suppliers = mutableSetOf<RefineData>()
        var selectedCategoriesForFilter = ArrayList<String>()
        var selectedSuppliersForFilter = ArrayList<Int>()
        fun getSuppliers(): List<Int> {
            var list = adapter.getCheckedSuppliers()
            Log.d("list", "$list")
            return list
        }

        fun getCategories(): List<String> {
            var list = adapter.getCheckedCategories()
            Log.d("list", "$list")
            return list
        }
    }

    var isApiHit = false
    private var products: JsonArray? = null

    override fun getLayout(): Int {
        return R.layout.common_recycler_view
    }

    override fun endMenuTextItemClicked() {
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        swipeRefresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            getCategoriesAndSuppliers()
            swipeRefresh.isRefreshing = false
        })

        if (requireArguments().containsKey(Constants.SELECTED_CATEGORY)) {
            selectedCategoriesForFilter =
                requireArguments().getStringArrayList(Constants.SELECTED_CATEGORY)!!
            Log.d("catFiltersRec", "$selectedCategoriesForFilter")
        }
        if (requireArguments().containsKey(Constants.SELECTED_SUPPLIER)) {
            selectedSuppliersForFilter =
                requireArguments().getIntegerArrayList(Constants.SELECTED_SUPPLIER)!!
            Log.d("supp", "$selectedSuppliersForFilter")
        }

    }

    override fun onResume() {
        super.onResume()
        if (!isApiHit) {
            getCategoriesAndSuppliers()
            isApiHit = true
        }
    }

    fun getCategoriesAndSuppliers() {
        //Api for getting order details
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get()
                .getOrderDetail(
                    requireArguments().getInt(Constants.ORDER_ID),
                    null,
                    null,
                    null,
                    null
                )
                .enqueue(object : Callback<JsonElement> {
                    override fun onFailure(
                        call: Call<JsonElement>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<JsonElement>,
                        response: Response<JsonElement>
                    ) {
                        CommonMethods.dismissProgressDialog()
                        if (response.body() != null && response.isSuccessful) {
                            Log.e("Success", Gson().toJson(response.body()))
                            categories.clear()
                            suppliers.clear()
                            val type = object : TypeToken<List<Field>>() {}.type

                            products =
                                (response.body() as JsonObject).getAsJsonArray("products")
                            Log.d("productsArray", "$products")
                            for (product in products!!) {
                                if (product.asJsonObject.get("supplier").toString()
                                        .replace("\"", "") != null &&
                                    product.asJsonObject.get("supplier_id").toString()
                                        .replace("\"", "") != "" &&
                                    product.asJsonObject.get("supplier").toString()
                                        .replace("\"", "") != "null" &&
                                    product.asJsonObject.get("supplier_id").toString()
                                        .replace("\"", "") != "null"
                                )


                                    suppliers.add(
                                        RefineData(
                                            null,
                                            null,
                                            product.asJsonObject.get("supplier").toString()
                                                .replace("\"", ""),
                                            product.asJsonObject.get("supplier_id").toString()
                                                .replace("\"", "").toInt()
                                        )
                                    )
                            }
                            for (product in products!!) {
                                categories.add(
                                    RefineData(
                                        product.asJsonObject.get("category").toString()
                                            .replace("\"", ""),
                                        product.asJsonObject.get("category_id").toString()
                                            .replace("\"", "").toInt(),
                                        null,
                                        null
                                    )
                                )

                            }
                            var sortedByName = categories.sortedBy { it.category!!.toUpperCase() }
                            var sortedBySupplierName =
                                suppliers.sortedBy { it.supplier!!.toUpperCase() }
//                            var sortedByName =  categories.sortedBy { myObject -> categories.ca }
                            Log.d("sortedList", "$sortedByName")

                            Log.d(
                                "sortedList",
                                "${
                                    categories.toMutableList()
                                        .sortedBy { it.category!!.toUpperCase() }
                                }"
                            )

                            Log.d("list", "$categories")
                            adapter =
                                RefineByOrderAdapter(
                                    requireContext(),
                                    sortedByName.toList(),
                                    sortedBySupplierName.toList(), selectedCategoriesForFilter,
                                    selectedSuppliersForFilter
                                )
                            recyclerView.adapter = adapter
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
}