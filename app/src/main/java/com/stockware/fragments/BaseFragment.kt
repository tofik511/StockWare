package com.stockware.fragments

import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.stockware.R
import kotlinx.android.synthetic.main.common_toolbar.*

/*
    *base fragment for setting Toolbar and managing status bar
 */
abstract class  BaseFragment : Fragment() {
    protected val hashMapColors = HashMap<String, String>()
    protected val hashMapReverseColors = java.util.HashMap<String, String>()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(getLayout(), container, false)
    }

    protected fun setToolbar(title: String, endText: String, backIcon: Boolean) {
        //setting toolbar title
        if (backIcon) {
            toolbar.setNavigationIcon(R.drawable.back_toolbar)
            toolbar.setNavigationOnClickListener { requireActivity().onBackPressed() }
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
        toolbar.title = title
        tvEnd.text = endText
        tvEnd.setOnClickListener { endMenuTextItemClicked() }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        hashMapColors.put("Pink", "#ffadad")
        hashMapColors.put("Orange", "#ffd6a5")
        hashMapColors.put("Yellow", "#fdffb6")
        hashMapColors.put("Green", "#caffbf")
        hashMapColors.put("Blue", "#a0c4ff")
        hashMapColors.put("Purple", "#ffc6ff")
        hashMapColors.put("Grey", "#D9D9D9")
        hashMapColors.put("White", "#ffffff")
        hashMapReverseColors.put("#ffadad", "Pink")
        hashMapReverseColors.put("#ffd6a5", "Orange")
        hashMapReverseColors.put("#fdffb6", "Yellow")
        hashMapReverseColors.put("#caffbf", "Green")
        hashMapReverseColors.put("#a0c4ff", "Blue")
        hashMapReverseColors.put("#ffc6ff", "Purple")
        hashMapReverseColors.put("#D9D9D9", "Grey")
        hashMapReverseColors.put("#ffffff", "White")
    }

    abstract fun endMenuTextItemClicked()

    protected abstract fun getLayout(): Int

    protected fun setStatusBarColor() {
        requireActivity().window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        requireActivity().window.apply {
            statusBarColor = Color.WHITE
        }
    }

    protected fun setStatusBarTransparent() {
        //        setting view for full screen display
        requireActivity().window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            requireActivity().window?.decorView?.windowInsetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS   )
        }
        else {
            requireActivity().window.decorView. systemUiVisibility= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }


    }




}
