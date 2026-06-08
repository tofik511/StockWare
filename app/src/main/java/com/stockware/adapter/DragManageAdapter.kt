package com.stockware.adapter

import android.util.Log
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.stockware.webservices.FieldCreate
import com.stockware.webservices.Field

class DragManageAdapter(
    fieldsList: ArrayList<Field>? = null,
    fields: ArrayList<FieldCreate>? = null,
    adapter: AddFieldsAdapter,
    dragDirs: Int,
    swipeDirs: Int
) : ItemTouchHelper.SimpleCallback(dragDirs, swipeDirs) {
    var nameAdapter = adapter
    var list = fieldsList
    var createTemplateList = fields
    var isClickable = true

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {

        nameAdapter.swapItems(viewHolder.adapterPosition, target.adapterPosition)
        return true

    }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

    }

    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        var dragFlags = ItemTouchHelper.UP or ItemTouchHelper.DOWN

        if (isClickable) {

        if (list != null) {
            // The position i want to lock/halt
            if (list!![viewHolder.adapterPosition].field_order == 1 || list!![viewHolder.adapterPosition].field_order == 2) {
                return makeFlag(
                    ItemTouchHelper.ACTION_STATE_IDLE,
                    ItemTouchHelper.DOWN or ItemTouchHelper.UP
                )
            }
        } else {
            if (createTemplateList!![viewHolder.adapterPosition].field_order == 1 || createTemplateList!![viewHolder.adapterPosition].field_order == 2) {
                return makeFlag(
                    ItemTouchHelper.ACTION_STATE_IDLE,
                    ItemTouchHelper.DOWN or ItemTouchHelper.UP
                )
            }
        }

    }
        if(!isClickable)
            dragFlags=0
        Log.d("iscLICK","$isClickable")
        Log.d("dragflag","$dragFlags")
        return ItemTouchHelper.Callback.makeMovementFlags(
            dragFlags,
            0
        )


    }


}