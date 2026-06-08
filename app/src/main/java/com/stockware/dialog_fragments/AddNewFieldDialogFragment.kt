package com.stockware.dialog_fragments

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView.OnItemClickListener
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.adapter.TemplateRecyclerAdapter
import com.stockware.fragments.NewOrderDetailFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.FieldCreate
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.fragment_add_new_field_dialog.*
import kotlinx.android.synthetic.main.fragment_add_new_field_dialog.btnDone
import kotlinx.android.synthetic.main.fragment_add_new_field_dialog.etUnitName
import kotlinx.android.synthetic.main.fragment_add_new_field_dialog.etWidthOfField
import kotlinx.android.synthetic.main.fragment_add_new_field_dialog.tvFieldTypeDrop
import kotlinx.android.synthetic.main.fragment_edit_field_name.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/*
    *dialog fragment for adding new field
 */

class AddNewFieldDialogFragment() : DialogFragment(),
    View.OnClickListener {
    var field_type: Int? = null
    var templateId: Int? = null
    var arraySize: Int? = null
    var orderId: Int? = null
    val intent = Intent(Constants.INTENT_FILTER_UPDATE_FIELDS)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_new_field_dialog, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (arguments != null) {
            if (requireArguments().getString(Constants.FRAG_NAME)
                    .equals(NewOrderDetailFragment::class.java.name)
            ) {
                orderId = requireArguments().getInt(Constants.ORDER_ID)
            } else if (requireArguments().getString(Constants.FRAG_NAME)
                    .equals(TemplateRecyclerAdapter::class.java.name)
            ) {
                templateId = requireArguments().getInt("template_id")
            }
            arraySize = requireArguments().getInt(Constants.ARRAY_SIZE)
        }

        tvCenter.text = getString(R.string.addNewField)
        ivCancel.setOnClickListener(this)
        btnDone.setOnClickListener(this)
        tvFieldTypeDrop.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        else if (v == tvFieldTypeDrop) {
            val fieldType: Array<String> = resources.getStringArray(R.array.fieldTypesList)
            val listPopupWindow = ListPopupWindow(
                requireContext()
            )
            listPopupWindow.setAdapter(
                ArrayAdapter<Any?>(
                    requireContext(),
                    R.layout.list_popup_item, fieldType
                )
            )
            listPopupWindow.anchorView = tvFieldTypeDrop
            listPopupWindow.isModal = true
            listPopupWindow.setOnItemClickListener(OnItemClickListener { arg0, view, position, id3 ->
                //do what you need to do when you click on a popup list item
                tvFieldTypeDrop.text = arg0.adapter.getItem(position).toString()
                Log.d("position", position.toString())
                if (position == 0)
                {
                    field_type = Constants.TEXT
                    etWidthOfField.setText("120")
                }
                else if (position == 1)
                {
                    field_type = Constants.NUMBER
                    etWidthOfField.setText("120")
                }
                else if (position == 2)
                    {
                        field_type = Constants.BOOLEAN
                        etWidthOfField.setText("80")
                    }
                else if (position == 3)
                    {
                        field_type = Constants.PRICE
                        etWidthOfField.setText("80")
                    }
                listPopupWindow.dismiss()
            })
            listPopupWindow.show()
        } else if (v == btnDone) {
            if (etUnitName.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(requireContext(), getString(R.string.enterName))
            else if (field_type == null)
                CommonMethods.showToastMessage(requireContext(), getString(R.string.fieldTypeMsg))
            else if (etWidthOfField.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.pleaseEnterWidthOfField)
                )
            else if (etWidthOfField.text.toString().trim().toInt()<40)
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.widthMinimum)
                )
            else if (requireArguments().getString(Constants.FRAG_NAME).equals("creatingTemplate")) {
                OrderTabActivity.createFieldsList.add(
                    FieldCreate(
                        etUnitName.text.toString().trim(),
                        OrderTabActivity.createFieldsList.size + 2,
                        field_type!!,
                        Constants.NOT_LOCKED,
                        etWidthOfField.text.toString().trim().toInt()
                    )
                )
                intent.putExtra(Constants.UPDATE_FIELDS, Constants.WITHOUT_ID)
                LocalBroadcastManager.getInstance(requireContext())
                    .sendBroadcast(intent)
                dismiss()
            } else
                if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else {
                    val hashMap = HashMap<String, Any>()
                    if (templateId != null)
                        hashMap["template_id"] = templateId!!
                    else if (orderId != null)
                        hashMap["order_id"] = orderId!!
                    hashMap["field_name"] = etUnitName.text.toString().trim()
                    hashMap["field_type"] = field_type!!
                    hashMap["field_order"] = arraySize!! + 2
                    hashMap["field_width"] = etWidthOfField.text.toString().trim().toInt()
                    CommonMethods.showProgressDialog(requireContext())
                    if (templateId != null) {
                        RestClient.get().addField(hashMap)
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
                                        CommonMethods.showToastMessage(
                                            requireContext(),
                                            response.body()!!.message
                                        )
                                        intent.putExtra(Constants.UPDATE_FIELDS, Constants.WITH_ID)
                                        LocalBroadcastManager.getInstance(context!!)
                                            .sendBroadcast(intent)
                                        dismiss()
                                    } else {
                                        CommonMethods.dismissProgressDialog()
                                        CommonMethods.showErrorMessage(
                                            context!!,
                                            response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                        )
                                    }
                                }
                            })
                    } else if (orderId != null) {
                        RestClient.get().addFieldEditTemplate(hashMap)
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
                                        CommonMethods.showToastMessage(
                                            requireContext(),
                                            response.body()!!.message
                                        )
                                        intent.putExtra(
                                            Constants.UPDATE_FIELDS,
                                            Constants.EDIT_TEMPLATE_ADD_FIELD
                                        )
                                        LocalBroadcastManager.getInstance(context!!)
                                            .sendBroadcast(intent)
                                        dismiss()
                                    } else {
                                        CommonMethods.dismissProgressDialog()
                                        CommonMethods.showErrorMessage(
                                            context!!,
                                            response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                        )
                                    }
                                }
                            })
                    }

                }
        }
    }
}

