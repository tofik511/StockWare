package com.stockware.dialog_fragments

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.adapter.SupplierListRecyclerAdapter
import kotlinx.android.synthetic.main.common_recycler_view.recyclerView
import kotlinx.android.synthetic.main.dialog_toolbar.*


class SupplierListDialogFragment : DialogFragment(),View.OnClickListener {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_supplier_list_dialog, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        tvCenter.text = getString(R.string.suppliers)
        ivCancel.setOnClickListener(this)

        //for now
//        val mLayoutManager: RecyclerView.LayoutManager =
//            LinearLayoutManager(context)
//        recyclerView.layoutManager = mLayoutManager
//        recyclerView.adapter =
//            SupplierListRecyclerAdapter(context!!, arrayList)
    }

    override fun onClick(v: View?) {
        if(v==ivCancel)
            dismiss()
    }

}
