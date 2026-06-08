package com.stockware.fragments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.Toolbar
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.stockware.R
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.common_toolbar.*
import kotlinx.android.synthetic.main.fragment_filter_order.*


/*
    * This fragment is for filtering the orders
    * this contains tabs with viewpagers
 */

class FilterOrderFragment : Fragment(), View.OnClickListener {

    var sortBy: Int? = null
    var filterBy: Int? = null
    var orderID: Int? = null
    var categoriesName = mutableListOf<String>()
    var supplierIds = mutableListOf<Int>()
    var send = true
    var sortBySelected: Int? = null
    var selectedCategoriesForFilter = ArrayList<String>()
    var selectedSuppliersForFilter = ArrayList<Int>()
        var filterBySelected: Int? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_filter_order, container, false)
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        toolbar.setNavigationIcon(R.drawable.back_toolbar)
        toolbar.setNavigationOnClickListener {

            if (requireArguments().containsKey(Constants.SORT) || requireArguments().containsKey(
                    Constants.SELECTED_CATEGORY )|| requireArguments().containsKey(Constants.FILTER_BY)

            ) {
                val intent = Intent(Constants.INTENT_FILTER_SELECTED_SUPPLIER)
                if (requireArguments().containsKey(Constants.SORT))
                    intent.putExtra(Constants.SORT, requireArguments().getInt(Constants.SORT))
                if (requireArguments().containsKey(Constants.SELECTED_CATEGORY)) {
                    intent.putExtra(
                        Constants.SELECTED_CATEGORY,
                        Gson().toJson(requireArguments().getStringArrayList(Constants.SELECTED_CATEGORY))
                    )
                }
                if (requireArguments().containsKey(Constants.SELECTED_SUPPLIER)) {
                    intent.putExtra(
                        Constants.SELECTED_SUPPLIER,
                        Gson().toJson(requireArguments().getIntegerArrayList(Constants.SELECTED_SUPPLIER))
                    )
                }
                if (requireArguments().containsKey(Constants.FILTER_BY))
                    intent.putExtra(Constants.FILTER_BY, requireArguments().getInt(Constants.FILTER_BY))

                intent.putExtra(Constants.FRAG_NAME, FilterOrderFragment::class.java.name)
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
            } else
                fragmentManager!!.popBackStackImmediate()
//                requireActivity().onBackPressed()
        }

        fun Toolbar.changeToolbarFont() {
            for (i in 0 until childCount) {
                val view = getChildAt(i)
                if (view is TextView && view.text == title) {
                    view.typeface = Typeface.create(
                        ResourcesCompat.getFont(requireActivity(), R.font.proxima_nova_bold),
                        Typeface.BOLD
                    )
                    break
                }
            }
        }
        toolbar.title = getString(R.string.filter)

        tabLayout!!.addTab(tabLayout!!.newTab().setText(getString(R.string.refineBy)))
        tabLayout!!.addTab(tabLayout!!.newTab().setText(getString(R.string.sortBy)))
        tabLayout!!.addTab(tabLayout!!.newTab().setText(getString(R.string.filterBy)))
        tabLayout!!.tabGravity = TabLayout.GRAVITY_FILL

        orderID = requireArguments().getInt(Constants.ORDER_ID)

        if (requireArguments().containsKey(Constants.SORT)) {
            sortBySelected = requireArguments().getInt(Constants.SORT)
        }
        if (requireArguments().containsKey(Constants.SELECTED_CATEGORY)) {
            categoriesName.addAll(requireArguments().getStringArrayList(Constants.SELECTED_CATEGORY)!!)
            selectedCategoriesForFilter =
                requireArguments().getStringArrayList(Constants.SELECTED_CATEGORY)!!
            Log.d("catFilters", "$selectedCategoriesForFilter")
        }
        if (requireArguments().containsKey(Constants.SELECTED_SUPPLIER)) {
            supplierIds.addAll(requireArguments().getIntegerArrayList(Constants.SELECTED_SUPPLIER)!!)
            selectedSuppliersForFilter =
                requireArguments().getIntegerArrayList(Constants.SELECTED_SUPPLIER)!!
            Log.d("idsFilters", "$selectedSuppliersForFilter")
        }
        if (requireArguments().containsKey(Constants.FILTER_BY)) {
            filterBySelected = requireArguments().getInt(Constants.FILTER_BY)
        }
        //viewpager initialization
        val adapter =
            ViewPagerAdapter(
                childFragmentManager,
                tabLayout!!.tabCount,
                orderID!!,
                sortBySelected,
                selectedCategoriesForFilter,
                selectedSuppliersForFilter,
                filterBySelected
            )
        vpFilters!!.offscreenPageLimit = 2
        vpFilters!!.adapter = adapter

        vpFilters!!.addOnPageChangeListener(TabLayout.TabLayoutOnPageChangeListener(tabLayout))

        tabLayout!!.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabReselected(tab: TabLayout.Tab?) {
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabSelected(tab: TabLayout.Tab) {
                vpFilters!!.currentItem = tab.position
            }

        })
        //registering receiver
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_APPLY_FILTERS)
            )

        btnDone.setOnClickListener(this)
        btnClearAll.setOnClickListener(this)

        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (requireArguments().containsKey(Constants.SORT) || requireArguments().containsKey(
                        Constants.SELECTED_CATEGORY) ||requireArguments().containsKey(Constants.FILTER_BY)
                ) {
                    val intent = Intent(Constants.INTENT_FILTER_SELECTED_SUPPLIER)
                    if (requireArguments().containsKey(Constants.SORT))
                        intent.putExtra(Constants.SORT, requireArguments().getInt(Constants.SORT))
                    if (requireArguments().containsKey(Constants.SELECTED_CATEGORY)) {
                        intent.putExtra(
                            Constants.SELECTED_CATEGORY,
                            Gson().toJson(requireArguments().getStringArrayList(Constants.SELECTED_CATEGORY))
                        )
                    }
                    if (requireArguments().containsKey(Constants.SELECTED_SUPPLIER)) {
                        intent.putExtra(
                            Constants.SELECTED_SUPPLIER,
                            Gson().toJson(requireArguments().getIntegerArrayList(Constants.SELECTED_SUPPLIER))
                        )
                    }
                    if (requireArguments().containsKey(Constants.FILTER_BY))
                        intent.putExtra(Constants.SORT, requireArguments().getInt(Constants.FILTER_BY))
                    intent.putExtra(Constants.FRAG_NAME, FilterOrderFragment::class.java.name)
                    LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent)
                } else
                    fragmentManager!!.popBackStackImmediate()
            }
        })

    }

    class ViewPagerAdapter(
        fm: FragmentManager,
        private var totalTabs: Int,
        private var orderID: Int,
        private var SortBy: Int?,
        private var selectedCategoriesForFilter: ArrayList<String>,
        private var selectedSuppliersForFilter: ArrayList<Int>,
        private var FilterBy: Int?
    ) :
        FragmentPagerAdapter(fm, FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        // this is for fragment tabs
        override fun getItem(position: Int): Fragment {
            val bundle = Bundle()
            bundle.putInt(Constants.ORDER_ID, orderID)
            if (SortBy != null)
                bundle.putInt(Constants.SORT, SortBy!!)
            if(FilterBy!=null)
                bundle.putInt(Constants.FILTER_BY, FilterBy!!)
            if (position == 0) {
                if (selectedCategoriesForFilter.size > 0) {
                    bundle.putStringArrayList(
                        Constants.SELECTED_CATEGORY,
                        selectedCategoriesForFilter
                    )
                }
                if (selectedSuppliersForFilter.size > 0) {
                    bundle.putIntegerArrayList(
                        Constants.SELECTED_SUPPLIER,
                        selectedSuppliersForFilter
                    )
                }

                return RefineByFragment().apply { arguments = bundle }
            } else if (position == 1) {
                if (SortBy != null) {
                    bundle.putInt(Constants.SORT, SortBy!!)
                    return SortByFragment().apply { arguments = bundle }
                } else
                    return SortByFragment()
            }
            else{
                if (FilterBy != null) {
                    bundle.putInt(Constants.FILTER_BY, FilterBy!!)
                    return FiltersByFragment().apply { arguments = bundle }
                } else
                    return FiltersByFragment()
            }

        }

        // this counts total number of tabs
        override fun getCount(): Int {
            return totalTabs
        }
    }

    override fun onClick(v: View?) {

        if (v == btnDone) {
            val intent1 = Intent(Constants.INTENT_FILTER_SELECTED_SUPPLIER)

            var  SelectedSuppliers= RefineByFragment.getSuppliers()
            Log.d("suppliers","$SelectedSuppliers")

            if (sortBy != null)
                intent1.putExtra(Constants.SORT, sortBy!!)
            if (RefineByFragment.getCategories().size>0) {
                intent1.putExtra(
                    Constants.SELECTED_CATEGORY,
                    Gson().toJson(RefineByFragment.getCategories())
                )
            }

            if (SelectedSuppliers.size>0) {
                intent1.putExtra(Constants.SELECTED_SUPPLIER, Gson().toJson(SelectedSuppliers))
            }
            if (filterBy != null)
                intent1.putExtra(Constants.FILTER_BY, filterBy!!)

            intent1.putExtra(Constants.FRAG_NAME, FilterOrderFragment::class.java.name)
            Log.d("send", "broad")
            if (send) {
                send = false
                LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent1)

            }

        } else if (v == btnClearAll) {

            val intent1 = Intent(Constants.INTENT_FILTER_SELECTED_SUPPLIER)
            intent1.putExtra(Constants.FRAG_NAME, "clearFilters")
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent1)


        }
    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            if (intent?.getIntExtra(Constants.SORT, -1) != -1)
                sortBy = intent?.getIntExtra(Constants.SORT, -1)
            else  if (intent.getIntExtra(Constants.FILTER_BY, -1) != -1){
                if(intent.getIntExtra(Constants.FILTER_BY, -1) == 0)
                    filterBy=null
                else
                    filterBy = intent.getIntExtra(Constants.FILTER_BY, -1)
            }

        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }
}
