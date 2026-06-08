package com.stockware.fragments

import android.os.Bundle
import android.text.Html
import android.util.Log
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.stockware.R
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoSendSupplierResponse
import com.stockware.webservices.ProductsBySupplierId
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_send_message.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class SendMessageFragment : BaseFragment() {
    var selected = ArrayList<ProductsBySupplierId>()
    var productsId = ArrayList<Int>()
    override fun endMenuTextItemClicked() {

    }

    override fun getLayout(): Int {
        return R.layout.fragment_send_message
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.sendToSupplier), "", true)
        selected.clear()
        selected.addAll(
            Gson().fromJson(
                arguments!!.getString("selectedProducts"),
                object :
                    TypeToken<List<ProductsBySupplierId>>() {}.type
            )
        )
        productsId.clear()
        for(i in 0 until selected.size)
            productsId.add(selected[i].order_product_id)
        Log.d("selectedProducts", "$selected")
//        etMsg.append(
//            "\nHey " + requireArguments().getString("supplierName") + "\n" +
//                    "The below mentioned products have been ordered through stockware.\n"
//        )
//        etMsg.append(Html.fromHtml(  "Hi " + requireArguments().getString("supplierName")!!.capitalize() + ",<br>" +
//                "<br>Order for " + requireArguments().getString("supplierCompanyName")!!.capitalize()+"-\n"))
//                "<br>The below mentioned products have been ordered through StockWare.<br>"))

        etMsg.append((  "Hi " + requireArguments().getString("supplierName")!!.capitalize() + ",\n\n" +
                "Order for " + ApplicationGlobal.profile?.company_name?.capitalize()+"-\n"))

        for (i in 0..selected.size - 1) {
            var qty_purchased = selected[i].qty_purchase

            if (qty_purchased == null || qty_purchased.equals(""))
                qty_purchased = "0"
//            var text =
//                "\nProduct: " + selected[i].name +
//                        "\nQty: " + qty_purchased + " x" + "[Unit] " + "\"" + selected[i].units + "\"" + "\n"
//            var text =
//                "\nProduct: " + selected[i].name +
//                        "\nQty: " + qty_purchased + " x "  + selected[i].units + "\n"
//            etMsg.append(text + "\n")
            var text= ""+qty_purchased + " x " + selected[i].units +" "+ selected[i].name +"\n"
//            var text =
//                "<br>Product: " + selected[i].name +
//                        "<br>Qty: " + qty_purchased + " x "  + selected[i].units + "<br>"
            etMsg.append(text)
        }
        etMsg.append("\nPlease contact me if you have any problems.\n")

//        etMsg.append("Thanks\n")
////        etMsg.append(requireArguments().getString("supplierEmail") + "\n")
//        etMsg.append(ApplicationGlobal.profile!!.email + "\n")

        btnSend.setOnClickListener {
            if (etMsg.text.trim().isEmpty())
                CommonMethods.showToastMessage(requireContext(), getString(R.string.plzEnterMsg))
            else if (!CommonMethods.isNetworkConnected(requireContext())) {
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            } else {
                CommonMethods.showProgressDialog(requireContext())
                val hashMap = HashMap<String, Any>()
                hashMap["supplier_id"] = selected[0].supplier_id
                hashMap["order_id"] = requireArguments().getInt(Constants.ORDER_ID)

//                var str = etMsg.text.toString().trim()//"This is a string.\nThis is a long string."
//                str = str.replace("(\r\n|\n)".toRegex(), "<br>")
                hashMap["text_message"] =etMsg.text.toString().trim().replace("(\r\n|\n)".toRegex(), "<br>")

                hashMap["order_product_ids"] =productsId

                Log.d("message", etMsg.text.toString().trim())
                RestClient.get()
                    .sendSupplier(
                        hashMap
                    )
                    .enqueue(object : Callback<PojoSendSupplierResponse> {
                        override fun onFailure(
                            call: Call<PojoSendSupplierResponse>,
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
                            call: Call<PojoSendSupplierResponse>,
                            response: Response<PojoSendSupplierResponse>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            if (response.body() != null && response.isSuccessful) {
                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    getString(R.string.emailSendToSupplier)
                                )

                                if (requireArguments().getString("activityName")
                                        .equals("OrderTabActivity")
                                )
                                    requireActivity().finish()
                                else {
                                    requireActivity().supportFragmentManager.popBackStackImmediate(
                                        null,
                                        FragmentManager.POP_BACK_STACK_INCLUSIVE
                                    )
                                }

                            } else {
                                CommonMethods.showErrorMessage(
                                    requireContext(),
                                    response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                )
                            }
                        }
                    })
            }

        }
    }
  }