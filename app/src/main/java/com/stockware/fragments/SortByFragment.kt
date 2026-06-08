package com.stockware.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.R
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.fragment_sort_by.*
import kotlinx.android.synthetic.main.item_sort_by.tvCategory

/*
    **This fragment is used for applying sorting
    * registered a receiver to listen clear filters event
    * sortBySelected is used to check if any sorting are applied previously
 *By default ist option is selected
 */


class SortByFragment : BaseFragment(), View.OnClickListener {
    val intent = Intent(Constants.INTENT_FILTER_APPLY_FILTERS)
    var sortBySelected: Int? = null
    override fun getLayout(): Int {
        return R.layout.fragment_sort_by
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)


        if (arguments != null)
            sortBySelected = requireArguments().getInt(Constants.SORT)
        if (sortBySelected != null) {
            if (sortBySelected == Constants.CATEGORY_ASCENDING) {
                radiobtn1.isChecked = true
                intent.putExtra(Constants.SORT, Constants.CATEGORY_ASCENDING)
            } else if (sortBySelected == Constants.CATEGORY_DESCENDING) {
                radiobtn2.isChecked = true
                intent.putExtra(Constants.SORT, Constants.CATEGORY_DESCENDING)
            } else if (sortBySelected == Constants.PRODUCT_ASCENDING) {
                radiobtn3.isChecked = true
                intent.putExtra(Constants.SORT, Constants.PRODUCT_ASCENDING)
            } else if (sortBySelected == Constants.PRODUCT_DESCENDING) {
                radiobtn4.isChecked = true
                intent.putExtra(Constants.SORT, Constants.PRODUCT_DESCENDING)
            } else if (sortBySelected == Constants.RECEIVED_ASCENDING) {
                radiobtn5.isChecked = true
                intent.putExtra(Constants.SORT, Constants.RECEIVED_ASCENDING)
            } else if (sortBySelected == Constants.RECEIVED_DESCENDING) {
                radiobtn6.isChecked = true
                intent.putExtra(Constants.SORT, Constants.RECEIVED_DESCENDING)
            } else if (sortBySelected == Constants.PURCHASED_ASCENDING) {
                radiobtn7.isChecked = true
                intent.putExtra(Constants.SORT, Constants.PURCHASED_ASCENDING)
            } else if (sortBySelected == Constants.PURCHASED_DESCENDING) {
                radiobtn8.isChecked = true
                intent.putExtra(Constants.SORT, Constants.PRODUCT_DESCENDING)
            } else if (sortBySelected == Constants.REQUIRED_ASCENDING) {
                radiobtn9.isChecked = true
                intent.putExtra(Constants.SORT, Constants.REQUIRED_ASCENDING)
            } else if (sortBySelected == Constants.REQUIRED_DESCENDING) {
                radiobtn10.isChecked = true
                intent.putExtra(Constants.SORT, Constants.REQUIRED_DESCENDING)
            }
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
        } else if (radiobtn1.isChecked) {
            intent.putExtra(Constants.SORT, Constants.CATEGORY_ASCENDING)
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
        }

        //setting onClickListeners
        tvCategory.setOnClickListener(this)
        tvCategory2.setOnClickListener(this)
        tvCategory3.setOnClickListener(this)
        tvCategory4.setOnClickListener(this)
        tvCategory5.setOnClickListener(this)
        tvCategory6.setOnClickListener(this)
        tvCategory7.setOnClickListener(this)
        tvCategory8.setOnClickListener(this)
        tvCategory9.setOnClickListener(this)
        tvCategory10.setOnClickListener(this)
        radiobtn1.setOnClickListener(this)
        radiobtn2.setOnClickListener(this)
        radiobtn3.setOnClickListener(this)
        radiobtn4.setOnClickListener(this)
        radiobtn5.setOnClickListener(this)
        radiobtn6.setOnClickListener(this)
        radiobtn7.setOnClickListener(this)
        radiobtn8.setOnClickListener(this)
        radiobtn9.setOnClickListener(this)
        radiobtn10.setOnClickListener(this)
        if (radiobtn1.isChecked) {
            intent.putExtra(Constants.SORT, Constants.CATEGORY_ASCENDING)
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
        }
    }

    override fun onClick(v: View?) {
        if (v == tvCategory || v == radiobtn1) {
            radiobtn1.isChecked = true
            intent.putExtra(Constants.SORT, Constants.CATEGORY_ASCENDING)
        } else if (v == tvCategory2 || v == radiobtn2) {
            radiobtn2.isChecked = true
            intent.putExtra(Constants.SORT, Constants.CATEGORY_DESCENDING)
        } else if (v == tvCategory3 || v == radiobtn3) {
            radiobtn3.isChecked = true
            intent.putExtra(Constants.SORT, Constants.PRODUCT_ASCENDING)
        } else if (v == tvCategory4 || v == radiobtn4) {
            radiobtn4.isChecked = true
            intent.putExtra(Constants.SORT, Constants.PRODUCT_DESCENDING)
        } else if (v == tvCategory5 || v == radiobtn5) {
            radiobtn5.isChecked = true
            intent.putExtra(Constants.SORT, Constants.RECEIVED_ASCENDING)
        } else if (v == tvCategory6 || v == radiobtn6) {
            radiobtn6.isChecked = true
            intent.putExtra(Constants.SORT, Constants.RECEIVED_DESCENDING)
        } else if (v == tvCategory7 || v == radiobtn7) {
            radiobtn7.isChecked = true
            intent.putExtra(Constants.SORT, Constants.PURCHASED_ASCENDING)
        } else if (v == tvCategory8 || v == radiobtn8) {
            radiobtn8.isChecked = true
            intent.putExtra(Constants.SORT, Constants.PURCHASED_DESCENDING)
        } else if (v == tvCategory9 || v == radiobtn9) {
            radiobtn9.isChecked = true
            intent.putExtra(Constants.SORT, Constants.REQUIRED_ASCENDING)
        } else if (v == tvCategory10 || v == radiobtn10) {
            radiobtn10.isChecked = true
            intent.putExtra(Constants.SORT, Constants.REQUIRED_DESCENDING)
        }
        LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
    }

}