package com.stockware.fragments

import android.annotation.TargetApi
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.stockware.R
import kotlinx.android.synthetic.main.fragment_intro_child.*


/*
    this fragment is viewed inside the viewpager
 */

class IntroChildFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the common_toolbar for this fragment
        return inflater.inflate(R.layout.fragment_intro_child, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        val screenHeight = resources.displayMetrics.heightPixels
        val screenWidth = resources.displayMetrics.widthPixels
        Log.d("screenHeight","$screenHeight")
        Log.d("screenWidth","$screenWidth")
        val vto = ivIntro1.viewTreeObserver
        vto.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                    ivIntro1.viewTreeObserver
                        .removeOnGlobalLayoutListener(this)
                } else {
                    ivIntro1.viewTreeObserver
                        .removeGlobalOnLayoutListener(this)
                }

                val width = ivIntro1.measuredWidth
                val height = width * 0.75       //setting height dynaically
                val params =
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                params.height = height.toInt() //left, top, right, bottom
                ivIntro1.layoutParams = params
            }
        })


        //getting position from argument and setting data according to position
        when (arguments!!.getInt("position")) {
            0 -> {
                ivIntro1.setImageResource(R.drawable.welcome_screen_one)
                tvManageOrder.text = getString(R.string.manageYourStock)
                tvManageOrderMsg.text = getString(R.string.dummyMsg)
            }
            1 -> {
                ivIntro1.setImageResource(R.drawable.welcome_screen_two)
                tvManageOrder.text = getString(R.string.customiseFields)
                tvManageOrderMsg.text = getString(R.string.msg2)
            }
            else -> {
                ivIntro1.setImageResource(R.drawable.welcome_screen_three)
                tvManageOrder.text = getString(R.string.freeTrial)
                tvManageOrderMsg.text = getString(R.string.msg3)
            }
        }

    }

}