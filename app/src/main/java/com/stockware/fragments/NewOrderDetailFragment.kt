package com.stockware.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.CompoundButton
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.Toolbar
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import com.stockware.R
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.Field
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_order_detail.*
import kotlinx.android.synthetic.main.item_order_list.*
import kotlinx.android.synthetic.main.order_create_date.view.*
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.set

/*
    *This fragment is foe showing order details
    * it contains option for filter,edit,delete order
    * on click of Show details w have option for duplicate order, edit template marking it as complete
    * broadcast receiver are used to check whether filters are applied or not
 */

class NewOrderDetailFragment : Fragment(), View.OnClickListener {

    private var commentCount: Int? = null
    var isClicked = false
    var orderStatus = -1
    var selectedCategoriesForFilter = ArrayList<String>()
    var selectedSuppliersForFilter = ArrayList<Int>()

    //    val productsList = ArrayList<ProductOrderDetail>()
    val productsFieldHeader = ArrayList<Field>()
    var sort: Int? = null
    var filter: Int? = null

    //
    var orderDetails: JsonElement? = null
    var isApiHit = false
    private val hashMapColors = HashMap<String, String>()
    private var products: JsonArray? = null
    var productsToSend = JSONArray()
    var receiverCheck = false
    var filtersApplied=false
    lateinit var alertDialog: AlertDialog
    private var cal = Calendar.getInstance()
    var displayDateFormat: SimpleDateFormat? = null
    val sendDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    lateinit var editDate:TextView
    var  orderEditDate:String?=null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_order_detail, container, false)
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
        hashMapColors.clear()
        hashMapColors.put("#ffadad", "Pink")
        hashMapColors.put("#ffd6a5", "Orange")
        hashMapColors.put("#fdffb6", "Yellow")
        hashMapColors.put("#caffbf", "Green")
        hashMapColors.put("#a0c4ff", "Blue")
        hashMapColors.put("#ffc6ff", "Purple")
        hashMapColors.put("#D9D9D9", "Grey")
        hashMapColors.put("#ffffff", "White")



        orderDetailToolbar.title = getString(R.string.orderDetail)
        Log.d("orderStatus", requireArguments().getInt(Constants.ORDER_STATUS).toString())
        if (requireArguments().getInt(Constants.ORDER_STATUS) == 0) {
            switchOrderToggle.isChecked = false
            tvStatusValue.text = requireContext().resources.getString(R.string.inProgress)
            tvStatusValue.setTextColor(requireContext().getColor(R.color.yellowColor))
            tvToggleText.text = getString(R.string.no)
        } else {
            tvSendSupplier.visibility = View.GONE
            switchOrderToggle.isChecked = true
            tvStatusValue.text = requireContext().resources.getString(R.string.completed)
            tvStatusValue.setTextColor(requireContext().getColor(R.color.greenColor))
            tvToggleText.text = getString(R.string.yes)
        }



        orderDetailToolbar.setNavigationIcon(R.drawable.back_toolbar)
        orderDetailToolbar.setNavigationOnClickListener {
            selectedCategoriesForFilter.clear()
            selectedSuppliersForFilter.clear()
            activity!!.finish()
//            requireActivity().onBackPressed()
        }


        activity?.onBackPressedDispatcher?.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    selectedCategoriesForFilter.clear()
                    selectedSuppliersForFilter.clear()
                    activity!!.finish()
//                    (context as OrderTabActivity).supportFragmentManager.beginTransaction().
//                    remove((context as OrderTabActivity).supportFragmentManager.findFragmentById(R.id.fragmentContainer)!!).commit()
                }
            })

        if (ApplicationGlobal.profile!!.plan_id.equals(Constants.BUSINESS_SUBSCRIPTION)) {
            btnEditTemplate.visibility = View.VISIBLE
        }
        //setting onClickListener
        ivFilter.setOnClickListener(this)
        ivEditOrderDetail.setOnClickListener(this)
        ivDeleteOrder.setOnClickListener(this)
        tvSendSupplier.setOnClickListener(this)
        tvComments.setOnClickListener(this)
        btnDuplicateOrder.setOnClickListener(this)
        btnEditTemplate.setOnClickListener(this)
        btnDetails.setOnClickListener(this)
        btnEditDate.setOnClickListener(this)

        if (!isApiHit && !filtersApplied)
            getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), null, null, null, null)
else if(!isApiHit && filtersApplied){
            filtersAppliedCheck()
        }
        Log.d("sort","$sort")
        Log.d("filter","$filter")

        switchOrderToggle.setOnTouchListener(View.OnTouchListener { view, motionEvent ->
            isClicked = true
            false
        })

        switchOrderToggle.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (isClicked) {
                isClicked = false
                if (isChecked) {
                    changeStatus(
                        requireArguments().getInt(Constants.ORDER_ID),
                        Constants.RECEIVED
                    )

                } else {
                    changeStatus(
                        requireArguments().getInt(Constants.ORDER_ID),
                        Constants.IN_PROGRESS
                    )

                }
            }
        })


    }

    override fun onResume() {
        super.onResume()
        //Registering broadcast Receiver
        if (!receiverCheck) {
            Log.d("here", "receiver")
            LocalBroadcastManager.getInstance(requireContext())
                .registerReceiver(
                    broadCastReceiver,
                    IntentFilter(Constants.INTENT_FILTER_SELECTED_SUPPLIER)
                )

            receiverCheck = true
        }


    }

    override fun onClick(v: View?) {
        val bundle = Bundle()
        if (v == ivFilter) {
            bundle.putInt(Constants.ORDER_ID, requireArguments().getInt(Constants.ORDER_ID))
            if (sort != null)
                bundle.putInt(Constants.SORT, sort!!)
            if (selectedCategoriesForFilter.size > 0)
                bundle.putStringArrayList(Constants.SELECTED_CATEGORY, selectedCategoriesForFilter)
            if (selectedSuppliersForFilter.size > 0)
                bundle.putIntegerArrayList(Constants.SELECTED_SUPPLIER, selectedSuppliersForFilter)
            if (filter != null)
                bundle.putInt(Constants.FILTER_BY, filter!!)
            val filterOrderFragment = FilterOrderFragment()
            filterOrderFragment.setArguments(bundle)
            CommonMethods.replaceFragmentWithBackStack(
                requireActivity().supportFragmentManager,
                filterOrderFragment
            )

        } else if (v == tvSendSupplier) {
            isApiHit = false
            bundle.putInt(Constants.ORDER_ID, requireArguments().getInt(Constants.ORDER_ID))
            val selectSupplierFragment = SelectSupplierFragment()
            selectSupplierFragment.setArguments(bundle)
            CommonMethods.replaceFragmentWithBackStack(
                requireActivity().supportFragmentManager,
                selectSupplierFragment
            )
        } else if (v == tvComments) {
            isApiHit = false
            bundle.putInt(Constants.ORDER_ID, requireArguments().getInt(Constants.ORDER_ID))
            bundle.putString("activityName", NewOrderDetailFragment::class.java.name)
            val commentsFragment = CommentsFragment()
            commentsFragment.setArguments(bundle)
            CommonMethods.replaceFragmentWithBackStack(
                requireActivity().supportFragmentManager,
                commentsFragment
            )
        } else if (v == ivEditOrderDetail) {
            if (products != null) {
                isApiHit = false
                bundle.putInt(Constants.TYPE, 1)
                if (orderDetails!!.asJsonObject.get("required").toString().replace("\"", "")
                        .equals("null")
                )
                    bundle.putInt(
                        "required",
                        0
                    )
                else
                    bundle.putInt(
                        "required",
                        orderDetails!!.asJsonObject.get("required").toString().replace("\"", "")
                            .toInt()
                    )
                if (orderDetails!!.asJsonObject.get("available").toString().replace("\"", "")
                        .equals("null")
                )
                    bundle.putInt(
                        "available",
                        0
                    )
                else bundle.putInt(
                    "available",
                    orderDetails!!.asJsonObject.get("available").toString().replace("\"", "")
                        .toInt()
                )
                bundle.putInt(Constants.ORDER_ID, requireArguments().getInt(Constants.ORDER_ID))
                bundle.putString(Constants.FIELDS, Gson().toJson(productsFieldHeader))

                var array: String
                array = productsToSend.toString()
                val parser = JsonParser()
                val products: JsonElement = parser.parse(array)
                val productsArray = products.asJsonArray
                Log.d("jsonArray", "$productsArray")
                Log.d("productLen", "$products")
                bundle.putString(Constants.PRODUCTS, Gson().toJson(productsArray))
                println(productsArray)
//                CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
//                    NewCreateOrderFragment().apply { arguments = bundle }
//                )
                CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
                    EditOrderScrollFragment().apply { arguments = bundle }
//                    EditOrderWithoutScrollFragment().apply { arguments = bundle }
                )
            }
        } else if (v == btnDuplicateOrder) {
            if (products != null) {
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.duplicateOrder))
                    .setMessage(getString(R.string.duplicateOrderMsg))
                    .setCancelable(true)
                    .setPositiveButton(getString(R.string.yes)) { _, _ ->
                        isApiHit = false
                        bundle.putInt(Constants.DUPLICATE_TYPE, 1)
                        bundle.putInt(Constants.TYPE, 2)
                        bundle.putInt(
                            "required",
                            orderDetails!!.asJsonObject.get("required").toString().replace("\"", "")
                                .toInt()
                        )
                        bundle.putInt(
                            "available",
                            orderDetails!!.asJsonObject.get("available").toString()
                                .replace("\"", "").toInt()
                        )
                        bundle.putInt(
                            Constants.ORDER_ID,
                            requireArguments().getInt(Constants.ORDER_ID)
                        )
                        bundle.putString(Constants.FIELDS, Gson().toJson(productsFieldHeader))
                        var array: String
                        array = productsToSend.toString()
                        val parser = JsonParser()
                        val productElement: JsonElement = parser.parse(array)
                        val productsArray = productElement.asJsonArray
                        Log.d("jsonArray", "$productsArray")
                        Log.d("productLen", "$products")
                        bundle.putString(Constants.PRODUCTS, Gson().toJson(productsArray))
                        CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
                            CreateOrderScrollFragment().apply { arguments = bundle }
                        )

                    }
                    .setNegativeButton(getString(R.string.no)) { _, _ ->
                        isApiHit = false
                        bundle.putInt(Constants.DUPLICATE_TYPE, 2)
                        bundle.putInt(Constants.TYPE, 2)
                        bundle.putInt(
                            "required",
                            orderDetails!!.asJsonObject.get("required").toString().replace("\"", "")
                                .toInt()
                        )
                        bundle.putInt(
                            "available",
                            orderDetails!!.asJsonObject.get("available").toString()
                                .replace("\"", "").toInt()
                        )
                        bundle.putInt(
                            Constants.ORDER_ID,
                            requireArguments().getInt(Constants.ORDER_ID)
                        )
                        bundle.putString(Constants.FIELDS, Gson().toJson(productsFieldHeader))
                        var array: String
                        array = productsToSend.toString()
                        val parser = JsonParser()
                        val productElement: JsonElement = parser.parse(array)
                        val productArray = productElement.asJsonArray
                        Log.d("jsonArray", "$productArray")
                        Log.d("productLen", "$products")
                        bundle.putString(Constants.PRODUCTS, Gson().toJson(productArray))

                        CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
                            CreateOrderScrollFragment().apply { arguments = bundle }
                        )
                    }
                    .create().show()
            }
        } else if (v == btnEditTemplate) {
            if (products != null) {
                isApiHit = false
                bundle.putInt(
                    Constants.ORDER_ID,
                    requireArguments().getInt(Constants.ORDER_ID)
                )
                bundle.putString(Constants.FRAG_NAME, NewOrderDetailFragment::class.java.name)
                CommonMethods.replaceFragmentWithBackStack(requireActivity().supportFragmentManager,
                    FieldsFragment().apply { arguments = bundle }
                )
            }
        } else if (v == ivDeleteOrder) {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.deleteOrder))
                .setMessage(getString(R.string.deleteOrderMsg))
                .setCancelable(true)
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    if (!CommonMethods.isNetworkConnected(requireContext()))
                        CommonMethods.showToastMessage(
                            requireContext(),
                            requireContext().getString(R.string.networkErrorMsg)
                        )
                    else {
                        CommonMethods.showProgressDialog(requireContext())
                        // for deletion of user
                        RestClient.get().deleteOrder(requireArguments().getInt(Constants.ORDER_ID))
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
                                    Log.d("onFailure", t.message.toString())
                                }

                                override fun onResponse(
                                    call: Call<PojoMessageResponse>,
                                    response: Response<PojoMessageResponse>
                                ) {
                                    CommonMethods.dismissProgressDialog()
                                    if (response.body() != null && response.isSuccessful) {
                                        val intent = Intent(Constants.INTENT_FILTER_MY_ORDERS)
                                        intent.putExtra(
                                            Constants.FRAG_NAME,
                                            NewOrderDetailFragment::class.java.name
                                        )
                                        LocalBroadcastManager.getInstance(requireContext())
                                            .sendBroadcast(intent)
                                        activity!!.onBackPressed()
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
                .setNegativeButton(getString(R.string.no)) { _, _ ->
                }
                .create().show()

        } else if (v == btnDetails) {
            if (btnDetails.text == getString(R.string.showDetails)) {
                btnDetails.text = getString(R.string.hideDetails)
                rlDetails.visibility = View.VISIBLE

            } else {
                btnDetails.text = getString(R.string.showDetails)
                rlDetails.visibility = View.GONE
            }
        }
        else if(v==btnEditDate){
            displayDateFormat = SimpleDateFormat(getString(R.string.datePattern), Locale.ENGLISH)
            var dateString=CommonMethods.getUTCtoLocalTime(
                orderDetails!!.asJsonObject.get("ordered_at").toString()
                    .replace("\"", ""),
                getString(R.string.datePattern)
            )
            orderEditDate =
                sendDateFormat.format(displayDateFormat!!.parse(dateString))

            var year=CommonMethods.getPattern(orderEditDate!!,"yyyy")
            var month=CommonMethods.getPattern(orderEditDate!!,"MM")
            var day=CommonMethods.getPattern(orderEditDate!!,"dd")

            DatePickerDialog(
                requireContext(), dateSetListener,
                year!!.toInt(),
                (month!!.toInt()-1),
                day!!.toInt()
            ).show()
//            val builder = AlertDialog.Builder(requireContext())
//            val inflater =layoutInflater
//            val dialogView = inflater.inflate(R.layout.order_create_date, null)
//            builder.setView(dialogView)
//            alertDialog = builder.create()
//            alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
//            alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//            dialogView.tvCenter.text=getString(R.string.editDate)
//            dialogView.btnDone.text=getString(R.string.update)
//            editDate = dialogView.findViewById(R.id.btnSelectDate)
//            displayDateFormat = SimpleDateFormat(getString(R.string.datePattern), Locale.ENGLISH)
//            editDate.text =
//                CommonMethods.getUTCtoLocalTime(
//                    orderDetails!!.asJsonObject.get("ordered_at").toString()
//                        .replace("\"", ""),
//                    getString(R.string.datePattern)
//                )
//            orderEditDate =
//                sendDateFormat.format(displayDateFormat!!.parse(editDate.text.toString()))
//
//           var year=CommonMethods.getPattern(orderEditDate!!,"yyyy")
//           var month=CommonMethods.getPattern(orderEditDate!!,"MM")
//           var day=CommonMethods.getPattern(orderEditDate!!,"dd")
//            dialogView.btnSelectDate.setOnClickListener {
//                DatePickerDialog(
//                    requireContext(), dateSetListener,
//                    year!!.toInt(),
//                    (month!!.toInt()-1),
//                    day!!.toInt()
//                ).show()
//            }
//            dialogView.btnDone.setOnClickListener {
//                if (!CommonMethods.isNetworkConnected(requireContext())) {
//                    CommonMethods.showToastMessage(
//                        requireContext(),
//                        getString(R.string.networkErrorMsg)
//                    )
//                } else {
//                    val hashMap = HashMap<String, Any>()
//                    hashMap["order_id"] = requireArguments().getInt(Constants.ORDER_ID)
//                    hashMap["ordered_at"] = orderEditDate?: ""
//
//                    CommonMethods.showProgressDialog(requireContext())
//                    RestClient.get().editOrderDate(hashMap)
//                        .enqueue(object : Callback<PojoMessageResponse> {
//                            override fun onFailure(
//                                call: Call<PojoMessageResponse>,
//                                t: Throwable
//                            ) {
//                                CommonMethods.dismissProgressDialog()
//                                alertDialog.dismiss()
//                                Log.d("failure ", t.message.toString())
//                            }
//
//                            override fun onResponse(
//                                call: Call<PojoMessageResponse>,
//                                response: Response<PojoMessageResponse>
//                            ) {
//                                CommonMethods.dismissProgressDialog()
//                                Log.d("code", response.code().toString())
//                                if (response.body() != null && response.isSuccessful) {
//
//CommonMethods.showToastMessage(requireContext(),response.body()!!.message)
//                                    alertDialog.dismiss()
//                                    if (!isApiHit && !filtersApplied)
//                                        getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), null, null, null, null)
//                                    else if(!isApiHit && filtersApplied){
//                                        filtersAppliedCheck()
//                                    }
//
//                                } else {
//                                    CommonMethods.dismissProgressDialog()
//                                    CommonMethods.showErrorMessage(
//                                        requireContext(),
//                                        response.errorBody()!!,
//                                        response.code().toString(),
//                                        requireActivity(),
//                                        requireFragmentManager()
//                                    )
//                                    alertDialog.dismiss()
//                                }
//                            }
//                        })
//                }
//
//            }
//            dialogView.ivCancelDialog.setOnClickListener {
//                alertDialog.dismiss()
//            }
//            alertDialog.show()
        }
    }
    private val dateSetListener =
        DatePickerDialog.OnDateSetListener {  view, year, monthOfYear, dayOfMonth ->
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, monthOfYear)
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            displayDateFormat = SimpleDateFormat(getString(R.string.datePattern), Locale.US)
            var dateSelected = displayDateFormat!!.format(cal.time)
            orderEditDate =
                sendDateFormat.format(displayDateFormat!!.parse(dateSelected))
            if (!CommonMethods.isNetworkConnected(requireContext())) {
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            } else {
                val hashMap = HashMap<String, Any>()
                hashMap["order_id"] = requireArguments().getInt(Constants.ORDER_ID)
                hashMap["ordered_at"] = orderEditDate?: ""

                CommonMethods.showProgressDialog(requireContext())
                RestClient.get().editOrderDate(hashMap)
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
                            CommonMethods.dismissProgressDialog()
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {

                                CommonMethods.showToastMessage(requireContext(),response.body()!!.message)

                                if (!isApiHit && !filtersApplied)
                                    getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), null, null, null, null)
                                else if(!isApiHit && filtersApplied){
                                    filtersAppliedCheck()
                                }

                            } else {
                                CommonMethods.dismissProgressDialog()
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
    //BroadCast Receiver, it performs various actions depending on events received
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent1: Intent?) {
            selectedCategoriesForFilter.clear()
            selectedSuppliersForFilter.clear()

            if (intent1?.getStringExtra(Constants.FRAG_NAME)
                    .equals(FilterOrderFragment::class.java.name)
            ) {
                isApiHit = true
                Log.d("ApiHit", isApiHit.toString())
                fragmentManager!!.popBackStackImmediate()
            }

            if (intent1?.getStringExtra(Constants.FRAG_NAME)
                    .equals(SelectSupplierFragment::class.java.name)
            )
                requireActivity().supportFragmentManager
                    .popBackStackImmediate(
                        null,
                        FragmentManager.POP_BACK_STACK_INCLUSIVE
                    )
//            else{
//                if (intent1?.getIntExtra(Constants.FILTER_BY, -1) != -1)
//                    filter = intent1?.getIntExtra(Constants.FILTER_BY, -1)
//                else
//                    filter = null
//                if (intent1?.getIntExtra(Constants.SORT, -1) != -1)
//                    sort = intent1?.getIntExtra(Constants.SORT, -1)
//                else
//                    sort = null
//                if(intent1?.getStringExtra(
//                    Constants.SELECTED_CATEGORY
//                ) != null)
//                    selectedCategoriesForFilter.addAll(
//                        Gson().fromJson(
//                            intent1.getStringExtra(
//                                Constants.SELECTED_CATEGORY
//                            ),
//                            object :
//                                TypeToken<List<String>>() {}.type
//                        )
//                    )
//                else
//                    selectedCategoriesForFilter.clear()
//                if(intent1?.getStringExtra(
//                        Constants.SELECTED_SUPPLIER
//                    ) != null)
//                    selectedSuppliersForFilter.addAll(
//                        Gson().fromJson(
//                            intent1.getStringExtra(
//                                Constants.SELECTED_SUPPLIER
//                            ),
//                            object :
//                                TypeToken<List<Int>>() {}.type
//                        )
//                    )
//                else
//                    selectedSuppliersForFilter.clear()
//                if(selectedCategoriesForFilter.isNotEmpty() &&selectedSuppliersForFilter.isNotEmpty())
//                getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), selectedCategoriesForFilter, selectedSuppliersForFilter, sort, filter)
//                else  if(selectedCategoriesForFilter.isEmpty() && selectedSuppliersForFilter.isEmpty() )
//                    getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), null, null, sort, filter)
//                else if(selectedSuppliersForFilter.isNotEmpty())
//                    getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), null, selectedSuppliersForFilter, sort, filter)
//                else
//                    getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), selectedCategoriesForFilter, null, sort, filter)
//            }
            else if (intent1?.getIntExtra(Constants.SORT, -1) != -1 && intent1?.getStringExtra(
                    Constants.SELECTED_CATEGORY
                ) == null
                && intent1?.getStringExtra(Constants.SELECTED_SUPPLIER) == null
            ) {
                filtersApplied=true
                if (intent1?.getIntExtra(Constants.FILTER_BY, -1) != -1)
                    filter = intent1?.getIntExtra(Constants.FILTER_BY, -1)
                else
                    filter = null
                sort = intent1?.getIntExtra(Constants.SORT, -1)
                getOrderDetails(
                    requireArguments().getInt(Constants.ORDER_ID), null, null,
                    intent1?.getIntExtra(Constants.SORT, -1), filter
                )
            } else if (intent1.getIntExtra(
                    Constants.SORT,
                    -1
                ) != -1 && intent1.getStringExtra(
                    Constants.SELECTED_CATEGORY
                ) != null
                && intent1.getStringExtra(Constants.SELECTED_SUPPLIER) != null
            ) {

                filtersApplied=true
                if (intent1.getIntExtra(Constants.FILTER_BY, -1) != -1)
                    filter = intent1.getIntExtra(Constants.FILTER_BY, -1)
                else
                    filter = null

                selectedCategoriesForFilter.addAll(
                    Gson().fromJson(
                        intent1.getStringExtra(
                            Constants.SELECTED_CATEGORY
                        ),
                        object :
                            TypeToken<List<String>>() {}.type
                    )
                )
                selectedSuppliersForFilter.addAll(
                    Gson().fromJson(
                        intent1.getStringExtra(
                            Constants.SELECTED_SUPPLIER
                        ),
                        object :
                            TypeToken<List<Int>>() {}.type
                    )
                )

                sort = intent1.getIntExtra(Constants.SORT, -1)
                getOrderDetails(
                    requireArguments().getInt(Constants.ORDER_ID),
                    selectedCategoriesForFilter,
                    selectedSuppliersForFilter,
                    intent1.getIntExtra(Constants.SORT, -1), filter
                )
            } else if (intent1.getIntExtra(
                    Constants.SORT,
                    -1
                ) != -1 && intent1.getStringExtra(
                    Constants.SELECTED_CATEGORY
                ) == null
                && intent1.getStringExtra(Constants.SELECTED_SUPPLIER) != null
            ) {
                filtersApplied=true
                selectedSuppliersForFilter.addAll(
                    Gson().fromJson(
                        intent1.getStringExtra(
                            Constants.SELECTED_SUPPLIER
                        ),
                        object :
                            TypeToken<List<Int>>() {}.type
                    )
                )
                sort = intent1.getIntExtra(Constants.SORT, -1)
                if (intent1.getIntExtra(Constants.FILTER_BY, -1) != -1)
                    filter = intent1.getIntExtra(Constants.FILTER_BY, -1)
                else
                    filter = null
                getOrderDetails(
                    requireArguments().getInt(Constants.ORDER_ID), null,
                    selectedSuppliersForFilter,
                    intent1.getIntExtra(Constants.SORT, -1), filter
                )
            } else if (intent1.getIntExtra(
                    Constants.SORT,
                    -1
                ) != -1 && intent1.getStringExtra(
                    Constants.SELECTED_CATEGORY
                ) != null
                && intent1.getStringExtra(Constants.SELECTED_SUPPLIER) == null
            ) {
                filtersApplied=true
                selectedCategoriesForFilter.addAll(
                    Gson().fromJson(
                        intent1.getStringExtra(
                            Constants.SELECTED_CATEGORY
                        ),
                        object :
                            TypeToken<List<String>>() {}.type
                    )
                )
                sort = intent1.getIntExtra(Constants.SORT, -1)
                if (intent1.getIntExtra(Constants.FILTER_BY, -1) != -1)
                    filter = intent1.getIntExtra(Constants.FILTER_BY, -1)
                else
                    filter = null
                getOrderDetails(
                    requireArguments().getInt(Constants.ORDER_ID),
                    selectedCategoriesForFilter,
                    null,
                    intent1.getIntExtra(Constants.SORT, -1), filter
                )
            } else if (intent1.getIntExtra(
                    Constants.SORT,
                    -1
                ) == -1 && intent1.getStringExtra(
                    Constants.SELECTED_CATEGORY
                ) == null
                && intent1.getStringExtra(Constants.SELECTED_SUPPLIER) != null
            ) {
                filtersApplied=true
                selectedSuppliersForFilter.addAll(
                    Gson().fromJson(
                        intent1.getStringExtra(
                            Constants.SELECTED_SUPPLIER
                        ),
                        object :
                            TypeToken<List<Int>>() {}.type
                    )
                )
                sort = null
                if (intent1.getIntExtra(Constants.FILTER_BY, -1) != -1)
                    filter = intent1.getIntExtra(Constants.FILTER_BY, -1)
                else
                    filter = null
                getOrderDetails(
                    requireArguments().getInt(Constants.ORDER_ID), null,
                    selectedSuppliersForFilter,
                    null, filter
                )
            } else {
                filtersApplied=false
                sort = null
                if (intent1.getIntExtra(Constants.FILTER_BY, -1) != -1)
                    filter = intent1.getIntExtra(Constants.FILTER_BY, -1)
                else
                    filter = null
                isApiHit = true
                fragmentManager!!.popBackStackImmediate()
                getOrderDetails(
                    requireArguments().getInt(Constants.ORDER_ID), null,
                    null,
                    null, filter
                )
                isApiHit = false //has to check this point
            }

        }
    }

    private fun setOrderDetails() {
        if (orderStatus == 1) {
            btnEditTemplate.visibility = View.GONE
            ivEditOrderDetail.visibility = View.GONE
            tvSendSupplier.visibility = View.GONE
            switchOrderToggle.isChecked = true
            ivDeleteOrder.visibility = View.GONE
            tvStatusValue.text =
                requireContext().resources.getString(R.string.completed)
            tvStatusValue.setTextColor(requireContext().getColor(R.color.greenColor))
            tvToggleText.text = getString(R.string.yes)
        } else {
            if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                    .equals(Constants.BUSINESS_SUBSCRIPTION)
            )
                btnEditTemplate.visibility = View.VISIBLE
            ivEditOrderDetail.visibility = View.VISIBLE
            if (orderDetails!!.asJsonObject.get("supplier").toString()
                    .replace("\"", "").toInt() == 1
            )
                tvSendSupplier.visibility = View.VISIBLE
            else
                tvSendSupplier.visibility = View.GONE
            ivDeleteOrder.visibility = View.VISIBLE
            switchOrderToggle.isChecked = false
            tvStatusValue.text =
                requireContext().resources.getString(R.string.inProgress)
            tvStatusValue.setTextColor(requireContext().getColor(R.color.yellowColor))
            tvToggleText.text = getString(R.string.no)
        }

    }

    fun getOrderDetails(
        orderId: Int,
        filter_by_category: ArrayList<String>?,
        filter_by_supplier: ArrayList<Int>?,
        sortBY: Int?,
        filterBY: Int?
    ) {
        //Api for getting order details
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get()
                .getOrderDetail(orderId, filter_by_category, filter_by_supplier, sortBY, filterBY)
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
//                        CommonMethods.dismissProgressDialog()
                        if (response.body() != null && response.isSuccessful) {
                            Log.e("Success", Gson().toJson(response.body()))
                            val type = object : TypeToken<List<Field>>() {}.type

                            productsFieldHeader.clear()
                            productsFieldHeader.addAll(
                                Gson().fromJson<List<Field>>(
                                    (response.body() as JsonObject).get(
                                        "fields"
                                    ), type
                                )
                            )
                            orderDetails = (response.body()!! as JsonObject).get("order")
                            orderStatus = orderDetails!!.asJsonObject.get("status").toString()
                                .replace("\"", "").toInt()
                            commentCount =
                                orderDetails!!.asJsonObject.get("comment_count").toString()
                                    .replace("\"", "").toInt()
                            if (orderDetails!!.asJsonObject.get("supplier").toString()
                                    .replace("\"", "").toInt() == 1
                            )
                                tvSendSupplier.visibility = View.VISIBLE
                            else
                                tvSendSupplier.visibility = View.GONE

                            tvDate.text = CommonMethods.getUTCtoLocalTime(
                                orderDetails!!.asJsonObject.get("ordered_at").toString()
                                    .replace("\"", ""),
                                getString(R.string.datePattern)
                            )
                            setOrderDetails()
                            setCommentCount()

                            products =
                                (response.body() as JsonObject).getAsJsonArray("products")

                            tableLayout.loadComponents(productsFieldHeader, products!!)
//
//
                            //clearing JSON Array
                            while (productsToSend.length() > 0) {
                                productsToSend.remove(0)
                            }

                            for (pr in products!!) {
                                var jsonObj = JSONObject()
                                jsonObj.put(
                                    "order_product_id",
                                    pr.asJsonObject.get("order_product_id").toString()
                                        .replace("\"", "")
                                )
                                for (i in 0..productsFieldHeader.size - 1) {
                                    val field = productsFieldHeader[i]
                                    if (pr.asJsonObject.get(field.field_id).toString()
                                            .replace("\"", "").equals("null")
                                    )
                                        jsonObj.put(field.field_id, "")
                                    else if (field.field_id.equals("product")) {
                                        jsonObj.put(
                                            field.field_id,
                                            pr.asJsonObject.get(field.field_id).toString()
                                                .replace("\"", "")
                                        )
                                        jsonObj.put(
                                            "product_id",
                                            pr.asJsonObject.get("product_id").toString()
                                                .replace("\"", "")
                                        )
                                    } else if (field.field_id.equals("category")) {
                                        jsonObj.put(
                                            field.field_id,
                                            pr.asJsonObject.get(field.field_id).toString()
                                                .replace("\"", "")
                                        )
                                        jsonObj.put(
                                            "category_id",
                                            pr.asJsonObject.get("category_id").toString()
                                                .replace("\"", "")
                                        )
                                    } else if (field.field_id.equals("supplier") && pr.asJsonObject.get(
                                            field.field_id
                                        ).toString()
                                            .replace(
                                                "\"",
                                                ""
                                            ) != null && !pr.asJsonObject.get(field.field_id)
                                            .toString()
                                            .replace("\"", "")
                                            .equals("null") && !pr.asJsonObject.get(field.field_id)
                                            .toString()
                                            .replace("\"", "").equals("")
                                    ) {
                                        jsonObj.put(
                                            field.field_id,
                                            pr.asJsonObject.get(field.field_id).toString()
                                                .replace("\"", "")
                                        )
                                        jsonObj.put(
                                            "supplier_id",
                                            pr.asJsonObject.get("supplier_id").toString()
                                                .replace("\"", "")
                                        )
                                    } else
                                        jsonObj.put(
                                            field.field_id,
                                            pr.asJsonObject.get(field.field_id).toString()
                                                .replace("\"", "")
                                        )
                                    jsonObj.put(
                                        "available", pr.asJsonObject.get("available").toString()
                                            .replace("\"", "")
                                    )

                                }

                                productsToSend.put(jsonObj)
//                                productsToSend.put(jsonObj)
                            }

                        } else {
                            if (response.code() == 400) {
                                CommonMethods.showErrorMessage(
                                    context!!,
                                    response.errorBody()!!,
                                    response.code().toString(),
                                    requireActivity(),
                                    requireFragmentManager()
                                )
                                activity!!.finish()
                            } else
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

    fun setCommentCount() {
        if (commentCount == 0)
            tvComments.text =
                requireContext().getString(R.string.addComment)
        else if (commentCount == 1)
            tvComments.text =
                commentCount.toString() + requireContext().getString(
                    R.string.comment
                )
        else
            tvComments.text =
                commentCount.toString() + requireContext().getString(
                    R.string.comments
                )
    }

    fun changeStatus(orderId: Int, status: Int) {
        if (!CommonMethods.isNetworkConnected(requireContext())) {
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.networkErrorMsg)
            )
        } else {
            val hashMap = HashMap<String, Any>()
            hashMap["order_id"] = orderId
            hashMap["status"] = status

            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().editOrder(hashMap)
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
                        CommonMethods.dismissProgressDialog()
                        Log.d("code", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {

                            if (status == Constants.RECEIVED)
                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    getString(R.string.orderReceived)
                                )
                            else
                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    getString(R.string.orderInProgress)
                                )
//                            CommonMethods.showToastMessage(
//                                requireContext(),
//                                response.body()!!.message
//                            )
                            orderStatus = status
                            setOrderDetails()


                        } else {
                            CommonMethods.dismissProgressDialog()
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

fun filtersAppliedCheck(){
                if(selectedCategoriesForFilter.isNotEmpty() &&selectedSuppliersForFilter.isNotEmpty())
                getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), selectedCategoriesForFilter, selectedSuppliersForFilter, sort, filter)
                else  if(selectedCategoriesForFilter.isEmpty() && selectedSuppliersForFilter.isEmpty() )
                    getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), null, null, sort, filter)
                else if(selectedSuppliersForFilter.isNotEmpty())
                    getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), null, selectedSuppliersForFilter, sort, filter)
                else
                    getOrderDetails(requireArguments().getInt(Constants.ORDER_ID), selectedCategoriesForFilter, null, sort, filter)
}
    override fun onDestroy() {
        super.onDestroy()
        Log.d("here", "onDestory")
        CommonMethods.dismissProgressDialog()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
//        LocalBroadcastManager.getInstance(requireContext())
//            .unregisterReceiver(broadCastReceiverOrderDeatil)
    }

    private fun setWidth(view: View, fieldWidth: Int) {
        val layoutParams = view.layoutParams
        layoutParams.width =
            CommonMethods.dpToPx(fieldWidth, requireContext())
        view.layoutParams = layoutParams
    }
}