package com.stockware.fragments

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.text.method.DigitsKeyListener
import android.util.Log
import android.view.*
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.reflect.TypeToken
import com.stockware.R
import com.stockware.adapter.CategoryNameAdapter
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.common_toolbar.*
import kotlinx.android.synthetic.main.fragment_new_create_order.*
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.math.BigDecimal
import java.text.DecimalFormat
import java.util.regex.Pattern


class CreateOrderScrollFragment : Fragment(), View.OnClickListener {

    lateinit var categoryAdapter: CategoryNameAdapter
    var headerCellsWidthTable: IntArray? = null
    private val headerList = ArrayList<Field>()
    private var templateId: Int? = null
    private val suppliers = mutableListOf<Supplier>()
    private val suppliersCompanyName = ArrayList<String>()
    var rowNumberSupplier: Int? = null
    var rowNumberForSet: Int? = null


    /*
    type 0 create order
    type 1 edit order
    type 2 duplicate order
     */
    private var type = 0
    private var duplicateType = 1
    private var orderId = 0
    private lateinit var products: JsonArray

    //column numbers
    private var numOfQTYOrder = 0
    private var numOfPurchase = 0
    private var numOfReceive = 0
    private var numOfQtyInStock = 0
    private var numOfSellPrice = 0
    private var numOfSellPriceIncGst = 0
    private var numOfSupplier = 0
    var btnDone1: Button? = null

    /*
    /categories got is the categories that i got
     */
    private val categoriesGot = mutableListOf<NewProductsResponse>()
    private val allProducts = mutableListOf<ProductInventory>()
    private val allRowsData = mutableListOf<HashMap<String, String>>()

    //TODO
    var rowsCreated = 0
    var tempDisplayingRowNumber = -1


    private val deletedRow = mutableListOf<HashMap<String, String>>()

    //products displaying in table
    private val productsDisplaying = mutableListOf<ProductInventory>()
    private val categoriesChecked = mutableSetOf<Int>()

    //ids of category got from products of editOrder
    private val editCategoryId = mutableListOf<Int>()

    private val editedValues = mutableListOf<Boolean>()

    val arrayList = ArrayList<PojoCategoryListItem>()
    protected val hashMapColors = HashMap<String, String>()
    protected val hashMapReverseColors = java.util.HashMap<String, String>()
    private var isScrolling = false
    private var xValue = -1
    private var isEditedCountAdded = false
    var searchSupplierList = mutableListOf<Supplier>()
    var isPopUpShown = false
    var listPopUpSupplier: ListPopupWindow? = null
    var orderCreateDate: String? = null
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_new_create_order, container, false)
    }

    private fun setToolbar(title: String, endText: String, backIcon: Boolean) {
        //setting toolbar title
        if (backIcon) {
            toolbar.setNavigationIcon(R.drawable.back_toolbar)
            toolbar.setNavigationOnClickListener {

                var count = fragmentManager!!.backStackEntryCount
                Log.d("count", count.toString())
                if (categoriesChecked.size > 0)
                    AlertDialog.Builder(requireContext())
                        .setMessage(getString(R.string.exitOrderMsg))
                        .setCancelable(true)
                        .setPositiveButton(getString(R.string.yes)) { _, _ ->
                            if (listPopUpSupplier != null)
                                listPopUpSupplier!!.dismiss()
                            if (count > 0)
                                fragmentManager!!.popBackStackImmediate()
                            else
                                activity!!.finish()
                        }
                        .setNegativeButton(getString(R.string.no)) { _, _ ->
                        }
                        .create().show()
                else {
                    if (listPopUpSupplier != null)
                        listPopUpSupplier!!.dismiss()
                    if (count > 0)
                        fragmentManager!!.popBackStackImmediate()
                    else
                        activity!!.finish()
                }
            }
        }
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
        toolbar.title = title
        tvEnd.text = endText

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        hashMapColors.put("Pink", "#ffadad")
        hashMapColors.put("Orange", "#ffd6a5")
        hashMapColors.put("Yellow", "#fdffb6")
        hashMapColors.put("Green", "#caffbf")
        hashMapColors.put("Blue", "#a0c4ff")
        hashMapColors.put("Purple", "#ffc6ff")
        hashMapColors.put("Grey", "#D9D9D9")
        hashMapColors.put("White", "#ffffff")
        hashMapReverseColors.put("#ffadad", "Pink")
        hashMapReverseColors.put("#ffd6a5", "Orange")
        hashMapReverseColors.put("#fdffb6", "Yellow")
        hashMapReverseColors.put("#caffbf", "Green")
        hashMapReverseColors.put("#a0c4ff", "Blue")
        hashMapReverseColors.put("#ffc6ff", "Purple")
        hashMapReverseColors.put("#D9D9D9", "Grey")
        hashMapReverseColors.put("#ffffff", "White")
        super.onActivityCreated(savedInstanceState)
        btnDone1 = btnDone
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiverSupplierId,
                IntentFilter(Constants.INTENT_FILTER_SELECTED_SUPPLIER_ID)
            )

        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_SELECTED_CATEGORY)
            )
        setBtnVisibility()
        if (arguments != null) {
            if (requireArguments().containsKey(Constants.TYPE)) {
                type = requireArguments().getInt(Constants.TYPE)
                orderId = requireArguments().getInt(Constants.ORDER_ID)
                if (requireArguments().containsKey(Constants.ORDER_CREATE_DATE))
                    orderCreateDate = requireArguments().getString(Constants.ORDER_CREATE_DATE)
                //to be used later
//                if (requireArguments().getInt("available") != null) {
//                    if (requireArguments().getInt("available") == 1)
//                        radioBtnAvailableTrue.isChecked = true
//                    else
//                        radioBtnAvailableFalse.isChecked = true
//                }
//                if (requireArguments().getInt("required") != null) {
//                    if (requireArguments().getInt("required") == 1)
//                        radioBtnRequired.isChecked = true
//                    else if (requireArguments().getInt("required") == 0)
//                        radioBtnNotRequired.isChecked = true
//                    else
//                        radioBtnNotSelected.isChecked = true
//                }
                headerList.clear()
                headerList.addAll(
                    Gson().fromJson(
                        requireArguments().getString(Constants.FIELDS),
                        object :
                            TypeToken<List<Field>>() {}.type
                    )
                )
                products = Gson().fromJson(
                    requireArguments().getString(Constants.PRODUCTS),
                    JsonArray::class.java
                )

                allRowsData.add(HashMap<String, String>())
                allProducts.add(ProductInventory(-1, "", -1.0, "", "", -1))
                createTableLayout.loadComponents()
                setHeaders()  // Call table for setting header
                createTableLayout.resizeHeaderHeight()
                createTableLayout.tableRowHeaderCellWidth
            } else {
                if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                        .equals(Constants.ENTERPRISE_SUBSCRIPTION) && ApplicationGlobal.profile!!.last_template_used != 0
                )
                    templateId = ApplicationGlobal.profile!!.last_template_used
                else // get template
                    templateId = requireArguments().getInt(Constants.TEMPLATE_ID)
                if (requireArguments().containsKey(Constants.ORDER_CREATE_DATE))
                    orderCreateDate = requireArguments().getString(Constants.ORDER_CREATE_DATE)

            }
        } else {
            if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                    .equals(Constants.ENTERPRISE_SUBSCRIPTION) && ApplicationGlobal.profile!!.last_template_used != 0
            )
                templateId = ApplicationGlobal.profile!!.last_template_used
            else // get template
                templateId = requireArguments().getInt(Constants.TEMPLATE_ID)
            if (requireArguments().containsKey(Constants.ORDER_CREATE_DATE))
                orderCreateDate = requireArguments().getString(Constants.ORDER_CREATE_DATE)
        }

//        if(arguments!=null && requireArguments().containsKey(Constants.ORDER_CREATE_DATE))
//            orderCreateDate=requireArguments().getString(Constants.ORDER_CREATE_DATE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view!!.setWindowInsetsAnimationCallback(object : WindowInsetsAnimation.Callback(
                DISPATCH_MODE_STOP
            ) {
                override fun onProgress(
                    insets: WindowInsets,
                    runningAnimations: MutableList<WindowInsetsAnimation>
                ): WindowInsets {

                    return insets
                }

                override fun onEnd(animation: WindowInsetsAnimation) {
                    super.onEnd(animation)
                    val showingKeyboard = view!!.rootWindowInsets.isVisible(WindowInsets.Type.ime())
                    if (showingKeyboard)
                        btnDone1!!.visibility = View.INVISIBLE
                    else btnDone1!!.visibility = View.VISIBLE
                    // now use the boolean for something
                }
            })
        } else {
            KeyboardVisibilityEvent.setEventListener(
                requireActivity(),
                object : KeyboardVisibilityEventListener {
                    override fun onVisibilityChanged(isOpen: Boolean) {
                        if (isOpen)
                            btnDone1!!.visibility = View.INVISIBLE
                        else btnDone1!!.visibility = View.VISIBLE
                    }
                })
        }
        //Keyboard is active
        if (type == 1) {
            setToolbar(getString(R.string.editOrder), "", true)
            btnDone.setText(R.string.update)
//            editedValues.add(false)
        } else if (type == 2) {
            setToolbar(getString(R.string.duplicateOrder), "", true)
            btnDone.setText(R.string.submit)
        } else {
            setToolbar(getString(R.string.createOrder), "", true)
            btnDone.setText(R.string.done)
        }
        when (type) {
            0 -> {
                if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else
                    RestClient.get().getTemplate(templateId!!)
                        .enqueue(object : Callback<List<Field>> {
                            override fun onFailure(
                                call: Call<List<Field>>,
                                t: Throwable
                            ) {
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
                                if (response.body() != null && response.isSuccessful) {
                                    headerList.addAll(response.body()!!)
                                    allRowsData.add(HashMap<String, String>())
                                    allProducts.add(ProductInventory(-1, "", -1.0, "", "", -1))
                                    createTableLayout.loadComponents()
                                    setHeaders()
                                    createTableLayout.resizeHeaderHeight()
                                    createTableLayout.tableRowHeaderCellWidth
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
            1 -> { //not in use now
                val gson = GsonBuilder().create()
                for (i in 0..products.size() - 1) {
                    val product = products[i]
                    val Model = gson.fromJson(product, ProductInventory::class.java)
                    val hashmap = HashMap<String, String>().apply {
                        for (header in headerList) {
                            val catId = editCategoryId.find {
                                it == product.asJsonObject.get("category_id").toString()
                                    .replace("\"", "").toInt()
                            }
                            if (catId == null)
                                editCategoryId.add(
                                    product.asJsonObject.get("category_id").toString()
                                        .replace("\"", "").toInt()
                                )
                            if (header.field_id.equals("product")) {
                                put(
                                    header.field_id,
                                    product.asJsonObject.get(header.field_id).toString()
                                        .replace("\"", "")
                                )
                                put(
                                    "is_added",
                                    "false"
                                )
                                put(
                                    "product_id",
                                    product.asJsonObject.get("product_id").toString()
                                        .replace("\"", "")
                                )
                                put(
                                    "order_product_id",
                                    product.asJsonObject.get("order_product_id").toString()
                                        .replace("\"", "")
                                )
                                Model.name = product.asJsonObject.get(header.field_id).toString()
                                    .replace("\"", "")
                                Model.id = product.asJsonObject.get("product_id").toString()
                                    .replace("\"", "").toLong()
                            } else if (header.field_id.equals("category")) {
                                put(
                                    header.field_id,
                                    product.asJsonObject.get(header.field_id).toString()
                                        .replace("\"", "")
                                )
                                put(
                                    "category_id",
                                    product.asJsonObject.get("category_id").toString()
                                        .replace("\"", "")
                                )
                            } else if (header.field_id.equals("supplier")) {
                                if (product.asJsonObject.has("supplier_id"))
//                                if(product.asJsonObject.has("supplier_id").toString()
//                                        .replace("\"", ""))
                                    put(
                                        header.field_id,
                                        product.asJsonObject.get("supplier_id").toString()
                                            .replace("\"", "")
                                    )
                            } else
                                put(
                                    header.field_id,
                                    product.asJsonObject.get(header.field_id).toString()
                                        .replace("\"", "")
                                )
                        }

                    }
                    allRowsData.add(hashmap)
                    allProducts.add(Model)
                }
                Log.d("ids", "$editCategoryId")
            }
            2 -> {
                val gson = GsonBuilder().create()
                for (i in 0..products.size() - 1) {
                    val product = products[i]
                    val Model = gson.fromJson(product, ProductInventory::class.java)
                    val hashmap = HashMap<String, String>().apply {
                        for (header in headerList) {
                            val catId = editCategoryId.find {
                                it == product.asJsonObject.get("category_id").toString()
                                    .replace("\"", "").toInt()
                            }
                            if (catId == null)
                                editCategoryId.add(
                                    product.asJsonObject.get("category_id").toString()
                                        .replace("\"", "").toInt()
                                )
                            if (header.field_id.equals("product")) {
                                put(
                                    header.field_id,
                                    product.asJsonObject.get(header.field_id).toString()
                                        .replace("\"", "")
                                )
                                put(
                                    "product_id",
                                    product.asJsonObject.get("product_id").toString()
                                        .replace("\"", "")
                                )
                                put(
                                    "order_product_id",
                                    product.asJsonObject.get("order_product_id").toString()
                                        .replace("\"", "")
                                )
                                Model.name = product.asJsonObject.get(header.field_id).toString()
                                    .replace("\"", "")
                                Model.id = product.asJsonObject.get("product_id").toString()
                                    .replace("\"", "").toLong()
                            } else if (header.field_id.equals("category")) {
                                put(
                                    header.field_id,
                                    product.asJsonObject.get(header.field_id).toString()
                                        .replace("\"", "")
                                )
                                put(
                                    "category_id",
                                    product.asJsonObject.get("category_id").toString()
                                        .replace("\"", "")
                                )
                            } else if (header.field_id.equals("supplier")) {
                                if (product.asJsonObject.has("supplier_id"))
                                    put(
                                        header.field_id,
                                        product.asJsonObject.get("supplier_id").toString()
                                            .replace("\"", "")
                                    )
                            } else if (header.field_id.equals("units"))
                                put(
                                    header.field_id,
                                    product.asJsonObject.get("units").toString()
                                        .replace("\"", "")
                                )
                            else if (header.field_id.equals("qty_in_stock"))
                                put(
                                    header.field_id,
                                    product.asJsonObject.get("qty_in_stock").toString()
                                        .replace("\"", "")
                                )
                            else if (header.field_id.equals("color"))
                                put(
                                    header.field_id,
                                    product.asJsonObject.get("color").toString()
                                        .replace("\"", "")
                                )
                            else if (duplicateType == requireArguments().getInt(
                                    Constants.DUPLICATE_TYPE
                                ) && header.field_id.equals("qty_required")
                            )
                                put(
                                    header.field_id,
                                    product.asJsonObject.get("qty_required").toString()
                                        .replace("\"", "")
                                )
                            else put(
                                header.field_id,
                                ""
                            )
                        }

                    }
                    allRowsData.add(hashmap)
                    allProducts.add(Model)
                }

                Log.d("ids", "$editCategoryId")
            }
        }
        // get suppliers
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else
            RestClient.get().getSuppliers()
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
                            suppliers.clear()
                            suppliers.addAll(response.body()!!)
                            suppliersCompanyName.clear()
                            for (supplier in suppliers)
//                                suppliersName.add(supplier.name)
                                suppliersCompanyName.add(supplier.company_name)
                        }
                    }
                })

        //comparing size of categories array
        Handler(Looper.getMainLooper()).postDelayed({
            if (type != 0) {

                if (categoriesChecked.size < editCategoryId.size) {
                    getCategoryProducts(editCategoryId[categoriesChecked.size])
                }
            }
        }, 1000)

        radioGroupRequired.setOnCheckedChangeListener { radioGroup, i ->

            CommonMethods.showProgressDialog(requireContext())
            Handler(Looper.getMainLooper()).postDelayed({
//                rowsCreated = 0
//                tempDisplayingRowNumber = -1
                displayProducts()
                setBtnVisibility()
            }, 100)

        }

        btnDone.setOnClickListener(this)
//        btnLoadMore.setOnClickListener(this)
        getCategoryListing()

        activity?.onBackPressedDispatcher?.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    var count = fragmentManager!!.backStackEntryCount
                    Log.d("count", count.toString())
                    if (listPopUpSupplier != null)
                        listPopUpSupplier!!.dismiss()
                    if (categoriesChecked.size > 0) {

                        AlertDialog.Builder(requireContext())
                            .setMessage(getString(R.string.exitOrderMsg))
                            .setCancelable(true)
                            .setPositiveButton(getString(R.string.yes)) { _, _ ->

                                if (count > 0)
                                    fragmentManager!!.popBackStackImmediate()
                                else
                                    activity!!.finish()

                            }
                            .setNegativeButton(getString(R.string.no)) { _, _ ->
                            }
                            .create().show()
                    } else {

                        if (count > 0)
                            fragmentManager!!.popBackStackImmediate()
                        else
                            activity!!.finish()
                    }
                }
            })
    }

    fun setBtnVisibility() {
        if (categoriesChecked.size == 0) {
            btnDone.alpha = 0.4F
            btnDone.isEnabled = false
            btnDone.isClickable = false
        } else if (createTableLayout.tableC!!.childCount > 0) {
            btnDone.alpha = 1.0F
            btnDone.isEnabled = true
            btnDone.isClickable = true
        } else {
            btnDone.alpha = 0.4F
            btnDone.isEnabled = false
            btnDone.isClickable = false
        }

    }

    private fun setHeaders() {
        val tableRow = TableRow(context)
        val tableRowIst = TableRow(context)
        headerCellsWidthTable = IntArray(headerList.size + 1)
        Log.d("headerCell", "$headerCellsWidthTable")
        createTableLayout.headerCellsWidth =
            IntArray(headerList.size + 1)  // +1 bcoz we are adding an extra header
        for (i in 0..headerList.size) {
            val textViewHeader = layoutInflater.inflate(
                R.layout.header_textview,
                tableRow, false
            ) as TextView
            if (i == headerList.size) {
                val layoutParams = textViewHeader.layoutParams
                layoutParams.width =
                    CommonMethods.dpToPx(120, requireContext())
                textViewHeader.layoutParams = layoutParams
                textViewHeader.text = getString(R.string.action)
                tableRow.addView(textViewHeader)
//                createTableLayout.tableB!!.addView(textViewHeader)
            } else if (i == 0)
            //do nothing for header
            else {
                val layoutParams = textViewHeader.layoutParams
                layoutParams.width =
                    CommonMethods.dpToPx(headerList[i].field_width, requireContext())
                textViewHeader.layoutParams = layoutParams
                textViewHeader.text = headerList[i].field_name_to_display
                if (i == 1)
                    tableRowIst.addView(textViewHeader)
                else
                    tableRow.addView(textViewHeader)
            }

            if (i == headerList.size)
                break
            else if (numOfQTYOrder == 0 && headerList[i].field_id.equals("qty_required"))
                numOfQTYOrder = i - 2   //-1 bcz first col is in diff table
            else if (numOfQtyInStock == 0 && headerList[i].field_id.equals("qty_in_stock"))
                numOfQtyInStock = i - 2
            else if (numOfPurchase == 0 && headerList[i].field_id.equals("qty_purchase"))
                numOfPurchase = i - 2
            else if (numOfReceive == 0 && headerList[i].field_id.equals("qty_received"))
                numOfReceive = i - 2
            else if (numOfSellPrice == 0 && headerList[i].field_id.equals("sell_price") && headerList[i].field_type == Constants.PRICE)
                numOfSellPrice = i - 2
            else if (numOfSellPriceIncGst == 0 && headerList[i].field_id.equals("sell_price_inc_gst") && headerList[i].field_type == Constants.PRICE)
                numOfSellPriceIncGst = i - 2
            else if (numOfSupplier == 0 && headerList[i].field_id.equals("supplier"))
                numOfSupplier = i - 2
        }
        createTableLayout.tableA!!.addView(tableRowIst)
        createTableLayout.tableB!!.addView(tableRow)
    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        @RequiresApi(Build.VERSION_CODES.N)
        override fun onReceive(contxt: Context?, intent: Intent?) {
            Log.d("eventRec", "yes")
            CommonMethods.showProgressDialog(requireContext())
            Handler(Looper.getMainLooper()).postDelayed({
                val categoryId = intent!!.getIntExtra(Constants.CATEGORY_ID, 0)
                val isChecked = intent.getBooleanExtra("isChecked", false)
                if (isChecked) {
                    categoriesChecked.add(categoryId)
                    if (!categoriesGot.any { it.category_id == categoryId.toString() })
                        getCategoryProducts(categoryId)
                    else {
                        displayProducts()
                    }
                } else {
                    categoriesChecked.remove(categoryId)
                    displayProducts()
                }
                setBtnVisibility()
            }, 50)
        }
    }

    //BroadCast Receiver
    val broadCastReceiverSupplierId = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            val supplierid = intent?.getIntExtra(Constants.SUPPLIER_ID, -1)
            var supplierId: String? = null
            if (supplierid == (-1))
                supplierId = ""
            else
                supplierId = supplierid.toString()
            Log.d("supplierId", supplierid.toString())
            if (rowNumberSupplier != null) {
                val tableRow =
                    createTableLayout.tableD!!.getChildAt(rowNumberSupplier!!) as TableRow
                val tvSupplier = tableRow.getChildAt(numOfSupplier) as TextView
                tvSupplier.setText(intent?.getStringExtra(Constants.SUPPLIER_COMPANY))
                if (supplierid == (-1))
                    tvSupplier.setHint(getString(R.string.select))
                if (type == 1 && allRowsData[rowNumberForSet!!].get("order_product_id") != null)
                    try {
                        if (rowNumberForSet!! <= products.size()) {
                            editedValues[rowNumberForSet!!] = true
                        }
                    } catch (e: UninitializedPropertyAccessException) {

                    }
                allRowsData[rowNumberForSet!!].set("supplier", supplierId)
            }
        }
    }

    private fun displayProducts() {
//        if (rowsCreated == 0) {
            createTableLayout.tableC!!.removeViews(0, createTableLayout.tableC!!.childCount)
            createTableLayout.tableD!!.removeViews(0, createTableLayout.tableD!!.childCount)
         var   tempDisplayingRowNumber = -1
//        }
//        var rows = rowsCreated
//        var ADD = false
//        //changed to -1  from 0
//        if (allRowsData.size - 1 > rowsCreated + 50) {
//            if (allRowsData.size - rowsCreated <= 50) {
//                rowsCreated = allRowsData.size
//                btnLoadMore.visibility = View.GONE
//            } else {
//                rowsCreated += 50
//                btnLoadMore.visibility = View.VISIBLE
//                ADD = true
//            }
//        } else if (allRowsData.size - 1 == rowsCreated) {
//            ADD = false
//            btnLoadMore.visibility = View.GONE
//        } else {
//            ADD = true
//            rowsCreated = allRowsData.size - 1
//            btnLoadMore.visibility = View.GONE
//        }
//        var i: Int
//        if (rowsCreated == allRowsData.size)
//            i = rows
//        else
//            i = rowsCreated - 49
        for (rowNumber in 1..allRowsData.size - 1) {
//        if (ADD)
//            for (rowNumber in i..rowsCreated) {
                val rowData = allRowsData[rowNumber]
                val product = allProducts[rowNumber]

                var rowToAdd = true
                if (!categoriesChecked.contains(rowData.get("category_id")!!.toInt()))
                    rowToAdd = false
                else if (radioBtnRequired.isChecked && (rowData.get("qty_required").toString()
                        .isEmpty() || rowData.get("qty_required").toString().toDouble() <= 0.0)
                ) {
                    rowToAdd = false
                } else if (radioBtnNotRequired.isChecked && ((!rowData.get("qty_required")
                        .toString()
                        .isEmpty() && !rowData.get("qty_required").toString().toDouble().toString()
                        .equals("0.0")))
                ) {
                    rowToAdd = false
                }
//            else if (radioBtnAvailableTrue.isChecked && product.available == 0)
//                rowToAdd = false
                if (rowToAdd) {
                    tempDisplayingRowNumber = tempDisplayingRowNumber + 1
                    addRow(rowNumber, rowData, product, tempDisplayingRowNumber)
                }
                if (rowNumber == (allRowsData.size - 1))
                    Handler(Looper.getMainLooper()).postDelayed({
                        CommonMethods.dismissProgressDialog()
                    }, 1000)
            }
//        Handler().postDelayed({
//            CommonMethods.dismissProgressDialog()
//        }, 1000)

    }


    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("ClickableViewAccessibility")
    private fun addRow(
        rowNumber: Int,
        rowData: java.util.HashMap<String, String>,
        product: ProductInventory,
        displayingRowNumber: Int
    ) {
        val tableRow = TableRow(context)
        val tableRowIstCol = TableRow(context)
        for (i in 0..headerList.size) {
            if (i == headerList.size) {
                val textView = layoutInflater.inflate(
                    R.layout.item_textview,
                    tableRow, false
                ) as TextView
                textView.setText(getString(R.string.duplicate))
                textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorAccent))
                textView.setOnClickListener {
                    val hashMap = HashMap<String, String>()

                    hashMap.putAll(rowData)
                    if (type == 1 && hashMap.containsKey("is_added")) {
                        hashMap.set("is_added", "true")
                        editedValues.add(rowNumber + 1, false)
                    }
//                    if(type!=0 && hashMap.containsKey("order_product_id"))

                    allRowsData.add(rowNumber + 1, hashMap)
                    allProducts.add(rowNumber + 1, product)

                    Log.i("test1", "allRowsData ${allRowsData}")
                    Log.i("test1", "allProducts ${allProducts}")
                    displayProducts()
                }
                tableRow.addView(textView)
            } else if (i == 0)
            //do nothing
            else if (i == 1) {
                val textViewProduct = layoutInflater.inflate(
                    R.layout.item_product_textview,
                    tableRow, false
                ) as TextView
//                val editText =
//                    layoutInflater.inflate(
//                        R.layout.item_edittext,
//                        tableRow,
//                        false
//                    ) as EditText
                val layoutParams = textViewProduct.layoutParams
                layoutParams.width =
                    CommonMethods.dpToPx(headerList[i].field_width, requireContext())
                textViewProduct.layoutParams = layoutParams
                textViewProduct.text = rowData.get(headerList[i].field_id)!!
//                val editText =
//                    layoutInflater.inflate(
//                        R.layout.item_edittext,
//                        tableRow,
//                        false
//                    ) as EditText
//                setWidth(editText, headerList[i].field_width)
//                editText.isFocusable = false
//
//                editText.setText(rowData.get(headerList[i].field_id)!!)
                if (rowData.containsKey("color")) {
                    if (allRowsData[rowNumber].get("color") != null && !(allRowsData[rowNumber].get(
                            "color"
                        ))!!.isEmpty()
                    ) {
                        tableRowIstCol.setBackgroundColor((allRowsData[rowNumber].get("color"))!!.toColorInt())
                    } else {
                        if (product.color != null && !product.color.isEmpty()) {
                            tableRowIstCol.setBackgroundColor(product.color.toColorInt())
                        }
                    }
                }
                tableRowIstCol.addView(textViewProduct)
                //            tableRowIstCol.addView(ed,params)
            } else {
                val header = headerList[i]
                if (header.field_id.equals("purchased_in_full")) {
                    val rlCheckBox = layoutInflater.inflate(
                        R.layout.item_checkbox,
                        tableRow,
                        false
                    )
                    setWidth(rlCheckBox, headerList[i].field_width)
                    val checkBox = rlCheckBox.findViewById<CheckBox>(R.id.checkbox)
                    if (rowData.get(header.field_id)!!.toLowerCase().equals("true"))
                        checkBox.isChecked = true

                    checkBox.setOnCheckedChangeListener { compoundButton, b ->
                        if (type == 1 && rowData.get("order_product_id") != null)
                            try {
                                if (rowNumber <= products.size()) {
                                    editedValues[rowNumber] = true
                                }
                            } catch (e: UninitializedPropertyAccessException) {

                            }
                        Log.i(
                            "rowNumber",
                            "displayingRowNumber $displayingRowNumber rowNumber $rowNumber"
                        )
                        val tableRow =
                            createTableLayout.tableD!!.getChildAt(displayingRowNumber) as TableRow  //changed table
                        val etOrder = tableRow.getChildAt(numOfQTYOrder) as EditText
                        val etPurchase = tableRow.getChildAt(numOfPurchase) as EditText

                        etPurchase.isClickable = true
                        rowData.set(headerList[i].field_id, b.toString())
                        allRowsData.set(rowNumber, rowData)
                        if (b) {
                            if (!etOrder.text.toString().trim().isEmpty())
                                etPurchase.setText(etOrder.text)
                            etPurchase.isFocusable = false
                        } else {
                            etPurchase.isFocusableInTouchMode = true
                            etPurchase.isFocusable = true
                        }
                    }
                    tableRow.addView(rlCheckBox)
                } else if (header.field_id.equals("received_in_full")) {
                    val rlCheckBox = layoutInflater.inflate(
                        R.layout.item_checkbox,
                        tableRow,
                        false
                    )
                    setWidth(rlCheckBox, headerList[i].field_width)
                    val checkBox = rlCheckBox.findViewById<CheckBox>(R.id.checkbox)
                    if (rowData.get(header.field_id)!!.toLowerCase().equals("true"))
                        checkBox.isChecked = true
                    checkBox.setOnCheckedChangeListener { compoundButton, b ->

                        if (type == 1 && rowData.get("order_product_id") != null)
                            try {
                                if (rowNumber <= products.size()) {
                                    editedValues[rowNumber] = true
                                }
                            } catch (e: UninitializedPropertyAccessException) {

                            }

                        val tableRow =
                            createTableLayout.tableD!!.getChildAt(displayingRowNumber) as TableRow
                        val etPurchase = tableRow.getChildAt(numOfPurchase) as EditText
                        val etReceive = tableRow.getChildAt(numOfReceive) as EditText
                        etReceive.isClickable = true
                        rowData.set(headerList[i].field_id, b.toString())
                        allRowsData.set(rowNumber, rowData)
                        if (b) {
                            if (!etPurchase.text.toString().trim().isEmpty())
                                etReceive.setText(etPurchase.text)
                            etReceive.isFocusable = false
                        } else {
                            etReceive.isFocusable = true
                            etReceive.isFocusableInTouchMode = true
                        }
                    }
                    tableRow.addView(rlCheckBox)
                }
//                else if (header.field_id.equals("notes")) {
//                    val editText =
//                        layoutInflater.inflate(
//                            R.layout.item_edittext2,
//                            tableRow,
//                            false
//                        ) as EditText
//                    editText.filters =
//                        arrayOf<InputFilter>(InputFilter.LengthFilter(50))
//                    if (rowData.get("notes")
//                            .equals("null") || rowData.get("notes") == null
//                    )
//                        editText.setText("")
//                    else editText.setText(rowData.get("notes")!!)
//
//                    tableRow.addView(editText)
//                }
                else if (header.field_type == Constants.BOOLEAN) {
                    val rlCheckBox = layoutInflater.inflate(
                        R.layout.item_checkbox,
                        tableRow,
                        false
                    )
                    setWidth(rlCheckBox, headerList[i].field_width)
                    val checkBox = rlCheckBox.findViewById<CheckBox>(R.id.checkbox)
                    if (rowData.get(header.field_id)!!.toLowerCase().equals("true"))
                        checkBox.isChecked = true
                    checkBox.setOnCheckedChangeListener { compoundButton, b ->

                        if (type == 1 && rowData.get("order_product_id") != null)
                            try {
                                if (rowNumber <= products.size()) {
                                    editedValues[rowNumber] = true
                                }
                            } catch (e: UninitializedPropertyAccessException) {

                            }
                        Log.i("test2", "allRowsData ${allRowsData}")
                        Log.i("test2", "allProducts ${allProducts}")
                        rowData.set(headerList[i].field_id, b.toString())
                        allRowsData.set(rowNumber, rowData)
                        Log.i("test3", "allRowsData ${allRowsData}")
                        Log.i("test3", "allProducts ${allProducts}")
                    }
                    tableRow.addView(rlCheckBox)
                } else if (header.field_id.equals("qty_in_stock") || headerList[i].field_id.equals(
                        "units"
                    )
                ) {
                    val editText =
                        layoutInflater.inflate(
                            R.layout.item_edittext,
                            tableRow,
                            false
                        ) as EditText
                    setWidth(editText, headerList[i].field_width)
                    editText.isFocusable = false
                    if (header.field_type == Constants.NUMBER && rowData.get(header.field_id)!!
                            .isNotEmpty()
                    ) {
                        if (rowData.get(header.field_id)!!.toDouble().equals(0.0))
                            editText.setText("0")
                        else editText.setText(
                            BigDecimal(rowData.get(header.field_id)!!).stripTrailingZeros()
                                .toPlainString()
                        )
                    } else editText.setText(rowData.get(header.field_id)!!)
                    if (i == 1)
                        tableRowIstCol.addView(editText)
                    else
                        tableRow.addView(editText)
                } else if (header.field_id.equals("supplier")) {
                    /*      val textViewSupplier = layoutInflater.inflate(
                              R.layout.item_supplier_textview,
                              tableRow, false
                          ) as TextView
                          val layoutParams = textViewSupplier.layoutParams
                          layoutParams.width =
                              CommonMethods.dpToPx(headerList[i].field_width, requireContext())
                          textViewSupplier.layoutParams = layoutParams
                          textViewSupplier.text = rowData.get(headerList[i].field_id)!!
                          editText.isEnabled=false
                          editText.isFocusable = false
                          editText.isClickable = true
                          textViewSupplier.setOnClickListener {
                              rowNumberSupplier = displayingRowNumber
                              rowNumberForSet = rowNumber
                              val bundle = Bundle()
                              bundle.putString("Suppliers", Gson().toJson(suppliers))
                              bundle.putString("IsSupplierAdded", textViewSupplier.text.toString().trim())
                              CommonMethods.addFragment(
                                  fragmentManager!!,
                                  SelectSupplierFragment().apply { arguments = bundle })
                          } */

                    val editText =
                        layoutInflater.inflate(
                            R.layout.item_edittext,
                            tableRow,
                            false
                        ) as EditText
                    setWidth(editText, headerList[i].field_width)
                    editText.addTextChangedListener(object : TextWatcher {
                        override fun afterTextChanged(s: Editable?) {

                            if (s.toString().trim().length > 0 && !isPopUpShown) {
                                allRowsData[rowNumber].set(
                                    "supplier",
                                    ""
                                )
                                searchSupplierByKeyword(s.toString(), editText, rowNumber)
                            } else {
                                isPopUpShown = false
                                if (listPopUpSupplier != null)
                                    listPopUpSupplier!!.dismiss()
//                                    isPopUpShown = false
                                allRowsData[rowNumber].set(
                                    "supplier",
                                    ""
                                )
                            }
                        }

                        override fun beforeTextChanged(
                            s: CharSequence?,
                            start: Int,
                            count: Int,
                            after: Int
                        ) {

                        }

                        override fun onTextChanged(
                            s: CharSequence?,
                            start: Int,
                            before: Int,
                            count: Int
                        ) {

                        }

                    })
                    if (type != 0 && rowData.get(header.field_id) != null && !rowData.get(
                            header.field_id
                        )!!
                            .isEmpty() && rowData.get("order_product_id") != null
                    ) {
                        val supplier: Supplier? = suppliers.find {
                            it.id == rowData.get(header.field_id)!!.toInt()
                        }
                        if (supplier != null) {
//                            textViewSupplier.setText(supplier.company_name)
                            editText.setText(supplier.company_name)
                        }
                    } else
                        editText.setHint(getString(R.string.enter))
//                        textViewSupplier.setHint(getString(R.string.select))
                    tableRow.addView(editText)
                } else {
                    val editText = layoutInflater.inflate(
                        R.layout.item_edittext,
                        tableRow, false
                    ) as EditText
                    setWidth(editText, headerList[i].field_width)

                    if (rowData.get(header.field_id)
                            .equals("null") || rowData.get(header.field_id) == null
                    )
                        editText.setText("")
                    else {
                        if (header.field_id != "product" && header.field_type == Constants.NUMBER && rowData.get(
                                header.field_id
                            )!!
                                .isNotEmpty()
                        ) {
                            editText.setText(
                                BigDecimal(rowData.get(header.field_id)!!).stripTrailingZeros()
                                    .toPlainString()
                            )
                        } else
                            editText.setText(rowData.get(header.field_id)!!)

                    }
                    if (header.field_id.equals("color")) {
//                    if (header.field_id.equals("supplier") || header.field_id.equals("color")) {
                        var listPopupWindow: ListPopupWindow? = null
                        var typeSet: String? = null
//                        if (header.field_id.equals("supplier")) {
//                            typeSet = "supplier"
//                            if (type != 0 && rowData.get(header.field_id) != null && !rowData.get(
//                                    header.field_id
//                                )!!
//                                    .isEmpty() && rowData.get("order_product_id") != null
//                            ) {
//                                val supplierName: Supplier? = suppliers.find {
//                                    it.id == rowData.get(header.field_id)!!.toInt()
//                                }
//                                if (supplierName != null) {
//                                    editText.setText(supplierName.name)
//                                }
//                            }
//                        } else {
                        typeSet = "color"
                        if (allRowsData[rowNumber].get("color") != null && !(allRowsData[rowNumber].get(
                                "color"
                            ))!!.isEmpty()
                        ) {
                            editText.setText(hashMapReverseColors.get(allRowsData[rowNumber].get("color")!!))
                            tableRow.setBackgroundColor((allRowsData[rowNumber].get("color"))!!.toColorInt())
                            allRowsData[rowNumber].set(
                                "color",
                                allRowsData[rowNumber].get("color")!!
                            )
                        } else {
                            if (product.color != null && !product.color.isEmpty()) {
                                editText.setText(hashMapReverseColors.get(product.color))
                                tableRow.setBackgroundColor(product.color.toColorInt())
                                allRowsData[rowNumber].set(
                                    "color",
                                    product.color
                                )
                            }
                        }
//                        }
                        editText.isFocusable = false
                        editText.isClickable = true
                        editText.setCompoundDrawablesWithIntrinsicBounds(
                            0,
                            0,
                            R.drawable.drop_down_add_field,
                            0
                        )
                        editText.setPadding(12, 0, 12, 0)
                        editText.setHint(getString(R.string.select))
                        when (typeSet) {
//                            "supplier" ->
////                                CommonMethods.replaceFragmentWithBackStack(fragmentManager!!,SelectSupplierFragment())
//                                listPopupWindow = setListPopupWindowForView(
//                                    editText,
//                                    suppliersCompanyName,
//                                    rowNumber, displayingRowNumber,
//                                    typeSet,
//                                    ArrayList<Product>()
//                                )
                            "color" ->
                                listPopupWindow = setListPopupWindowForView(
                                    editText,
                                    resources.getStringArray(R.array.colors).asList(),
                                    rowNumber,
                                    displayingRowNumber,
                                    typeSet,
                                    ArrayList<Product>()
                                )
                        }
                        editText.setOnClickListener {
                            if (listPopupWindow != null) {
//                                if (typeSet.equals("supplier") && suppliersCompanyName.size == 0)
//                                    CommonMethods.showToastMessage(
//                                        requireContext(),
//                                        getString(R.string.youHaveNoSupplier)
//                                    )
//                                else
                                listPopupWindow.show()
                            }

                        }
                    } else if (header.field_id.equals("notes")) {
                        editText.filters =
                            arrayOf<InputFilter>(InputFilter.LengthFilter(50))

                        if (rowData.get(header.field_id)
                                .equals("null") || rowData.get(header.field_id) == null
                        )
                            editText.setText("")
                        else editText.setText(rowData.get(header.field_id)!!)

                    } else if (header.field_id.equals("cost_price") || header.field_id.equals("sell_price") || header.field_type == Constants.PRICE
                    ) {
                        editText.setPadding(
                            CommonMethods.dpToPx(8, requireContext()),
                            0,
                            CommonMethods.dpToPx(2, requireContext()),
                            0
                        )
                        editText.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.doller_icon,
                            0,
                            0,
                            0
                        )
                        editText.inputType = InputType.TYPE_CLASS_NUMBER
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            editText.keyListener = DigitsKeyListener.getInstance(null,false, true)
                        }
                        else
                            editText.keyListener = DigitsKeyListener.getInstance(false, true)
                        editText.filters = arrayOf<InputFilter>(
                            InputFilter.LengthFilter(7),
                            InventoryFragment.DecimalDigitsInputFilter(2)
                        )

                        editText.hint = getString(R.string.enter) //hint
                    } else if (header.field_id.equals("sell_price_inc_gst")) {
                        editText.setPadding(
                            CommonMethods.dpToPx(8, requireContext()),
                            0,
                            CommonMethods.dpToPx(2, requireContext()),
                            0
                        )
                        editText.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.doller_icon,
                            0,
                            0,
                            0
                        )
                        editText.inputType = InputType.TYPE_CLASS_NUMBER
                        editText.keyListener =
                            DigitsKeyListener.getInstance("0123456789")
                        editText.isFocusable = false
                        editText.hint = getString(R.string.enter) //hint
                    } else if (header.field_id.equals("margin")) {
                        editText.setPadding(
                            CommonMethods.dpToPx(8, requireContext()),
                            0,
                            CommonMethods.dpToPx(2, requireContext()),
                            0
                        )
                        editText.setCompoundDrawablesWithIntrinsicBounds(
                            0,
                            0,
                            R.drawable.percentage_icon,
                            0
                        )
                        editText.inputType = InputType.TYPE_CLASS_NUMBER
//                        editText.keyListener = DigitsKeyListener.getInstance(false, true)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            editText.keyListener = DigitsKeyListener.getInstance(null,false, true)
                        }
                        else
                            editText.keyListener = DigitsKeyListener.getInstance(false, true)

                        editText.filters = arrayOf<InputFilter>(
                            InputFilter.LengthFilter(6)

                        )

                        editText.hint = getString(R.string.enter) //hint

                    } else if (headerList[i].field_type == Constants.NUMBER)  //on type is number opening number keyboard
                    {
                        editText.inputType = InputType.TYPE_CLASS_NUMBER

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            editText.keyListener = DigitsKeyListener.getInstance(null,true, true)
                        }
                        else
                            editText.keyListener = DigitsKeyListener.getInstance(true, true)

                        editText.filters = arrayOf<InputFilter>(
                            InputFilter.LengthFilter(6)

                        )


//
                        editText.hint = getString(R.string.enter)  //hint
                    }
                    if (header.field_id.equals("notes")) {
                        editText.addTextChangedListener(object : TextWatcher {
                            override fun afterTextChanged(s: Editable?) {
                                if (type == 1 && rowData.get("order_product_id") != null)
                                    editedValues.set(rowNumber, true)
                                rowData.set(
                                    headerList[i].field_id,
                                    editText.text.toString().trim()
                                )
                            }

                            override fun beforeTextChanged(
                                s: CharSequence?,
                                start: Int,
                                count: Int,
                                after: Int
                            ) {

                            }

                            override fun onTextChanged(
                                s: CharSequence?,
                                start: Int,
                                before: Int,
                                count: Int
                            ) {

                            }

                        })

                    } else if (!header.field_id.equals("color"))
                        editText.addTextChangedListener(object : TextWatcher {
                            override fun afterTextChanged(s: Editable?) {
                                val p: Pattern = Pattern.compile(
                                    "[^0-9 ]",
                                    Pattern.CASE_INSENSITIVE
                                )
                                if (type == 1 && rowData.get("order_product_id") != null)
                                    editedValues.set(rowNumber, true)

                                rowData.set(
                                    headerList[i].field_id,
                                    editText.text.toString().trim()
                                )

                                if (header.field_type == Constants.PRICE && editText.text.toString()
                                        .trim().isNotEmpty()
                                ) {
                                    editText.onFocusChangeListener =
                                        View.OnFocusChangeListener { v, hasFocus ->
                                            var s = editText.text.toString().trim()
                                            if (hasFocus) {
                                            } else {
                                                if (s.isNotEmpty())
                                                    editText.filters = arrayOf<InputFilter>()
                                                editText.setText(
                                                    String.format(
                                                        "%.2f",
                                                        editText.text.toString().trim().toDouble()
                                                    )
                                                )
                                                editText.filters = arrayOf<InputFilter>(
                                                    InputFilter.LengthFilter(7),
                                                    InventoryFragment.DecimalDigitsInputFilter(2)
                                                )

                                            }
                                        }
                                }
                                if (header.field_type == Constants.NUMBER) {
                                    if (rowData.get(header.field_id)
                                            .toString()
                                            .isNotEmpty()
                                    ) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            editText.keyListener = DigitsKeyListener.getInstance(null,false, true)
                                        }
                                        else
                                            editText.keyListener = DigitsKeyListener.getInstance(false, true)

//                                        val m: Matcher =
//                                            p.matcher(rowData.get(header.field_id).toString())
//                                        val b: Boolean = m.find()
//
//                                        if (b) {
//                                            editText.keyListener =
//                                                DigitsKeyListener.getInstance("0123456789")
//                                        } else
//                                            editText.keyListener =
//                                                DigitsKeyListener.getInstance("0123456789.")

//
                                    }

                                }

                                if (header.field_id.equals("margin") || header.field_id.equals("cost_price")) {
                                    if (rowData.get("margin") != null) {
                                        if (rowData.get("cost_price").toString()
                                                .isNotEmpty() && rowData.get("margin")
                                                .toString()
                                                .isNotEmpty()
                                        ) {
                                            var df = DecimalFormat("0.##")
                                            val sellPrice = rowData.get("cost_price")!!
                                                .toFloat() * ((100 + rowData.get("margin")!!
                                                .toFloat()) / 100)
                                            val tableRow =
                                                createTableLayout.tableD!!.getChildAt(
                                                    displayingRowNumber
                                                ) as TableRow
                                            val etSellPrice =
                                                tableRow.getChildAt(numOfSellPrice) as EditText
//                                            Log.d("sellPrice", df.format(sellPrice))
                                            etSellPrice.filters =
                                                arrayOf<InputFilter>()
//                                            etSellPrice.setText(df.format(sellPrice))
                                            etSellPrice.setText(
                                                String.format(
                                                    "%.2f",
                                                    sellPrice.toDouble()
                                                )
                                            )
                                        }
                                    }
                                }
                                if (header.field_id.equals("sell_price")) {
                                    val tableRow =
                                        createTableLayout.tableD!!.getChildAt(displayingRowNumber) as TableRow
                                    val etSellPrice =
                                        tableRow.getChildAt(numOfSellPrice) as EditText
                                    etSellPrice.filters = arrayOf<InputFilter>(
                                        InputFilter.LengthFilter(7),
                                        InventoryFragment.DecimalDigitsInputFilter(2)
                                    )
//                                    etSellPrice.filters =
//                                        arrayOf<InputFilter>(InputFilter.LengthFilter(7))
                                }
                                //for getting sell price with gst
                                if (header.field_id.equals("sell_price")) {
                                    val tableRow =
                                        createTableLayout.tableD!!.getChildAt(displayingRowNumber) as TableRow
                                    val etSellPriceIncGst =
                                        tableRow.getChildAt(numOfSellPriceIncGst) as EditText
                                    if (rowData.get("sell_price").toString().isNotEmpty()) {

                                        val sellPriceIncGst =
                                            rowData.get("sell_price")!!.toFloat() * 1.1
//                                        Log.d("sellPriceGst", "$sellPriceIncGst")
                                        var df = DecimalFormat("0.00")
//                                        Log.d("sellPriceGst", df.format(sellPriceIncGst))
//                                        etSellPriceIncGst.setText(df.format(sellPriceIncGst))
                                        etSellPriceIncGst.setText(
                                            String.format(
                                                "%.2f",
                                                sellPriceIncGst.toDouble()
                                            )
                                        )
                                        etSellPriceIncGst.isFocusable = false
                                    } else {
                                        etSellPriceIncGst.setText("")
                                        etSellPriceIncGst.isFocusable = false
                                    }
                                }


//                                }
                                allRowsData.set(rowNumber, rowData)
                            }

                            override fun beforeTextChanged(
                                s: CharSequence?,
                                start: Int,
                                count: Int,
                                after: Int
                            ) {

                            }

                            override fun onTextChanged(
                                s: CharSequence?,
                                start: Int,
                                before: Int,
                                count: Int
                            ) {

                            }

                        })

                    tableRow.addView(editText)
                }
            }

        }

        createTableLayout.tableC!!.addView(tableRowIstCol)
        createTableLayout.tableD!!.addView(tableRow)
//        createTableLayout.resizeBodyTableRowHeight()
    }

    private fun setWidth(view: View, fieldWidth: Int) {
        val layoutParams = view.layoutParams
        layoutParams.width =
            CommonMethods.dpToPx(fieldWidth, requireContext())
        view.layoutParams = layoutParams
    }

    fun setListPopupWindowForView(
        editText: EditText,
        array: List<String>,
        rowNumber: Int, displayingRowNumber: Int,
        type: String, products: List<Product>
    ): ListPopupWindow {
        val listPopupWindow = ListPopupWindow(requireContext())
        if (type.equals("color"))
            listPopupWindow.setAdapter(object : ArrayAdapter<Any?>(
                requireContext(),
                R.layout.list_popup_item,
                array
            ) {
                override fun getView(
                    position: Int,
                    convertView: View?,
                    parent: ViewGroup
                ): View {
                    val row = super.getView(position, convertView, parent)
                    Log.d("position", position.toString())
                    row.setBackgroundColor(Color.parseColor(hashMapColors.get(array[position])))
                    return row
                }
            })
        else listPopupWindow.setAdapter(
            ArrayAdapter<Any?>(
                requireContext(),
                R.layout.list_popup_item,
                array
            )
        )
        listPopupWindow.anchorView = editText
        listPopupWindow.isModal = true
        listPopupWindow.setOnItemClickListener { adapterView, view, pos, l ->
            try {
                editText.setText(array[pos])
            } catch (e: IndexOutOfBoundsException) {
                Log.i("error", e.message.toString())
            }
            when (type) {

                "color" -> {
                    allRowsData[rowNumber].set(
                        "color",
                        hashMapColors.get(array[pos]).toString()
                    )

                    val tableRow =
                        createTableLayout.tableD!!.getChildAt(displayingRowNumber) as TableRow
                    val tableRowIstCol =
                        createTableLayout.tableC!!.getChildAt(displayingRowNumber) as TableRow
                    tableRow.setBackgroundColor(Color.parseColor(hashMapColors.get(array[pos])))
                    tableRowIstCol.setBackgroundColor(Color.parseColor(hashMapColors.get(array[pos])))
                }

            }
            listPopupWindow.dismiss()
        }
        return listPopupWindow
    }


    fun getCategoryListing() {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().getCategories()
                .enqueue(object : Callback<PojoCategoryList> {
                    override fun onFailure(
                        call: Call<PojoCategoryList>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("failure ", t.message.toString())
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                    }

                    override fun onResponse(
                        call: Call<PojoCategoryList>,
                        response: Response<PojoCategoryList>
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("code", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {
                            arrayList.clear()
                            arrayList.addAll(response.body()!!)
                            if (arrayList.size == 0) {

                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    getString(R.string.plzAddCategory)
                                )

                            } else {
                                categoryNameRecyclerView.layoutManager = LinearLayoutManager(
                                    requireContext(),
                                    LinearLayoutManager.HORIZONTAL,
                                    false
                                )
                                categoryAdapter = CategoryNameAdapter(
                                    context!!,
                                    arrayList,
                                    editCategoryId as ArrayList<Int>
                                )
                                categoryNameRecyclerView.adapter =
                                    categoryAdapter
                                categoryAdapter.isClickable = true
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

    fun getCategoryProducts(categoryId: Int) {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().getProducts(categoryId)
                .enqueue(object : Callback<NewProductsResponse> {
                    override fun onFailure(
                        call: Call<NewProductsResponse>,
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
                        call: Call<NewProductsResponse>,
                        response: Response<NewProductsResponse>
                    ) {
//                        CommonMethods.dismissProgressDialog()
                        if (response.body() != null && response.isSuccessful) {
                            categoriesGot.add(response.body()!!)
                            var addRow = true
                            val products = response.body()!!.products
                            Log.d("allRowData", "$allRowsData")
                            if (type != 0 && !isEditedCountAdded)
                                for (i in 0..allProducts.size - 1)
                                    editedValues.add(false)
                            isEditedCountAdded = true
                            for (product in products) {
                                if (type != 0) {
                                    val productInAllProduct =
                                        allProducts.find { it.id == product.id }
                                    if (productInAllProduct == null)
                                        addRow = true
                                    else {
                                        addRow = false
                                    }

                                }
                                if (addRow) {
                                    val hashmap = HashMap<String, String>().apply {
                                        for (header in headerList)
                                            if (header.field_type == Constants.BOOLEAN)
                                                put(header.field_id, "false")
                                            else if (header.field_id.equals("category")) {
                                                put(
                                                    header.field_id,
                                                    response.body()!!.category_name
                                                )
                                                put("category_id", categoryId.toString())
                                            }
//                                            else if (header.field_id.equals("supplier")) {
//                                                put(
//                                                    header.field_id,
//                                                    ""
//                                                )
//                                            }
                                            else if (header.field_id.equals("product")) {
                                                put(header.field_id, product.name)
                                                put("product_id", product.id.toString())
                                            } else if (header.field_id.equals("qty_in_stock"))
                                                put(
                                                    header.field_id,
                                                    product.qty_in_stock.toString()
                                                )
                                            else if (header.field_id.equals("units"))
                                                put(header.field_id, product.units.toString())
                                            else put(header.field_id, "")
                                    }
                                    allRowsData.add(hashmap)
                                    allProducts.add(product)
                                }
                            }
                            if (type != 0) {
                                categoriesChecked.add(categoryId)
                                if (categoriesChecked.size < editCategoryId.size) {
                                    getCategoryProducts(editCategoryId[categoriesChecked.size])
                                } else
                                    displayProducts()
                            } else
                                displayProducts()
                            setBtnVisibility()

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

    override fun onClick(v: View?) {
//        if (v == btnLoadMore) {
//            displayProducts()
//        } else
            if (v == btnDone) {
            if (listPopUpSupplier != null)
                listPopUpSupplier!!.dismiss()

            if (arrayList.size == 0)
                CommonMethods.showToastMessage(requireContext(), getString(R.string.plzAddCategory))
            else if (categoriesChecked.size == 0)
                CommonMethods.showToastMessage(
                    requireContext(),
                    "Please select category and create order."
                )
            else {
                Log.d("rowSelection", "$allRowsData")
                if (createTableLayout.tableC!!.childCount > 0) {
                    val hashMapProducts = mutableListOf<HashMap<String, String>>()
                    val hashMapEdited = mutableListOf<HashMap<String, String>>()
                    val hashMapDeleted = ArrayList<String>()
                    var productsNumberToStart = 1
                    if (type == 1) {
                        productsNumberToStart = products.size() + 1

                        //add the edited products
                        for (i in 0..editedValues.size - 1) {
                            if (editedValues[i] && allRowsData[i].get("is_added").equals("false")) {
                                val hashMap1 = HashMap<String, String>()
                                val hashMap2 = HashMap<String, String>()
                                val ids = ArrayList<String>()
                                val rowData = allRowsData[i]
                                var add = false
                                var deleteRow = false
                                val product = allProducts[i]
                                var rowToAdd = true
                                if (!categoriesChecked.contains(
                                        rowData.get("category_id")!!.toInt()
                                    )
                                )
                                    rowToAdd = false
                                else if (radioBtnRequired.isChecked && (rowData.get("qty_required")
                                        .toString()
                                        .isEmpty() || rowData.get("qty_required").toString()
                                        .toDouble()
                                        .toString().equals("0.0"))
                                ) {
                                    rowToAdd = false
                                } else if (radioBtnNotRequired.isChecked && (!rowData.get("qty_required")
                                        .toString()
                                        .isEmpty() && !rowData.get("qty_required").toString()
                                        .toDouble().toString().equals("0.0"))
                                ) {
                                    rowToAdd = false
                                }
//                            else if (radioBtnAvailableTrue.isChecked && product.available == 0)
//                                rowToAdd = false

                                if (rowToAdd) {
                                    add = false
                                    if (!rowData.get("qty_required")
                                            .equals("") && !rowData.get("qty_required").toString()
                                            .toDouble().toString().equals("0.0")
                                    )
                                        add = true
                                    if (!rowData.get("qty_purchase")
                                            .equals("") && !rowData.get("qty_purchase").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true
                                    if (!rowData.get("qty_received")
                                            .equals("") && !rowData.get("qty_received").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true


                                    if (add) {
                                        hashMap1.putAll(rowData)
                                        Log.d("rowdata", "$hashMap1")
                                        hashMapEdited.add(hashMap1)
                                    }
                                    deleteRow = false
                                    if (rowData.get("qty_required")
                                            .equals("")
                                    )
                                        deleteRow = true
                                    else if (rowData.get("qty_required").toString()
                                            .toDouble().toString().equals("0.0")
                                    )
                                        deleteRow = true
                                    if (rowData.get("qty_purchase")
                                            .equals("")
                                    )
                                        deleteRow = true
                                    else if (rowData.get("qty_purchase").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        deleteRow = true
                                    if (rowData.get("qty_received")
                                            .equals("")
                                    )
                                        deleteRow = true
                                    else if (rowData.get("qty_received").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        deleteRow = true


                                    if (deleteRow) {
                                        ids.add(rowData.get("order_product_id")!!)
//                                        hashMap2.putAll(rowData.get("id"))
                                        Log.d("rowdata", "$hashMap1")
                                        hashMapDeleted.add(rowData.get("order_product_id")!!)
                                    }

                                }
                            } else if (!editedValues[i] && allRowsData[i].get("is_added")
                                    .equals("true")
                            ) {
                                val hashMap1 = HashMap<String, String>()
                                val rowData = allRowsData[i]
                                var add = false
                                val product = allProducts[i]
                                var rowToAdd = true
                                if (!categoriesChecked.contains(
                                        rowData.get("category_id")!!.toInt()
                                    )
                                )
                                    rowToAdd = false
                                else if (radioBtnRequired.isChecked && (rowData.get("qty_required")
                                        .toString().isEmpty()
                                            || rowData.get("qty_required").toString().toDouble()
                                        .toString().equals("0.0"))
                                ) {
                                    rowToAdd = false
                                } else if (radioBtnNotRequired.isChecked && (!rowData.get("qty_required")
                                        .toString()
                                        .isEmpty() && !rowData.get("qty_required").toString()
                                        .toDouble().toString().equals("0.0"))
                                ) {
                                    rowToAdd = false
                                }
//                            else if (radioBtnAvailableTrue.isChecked && product.available == 0)
//                                rowToAdd = false
                                if (rowToAdd) {
                                    add = false
                                    if (!rowData.get("qty_required")
                                            .equals("") && !rowData.get("qty_required").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true
                                    if (!rowData.get("qty_purchase")
                                            .equals("") && !rowData.get("qty_purchase").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true
                                    if (!rowData.get("qty_received")
                                            .equals("") && !rowData.get("qty_received").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true

                                    if (add) {
                                        hashMap1.putAll(rowData)
                                        Log.d("rowdata", "$hashMap1")
                                        hashMapProducts.add(hashMap1)
                                    }

                                }
                            } else if (editedValues[i] && allRowsData[i].get("is_added")         //duplicated and editeddd
                                    .equals("true")
                            ) {
                                val hashMap1 = HashMap<String, String>()
                                val rowData = allRowsData[i]
                                var add = false
                                val product = allProducts[i]
                                var rowToAdd = true
                                if (!categoriesChecked.contains(
                                        rowData.get("category_id")!!.toInt()
                                    )
                                )
                                    rowToAdd = false
                                else if (radioBtnRequired.isChecked && (rowData.get("qty_required")
                                        .toString().isEmpty()
                                            || rowData.get("qty_required").toString().toDouble()
                                        .toString().equals("0.0"))
                                ) {
                                    rowToAdd = false
                                } else if (radioBtnNotRequired.isChecked && (!rowData.get("qty_required")
                                        .toString()
                                        .isEmpty() && !rowData.get("qty_required").toString()
                                        .toDouble().toString().equals("0.0"))
                                ) {
                                    rowToAdd = false
                                }
//                            else if (radioBtnAvailableTrue.isChecked && product.available == 0)
//                                rowToAdd = false
                                if (rowToAdd) {
                                    add = false
                                    if (!rowData.get("qty_required")
                                            .equals("") && !rowData.get("qty_required").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true
                                    if (!rowData.get("qty_purchase")
                                            .equals("") && !rowData.get("qty_purchase").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true
                                    if (!rowData.get("qty_received")
                                            .equals("") && !rowData.get("qty_received").toString()
                                            .toDouble().toString()
                                            .equals("0.0")
                                    )
                                        add = true



                                    if (add) {
                                        hashMap1.putAll(rowData)
                                        Log.d("rowdata", "$hashMap1")
                                        hashMapProducts.add(hashMap1)
                                    }

                                }
                            }
                        }
                    }
//                    val hashMapProducts = mutableListOf<HashMap<String, String>>()
                    for (rowNumber in productsNumberToStart..allRowsData.size - 1) {
                        val hashMap1 = HashMap<String, String>()
                        var add = false
                        val rowData = allRowsData[rowNumber]
                        val product = allProducts[rowNumber]
                        var rowToAdd = true
                        if (rowData.containsKey("is_added")) {
                            rowToAdd = false
                        } else if (!categoriesChecked.contains(
                                rowData.get("category_id")!!.toInt()
                            )
                        )
                            rowToAdd = false
                        else if (radioBtnRequired.isChecked && (rowData.get("qty_required")
                                .toString()
                                .isEmpty() || rowData.get("qty_required").toString().toDouble()
                                .toString().equals("0.0"))
                        ) {
                            rowToAdd = false
                        } else if (radioBtnNotRequired.isChecked && (!rowData.get("qty_required")
                                .toString()
                                .isEmpty() && !rowData.get("qty_required").toString().toDouble()
                                .toString().equals("0.0"))
                        ) {
                            rowToAdd = false
                        }
//                    else if (radioBtnAvailableTrue.isChecked && product.available == 0)
//                        rowToAdd = false
                        if (rowToAdd) {
                            add = false
                            if (!rowData.get("qty_required")
                                    .equals("") && !rowData.get("qty_required").toString()
                                    .toDouble()
                                    .toString()
                                    .equals("0.0")
                            )
                                add = true
                            if (!rowData.get("qty_purchase")
                                    .equals("") && !rowData.get("qty_purchase").toString()
                                    .toDouble()
                                    .toString()
                                    .equals("0.0")
                            )
                                add = true
                            if (!rowData.get("qty_received")
                                    .equals("") && !rowData.get("qty_received").toString()
                                    .toDouble()
                                    .toString()
                                    .equals("0.0")
                            )
                                add = true

                            if (add) {
                                hashMap1.putAll(rowData)
                                Log.d("rowdata", "$hashMap1")
                                hashMapProducts.add(hashMap1)
                            }


                        }
                    }


                    val hashMap = HashMap<String, Any>()
                    if (type == 0) {
//                    if (radioBtnAvailableTrue.isChecked)
//                        hashMap.put("available", Constants.AVAILABLE_TRUE)
//                    else if (radioBtnAvailableFalse.isChecked)
                        hashMap.put("available", Constants.AVAILABLE_FALSE)
                        hashMap.put("ordered_at", orderCreateDate ?: "")

                        if (radioBtnNotSelected.isChecked)
                            hashMap.put("required", Constants.NOT_SELECTED)
                        else if (radioBtnNotRequired.isChecked)
                            hashMap.put("required", Constants.REQUIRED_FALSE)
                        else
                            hashMap.put("required", Constants.REQUIRED_TRUE)

                        hashMap.put("template_id", templateId!!)
                    } else if (type == 1) {
                        if (hashMapEdited.size > 0) {
                            hashMap.put("editProducts", hashMapEdited)

                        }
                    } else {
                        hashMap.put("order_id", orderId)
//                    if (radioBtnAvailableTrue.isChecked)
//                        hashMap.put("available", Constants.AVAILABLE_TRUE)
//                    else if (radioBtnAvailableFalse.isChecked)
                        hashMap.put("available", Constants.AVAILABLE_FALSE)

                        if (radioBtnNotSelected.isChecked)
                            hashMap.put("required", Constants.NOT_SELECTED)
                        else if (radioBtnNotRequired.isChecked)
                            hashMap.put("required", Constants.REQUIRED_FALSE)
                        else
                            hashMap.put("required", Constants.REQUIRED_TRUE)
                    }

                    if (hashMapProducts.size > 0)
                        hashMap.put("products", hashMapProducts)

                    if (hashMapProducts.size == 0 && hashMapEdited.size == 0 && hashMapDeleted.size == 0) {
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.qtyPurchaseRec)
                        )
                    } else if (!CommonMethods.isNetworkConnected(requireContext()))
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.networkErrorMsg)
                        )
                    else //api for createOrder
                    {
                        if (type == 1) {
                            Log.d("updating", "yes")
                            Log.d("dataUpdate", "$hashMap")
                            if (hashMapDeleted.size > 0)
                                hashMap.put("deleteProducts", hashMapDeleted)
                            hashMap.put("order_id", orderId)
                            CommonMethods.showProgressDialog(requireContext())
                            RestClient.get().updateOrder(hashMap)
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
                                    }

                                    override fun onResponse(
                                        call: Call<PojoMessageResponse>,
                                        response: Response<PojoMessageResponse>
                                    ) {
                                        CommonMethods.dismissProgressDialog()
                                        if (response.body() != null && response.isSuccessful) {
                                            Log.d("updated", "isSuccess")
                                            val hashMap = HashMap<String, Any>()
                                            hashMap["order_id"] = orderId

//                                        if (radioBtnAvailableTrue.isChecked)
//                                            hashMap.put("available", Constants.AVAILABLE_TRUE)
//                                        else if (radioBtnAvailableFalse.isChecked)
                                            hashMap.put("available", Constants.AVAILABLE_FALSE)

                                            if (radioBtnNotSelected.isChecked)
                                                hashMap.put("required", Constants.NOT_SELECTED)
                                            else if (radioBtnNotRequired.isChecked)
                                                hashMap.put("required", Constants.REQUIRED_FALSE)
                                            else
                                                hashMap.put("required", Constants.REQUIRED_TRUE)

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
                                                            CommonMethods.showToastMessage(
                                                                requireContext(),
                                                                getString(R.string.orderUpdated)
                                                            )
                                                            fragmentManager!!.popBackStackImmediate()
//                                                            activity!!.onBackPressed()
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
                        } else {
                            CommonMethods.showProgressDialog(requireContext())
                            RestClient.get().createOrder(hashMap)
                                .enqueue(object : Callback<PojoCreateOrderResponse> {
                                    override fun onFailure(
                                        call: Call<PojoCreateOrderResponse>,
                                        t: Throwable
                                    ) {
                                        CommonMethods.dismissProgressDialog()
                                        CommonMethods.showToastMessage(
                                            requireContext(),
                                            getString(R.string.timeOutMsg)
                                        )
                                    }

                                    override fun onResponse(
                                        call: Call<PojoCreateOrderResponse>,
                                        response: Response<PojoCreateOrderResponse>
                                    ) {
                                        CommonMethods.dismissProgressDialog()
                                        if (response.body() != null && response.isSuccessful) {
                                            CommonMethods.showToastMessage(
                                                requireContext(),
                                                response.body()!!.message
                                            )
                                            if (type == 0)
                                                ApplicationGlobal.profile!!.last_template_used =
                                                    templateId!!
                                            val intent = Intent(Constants.INTENT_FILTER_MY_ORDERS)
                                            intent.putExtra(
                                                Constants.FRAG_NAME,
                                                CreateOrderScrollFragment::class.java.name
                                            )
                                            LocalBroadcastManager.getInstance(requireContext())
                                                .sendBroadcast(intent)
                                            activity!!.finish()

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
//
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("here", "onDestory")
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiverSupplierId)
    }


    //search suppliers by keyword
    fun searchSupplierByKeyword(keyword: String, editText: EditText, rowNumber: Int) {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.networkErrorMsg)
            )
        else {
//                CommonMethods.showProgressDialog(requireContext())
            RestClient.get()
                .searchSupplier(keyword)
                .enqueue(object : Callback<List<Supplier>> {
                    override fun onFailure(
                        call: Call<List<Supplier>>,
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
                        call: Call<List<Supplier>>,
                        response: Response<List<Supplier>>
                    ) {
//                            CommonMethods.dismissProgressDialog()
                        Log.d("code", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {
                            searchSupplierList.clear()
                            searchSupplierList.addAll(response.body()!!)
                            if (listPopUpSupplier != null)
                                listPopUpSupplier!!.dismiss()

                            if (searchSupplierList.isNotEmpty()) {
                                listPopUpSupplier = setListPopupWindowForSupplier(
                                    editText,
                                    searchSupplierList, rowNumber
                                )
                                if (listPopUpSupplier != null) {
                                    editText.isEnabled = true
                                    listPopUpSupplier!!.show()
                                }
                            }

                            Log.d("supplierList", "${response.body()}")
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

    fun setListPopupWindowForSupplier(
        editText: EditText,
        array: List<Supplier>,
        rowNumber: Int
    ): ListPopupWindow {
        if (listPopUpSupplier == null)
            listPopUpSupplier = ListPopupWindow(requireContext())
//        var names= mutableListOf<String>()
//        for(i in array.indices)
//            names.add(array[i].company_name)

//
        val data: MutableList<HashMap<String?, Any?>> = ArrayList()
        var map: HashMap<String?, Any?> = HashMap()
        for (i in array.indices) {
            map = HashMap()
            map["CompanyName"] = array[i].company_name
            map["SupplierName"] = array[i].name
            data.add(map)
        }

        listPopUpSupplier!!.setAdapter(
            SimpleAdapter(
                requireContext(),
                data,
                R.layout.supplier_company_list_item,
                arrayOf("CompanyName", "SupplierName"),
                intArrayOf(R.id.tvListPopUpText, R.id.tvListPopUpSupplier)
            )
        )


//        listPopUpSupplier!!.setAdapter(
//            ArrayAdapter<Any?>(
//                requireContext(),
//                R.layout.supplier_company_list_item,
//                names as List<Any?>
//            )
//        )
        listPopUpSupplier!!.anchorView = editText
        listPopUpSupplier!!.isModal = false
//       editText.isEnabled=true
//       editText.isFocusable=true
        listPopUpSupplier!!.setOnItemClickListener { adapterView, view, pos, l ->
            try {
                isPopUpShown = true
                editText.setText(array[pos].company_name)
                editText.setSelection(editText.length())
                allRowsData[rowNumber].set(
                    "supplier",
                    array[pos].id.toString()
                )

            } catch (e: IndexOutOfBoundsException) {
                Log.i("error", e.message.toString())
            }

            listPopUpSupplier!!.dismiss()
        }
        return listPopUpSupplier!!
    }

}