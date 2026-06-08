package com.stockware.fragments


import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.Spanned
import android.text.TextWatcher
import android.text.method.DigitsKeyListener
import android.util.Log
import android.view.*
import android.view.View.OnFocusChangeListener
import android.view.inputmethod.InputMethodManager
import android.widget.*
import com.google.gson.Gson
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.common_toolbar.*
import kotlinx.android.synthetic.main.item_category_product.*
import kotlinx.android.synthetic.main.item_category_product.view.*
import kotlinx.android.synthetic.main.trial_table_layout.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.math.BigDecimal
import java.util.*
import kotlin.collections.HashMap
import kotlin.collections.set

import android.view.inputmethod.EditorInfo

import android.widget.TextView
import android.widget.TextView.OnEditorActionListener
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.dialog_clear_stock_popup.view.*
import kotlinx.android.synthetic.main.fragment_edit_profile.*
import kotlinx.android.synthetic.main.fragment_edit_unit.*


class InventoryTrial : BaseFragment(), TextWatcher {
    lateinit var alertDialog: AlertDialog
    var productsCount=0
    var rowCount=1

    var productListValues = mutableListOf<ProductInventory>()
    var productListValuesRow = mutableListOf<ProductWithRowNo>()
    var productRowCount = mutableListOf<ProductRowCount>()

    //    var editProducts = mutableListOf<Product>()
    var editProducts = mutableListOf<ProductInventory>()

    //    var newProducts = mutableListOf<Product>()
    var newProducts = mutableListOf<ProductInventory>()
    var deleteProductsIds = mutableListOf<Long>()
    private var isUpdateVisible = false
    var categoryIdProduct: Int? = null
    var categoryName: String? = null
    var arrayColors: List<String>? = null
    var arrayUnits: List<String>? = null

    var isUpdated=false
    var productListForDuplicacyCheck= mutableListOf<ProductInventory>()       //for filtering products

    //for now setting available
    private var isAvailable = 0


    override fun getLayout(): Int {
        return R.layout.fragment_inventory
    }

    override fun endMenuTextItemClicked() {
        etFocus.visibility = View.VISIBLE
        etFocus.requestFocus()
        etFocus.visibility = View.GONE
        Log.i("newProducts", Gson().toJson(newProducts))
        Log.i("delProducts", Gson().toJson(deleteProductsIds))
        Log.i("editProducts", Gson().toJson(editProducts))
        val product = newProducts.find { it.name == "" || it.units == "" }
        val editProduct = editProducts.find { it.name == "" || it.units == "" }
        Log.d("newproducts", newProducts.size.toString())

        if (product != null) {
            Log.d("here", "product")
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.productUnitsMandatory)
            )
            editProducts.clear()  //to confirm
        } else if (editProduct != null)
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.productUnitsMandatory)
            )
        else {

           Log.d("tableRows","${tlLayout1.childCount}")
            var tableRowCount=tlLayout1.childCount
            var nameList=mutableListOf<String>()
//            var index=0
            for(i in 0..tlLayout1.childCount-1){
                val row: TableRow = tlLayout1.getChildAt(i) as TableRow
//                index=i
                val firstText= (row.getChildAt(1) as TextView).text.toString().trim()
                nameList.add(firstText.toLowerCase())
            }
            Log.d("namesList","$nameList")
            var duplicateName = false
            var checkDuplicate=nameList.distinct()
            Log.d("namesList12","$checkDuplicate")
            if(nameList.size!=checkDuplicate.size)
                duplicateName=true
//            for(i in 0 until nameList.size){
//                val a = arrayOf("a", "a", "b", "c", "c")
//                val b = a.distinct()
//            }
//            var list= mutableListOf<ProductInventory>()
//            list.clear()
////            if(deleteProductsIds.size>0) {
////                for (i in 0 until productListForDuplicacyCheck.size) {
////                    //checking if it is in deleted list  not adding in product names
////                    if (!deleteProductsIds.contains(productListForDuplicacyCheck[i].id!!)) {
////                        list.add(productListForDuplicacyCheck[i])
////                    }
////                }
////            }
////        else
//            list.addAll(productListForDuplicacyCheck)
//            if (newProducts.size > 0) {
//                for (i in 0..newProducts.size - 1)
//                    list.add(newProducts[i])
//            }
//                if(editProducts.size>0) {
//                    for (i in 0..editProducts.size - 1)
//                    {
//                        list.add(editProducts[i])
//                    }
//                }
////            if(deleteProductsIds.size>0)
//Log.d("listSize","${list.size}")
//
//            //for checking duplicacy
//                var newList = mutableListOf<String>()
//                for (i in 0..list.size - 1) {
//                    if (list.size > 0) {
//                        if (newList.contains(list[i].name.toLowerCase())) {
//                            duplicateName = true
//                        } else
//                            newList.add(list[i].name.toLowerCase())
//                    }
//                    newList.add(list[i].name.toLowerCase())
//                }

            if (duplicateName)
                CommonMethods.showToastMessage(
                    requireContext(),
                    "Product's name can't be same"
                )

//        }
            else if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                CommonMethods.showProgressDialog(requireContext())
                Log.i("newProducts", Gson().toJson(newProducts))
                Log.i("delProducts", Gson().toJson(deleteProductsIds))
                Log.i("editProducts", Gson().toJson(editProducts))
                var newProductsToSend: MutableList<ProductInventory>? = newProducts
                if (newProducts.size == 0)
                    newProductsToSend = null
                var deleteProductsToSend: MutableList<Long>? = deleteProductsIds
                if (deleteProductsIds.size == 0)
                    deleteProductsToSend = null
                var editProductsToSend: MutableList<ProductInventory>? = editProducts
                if (editProducts.size == 0)
                    editProductsToSend = null

                val hashMap = HashMap<String, Any>()
                hashMap["category_id"] = categoryIdProduct!!
                if (newProductsToSend != null)
                    hashMap["addProducts"] = newProductsToSend
                if (editProductsToSend != null)
                    hashMap["editProducts"] = editProductsToSend
                if (deleteProductsToSend != null)
                    hashMap["deleteProducts"] = deleteProductsToSend
                RestClient.get().updateProducts(hashMap)
                    .enqueue(object : Callback<PojoMessageResponse> {
                        override fun onFailure(call: Call<PojoMessageResponse>, t: Throwable) {
                            Log.d("msg", t.message.toString())
                            CommonMethods.dismissProgressDialog()
                        }

                        override fun onResponse(
                            call: Call<PojoMessageResponse>,
                            response: Response<PojoMessageResponse>
                        ) {
                            Log.d("code", response.code().toString())
                            CommonMethods.dismissProgressDialog()
                            if (response.body() != null && response.isSuccessful) {

                                if (newProductsToSend != null && newProductsToSend.size > 0)
                                    isUpdated = true
                                if (newProductsToSend != null)
                                    newProductsToSend.clear()
                                if (editProductsToSend != null)
                                    editProductsToSend.clear()
                                if (deleteProductsToSend != null)
                                    deleteProductsToSend.clear()

                                isUpdateVisible = false
                                tvEnd.visibility = View.GONE
                                CommonMethods.showToastMessage(context!!, response.body()!!.message)
////                            tlLayout.removeViews(1, Math.max(0, tlLayout.getChildCount() - 1));
//                            tlLayout1.removeViews( Math.max(0, tlLayout1.getChildCount()))
                                tlLayout1.removeAllViews()
                                getProducts()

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

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        categoryName = requireArguments().getString("categoryName")
        setToolbar(categoryName!!, "", true)

        categoryIdProduct = requireArguments().getInt("category_id")

        arrayColors = resources.getStringArray(R.array.colors).asList()
//        arrayUnits = resources.getStringArray(R.array.unitsOrder).asList()

        tvAddNewProduct.visibility = View.VISIBLE

        getProducts()

        if(!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(),getString(R.string.networkErrorMsg))
        else
            RestClient.get().getUnits()
                .enqueue(object : Callback<List<PojoUnitsResponeItem>> {
                    override fun onFailure(
                        call: Call<List<PojoUnitsResponeItem>>,
                        t: Throwable
                    ) {
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
                        Log.d("failure ", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<List<PojoUnitsResponeItem>>,
                        response: Response<List<PojoUnitsResponeItem>>
                    ) {

                        Log.d("code", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {
                            Log.e("Success", Gson().toJson(response.body()))
                            // val arrayList = ArrayList<PojoUnitsResponeItem>()
                            val arrayunits = ArrayList<String>()
//                            arrayList.addAll(response.body()!!)
                            for(i in 0..response.body()!!.size-1){
                                arrayunits.add(response.body()!![i].unit)
                            }
                            arrayUnits = arrayunits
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


        scrollView.setOnTouchListener(object : View.OnTouchListener{
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                Log.d("herree","yes")
                if (etProductQty.hasFocus()) {
                    etProductQty.clearFocus()
                }
                return false
            }
        })
        tvClearStock.setOnClickListener {
showDialog(categoryName!!)
        }
        //adding New Products
        tvAddNewProduct.setOnClickListener {
//            setToolbar(categoryName!!, getString(R.string.update), true)
            if(productsCount==200)
                CommonMethods.showToastMessage(requireContext(),"You can not add more than 200 products in one category")
            else
            {
                addRow(null)
                scrollView.post {
                    scrollView.fullScroll(View.FOCUS_DOWN)
                }
            }
        }

    }
    private fun showDialog(categoryName: String) {
        val builder = AlertDialog.Builder(requireContext())
        val inflater =layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_clear_stock_popup, null)
        builder.setView(dialogView)
        alertDialog = builder.create()
        alertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialogView.tvDescription.text=getString(R.string.clearAllQtyText)+" "+categoryName+"?"
        dialogView.btnYes.setOnClickListener {
            alertDialog.dismiss()
            if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.networkErrorMsg)
            )
        else {
            CommonMethods.showProgressDialog(requireContext())
            val hashMap = HashMap<String, Any>()
            hashMap["category_id"] = categoryIdProduct!!
            RestClient.get().clearQtyStock(hashMap)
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
                        Log.d("code", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {

                            isUpdateVisible = false
                            tvEnd.visibility = View.GONE
                            CommonMethods.showToastMessage(context!!, response.body()!!.message)
////                            tlLayout.removeViews(1, Math.max(0, tlLayout.getChildCount() - 1));
//                            tlLayout1.removeViews( Math.max(0, tlLayout1.getChildCount()))
                            tlLayout1.removeAllViews()
                            getProducts()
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
        dialogView.btnNo.setOnClickListener {
            alertDialog.dismiss()

        }
        alertDialog.show()
    }
    fun getProducts(){
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().getProducts(categoryIdProduct!!)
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
                        CommonMethods.dismissProgressDialog()
                        if (response.body() != null && response.isSuccessful) {
                            productsCount=0
                            productListValues.clear()
                            productListForDuplicacyCheck.clear()

                            productListForDuplicacyCheck.addAll(response.body()!!.products)
//                            for(i in 0..response.body()!!.products.size-1)
//                                productNames.add(response.body()!!.products[i])
//
//                            Log.d("rows","$productRowCount")
                            if(response.body()!!.products.size>0)
                                tvClearStock.visibility=View.VISIBLE
                            else
                                tvClearStock.visibility=View.GONE


                            productListValues.addAll(response.body()!!.products)
                            productsCount=productListValues.size

                            if (productListValues.size == 0)
                                addRow(null)
                            else
                                addRows()
//                            if(productsCount==5)
//                                tvAddNewProduct.visibility=View.GONE
//                            else
//                                tvAddNewProduct.visibility=View.VISIBLE
                        } else {
                            CommonMethods.showErrorMessage(
                                context!!,
                                response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                            )
                        }
                    }
                })
        }
    }
    private fun addRow(product: ProductInventory?) {
        productsCount++
        var listPopupWindow: ListPopupWindow? = null

        val tableRow = LayoutInflater.from(context)
            .inflate(R.layout.item_category_product, tlLayout1, false)
        tableRow.etSrNo.text=(tlLayout1.getChildCount()+1).toString()
        tableRow.etProductQty.keyListener = DigitsKeyListener.getInstance(false,true)
//        tableRow.etProductQty.setOnKeyListener(GenericKeyEvent(1,tlLayout1.getChildCount()))
//        tableRow.etProductName.setOnKeyListener(GenericKeyEvent(0,tlLayout1.getChildCount()))
        EnterKeyListener((tableRow.etProductQty as EditText),1,tlLayout1.getChildCount())
        EnterKeyListener((tableRow.etProductName as EditText),0,tlLayout1.getChildCount())
//        (tableRow.etProductName as EditText).setOnEditorActionListener(OnEditorActionListener { v, actionId, event ->
//            if ((actionId == EditorInfo.IME_ACTION_NEXT )) {
//                //do something here.
//                Log.d("enterPress","yes")
//                true
//            }
//            false
//        })
        tableRow.etProductQty.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(6),DecimalDigitsInputFilter( 2))
        if (product != null) {
            tlLayout1.addView(tableRow.apply {
                etProductName.setText(product.name)
                etProductQty.setText((product.qty_in_stock).toString())
            })
        } else tlLayout1.addView(
            tableRow
        )

        val localIndex = System.currentTimeMillis()

        if (product != null)
            newProducts.add(
                ProductInventory(
                    localIndex,
                    product.name,
                    product.qty_in_stock,
                    product.units,
                    product.color,
                    product.available
                )
            )
        else
            newProducts.add(ProductInventory(localIndex, "", 0.0, "", "#ffffff", 0))
        tableRow.etProductName.onFocusChangeListener = OnFocusChangeListener { view, hasFocus ->
            if (!hasFocus) {
                Log.d("name", tableRow.etProductName.text.toString())
                for (i in 0..newProducts.size - 1) {
                    val product1 = newProducts[i]
                    if (product1.id == localIndex) {
                        newProducts.set(
                            i,
                            product1.apply { name = tableRow.etProductName.text.toString().trim() })
                        break
                    }
                }
            }
        }
        tableRow.etProductQty.onFocusChangeListener = OnFocusChangeListener { view, hasFocus ->
            if (!hasFocus) {
                Log.d("qty", view.etProductQty.text.toString())
                for (i in 0..newProducts.size - 1) {
                    val product1 = newProducts[i]
                    if (product1.id == localIndex) {
                        var quantity: Double? = null
                        try {
                            if(tableRow.etProductQty.text.toString().trim().isNotEmpty())
                            quantity = tableRow.etProductQty.text.toString().trim().toDouble()
                            else
                                quantity=0.0
                        } catch (e: NumberFormatException) {

                        }
                        newProducts.set(
                            i,
                            product1.apply {
                                qty_in_stock = quantity
                            })
                        break
                    }
                }
            }
        }

//        tableRow.checkbox.setOnCheckedChangeListener { compoundButton, isChecked ->
//            for (i in 0..newProducts.size - 1) {
//                val product1 = newProducts[i]
//                if (product1.id == localIndex) {
//                    newProducts.set(
//                        i,
//                        product1.apply {
//                            if (isChecked)
//                                available = 1
//                            else
//                                available = 0
//                        })
//                    break
//                }
//            }
//        }

        tableRow.tvColorItem.setOnClickListener {
            listPopupWindow = setListPopupWindowForView(
                tableRow.tvColorItem, arrayColors!!, "color"
            )
            if (listPopupWindow != null) {
                listPopupWindow!!.setOnItemClickListener { adapterView, view, pos, l ->
                    try {
                        tableRow.tvColorItem.text = (arrayColors!![pos])
                    } catch (e: IndexOutOfBoundsException) {
                        Log.i("error", e.message.toString())
                    }

                    for (i in 0..newProducts.size - 1) {
                        val product1 = newProducts[i]
                        if (product1.id == localIndex) {
                            var color: String? = null
                            try {
                                color = arrayColors!![pos]
                            } catch (e: NumberFormatException) {

                            }
                            newProducts.set(
                                i,
                                product1.apply {
                                    this.color = hashMapColors.get(color)!!
                                })
                            break
                        }
                    }
                    tableRow.setBackgroundColor(
                        Color.parseColor(
                            hashMapColors.get(
                                resources.getStringArray(
                                    R.array.colors
                                ).asList()[pos]
                            )
                        )
                    )


//                    if(isUpdated && tableRow.tvColorItem.text != "" )
//                    {
//                        if (!isUpdateVisible) {
//                            tvEnd.visibility = View.VISIBLE
//                            isUpdateVisible = true
//                            setToolbar(
//                                getString(R.string.coldDrinks),
//                                getString(R.string.update),
//                                true
//                            )
////                            editProducts.add(
////                                ProductInventory(
////                                    product.id,
////                                    tableRow.etProductName.text.toString().trim(),
////                                    tableRow.etProductQty.text.toString().trim().toInt(),
////                                    tableRow.tvUnits.text.toString().trim(),
////                                    tableRow.tvColorItem.text.toString().trim(),
////                                    isAvailable
////                                )
////                            )
//                        }
//                    }

                    listPopupWindow!!.dismiss()
                }
            }
            listPopupWindow!!.show()
        }


        tableRow.tvUnits.setOnClickListener {
            listPopupWindow = setListPopupWindowForView(
                tableRow.tvUnits, arrayUnits!!, "units"

            )
            if (listPopupWindow != null) {
                listPopupWindow!!.setOnItemClickListener { adapterView, view, pos, l ->
                    try {
                        tableRow.tvUnits.setText(arrayUnits!![pos])
                    } catch (e: IndexOutOfBoundsException) {
                        Log.i("error", e.message.toString())
                    }
                    for (i in 0..newProducts.size - 1) {
                        val product1 = newProducts[i]
                        if (product1.id == localIndex) {
                            var units: String? = null
                            try {
                                units = arrayUnits!![pos]
                            } catch (e: NumberFormatException) {

                            }
                            newProducts.set(
                                i,
                                product1.apply {
                                    this.units = units!!
                                })
                            break
                        }
                    }
                    listPopupWindow!!.dismiss()
                }
            }
            listPopupWindow!!.show()
        }

        tableRow.tvDelete.setOnClickListener {

//            etFocus.visibility = View.VISIBLE
//            etFocus.requestFocus()
//            etFocus.visibility = View.GONE


            productsCount--
            newProducts.remove(newProducts.find { it.id == localIndex })
            if (newProducts.size == 0) {
                setToolbar(categoryName!!, "", true)
                isUpdateVisible = false
            }
            tlLayout1.removeView(tableRow)

            Log.d("rows", tlLayout1.childCount.toString())
            var index = 0

            for(i in 0..tlLayout1.childCount-1){
                val row: TableRow = tlLayout1.getChildAt(i) as TableRow
                index=i
                (row.getChildAt(0) as TextView).setText((i+1).toString())
            }




        }

//        tableRow.tvDuplicate.setOnClickListener {
//            etFocus.visibility = View.VISIBLE
//            etFocus.requestFocus()
//            etFocus.visibility = View.GONE
//            Handler(Looper.getMainLooper()).postDelayed(Runnable {
//                Log.i("duplicate", "1")
//                val productToDuplicate = newProducts.find { it.id == localIndex }
//                Log.i("duplicate", Gson().toJson(productToDuplicate))
//                addRow(newProducts.find { it.id == localIndex })
//            }, 50)
//        }
        if (!isUpdateVisible) {
            tvEnd.visibility = View.VISIBLE
            isUpdateVisible = true
            setToolbar(categoryName!!, getString(R.string.update), true)
        }

    }

    /*
        * Function for adding rows
     */
    private fun addRows() {
        for (product in productListValues) {
//            rowCount += 1
            var colorName: String?
            var listPopupWindow: ListPopupWindow?
            val tableRow = LayoutInflater.from(context)
                .inflate(R.layout.item_category_product, tlLayout1, false)
            tableRow.etSrNo.text=(tlLayout1.getChildCount()+1).toString()
            tableRow.etProductQty.setKeyListener(DigitsKeyListener.getInstance(false,true))
            tableRow.etProductQty.setOnKeyListener(GenericKeyEvent(1,tlLayout1.getChildCount()))
//            tableRow.etProductName.setOnKeyListener(GenericKeyEvent(0,tlLayout1.getChildCount()))
            EnterKeyListener((tableRow.etProductQty as EditText), 1, tlLayout1.getChildCount())
            EnterKeyListener((tableRow.etProductName as EditText), 0, tlLayout1.getChildCount())
//           (tableRow.etProductName as EditText).setOnEditorActionListener(OnEditorActionListener { v, actionId, event ->
//                if ((actionId == EditorInfo.IME_ACTION_NEXT )) {
//                    //do something here.
//                    Log.d("enterPress","yes")
//                    true
//                }
//                false
//            })
//            tableRow.etProductName.setOnEditorActionListener(object : OnEditorActionListener {
//                override fun onEditorAction(v: TextView?, actionId: Int, event: KeyEvent): Boolean {
//                    return if (actionId == EditorInfo.IME_ACTION_DONE || event.keyCode === KeyEvent.KEYCODE_ENTER && event.action === KeyEvent.ACTION_DOWN) {
//                        Toast.makeText(
//                            requireContext(),
//                            tableRow.etProductName.getText().toString().toString() + "Enter Pressed",
//                            Toast.LENGTH_LONG
//                        ).show()
//                        true
//                    } else {
//                        false
//                    }
//                }
//            })




            tableRow.etProductQty.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(6),DecimalDigitsInputFilter( 2))
            tableRow.etProductName.setText(product.name)
            if(product.qty_in_stock.toString().equals("0.0"))
                tableRow.etProductQty.setHint("Enter")
//                tableRow.etProductQty.setText("0")
            else
                tableRow.etProductQty.setText( BigDecimal(product.qty_in_stock.toString()).stripTrailingZeros().toPlainString()) //removing trailing zeros
//            tableRow.etProductQty.setText((product.qty_in_stock).toString())
            tableRow.tvUnits.text = product.units
            if (product.color != null && product.color != "") {
                tableRow.tvColorItem.text = hashMapReverseColors.get(product.color)
                tableRow.setBackgroundColor(Color.parseColor((product.color)))
                colorName = (product.color)
            } else
            {
                tableRow.tvColorItem.text = "White"
                tableRow.setBackgroundColor(Color.parseColor(("#ffffff")))
                colorName = "White"
            }

//            if (product.available != null)
//                if(product.available==1)
//                    tableRow.checkbox.isChecked=true
//            else
//                    tableRow.checkbox.isChecked=false


            //set focus change listeners
            tableRow.etProductName.onFocusChangeListener = OnFocusChangeListener { view, hasFocus ->
                if (!hasFocus) {
                    if (!tableRow.etProductName.text.toString().trim().equals(product.name)) {
//                        var isAvailable = 0
//                        if (tableRow.checkbox.isChecked)
//                            isAvailable = 1
                        var prod_qty=0.0
                        if(tableRow.etProductQty.text.toString().trim().isEmpty()){
                            prod_qty=0.0
                        }
                        else
                            prod_qty= tableRow.etProductQty.text.toString().trim().toDouble()
//                        val product = editProducts.find { it.id == product.id }
                        if(editProducts.size>0)
                        for(i in 0..editProducts.size-1){
                                if(editProducts[i].id==product.id)
                                    editProducts.set(i,ProductInventory(
                                        product.id,
                                        tableRow.etProductName.text.toString().trim(),
                                        prod_qty,
                                        tableRow.tvUnits.text.toString().trim(),
                                        colorName!!,
                                        isAvailable
                                    ))
                            else
                                    editProducts.add(
                                        ProductInventory(
                                            product.id,
                                            tableRow.etProductName.text.toString().trim(),
                                            prod_qty,
                                            tableRow.tvUnits.text.toString().trim(),
                                            colorName!!,
                                            isAvailable
                                        )
                                    )
                        }
                        else
                            editProducts.add(
                                ProductInventory(
                                    product.id,
                                    tableRow.etProductName.text.toString().trim(),
                                    prod_qty,
                                    tableRow.tvUnits.text.toString().trim(),
                                    colorName!!,
                                    isAvailable
                                )
                            )
                    }
                }
            }


            tableRow.etProductQty.onFocusChangeListener = OnFocusChangeListener { view, hasFocus ->
                var ProductQty=0.0
                if(tableRow.etProductQty.text.toString().trim().isEmpty()){
                    ProductQty=0.0
                }
                else
                    ProductQty= tableRow.etProductQty.text.toString().trim().toDouble()
                if (!hasFocus) {
                    if (ProductQty != product.qty_in_stock) {
//                        var isAvailable = 0
//                        if (tableRow.checkbox.isChecked)
//                            isAvailable = 1
                        var prod_qty=0.0
                        if(tableRow.etProductQty.text.toString().trim().isEmpty()){
                            prod_qty=0.0
                        }
                        else
                            prod_qty= tableRow.etProductQty.text.toString().trim().toDouble()

                        if(editProducts.size>0)
                            for(i in 0..editProducts.size-1){
                                if(editProducts[i].id==product.id)
                                    editProducts.set(i,ProductInventory(
                                        product.id,
                                        tableRow.etProductName.text.toString().trim(),
                                        prod_qty,
                                        tableRow.tvUnits.text.toString().trim(),
                                        colorName!!,
                                        isAvailable
                                    ))
                                else
                                    editProducts.add(
                                        ProductInventory(
                                            product.id,
                                            tableRow.etProductName.text.toString().trim(),
                                            prod_qty,
                                            tableRow.tvUnits.text.toString().trim(),
                                            colorName!!,
                                            isAvailable
                                        )
                                    )
                            }
                        else
                            editProducts.add(
                                ProductInventory(
                                    product.id,
                                    tableRow.etProductName.text.toString().trim(),
                                    prod_qty,
                                    tableRow.tvUnits.text.toString().trim(),
                                    colorName!!,
                                    isAvailable
                                )
                            )

                    }
                }
            }

//            tableRow.checkbox.setOnCheckedChangeListener { compoundButton, isChecked ->
//                var isAvailable = 0
//                if (isChecked)
//                    isAvailable = 1
//                editProducts.add(
//                    ProductInventory(
//                        product.id,
//                        tableRow.etProductName.text.toString().trim(),
//                        tableRow.etProductQty.text.toString().trim().toInt(),
//                        tableRow.tvUnits.text.toString(),
//                        colorName!!,
//                        isAvailable
//                    )
//                )
//                if (!isUpdateVisible) {
//                    tvEnd.visibility = View.VISIBLE
//                    isUpdateVisible = true
//                    setToolbar(categoryName!!, getString(R.string.update), true)
//                }
//            }

            tableRow.tvColorItem.setOnClickListener {
                listPopupWindow = setListPopupWindowForView(
                    tableRow.tvColorItem, arrayColors!!, "color"
                )
                if (listPopupWindow != null) {
                    listPopupWindow!!.setOnItemClickListener { adapterView, view, pos, l ->
                        var initialColor = colorName
                        try {
                            tableRow.tvColorItem.setText(arrayColors!![pos])
                        } catch (e: IndexOutOfBoundsException) {
                            Log.i("error", e.message.toString())
                        }
                        var color: String? = null
                        try {
                            color = arrayColors!![pos]
                            colorName = hashMapColors.get(color)!!
                        } catch (e: NumberFormatException) {

                        }
//                        var isAvailable = 0
//                        if (tableRow.checkbox.isChecked)
//                            isAvailable = 1

                        if(editProducts.size>0)
                            for(i in 0..editProducts.size-1){
                                if(editProducts[i].id==product.id)
                                    editProducts.set(i, ProductInventory(
                                        product.id,
                                        tableRow.etProductName.text.toString().trim(),
                                        tableRow.etProductQty.text.toString().trim().toDouble(),
                                        tableRow.tvUnits.text.toString().trim(),
                                        hashMapColors.get(color)!!,
                                        isAvailable
                                    ))
                                else
                                    editProducts.add(
                                        ProductInventory(
                                            product.id,
                                            tableRow.etProductName.text.toString().trim(),
                                            tableRow.etProductQty.text.toString().trim().toDouble(),
                                            tableRow.tvUnits.text.toString().trim(),
                                            hashMapColors.get(color)!!,
                                            isAvailable
                                        ))
                            }
                        else
                            editProducts.add(
                                ProductInventory(
                                    product.id,
                                    tableRow.etProductName.text.toString().trim(),
                                    tableRow.etProductQty.text.toString().trim().toDouble(),
                                    tableRow.tvUnits.text.toString().trim(),
                                    hashMapColors.get(color)!!,
                                    isAvailable
                                )
                            )



                        if (initialColor != hashMapColors.get(color)!!) {
                            if (!isUpdateVisible) {
                                tvEnd.visibility = View.VISIBLE
                                isUpdateVisible = true
                                setToolbar(categoryName!!, getString(R.string.update), true)
                            }
                        }
                        tableRow.setBackgroundColor(Color.parseColor(hashMapColors.get(color)))
                        listPopupWindow!!.dismiss()
                    }
                }
                listPopupWindow!!.show()

            }

            tableRow.tvUnits.setOnClickListener {
                listPopupWindow = setListPopupWindowForView(
                    tableRow.tvUnits, arrayUnits!!, "units"

                )
                if (listPopupWindow != null) {
                    listPopupWindow!!.setOnItemClickListener { adapterView, view, pos, l ->
                        var initialUnit = tableRow.tvUnits.text.toString()
                        try {
                            tableRow.tvUnits.setText(arrayUnits!![pos])
                        } catch (e: IndexOutOfBoundsException) {
                            Log.i("error", e.message.toString())
                        }

                        var units: String? = null
                        try {
                            units = arrayUnits!![pos]
                        } catch (e: NumberFormatException) {

                        }
                        if (tableRow.tvUnits.text.toString() != product.units) {
                            if(editProducts.size>0)
                                for(i in 0..editProducts.size-1){
                                    if(editProducts[i].id==product.id)
                                        editProducts.set(i, ProductInventory(
                                            product.id,
                                            tableRow.etProductName.text.toString().trim(),
                                            tableRow.etProductQty.text.toString().trim().toDouble(), units!!,
                                            colorName!!, isAvailable
                                        ))
                                    else
                                        editProducts.add(
                                            ProductInventory(
                                                product.id,
                                                tableRow.etProductName.text.toString().trim(),
                                                tableRow.etProductQty.text.toString().trim().toDouble(), units!!,
                                                colorName!!, isAvailable
                                            ))
                                }
                            else
                                editProducts.add(
                                    ProductInventory(
                                        product.id,
                                        tableRow.etProductName.text.toString().trim(),
                                        tableRow.etProductQty.text.toString().trim().toDouble(), units!!,
                                        colorName!!, isAvailable
                                    )
                                )

                            
//                            editProducts.add(
//                                ProductInventory(
//                                    product.id,
//                                    tableRow.etProductName.text.toString().trim(),
//                                    tableRow.etProductQty.text.toString().trim().toDouble(), units!!,
//                                    colorName!!, isAvailable
//                                )
//                            )
                            if (initialUnit != units) {
                                if (!isUpdateVisible) {
                                    tvEnd.visibility = View.VISIBLE
                                    isUpdateVisible = true
                                    setToolbar(categoryName!!, getString(R.string.update), true)
                                }
                            }


                        }
                        listPopupWindow!!.dismiss()
                    }
                }
                listPopupWindow!!.show()
            }

            tableRow.etProductName.addTextChangedListener(this)
            tableRow.etProductQty.addTextChangedListener(this)

            tableRow.tvDelete.setOnClickListener {
                if (!isUpdateVisible) {
                    tvEnd.visibility = View.VISIBLE
                    isUpdateVisible = true
                    setToolbar(categoryName!!, getString(R.string.update), true)
                }
                Log.d("rows", tlLayout1.childCount.toString())
                tlLayout1.removeView(tableRow)
                deleteProductsIds.add(product.id!!)
                productsCount--
                Log.d("rows", tlLayout1.childCount.toString())
                for(i in 0..tlLayout1.childCount-1){
                    val row: TableRow = tlLayout1.getChildAt(i) as TableRow
                    (row.getChildAt(0) as TextView).setText((i+1).toString())
                }
            }
//            tableRow.tvDuplicate.setOnClickListener {
//                addRow(product)
//            }

            tlLayout1.addView(
                tableRow
            )
        }
    }

    override fun afterTextChanged(s: Editable?) {
        if (!isUpdateVisible) {
            tvEnd.visibility = View.VISIBLE
            isUpdateVisible = true
            setToolbar(categoryName!!, getString(R.string.update), true)
        }
    }

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
    }

    fun setListPopupWindowForView(
        textView: TextView,
        array: List<String>,
        type: String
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
        else
            listPopupWindow.setAdapter(
                ArrayAdapter<Any?>(
                    requireContext(),
                    R.layout.list_popup_item,
                    array
                )
            )

        listPopupWindow.anchorView = textView
        listPopupWindow.isModal = true
        return listPopupWindow
    }

//   fun onWindowFocusChanged(hasFocus: Boolean) {
//        super.onWindowFocusChanged(hasFocus)
//        if (hasFocus) {
//            val popupHeight: Int = findViewById(R.id.root).getHeight() - itemName.getHeight()
//            listPopupWindow.setHeight(popupHeight)
//        }
//    }

    inner class GenericKeyEvent internal constructor(
        private val view: Int,      //1 for qty field,  0 for product name
        private val rowNumber: Int

    ) : View.OnKeyListener {
        override fun onKey(p0: View?, keyCode: Int, event: KeyEvent?): Boolean {
            if (event!!.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER ) {
Log.d("rowNumber","$rowNumber")
                //If current is empty then previous EditText's number will also be deleted
                if(tlLayout1.childCount-1>rowNumber){
                    val row: TableRow = tlLayout1.getChildAt(rowNumber+1) as TableRow
                   if(view==1)
                   {
                       row.getChildAt(2).requestFocus()
                    var ed=   row.getChildAt(2) as EditText
                       ed.setSelection(ed.length())
                   }
                    else
                   {
                       row.getChildAt(1).requestFocus()
                      (row.getChildAt(1) as EditText).setSelection((row.getChildAt(1) as EditText).length())
                   }
                }else{
                    val view: View? = requireActivity().getCurrentFocus()
                    if (view != null) {
                        val imm =
                            requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
                        imm!!.hideSoftInputFromWindow(view.windowToken, 0)
                    }
                }
                return true
            }
            return false
        }

    }
    class DecimalDigitsInputFilter(decimalDigits: Int) : InputFilter {
        private val decimalDigits: Int
        override fun filter(
            source: CharSequence,
            start: Int,
            end: Int,
            dest: Spanned,
            dstart: Int,
            dend: Int
        ): CharSequence? {
            var dotPos = -1
            val len = dest.length
            for (i in 0 until len) {
                val c = dest[i]
                if (c == '.' || c == ',') {
                    dotPos = i
                    break
                }
            }
            if (dotPos >= 0) {

                // protects against many dots
                if (source == "." || source == ",") {
                    return ""
                }
                // if the text is entered before the dot
                if (dend <= dotPos) {
                    return null
                }
                if (len - dotPos > decimalDigits) {
                    return ""
                }
            }
            return null
        }

        /**
         * Constructor.
         *
         * @param decimalDigits maximum decimal digits
         */
        init {
            this.decimalDigits = decimalDigits
        }
    }
fun EnterKeyListener(editText: EditText, view: Int, rowNumber: Int){
    editText.setOnEditorActionListener(OnEditorActionListener { v, actionId, event ->
//           if(event!=null)
        if ((actionId == EditorInfo.IME_ACTION_DONE )) {
            //do something here.
            Log.d("enterPress","yes")
            Log.d("rowNumber","$rowNumber")
            //If current is empty then previous EditText's number will also be deleted
            if(tlLayout1.childCount-1>rowNumber){
                val row: TableRow = tlLayout1.getChildAt(rowNumber+1) as TableRow
                if(view==1)
                {
                    row.getChildAt(2).requestFocus()
                    var ed=   row.getChildAt(2) as EditText
                    ed.setSelection(ed.length())
                }
                else
                {
                    row.getChildAt(1).requestFocus()
                    (row.getChildAt(1) as EditText).setSelection((row.getChildAt(1) as EditText).length())
                }
            }else{
                val view: View? = requireActivity().getCurrentFocus()
                if (view != null) {
                    val imm =
                        requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
                    imm!!.hideSoftInputFromWindow(view.windowToken, 0)
                }
            }

            true
        }
        false
    })
}

}

