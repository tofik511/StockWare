package com.stockware.activities

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import com.stockware.R
import com.stockware.fragments.*
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants

/*
    * This activity is for account
 */
class AccountTabActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        window.apply {
            statusBarColor = Color.WHITE
        }
        super.onCreate(savedInstanceState)
        //        setting view for full screen display
        setContentView(R.layout.activity_splash)

        //checking the intent and opening the requested fragment
        val frag = intent?.getStringExtra(Constants.FRAG_NAME)!!
        if (frag == (PaymentMethodFragment::class.java.name)) {
            val bundle = Bundle()
            bundle.putString(Constants.STRING, "trialEnd")
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                PaymentMethodFragment().apply { arguments=bundle }
            )
        }
     else   if (frag.equals(AddUserFragment::class.java.name))
            CommonMethods.replaceFragmentWithoutBackStack(supportFragmentManager, AddUserFragment())
        else if (frag == (AddSupplierFragment::class.java.name))
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                AddSupplierFragment()
            )
        else if (frag == (SubscriptionFragment::class.java.name))
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                SubscriptionFragment()
            )
        else if (frag == (SupplierListFragment::class.java.name))
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                SupplierListFragment()
            )
        else if (frag == (UserListFragment::class.java.name))
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                UserListFragment()
            )
        else if(frag == WebViewFragment::class.java.name){
            val bundle = Bundle()
            bundle.putString(Constants.STRING, AccountFragment::javaClass.name)
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                WebViewFragment().apply { arguments = bundle })
        }
        else if(frag == UnitsListFragment::class.java.name){
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                UnitsListFragment()
            )
        }
        else if(frag == EditProfileFragment::class.java.name){
            CommonMethods.replaceFragmentWithoutBackStack(
                supportFragmentManager,
                EditProfileFragment()
            )
        }

    }
    override fun onBackPressed() {
        val f = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        if (f is PaymentMethodFragment) {
            AlertDialog.Builder(this)
                .setMessage(getString(R.string.exitApp))
                .setCancelable(true)
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    finishAffinity()
                }
                .setNegativeButton(getString(R.string.no)) { _, _ ->
                }
                .create().show()

        }
        else
        {
            super.onBackPressed()
        }
    }
//    override fun onDestroy() {
//        super.onDestroy()
//        NotificationManagerCompat.from(this).cancelAll()
//    }
}