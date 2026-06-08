package com.stockware.dialog_fragments

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.R
import com.stockware.activities.OrderTabActivity
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.FieldCreate
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.fragment_edit_field_name.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/*
    ** This fragment is for editing fields name
 */

class EditFieldNameFragment : DialogFragment(), View.OnClickListener {

    var fieldType: Int? = null
    val intent = Intent(Constants.INTENT_FILTER_UPDATE_FIELDS)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return inflater.inflate(R.layout.fragment_edit_field_name, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        tvCenter.text = "Edit Field"
        etUnitName.setText(requireArguments().getString("field_name"))
        etWidthOfField.setText(requireArguments().getInt("field_width").toString())
        fieldType = requireArguments().getInt("field_type")
        if (fieldType == 1)
            tvFieldTypeDrop.text = getString(R.string.text)
        else if (fieldType == 2)
            tvFieldTypeDrop.text = getString(R.string.numberType)
        else if (fieldType == 3)
            tvFieldTypeDrop.text = getString(R.string.booleanT)
        else
            tvFieldTypeDrop.text = getString(R.string.price)

        ivCancel.setOnClickListener(this)
        btnDone.setOnClickListener(this)
        if (arguments!!.getBoolean("editWidthOnly", false))
            etUnitName.isEnabled = false
    }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        else if (v == btnDone) {
            if (requireArguments().getInt(Constants.UPDATE_FIELDS) == Constants.WITH_ID) {
                if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else if (etUnitName.text.toString().trim().isEmpty())
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.enterName))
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
                else {
                    val hashMap = HashMap<String, Any>()
                    hashMap["field_id"] = requireArguments().getInt("field_id")
                    if (!requireArguments().getString("field_name")
                            .equals(etUnitName.text.toString().trim())
                    )
                        hashMap["field_name"] = etUnitName.text.toString().trim()
                    hashMap["field_width"] = etWidthOfField.text.toString().trim().toInt()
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
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
                                    intent.putExtra(Constants.UPDATE_FIELDS, Constants.WITH_ID)
                                    LocalBroadcastManager.getInstance(context!!)
                                        .sendBroadcast(intent)
                                    dismiss()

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

                }
            } else if (requireArguments().getInt(Constants.UPDATE_FIELDS) == Constants.EDIT_TEMPLATE_ADD_FIELD) {
                if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else if (etUnitName.text.toString().trim().isEmpty())
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.enterName))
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
                else {
                    val hashMap = HashMap<String, Any>()
                    hashMap["order_id"] = requireArguments().getInt(Constants.ORDER_ID)
                    hashMap["field_id"] = requireArguments().getString("field_id")!!
                    if (!requireArguments().getString("field_name")
                            .equals(etUnitName.text.toString().trim())
                    )
                    hashMap["field_name"] = etUnitName.text.toString().trim()
                    hashMap["field_width"] = etWidthOfField.text.toString().trim().toInt()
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
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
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
                                        response.errorBody()!!,
                                        response.code().toString(),
                                        requireActivity(),
                                        requireFragmentManager()
                                    )
                                }
                            }
                        })

                }
            } else {
                if (etUnitName.text.toString().trim().isEmpty())
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.enterName))
                else {
                    OrderTabActivity.createFieldsList.set(
                        requireArguments().getInt("position"),
                        FieldCreate(
                            etUnitName.text.toString().trim(),
                            requireArguments().getInt("position") + 1,
                            fieldType!!,
                            Constants.NOT_LOCKED,
                            etWidthOfField.text.toString().trim().toInt()
                        )
                    )
                    intent.putExtra(Constants.UPDATE_FIELDS, Constants.WITHOUT_ID)
                    LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
                    dismiss()
                }

            }


        }
    }

}