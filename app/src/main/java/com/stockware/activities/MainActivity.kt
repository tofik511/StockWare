package com.stockware.activities

import android.app.NotificationManager
import android.content.*
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowInsetsController
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.stockware.R
import com.stockware.dialog_fragments.AddCardForSubsFragment
import com.stockware.dialog_fragments.EmailVerifyFragment
import com.stockware.fragments.*
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.activity_main.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*


/*
    This is main activity, handles viewpager with tab layout
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

//        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
//        window.apply {
//            statusBarColor = Color.WHITE
//        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
         window?.decorView?.windowInsetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS   )
        }
        else {
            window.decorView. systemUiVisibility= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }


        window?.apply {
            statusBarColor = ContextCompat.getColor(this@MainActivity, R.color.white)
        }
        //clear notifications from status bar
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancelAll()

        tabLayout!!.addTab(tabLayout!!.newTab().setText(getString(R.string.products)))
        tabLayout!!.addTab(tabLayout!!.newTab().setText(getString(R.string.order)))
        tabLayout!!.addTab(tabLayout!!.newTab().setText(getString(R.string.notification)))
        tabLayout!!.addTab(tabLayout!!.newTab().setText(getString(R.string.account)))
        tabLayout!!.tabGravity = TabLayout.GRAVITY_FILL

        //setting drawables
        tabLayout.getTabAt(0)!!.setIcon(R.drawable.product_tab_icon_selector)
        tabLayout.getTabAt(1)!!.setIcon(R.drawable.order_tab_icon_selector)
        tabLayout.getTabAt(2)!!.setIcon(R.drawable.notification_tab_icon_selector)
        tabLayout.getTabAt(3)!!.setIcon(R.drawable.account_tab_icon_selector)

        //viewpager initialization
        val adapter =
            ViewPagerAdapter(supportFragmentManager, tabLayout!!.tabCount)
        vpMainActivity!!.adapter = adapter

        vpMainActivity.offscreenPageLimit = 3

        tabLayout!!.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabReselected(tab: TabLayout.Tab?) {
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabSelected(tab: TabLayout.Tab) {
                vpMainActivity!!.currentItem = tab.position
            }

        })

        if (intent.hasExtra(Constants.PUSH_NOTIFICATION_SPLASH)) {
            tabLayout.selectTab(tabLayout.getTabAt(2))
        }

        if (intent.hasExtra(Constants.PUSH_NOTIFICATION)) {
            handleIntent(intent)
        }

        if (!CommonMethods.isNetworkConnected(this))
            CommonMethods.showToastMessage(this, getString(R.string.networkErrorMsg))
        else{
            RestClient.get().getProfile()
                .enqueue(object : Callback<PojoProfile> {
                    override fun onFailure(
                        call: Call<PojoProfile>,
                        t: Throwable
                    ) {
                        Log.d("failure", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<PojoProfile>,
                        response: Response<PojoProfile>
                    ) {
                        if (response.body() != null && response.isSuccessful) {
                            Log.d("code", response.code().toString())
                            ApplicationGlobal.prefsManager.setProfile(
                                Gson().toJson(
                                    response.body()
                                )
                            )
                            ApplicationGlobal.profile = response.body()
                            Log.d("unseen", ApplicationGlobal.profile!!.unseen_messsage.toString())

                            if (ApplicationGlobal.profile!!.unseen_messsage != 0) {
                                tabLayout.getTabAt(2)!!.setIcon(R.drawable.notification_tab_unseen)
                            } else
                                tabLayout.getTabAt(2)!!
                                    .setIcon(R.drawable.notification_tab_icon_selector)

                            if (ApplicationGlobal.profile!!.owner_id != null && ApplicationGlobal.profile!!.is_email_verified != Constants.IS_EMAIL_VERIFIED) {
                                EmailVerifyFragment().show(
                                    supportFragmentManager,
                                    "emailVerify"
                                )
                            }
                            if(ApplicationGlobal.profile!!.is_card_added!=1){
                                if( ApplicationGlobal.profile!!.trial_ends_on!=null) {
                                    val sdf = SimpleDateFormat("yyyy-MM-dd")
                                    val currentDate = sdf.format(Date())
                                    val formatter = SimpleDateFormat("yyyy-MM-dd")
                                    val date1 = formatter.parse(currentDate)
                                    val date2 = formatter.parse(
                                        CommonMethods.getPattern(
                                            ApplicationGlobal.profile!!.trial_ends_on,
                                            "yyyy-MM-dd"
                                        )
                                    )
                                    if (date2.compareTo(date1) < 0)
                                        AddCardForSubsFragment().show(
                                            supportFragmentManager,
                                            "emailVerify"
                                        )
                                }
                            }

                            if (response.body()!!.owner_id != 0) {
                                if (response.body()!!.plan_status == 1) {
                                    if (response.body()!!.is_unsubscribed != null && response.body()!!.is_unsubscribed == 1) {

                                        val sdf = SimpleDateFormat("yyyy-MM-dd")
                                        val currentDate = sdf.format(Date())
                                        val formatter = SimpleDateFormat("yyyy-MM-dd")
                                        val date1 = formatter.parse(currentDate)
                                        val date2=formatter.parse(CommonMethods.getUTCtoLocalTime(
                                            response.body()!!.current_period_end,
                                            "yyyy-MM-dd"
                                        ))
                                        if (date2.compareTo(date1)<0)
                                        {
                                            CommonMethods.showToastMessage(
                                               this@MainActivity,
                                                getString(R.string.paymentNotDone)
                                            )
                                            ApplicationGlobal.prefsManager.logout()
                                            ApplicationGlobal.isLogout = true
                                            supportFragmentManager
                                                .popBackStack(
                                                    null,
                                                    FragmentManager.POP_BACK_STACK_INCLUSIVE
                                                )
                                            val intent = Intent(
                                                this@MainActivity,
                                                SplashActivity::class.java
                                            )
                                            intent.flags =
                                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                            startActivity(intent)
                                        }

                                    }
                                } else {
                                    CommonMethods.showToastMessage(
                                       this@MainActivity,
                                        getString(R.string.paymentNotDone)
                                    )
                                    ApplicationGlobal.prefsManager.logout()
                                    ApplicationGlobal.isLogout = true
                                    supportFragmentManager
                                        .popBackStack(
                                            null,
                                            FragmentManager.POP_BACK_STACK_INCLUSIVE
                                        )
                                    val intent = Intent(
                                        this@MainActivity,
                                        SplashActivity::class.java
                                    )
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    startActivity(intent)
                                }
                            }

                            else
                            if(ApplicationGlobal.profile!!.is_unsubscribed!=null &&ApplicationGlobal.profile!!.is_unsubscribed==1){
                                val sdf = SimpleDateFormat("yyyy-MM-dd")
                                val currentDate = sdf.format(Date())
                                val formatter = SimpleDateFormat("yyyy-MM-dd")
                                val date1 = formatter.parse(currentDate)
                                val date2=formatter.parse(CommonMethods.getUTCtoLocalTime(
                                    ApplicationGlobal.profile!!.current_period_end,
                                    "yyyy-MM-dd"
                                ))
                                if (date2.compareTo(date1)<0)
                              {
                                    ApplicationGlobal.prefsManager.logout()
                                    ApplicationGlobal.isLogout = true
                                    supportFragmentManager
                                        .popBackStack(
                                            null,
                                            FragmentManager.POP_BACK_STACK_INCLUSIVE
                                        )
                                    val intent = Intent(
                                        this@MainActivity,
                                        SplashActivity::class.java
                                    )
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    startActivity(intent)
                                }
                            }
                        else    if (ApplicationGlobal.profile!!.plan_status == 0 || ApplicationGlobal.profile!!.deactivated_at != null) {
                                ApplicationGlobal.prefsManager.logout()
                                ApplicationGlobal.isLogout = true
                                supportFragmentManager
                                    .popBackStack(
                                        null,
                                        FragmentManager.POP_BACK_STACK_INCLUSIVE
                                    )
                                val intent = Intent(
                                    this@MainActivity,
                                    SplashActivity::class.java
                                )
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                startActivity(intent)
                            }


                        } else {
                            CommonMethods.showErrorMessage(
                                this@MainActivity,
                                response.errorBody()!!, response.code().toString(),this@MainActivity,supportFragmentManager
                            )
                        }
                    }
                })
    }

        //Registering broadcast Receiver
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_NOTIFICATION)
            )
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(
                broadCastReceiverAddCard,
                IntentFilter(Constants.INTENT_FILTER_ADD_CARD)
            )
    }


    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            Log.d("onrrec","yes")
           if(intent?.getStringExtra(Constants.FRAG_NAME).equals( NotificationFragment::class.java.name))
                   tabLayout.getTabAt(2)!!.setIcon(R.drawable.notification_tab_icon_selector)
            else
               tabLayout.getTabAt(2)!!.setIcon(R.drawable.notification_tab_unseen)
        }
    }  //BroadCast Receiver
    val broadCastReceiverAddCard = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            Log.d("onrrec","yes")
            val intent = Intent(this@MainActivity, AccountTabActivity::class.java)
            intent.putExtra(
                Constants.FRAG_NAME, (PaymentMethodFragment::class.java.name)
            )
            startActivity(intent)
        }
    }

    private fun handleIntent(intent: Intent) {
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancelAll()
        tabLayout.selectTab(tabLayout.getTabAt(2))
        // clear all notifications

    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent!!)
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(broadCastReceiver)
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(broadCastReceiverAddCard)
        NotificationManagerCompat.from(this).cancelAll()
    }

    override fun onBackPressed() {
        if (tabLayout.selectedTabPosition != 0) {
            tabLayout.getTabAt(0)?.select()
        } else {
            super.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()

        vpMainActivity!!.currentItem = tabLayout.selectedTabPosition
    }

    class ViewPagerAdapter(
        fm: FragmentManager,
        private var totalTabs: Int
    ) :
        FragmentPagerAdapter(fm, FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        // this is for fragment tabs
        override fun getItem(position: Int): Fragment {
            when (position) {
                0 -> {
//                    return NewCreateOrder2()
                    return CategoryFragment()
                }
                1 -> {
                    return OrderFragment()
                }
                2 -> {
                    return NotificationFragment()
                }
                else -> return AccountFragment()
            }
        }

        // this counts total number of tabs
        override fun getCount(): Int {
            return totalTabs
        }
    }


}