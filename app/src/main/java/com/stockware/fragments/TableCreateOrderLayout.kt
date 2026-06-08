package com.stockware.fragments

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.stockware.R
import com.stockware.utils.CommonMethods


class TableCreateOrderLayout : RelativeLayout {

    var productsList: JsonArray? = null

    constructor(context: Context) : super(context) {
        // initialize the main components (TableLayouts, HorizontalScrollView, ScrollView)

    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(
        context,
        attrs,
        defStyle
    ) {
        // ...
    }

    constructor(context: Context, attrs: AttributeSet) : this(context, attrs, 0) {}

    var tableA: TableLayout? = null
    var tableB: TableLayout? = null
    var tableC: TableLayout? = null
    var tableD: TableLayout? = null
    var buttonDone: Button? = null
    var text: EditText? = null
    var horizontalScrollViewB: HorizontalScrollView? = null
    var horizontalScrollViewD: HorizontalScrollView? = null
    var scrollViewC: ScrollView? = null
    var scrollViewD: ScrollView? = null
    var headerCellsWidth: IntArray? = null

    fun loadComponents() {

        initComponents()
        setComponentsId()
        setScrollViewAndHorizontalScrollViewTag()

        // no need to assemble component A, since it is just a table
        horizontalScrollViewB!!.addView(tableB)
        scrollViewC!!.addView(tableC)
        scrollViewD!!.addView(horizontalScrollViewD)
        horizontalScrollViewD!!.addView(tableD)

        // add the components to be part of the main layout
        addComponentToMainLayout()
//        setBackgroundColor(Color.RED)
        // add some table rows
//        addTableRowToTableA()
//        addTableRowToTableB()
//        resizeHeaderHeight()
//        tableRowHeaderCellWidth
//        generateTableC_AndTable_B()   //removing from here as views are to be loaded on clicks
//        resizeBodyTableRowHeight()
    }


    // initalized components
    private fun initComponents() {
        text = EditText(context)
        tableA = TableLayout(context)
        tableB = TableLayout(context)
        tableC = TableLayout(context)
        tableD = TableLayout(context)
        horizontalScrollViewB = MyHorizontalScrollView(context)
        horizontalScrollViewD = MyHorizontalScrollView(context)
        (horizontalScrollViewB as MyHorizontalScrollView).isHorizontalScrollBarEnabled = false
        (horizontalScrollViewD as MyHorizontalScrollView).setHorizontalScrollBarEnabled(false)
        scrollViewC = MyScrollView(context)
        scrollViewD = MyScrollView(context)
        (scrollViewC as MyScrollView).isVerticalScrollBarEnabled = false
        (scrollViewD as MyScrollView).isVerticalScrollBarEnabled = false
        buttonDone = Button(context)
        tableA!!.setBackgroundColor(context.getColor(R.color.colorAccent))
        tableB!!.setBackgroundColor(context.getColor(R.color.colorAccent))
        text!!.visibility = View.GONE

//        (horizontalScrollViewB as MyHorizontalScrollView).setBackgroundColor(Color.LTGRAY)
    }

    // set essential component IDs

    @SuppressLint("ResourceType")
    private fun setComponentsId() {
        tableA!!.id = 1
        horizontalScrollViewB!!.id = 2
        horizontalScrollViewB!!.id = 7
        scrollViewC!!.id = 3
        scrollViewD!!.id = 4
        tableC!!.id = 5
        tableD!!.id = 6
        text!!.id = 8

    }

    // set tags for some horizontal and vertical scroll view
    private fun setScrollViewAndHorizontalScrollViewTag() {
        horizontalScrollViewB!!.tag = "horizontal scroll view b"
        horizontalScrollViewD!!.tag = "horizontal scroll view d"
        scrollViewC!!.tag = "scroll view c"
        scrollViewD!!.tag = "scroll view d"
    }

    // we add the components here in our TableMainLayout
    private fun addComponentToMainLayout() {
        // RelativeLayout params were very useful here
        // the addRule method is the key to arrange the components properly
        val component_Params = LayoutParams(
            0,
            0
        )
        component_Params.addRule(ALIGN_PARENT_TOP)
        val componentB_Params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT
        )
        componentB_Params.addRule(RIGHT_OF, tableA!!.id)
        val componentC_Params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT
        )
        componentC_Params.addRule(BELOW, tableA!!.id)
        val componentD_Params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT
        )
        componentD_Params.addRule(RIGHT_OF, scrollViewC!!.id)
        componentD_Params.addRule(BELOW, horizontalScrollViewB!!.id)

//        val btn_rule = LayoutParams(
//            LayoutParams.MATCH_PARENT,
//            CommonMethods.dpToPx(42, context)
//        )
//        btn_rule.addRule(BELOW, scrollViewC!!.id)

//        btn_rule.addRule(BELOW, tableD!!.id)

        // 'this' is a relative layout,
        // we extend this table layout as relative layout as seen during the creation of this class
        this.addView(tableA)
        this.addView(horizontalScrollViewB, componentB_Params)
        this.addView(scrollViewC, componentC_Params)
        this.addView(scrollViewD, componentD_Params)
        this.addView(text, component_Params)
//        this.addView(buttonDone,btn_rule)
    }


    // generate table row of table C and table D
    private fun generateTableC_AndTable_B() {
        // just seeing some header cell width
        for (x in headerCellsWidth!!.indices) {
            Log.v("TableMainLayout.java", headerCellsWidth!![x].toString() + "")
        }
        for (product in productsList!!) {
            val tableRowForTableC = tableRowForTableC(product)
//            val taleRowForTableD = taleRowForTableD(sampleObject)
            tableRowForTableC.setBackgroundColor(Color.LTGRAY)
//            taleRowForTableD.setBackgroundColor(Color.LTGRAY)
            tableC!!.addView(tableRowForTableC)
//            tableD!!.addView(taleRowForTableD)
        }
    }

    //  a TableRow for table C
    fun tableRowForTableC(product: JsonElement): TableRow {
        val params: TableRow.LayoutParams =
            TableRow.LayoutParams(headerCellsWidth!![0], LayoutParams.MATCH_PARENT)
        val tableRowForTableC = TableRow(context)
        val textView =
            bodyTextView(product.asJsonObject.get("category").toString().replace("\"", ""))
        if (product.asJsonObject.has("color")) {
            if (!product.asJsonObject.get("color")
                    .toString().replace("\"", "")
                    .isEmpty() && product.asJsonObject.get("color")
                    .toString().replace("\"", "") != "null"
            )
                tableRowForTableC.setBackgroundColor(
                    product.asJsonObject.get("color").toString()
                        .replace("\"", "").toColorInt()
                )
        }
        tableRowForTableC.addView(textView, params)
        return tableRowForTableC
    }


    // table cell standard TextView
    fun bodyTextView(label: String?): TextView {
        val bodyTextView = TextView(context)
        bodyTextView.text = label
        bodyTextView.gravity = Gravity.LEFT
        bodyTextView.width = CommonMethods.dpToPx(24, context)
        bodyTextView.setPadding(24, 24, 24, 24)
        return bodyTextView
    }

    // header standard TextView
    fun headerTextView(label: String?): TextView {
        val headerTextView = TextView(context)
        headerTextView.setTextAppearance(R.style.TextAppearance_AppCompat_Caption)
        headerTextView.setTextColor(Color.WHITE)
        headerTextView.text = label
        headerTextView.width = CommonMethods.dpToPx(116, context)
        val typeface = ResourcesCompat.getFont(context, R.font.proxima_nova_bold)
        headerTextView.typeface = typeface
        headerTextView.gravity = Gravity.CENTER_VERTICAL
        headerTextView.setPadding(24, 24, 24, 24)
        return headerTextView
    }

    // resizing TableRow height starts here
    fun resizeHeaderHeight() {
        val productNameHeaderTableRow = tableA!!.getChildAt(0) as TableRow
        val productInfoTableRow = tableB!!.getChildAt(0) as TableRow
        val rowAHeight = viewHeight(productNameHeaderTableRow)
        val rowBHeight = viewHeight(productInfoTableRow)
        val tableRow =
            if (rowAHeight < rowBHeight) productNameHeaderTableRow else productInfoTableRow
        val finalHeight = if (rowAHeight > rowBHeight) rowAHeight else rowBHeight
        matchLayoutHeight(tableRow, finalHeight)
    }

    val tableRowHeaderCellWidth: Unit
        get() {
            val tableAChildCount = (tableA!!.getChildAt(0) as TableRow).childCount
            val tableBChildCount = (tableB!!.getChildAt(0) as TableRow).childCount
            for (x in 0 until tableAChildCount + tableBChildCount) {
                if (x == 0) {
                    headerCellsWidth!![x] =
                        viewWidth((tableA!!.getChildAt(0) as TableRow).getChildAt(x))
                } else {
                    headerCellsWidth!![x] =
                        viewWidth((tableB!!.getChildAt(0) as TableRow).getChildAt(x - 1))
                }
            }
        }

    // resize body table row height
    fun resizeBodyTableRowHeight() {
        val tableC_ChildCount = tableC!!.childCount
        for (x in 0 until tableC_ChildCount) {
            val productNameHeaderTableRow = tableC!!.getChildAt(x) as TableRow
            val productInfoTableRow = tableD!!.getChildAt(x) as TableRow
            val rowAHeight = viewHeight(productNameHeaderTableRow)
            val rowBHeight = viewHeight(productInfoTableRow)
            val tableRow =
                if (rowAHeight < rowBHeight) productNameHeaderTableRow else productInfoTableRow
            val finalHeight = if (rowAHeight > rowBHeight) rowAHeight else rowBHeight
            matchLayoutHeight(tableRow, finalHeight)
        }
    }

    // match all height in a table row
    // to make a standard TableRow height
    private fun matchLayoutHeight(tableRow: TableRow, height: Int) {
        val tableRowChildCount = tableRow.childCount

        // if a TableRow has only 1 child
        if (tableRow.childCount === 1) {
            val view = tableRow.getChildAt(0)
            val params = view.layoutParams as TableRow.LayoutParams
            params.height = height - (params.bottomMargin + params.topMargin)
            return
        }

        // if a TableRow has more than 1 child
        for (x in 0 until tableRowChildCount) {
            val view = tableRow.getChildAt(x)
            val params = view.layoutParams as TableRow.LayoutParams
            if (!isTheHeighestLayout(tableRow, x)) {
                params.height = height - (params.bottomMargin + params.topMargin)
                return
            }
        }
    }

    // check if the view has the highest height in a TableRow
    private fun isTheHeighestLayout(tableRow: TableRow, layoutPosition: Int): Boolean {
        val tableRowChildCount = tableRow.childCount
        var heighestViewPosition = -1
        var viewHeight = 0
        for (x in 0 until tableRowChildCount) {
            val view = tableRow.getChildAt(x)
            val height = viewHeight(view)
            if (viewHeight < height) {
                heighestViewPosition = x
                viewHeight = height
            }
        }
        return heighestViewPosition == layoutPosition
    }

    // read a view's height
    private fun viewHeight(view: View): Int {
        view.measure(
            MeasureSpec.UNSPECIFIED,
            MeasureSpec.UNSPECIFIED
        )
        return view.measuredHeight
    }

    // read a view's width
    private fun viewWidth(view: View): Int {
        view.measure(
            MeasureSpec.UNSPECIFIED,
            MeasureSpec.UNSPECIFIED
        )
        return view.measuredWidth
    }

    // horizontal scroll view custom class
    inner class MyHorizontalScrollView(context: Context?) :
        HorizontalScrollView(context) {
        override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
            val tag = this.tag as String
            text!!.visibility = View.VISIBLE
            text!!.requestFocus()
            text!!.visibility = View.GONE
            Log.d("scroll", "horizontal")
            CommonMethods.hideKeyBoardFrom(context, text!!)
            if (tag.equals("horizontal scroll view b", ignoreCase = true)) {
                horizontalScrollViewD!!.scrollTo(l, 0)
            } else {
                horizontalScrollViewB!!.scrollTo(l, 0)
            }
        }
    }

    // scroll view custom class
    internal inner class MyScrollView(context: Context?) :
        ScrollView(context) {
        override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
            val tag = this.tag as String
//            text!!.visibility=View.VISIBLE
//            text!!.requestFocus()
//            text!!.visibility=View.GONE
            Log.d("scroll", "vertical")
            if (tag.equals("scroll view c", ignoreCase = true)) {
                if (t > 500) {
                    text!!.visibility = View.VISIBLE
                    text!!.requestFocus()
                    text!!.visibility = View.GONE
                    CommonMethods.hideKeyBoardFrom(context, text!!)
                }
                scrollViewD!!.scrollTo(0, t)

            } else {
                scrollViewC!!.scrollTo(0, t)
            }
        }
    }

}
