package com.stockware.dialog_fragments

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.InputFilter
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.dialog_toolbar.view.*
import kotlinx.android.synthetic.main.fragment_change_password.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/*
    * this is dialog fragment for changing password
 */
class ChangePasswordFragment : DialogFragment(), View.OnClickListener {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_change_password, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        CommonMethods.emojiFilter(etCurrentEnterPass)
        CommonMethods.emojiFilter(etNewEnterPass)
        tvCenter.text = getString(R.string.changePassword)
        ivCancel.setOnClickListener(this)
        btnDone.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        if (v == toolbar.ivCancel)
            dismiss()
        else if (v == btnDone) {
            if (etCurrentEnterPass.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(context!!, getString(R.string.oldPassMsg))
            else if (etNewEnterPass.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(context!!, getString(R.string.newPassMsg))
            else if (etNewEnterPass.text.toString().trim().length < 8)
                CommonMethods.showToastMessage(context!!, getString(R.string.passLenMsg))
            else if (!CommonMethods.isNetworkConnected(context!!)) {
                CommonMethods.showToastMessage(context!!, getString(R.string.networkErrorMsg))
            } else {
                CommonMethods.showProgressDialog(context!!)
                val hashMap = HashMap<String, String>()
                hashMap["old_password"] = etCurrentEnterPass.text.toString().trim()
                hashMap["new_password"] = etNewEnterPass.text.toString().trim()
                RestClient.get().changePassword(hashMap)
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

                            if (response.body() != null && response.isSuccessful) {
                                CommonMethods.showToastMessage(context!!, response.body()!!.message)
                                dismiss()
                            } else {
                                CommonMethods.showErrorMessage(
                                    context!!,
                                    response.errorBody()!!,response.code().toString(),requireActivity(),requireFragmentManager()
                                )
                            }
                        }
                    })
            }
        }
    }

}