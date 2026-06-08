package com.stockware.fragments

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.util.Log
import com.stockware.R
import com.stockware.activities.MainActivity
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.fragment_splash.*
import java.text.SimpleDateFormat
import java.util.*


/*
    * this is splash fragment
 */
class SplashFragment : BaseFragment() {


    override fun getLayout(): Int {
        setStatusBarTransparent()
        return R.layout.fragment_splash
    }

    override fun endMenuTextItemClicked() {
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        //spannable string for color change
        val appName = SpannableString(getString(R.string.app_name))
        appName.setSpan(
            ForegroundColorSpan(requireContext().getColor(R.color.colorAccent)),
            0,
            5,
            0
        )
        SpannableStringBuilder().append(appName)
        tvSplashLogo.text = appName

        //working of progress bar
        Thread(Runnable {
            var progress = 0
            while (progress <= 100) {
                try {
                    Thread.sleep(200)
                    splash_screen_progress_bar.progress = progress
                } catch (e: Exception) {
                    e.printStackTrace()

                }
                progress += 20
            }

            //after completion of progressBar calling next fragment
            if (!ApplicationGlobal.prefsManager.isLogin()) {
                CommonMethods.replaceFragmentWithoutBackStack(
                    requireActivity().supportFragmentManager,
                    IntroViewPagerFragment()
                )
            } else {
                if (ApplicationGlobal.prefsManager.isEmailVerified() && ApplicationGlobal.prefsManager.getPlanId()!=null && ApplicationGlobal.prefsManager.getPlanId()!="") {

                        val intent = Intent(context, MainActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                       //clearing this activity on creation of new one
                }
                else if(ApplicationGlobal.prefsManager.isSubUser()){
                    val intent = Intent(context, MainActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
//                else if(ApplicationGlobal.prefsManager.getPlanId()!=""){ //to correct
//                    Log.d("check","here2")
//                    val intent = Intent(context, MainActivity::class.java)
//                    startActivity(intent)
//                    requireActivity().finish()
//                }
                else{
                    CommonMethods.replaceFragmentWithoutBackStack(
                        requireActivity().supportFragmentManager, PaymentMethodFragment(
                        )
                    )
                }
//

            }
        }).start()

    }
}

