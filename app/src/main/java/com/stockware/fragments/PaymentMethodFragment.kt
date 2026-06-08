package com.stockware.fragments

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.R
import com.stockware.activities.MainActivity
import com.stockware.dialog_fragments.EmailVerifyFragment
import com.stockware.dialog_fragments.PromoCodeDialogFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoApplyCouponResponse
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_payment_method.*
import kotlinx.android.synthetic.main.fragment_payment_method.etPromoCode
import kotlinx.android.synthetic.main.fragment_payment_method.ivBusinessSubscription
import kotlinx.android.synthetic.main.fragment_payment_method.ivEnterpriseSubscription
import kotlinx.android.synthetic.main.fragment_payment_method.rlBusinessSubscription
import kotlinx.android.synthetic.main.fragment_payment_method.rlEnterpriseSubscription
import kotlinx.android.synthetic.main.fragment_payment_method.tvBusinessSubsc
import kotlinx.android.synthetic.main.fragment_payment_method.tvCheck
import kotlinx.android.synthetic.main.fragment_payment_method.tvEnterpriseSubscription
import kotlinx.android.synthetic.main.fragment_payment_method.tvRadioBtn1
import kotlinx.android.synthetic.main.fragment_payment_method.tvRadioBtn2
import kotlinx.android.synthetic.main.fragment_payment_method.tvRadioBtn3
import kotlinx.android.synthetic.main.fragment_payment_method.tvRadioBtn4
import kotlinx.android.synthetic.main.fragment_payment_method.tvRadioBtn5
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*
import kotlin.collections.HashMap


/*
    this fragment is for payment method
 */
class PaymentMethodFragment() : BaseFragment(), View.OnClickListener {

    var subscriptionType = Constants.BUSINESS_SUBSCRIPTION

    var promoApplied = false
    var planId: String? = null

    override fun getLayout(): Int {
        // Clearing flag set for Splash
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        setStatusBarColor()
        return R.layout.fragment_payment_method
    }

    override fun endMenuTextItemClicked() {
        CommonMethods.logOutDialog(
            requireContext(),
            requireActivity(),
            requireActivity().supportFragmentManager
        )
    }
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

    setToolbar(getString(R.string.payMethod), getString(R.string.logOut), false)
        etPromoCode.setFilters(arrayOf<InputFilter>(InputFilter.AllCaps()))
        Log.d("emailV", ApplicationGlobal.prefsManager.isEmailVerified().toString())


        if (!ApplicationGlobal.prefsManager.isEmailVerified())
            EmailVerifyFragment().show(
                requireActivity().supportFragmentManager,
                "emailVerify"
            )  // for email verification popup

        //Registering broadcast Receiver
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                broadCastReceiver,
                IntentFilter(Constants.INTENT_FILTER_PROMO_APPLIED)
            )

        if (arguments != null) {
            if (requireArguments().getString(Constants.FRAG_NAME)
                    .equals(LoginFragment::class.java.name)
            ) {
                if (requireArguments().getInt(Constants.PLAN_STATUS) == 0) {
                    tvTrialPeriod.visibility = View.GONE
                }
            }
            if( requireArguments().containsKey(Constants.STRING)) {
                setToolbar(getString(R.string.payMethod), getString(R.string.logOut), false)
                tvTrialPeriod.visibility = View.GONE
                tvSkip.visibility=View.GONE

            }

        }
        //on Changing text showing update option
        etCardDate.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {

            }

            override fun onTextChanged(
                s: CharSequence,
                start: Int,
                before: Int,
                count: Int
            ) {
                var working = s.toString()
                if (working.length == 2 && before == 0) {
                    if (Integer.parseInt(working) < 1 || Integer.parseInt(working) > 12) {
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.validMonth)
                        )
                    } else {
                        working += "/"
                        etCardDate.setText(working)
                        etCardDate.setSelection(working.length)
                    }
                } else if (working.length == 5 && before == 0) {
                    val enteredYear = working.substring(3)
                    val currentYear = Calendar.getInstance()
                        .get(Calendar.YEAR) % 100//getting last 2 digits of current year i.e. 2018 % 100 = 18
                    if (Integer.parseInt(enteredYear) < currentYear) {
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.validYear)
                        )
                    }
                }

            }

            override fun afterTextChanged(s: Editable) {


            }
        })

        etPromoCode.setFilters(
            arrayOf<InputFilter>(
                LengthFilter(10),
                InputFilter.AllCaps()
            )
        )
        //setting onClickListener
        rlEnterpriseSubscription.setOnClickListener(this)
        rlBusinessSubscription.setOnClickListener(this)
        btnNext.setOnClickListener(this)
        tvSkip.setOnClickListener(this)
        tvCheck.setOnClickListener(this)

        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                activity!!.finish()
            }
        })
    }


    override fun onClick(v: View?) {
        when (v) {
            rlBusinessSubscription -> {
                // if business subscription is selected
                Log.d("bus", "1")
                tvBusinessSubsc.setTextColor(Color.WHITE)
                tvEnterpriseSubscription.setTextColor(requireContext().getColor(R.color.primaryTextColor))
                rlBusinessSubscription.setBackgroundResource(R.drawable.subscription_red)
                ivBusinessSubscription.setImageResource(R.drawable.selected_business_subscrption)
                rlEnterpriseSubscription.setBackgroundResource(R.drawable.subscription_white)
                ivEnterpriseSubscription.setImageResource(R.drawable.unselected_enterprise_subscription)
                tvRadioBtn1.text = getString(R.string.businessPlanCost)
                tvRadioBtn2.text = getString(R.string.createUseUnlimitedTemp)
                tvRadioBtn3.text = getString(R.string.unlimitedUsers)
                tvRadioBtn4.text = getString(R.string.commentOnOrder)
                tvRadioBtn5.text = getString(R.string.emailOrSms)

                if (subscriptionType != Constants.BUSINESS_SUBSCRIPTION) {
                    etPromoCode.setText("")
                    etPromoCode.isFocusableInTouchMode = true
                    etPromoCode.isFocusable = true
                    etPromoCode.isLongClickable = true
                    tvCheck.isClickable = true
                    promoApplied = false
                }
                subscriptionType = Constants.BUSINESS_SUBSCRIPTION

            }
            rlEnterpriseSubscription -> {
                // if enterprise subscription is selected
                Log.d("enter", "2")
                tvBusinessSubsc.setTextColor(requireContext().getColor(R.color.primaryTextColor))
                tvEnterpriseSubscription.setTextColor(Color.WHITE)
                rlBusinessSubscription.setBackgroundResource(R.drawable.subscription_white)
                ivBusinessSubscription.setImageResource(R.drawable.business_subscription)
                rlEnterpriseSubscription.setBackgroundResource(R.drawable.subscription_red)
                ivEnterpriseSubscription.setImageResource(R.drawable.enterprise_subscription)

                tvRadioBtn1.text = getString(R.string.enterprisePlanCost)
                tvRadioBtn2.text = getString(R.string.allowOneTemplate)
                tvRadioBtn3.text = getString(R.string.threeUser)
                tvRadioBtn4.text = getString(R.string.commentOnOrder)
                tvRadioBtn5.text = getString(R.string.emailOrder)

                if (subscriptionType != Constants.ENTERPRISE_SUBSCRIPTION) {
                    etPromoCode.text.clear()
                    etPromoCode.isFocusableInTouchMode = true
                    etPromoCode.isFocusable = true
                    etPromoCode.isLongClickable = true
                    tvCheck.isClickable = true
                    promoApplied = false
                }
                subscriptionType = Constants.ENTERPRISE_SUBSCRIPTION


            }
            tvCheck -> {
                if (etPromoCode.text.toString().trim().length < 6) {
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.promoMsg))
                } else if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else {
                    if (etPromoCode.text.toString().trim().length < 6) {
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.promoMsg)
                        )
                    } else if (!CommonMethods.isNetworkConnected(requireContext()))
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.networkErrorMsg)
                        )
                    else {
                        CommonMethods.showProgressDialog(requireContext())
                        RestClient.get().getPromoCode(etPromoCode.text.toString().trim())
                            .enqueue(object : Callback<PojoApplyCouponResponse> {
                                override fun onFailure(
                                    call: Call<PojoApplyCouponResponse>,
                                    t: Throwable
                                ) {
                                    CommonMethods.dismissProgressDialog()
                                    Log.d("failure ", t.message.toString())
                                }

                                override fun onResponse(
                                    call: Call<PojoApplyCouponResponse>,
                                    response: Response<PojoApplyCouponResponse>
                                ) {
                                    CommonMethods.dismissProgressDialog()
                                    Log.d("code", response.code().toString())
                                    if (response.body() != null && response.isSuccessful) {
                                        if (subscriptionType == Constants.ENTERPRISE_SUBSCRIPTION)
                                            planId = Constants.ENTERPRISE_SUBSCRIPTION
                                        else
                                            planId = Constants.BUSINESS_SUBSCRIPTION

                                        val bundle = Bundle()
                                        bundle.putString(
                                            "promo",
                                            etPromoCode.text.toString().trim()
                                        )
                                        bundle.putInt(
                                            "percent_off",
                                            response.body()!!.percent_off
                                        )
                                        bundle.putString("planType", planId)

                                        val promoCodeDialogFragment = PromoCodeDialogFragment()
                                        promoCodeDialogFragment.setArguments(bundle)
                                        promoCodeDialogFragment.show(
                                            requireActivity().supportFragmentManager,
                                            (PromoCodeDialogFragment::class.java.name)
                                        )
                                    } else {
                                        CommonMethods.dismissProgressDialog()
                                        CommonMethods.showErrorMessage(
                                            context!!,
                                            response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                        )
                                    }
                                }
                            })

                    }
                }
            }
            btnNext -> {
                if (!CommonMethods.isNetworkConnected(requireContext())) {
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                } else if (etCardNo.text.toString().trim().length < 16)
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.cardNoLength)
                    )
                else if (etCvv.text.toString().trim().length < 3)
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.cvvMsg))
                else {
                    val hashMap = HashMap<String, String>()
                    if (promoApplied)
                        hashMap["coupon"] = etPromoCode.text.toString().trim()
                    hashMap["plan_id"] = subscriptionType
                    hashMap["number"] = etCardNo.text.toString().trim()
//                    hashMap["exp_month"] = "08" // for checking
                    hashMap["exp_month"] =
                        etCardDate.text.toString().substring(0, 2) // for checking
                    hashMap["exp_year"] = etCardDate.text.toString().substring(3, 5)
                    hashMap["cvc"] = etCvv.text.toString().trim()
                    CommonMethods.showProgressDialog(requireContext())
                    RestClient.get().addSubscription(hashMap)
                        .enqueue(object : Callback<PojoMessageResponse> {
                            override fun onFailure(
                                call: Call<PojoMessageResponse>,
                                t: Throwable
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("failure ", t.message.toString())
                            }

                            override fun onResponse(
                                call: Call<PojoMessageResponse>,
                                response: Response<PojoMessageResponse>
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
                                    ApplicationGlobal.prefsManager.setSubscription(true)  //subs done
                                    if (subscriptionType == Constants.ENTERPRISE_SUBSCRIPTION)
                                        ApplicationGlobal.prefsManager.setPlanID(Constants.ENTERPRISE_SUBSCRIPTION)
//                                        ApplicationGlobal.prefsManager.setSubscriptionType(Constants.ENTERPRISE_SUBSCRIBED)
                                    else
                                        ApplicationGlobal.prefsManager.setPlanID(Constants.BUSINESS_SUBSCRIPTION)
//                                        ApplicationGlobal.prefsManager.setSubscriptionType(Constants.BUSINESS_SUBSCRIBED)
                                    val intent = Intent(context, MainActivity::class.java)
                                    //for clearing the previous activity
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)

                                } else {
                                    CommonMethods.dismissProgressDialog()
                                    CommonMethods.showErrorMessage(
                                        context!!,
                                        response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                    )
                                }
                            }
                        })
                }

            }
            tvSkip->{
                if (!CommonMethods.isNetworkConnected(requireContext())) {
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                }
                else {
                    val hashMap = HashMap<String, String>()
                    hashMap["plan_id"] = subscriptionType
                    CommonMethods.showProgressDialog(requireContext())
                    RestClient.get().addSubscription(hashMap)
                        .enqueue(object : Callback<PojoMessageResponse> {
                            override fun onFailure(
                                call: Call<PojoMessageResponse>,
                                t: Throwable
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("failure ", t.message.toString())
                            }

                            override fun onResponse(
                                call: Call<PojoMessageResponse>,
                                response: Response<PojoMessageResponse>
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
                                    ApplicationGlobal.prefsManager.setSubscription(true)  //subs done
                                    if (subscriptionType == Constants.ENTERPRISE_SUBSCRIPTION)
                                        ApplicationGlobal.prefsManager.setPlanID(Constants.ENTERPRISE_SUBSCRIPTION)
//                                        ApplicationGlobal.prefsManager.setSubscriptionType(Constants.ENTERPRISE_SUBSCRIBED)
                                    else
                                        ApplicationGlobal.prefsManager.setPlanID(Constants.BUSINESS_SUBSCRIPTION)
//                                        ApplicationGlobal.prefsManager.setSubscriptionType(Constants.BUSINESS_SUBSCRIBED)
                                    val intent = Intent(context, MainActivity::class.java)
                                    //for clearing the previous activity
                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)

                                } else {
                                    CommonMethods.dismissProgressDialog()
                                    CommonMethods.showErrorMessage(
                                        context!!,
                                        response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
                                    )
                                }
                            }
                        })
                }
            }
        }
    }

    //BroadCast Receiver
    val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(contxt: Context?, intent: Intent?) {
            promoApplied = true
            etPromoCode.isFocusableInTouchMode = false
            etPromoCode.isFocusable = false
            etPromoCode.isLongClickable = false
            tvCheck.isClickable = false
//            etPromoCode.focusable=false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(broadCastReceiver)
    }
}