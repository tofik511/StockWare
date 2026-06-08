package com.stockware.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.R
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.fragment_filters_by.*

/*
    **This fragment is used for applying filters as required,purchased,received
    * registered a receiver to listen clear filters event
    * filterBySelected is used to check if any filters are applied previously
    * isSelected boolean is used bcz in adapter we have used resume only current so previously selected option doesn't remain selected
    * so we check if it is false than onResume is used to set view, we make onSelect true when we click on any option or listen event of removal of filters
 */

class FiltersByFragment : BaseFragment(), View.OnClickListener {
    val intent = Intent(Constants.INTENT_FILTER_APPLY_FILTERS)
    var filterBySelected: Int? = null
    var isSelected = false

    override fun endMenuTextItemClicked() {

    }

    override fun getLayout(): Int {
        return R.layout.fragment_filters_by
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)


        //setting onClickListener
        tvNone.setOnClickListener(this)
        tvReceived.setOnClickListener(this)
        tvPurchased.setOnClickListener(this)
        tvRequired.setOnClickListener(this)
        radiobtnNone.setOnClickListener(this)
        radiobtnReceived.setOnClickListener(this)
        radiobtnPurchased.setOnClickListener(this)
        radioBtnRequired.setOnClickListener(this)

    }

    override fun onResume() {
        super.onResume()
        if (arguments != null && !isSelected)
            filterBySelected = requireArguments().getInt(Constants.FILTER_BY)
        if (filterBySelected != null && !isSelected) {
            if (filterBySelected == Constants.RECEIVED) {
                radiobtnReceived.isChecked = true
                intent.putExtra(Constants.FILTER_BY, Constants.RECEIVED)
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
            } else if (filterBySelected == Constants.PURCHASED) {
                radiobtnPurchased.isChecked = true
                intent.putExtra(Constants.FILTER_BY, Constants.PURCHASED)
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
            } else if (filterBySelected == Constants.REQUIRED) {
                radioBtnRequired.isChecked = true
                intent.putExtra(Constants.FILTER_BY, Constants.REQUIRED)
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
            }
        }
    }

    override fun onClick(v: View?) {
        if (v == tvNone || v == radiobtnNone) {
            isSelected = true
            radiobtnNone.isChecked = true
            intent.putExtra(Constants.FILTER_BY, 0)
        } else if (v == tvReceived || v == radiobtnReceived) {
            isSelected = true
            radiobtnReceived.isChecked = true
            intent.putExtra(Constants.FILTER_BY, Constants.RECEIVED)
        } else if (v == tvPurchased || v == radiobtnPurchased) {
            isSelected = true
            radiobtnPurchased.isChecked = true
            intent.putExtra(Constants.FILTER_BY, Constants.PURCHASED)
        } else if (v == tvRequired || v == radioBtnRequired) {
            isSelected = true
            radioBtnRequired.isChecked = true
            intent.putExtra(Constants.FILTER_BY, Constants.REQUIRED)
        }
        LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
    }
}