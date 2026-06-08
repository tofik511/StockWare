package com.stockware.dialog_fragments

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.google.gson.Gson
import com.stockware.R
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_email_verify.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/*
    * dialog fragment for email verification
 */

class EmailVerifyFragment() : DialogFragment(), View.OnClickListener {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_email_verify, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        dialog!!.setCanceledOnTouchOutside(false)
        tvLogout.setOnClickListener(this)
        btnDone.setOnClickListener(this)
        tvResendLink.setOnClickListener(this)

        dialog!!.setOnKeyListener(object : DialogInterface.OnKeyListener {
            override fun onKey(
                dialog: DialogInterface,
                keyCode: Int,
                event: KeyEvent?
            ): Boolean {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    dialog.dismiss()
                    activity!!.finish()

                }
                return true
            }
        })

    }

    override fun onClick(v: View?) {
        if (v == tvLogout)
            CommonMethods.logOutDialog(
                requireContext(),
                requireActivity(),
                requireActivity().supportFragmentManager
            )
        else if (v == btnDone) {
            CommonMethods.showProgressDialog(requireContext())
            //Api for getting profile and checking email verified or not
            RestClient.get().getProfile()
                .enqueue(object : Callback<PojoProfile> {
                    override fun onFailure(
                        call: Call<PojoProfile>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("failure ", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<PojoProfile>,
                        response: Response<PojoProfile>
                    ) {
                        CommonMethods.dismissProgressDialog()

                        if (response.body() != null && response.isSuccessful) {
                            Log.d("code", response.code().toString())
                            ApplicationGlobal.prefsManager.setProfile(
                                Gson().toJson(
                                    response.body()
                                )
                            )
                            ApplicationGlobal.profile = response.body()
//                            Log.d("verifyEmail",ApplicationGlobal.prefsManager.isEmailVerified().toString())
                            if (ApplicationGlobal.profile!!.is_email_verified == (Constants.IS_EMAIL_VERIFIED)) {
                                ApplicationGlobal.prefsManager.setEmailVerified(true)
                                dismiss()
                            } else
                                CommonMethods.showToastMessage(
                                    context!!,
                                    getString(R.string.emailNotVerifiedMSg)
                                )
                        } else {
                            CommonMethods.showErrorMessage(
                                context!!,
                                response.errorBody()!!,response.code().toString(),requireActivity(),requireFragmentManager()
                            )
                        }
                    }
                })
        } else if (v == tvResendLink) {
            CommonMethods.showProgressDialog(requireContext())
            if (!CommonMethods.isNetworkConnected(requireContext())) {
                CommonMethods.dismissProgressDialog()
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            } else {
                RestClient.get().resendEmail(
                    ApplicationGlobal.prefsManager.getEmailId(),
                    Constants.RESEND_EMAIL_VERIFICATION
                )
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