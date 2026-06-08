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
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.fragment_add_unit.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddUnitFragment : DialogFragment(), View.OnClickListener {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_unit, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        tvCenter.text = getString(R.string.addUnit)
        ivCancel.setOnClickListener(this)
        btnDone.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        else if (v == btnDone) {
            if (etUnitName.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.plzEnterUnitname)
                )
            else if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                CommonMethods.showProgressDialog(requireContext())
                val hashMap = HashMap<String, String>()
                hashMap["unit"] = etUnitName.text.toString().trim()
                RestClient.get().addUnit(hashMap)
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
                                CommonMethods.showToastMessage(context!!,getString(R.string.unitAdded))
                                dismiss()
                                val intent = Intent(Constants.INTENT_FILTER_ADD_UNIT)
                                LocalBroadcastManager.getInstance(context!!).sendBroadcast(intent)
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

}