package com.stockware.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.webkit.*
import com.stockware.R
import com.stockware.utils.Constants
import kotlinx.android.synthetic.main.fragment_web_view.*


class WebViewFragment : BaseFragment() {
    private lateinit var loadUrl: String
    override fun getLayout(): Int {
        return R.layout.fragment_web_view
    }

    override fun endMenuTextItemClicked() {

    }


    @SuppressLint("SetJavaScriptEnabled")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)


        if (requireArguments().getString(Constants.STRING)
                .equals(AccountFragment::javaClass.name)
        ) {
            setToolbar(getString(R.string.helpfaq), "", true)
            loadUrl = Constants.HELP_FAQ_URL
        } else if (requireArguments().getString(Constants.STRING)
                .equals(Constants.PRIVACY_POLICY)
        ) {
            setToolbar(getString(R.string.privacyPolicy), "", true)
            loadUrl = Constants.PRIVACY_POLICY_URL
        } else {
            setToolbar(getString(R.string.termsOfService), "", true)
            loadUrl = Constants.TERMS_OF_SERVICE_URL
        }

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String): Boolean {
                view?.loadUrl(url)
                return true
            }
        }
        webView.loadUrl(loadUrl)


    }


}