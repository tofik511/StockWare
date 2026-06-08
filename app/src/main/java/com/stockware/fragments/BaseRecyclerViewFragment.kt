package com.stockware.fragments

import android.os.Bundle
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.utils.CommonMethods
import kotlinx.android.synthetic.main.common_recycler_view.*

/*
    *base recycler view fragment for extending base fragment and managing recycler view
 */
abstract class BaseRecyclerViewFragment : BaseFragment() {

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        swipeRefresh.setColorSchemeResources(
            R.color.colorAccent,
            R.color.colorAccent,
            R.color.colorAccent
        )
        val mLayoutManager: RecyclerView.LayoutManager =
            LinearLayoutManager(context)
        recyclerView.layoutManager = mLayoutManager
    }


    fun setMarginHorizontally(margin: Int) {
        val marginLayoutParams = swipeRefresh.layoutParams as ViewGroup.MarginLayoutParams
        marginLayoutParams.marginStart = CommonMethods.dpToPx(margin, context!!)
        marginLayoutParams.marginEnd = CommonMethods.dpToPx(margin, context!!)
    }

    fun setMarginVertically(margin: Int) {
        val marginLayoutParams = swipeRefresh.layoutParams as ViewGroup.MarginLayoutParams
        marginLayoutParams.topMargin = CommonMethods.dpToPx(margin, context!!)
        marginLayoutParams.bottomMargin = 0
    }

}