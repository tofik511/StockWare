package com.stockware.dialog_fragments

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.fragment_forgot_password_dialog.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/*
    *dialog fragment for forgot password
 */
class ForgotPasswordDialogFragment : DialogFragment(), View.OnClickListener {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the common_toolbar for this fragment
        return inflater.inflate(R.layout.fragment_forgot_password_dialog, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        tvCenter.text = getString(R.string.forgotPassDialog)

        val content = SpannableString(getString(R.string.resendLink))
        content.setSpan(UnderlineSpan(), 0, 11, 0)
        tvResendLink.text = content

        tvResendLink.setOnClickListener(this)
        ivCancel.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        else if (v == btnSubmit){
            CommonMethods.showProgressDialog(context!!)
            if(!CommonMethods.isNetworkConnected(context!!)){
                CommonMethods.dismissProgressDialog()
                CommonMethods.showToastMessage(context!!,getString(R.string.networkErrorMsg))
            }
            else if(!CommonMethods.isValidEmail(etEmail.text.toString().trim())){
                CommonMethods.dismissProgressDialog()
                CommonMethods.showToastMessage(context!!, getString(R.string.enterEmailMsg))
            }
            else{
                val hashMap = HashMap<String, String>()
                hashMap["email"] = etEmail.text.toString().trim()
                RestClient.get().forgotPassword(hashMap)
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
//                                dismiss()
                                CommonMethods.showToastMessage(context!!, response.body()!!.message)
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
        else if(v==tvResendLink){
            if(!CommonMethods.isValidEmail(etEmail.text.toString().trim()))
                CommonMethods.showToastMessage(context!!, getString(R.string.enterEmailMsg))

           else if(!CommonMethods.isNetworkConnected(context!!))
                CommonMethods.showToastMessage(context!!,getString(R.string.networkErrorMsg))
            else {
                CommonMethods.showProgressDialog(context!!)
                RestClient.get().resendEmail(etEmail.text.toString().trim(),Constants.RESEND_EMAIL_FORGET_PASSWORD)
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
                                CommonMethods.showToastMessage(context!!, response.body()!!.message)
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