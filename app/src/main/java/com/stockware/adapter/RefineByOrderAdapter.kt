package com.stockware.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.stockware.R
import com.stockware.utils.Constants
import com.stockware.webservices.RefineData
import kotlinx.android.synthetic.main.item_header_refine_by.view.*
import kotlinx.android.synthetic.main.item_text_list.view.*


/*
    *RecyclerViewAdapter for adding categories suppliers
 */
class RefineByOrderAdapter :
    RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private val TYPE_HEADER = 1
    private val TYPE_TEXT = 2


    val intent = Intent(Constants.INTENT_FILTER_APPLY_FILTERS)
    private var checkedPosition = -1
    var saveCheckedPositions = mutableListOf<Int>()

    private var checkedPositionSupplier = -1
    private val context: Context
    private val categories: List<RefineData>
    private val suppliers: List<RefineData>
    private val dataToDisplay = mutableListOf<RefineData>()
    private var areCategoriesVisible = false
    private var areSuppliersVisible = false


    constructor(
        context: Context,
        categories: List<RefineData>,
        suppliers: List<RefineData>,
        categoriesNamesSelected: java.util.ArrayList<String>,
        suppliersIdSelected: ArrayList<Int>
    ) {
        this.context = context
        this.categories = categories
        this.suppliers = suppliers
        dataToDisplay.add(RefineData("Categories", -1, null, null))
        dataToDisplay.add(RefineData(null, null, "Suppliers", -1))
//        dataToDisplay.add(RefineData(null, null, "Filters", -1))

        if (categoriesNamesSelected.size > 0) {
            areCategoriesVisible = true
            dataToDisplay.addAll(categories)
            for (name in categoriesNamesSelected) {
                val item = dataToDisplay.find { it.category == name }
                val position = dataToDisplay.indexOf(item)
                dataToDisplay[position].isChecked = true
            }
        }
        if (suppliersIdSelected.size > 0) {
            areSuppliersVisible = true
            dataToDisplay.addAll(suppliers)
            for (id in suppliersIdSelected) {
                val item = dataToDisplay.find { it.supplier_id == id }
                val position = dataToDisplay.indexOf(item)
                dataToDisplay[position].isChecked = true
            }
        }

    }

    override fun getItemViewType(position: Int): Int {
        return if (dataToDisplay[position].supplier_id == -1 || dataToDisplay[position].category_id == -1) {
            TYPE_HEADER
        } else {
            TYPE_TEXT
        }
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(
                LayoutInflater.from(context)
                    .inflate(R.layout.item_header_refine_by, viewGroup, false)
            ).apply { init() }
        } else {
            TextViewHolder(
                LayoutInflater.from(context).inflate(R.layout.item_text_list, viewGroup, false)
            ).apply { init() }

        }
    }

    override fun getItemCount(): Int {
        return dataToDisplay.size
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val data = dataToDisplay[position]
        if (holder.itemViewType == TYPE_HEADER) {
            val itemView = (holder as HeaderViewHolder).itemView
            if (data.category != null)
                itemView.tvHeading.text = data.category
            else
                itemView.tvHeading.text = data.supplier
            var isSelected = false
            if (position == 0 && areCategoriesVisible)
                isSelected = true
            else if (position > 0 && areSuppliersVisible)
                isSelected = true
            if (isSelected) {
                itemView.tvHeading.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.colorAccent
                    )
                )
                itemView.ivDropDown.setImageResource(R.drawable.selectd_arrow_filter)
            } else {
                itemView.tvHeading.setTextColor(
                    ContextCompat.getColor(
                        context,
                        R.color.secondaryTextColor
                    )
                )
                itemView.ivDropDown.setImageResource(R.drawable.arrow_down_filter)
            }
        } else {
            val itemView = (holder as TextViewHolder).itemView
            itemView.checkbox.isChecked = data.isChecked
            if (data.supplier_id == null) {
                itemView.tvList.text = data.category
            } else if (data.category_id == null) {

                itemView.tvList.text = data.supplier
            }


        }
    }


    inner class HeaderViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            itemView.rlHeader.setOnClickListener {
                if (adapterPosition == 0) {
                    if (!areCategoriesVisible) {
                        areCategoriesVisible = true
                        dataToDisplay.addAll(1, categories)
                    } else {
                        areCategoriesVisible = false
                        checkedPosition = -1
                        dataToDisplay.removeAll(categories)
                    }
                    checkedPositionSupplier = -1
                } else {
                    if (!areSuppliersVisible) {
                        areSuppliersVisible = true
                        dataToDisplay.addAll(suppliers)
                    } else {
                        areSuppliersVisible = false
                        checkedPositionSupplier = -1
                        dataToDisplay.removeAll(suppliers)
                    }
                    checkedPosition = -1
                }
                notifyDataSetChanged()

            }
        }
    }

    inner class TextViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        fun init() {
            itemView.tvList.setOnClickListener {
                if (dataToDisplay[adapterPosition].isChecked) {
                    dataToDisplay[adapterPosition].isChecked = false
                } else dataToDisplay[adapterPosition].isChecked = true
                notifyDataSetChanged()
            }

            itemView.checkbox.setOnCheckedChangeListener { buttonView, isChecked ->
                if (buttonView.isPressed) {
                    dataToDisplay[adapterPosition].isChecked = isChecked
                    notifyDataSetChanged()
                }

            }
        }

    }

    fun getCheckedSuppliers(): List<Int> {
        val list = ArrayList<Int>()
        for (data in dataToDisplay) {
            if (data.supplier_id != null && data.isChecked)
                list.add(data.supplier_id)
        }
        return list
    }

    fun getCheckedCategories(): List<String> {
        val list = ArrayList<String>()
        for (data in dataToDisplay) {
            if (data.category_id != null && data.isChecked)
                list.add(data.category!!)
        }
        return list
    }

}
