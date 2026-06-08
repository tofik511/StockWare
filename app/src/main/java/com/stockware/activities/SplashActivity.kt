package com.stockware.activities

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import com.stockware.R
import com.stockware.fragments.*
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants

/*
    * This is splash activity
 */
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

//        CommonMethods.addFragment(supportFragmentManager, CreateOrderUsingLibFragment())
//        CommonMethods.addFragment(supportFragmentManager, NewCreateOrderJava())


        if (ApplicationGlobal.isLogout) {
            CommonMethods.addFragment(supportFragmentManager, LoginFragment())
        } else {
            //if push clicked then we will show notifications screen

            val bundle = intent.extras
            if (bundle != null && bundle.containsKey("google.message_id")) {
                for (key in bundle.keySet()) {
                    if (bundle.get(key) != null)
                        Log.i(
                            "intent",
                            key + " : " + bundle.get(key)
                        )
                    else Log.i(
                        "intent",
                        key + " : Null"
                    )
                }
                if (ApplicationGlobal.prefsManager.isEmailVerified()) {
                    Log.d("email", "verified")
                    if (ApplicationGlobal.profile != null) {
//                        if (ApplicationGlobal.profile!!.is_email_verified == Constants.IS_EMAIL_VERIFIED) {
                            if (ApplicationGlobal.profile!!.plan_id != null && ApplicationGlobal.profile!!.plan_status == 1) {
                                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancelAll()
                                startActivity(
                                    Intent(
                                        this,
                                        MainActivity::class.java
                                    ).putExtra(Constants.PUSH_NOTIFICATION_SPLASH, true)
                                )
                                finish()
                            } else if (ApplicationGlobal.profile!!.owner_id != 0 && ApplicationGlobal.profile!!.owner_id != null) {
                                if (ApplicationGlobal.profile!!.plan_status == 1) {
                                    (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancelAll()
                                    startActivity(
                                        Intent(
                                            this,
                                            MainActivity::class.java
                                        ).putExtra(Constants.PUSH_NOTIFICATION_SPLASH, true)
                                    )
                                    finish()
                                } else {
                                    CommonMethods.showToastMessage(
                                        applicationContext,
                                        getString(R.string.paymentNotDone)
                                    )
                                }
                            }
//                        }
//                        else if (ApplicationGlobal.profile!!.owner_id != 0 && ApplicationGlobal.profile!!.plan_status == 1) {  //to confirm from backend 0 or null
//                            Log.d("here", "checkk")
//                            startActivity(Intent(applicationContext, MainActivity::class.java))
//                            finish()
//                        }
                    } else {
                        CommonMethods.replaceFragmentWithoutBackStack(
                            supportFragmentManager,
                            PaymentMethodFragment()
                        )
                    }
                } else if (ApplicationGlobal.prefsManager.isSubUser()) {
                    Log.d("here", "checkk")
                    startActivity(Intent(applicationContext, MainActivity::class.java))
                    finish()
                } else {
                    Log.d("email", "notverified")
                    CommonMethods.addFragment(
                        supportFragmentManager,
                        PaymentMethodFragment()
                    )
                }
//                // clear all notifications
//                (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancelAll()
//                startActivity(
//                    Intent(
//                        this,
//                        MainActivity::class.java
//                    ).putExtra(Constants.PUSH_NOTIFICATION_SPLASH, true)
//                )
//                finish()
            } else
                CommonMethods.addFragment(supportFragmentManager, SplashFragment())
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("intent2", intent.extras.toString())
        ApplicationGlobal.isLogout = false
        NotificationManagerCompat.from(this).cancelAll()
    }
}