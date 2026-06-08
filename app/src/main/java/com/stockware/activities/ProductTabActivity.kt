package com.stockware.activities

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.stockware.R
import com.stockware.fragments.InventoryFragment
import com.stockware.fragments.InventoryTrial
import com.stockware.fragments.TemplateFragment
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants

/*
    *This activity is for product tab
 */
class ProductTabActivity : AppCompatActivity() {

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
            statusBarColor = ContextCompat.getColor(this@ProductTabActivity, R.color.white)
        }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val frag: String =
            intent?.getStringExtra(Constants.FRAG_NAME)!!

        val bundle = Bundle()
        bundle.putInt("category_id", intent.getIntExtra("category_id", 0))
        bundle.putString("categoryName", intent.getStringExtra("categoryName"))

        when (frag) {
            InventoryFragment::class.java.name -> CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,

//                InventoryFragment().apply { arguments=bundle }
                InventoryTrial().apply { arguments=bundle }
            )
            TemplateFragment::class.java.name -> CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                TemplateFragment()
            )
        }

    }

//    override fun onDestroy() {
//        super.onDestroy()
//        NotificationManagerCompat.from(this).cancelAll()
//    }
}