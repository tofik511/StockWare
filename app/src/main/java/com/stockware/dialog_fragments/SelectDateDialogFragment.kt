package com.stockware.dialog_fragments

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.fragment_select_date_dialog.*
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*


class SelectDateDialogFragment : DialogFragment(), View.OnClickListener {

    var startDate: String? = null
    var endDate: String? = null
    var displayDateFormat: SimpleDateFormat? = null

    val sendDateFormat = SimpleDateFormat("yyyy-MM-dd")
    private var cal = Calendar.getInstance()
    private var startDateCheck: Boolean = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_select_date_dialog, container, false)
    }

    @SuppressLint("SimpleDateFormat")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        tvCenter.text = getString(R.string.selectDates)
        ivCancel.setOnClickListener(this)
        tvStartDateSelected.setOnClickListener(this)
        tvEndDateSelected.setOnClickListener(this)
        btnSubmit.setOnClickListener(this)
        btnClear.setOnClickListener(this)
        displayDateFormat = SimpleDateFormat(getString(R.string.datePattern), Locale.US)
        if(requireArguments().getString("startDate")!=null && requireArguments().getString("startDate")!="" ){
            tvStartDateSelected.text = displayDateFormat!!.format(sendDateFormat.parse( requireArguments().getString("startDate")))
            startDate =
                sendDateFormat.format(displayDateFormat!!.parse(tvStartDateSelected.text.toString()))
        }
        else{
            tvStartDateSelected.text =
                SimpleDateFormat(getString(R.string.datePattern)).format(System.currentTimeMillis())
            startDate =
                sendDateFormat.format(displayDateFormat!!.parse(tvStartDateSelected.text.toString()))
        }
        if(requireArguments().getString("endDate")!=null && requireArguments().getString("endDate")!=""){
            tvEndDateSelected.text = displayDateFormat!!.format(sendDateFormat.parse( requireArguments().getString("endDate")))
            endDate =
                sendDateFormat.format(displayDateFormat!!.parse(tvEndDateSelected.text.toString()))
        }
        else{
            tvEndDateSelected.text =
                SimpleDateFormat(getString(R.string.datePattern)).format(System.currentTimeMillis())
            endDate =
                sendDateFormat.format(displayDateFormat!!.parse(tvEndDateSelected.text.toString()))
        }
    }

    private val dateSetListener =
        DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, monthOfYear)
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            displayDateFormat = SimpleDateFormat(getString(R.string.datePattern), Locale.US)
            if (startDateCheck) {
                tvStartDateSelected.text = displayDateFormat!!.format(cal.time)
                startDate =
                    sendDateFormat.format(displayDateFormat!!.parse(tvStartDateSelected.text.toString()))
                startDateCheck = false
            } else {
                tvEndDateSelected.text = displayDateFormat!!.format(cal.time)
                endDate =
                    sendDateFormat.format(displayDateFormat!!.parse(tvEndDateSelected.text.toString()))
            }
        }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        else if (v == tvStartDateSelected) {
            startDateCheck = true
            DatePickerDialog(
                requireContext(), dateSetListener,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        } else if (v == tvEndDateSelected) {
            DatePickerDialog(
                requireContext(), dateSetListener,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        } else if (v == btnSubmit) {
            if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                val intent = Intent(Constants.INTENT_FILTER_MY_ORDERS)
                intent.putExtra("startDate", startDate)
                intent.putExtra("endDate", endDate)
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
                dismiss()
            }
        }
        else if(v==btnClear){
            if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                startDate = ""
                endDate = ""
                val intent = Intent(Constants.INTENT_FILTER_MY_ORDERS)
                intent.putExtra("startDate", startDate)
                intent.putExtra("endDate", endDate)
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
                dismiss()
            }
        }


    }

}