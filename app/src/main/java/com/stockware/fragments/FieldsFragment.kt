package com.stockware.fragments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.adapter.AddFieldsAdapter
import com.stockware.adapter.DragManageAdapter
import com.stockware.adapter.TemplateRecyclerAdapter
import com.stockware.dialog_fragments.AddNewFieldDialogFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.common_recycler_view.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*
import kotlin.collections.ArrayList


/*
    * This fragment is for creating templates and editing fields
 */

class FieldsFragment() : BaseRecyclerViewFragment() {
    var templateId: Int? = null
    var orderId: Int? = null
    val arrayList = ArrayList<Field>()
    lateinit var adapter: DragManageAdapter

    //    val fieldsList = ArrayList<Field>()
    var creatingTemplate = false
    var editTemplate: String? = null
    var isEditTemplateCustom: String? = null
    var editOrder = ArrayList<FieldOrder>()
    var editTemplateCustom = ArrayList<FieldOrder>()
    var editTemplateNew = ArrayList<FieldCreate>()


    val touch = false
    override fun getLayout(): Int {
        return R.layout.fragment_recycler_view
    }

    override fun endMenuTextItemClicked() {
        if (orderId != null){
            editTemplateCustom.add(0, FieldOrder(arrayList[0].field_id,1))
            changeOrderEditTemplate(editTemplateCustom)
        }

        else if (editTemplate.equals("editTemplate")) {
            editTemplateCustom.add(0, FieldOrder(arrayList[0].field_id,1))
            changeOrder(editTemplateCustom)
        } else if (creatingTemplate) {
            CommonMethods.showProgressDialog(requireContext())
            val hashMap = HashMap<String, Any>()

            var list = mutableListOf<FieldCreate>()
         var fiedl=   FieldCreate(
                "Category",
                1,
                Constants.TEXT,
                Constants.IS_LOCKED,120
            )
            list.add(0,fiedl)
            list.addAll(OrderTabActivity.createFieldsList)
            hashMap["fields"] = list
            if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else
                RestClient.get().addTemplate(hashMap)
                    .enqueue(object : Callback<PojoPostTemplateResponse> {
                        override fun onFailure(
                            call: Call<PojoPostTemplateResponse>,
                            t: Throwable
                        ) {
                            CommonMethods.dismissProgressDialog()
                            CommonMethods.showToastMessage(
                                requireContext(),
                                getString(R.string.timeOutMsg)
                            )
                            Log.d("failure ", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<PojoPostTemplateResponse>,
                            response: Response<PojoPostTemplateResponse>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    response.body()!!.message
                                )
                                activity!!.onBackPressed()
                            } else {
                                CommonMethods.dismissProgressDialog()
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
        } else {
            if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                val hashMap = HashMap<String, Any>()
                if (isEditTemplateCustom.equals("editTemplateCustom")) {
                    changeOrder(editTemplateCustom)
//                        hashMap["fieldOrder"] = editTemplateCustom
                }
//

            }
        }

    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setMarginHorizontally(20)
        setMarginVertically(12)


        swipeRefresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            adapter.isClickable = false
            if (arguments != null) {
                setToolbar(getString(R.string.fields), "", true)
                if (requireArguments().getString(Constants.FRAG_NAME)
                        .equals(NewOrderDetailFragment::class.java.name)
                ) {
                    orderId = requireArguments().getInt(Constants.ORDER_ID)
                    getEditTemplateFields()
                } else {
                    templateId = requireArguments().getInt("template_id")
                    getFieldsList()
                }

            }
//            swipeRefresh.isRefreshing = false
        })



        if (arguments == null)
            swipeRefresh.isEnabled = false

        //Registering broadcast Receiver
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_UPDATE_FIELDS)
            )

        if (arguments != null) {
            if (requireArguments().getString(Constants.FRAG_NAME)
                    .equals(NewOrderDetailFragment::class.java.name)
            ) {
                orderId = requireArguments().getInt(Constants.ORDER_ID)
                getEditTemplateFields()
            } else {
                templateId = requireArguments().getInt("template_id")
                getFieldsList()
            }

            setToolbar(getString(R.string.fields), "", true)
        } else {
            creatingTemplate = true
            OrderTabActivity.createFieldsList.clear()
//            OrderTabActivity.createFieldsList.add(
//                FieldCreate(
//                    "Category",
//                    1,
//                    Constants.TEXT,
//                    Constants.IS_LOCKED,120
//                )
//            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "Product",
                    2,
                    Constants.TEXT,
                    Constants.IS_LOCKED,150
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "QTY In Stock",
                    3,
                    Constants.NUMBER,
                    Constants.IS_LOCKED,80
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "Units",
                    4,
                    Constants.TEXT,
                    Constants.IS_LOCKED,60
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "QTY Required",
                    5,
                    Constants.NUMBER,
                    Constants.IS_LOCKED,80
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "QTY Purchase",
                    6,
                    Constants.NUMBER,
                    Constants.IS_LOCKED,80
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "QTY Received",
                    7,
                    Constants.NUMBER,
                    Constants.IS_LOCKED,80
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "Supplier",
                    8,
                    Constants.TEXT,
                    Constants.IS_LOCKED,120
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "Notes",
                    9,
                    Constants.TEXT,
                    Constants.IS_LOCKED,180
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "Color",
                    10,
                    Constants.TEXT,
                    Constants.IS_LOCKED,80
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "Purchased In Full",
                    11,
                    Constants.BOOLEAN,
                    Constants.IS_LOCKED,80
                )
            )
            OrderTabActivity.createFieldsList.add(
                FieldCreate(
                    "Received In Full",
                    12,
                    Constants.BOOLEAN,
                    Constants.IS_LOCKED,80
                )
            )

            setToolbar(getString(R.string.fields), getString(R.string.save), true)
            val itemAdapter =
                AddFieldsAdapter(requireContext(), null, OrderTabActivity.createFieldsList, null)
            recyclerView.setBackgroundResource(R.drawable.pay_text_bg)
            recyclerView.adapter = itemAdapter
            // Setup ItemTouchHelper
            val callback = DragManageAdapter(
                null,
                OrderTabActivity.createFieldsList,
                itemAdapter,
                ItemTouchHelper.UP.or(ItemTouchHelper.DOWN),
                ItemTouchHelper.LEFT.or(ItemTouchHelper.RIGHT)
            )
            adapter = callback
            adapter.isClickable = true
            val helper = ItemTouchHelper(callback)
            helper.attachToRecyclerView(recyclerView)
        }

        tvAddNew.apply {
            text = getString(R.string.addNewField)
            visibility = View.VISIBLE
            setOnClickListener {
                val bundle = Bundle()
                if (creatingTemplate)
                    bundle.putString(Constants.FRAG_NAME, "creatingTemplate")
                else if (templateId != null) {
                    bundle.putString(Constants.FRAG_NAME, TemplateRecyclerAdapter::class.java.name)
                    bundle.putInt("template_id", templateId!!)
                } else if (orderId != null) {
                    bundle.putString(Constants.FRAG_NAME, NewOrderDetailFragment::class.java.name)
                    bundle.putInt(Constants.ORDER_ID, orderId!!)

                }
                bundle.putInt(Constants.ARRAY_SIZE, arrayList.size)
                AddNewFieldDialogFragment().apply { arguments = bundle }
                    .show(requireFragmentManager(), "addFields")
//

            }
        }


    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            Log.d("onRecField", "yes")
            adapter.isClickable = false
            if (intent!!.getIntExtra(Constants.UPDATE_FIELDS, -1) == Constants.WITH_ID)
            {
                getFieldsList()
            }
            else if (intent.getStringExtra(Constants.UPDATE_FIELDS)
                    .equals(Constants.CHANGE_ORDER_TEMPLATE)
            ) {
                isEditTemplateCustom = "editTemplateCustom"
                editTemplateCustom.clear()
                editTemplateCustom.addAll(
                    Gson().fromJson(
                        intent.getStringExtra("editOrder"),
                        object :
                            TypeToken<List<FieldOrder>>() {}.type
                    )
                )
                adapter.isClickable = true
                setToolbar(getString(R.string.fields), getString(R.string.update), true)
            } else if (intent.getIntExtra(
                    Constants.UPDATE_FIELDS,
                    -1
                ) == Constants.EDIT_TEMPLATE_ADD_FIELD
            ) {
                getEditTemplateFields()
            } else {
                recyclerView.adapter!!.notifyDataSetChanged()
            }

        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }

    fun getFieldsList() {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            swipeRefresh.isRefreshing = true
            arrayList.clear()
            RestClient.get().getTemplate(templateId!!)
                .enqueue(object : Callback<List<Field>> {
                    override fun onFailure(
                        call: Call<List<Field>>,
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
                        call: Call<List<Field>>,
                        response: Response<List<Field>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false

                            if (response.body() != null && response.isSuccessful) {
                                arrayList.addAll(response.body()!!)
                                var fieldsList=ArrayList<Field>()
                                for(field in arrayList){
                                    if(!field.field_id.toLowerCase().equals("category"))
                                        fieldsList.add(field)

                                }
                                if(!creatingTemplate)
                                    OrderTabActivity.createFieldsList.clear()   //clearing list as template is created

                                val itemAdapter = AddFieldsAdapter(
                                    requireContext(),
                                    fieldsList,
                                    OrderTabActivity.createFieldsList, null
                                )
                                recyclerView.setBackgroundResource(R.drawable.pay_text_bg)

                                recyclerView.adapter = itemAdapter


                                // Setup ItemTouchHelper
                                val callback = DragManageAdapter(
                                    fieldsList,
                                    null,
                                    itemAdapter,
                                    ItemTouchHelper.UP.or(ItemTouchHelper.DOWN),
                                    ItemTouchHelper.LEFT.or(ItemTouchHelper.RIGHT)
                                )
                                adapter = callback
                                adapter.isClickable = true
                                val helper = ItemTouchHelper(callback)
                                helper.attachToRecyclerView(recyclerView)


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

    fun getEditTemplateFields() {
        arrayList.clear()
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            swipeRefresh.isRefreshing = true
            arrayList.clear()
            RestClient.get().getEditOrderFields(orderId!!)
                .enqueue(object : Callback<List<Field>> {
                    override fun onFailure(
                        call: Call<List<Field>>,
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
                        call: Call<List<Field>>,
                        response: Response<List<Field>>
                    ) {
                        if (swipeRefresh != null) {
                            swipeRefresh.isRefreshing = false
                            if (response.body() != null && response.isSuccessful) {
                                Log.e("Success", Gson().toJson(response.body()))

                                arrayList.addAll(response.body()!!)
                                Log.d("items", "${arrayList}")
                                var fieldsList=ArrayList<Field>()
                                for(field in arrayList){
                                    if(!field.field_id.toLowerCase().equals("category"))
                                        fieldsList.add(field)

                                }
                                val itemAdapter = AddFieldsAdapter(
                                    requireContext(),
                                    fieldsList,
                                    OrderTabActivity.createFieldsList,
                                    orderId
                                )
                                recyclerView.setBackgroundResource(R.drawable.pay_text_bg)
                                recyclerView.adapter = itemAdapter

                                // Setup ItemTouchHelper
                                val callback = DragManageAdapter(
                                    fieldsList,
                                    null,
                                    itemAdapter,
                                    ItemTouchHelper.UP.or(ItemTouchHelper.DOWN),
                                    ItemTouchHelper.LEFT.or(ItemTouchHelper.RIGHT)
                                )
                                adapter = callback
                                adapter.isClickable = true
                                val helper = ItemTouchHelper(callback)
                                helper.attachToRecyclerView(recyclerView)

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

    fun changeOrder(editOrder: MutableList<FieldOrder>) {
        Log.d("updatedFields", "yess")
        val hashMap = HashMap<String, Any>()
        hashMap["fieldOrder"] = editOrder
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().editFields(hashMap)
                .enqueue(object : Callback<PojoMessageResponse> {
                    override fun onFailure(
                        call: Call<PojoMessageResponse>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure ", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<PojoMessageResponse>,
                        response: Response<PojoMessageResponse>
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("codeF", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {
                            setToolbar(getString(R.string.fields), "", true)
                            CommonMethods.showToastMessage(
                                requireContext(),
                                response.body()!!.message
                            )

                        } else {
                            CommonMethods.showErrorMessage(
                                requireContext(),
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

    fun changeOrderEditTemplate(editOrder: MutableList<FieldOrder>) {
        Log.d("updatedFields", "yess")
        val hashMap = HashMap<String, Any>()
        if (orderId != null)
            hashMap["order_id"] = orderId!!
        hashMap["fieldOrder"] = editOrder
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().editFieldsEditTemplate(hashMap)
                .enqueue(object : Callback<PojoMessageResponse> {
                    override fun onFailure(
                        call: Call<PojoMessageResponse>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure ", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<PojoMessageResponse>,
                        response: Response<PojoMessageResponse>
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("codeF", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {
                            CommonMethods.showToastMessage(
                                requireContext(),
                                response.body()!!.message
                            )
                            setToolbar(getString(R.string.fields), "", true)
                        } else {
                            CommonMethods.showErrorMessage(
                                requireContext(),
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