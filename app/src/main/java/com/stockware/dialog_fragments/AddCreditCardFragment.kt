package com.stockware.dialog_fragments

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import kotlinx.android.synthetic.main.fragment_add_credit_card.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


class AddCreditCardFragment : DialogFragment(), View.OnClickListener {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_credit_card, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        tvCenter.text = getString(R.string.addNewCard)
        ivCancel.setOnClickListener(this)
        btnSaveCard.setOnClickListener(this)
        //on Changing text showing update option
        etCardDate.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {

            }

            override fun onTextChanged(
                s: CharSequence,
                start: Int,
                before: Int,
                count: Int
            ) {

                var working = s.toString()
                if (working.length == 2 && before == 0) {
                    if (Integer.parseInt(working) < 1 || Integer.parseInt(working) > 12) {
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.validMonth)
                        )
                    } else {
                        working += "/"
                        etCardDate.setText(working)
                        etCardDate.setSelection(working.length)
                    }
                } else if (working.length == 5 && before == 0) {
                    val enteredYear = working.substring(3)
                    val currentYear = Calendar.getInstance()
                        .get(Calendar.YEAR) % 100 //getting last 2 digits of current year i.e. 2018 % 100 = 18
                    if (Integer.parseInt(enteredYear) < currentYear) {
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.validYear)
                        )
                    }
                }


            }

            override fun afterTextChanged(s: Editable) {

            }
        })
    }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        if (v == btnSaveCard) {
            if (!CommonMethods.isNetworkConnected(requireContext())) {
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            } else if (etCardNo.text.toString().trim().length < 16)
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.cardNoLength)
                )
            else if (etCvv.text.toString().trim().length < 3)
                CommonMethods.showToastMessage(requireContext(), getString(R.string.cvvMsg))
            else if(etCardDate.text.toString().trim().length<5)
                CommonMethods.showToastMessage(requireContext(), getString(R.string.dateMsg))
            else {
                val hashMap = HashMap<String, Any>()
                hashMap["number"] = etCardNo.text.toString().trim()
                hashMap["exp_month"] = etCardDate.text.toString().substring(0, 2) // for checking
                hashMap["exp_year"] = etCardDate.text.toString().substring(3, 5)
                hashMap["cvc"] = etCvv.text.toString().trim()
                CommonMethods.showProgressDialog(requireContext())
                RestClient.get().addCard(hashMap)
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
                                    response.body()!!.message
                                )
                                dismiss()

                            } else {
                                CommonMethods.dismissProgressDialog()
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