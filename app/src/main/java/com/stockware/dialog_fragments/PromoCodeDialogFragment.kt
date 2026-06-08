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
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.fragment_promo_code_dialog.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.DecimalFormat
import java.util.*

class PromoCodeDialogFragment : DialogFragment(), View.OnClickListener {
    var promo: String? = null
    var percent: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_promo_code_dialog, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        tvCenter.text = getString(R.string.promoCode)
        promo = requireArguments().getString("promo")
        percent = requireArguments().getInt("percent_off")
        val currentPlan: Float
        if(requireArguments().getString("planType").equals(Constants.BUSINESS_SUBSCRIPTION))
            currentPlan = 49.99F
        else
            currentPlan = 19.99F

        var percentAmount = (currentPlan * percent!!) / 100
        var payToPay = currentPlan - percentAmount
        var df= DecimalFormat("0.00")
             tvCurrentPlanValue.text = "$" + currentPlan.toString()
        tvDiscountValue.text = "$" + df.format(percentAmount)
        tvPaymentToPayValue.text = "$" + df.format(payToPay)

        ivCancel.setOnClickListener(this)
        btnYes.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        if (v == btnYes) {
//            val hashMap = HashMap<String, String>()
//            hashMap["promo"] = promo!!
            val intent = Intent(Constants.INTENT_FILTER_PROMO_APPLIED)
            LocalBroadcastManager.getInstance(context!!).sendBroadcast(intent)

            dismiss()


        }

    }

}