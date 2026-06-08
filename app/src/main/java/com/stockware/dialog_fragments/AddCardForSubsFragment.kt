package com.stockware.dialog_fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.stockware.R
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.KeyEvent
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.gson.Gson
import com.stockware.R.string.contactOwner
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_add_card_for_subs.*
import kotlinx.android.synthetic.main.fragment_email_verify.*
import kotlinx.android.synthetic.main.fragment_email_verify.btnDone
import kotlinx.android.synthetic.main.fragment_email_verify.tvLogout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/*
    * dialog fragment for email verification
 */

class AddCardForSubsFragment() : DialogFragment(), View.OnClickListener {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_card_for_subs, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        dialog!!.setCanceledOnTouchOutside(false)
        tvLogout.setOnClickListener(this)
        btnDone.setOnClickListener(this)
if(ApplicationGlobal.profile!!.owner_id!=null && ApplicationGlobal.profile!!.owner_id!=0 ) {
    tvTrialExp.text = getString(contactOwner)
    btnDone.visibility=View.GONE
}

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
            val intent = Intent(Constants.INTENT_FILTER_ADD_CARD)
            LocalBroadcastManager.getInstance(context!!).sendBroadcast(intent)
            dismiss()
        }

    }

}