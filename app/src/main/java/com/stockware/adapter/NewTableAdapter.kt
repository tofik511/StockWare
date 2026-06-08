package com.stockware.adapter

import android.content.Context
import android.content.res.Resources
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import com.cleveroad.adaptivetablelayout.LinkedAdaptiveTableAdapter
import com.cleveroad.adaptivetablelayout.ViewHolderImpl
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.webservices.Field
import java.util.*


class NewTableAdapter(
    context: Context,
    var headerList: ArrayList<Field>
) :
    LinkedAdaptiveTableAdapter<ViewHolderImpl?>() {
    private val mLayoutInflater: LayoutInflater

    //    private val mTableDataSource: HashMap<String,String>
    private val mColumnWidth: Int
    private val mRowHeight: Int
    private val mHeaderHeight: Int
    private val mHeaderWidth: Int
    override fun getRowCount(): Int {
        return 100
    }

    override fun getColumnCount(): Int {
        return headerList.size
    }

    override fun onCreateItemViewHolder(parent: ViewGroup): ViewHolderImpl {
        return TestViewHolder(
            mLayoutInflater.inflate(
                R.layout.table_view_cell_layout,
                parent,
                false
            )
        )
    }

    override fun onCreateColumnHeaderViewHolder(parent: ViewGroup): ViewHolderImpl {
        return TestHeaderColumnViewHolder(
            mLayoutInflater.inflate(
                R.layout.table_view_column_header_layout,
                parent,
                false
            )
        )
    }

    override fun onCreateRowHeaderViewHolder(parent: ViewGroup): ViewHolderImpl {
        return TestHeaderRowViewHolder(
            mLayoutInflater.inflate(
                R.layout.table_view_row_header_layout,
                parent,
                false
            )
        )
    }

    override fun onCreateLeftTopHeaderViewHolder(parent: ViewGroup): ViewHolderImpl {
        return TestHeaderLeftTopViewHolder(
            mLayoutInflater.inflate(
                R.layout.table_view_corner_layout,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        viewHolder: ViewHolderImpl,
        row: Int,
        column: Int
    ) {
        val vh =
            viewHolder as TestViewHolder
//        var itemData: String = mTableDataSource.getItemData(row, column) // skip headers

//        if (TextUtils.isEmpty(itemData)) {
//            itemData = ""
//        }
//        itemData = itemData.trim { it <= ' ' }
//        vh.tvText.visibility = View.VISIBLE
////        vh.ivImage.setVisibility(View.VISIBLE)
//        vh.tvText.text = itemData
    }

    override fun onBindHeaderColumnViewHolder(
        viewHolder: ViewHolderImpl,
        column: Int
    ) {
        val color =
            COLORS[column % COLORS.size]
        val vh =
            viewHolder as TestHeaderColumnViewHolder
        vh.tvText.setText(headerList[0].field_name_to_display) // skip left top header
        val gd = GradientDrawable(
            if (mIsRtl) GradientDrawable.Orientation.RIGHT_LEFT else GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(ColorUtils.setAlphaComponent(color, 50), 0x00000000)
        )
        gd.cornerRadius = 0f
//        vh.vGradient.setBackground(gd)
//        vh.vLine.setBackgroundColor(color)
    }

    override fun onBindHeaderRowViewHolder(
        viewHolder: ViewHolderImpl,
        row: Int
    ) {
        val vh =
            viewHolder as TestHeaderRowViewHolder
//        vh.tvText.setText(mTableDataSource.getItemData(row, 0))
    }

    override fun onBindLeftTopHeaderViewHolder(viewHolder: ViewHolderImpl) {
        val vh =
            viewHolder as TestHeaderLeftTopViewHolder
//        vh.tvText.setText(mTableDataSource.getFirstHeaderData())
    }

    override fun getColumnWidth(column: Int): Int {
        return mColumnWidth
    }

    override fun getHeaderColumnHeight(): Int {
        return mHeaderHeight
    }

    override fun getRowHeight(row: Int): Int {
        return mRowHeight
    }

    override fun getHeaderRowWidth(): Int {
        return mHeaderWidth
    }

    //------------------------------------- view holders ------------------------------------------
    inner class TestViewHolder(itemView: View) : ViewHolderImpl(itemView) {
        var tvText: TextView
//        var ivImage: ImageView

        init {
            tvText = itemView.findViewById(R.id.cell_data)
//            ivImage = itemView.findViewById(R.id.ivImage)
        }
    }

    inner class TestHeaderColumnViewHolder(itemView: View) :
        ViewHolderImpl(itemView) {
        var tvText: TextView

        init {
            tvText = itemView.findViewById(R.id.column_header_textView)
        }
    }

    inner class TestHeaderRowViewHolder internal constructor(itemView: View) :
        ViewHolderImpl(itemView) {
        var tvText: TextView

        init {
            tvText = itemView.findViewById(R.id.row_header_textView)
        }
    }

    inner class TestHeaderLeftTopViewHolder(itemView: View) :
        ViewHolderImpl(itemView) {
//        var tvText: TextView

        init {
//            tvText = itemView.findViewById(R.id.tvText)
        }
    }

    companion object {
        private val COLORS = intArrayOf(
            -0x19d5f0, -0x16e19d, -0x63d850, -0x98c549, -0xc0ae4b,
            -0xa98804, -0xfc560c, -0xff432c, -0xff6978, -0xda64dc,
            -0x743cb6, -0x3223c7, -0x14c5, -0x3ef9, -0x6800, -0xa8de
        )
    }

    init {
        mLayoutInflater = LayoutInflater.from(context)
//        mTableDataSource = tableDataSource
        val res: Resources = context.getResources()
        mColumnWidth = CommonMethods.dpToPx(120, context)
        mRowHeight = CommonMethods.dpToPx(48, context)
        mHeaderHeight = CommonMethods.dpToPx(120, context)
        mHeaderWidth = CommonMethods.dpToPx(48, context)
    }
}