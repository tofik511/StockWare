package com.stockware.adapter

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.evrencoskun.tableview.adapter.AbstractTableAdapter
import com.evrencoskun.tableview.adapter.recyclerview.holder.AbstractViewHolder
import com.stockware.R
import com.stockware.utils.Constants
import com.stockware.webservices.Cell
import com.stockware.webservices.ColumnHeader
import com.stockware.webservices.Field
import com.stockware.webservices.RowHeader
import java.util.*


class MyTableViewAdapter(
    context: Context?,
    var headerList: ArrayList<Field>
) :
    AbstractTableAdapter<ColumnHeader, RowHeader, Cell>() {
    /**
     * This is sample CellViewHolder class
     * This viewHolder must be extended from AbstractViewHolder class instead of RecyclerView.ViewHolder.
     */
    inner class MyCellViewHolder(itemView: View) : AbstractViewHolder(itemView) {
        val cell_container: LinearLayout
        val cell_textview: EditText

        init {
            cell_container = itemView.findViewById(R.id.cell_container)
            cell_textview = itemView.findViewById(R.id.cell_data)
//            cell_textview.addTextChangedListener(object:TextWatcher{
//                override fun afterTextChanged(s: Editable?) {
//
//                }
//
//                override fun beforeTextChanged(
//                    s: CharSequence?,
//                    start: Int,
//                    count: Int,
//                    after: Int
//                ) {
//                }
//
//                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//
//                }
//            })
//            cell_textview.setOnFocusChangeListener { v, hasFocus ->
//                if(!hasFocus)
//                    notifyDataSetChanged()
//            }
        }
    }

    internal class MyCheckboxViewHolder(itemView: View) : AbstractViewHolder(itemView) {
        val checkBoxContainer: RelativeLayout
        val checkBox: CheckBox

        init {
            checkBoxContainer = itemView.findViewById(R.id.rlCheckBox)
            checkBox = itemView.findViewById(R.id.checkbox)
        }
    }

    override fun onCreateCellViewHolder(parent: ViewGroup, viewType: Int): AbstractViewHolder {
        // Get cell xml layout
        val inflater = LayoutInflater.from(parent.context)
        val layout: View

        if (viewType == 1) {
            layout = inflater.inflate(R.layout.item_checkbox, parent, false)
            return MyCheckboxViewHolder(layout)
        } else {
            layout = inflater.inflate(R.layout.table_view_cell_layout, parent, false)
            return MyCellViewHolder(layout)
        }

        // Create a Custom ViewHolder for a Cell item.
        //return MyCellViewHolder(layout)
    }

    override fun onBindCellViewHolder(
        holder: AbstractViewHolder,
        cellItemModel: Cell?,
        columnPosition: Int,
        rowPosition: Int
    ) {
        val cell = cellItemModel as Cell

        when (holder.getItemViewType()) {
            1 -> {
                val chekBox = holder as MyCheckboxViewHolder
                if (cell.data.toString().equals("true"))
                    chekBox.checkBox.isChecked = true

                chekBox.checkBoxContainer.layoutParams.width =
                    RelativeLayout.LayoutParams.WRAP_CONTENT
                chekBox.checkBox.requestLayout()
            }

            else -> {
                val viewHolder = holder as MyCellViewHolder
                // Get the holder to update cell item text
                viewHolder.cell_textview.setText((cell.data).toString())

                if (headerList[columnPosition].field_id.toLowerCase().equals("units")
                    || headerList[columnPosition].field_id.toLowerCase().equals("qty_in_stock")
                )
                    viewHolder.cell_textview.isEnabled = false
                viewHolder.cell_container.layoutParams.width =
                    LinearLayout.LayoutParams.WRAP_CONTENT
                viewHolder.cell_textview.requestLayout()
                viewHolder.cell_textview.addTextChangedListener(object : TextWatcher {
                    override fun afterTextChanged(s: Editable?) {
                        cell.data = s.toString()
                    }

                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int
                    ) {

                    }

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int
                    ) {

                    }
                })
//                viewHolder.cell_textview.setOnFocusChangeListener { v, hasFocus ->
//                    if (!hasFocus)
//                        notifyDataSetChanged()
//                }

            }
        }


        // If your TableView should have auto resize for cells & columns.
        // Then you should consider the below lines. Otherwise, you can ignore them.

        // It is necessary to remeasure itself.

    }


    /**
     * This is sample ColumnHeaderViewHolder class.
     * This viewHolder must be extended from AbstractViewHolder class instead of RecyclerView.ViewHolder.
     */
    internal class MyColumnHeaderViewHolder(itemView: View) :
        AbstractViewHolder(itemView) {
        val column_header_container: LinearLayout
        val cell_textview: TextView

        init {
            column_header_container = itemView.findViewById(R.id.column_header_container)
            cell_textview = itemView.findViewById(R.id.column_header_textView)
        }
    }


    override fun onCreateColumnHeaderViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AbstractViewHolder {

        // Get Column Header xml Layout
        val layout: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.table_view_column_header_layout, parent, false)

        // Create a ColumnHeader ViewHolder
        return MyColumnHeaderViewHolder(layout)
    }


    override fun onBindColumnHeaderViewHolder(
        holder: AbstractViewHolder,
        columnHeaderItemModel: ColumnHeader?,
        columnPosition: Int
    ) {
        val columnHeader = columnHeaderItemModel as ColumnHeader

        // Get the holder to update cell item text
        val columnHeaderViewHolder = holder as MyColumnHeaderViewHolder

        columnHeaderViewHolder.cell_textview.text = (columnHeader.fields.field_name_to_display)

        // If your TableView should have auto resize for cells & columns.
        // Then you should consider the below lines. Otherwise, you can ignore them.

        // It is necessary to remeasure itself.
        columnHeaderViewHolder.column_header_container.layoutParams.width =
            LinearLayout.LayoutParams.WRAP_CONTENT
//        columnHeaderViewHolder.column_header_textview.requestLayout()
        columnHeaderViewHolder.cell_textview.requestLayout()
    }


    internal class MyRowHeaderViewHolder(itemView: View) :
        AbstractViewHolder(itemView) {
        val cell_textview: TextView

        init {
            cell_textview = itemView.findViewById(R.id.row_header_textView)
        }
    }

    override fun onCreateRowHeaderViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AbstractViewHolder {

        // Get Row Header xml Layout
        val layout: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.table_view_row_header_layout, parent, false)

        // Create a Row Header ViewHolder
        return MyRowHeaderViewHolder(layout)
    }

    override fun onBindRowHeaderViewHolder(
        holder: AbstractViewHolder,
        rowHeaderItemModel: RowHeader?,
        rowPosition: Int
    ) {
        val rowHeader = rowHeaderItemModel as RowHeader

        // Get the holder to update row header item text
        val rowHeaderViewHolder = holder as MyRowHeaderViewHolder
        rowHeaderViewHolder.cell_textview.text = (rowHeader.products.name).toString()
//        rowHeaderViewHolder.cell_textview.text=rowHeader.data.toString()
//        rowHeaderViewHolder.row_header_textview.setText(rowHeader.data)
    }

    override fun onCreateCornerView(parent: ViewGroup): View {
        // Get Corner xml layout
        return LayoutInflater.from(parent.context)
            .inflate(R.layout.table_view_corner_layout, parent, false)
    }

    override fun getColumnHeaderItemViewType(columnPosition: Int): Int {
        return 0
    }

    override fun getRowHeaderItemViewType(rowPosition: Int): Int {
        return 0
    }

    override fun getCellItemViewType(columnPosition: Int): Int {
        if (headerList[columnPosition].field_type == Constants.BOOLEAN)
            return 1        //for checkbox
        else
            return 0            //for edit text
    }

    fun editTextListener(editText: EditText, columnPosition: Int, rowPosition: Int) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

                changeCellItem(columnPosition, rowPosition, Cell("123"))

                // notifyDataSetChanged()
            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {

            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

            }

        })
    }

}