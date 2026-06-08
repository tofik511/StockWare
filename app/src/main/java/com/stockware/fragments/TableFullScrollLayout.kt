package com.stockware.fragments



import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.gson.JsonArray
import com.stockware.R
import com.stockware.utils.CommonMethods


class TableFullScrollLayout : RelativeLayout {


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

    var tableB: TableLayout? = null
    var tableD: TableLayout? = null
    var buttonDone: Button? = null
    var text: EditText? = null
    var horizontalScrollViewB: HorizontalScrollView? = null
    var horizontalScrollViewD: HorizontalScrollView? = null
    var scrollViewB: ScrollView? = null
    var scrollViewD: ScrollView? = null
    var headerCellsWidth: IntArray? = null

    fun loadComponents() {
        initComponents()
        setComponentsId()
        setScrollViewAndHorizontalScrollViewTag()

        // no need to assemble component A, since it is just a table
//        horizontalScrollViewB!!.addView(tableB)
        scrollViewD!!.addView(horizontalScrollViewD)
        horizontalScrollViewD!!.addView(tableD)

        // add the components to be part of the main layout
        addComponentToMainLayout()
    }


    // initalized components
    private fun initComponents() {
        text = EditText(context)
        tableB = TableLayout(context)
        tableD = TableLayout(context)
        horizontalScrollViewB = MyHorizontalScrollView(context)
        horizontalScrollViewD = MyHorizontalScrollView(context)
        (horizontalScrollViewB as MyHorizontalScrollView).isHorizontalScrollBarEnabled = false
        (horizontalScrollViewD as MyHorizontalScrollView).setHorizontalScrollBarEnabled(false)
        scrollViewD = MyScrollView(context)
        (scrollViewD as MyScrollView).isVerticalScrollBarEnabled = false
        buttonDone = Button(context)
        tableB!!.setBackgroundColor(context.getColor(R.color.colorAccent))
        text!!.visibility = View.GONE

    }

    // set essential component IDs

    @SuppressLint("ResourceType")
    private fun setComponentsId() {
        horizontalScrollViewB!!.id = 2
        horizontalScrollViewB!!.id = 7
        scrollViewD!!.id = 4
        tableD!!.id = 6
        text!!.id = 8

    }

    // set tags for some horizontal and vertical scroll view
    private fun setScrollViewAndHorizontalScrollViewTag() {
        horizontalScrollViewB!!.tag = "horizontal scroll view b"
        horizontalScrollViewD!!.tag = "horizontal scroll view d"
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
        val componentD_Params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT
        )
        componentD_Params.addRule(BELOW, horizontalScrollViewB!!.id)
        this.addView(horizontalScrollViewB, componentB_Params)
        this.addView(scrollViewD, componentD_Params)
        this.addView(text, component_Params)
    }

    // resizing TableRow height starts here
    fun resizeHeaderHeight() {
        val productInfoTableRow = tableD!!.getChildAt(0) as TableRow
val rowBHeight = viewHeight(productInfoTableRow)
  val tableRow =  productInfoTableRow
        val finalHeight = rowBHeight
        matchLayoutHeight(tableRow, finalHeight)
    }



    // resizing TableRow height starts here
    fun resizeHeaderHeightCOl() {
        val row = tableD!!.getChildAt(0) as TableRow
val finalHeight=viewHeight(row.getChildAt(0))
          matchLayoutHeight(row, finalHeight)

    }


    val tableRowHeaderCellWidth: Unit
        get() {
            val tableBChildCount = (tableD!!.getChildAt(0) as TableRow).childCount
            for (x in 0 until tableBChildCount) {
                    headerCellsWidth!![x] =
                        viewWidth((tableD!!.getChildAt(0) as TableRow).getChildAt(x ))
//                }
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
//                scrollViewC!!.scrollTo(0, t)
            }
        }
    }

}
