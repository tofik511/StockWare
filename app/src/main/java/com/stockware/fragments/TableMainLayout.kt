package com.stockware.fragments

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.Field
import java.text.DecimalFormat
import java.util.*


class TableMainLayout : RelativeLayout {
    var headers: ArrayList<Field>? = null
    var productsList: JsonArray? = null

    private val hashMapColors = HashMap<String, String>()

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

    // set the header titles

    var tableA: TableLayout? = null
    var tableB: TableLayout? = null
    var tableC: TableLayout? = null
    var tableD: TableLayout? = null
    var horizontalScrollViewB: HorizontalScrollView? = null
    var horizontalScrollViewD: HorizontalScrollView? = null
    var scrollViewC: ScrollView? = null
    var scrollViewD: ScrollView? = null
    var headerCellsWidth: IntArray? = null

    fun loadComponents(
        productsFieldHeader: ArrayList<Field>,
        products: JsonArray
    ) {
        headers = productsFieldHeader
        productsList = products
        headerCellsWidth = IntArray(headers!!.size)

        hashMapColors.clear()
        hashMapColors.put("#ffadad", "Pink")
        hashMapColors.put("#ffd6a5", "Orange")
        hashMapColors.put("#fdffb6", "Yellow")
        hashMapColors.put("#caffbf", "Green")
        hashMapColors.put("#a0c4ff", "Blue")
        hashMapColors.put("#ffc6ff", "Purple")
        hashMapColors.put("#D9D9D9", "Grey")
        hashMapColors.put("#ffffff", "White")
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
        addTableRowToTableA()
        addTableRowToTableB()
        resizeHeaderHeight()
        tableRowHeaderCellWidth

        generateTableC_AndTable_B()
        resizeBodyTableRowHeight()
            Handler(Looper.getMainLooper()).postDelayed({
                CommonMethods.dismissProgressDialog()
            }, 100)
    }


    // initalized components
    private fun initComponents() {
        tableA = TableLayout(context)
        tableB = TableLayout(context)
        tableC = TableLayout(context)
        tableD = TableLayout(context)
        horizontalScrollViewB = MyHorizontalScrollView(context)
        horizontalScrollViewD = MyHorizontalScrollView(context)
        (horizontalScrollViewB as MyHorizontalScrollView).setHorizontalScrollBarEnabled(false)
        (horizontalScrollViewD as MyHorizontalScrollView).setHorizontalScrollBarEnabled(false)
        scrollViewC = MyScrollView(context)
        scrollViewD = MyScrollView(context)
        (scrollViewC as MyScrollView).setVerticalScrollBarEnabled(false)
        (scrollViewD as MyScrollView).setVerticalScrollBarEnabled(false)
        (horizontalScrollViewB as MyHorizontalScrollView).setBackgroundColor(Color.TRANSPARENT)

    }

    // set essential component IDs
    @SuppressLint("ResourceType")
    private fun setComponentsId() {
        tableA!!.id = 1
        horizontalScrollViewB!!.id = 2
        scrollViewC!!.id = 3
        scrollViewD!!.id = 4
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

        // 'this' is a relative layout,
        // we extend this table layout as relative layout as seen during the creation of this class
        this.addView(tableA)
        this.addView(horizontalScrollViewB, componentB_Params)
        this.addView(scrollViewC, componentC_Params)
        this.addView(scrollViewD, componentD_Params)
    }

    private fun addTableRowToTableA() {
        tableA!!.addView(componentATableRow())
    }

    private fun addTableRowToTableB() {
        tableB!!.addView(componentBTableRow())
    }

    // generate table row of table A
    fun componentATableRow(): TableRow {    //for ist(0*0)
        val componentATableRow = TableRow(context)
        val params: TableRow.LayoutParams = TableRow.LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.MATCH_PARENT
        )
        val textView = headerTextView(headers!![1].field_name_to_display, 1)
        textView.layoutParams = params
        textView.setBackgroundColor(Color.RED)
        componentATableRow.addView(textView)
        return componentATableRow
    }

    // generate table row of table B
    fun componentBTableRow(): TableRow {
        val componentBTableRow = TableRow(context)
        val headerFieldCount = headers!!.size
        val params: TableRow.LayoutParams = TableRow.LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.MATCH_PARENT
        )
//        val params1: TableRow.LayoutParams = TableRow.LayoutParams(
//            244,
//            LayoutParams.MATCH_PARENT
//        )

        for (x in 2 until headerFieldCount) {
            val textView = headerTextView(headers!![x].field_name_to_display, x)
//            if(headers!![x].field_type==Constants.BOOLEAN
//            )
//                textView.layoutParams = params1
//            else
            textView.layoutParams = params
            textView.setBackgroundColor(Color.RED)
            componentBTableRow.addView(textView)
        }
        return componentBTableRow
    }

    // generate table row of table C and table D
    // generate table row of table C and table D
    private fun generateTableC_AndTable_B() {
        // just seeing some header cell width
        for (product in productsList!!) {
            tableC!!.addView(tableRowForTableC(product))
            tableD!!.addView(taleRowForTableD(product))
        }

    }

    // a TableRow for table C
    fun tableRowForTableC(product: JsonElement): TableRow {
        val params: TableRow.LayoutParams = TableRow.LayoutParams(
                        CommonMethods.dpToPx(headers!![1].field_width, context),
                        LayoutParams.MATCH_PARENT
                    )
        val tableRowForTableC = TableRow(context)
        val textView =
            bodyTextView(
                product.asJsonObject.get("product").toString().replace("\"", ""),
                0,
                0,
                0,
                0, headers!![1].field_width
            )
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
        tableRowForTableC.addView(textView,params)
        return tableRowForTableC
    }

    fun taleRowForTableD(product: JsonElement): TableRow {
        val taleRowForTableD = TableRow(context)
        var textViewB: TextView? = null
        var checkBox:CheckBox?=null
        var check=false

        for (i in 2..headers!!.size - 1) {
            var params: TableRow.LayoutParams? = null
                params =
                    TableRow.LayoutParams(
                        CommonMethods.dpToPx(headers!![i].field_width, context),
                        LayoutParams.MATCH_PARENT
                    )
            val field = headers!![i]
            if (field.field_id.toLowerCase()
                    .equals("color") && !product.asJsonObject.get(field.field_id)
                    .toString().replace("\"", "")
                    .isEmpty() && product.asJsonObject.get(field.field_id)
                    .toString().replace("\"", "") != "null"
            ) {
                taleRowForTableD.setBackgroundColor(
                    product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").toColorInt()
                )
                textViewB = bodyTextView(
                    hashMapColors.get(
                        product.asJsonObject.get(field.field_id).toString()
                            .replace("\"", "")
                    ), 0, 0, 0, 0, headers!![i].field_width
                )

            } else if (field.field_type == 3) {
                check=true
                if (product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").toLowerCase().equals("true") ||
                    product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").toLowerCase().equals("yes") ||
                    product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").equals("1")
                )
                    checkBox=checkBox(true,headers!![i].field_width)
//                    textViewB = bodyTextView(context.getString(R.string.yes), 0, 0, 0, 0, 116)
                else
                    checkBox=checkBox(false,headers!![i].field_width)
//                    textViewB = bodyTextView(context.getString(R.string.no), 0, 0, 0, 0, 116)
            } else if (field.field_type==Constants.PRICE
            ) {
                if (product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").equals("null") ||
                    product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").equals("")
                ) {
                    textViewB = bodyTextView(
                        "",
                        R.drawable.doller_icon,
                        0,
                        0,
                        0,
                        116
                    )
                } else {
                    var df = DecimalFormat("0.00")
                    textViewB = bodyTextView(
                        df.format(
                            product.asJsonObject.get(field.field_id).toString()
                                .replace("\"", "").toDouble()
                        ).toString(),
                        R.drawable.doller_icon,
                        0,
                        0,
                        0,
                        headers!![i].field_width

                    )
                }

            } else if (field.field_id.equals("margin")) {

                if (product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").equals("null")
                ) {
                    textViewB = bodyTextView(
                        "",
                        0,
                        0,
                        R.drawable.percentage_icon,
                        0,
                        116

                    )
                } else {
                    textViewB = bodyTextView(
                        product.asJsonObject.get(field.field_id).toString()
                            .replace("\"", ""),
                        0,
                        0,
                        R.drawable.percentage_icon,
                        0,
                        headers!![i].field_width

                    )
                }

            } else if (field.field_id.equals("notes")) {
                if (product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", "").equals("null")
                ) {
                    textViewB = bodyTextView("", 0, 0, 0, 0, 200)
                } else {
                    textViewB = bodyTextView(
                        product.asJsonObject.get(field.field_id).toString()
                            .replace("\"", ""),
                        0, 0, 0, 0, headers!![i].field_width
                    )
                }
            }
                else if (product.asJsonObject.get(field.field_id).toString()
                    .replace("\"", "").equals("null")
            ) {

                textViewB = bodyTextView("", 0, 0, 0, 0, 116)
            } else {
                textViewB = bodyTextView(
                    product.asJsonObject.get(field.field_id).toString()
                        .replace("\"", ""), 0, 0, 0, 0, headers!![i].field_width
                )
            }
            if (headerCellsWidth!![i] == 0) {
                if (i != 0)
                 {   params = TableRow.LayoutParams(
                        headerCellsWidth!![i - 1],
                     LayoutParams.MATCH_PARENT
                        )}
                else
                  {  params = TableRow.LayoutParams(
                        headerCellsWidth!![i + 1],
                      LayoutParams.MATCH_PARENT
                    )}
            }
//            taleRowForTableD.addView(textViewB)
            if(check)
            {
                taleRowForTableD.addView(checkBox,params)
                check=false
            }
            else
            taleRowForTableD.addView(textViewB,params)

        }

        return taleRowForTableD
    }


    // table cell standard TextView
    fun bodyTextView(
        label: String?,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        width: Int
    ): TextView {
        val bodyTextView =TextView(context)
        bodyTextView.width = CommonMethods.dpToPx(width, context)
        bodyTextView.height = CommonMethods.dpToPx(42, context)
        bodyTextView.maxLines=2
        bodyTextView.gravity = Gravity.CENTER_VERTICAL
        bodyTextView.ellipsize = TextUtils.TruncateAt.END
        bodyTextView.setTextColor(context.getColor(R.color.primaryTextColor))
        bodyTextView.setTextAppearance(R.style.TextAppearance_AppCompat_Body1)
        bodyTextView.text = label
        bodyTextView.background = ContextCompat.getDrawable(context, R.drawable.rectangle)
        bodyTextView.setCompoundDrawablesWithIntrinsicBounds(
            left,
            top,
            right,
            bottom
        )
        bodyTextView.setPadding(8, 0, 8, 0)
        val typeface = ResourcesCompat.getFont(context, R.font.proximanova_regular)
        bodyTextView.typeface = typeface
        return bodyTextView
    }

    fun checkBox(value: Boolean, fieldWidth: Int):CheckBox{
        val checkbox = CheckBox(context)
        checkbox.background=ContextCompat.getDrawable(context, R.drawable.rectangle)
        checkbox.width = CommonMethods.dpToPx(fieldWidth, context)
        checkbox.height = CommonMethods.dpToPx(42, context)
        checkbox.isClickable=false
        checkbox.gravity = Gravity.CENTER_VERTICAL
//        checkbox.width = CommonMethods.dpToPx(24, context)
        checkbox.isFocusable=false
        if(value)
            checkbox.isChecked=true
        else
            checkbox.isChecked=false
        return checkbox
    }

    // header standard TextView
    fun headerTextView(label: String?, x: Int): TextView {
        val headerTextView = TextView(context)
        headerTextView.width = CommonMethods.dpToPx(headers!![x].field_width, context)
        headerTextView.height = CommonMethods.dpToPx(36, context)

        headerTextView.ellipsize = TextUtils.TruncateAt.END
        headerTextView.maxLines=2
        headerTextView.setTextAppearance(R.style.TextAppearance_AppCompat_Caption)
        headerTextView.setTextColor(Color.WHITE)
        val typeface = ResourcesCompat.getFont(context, R.font.proxima_nova_bold)
        headerTextView.typeface = typeface
        headerTextView.gravity = Gravity.CENTER_VERTICAL
        headerTextView.setPadding(8, 0, 8, 0)
        headerTextView.text = label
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
    internal inner class MyHorizontalScrollView(context: Context?) :
        HorizontalScrollView(context) {
        override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
            val tag = this.tag as String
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
            if (tag.equals("scroll view c", ignoreCase = true)) {
                scrollViewD!!.scrollTo(0, t)
            } else {
                scrollViewC!!.scrollTo(0, t)
            }
        }
    }
//    private fun setWidth(view: View, fieldWidth: Int) {
//        val layoutParams = view.layoutParams
//        layoutParams.width =
//            CommonMethods.dpToPx(fieldWidth, this)
//        view.layoutParams = layoutParams
//    }
}