package com.stockware.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.stockware.R
import com.stockware.utils.CommonMethods
import kotlinx.android.synthetic.main.fragment_intro_view_pager.*

/*
    This fragment handles introduction screens with viewPager
 */

class IntroViewPagerFragment : BaseFragment() {


    override fun getLayout(): Int {
        setStatusBarTransparent()
        return R.layout.fragment_intro_view_pager
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        //setting adapter to viewPager
        vpIntroScreens!!.adapter = MyAdapter(requireFragmentManager())
        vpIntroScreens.beginFakeDrag() //for disabling swipe

        //setting onClickListener with respect to ViewPager
        btnViewPager.setOnClickListener(View.OnClickListener {
            when (vpIntroScreens.currentItem) {
                0 -> {
                    ivDot1.setImageResource(R.drawable.default_dot)
                    ivDot2.setImageResource(R.drawable.selected_dot)
                    ivDot3.setImageResource(R.drawable.default_dot)
                    vpIntroScreens.currentItem = 1
                }
                1 -> {
                    ivDot1.setImageResource(R.drawable.default_dot)
                    ivDot2.setImageResource(R.drawable.default_dot)
                    ivDot3.setImageResource(R.drawable.selected_dot)
                    vpIntroScreens.currentItem = 2
                }
                2 -> CommonMethods.replaceFragmentWithoutBackStack(
                    fragmentManager!!,
                    LoginFragment()
                )
            }
        })

    }


    /*
        viewPager Adapter
     */
    class MyAdapter(fm: FragmentManager) : FragmentPagerAdapter(
        fm,
        FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT
    ) {

        // this is for fragment
        override fun getItem(position: Int): Fragment {
            //returning fragment with position
            return IntroChildFragment().apply {
                arguments = Bundle().apply { putInt("position", position) }
            }
        }

        // this counts total number of tabs
        override fun getCount(): Int {
            return 3
        }
    }
}