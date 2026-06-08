//package com.stockware.fragments
//
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.content.IntentFilter
//import android.graphics.Color
//import android.graphics.drawable.GradientDrawable
//import android.os.Build
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.text.*
//import android.text.method.DigitsKeyListener
//import android.util.Log
//import android.view.Gravity
//import android.view.LayoutInflater
//import android.view.View
//import android.view.View.OnFocusChangeListener
//import android.view.ViewGroup
//import android.widget.*
//import androidx.activity.OnBackPressedCallback
//import androidx.annotation.RequiresApi
//import androidx.core.content.ContextCompat
//import androidx.core.content.res.ResourcesCompat
//import androidx.core.graphics.toColorInt
//import androidx.localbroadcastmanager.content.LocalBroadcastManager
//import com.google.gson.Gson
//import com.google.gson.GsonBuilder
//import com.google.gson.JsonArray
//import com.google.gson.JsonObject
//import com.google.gson.reflect.TypeToken
//import com.stockware.R
//import com.stockware.utils.CommonMethods
//import com.stockware.utils.Constants
//import com.stockware.webservices.*
//import io.socket.client.IO
//import io.socket.emitter.Emitter
//import kotlinx.android.synthetic.main.common_toolbar.*
//import kotlinx.android.synthetic.main.fragment_edit_order.*
//import org.json.JSONArray
//import org.json.JSONException
//import org.json.JSONObject
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import java.math.BigDecimal
//import java.text.DecimalFormat
//import java.util.regex.Pattern
//
//
//class EditOrderWithoutScrollFragment : BaseFragment() {
//
//    var headerCellsWidthTable: IntArray? = null
//    private val headerList = ArrayList<Field>()
//    private val suppliers = mutableListOf<Supplier>()
//    private val suppliersCompanyName = ArrayList<String>()
//
//    var supplierIdSelected: Int? = null
//
//    var rowNumberSupplier: Int? = null
//    var rowNumberForSet: Int? = null
//
//
//    /*
//    type 0 create order
//    type 1 edit order
//    type 2 duplicate order
//     */
//    private var orderId = 0
//    private lateinit var products: JsonArray
//
//    //column numbers
//    private var numOfQTYOrder = 0
//    private var numOfPurchase = 0
//    private var numOfReceive = 0
//    private var numOfSellPrice = 0
//    private var numOfSellPriceIncGst = 0
//    private var numOfSupplier = 0
//
//    /*
//    /categories got is the categories that i got
//     */
//    private val categoriesGot = mutableListOf<NewProductsResponse>()
//    private val allProducts = mutableListOf<ProductInventory>()
//    private val allRowsData = mutableListOf<HashMap<String, String>>()
//    private val visibleRowData = mutableListOf<HashMap<String, String>>()
//
//    //ids of category got from products of editOrder
//    private val editCategoryId = mutableListOf<Int>()
//
//    //private val editedValues = mutableListOf<Boolean>()
//
//    val arrayList = ArrayList<PojoCategoryListItem>()
//    private var isEditedCountAdded = false
//    private var categorySelected = 0
//    private val mSocket = IO.socket(Constants.SOCKET_URL)
//
//    /*
//    * row edited will be used to get which row is edited from socket
//    * field edited will be used to get which field is edited from socket
//     */
//    private var rowEdited = -1
//    private var rowAdded = -1
//    private var fieldEdited = ""
//
//    private var identifierList = ArrayList<String>()
//    var isPopUpShown = false
//    var searchSupplierList = mutableListOf<Supplier>()
//    var socketListenSupplier = false
//    var keyword: String = ""
//    var listPopUpSupplier: ListPopupWindow? = null
//    override fun onActivityCreated(savedInstanceState: Bundle?) {
//        super.onActivityCreated(savedInstanceState)
//        setToolbar(getString(R.string.editOrder), "", true)
//        toolbar.setNavigationOnClickListener {
//            tvFocus.visibility = View.VISIBLE
//            tvFocus.requestFocus()
//            tvFocus.visibility = View.GONE
//            requireActivity().onBackPressed()
//        }
//        LocalBroadcastManager.getInstance(requireContext())
//            .registerReceiver(
//                broadCastReceiverSupplierId,
//                IntentFilter(Constants.INTENT_FILTER_SELECTED_SUPPLIER_ID)
//            )
//        orderId = requireArguments().getInt(Constants.ORDER_ID)
//        headerList.clear()
//        headerList.addAll(
//            Gson().fromJson(
//                requireArguments().getString(Constants.FIELDS),
//                object :
//                    TypeToken<List<Field>>() {}.type
//            )
//        )
//        products = Gson().fromJson(
//            requireArguments().getString(Constants.PRODUCTS),
//            JsonArray::class.java
//        )
//
//        allRowsData.add(HashMap<String, String>())
//        allProducts.add(ProductInventory(-1, "", -1.0, "", "", -1))
//        createTableLayout.loadComponents()
//        setHeaders()  // Call table for setting header
////        createTableLayout.resizeHeaderHeight()
////        createTableLayout.tableRowHeaderCellWidth
//        //for adding values of order   added as currently showing blank
//        val gson1 = GsonBuilder().create()
//        for (i in 0..products.size() - 1) {
//            val product = products[i]
//            val Model = gson1.fromJson(product, ProductInventory::class.java)
//            val hashmap = HashMap<String, String>().apply {
//                for (header in headerList) {
//                    val catId = editCategoryId.find {
//                        it == product.asJsonObject.get("category_id").toString()
//                            .replace("\"", "").toInt()
//                    }
//                    if (catId == null)
//                        editCategoryId.add(
//                            product.asJsonObject.get("category_id").toString()
//                                .replace("\"", "").toInt()
//                        )
//                    if (header.field_id.equals("product")) {
//                        put(
//                            header.field_id,
//                            product.asJsonObject.get(header.field_id).toString()
//                                .replace("\"", "")
//                        )
//                        put(
//                            "is_added",
//                            "false"
//                        )
//                        put(
//                            "product_id",
//                            product.asJsonObject.get("product_id").toString()
//                                .replace("\"", "")
//                        )
//                        put(
//                            "order_product_id",
//                            product.asJsonObject.get("order_product_id").toString()
//                                .replace("\"", "")
//                        )
//                        Model.name = product.asJsonObject.get(header.field_id).toString()
//                            .replace("\"", "")
//                        Model.id = product.asJsonObject.get("product_id").toString()
//                            .replace("\"", "").toLong()
//                    } else if (header.field_id.equals("category")) {
//                        //have to send categoryId in category for add
//                        put(
//                            header.field_id,
//                            product.asJsonObject.get("category_id").toString()
//                                .replace("\"", "")
//                        )
//                        put(
//                            "category_id",
//                            product.asJsonObject.get("category_id").toString()
//                                .replace("\"", "")
//                        )
//                    } else if (header.field_id.equals("supplier")) {
//                        if (product.asJsonObject.has("supplier_id"))
////                                if(product.asJsonObject.has("supplier_id").toString()
////                                        .replace("\"", ""))
//                            put(
//                                header.field_id,
//                                product.asJsonObject.get("supplier_id").toString()
//                                    .replace("\"", "")
//                            )
//                    } else
//                        put(
//                            header.field_id,
//                            product.asJsonObject.get(header.field_id).toString()
//                                .replace("\"", "")
//                        )
//                }
//
//            }
//            allRowsData.add(hashmap)
////            allProducts.add(Model)
//        }
//        val gson = GsonBuilder().create()
//        for (i in 0..products.size() - 1) {
//            val product = products[i]
//            val model = gson.fromJson(product, ProductInventory::class.java)
//            for (header in headerList) {
//                val catId = editCategoryId.find {
//                    it == product.asJsonObject.get("category_id").toString()
//                        .replace("\"", "").toInt()
//                }
//                if (catId == null)
//                    editCategoryId.add(
//                        product.asJsonObject.get("category_id").toString()
//                            .replace("\"", "").toInt()
//                    )
//                if (header.field_id.equals("product")) {
//                    model.name = product.asJsonObject.get(header.field_id).toString()
//                        .replace("\"", "")
//                    model.id = product.asJsonObject.get("product_id").toString()
//                        .replace("\"", "").toLong()
//                }
//            }
//            allProducts.add(model)
//        }
//        Log.d("ids", "$editCategoryId")
//        // get suppliers
//        if (!CommonMethods.isNetworkConnected(requireContext()))
//            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
//        else
//            RestClient.get().getSuppliers()
//                .enqueue(object : Callback<List<Supplier>> {
//                    override fun onFailure(
//                        call: Call<List<Supplier>>,
//                        t: Throwable
//                    ) {
//                        //CommonMethods.dismissProgressDialog()
//                        Log.d("failure ", t.message.toString())
//                    }
//
//                    override fun onResponse(
//                        call: Call<List<Supplier>>,
//                        response: Response<List<Supplier>>
//                    ) {
//                        //CommonMethods.dismissProgressDialog()
//                        Log.d("code", response.code().toString())
//                        if (response.body() != null && response.isSuccessful) {
//                            suppliers.clear()
//                            suppliers.addAll(response.body()!!)
//                            suppliersCompanyName.clear()
//                            for (supplier in suppliers)
////                                suppliersName.add(supplier.name)
//                                suppliersCompanyName.add(supplier.company_name)
//                        }
//                    }
//                })
//
//        //comparing size of categories array
////        Handler(Looper.getMainLooper()).postDelayed({
////            if (categoriesChecked.size < editCategoryId.size) {
////
////            }
////        }, 1000)
//        categorySelected = editCategoryId[0]
//        getCategoryProducts(categorySelected)
//
//        radioGroupRequired.setOnCheckedChangeListener { radioGroup, i ->
//            CommonMethods.showProgressDialog(requireContext())
//            Handler(Looper.getMainLooper()).postDelayed({
//                displayProducts()
//            }, 100)
//
//        }
//        getCategoryListing()
//        activity?.onBackPressedDispatcher?.addCallback(
//            viewLifecycleOwner,
//            object : OnBackPressedCallback(true) {
//                override fun handleOnBackPressed() {
//                    var count = fragmentManager!!.backStackEntryCount
//                    tvFocus.visibility = View.VISIBLE
//                    tvFocus.requestFocus()
//                    tvFocus.visibility = View.GONE
//                    if (count > 0)
//                        fragmentManager!!.popBackStackImmediate()
//                    else
//                        activity!!.finish()
//                }
//            })
//        mSocket.on("editOrder", Emitter.Listener {
//            val jsonObject = it[0] as JSONObject
//            Log.i("editedObject", Gson().toJson(jsonObject))
//            if (jsonObject.getInt("order_id") == orderId) {
//                val editedProduct = jsonObject.getJSONArray("editProducts")[0] as JSONObject
//                for (i in 0..allRowsData.size - 1) {
//                    if (allRowsData[i].get("order_product_id") == editedProduct.getString("order_product_id")) {
//                        var rowVisible = false
//                        socketListenSupplier = true
//                        for (i in 0..visibleRowData.size - 1) {
//                            if (visibleRowData[i]["order_product_id"] == editedProduct.getString("order_product_id")) {
//                                rowVisible = true
//                                rowAdded = i
//                            }
//                        }
//                        val keyChanged = jsonObject.getString("key_changed")
//                        for (j in 0..headerList.size - 1) {
//                            if (headerList[j].field_id == keyChanged) {
//                                updateRow(
//                                    rowAdded,
//                                    j,
//                                    editedProduct,
//                                    keyChanged,
//                                    editedProduct.getString(keyChanged),
//                                    rowVisible,
//                                    i
//
//                                )
//                                break
//                            }
//                        }
//                        break
//                    }
//                }
//
//            }
//        })
//        mSocket.on("addOrder", Emitter.Listener {
//            val jsonObject = it[0] as JSONObject
//            Log.i("addedObject", Gson().toJson(jsonObject))
//            if (jsonObject.getInt("order_id") == orderId) {
//                val addedProduct = jsonObject.getJSONArray("Product")[0] as JSONObject
//                val added = jsonObject.getJSONArray("Product")
//                if (!identifierList.contains(jsonObject.getString("identifier"))) {
////                    if (identifier != jsonObject.getString("identifier")) {
//                    val pairs = HashMap<String, String>()
//                    for (i in 0 until added.length()) {
//                        val j: JSONObject = added.optJSONObject(i)
//                        val it: Iterator<*> = j.keys()
//                        while (it.hasNext()) {
//                            val n: String = it.next().toString()
//                            pairs[n] = j.getString(n)
//                        }
//                    }
//                    Log.d("pairs", "$pairs")
//                    var rowNumber = -1
//                    var product = ProductInventory(
//                        addedProduct.getString("product_id").toLong(),
//                        addedProduct.getString("product"),
//                        addedProduct.getString("qty_in_stock").toDouble(),
//                        addedProduct.getString("units"),
//                        addedProduct.getString("color"),
//                        0
//                    )
//
//                    allRowsData.add(pairs)
//                    allProducts.add(product)
//                    if (addedProduct.getString("category") == categorySelected.toString()) {
//                        visibleRowData.add(pairs)
//                        Log.i("test1", "allRowsData ${allRowsData}")
//                        Log.i("test1", "allProducts ${allProducts}")
//                        addRow(allRowsData.size - 1, pairs, product, visibleRowData.size)
//                    }
//                } else {
//                    identifierList.remove(jsonObject.getString("identifier"))
//                    for (i in 0..allRowsData.size - 1) {
//                        if (allRowsData[i].get("product_id") == addedProduct.getString("product_id")) {
//                            rowAdded = i
//                            if (allRowsData[rowAdded].get("isDuplicate").equals("true")) {
//                                allRowsData[rowAdded].put(
//                                    "order_product_id",
//                                    addedProduct.getString("order_product_id")
//                                )
//                                allRowsData[rowAdded].remove("isDuplicate")
//                            } else if (allRowsData[rowAdded].containsKey("isAdded")) {
//                                if (allRowsData[rowAdded].containsKey("order_product_id"))
//                                    allRowsData[rowAdded].set(
//                                        "order_product_id",
//                                        addedProduct.getString("order_product_id")
//                                    )
//                                else
//                                    allRowsData[rowAdded].put(
//                                        "order_product_id",
//                                        addedProduct.getString("order_product_id")
//                                    )
//                            }
//                            allRowsData[rowAdded].remove("isAdded")
//
//                        }
//                        rowAdded = -1
//                    }
//                }
//            }
//        })
//        mSocket.on("deleteOrder", Emitter.Listener {
//            val jsonObject = it[0] as JSONObject
//            Log.i("deletedOrder", Gson().toJson(jsonObject))
//            if (jsonObject.getInt("order_id") == orderId) {
//                val deletedProduct = (jsonObject.getJSONArray("deleteProducts")[0] as String)
//                Log.i("deletedProduct", deletedProduct)
//                for (i in 0..allRowsData.size - 1) {
//                    if (allRowsData[i].get("order_product_id") == deletedProduct) {
//                        rowAdded = i
//                        var rowVisible = false
//                        for (i in 0..visibleRowData.size - 1) {
//                            if (visibleRowData[i]["order_product_id"] == deletedProduct) {
//                                rowVisible = true
//                                rowAdded = i
//                            }
//                        }
//                        allRowsData[i].remove("order_product_id")
//                        Log.i("addRow", "socket $rowAdded")
//                        for (j in 1..headerList.size - 1) {
//                            if (headerList[j].field_id != "product" && headerList[j].field_id != "qty_in_stock"
//                                && headerList[j].field_id != "units"
//                            ) {
//                                Log.d("row,col", "$rowAdded $j")
//                                deleteRow(
//                                    rowAdded,
//                                    j,
//                                    headerList[j].field_id,
//                                    rowVisible
//                                )
//                            }
//                        }
//                        break
//                    }
//                }
//            }
//        })
//        mSocket.connect()
//
//    }
//
//    override fun endMenuTextItemClicked() {
//
//    }
//
//    override fun getLayout(): Int {
//        return R.layout.fragment_edit_order
//    }
//
//    private fun deleteRow(
//        row: Int,
//        column: Int,
//        keyChanged: String,
//        rowVisible: Boolean
//    ) {
//        Log.d("column", "$column")
//        requireActivity().runOnUiThread(Runnable {
//
//            if (rowVisible) {
//                var tableRow =
//                    createTableLayout.tableD!!.getChildAt(row - 1) as TableRow
//                if (headerList[column].field_type == Constants.BOOLEAN) {
//                    Log.d("column", "$column")
//                    Log.d("column", "${column - 2}")
//                    var col = column
//                    Log.d("column", "${col}")
//                    val checkBox =
//                        (tableRow.getChildAt(col) as RelativeLayout).findViewById<CheckBox>(
//                            R.id.checkbox
//                        )
//                    checkBox.isChecked = false
//                } else if (headerList[column].field_id.toLowerCase() == "units") {
//
//                } else {
//                    Log.d("column", "$column")
//                    Log.d("column", "${column - 2}")
//                    var col = column
//                    Log.d("column", "${col}")
//                    (tableRow.getChildAt(col) as EditText).setText("")
//                }
//            }
//            allRowsData[row].set(keyChanged, "")
//            if (column == headerList.size - 1 && row == rowAdded) {
//                Log.i("addRow", "rowAdded=-1")
//                rowAdded = -1
//            }
//        })
//    }
//
//    private fun updateRow(
//        row: Int,
//        column: Int,
//        editedProduct: JSONObject,
//        keyChanged: String,
//        value: String,
//        rowVisible: Boolean,
//        rw: Int
//    ) {
//        Log.i("addRow", "row to edit ${row} ${column}")
//        requireActivity().runOnUiThread(Runnable {
//            if (rowVisible) {
//                var tableRow =
//                    createTableLayout.tableD!!.getChildAt(row) as TableRow
//                rowEdited = row
//                fieldEdited = keyChanged
//                Log.i("addRow", "${rowEdited} ${fieldEdited}")
//
//                if (headerList[column].field_type == Constants.BOOLEAN) {
//                    val checkBox =
//                        (tableRow.getChildAt(column) as RelativeLayout).findViewById<CheckBox>(
//                            R.id.checkbox
//                        )
//                    if (value.toLowerCase() == "true")
//                        checkBox.isChecked = true
//                    else
//                        checkBox.isChecked = false
//
//
//                } else if (headerList[column].field_id == "supplier")
//                    (tableRow.getChildAt(column) as TextView).setText(
//                        editedProduct.getString("name")
//                    )
//                else if (headerList[column].field_id == "color") {
//                    (tableRow.getChildAt(column) as EditText).setText(
//                        hashMapReverseColors.get(
//                            editedProduct.getString("color")
//                        )
//                    )
//                    tableRow.setBackgroundColor(editedProduct.getString("color").toColorInt())
////                    (createTableLayout.tableC!!.getChildAt(row - 1) as TableRow)
////                        .setBackgroundColor(editedProduct.getString("color").toColorInt())
//                } else
//                    (tableRow.getChildAt(column) as EditText).setText(value)
//            }
//            for (i in 0..allRowsData.size - 1) {
//                if (allRowsData[i]["order_product_id"] == editedProduct.getString("order_product_id"))
//                    allRowsData[rw].set(keyChanged, value)
//            }
//            if (row == rowAdded) {
////            if (column == headerList.size - 1 && row == rowAdded) {
//                Log.i("addRow", "rowAdded=-1")
//                rowAdded = -1
//                socketListenSupplier = false
//            }
//        })
//    }
//
//    private fun setHeaders() {
//        val tableRow = TableRow(context)
//        var params: TableRow.LayoutParams? = null
//        val textViewTr = layoutInflater.inflate(
//            R.layout.header_textview,
//            tableRow, false
//        ) as TextView
//        params = TableRow.LayoutParams(
//            CommonMethods.dpToPx(60, requireContext()),
//            RelativeLayout.LayoutParams.MATCH_PARENT
//        )
//        textViewTr.text = "Sr. No"
//        tableRow.addView(textViewTr, params)
//
//        for (i in 0..headerList.size) {
//            val textViewHeader = layoutInflater.inflate(
//                R.layout.header_textview,
//                tableRow, false
//            ) as TextView
//            if (i == headerList.size) {
////                val layoutParams = textViewHeader.layoutParams
////                layoutParams.width =
////                    CommonMethods.dpToPx(60, requireContext())
//                params = TableRow.LayoutParams(
//                    CommonMethods.dpToPx(60, requireContext()),
//                    RelativeLayout.LayoutParams.MATCH_PARENT
//                )
////                textViewHeader.layoutParams = layoutParams
//                textViewHeader.text = getString(R.string.action)
//                tableRow.addView(textViewHeader, params)
////                createTableLayout.tableB!!.addView(textViewHeader)
//            } else if (i == 0)
//            //do nothing for header
//            else {
////                val layoutParams = textViewHeader.layoutParams
////                layoutParams.width =
////                    CommonMethods.dpToPx(headerList[i].field_width, requireContext())
//                params = TableRow.LayoutParams(
//                    CommonMethods.dpToPx(headerList[i].field_width, requireContext()),
//                    RelativeLayout.LayoutParams.MATCH_PARENT
//                )
////                textViewHeader.layoutParams = layoutParams
//                textViewHeader.text = headerList[i].field_name_to_display
//
//                tableRow.addView(textViewHeader, params)
//            }
//
//            if (i == headerList.size)
//                break
//            else if (numOfQTYOrder == 0 && headerList[i].field_id.equals("qty_required"))
//                numOfQTYOrder = i   //-1 bcz first col is in diff table
//
//            else if (numOfPurchase == 0 && headerList[i].field_id.equals("qty_purchase"))
//                numOfPurchase = i
//            else if (numOfReceive == 0 && headerList[i].field_id.equals("qty_received"))
//                numOfReceive = i
//            else if (numOfSellPrice == 0 && headerList[i].field_id.equals("sell_price") && headerList[i].field_type == Constants.PRICE)
//                numOfSellPrice = i
//            else if (numOfSellPriceIncGst == 0 && headerList[i].field_id.equals("sell_price_inc_gst") && headerList[i].field_type == Constants.PRICE)
//                numOfSellPriceIncGst = i
//            else if (numOfSupplier == 0 && headerList[i].field_id.equals("supplier"))
//                numOfSupplier = i
//        }
////        createTableLayout.tableA!!.addView(tableRowIst)
//
////        tableRow.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.colorAccent));
//        createTableLayout.tableD!!.addView(tableRow)
//    }
//
//    //BroadCast Receiver
//    val broadCastReceiverSupplierId = object : BroadcastReceiver() {
//        override fun onReceive(contxt: Context?, intent: Intent?) {
//            val supplierid = intent?.getIntExtra(Constants.SUPPLIER_ID, -1)
//            var supplierId: String? = null
//            if (supplierid == (-1))
//                supplierId = ""
//            else
//                supplierId = supplierid.toString()
//            Log.d("supplierId", supplierid.toString())
//            val supplierCompany = intent?.getStringExtra(Constants.SUPPLIER_COMPANY)
//            if (rowNumberSupplier != null) {
//                val tableRow =
//                    createTableLayout.tableD!!.getChildAt(rowNumberSupplier!!) as TableRow
//                val etSupplier = tableRow.getChildAt(numOfSupplier) as TextView
//                etSupplier.setText(supplierCompany)
//                if (allRowsData[rowNumberForSet!!].containsKey("order_product_id") && allRowsData[rowNumberForSet!!].get(
//                        "order_product_id"
//                    ) != ""
//                ) {
//                    val editedProduct = JsonObject().apply {
//                        addProperty("name", supplierCompany)
//                        addProperty(
//                            "order_product_id",
//                            allRowsData[rowNumberForSet!!].get("order_product_id")
//                        )
//                        addProperty("product_id", allRowsData[rowNumberForSet!!].get("product_id"))
//                        addProperty("supplier", supplierId)
//
//                    }
//                    val toSend = JsonObject().apply {
//                        addProperty("order_id", orderId)
//                        add("editProducts", JsonArray().apply {
//                            add(editedProduct)
//                        })
//                        addProperty("identifier", System.currentTimeMillis().toString())
//                    }
//                    Log.i("addRow", "tosend " + Gson().toJson(toSend))
//                    mSocket.emit("editOrder", toSend)
//                }
//                if (supplierid == (-1))
//                    etSupplier.setHint(getString(R.string.select))
//                allRowsData[rowNumberForSet!!].set("supplier", supplierId)
//            }
//        }
//    }
//
//    private fun displayProducts() {
////        createTableLayout.tableC!!.removeViews(0, createTableLayout.tableC!!.childCount)
//        if (createTableLayout.tableD!!.childCount > 1)
//            createTableLayout.tableD!!.removeViews(1, createTableLayout.tableD!!.childCount - 1)
//
//        var tempDisplayingRowNumber = -1    //changed to -1  from 0
//
//        for (rowNumber in 1..allRowsData.size - 1) {
//            val rowData = allRowsData[rowNumber]
//            val product = allProducts[rowNumber]
//
//            var rowToAdd = true
////            if(rowData.containsKey("category_id")rowData.get("category_id")!="")
//            if (categorySelected != rowData.get("category")!!.toInt())
//                rowToAdd = false
//            else if (radioBtnRequired.isChecked && (rowData.get("qty_required").toString()
//                    .isEmpty() || rowData.get("qty_required").toString().toDouble() <= 0.0)
//            ) {
//                rowToAdd = false
//            } else if (radioBtnNotRequired.isChecked && ((!rowData.get("qty_required").toString()
//                    .isEmpty() && !rowData.get("qty_required").toString().toDouble().toString()
//                    .equals("0.0")))
//            ) {
//                rowToAdd = false
//            }
//            if (rowToAdd) {
//                tempDisplayingRowNumber = tempDisplayingRowNumber + 1
//                addRow(rowNumber, rowData, product, tempDisplayingRowNumber)
//            }
//            if (rowNumber == (allRowsData.size - 1))
//                Handler(Looper.getMainLooper()).postDelayed({
//                    CommonMethods.dismissProgressDialog()
//                }, 5000)
//        }
//    }
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    private fun addRow(
//        rowNumber: Int,
//        rowData: HashMap<String, String>,
//        product: ProductInventory,
//        displayingRowNumber: Int
//    ) {
//        val tableRow = TableRow(context)
////        val tableRowIstCol = TableRow(context)
//        val textViewSr = layoutInflater.inflate(
//            R.layout.item_edittext,
//            tableRow, false
//        ) as EditText
//        setWidth(textViewSr, 60)
//        textViewSr.isFocusable = false
//        textViewSr.setText("${displayingRowNumber + 1}")
//
//        if (rowData.containsKey("color")) {
//            if (allRowsData[rowNumber].get("color") != null && !(allRowsData[rowNumber].get(
//                    "color"
//                ))!!.isEmpty()
//            ) {
//                textViewSr.setBackgroundColor((allRowsData[rowNumber].get("color"))!!.toColorInt())
//            }
//        }
//        tableRow.addView(textViewSr)
//
//        for (i in 0..headerList.size) {
//            if (i == headerList.size) {
//                val textView = layoutInflater.inflate(
//                    R.layout.item_textview,
//                    tableRow, false
//                ) as TextView
//                textView.setText(getString(R.string.duplicate))
//                textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorAccent))
//                textView.setOnClickListener {
//                    val hashMap = HashMap<String, String>()
//
//                    hashMap.putAll(rowData)
//                    if (hashMap.containsKey("is_added")) {
//                        hashMap.set("is_added", "true")
//                    }
//                    if (hashMap.containsKey("order_product_id"))
//                        hashMap.remove("order_product_id")
//
//                    allRowsData.add(rowNumber + 1, hashMap)
//                    allProducts.add(rowNumber + 1, product)
//                    visibleRowData.add(hashMap)
//                    duplicateRow(hashMap)
//                    displayProducts()
//                }
//                tableRow.addView(textView)
//            } else if (i == 0)
//            //do nothing
//            else if (headerList[i].field_id == "product") {
//                val params: TableRow.LayoutParams = TableRow.LayoutParams(
//                    CommonMethods.dpToPx(headerList[i].field_width, requireContext()),
//                    RelativeLayout.LayoutParams.MATCH_PARENT
//                )
//                val headerTextView = TextView(context)
////                headerTextView.width =
////                    CommonMethods.dpToPx(headerList[i].field_width, requireContext())
//                headerTextView.height = CommonMethods.dpToPx(42, requireContext())
//
//                headerTextView.ellipsize = TextUtils.TruncateAt.END
//                headerTextView.maxLines = 2
//                headerTextView.setTextAppearance(R.style.TextAppearance_AppCompat_Caption)
//                headerTextView.setTextColor(
//                    ContextCompat.getColor(
//                        requireContext(),
//                        R.color.primaryTextColor
//                    )
//                )
//                val typeface = ResourcesCompat.getFont(requireContext(), R.font.proximanova_regular)
//                headerTextView.typeface = typeface
//                headerTextView.gravity = Gravity.CENTER_VERTICAL
//                headerTextView.background =
//                    ContextCompat.getDrawable(requireContext(), R.drawable.rectangle)
//                headerTextView.setPadding(8, 0, 8, 0)
//                headerTextView.setText(rowData.get(headerList[i].field_id)!!)
//                if (rowData.containsKey("color")) {
//                    if (allRowsData[rowNumber].get("color") != null && !(allRowsData[rowNumber].get(
//                            "color"
//                        ))!!.isEmpty()
//                    ) {
//                        tableRow.setBackgroundColor((allRowsData[rowNumber].get("color"))!!.toColorInt())
//                    }
//                }
//                tableRow.addView(headerTextView, params)
//            } else {
//                val header = headerList[i]
//                if (header.field_id.equals("purchased_in_full")) {
//                    val rlCheckBox = layoutInflater.inflate(
//                        R.layout.item_checkbox,
//                        tableRow,
//                        false
//                    )
//                    setWidth(rlCheckBox, headerList[i].field_width)
//                    val checkBox = rlCheckBox.findViewById<CheckBox>(R.id.checkbox)
//                    if (rowData.get(header.field_id)!!.toLowerCase().equals("true") ||
//                        rowData.get(header.field_id)!!.toLowerCase().equals("1") ||
//                        rowData.get(header.field_id)!!.toLowerCase().equals("yes")
//                    )
//                        checkBox.isChecked = true
//
////                    checkBox.onFocusChangeListener =
////                        OnFocusChangeListener { v, hasFocus ->
////                            if (hasFocus) {
////                                tvProductEditing.text = rowData.get("product")
////                                tvColumnNo.text = headerList[i].field_name_to_display
////                            } else {
////                                tvProductEditing.text = "N/A"
////                                tvColumnNo.text = "N/A"
////                            }
////                        }
//
//
//                    checkBox.setOnCheckedChangeListener { compoundButton, b ->
//                        if (rowData.get("order_product_id") != null)
//                            try {
//                                if (rowNumber <= products.size()) {
//                                    //   editedValues[rowNumber] = true
//                                }
//                            } catch (e: UninitializedPropertyAccessException) {
//
//                            }
//                        val tableRow =
//                            createTableLayout.tableD!!.getChildAt(displayingRowNumber + 1) as TableRow  //changed table
//                        val etOrder = tableRow.getChildAt(numOfQTYOrder) as EditText
//                        val etPurchase = tableRow.getChildAt(numOfPurchase) as EditText
//
//                        etPurchase.isClickable = true
//                        rowData.set(headerList[i].field_id, b.toString())
//                        editBooleanRow(rowData, headerList[i].field_id, b)
//                        allRowsData.set(rowNumber, rowData)
//                        tvProductEditing.text = rowData.get("product")
//                        tvColumnNo.text = headerList[i].field_name_to_display
//                        ivProduct.visibility=View.VISIBLE
//                        var gd = ivProduct.background as GradientDrawable
//                        if (rowData.containsKey("color"))
//                            gd.setColor(
//                                rowData.get("color")!!.toColorInt()
//                            )
//                        else
//                            gd.setColor(
//                                ContextCompat.getColor(
//                                    requireContext(),
//                                    R.color.white
//                                )
//                            )
//                        gd.setStroke(
//                            2,
//                            ContextCompat.getColor(
//                                requireContext(),
//                                R.color.primaryTextColor
//                            )
//                        ) //
//                        if (b) {
//                            if (!etOrder.text.toString().trim().isEmpty()) {
//                                rowData.set("qty_purchase", etOrder.text.toString().trim())
//                                allRowsData.set(rowNumber, rowData)
//                                editNumberRow(
//                                    rowData,
//                                    "qty_purchase",
//                                    etOrder.text.toString().trim().toString()
//                                )
//                                etPurchase.setText(etOrder.text.trim())
//
//                            } else {
//                                rowData.set("qty_purchase", "")
//                                allRowsData.set(rowNumber, rowData)
//                                editNumberRow(
//                                    rowData,
//                                    "qty_purchase",
//                                    ""
//                                )
//                                etPurchase.setText("")
//
//                            }
//                            etPurchase.isFocusable = false
//                        } else {
//                            etPurchase.isFocusableInTouchMode = true
//                            etPurchase.isFocusable = true
//                        }
//                    }
//                    tableRow.addView(rlCheckBox)
//                } else if (header.field_id.equals("received_in_full")) {
//                    val rlCheckBox = layoutInflater.inflate(
//                        R.layout.item_checkbox,
//                        tableRow,
//                        false
//                    )
//                    setWidth(rlCheckBox, headerList[i].field_width)
//                    val checkBox = rlCheckBox.findViewById<CheckBox>(R.id.checkbox)
//                    if (rowData.get(header.field_id)!!.toLowerCase().equals("true") ||
//                        rowData.get(header.field_id)!!.toLowerCase().equals("1") ||
//                        rowData.get(header.field_id)!!.toLowerCase().equals("yes")
//                    )
//                        checkBox.isChecked = true
//                    checkBox.setOnCheckedChangeListener { compoundButton, b ->
//
//                        if (rowData.get("order_product_id") != null)
//                            try {
//                                if (rowNumber <= products.size()) {
//                                    //            editedValues[rowNumber] = true
//                                }
//                            } catch (e: UninitializedPropertyAccessException) {
//
//                            }
//
//                        val tableRow =
//                            createTableLayout.tableD!!.getChildAt(displayingRowNumber + 1) as TableRow
//                        val etPurchase = tableRow.getChildAt(numOfPurchase) as EditText
//                        val etReceive = tableRow.getChildAt(numOfReceive) as EditText
//                        etReceive.isClickable = true
//                        rowData.set(headerList[i].field_id, b.toString())
//
//                        editBooleanRow(rowData, headerList[i].field_id, b)
//                        allRowsData.set(rowNumber, rowData)
//                        tvProductEditing.text = rowData.get("product")
//                        tvColumnNo.text = headerList[i].field_name_to_display
//                        ivProduct.visibility=View.VISIBLE
//                        var gd = ivProduct.background as GradientDrawable
//                        if (rowData.containsKey("color"))
//                            gd.setColor(
//                                rowData.get("color")!!.toColorInt()
//                            )
//                        else
//                            gd.setColor(
//                                ContextCompat.getColor(
//                                    requireContext(),
//                                    R.color.white
//                                )
//                            )
//                        gd.setStroke(
//                            2,
//                            ContextCompat.getColor(
//                                requireContext(),
//                                R.color.primaryTextColor
//                            )
//                        ) //
//                        if (b) {
//                            if (!etPurchase.text.toString().trim().isEmpty()) {
//                                rowData.set("qty_received", etPurchase.text.toString().trim())
//                                allRowsData.set(rowNumber, rowData)
//                                editNumberRow(
//                                    rowData,
//                                    "qty_received",
//                                    etPurchase.text.toString().trim().toString()
//                                )
//                                etReceive.setText(etPurchase.text.trim())
//                            } else {
//                                rowData.set("qty_received", "")
//                                allRowsData.set(rowNumber, rowData)
//                                editNumberRow(
//                                    rowData,
//                                    "qty_received",
//                                    ""
//                                )
//                                etReceive.setText("")
//                            }
//                            etReceive.isFocusable = false
//
//                        } else {
//                            etReceive.isFocusable = true
//                            etReceive.isFocusableInTouchMode = true
//                        }
//                    }
//                    tableRow.addView(rlCheckBox)
//                } else if (header.field_type == Constants.BOOLEAN) {
//                    val rlCheckBox = layoutInflater.inflate(
//                        R.layout.item_checkbox,
//                        tableRow,
//                        false
//                    )
//                    setWidth(rlCheckBox, headerList[i].field_width)
//                    val checkBox = rlCheckBox.findViewById<CheckBox>(R.id.checkbox)
//                    if (rowData.get(header.field_id)!!.toLowerCase().equals("true"))
//                        checkBox.isChecked = true
//                    checkBox.setOnCheckedChangeListener { compoundButton, b ->
//
//                        if (rowData.get("order_product_id") != null)
//                            try {
//                                if (rowNumber <= products.size()) {
//                                    //                          editedValues[rowNumber] = true
//                                }
//                            } catch (e: UninitializedPropertyAccessException) {
//
//                            }
//                        Log.i("test2", "allRowsData ${allRowsData}")
//                        Log.i("test2", "allProducts ${allProducts}")
//                        rowData.set(headerList[i].field_id, b.toString())
//                        Log.i("addRow", "tosend $rowAdded ${displayingRowNumber + 1}")
//                        editBooleanRow(rowData, headerList[i].field_id, b)
//                        allRowsData.set(rowNumber, rowData)
//                        tvProductEditing.text = rowData.get("product")
//                        tvColumnNo.text = headerList[i].field_name_to_display
//                        ivProduct.visibility=View.VISIBLE
//                        var gd = ivProduct.background as GradientDrawable
//                        if (rowData.containsKey("color"))
//                            gd.setColor(
//                                rowData.get("color")!!.toColorInt()
//                            )
//                        else
//                            gd.setColor(
//                                ContextCompat.getColor(
//                                    requireContext(),
//                                    R.color.white
//                                )
//                            )
//                        gd.setStroke(
//                            2,
//                            ContextCompat.getColor(
//                                requireContext(),
//                                R.color.primaryTextColor
//                            )
//                        ) //
//                        Log.i("test3", "allRowsData ${allRowsData}")
//                        Log.i("test3", "allProducts ${allProducts}")
//                    }
//                    tableRow.addView(rlCheckBox)
//                } else if (header.field_id.equals("qty_in_stock") || headerList[i].field_id.equals(
//                        "units"
//                    )
//                ) {
//                    val editText =
//                        layoutInflater.inflate(
//                            R.layout.item_edittext,
//                            tableRow,
//                            false
//                        ) as EditText
//                    setWidth(editText, headerList[i].field_width)
//                    editText.isFocusable = false
//
//                    if (header.field_type == Constants.NUMBER && rowData.get(header.field_id)!!
//                            .isNotEmpty()
//                    ) {
//                        if (rowData.get(header.field_id)!!.toDouble().equals(0.0))
//                            editText.setText("0")
//                        else editText.setText(
//                            BigDecimal(rowData.get(header.field_id)!!).stripTrailingZeros()
//                                .toPlainString()
//                        )
//
//                    } else editText.setText(rowData.get(header.field_id)!!)
////                    if (i == 1)
////                        tableRowIstCol.addView(editText)
////                    else
//                    tableRow.addView(editText)
//                }
//                /* else if (header.field_id.equals("supplier")) {
//                     val editText = layoutInflater.inflate(
//                         R.layout.item_edittext,
//                         tableRow, false
//                     ) as EditText
//                     setWidth(editText, headerList[i].field_width)
//
// //                    val textViewSupplier = layoutInflater.inflate(
// //                        R.layout.item_supplier_textview,
// //                        tableRow, false
// //                    ) as TextView
// //                    val layoutParams = textViewSupplier.layoutParams
// //                    layoutParams.width =
// //                        CommonMethods.dpToPx(headerList[i].field_width, requireContext())
// //                    textViewSupplier.layoutParams = layoutParams
// //                    textViewSupplier.setOnClickListener {
// //                        rowNumberSupplier = displayingRowNumber
// //                        rowNumberForSet = rowNumber
// //                        val bundle = Bundle()
// //                        bundle.putString("Suppliers", Gson().toJson(suppliers))
// //                        bundle.putString("IsSupplierAdded", textViewSupplier.text.toString().trim())
// //                        CommonMethods.addFragment(
// //                            fragmentManager!!,
// //                            SelectSupplierFragment().apply { arguments = bundle })
// //                    }
//
//
//                     if (rowData.get(header.field_id) != null && !rowData.get(
//                             header.field_id
//                         )!!
//                             .isEmpty() && rowData.get("order_product_id") != null
//                     ) {
//                         val supplier: Supplier? = suppliers.find {
//                             it.id == rowData.get(header.field_id)!!.toInt()
//                         }
//                         if (supplier != null) {
//                             editText.setText(supplier.company_name)
//                         }
//                     } else
//                         editText.setHint(getString(R.string.select))
//                     tableRow.addView(editText)
//
//                 } */
//                else {
//                    val editText = layoutInflater.inflate(
//                        R.layout.item_edittext,
//                        tableRow, false
//                    ) as EditText
//                    setWidth(editText, headerList[i].field_width)
//
//
//                    if (rowData.get(header.field_id)
//                            .equals("null") || rowData.get(header.field_id) == null
//                    )
//                        editText.setText("")
//                    else {
//                        if (header.field_id == "qty_purchase" && header.field_type == Constants.NUMBER && rowData.get(
//                                header.field_id
//                            )!!
//                                .isNotEmpty()
//                        ) {
//                            editText.setOnLongClickListener(object : View.OnLongClickListener {
//                                override fun onLongClick(v: View?): Boolean {
//                                    //  Do Something or Don't
//                                    return true
//                                }
//                            })
//                            if (rowData.get("purchased_in_full")!!.toLowerCase().equals("true") ||
//                                rowData.get("purchased_in_full")!!.toLowerCase().equals("1") ||
//                                rowData.get("purchased_in_full")!!.toLowerCase().equals("yes")
//                            )
//                                editText.isFocusable = false
//                            editText.setText(
//                                BigDecimal(rowData.get(header.field_id)!!).stripTrailingZeros()
//                                    .toPlainString()
//                            )
//
//                        } else if (header.field_id == "qty_received" && header.field_type == Constants.NUMBER && rowData.get(
//                                header.field_id
//                            )!!
//                                .isNotEmpty()
//                        ) {
//                            editText.setOnLongClickListener(object : View.OnLongClickListener {
//                                override fun onLongClick(v: View?): Boolean {
//                                    //  Do Something or Don't
//                                    return true
//                                }
//                            })
//                            if (rowData.get("received_in_full")!!.toLowerCase().equals("true") ||
//                                rowData.get("received_in_full")!!.toLowerCase()
//                                    .equals("1") || rowData.get(
//                                    "received_in_full"
//                                )!!.toLowerCase().equals("yes")
//                            )
//
//                                editText.isFocusable = false
//                            editText.setText(
//                                BigDecimal(rowData.get(header.field_id)!!).stripTrailingZeros()
//                                    .toPlainString()
//                            )
//
//                        } else if (header.field_id != "product" && header.field_type == Constants.PRICE && rowData.get(
//                                header.field_id
//                            )!!
//                                .isNotEmpty()
//                        ) {
////
//                            editText.setText(
//                                String.format("%.2f", rowData.get(header.field_id)!!.toDouble())
//                            )
////                            if (header.field_id.equals("cost_price") || header.field_id.equals("sell_price") || header.field_id.equals(
////                                    "sell_price_inc_gst"
////                                )
////                            )
////                                editText.setText(
////                                    String.format("%.2f", rowData.get(header.field_id)!!.toDouble())
////                                )
////                            else
////                                editText.setText(
////                                    (rowData.get(header.field_id)!!)
////                                )
//
//                        } else
//                            editText.setText(rowData.get(header.field_id)!!)
//
//                    }
//                    if (header.field_id.equals("color")) {
//                        var listPopupWindow: ListPopupWindow? = null
//                        var typeSet = "color"
//                        if (allRowsData[rowNumber].get("color") != null && !(allRowsData[rowNumber].get(
//                                "color"
//                            ))!!.isEmpty()
//                        ) {
//                            editText.setText(hashMapReverseColors.get(allRowsData[rowNumber].get("color")!!))
//                            tableRow.setBackgroundColor((allRowsData[rowNumber].get("color"))!!.toColorInt())
//                            allRowsData[rowNumber].set(
//                                "color",
//                                allRowsData[rowNumber].get("color")!!
//                            )
//                        } else {
//                            if (product.color != null && !product.color.isEmpty()) {
//                                editText.setText(hashMapReverseColors.get(product.color))
//                                tableRow.setBackgroundColor(product.color.toColorInt())
//                                allRowsData[rowNumber].set(
//                                    "color",
//                                    product.color
//                                )
//                            }
//                        }
//                        editText.isFocusable = false
//                        editText.isClickable = true
//                        editText.setCompoundDrawablesWithIntrinsicBounds(
//                            0,
//                            0,
//                            R.drawable.drop_down_add_field,
//                            0
//                        )
//                        editText.setPadding(8, 0, 2, 0)
//                        editText.setHint(getString(R.string.select))
//                        when (typeSet) {
//                            "color" ->
//                                listPopupWindow = setListPopupWindowForView(
//                                    editText,
//                                    resources.getStringArray(R.array.colors).asList(),
//                                    rowNumber,
//                                    displayingRowNumber + 1,
//                                    typeSet,
//                                    ArrayList<Product>()
//                                )
//                        }
//                        editText.setOnClickListener {
//                            if (listPopupWindow != null)
//                                listPopupWindow.show()
//
//                        }
//                    } else if (header.field_id.equals("supplier")) {
//                        if (rowData.get(header.field_id) != null && !rowData.get(
//                                header.field_id
//                            )!!
//                                .isEmpty() && rowData.get("order_product_id") != null
//                        ) {
//                            val supplier: Supplier? = suppliers.find {
//                                it.id == rowData.get(header.field_id)!!.toInt()
//                            }
//                            if (supplier != null) {
//                                editText.setText(supplier.company_name)
//                            }
//                        } else
//                            editText.setHint(getString(R.string.select))
////                        tableRow.addView(editText)
//                    } else if (header.field_id.equals("notes")) {
//                        editText.filters =
//                            arrayOf<InputFilter>(InputFilter.LengthFilter(50))
//
//                        if (rowData.get(header.field_id)
//                                .equals("null") || rowData.get(header.field_id) == null
//                        )
//                            editText.setText("")
//                        else editText.setText(rowData.get(header.field_id)!!)
//
//                    } //TODO
//
//                    else if ((header.field_id.equals("cost_price") || header.field_id.equals("sell_price")) || header.field_type == Constants.PRICE
//                    ) {
//                        editText.setOnLongClickListener(object : View.OnLongClickListener {
//                            override fun onLongClick(v: View?): Boolean {
//                                //  Do Something or Don't
//                                return true
//                            }
//                        })
//                        editText.setPadding(
//                            CommonMethods.dpToPx(8, requireContext()),
//                            0,
//                            CommonMethods.dpToPx(2, requireContext()),
//                            0
//                        )
//                        editText.setCompoundDrawablesWithIntrinsicBounds(
//                            R.drawable.doller_icon,
//                            0,
//                            0,
//                            0
//                        )
//                        editText.inputType = InputType.TYPE_CLASS_NUMBER
//                        editText.keyListener = DigitsKeyListener.getInstance(null, false, true)
//                        editText.filters = arrayOf<InputFilter>(
//                            InputFilter.LengthFilter(7),
//                            InventoryFragment.DecimalDigitsInputFilter(2)
//                        )
////                        editText.setInputType(InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE)
//                        editText.hint = getString(R.string.enter) //hint
//                    } else if (header.field_id.equals("sell_price_inc_gst")) {
//                        editText.setOnLongClickListener(object : View.OnLongClickListener {
//                            override fun onLongClick(v: View?): Boolean {
//                                //  Do Something or Don't
//                                return true
//                            }
//                        })
//                        editText.setPadding(
//                            CommonMethods.dpToPx(8, requireContext()),
//                            0,
//                            CommonMethods.dpToPx(2, requireContext()),
//                            0
//                        )
//                        editText.setCompoundDrawablesWithIntrinsicBounds(
//                            R.drawable.doller_icon,
//                            0,
//                            0,
//                            0
//                        )
//                        editText.inputType = InputType.TYPE_CLASS_NUMBER
//                        editText.keyListener =
//                            DigitsKeyListener.getInstance("0123456789")
//                        editText.isFocusable = false
//                        editText.hint = getString(R.string.enter) //hint
//                    } else if (header.field_id.equals("margin")) {
//                        editText.setOnLongClickListener(object : View.OnLongClickListener {
//                            override fun onLongClick(v: View?): Boolean {
//                                //  Do Something or Don't
//                                return true
//                            }
//                        })
//                        editText.setPadding(
//                            CommonMethods.dpToPx(8, requireContext()),
//                            0,
//                            CommonMethods.dpToPx(2, requireContext()),
//                            0
//                        )
//                        editText.setCompoundDrawablesWithIntrinsicBounds(
//                            0,
//                            0,
//                            R.drawable.percentage_icon,
//                            0
//                        )
//                        editText.inputType = InputType.TYPE_CLASS_NUMBER
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                            editText.keyListener = DigitsKeyListener.getInstance(null, false, true)
//                        } else
//                            editText.keyListener = DigitsKeyListener.getInstance(false, true)
//
//                        editText.filters = arrayOf<InputFilter>(
//                            InputFilter.LengthFilter(6)
//                        )
//                        editText.hint = getString(R.string.enter) //hint
//
//                    } else if (headerList[i].field_type == Constants.NUMBER)  //on type is number opening number keyboard
//                    {
//                        editText.setOnLongClickListener(object : View.OnLongClickListener {
//                            override fun onLongClick(v: View?): Boolean {
//                                //  Do Something or Don't
//                                return true
//                            }
//                        })
//                        editText.inputType = InputType.TYPE_CLASS_NUMBER
//
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                            editText.keyListener = DigitsKeyListener.getInstance(null, true, true)
//                        } else
//                            editText.keyListener = DigitsKeyListener.getInstance(true, true)
//
//                        editText.filters = arrayOf<InputFilter>(
//                            InputFilter.LengthFilter(6)
//                        )
//                        editText.hint = getString(R.string.enter)  //hint
//                    }
//                    if (header.field_id.equals("notes")) {
//                        editText.onFocusChangeListener =
//                            OnFocusChangeListener { v, hasFocus ->
//                                if (hasFocus) {
//                                    tvProductEditing.text = rowData.get("product")
//                                    tvColumnNo.text = headerList[i].field_name_to_display
//                                    ivProduct.visibility=View.VISIBLE
//                                    var gd = ivProduct.background as GradientDrawable
//                                    if (rowData.containsKey("color"))
//                                        gd.setColor(
//                                            rowData.get("color")!!.toColorInt()
//                                        )
//                                    else
//                                        gd.setColor(
//                                            ContextCompat.getColor(
//                                                requireContext(),
//                                                R.color.white
//                                            )
//                                        )
//                                    gd.setStroke(
//                                        2,
//                                        ContextCompat.getColor(
//                                            requireContext(),
//                                            R.color.primaryTextColor
//                                        )
//                                    ) //
//                                } else {
//                                    tvProductEditing.text = ""
//                                    tvColumnNo.text = ""
//                                    ivProduct.visibility=View.GONE
//
//                                }
//                            }
//                        editText.addTextChangedListener(object : TextWatcher {
//                            override fun afterTextChanged(s: Editable?) {
////                                if (rowData.get("order_product_id") != null)
////                                    editedValues.set(rowNumber, true)
//                                rowData.set(
//                                    headerList[i].field_id,
//                                    editText.text.toString().trim()
//                                )
//                                if (rowNumber == rowEdited && headerList[i].field_id == fieldEdited) {
//                                    rowEdited = -1
//                                    fieldEdited = ""
//
//                                } else if (rowAdded != displayingRowNumber + 2) {
//                                    Log.i("addRow", "tosend $rowAdded ${displayingRowNumber + 2}")
//                                    Log.i("rowData", " $rowData")
////                                    tvProductEditing.text=rowData.get("product")
////                                    tvColumnNo.text=headerList[i].field_id
//                                    editStringRow(rowData, headerList[i].field_id, s.toString())
//                                }
//                            }
//
//                            override fun beforeTextChanged(
//                                s: CharSequence?,
//                                start: Int,
//                                count: Int,
//                                after: Int
//                            ) {
//
//                            }
//
//                            override fun onTextChanged(
//                                s: CharSequence?,
//                                start: Int,
//                                before: Int,
//                                count: Int
//                            ) {
//
//                            }
//
//                        })
//
//                    } else if (header.field_id.equals("supplier")) {
//                        editText.onFocusChangeListener =
//                            OnFocusChangeListener { v, hasFocus ->
//                                if (hasFocus) {
//                                    tvProductEditing.text = rowData.get("product")
//                                    tvColumnNo.text = headerList[i].field_name_to_display
//                                    ivProduct.visibility=View.VISIBLE
//                                    var gd = ivProduct.background as GradientDrawable
//                                    if (rowData.containsKey("color"))
//                                        gd.setColor(
//                                            rowData.get("color")!!.toColorInt()
//                                        )
//                                    else
//                                        gd.setColor(
//                                            ContextCompat.getColor(
//                                                requireContext(),
//                                                R.color.white
//                                            )
//                                        )
//                                    gd.setStroke(
//                                        2,
//                                        ContextCompat.getColor(
//                                            requireContext(),
//                                            R.color.primaryTextColor
//                                        )
//                                    ) //
//                                } else {
//                                    tvProductEditing.text = ""
//                                    tvColumnNo.text = ""
//                                    ivProduct.visibility=View.GONE
//                                }
//                            }
//                        editText.addTextChangedListener(object : TextWatcher {
//                            override fun afterTextChanged(s: Editable?) {
//                                if (!socketListenSupplier) {
//                                    if (s.toString().trim().length > 0 && !isPopUpShown) {
////                                  keyword=s.toString().trim()
//                                        rowNumberForSet = rowNumber
//
//                                        if (allRowsData[rowNumberForSet!!].containsKey("order_product_id") && allRowsData[rowNumberForSet!!].get(
//                                                "order_product_id"
//                                            ) != "" && allRowsData[rowNumberForSet!!].containsKey("supplier") && allRowsData[rowNumberForSet!!].get(
//                                                "supplier"
//                                            ) != ""
//                                        ) {
//                                            val editedProduct = JsonObject().apply {
//                                                addProperty("name", "")
//                                                addProperty(
//                                                    "order_product_id",
//                                                    allRowsData[rowNumberForSet!!].get("order_product_id")
//                                                )
//                                                addProperty(
//                                                    "product_id",
//                                                    allRowsData[rowNumberForSet!!].get("product_id")
//                                                )
//                                                addProperty("supplier", "")
//                                            }
//                                            val toSend = JsonObject().apply {
//                                                addProperty("order_id", orderId)
//                                                add("editProducts", JsonArray().apply {
//                                                    add(editedProduct)
//                                                })
//                                                addProperty(
//                                                    "identifier",
//                                                    System.currentTimeMillis().toString()
//                                                )
//                                            }
//                                            Log.i("addRow", "tosend " + Gson().toJson(toSend))
//                                            mSocket.emit("editOrder", toSend)
//                                        }
//
//
//                                        allRowsData[rowNumber].set(
//                                            "supplier",
//                                            ""
//                                        )
//                                        searchSupplierByKeyword(
//                                            s.toString().trim(),
//                                            editText,
//                                            rowNumber
//                                        )
//                                    } else {
//                                        rowNumberForSet = rowNumber
//                                        isPopUpShown = false
//                                        if (listPopUpSupplier != null)
//                                            listPopUpSupplier!!.dismiss()
////                                serachKeyword = ""
////                                searchByKeyword(serachKeyword,filterdListing)
//                                        if (allRowsData[rowNumberForSet!!].containsKey("order_product_id") && allRowsData[rowNumberForSet!!].get(
//                                                "order_product_id"
//                                            ) != "" && allRowsData[rowNumberForSet!!].containsKey("supplier") && allRowsData[rowNumberForSet!!].get(
//                                                "supplier"
//                                            ) != ""
//                                        ) {
//                                            val editedProduct = JsonObject().apply {
//                                                addProperty("name", "")
//                                                addProperty(
//                                                    "order_product_id",
//                                                    allRowsData[rowNumberForSet!!].get("order_product_id")
//                                                )
//                                                addProperty(
//                                                    "product_id",
//                                                    allRowsData[rowNumberForSet!!].get("product_id")
//                                                )
//                                                addProperty("supplier", "")
//                                            }
//                                            val toSend = JsonObject().apply {
//                                                addProperty("order_id", orderId)
//                                                add("editProducts", JsonArray().apply {
//                                                    add(editedProduct)
//                                                })
//                                                addProperty(
//                                                    "identifier",
//                                                    System.currentTimeMillis().toString()
//                                                )
//                                            }
//                                            Log.i("addRow", "tosend " + Gson().toJson(toSend))
//                                            mSocket.emit("editOrder", toSend)
//                                        }
//                                        allRowsData[rowNumber].set(
//                                            "supplier",
//                                            ""
//                                        )
//                                    }
//                                }
//                            }
//
//                            override fun beforeTextChanged(
//                                s: CharSequence?,
//                                start: Int,
//                                count: Int,
//                                after: Int
//                            ) {
//                            }
//
//                            override fun onTextChanged(
//                                s: CharSequence?,
//                                start: Int,
//                                before: Int,
//                                count: Int
//                            ) {
//                            }
//
//                        })
//                    } else if (!header.field_id.equals("color")) {
//
//                        editText.onFocusChangeListener =
//                            OnFocusChangeListener { v, hasFocus ->
//                                if (hasFocus) {
//                                    tvProductEditing.text = rowData.get("product")
//                                    tvColumnNo.text = headerList[i].field_name_to_display
//                                    ivProduct.visibility=View.VISIBLE
//                                    var gd = ivProduct.background as GradientDrawable
//                                    if (rowData.containsKey("color"))
//                                        gd.setColor(
//                                            rowData.get("color")!!.toColorInt()
//                                        )
//                                    else
//                                        gd.setColor(
//                                            ContextCompat.getColor(
//                                                requireContext(),
//                                                R.color.white
//                                            )
//                                        )
//                                    gd.setStroke(
//                                        2,
//                                        ContextCompat.getColor(
//                                            requireContext(),
//                                            R.color.primaryTextColor
//                                        )
//                                    ) //
//                                } else {
//                                    tvProductEditing.text = ""
//                                    tvColumnNo.text = ""
//                                    ivProduct.visibility=View.GONE
//                                }
//                            }
//                        editText.addTextChangedListener(object : TextWatcher {
//                            override fun afterTextChanged(s: Editable?) {
////                                tvProductEditing.text=rowData.get("product")
////                                tvColumnNo.text=headerList[i].field_name_to_display
//                                editText.onFocusChangeListener =
//                                    OnFocusChangeListener { v, hasFocus ->
//                                        var s = editText.text.toString().trim()
//                                        if (hasFocus) {
//
//                                        } else {
//                                            if (!s.equals(
//                                                    rowData.get(header.field_id)
//                                                        .toString()
//                                                )
//                                            ) {
//                                                val p: Pattern = Pattern.compile(
//                                                    "[^0-9 ]",
//                                                    Pattern.CASE_INSENSITIVE
//                                                )
//
//                                                rowData.set(
//                                                    headerList[i].field_id,
//                                                    editText.text.toString().trim()
//                                                )
//                                                if (rowNumber == rowEdited && headerList[i].field_id == fieldEdited) {
//                                                    rowEdited = -1
//                                                    fieldEdited = ""
//
//                                                } else if ((header.field_type == Constants.NUMBER || header.field_type == Constants.PRICE) && rowAdded != displayingRowNumber + 2
//                                                ) {
//                                                    Log.i(
//                                                        "addRow",
//                                                        "tosend $rowAdded ${displayingRowNumber + 2}"
//                                                    )
//                                                    var amount = ""
//                                                    var df = DecimalFormat("0.00")
//                                                    if (header.field_type == Constants.PRICE)
//                                                        amount = df.format(s.toString().toDouble())
////                                                .toDouble()
//                                                    //TODO
//                                                    if (s.toString() != "") {
//                                                        if (amount == "")
//                                                            editNumberRow(
//                                                                rowData,
//                                                                headerList[i].field_id,
//                                                                s.toString()
//                                                            )
//                                                        else {
//                                                            editText.filters =
//                                                                arrayOf<InputFilter>()
//                                                            editText.setText(amount)
//                                                            editText.filters = arrayOf<InputFilter>(
//                                                                InputFilter.LengthFilter(7),
//                                                                InventoryFragment.DecimalDigitsInputFilter(
//                                                                    2
//                                                                )
//                                                            )
//                                                            editNumberRow(
//                                                                rowData,
//                                                                headerList[i].field_id,
//                                                                amount
//                                                            )
//                                                        }
//                                                    } else
//                                                        editNumberRow(
//                                                            rowData,
//                                                            headerList[i].field_id,
//                                                            ""
//                                                        )
//                                                } else if (rowAdded != displayingRowNumber + 2) {
//                                                    Log.i(
//                                                        "addRow",
//                                                        "tosend $rowAdded ${displayingRowNumber + 2}"
//                                                    )
//                                                    editStringRow(
//                                                        rowData,
//                                                        headerList[i].field_id,
//                                                        s.toString()
//                                                    )
//                                                }
//
//                                                if (header.field_type == Constants.NUMBER) {
//                                                    if (rowData.get(header.field_id)
//                                                            .toString()
//                                                            .isNotEmpty()
//                                                    ) {
//                                                        editText.keyListener =
//                                                            DigitsKeyListener.getInstance(
//                                                                null,
//                                                                false,
//                                                                true
//                                                            );
//
//                                                    }
//                                                }
//
//                                                if (header.field_id.equals("margin") || header.field_id.equals(
//                                                        "cost_price"
//                                                    )
//                                                ) {
//                                                    if (rowData.get("margin") != null) {
//                                                        var sellPriceText = 0.0
//                                                        if (rowData.get("cost_price").toString()
//                                                                .isNotEmpty() && rowData.get("margin")
//                                                                .toString()
//                                                                .isNotEmpty()
//                                                        ) {
//                                                            var df = DecimalFormat("0.00")
//                                                            val sellPrice =
//                                                                rowData.get("cost_price")!!
//                                                                    .toFloat() * ((100 + rowData.get(
//                                                                    "margin"
//                                                                )!!
//                                                                    .toFloat()) / 100)
//                                                            val tableRow =
//                                                                createTableLayout.tableD!!.getChildAt(
//                                                                    displayingRowNumber + 1
//                                                                ) as TableRow
//                                                            val etSellPrice =
//                                                                tableRow.getChildAt(numOfSellPrice) as EditText
////
//                                                            etSellPrice.filters =
//                                                                arrayOf<InputFilter>()
//                                                            etSellPrice.setText(df.format(sellPrice))
//                                                            sellPriceText =
//                                                                df.format(sellPrice).toDouble()
//
//                                                            editNumberRow(
//                                                                rowData,
//                                                                "sell_price",
//                                                                df.format(sellPrice)
//                                                            )
//                                                            if (sellPriceText != 0.0) {
//                                                                val tableRow =
//                                                                    createTableLayout.tableD!!.getChildAt(
//                                                                        displayingRowNumber + 1
//                                                                    ) as TableRow
//                                                                val etSellPriceIncGst =
//                                                                    tableRow.getChildAt(
//                                                                        numOfSellPriceIncGst
//                                                                    ) as EditText
//                                                                val sellPriceIncGst =
//                                                                    sellPriceText.toFloat() * 1.1
//                                                                etSellPriceIncGst.setText(
//                                                                    df.format(
//                                                                        sellPriceIncGst
//                                                                    )
//                                                                )
//                                                                editNumberRow(
//                                                                    rowData,
//                                                                    "sell_price_inc_gst",
//                                                                    df.format(sellPriceIncGst)
//                                                                )
//                                                            } else {
//                                                                editNumberRow(
//                                                                    rowData,
//                                                                    "sell_price_inc_gst",
//                                                                    ""
//                                                                )
//                                                            }
//                                                        }
//                                                    }
//                                                }
//                                                if (header.field_id.equals("sell_price")) {
//                                                    val tableRow =
//                                                        createTableLayout.tableD!!.getChildAt(
//                                                            displayingRowNumber + 1
//                                                        ) as TableRow
//                                                    val etSellPrice =
//                                                        tableRow.getChildAt(numOfSellPrice) as EditText
//                                                    etSellPrice.filters = arrayOf<InputFilter>(
//                                                        InputFilter.LengthFilter(7),
//                                                        InventoryFragment.DecimalDigitsInputFilter(2)
//                                                    )
//                                                }
//                                                //for getting sell price with gst
//                                                if (header.field_id.equals("sell_price")) {
//                                                    val tableRow =
//                                                        createTableLayout.tableD!!.getChildAt(
//                                                            displayingRowNumber + 1
//                                                        ) as TableRow
//                                                    val etSellPriceIncGst =
//                                                        tableRow.getChildAt(numOfSellPriceIncGst) as EditText
//                                                    if (rowData.get("sell_price").toString()
//                                                            .isNotEmpty()
//                                                    ) {
//
//                                                        val sellPriceIncGst =
//                                                            rowData.get("sell_price")!!
//                                                                .toFloat() * 1.1
//                                                        var df = DecimalFormat("0.00")
//                                                        etSellPriceIncGst.setText(
//                                                            df.format(
//                                                                sellPriceIncGst
//                                                            )
//                                                        )
//                                                        etSellPriceIncGst.isFocusable = false
//                                                        editNumberRow(
//                                                            rowData,
//                                                            "sell_price_inc_gst",
//                                                            df.format(sellPriceIncGst)
//                                                        )
//                                                    } else {
//                                                        etSellPriceIncGst.setText("")
//                                                        etSellPriceIncGst.isFocusable = false
//                                                        editNumberRow(
//                                                            rowData,
//                                                            "sell_price_inc_gst",
//                                                            ""
//                                                        )
//                                                    }
//                                                }
//                                            }
//
//                                        }
//                                    }
//                            }
//
//                            override fun beforeTextChanged(
//                                s: CharSequence?,
//                                start: Int,
//                                count: Int,
//                                after: Int
//                            ) {
//
//                            }
//
//                            override fun onTextChanged(
//                                s: CharSequence?,
//                                start: Int,
//                                before: Int,
//                                count: Int
//                            ) {
//
//                            }
//
//                        })
//                    }
//                    tableRow.addView(editText)
//                }
//            }
//
//        }
//        activity!!.runOnUiThread {
////            createTableLayout.tableC!!.addView(tableRowIstCol)
//            createTableLayout.tableD!!.addView(tableRow)
//        }
//
//    }
//
//    private fun editBooleanRow(rowData: HashMap<String, String>, fieldId: String, number: Boolean) {
//        if (!rowData.get("qty_purchase")!!
//                .isEmpty() || !rowData.get("qty_required")!!
//                .isEmpty() || !rowData.get("qty_received")!!.isEmpty()
//        ) {
//            val editedProduct = JsonObject().apply {
//                addProperty(
//                    "order_product_id",
//                    rowData.get("order_product_id")
//                )
//                addProperty("product_id", rowData.get("product_id"))
//                addProperty(fieldId, number)
//            }
//            val toSend = JsonObject().apply {
//                addProperty("order_id", orderId)
//                add("editProducts", JsonArray().apply {
//                    add(editedProduct)
//                })
//                addProperty("identifier", System.currentTimeMillis().toString())
//            }
//            Log.i("addRow", "tosend " + Gson().toJson(toSend))
//            mSocket.emit("editOrder", toSend)
//        } else {
//            if (rowData.containsKey("order_product_id")) {
//                val array = JSONArray()
//                array.put(rowData.get("order_product_id"))
//                val jsonObject = JSONObject()
//                try {
//                    jsonObject.put("order_id", orderId)
//                    jsonObject.put("identifier", System.currentTimeMillis().toString())
//                    jsonObject.put("deleteProducts", array)
//                    Log.i("deleteRow", "tosend " + Gson().toJson(jsonObject))
//                    mSocket.emit("deleteOrder", jsonObject)
//                    rowData.remove("order_product_id")
//                } catch (e: JSONException) {
//                    e.printStackTrace()
//                }
//            }
//        }
//    }
//
//    private fun editNumberRow(rowData: HashMap<String, String>, fieldId: String, flag: String) {
//        if (!rowData.get("qty_purchase")!!
//                .isEmpty() || !rowData.get("qty_required")!!
//                .isEmpty() || !rowData.get("qty_received")!!.isEmpty()
//        ) {
//            if (rowData.containsKey("order_product_id")) {
//                val editedProduct = JsonObject().apply {
//                    addProperty(
//                        "order_product_id",
//                        rowData.get("order_product_id")
//                    )
//                    addProperty("product_id", rowData.get("product_id"))
//                    if (flag == "")
//                        addProperty(fieldId, "")
//                    else
//                        addProperty(fieldId, flag)
//                }
//                val toSend = JsonObject().apply {
//                    addProperty("order_id", orderId)
//                    add("editProducts", JsonArray().apply {
//                        add(editedProduct)
//                        addProperty("identifier", System.currentTimeMillis().toString())
//                    })
//                }
//                Log.i("addRow", "tosend1 " + Gson().toJson(toSend))
//                mSocket.emit("editOrder", toSend)
//            } else {
//                if (!rowData.containsKey("name"))
//                    rowData.put("name", "")
//                if (!rowData.containsKey("supplier"))
//                    rowData.put("supplier", "")
//                rowData.put("isDuplicate", "false")
//                rowData.put("isAdded", "true")
//                var obj = JSONObject(rowData as Map<*, *>)
//                val array = JSONArray("[" + obj.toString() + "]")
//                val jsonObject = JSONObject()
//                try {
//                    jsonObject.put("order_id", orderId)
//                    jsonObject.put("identifier", System.currentTimeMillis().toString())
//                    identifierList.add(jsonObject.getString("identifier"))
//                    jsonObject.put("Product", array)
//                    Log.i("addRow", "tosend2 " + Gson().toJson(jsonObject))
//                    mSocket.emit("addOrder", jsonObject)
//                } catch (e: JSONException) {
//                    e.printStackTrace()
//                }
//            }
//        } else {
//            if (rowData.containsKey("order_product_id")) {
//                val array = JSONArray()
//                array.put(rowData.get("order_product_id"))
//                val jsonObject = JSONObject()
//                try {
//                    jsonObject.put("order_id", orderId)
//                    jsonObject.put("identifier", System.currentTimeMillis().toString())
//                    jsonObject.put("deleteProducts", array)
//                    Log.i("deleteRow", "tosend " + Gson().toJson(jsonObject))
//                    mSocket.emit("deleteOrder", jsonObject)
////                allRowsData[i].remove("order_product_id")
//                    rowData.remove("order_product_id")
//                } catch (e: JSONException) {
//                    e.printStackTrace()
//                }
//            }
//        }
//    }
//
//    private fun duplicateRow(rowData: HashMap<String, String>) {
//        if (!rowData.get("qty_purchase")!!
//                .isEmpty() || !rowData.get("qty_required")!!
//                .isEmpty() || !rowData.get("qty_received")!!.isEmpty()
//        ) {
//            if (!rowData.containsKey("name"))
//                rowData.put("name", "")
//            if (!rowData.containsKey("supplier"))
//                rowData.put("supplier", "")
//            if (rowData.containsKey("isAdded"))
//                rowData.remove("isAdded")
//            rowData.set("isDuplicate", "true")
//            var obj = JSONObject(rowData as Map<*, *>)
//            val array = JSONArray("[" + obj.toString() + "]")
//            val jsonObject = JSONObject()
//            try {
//                jsonObject.put("order_id", orderId)
//                jsonObject.put("identifier", System.currentTimeMillis().toString())
////                identifier = jsonObject.getString("identifier")
//                identifierList.add(jsonObject.getString("identifier"))
//                jsonObject.put("Product", array)
////                    jsonObject.put("Products", rowData)
//                Log.i("addRow", "tosend " + Gson().toJson(jsonObject))
//                mSocket.emit("addOrder", jsonObject)
//            } catch (e: JSONException) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    private fun editStringRow(rowData: HashMap<String, String>, fieldId: String, text: String) {
//        if (!rowData.get("qty_purchase")!!
//                .isEmpty() || !rowData.get("qty_required")!!
//                .isEmpty() || !rowData.get("qty_received")!!.isEmpty()
//        ) {
//            val editedProduct = JsonObject().apply {
//                addProperty(
//                    "order_product_id",
//                    rowData.get("order_product_id")
//                )
//                addProperty("product_id", rowData.get("product_id"))
//                addProperty(fieldId, text)
//            }
//            val toSend = JsonObject().apply {
//                addProperty("order_id", orderId)
//                add("editProducts", JsonArray().apply {
//                    add(editedProduct)
//                })
//                addProperty("identifier", System.currentTimeMillis().toString())
//            }
//            Log.i("editRow", "tosend " + Gson().toJson(toSend))
//            mSocket.emit("editOrder", toSend)
//        }
//    }
//
//    private fun setWidth(view: View, fieldWidth: Int) {
//        val layoutParams = view.layoutParams
//        layoutParams.width =
//            CommonMethods.dpToPx(fieldWidth, requireContext())
//        view.layoutParams = layoutParams
//    }
//
//    fun setListPopupWindowForView(
//        editText: EditText,
//        array: List<String>,
//        rowNumber: Int, displayingRowNumber: Int,
//        type: String, products: List<Product>
//    ): ListPopupWindow {
//        val listPopupWindow = ListPopupWindow(requireContext())
//        if (type.equals("color"))
//            listPopupWindow.setAdapter(object : ArrayAdapter<Any?>(
//                requireContext(),
//                R.layout.list_popup_item,
//                array
//            ) {
//                override fun getView(
//                    position: Int,
//                    convertView: View?,
//                    parent: ViewGroup
//                ): View {
//                    val row = super.getView(position, convertView, parent)
//                    Log.d("position", position.toString())
//                    row.setBackgroundColor(Color.parseColor(hashMapColors.get(array[position])))
//                    return row
//                }
//            })
//        else listPopupWindow.setAdapter(
//            ArrayAdapter<Any?>(
//                requireContext(),
//                R.layout.list_popup_item,
//                array
//            )
//        )
//        listPopupWindow.anchorView = editText
//        listPopupWindow.isModal = true
//        listPopupWindow.setOnItemClickListener { adapterView, view, pos, l ->
//            try {
//                editText.setText(array[pos])
//            } catch (e: IndexOutOfBoundsException) {
//                Log.i("error", e.message.toString())
//            }
//            when (type) {
//                "color" -> {
//                    allRowsData[rowNumber].set(
//                        "color",
//                        hashMapColors.get(array[pos]).toString()
//                    )
//
//                    val tableRow =
//                        createTableLayout.tableD!!.getChildAt(displayingRowNumber) as TableRow
////                    val tableRowIstCol =
////                        createTableLayout.tableC!!.getChildAt(displayingRowNumber) as TableRow
//                    tableRow.setBackgroundColor(Color.parseColor(hashMapColors.get(array[pos])))
////                    tableRowIstCol.setBackgroundColor(Color.parseColor(hashMapColors.get(array[pos])))
//                    val editedProduct = JsonObject().apply {
//                        addProperty(
//                            "order_product_id",
//                            allRowsData[rowNumber].get("order_product_id")
//                        )
//                        addProperty("product_id", allRowsData[rowNumber].get("product_id"))
//                        addProperty("color", hashMapColors.get(array[pos]))
//                    }
//                    val toSend = JsonObject().apply {
//                        addProperty("order_id", orderId)
//                        add("editProducts", JsonArray().apply {
//                            add(editedProduct)
//                        })
//                        addProperty("identifier", System.currentTimeMillis().toString())
//                    }
//                    Log.i("addRow", "tosend " + Gson().toJson(toSend))
//                    mSocket.emit("editOrder", toSend)
//                }
//
//            }
//            listPopupWindow.dismiss()
//        }
//        return listPopupWindow
//    }
//
//
//    fun getCategoryListing() {
//        if (!CommonMethods.isNetworkConnected(requireContext()))
//            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
//        else {
//            CommonMethods.showProgressDialog(requireContext())
//            RestClient.get().getCategories()
//                .enqueue(object : Callback<PojoCategoryList> {
//                    override fun onFailure(
//                        call: Call<PojoCategoryList>,
//                        t: Throwable
//                    ) {
//                        CommonMethods.dismissProgressDialog()
//                        Log.d("failure ", t.message.toString())
//                        CommonMethods.showToastMessage(
//                            requireContext(),
//                            getString(R.string.timeOutMsg)
//                        )
//                    }
//
//                    override fun onResponse(
//                        call: Call<PojoCategoryList>,
//                        response: Response<PojoCategoryList>
//                    ) {
//                        //  CommonMethods.dismissProgressDialog()
//                        Log.d("code", response.code().toString())
//                        if (response.body() != null && response.isSuccessful) {
//                            arrayList.clear()
//                            arrayList.addAll(response.body()!!)
//                            if (arrayList.size == 0) {
//
//                                CommonMethods.showToastMessage(
//                                    requireContext(),
//                                    getString(R.string.plzAddCategory)
//                                )
//
//                            } else {
//                                radioGroup.setOnCheckedChangeListener { radioGroup, i ->
//                                    if (CommonMethods.isNetworkConnected(requireContext())) {
//                                        CommonMethods.showProgressDialog(requireContext())
//                                        categorySelected = radioGroup.checkedRadioButtonId
//                                        getCategoryProducts(categorySelected)
//                                    }
//                                }
//                                for (category in arrayList) {
//                                    val radioButton = LayoutInflater.from(requireContext())
//                                        .inflate(
//                                            R.layout.item_radio_category,
//                                            radioGroup,
//                                            false
//                                        ) as RadioButton
//                                    radioButton.setText(category.name)
//                                    radioButton.id = category.id
//                                    if (categorySelected == category.id)
//                                        radioButton.isChecked = true
//                                    radioGroup.addView(radioButton)
//                                }
//                                if (products.size() > 0) {
//                                    Log.i("productAt0", Gson().toJson(products[0]))
//                                }
//                            }
//                        } else {
//                            CommonMethods.showErrorMessage(
//                                context!!,
//                                response.errorBody()!!,
//                                response.code().toString(),
//                                requireActivity(),
//                                requireFragmentManager()
//                            )
//                        }
//                    }
//                })
//        }
//    }
//
//    fun getCategoryProducts(categoryId: Int) {
//        if (!CommonMethods.isNetworkConnected(requireContext()))
//            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
//        else {
//            // CommonMethods.showProgressDialog(requireContext())
//            RestClient.get().getProducts(categoryId)
//                .enqueue(object : Callback<NewProductsResponse> {
//                    override fun onFailure(
//                        call: Call<NewProductsResponse>,
//                        t: Throwable
//                    ) {
//                        CommonMethods.dismissProgressDialog()
//                        CommonMethods.showToastMessage(
//                            requireContext(),
//                            getString(R.string.timeOutMsg)
//                        )
//                        Log.d("failure", t.message.toString())
//                    }
//
//                    override fun onResponse(
//                        call: Call<NewProductsResponse>,
//                        response: Response<NewProductsResponse>
//                    ) {
//                        if (response.body() != null && response.isSuccessful) {
//                            categoriesGot.add(response.body()!!)
//                            visibleRowData.clear()
//                            var addRow = true
//                            val products = response.body()!!.products
//                            Log.d("allRowData", "$allRowsData")
//                            isEditedCountAdded = true
//                            for (product in products) {
//                                val productInAllProduct =
//                                    allProducts.find { it.id == product.id }
//                                if (productInAllProduct == null)
//                                    addRow = true
//                                else {
//                                    addRow = false
//                                }
//                                if (addRow) {
//                                    val hashmap = HashMap<String, String>().apply {
//                                        for (header in headerList)
//                                            if (header.field_type == Constants.BOOLEAN)
//                                                put(header.field_id, "false")
//                                            else if (header.field_id.equals("category")) {
//                                                //have to send categoryId in category for add
//                                                put(
//                                                    header.field_id,
//                                                    categoryId.toString()
//                                                )
//                                                put("category_id", categoryId.toString())
//                                            } else if (header.field_id.equals("product")) {
//                                                put(header.field_id, product.name)
//                                                put("product_id", product.id.toString())
//                                            } else if (header.field_id.equals("qty_in_stock"))
//                                                put(
//                                                    header.field_id,
//                                                    product.qty_in_stock.toString()
//                                                )
//                                            else if (header.field_id.equals("units"))
//                                                put(header.field_id, product.units.toString())
//                                            else put(header.field_id, "")
//                                    }
//                                    allRowsData.add(hashmap)
//                                    allProducts.add(product)
//                                }
//                            }
//                            visibleRowData.add(HashMap<String, String>())
//                            for (i in 0..allRowsData.size - 1) {
//                                val productInAllProduct =
//                                    allRowsData.find { it["category"] == categoryId.toString() }
//                                if (allRowsData[i]["category"] == categoryId.toString())
//                                    visibleRowData.add(allRowsData[i])
//                            }
//                            Log.d("visibleData", "$visibleRowData")
//                            Log.d("visibleData", "${visibleRowData.size}")
//                            displayProducts()
//
//                        } else {
//                            CommonMethods.showErrorMessage(
//                                context!!,
//                                response.errorBody()!!,
//                                response.code().toString(),
//                                requireActivity(),
//                                requireFragmentManager()
//                            )
//                        }
//                    }
//                })
//        }
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        if (listPopUpSupplier != null)
//            listPopUpSupplier!!.dismiss()
//        LocalBroadcastManager.getInstance(requireContext())
//            .unregisterReceiver(broadCastReceiverSupplierId)
//        mSocket.disconnect()
//        mSocket.off()
//    }
//
//    //search suppliers by keyword
//    fun searchSupplierByKeyword(keyword: String, editText: EditText, rowNumber: Int) {
//        if (!CommonMethods.isNetworkConnected(requireContext()))
//            CommonMethods.showToastMessage(
//                requireContext(),
//                getString(R.string.networkErrorMsg)
//            )
//        else {
////                CommonMethods.showProgressDialog(requireContext())
//            RestClient.get()
//                .searchSupplier(keyword)
//                .enqueue(object : Callback<List<Supplier>> {
//                    override fun onFailure(
//                        call: Call<List<Supplier>>,
//                        t: Throwable
//                    ) {
//                        CommonMethods.dismissProgressDialog()
//                        CommonMethods.showToastMessage(
//                            requireContext(),
//                            getString(R.string.timeOutMsg)
//                        )
//                        Log.d("failure ", t.message.toString())
//                    }
//
//                    override fun onResponse(
//                        call: Call<List<Supplier>>,
//                        response: Response<List<Supplier>>
//                    ) {
////                            CommonMethods.dismissProgressDialog()
//                        Log.d("code", response.code().toString())
//                        if (response.body() != null && response.isSuccessful) {
//                            var listPopupWindow: ListPopupWindow? = null
//                            searchSupplierList.clear()
//                            searchSupplierList.addAll(response.body()!!)
//                            if (listPopUpSupplier != null)
//                                listPopUpSupplier!!.dismiss()
//
//                            if (searchSupplierList.isNotEmpty()) {
//                                listPopUpSupplier = setListPopupWindowForSupplier(
//                                    editText,
//                                    searchSupplierList, rowNumber
//                                )
//                                if (listPopUpSupplier != null) {
//                                    editText.isEnabled = true
//                                    listPopUpSupplier!!.show()
//                                }
//                            }
//
//
//                            Log.d("supplierList", "${response.body()}")
//                        } else {
//                            CommonMethods.showErrorMessage(
//                                context!!,
//                                response.errorBody()!!,
//                                response.code().toString(),
//                                requireActivity(),
//                                requireFragmentManager()
//                            )
//                        }
//                    }
//                })
//        }
//    }
//
//    fun setListPopupWindowForSupplier(
//        editText: EditText,
//        array: List<Supplier>,
//        rowNumber: Int
//    ): ListPopupWindow? {
//        if (isAdded) {
//            if (listPopUpSupplier == null)
//                listPopUpSupplier = ListPopupWindow(requireContext())
////        var names= mutableListOf<String>()
////        for(i in array.indices)
////            names.add(array[i].company_name)
//            val data: MutableList<HashMap<String?, Any?>> = ArrayList()
//            var map: HashMap<String?, Any?> = HashMap()
//            for (i in array.indices) {
//                map = HashMap()
//                map["CompanyName"] = array[i].company_name
//                map["SupplierName"] = array[i].name
//                data.add(map)
//            }
//
//            listPopUpSupplier!!.setAdapter(
//                SimpleAdapter(
//                    requireContext(),
//                    data,
//                    R.layout.supplier_company_list_item,
//                    arrayOf("CompanyName", "SupplierName"),
//                    intArrayOf(R.id.tvListPopUpText, R.id.tvListPopUpSupplier)
//                )
//            )
////        listPopUpSupplier!!.setAdapter(
////            ArrayAdapter<Any?>(
////                requireContext(),
////                R.layout.list_popup_item,
////                names as List<Any?>
////            )
////        )
//            listPopUpSupplier!!.anchorView = editText
//            listPopUpSupplier!!.isModal = false
//            listPopUpSupplier!!.setOnItemClickListener { adapterView, view, pos, l ->
//                try {
//                    isPopUpShown = true
//                    editText.setText(array[pos].company_name)
//                    editText.setSelection(editText.length())
//                    allRowsData[rowNumber].set(
//                        "supplier",
//                        array[pos].id.toString()
//                    )
//                    if (allRowsData[rowNumberForSet!!].containsKey("order_product_id") && allRowsData[rowNumberForSet!!].get(
//                            "order_product_id"
//                        ) != ""
//                    ) {
//                        val editedProduct = JsonObject().apply {
//                            addProperty("name", array[pos].company_name)
//                            addProperty(
//                                "order_product_id",
//                                allRowsData[rowNumberForSet!!].get("order_product_id")
//                            )
//                            addProperty(
//                                "product_id",
//                                allRowsData[rowNumberForSet!!].get("product_id")
//                            )
//                            addProperty("supplier", array[pos].id.toString())
//                        }
//                        val toSend = JsonObject().apply {
//                            addProperty("order_id", orderId)
//                            add("editProducts", JsonArray().apply {
//                                add(editedProduct)
//                            })
//                            addProperty("identifier", System.currentTimeMillis().toString())
//                        }
//                        Log.i("addRow", "tosend " + Gson().toJson(toSend))
//                        mSocket.emit("editOrder", toSend)
//                    }
//
//                } catch (e: IndexOutOfBoundsException) {
//                    Log.i("error", e.message.toString())
//                }
//
//                listPopUpSupplier!!.dismiss()
//            }
//            return listPopUpSupplier!!
//        } else
//            return null
//    }
//}