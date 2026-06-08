package com.stockware.activities

import android.app.AlertDialog
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.stockware.R
import com.stockware.fragments.*
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.FieldCreate

/*
    *Order tab activity for handling order screens
 */
class OrderTabActivity : AppCompatActivity() {
    companion object {
        var createFieldsList = ArrayList<FieldCreate>()

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window?.decorView?.windowInsetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS   )
        }
        else {
            window.decorView. systemUiVisibility= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }


        window?.apply {
            statusBarColor = ContextCompat.getColor(this@OrderTabActivity, R.color.white)
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)


        val bundle = Bundle()
        val frag: String =
            intent?.getStringExtra(Constants.FRAG_NAME)!!

        if (frag.equals(CommentsFragment::class.java.name)) {
            bundle.putInt(Constants.ORDER_ID, intent?.getIntExtra(Constants.ORDER_ID, -1)!!)
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                CommentsFragment().apply { arguments = bundle }
            )
        } else if (frag.equals(SelectProductsFragment::class.java.name)) {
            bundle.putInt(Constants.ORDER_ID, intent?.getIntExtra(Constants.ORDER_ID, -1)!!)
            bundle.putString("activityName", "OrderTabActivity")
//            val selectProductsFragment = SelectProductsFragment()
//            selectProductsFragment.setArguments(bundle)
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                SelectProductsFragment().apply { arguments = bundle }
            )

        } else if (frag.equals(SelectSupplierFragment::class.java.name)) {
            bundle.putInt(Constants.ORDER_ID, intent?.getIntExtra(Constants.ORDER_ID, -1)!!)
            bundle.putString("activityName", "OrderTabActivity")
//            val selectSupplierFragment = SelectSupplierFragment()
//            selectSupplierFragment.setArguments(bundle)
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                SelectSupplierFragment().apply { arguments = bundle }
            )

        }
//        else if (frag.equals(OrderDetailFragment::class.java.name)) {
//            bundle.putInt(Constants.ORDER_ID, intent?.getIntExtra(Constants.ORDER_ID, -1)!!)
////            val orderDetailFragment = OrderDetailFragment()
////            orderDetailFragment.setArguments(bundle)
//            CommonMethods.replaceFragmentWithoutBackStack(
//                supportFragmentManager,
//                OrderDetailFragment().apply { arguments = bundle }
//            )
//        }
        else if (frag == (CreateOrderScrollFragment::class.java.name)) {
            bundle.putString(Constants.ORDER_CREATE_DATE, intent.getStringExtra(Constants.ORDER_CREATE_DATE))
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                CreateOrderScrollFragment().apply { arguments = bundle }
            )
        }

//            CommonMethods.replaceFragmentWithoutBackStack(
//                supportFragmentManager,
//                CreateOrderFragment()
//            )
        else if (frag == (TemplateFragment::class.java.name)) {
            bundle.putString(Constants.ORDER_CREATE_DATE, intent.getStringExtra(Constants.ORDER_CREATE_DATE))
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                TemplateFragment().apply { arguments = bundle }
            )
        }
        else if (frag == (NewOrderDetailFragment::class.java.name)) {
        bundle.putInt(Constants.ORDER_ID, intent?.getIntExtra(Constants.ORDER_ID, -1)!!)
        CommonMethods.replaceFragmentWithoutBackStack(
            supportFragmentManager,
            NewOrderDetailFragment().apply { arguments = bundle }
        )
    }
    }



}