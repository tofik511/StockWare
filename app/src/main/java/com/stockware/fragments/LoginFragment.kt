package com.stockware.fragments

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.method.LinkMovementMethod
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.google.firebase.messaging.FirebaseMessaging
import com.stockware.R
import com.stockware.activities.MainActivity
import com.stockware.dialog_fragments.ForgotPasswordDialogFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoLogin
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_login.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*


/*
    this is login fragment
 */

class LoginFragment : BaseFragment(), View.OnClickListener {

    override fun getLayout(): Int {
        // Clearing flag set for Splash
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        setStatusBarColor()
        return R.layout.fragment_login
    }

    override fun endMenuTextItemClicked() {
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        CommonMethods.emojiFilter(etEnterPass)
        tvTermsCondition.append(
            CommonMethods.spanStringGrey(
                getString(R.string.iAccept),
                requireActivity()
            )
        )
        tvTermsCondition.movementMethod = LinkMovementMethod.getInstance()
        tvTermsCondition.append(
            CommonMethods.spanStringRed(
                getString(R.string.termsOfService),
                requireActivity(), requireActivity().supportFragmentManager
            )
        )
        tvTermsCondition.append(
            CommonMethods.spanStringGrey(
                getString(R.string.and),
                requireActivity()
            )
        )
        tvTermsCondition.append(
            CommonMethods.spanStringRed(
                getString(R.string.privacyPolicy),
                requireActivity(), requireActivity().supportFragmentManager
            )
        )
        //setting onClickListener
        tvForgotPassword.setOnClickListener(this)
        btnSignUp.setOnClickListener(this)
        btnLogIn.setOnClickListener(this)
    }

    /*
        onClick method for different views
     */
    @SuppressLint("HardwareIds")
    override fun onClick(v: View?) {

        //showing custom dialog for forgot Password
        when (v) {
            tvForgotPassword -> {
                ForgotPasswordDialogFragment().show(
                    requireActivity().supportFragmentManager,
                    (ForgotPasswordDialogFragment::class.java.name)
                )
            }
            btnSignUp -> {
//                CommonMethods.toast!!.cancel()
                CommonMethods.replaceFragmentWithBackStack(
                    requireActivity().supportFragmentManager,
                    SignupFragment()
                )
            }
            btnLogIn -> {

                if (!CommonMethods.isValidEmail(etEmail.text.toString().trim()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterEmailMsg)
                    )
                else if (etEnterPass.text.toString().trim().length < 8)
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.passLenMsg))
                else if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else {
                    FirebaseMessaging.getInstance().token.addOnSuccessListener { result ->
                        if (result != null) {
                            ApplicationGlobal.prefsManager.setFcmToken(result)
                            Log.e("newToken", "$result")
                        }
                    }

                    ApplicationGlobal.prefsManager.setDeviceId(
                        Settings.Secure.getString(
                            requireContext().contentResolver,
                            Settings.Secure.ANDROID_ID
                        )
                    )

                    val hashMap = HashMap<String, Any>()
                    hashMap["email"] = etEmail.text.toString().trim()
                    hashMap["password"] = etEnterPass.text.toString().trim()
                    hashMap["fcm_id"] = ApplicationGlobal.prefsManager.getFcmToken()
                    hashMap["device_id"] = ApplicationGlobal.prefsManager.getDeviceId()
                    hashMap["device_type"] = Constants.DEVICE_TYPE_ANDROID
                    CommonMethods.showProgressDialog(requireContext())
                    RestClient.get().login(hashMap)
                        .enqueue(object : Callback<PojoLogin> {
                            override fun onFailure(
                                call: Call<PojoLogin>,
                                t: Throwable
                            ) {
                                CommonMethods.dismissProgressDialog()
                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    getString(R.string.timeOutMsg)
                                )
                                Log.d("failure ", t.message.toString())
                            }

                            override fun onResponse(
                                call: Call<PojoLogin>,
                                response: Response<PojoLogin>
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
                                    ApplicationGlobal.prefsManager.setSessionId(response.body()!!.token)
                                    ApplicationGlobal.sessionId =
                                        ApplicationGlobal.prefsManager.getSessionId()
                                    //setting login done
                                    ApplicationGlobal.prefsManager.setLogin(true)
                                    ApplicationGlobal.prefsManager.setEmailId(
                                        etEmail.text.toString().trim()
                                    )
                                    ApplicationGlobal.prefsManager.setPlanID(response.body()!!.plan_id.toString())
                                    if (response.body()!!.is_email_verified == (Constants.IS_EMAIL_VERIFIED)) {
                                        ApplicationGlobal.prefsManager.setEmailVerified(true)


                                        if (response.body()!!.owner_id != 0) {
                                            if (response.body()!!.plan_status == 1) {
                                                if (response.body()!!.is_unsubscribed != null && response.body()!!.is_unsubscribed == 1) {

                                                    val sdf = SimpleDateFormat("yyyy-MM-dd")
                                                    val currentDate = sdf.format(Date())
                                                    val formatter = SimpleDateFormat("yyyy-MM-dd")
                                                    val date1 = formatter.parse(currentDate)
                                                    val date2 = formatter.parse(
                                                        CommonMethods.getUTCtoLocalTime(
                                                            response.body()!!.plan_end_date,
                                                            "yyyy-MM-dd"
                                                        )
                                                    )
                                                    if (date2.compareTo(date1) < 0) {
                                                        CommonMethods.showToastMessage(
                                                            requireContext(),
                                                            getString(R.string.paymentNotDone)
                                                        )
                                                    } else {
                                                        startActivity(
                                                            Intent(
                                                                context,
                                                                MainActivity::class.java
                                                            )
                                                        )
                                                        activity!!.finish()
                                                    }

                                                } else {
                                                    startActivity(
                                                        Intent(
                                                            context,
                                                            MainActivity::class.java
                                                        )
                                                    )
                                                    activity!!.finish()
                                                }
                                            } else {
                                                CommonMethods.showToastMessage(
                                                    requireContext(),
                                                    getString(R.string.paymentNotDone)
                                                )
                                            }
                                        } else if (response.body()!!.plan_id != null && response.body()!!.plan_status == 1) {
                                            //if user click on unsubscribe check the end date with current date
                                            if (response.body()!!.is_unsubscribed != null && response.body()!!.is_unsubscribed == 1) {

                                                val sdf = SimpleDateFormat("yyyy-MM-dd")
                                                val currentDate = sdf.format(Date())
                                                val formatter = SimpleDateFormat("yyyy-MM-dd")
                                                val date1 = formatter.parse(currentDate)
                                                val date2 = formatter.parse(
                                                    CommonMethods.getUTCtoLocalTime(
                                                        response.body()!!.plan_end_date,
                                                        "yyyy-MM-dd"
                                                    )
                                                )
                                                if (date2.compareTo(date1) < 0)
                                                {
                                                    val bundle = Bundle()
                                                    val subscriptionFragment =
                                                        SubscriptionFragment()
                                                    bundle.putString(
                                                        Constants.FRAG_NAME,
                                                        LoginFragment::class.java.name
                                                    )
                                                    if (response.body()!!.plan_status == 0 && response.body()!!.plan_id != null) {
                                                        bundle.putInt(
                                                            Constants.PLAN_STATUS,
                                                            response.body()!!.plan_status
                                                        )
                                                    } else
                                                        bundle.putInt(Constants.PLAN_STATUS, -1)
                                                    subscriptionFragment.setArguments(bundle)
                                                    CommonMethods.replaceFragmentWithoutBackStack(
                                                        requireActivity().supportFragmentManager,
                                                        subscriptionFragment
                                                    )

                                                } else {
                                                    ApplicationGlobal.prefsManager.setPlanID(
                                                        response.body()!!.plan_id.toString()
                                                    )
                                                    ApplicationGlobal.prefsManager.setSubscription(
                                                        true
                                                    )

                                                    startActivity(
                                                        Intent(
                                                            context,
                                                            MainActivity::class.java
                                                        )
                                                    )
                                                    activity!!.finish()
                                                }
                                            } else {
                                                ApplicationGlobal.prefsManager.setPlanID(response.body()!!.plan_id.toString())
                                                ApplicationGlobal.prefsManager.setSubscription(true)

                                                startActivity(
                                                    Intent(
                                                        context,
                                                        MainActivity::class.java
                                                    )
                                                )
                                                activity!!.finish()
                                            }
                                        } else {
                                            val bundle = Bundle()
                                            val paymentMethodFragment = PaymentMethodFragment()
                                            bundle.putString(
                                                Constants.FRAG_NAME,
                                                LoginFragment::class.java.name
                                            )
                                            if (response.body()!!.plan_status == 0 && response.body()!!.plan_id != null) {
                                                bundle.putInt(
                                                    Constants.PLAN_STATUS,
                                                    response.body()!!.plan_status
                                                )
                                            } else
                                                bundle.putInt(Constants.PLAN_STATUS, -1)
                                            paymentMethodFragment.setArguments(bundle)
                                            CommonMethods.replaceFragmentWithoutBackStack(
                                                requireActivity().supportFragmentManager,
                                                paymentMethodFragment
                                            )

                                        }

                                    } else if (response.body()!!.owner_id != 0 && response.body()!!.plan_status == 1) {  //to confirm from backend 0 or null
                                        Log.d("here", "checkk")
                                        if (response.body()!!.is_unsubscribed != null && response.body()!!.is_unsubscribed == 1) {
                                            val sdf = SimpleDateFormat("yyyy-MM-dd")
                                            val currentDate = sdf.format(Date())
                                            val formatter = SimpleDateFormat("yyyy-MM-dd")
                                            val date1 = formatter.parse(currentDate)
                                            val date2 = formatter.parse(
                                                CommonMethods.getUTCtoLocalTime(
                                                    response.body()!!.plan_end_date,
                                                    "yyyy-MM-dd"
                                                )
                                            )
                                            if (date2.compareTo(date1) < 0) {
                                                CommonMethods.showToastMessage(
                                                    requireContext(),
                                                    getString(R.string.paymentNotDone)
                                                )
                                            } else {
                                                ApplicationGlobal.prefsManager.setSubUser(true)
                                                startActivity(
                                                    Intent(
                                                        context,
                                                        MainActivity::class.java
                                                    )
                                                )
                                                activity!!.finish()
                                            }
                                        } else {
                                            ApplicationGlobal.prefsManager.setSubUser(true)
                                            startActivity(Intent(context, MainActivity::class.java))
                                            activity!!.finish()
                                        }


                                    } else {
                                        if (response.body()!!.plan_id != null) {
                                            val bundle = Bundle()
                                            val subscriptionFragment =
                                                SubscriptionFragment()
                                            bundle.putString(
                                                Constants.FRAG_NAME,
                                                LoginFragment::class.java.name
                                            )
                                            bundle.putInt(Constants.PLAN_STATUS, -1)
                                            subscriptionFragment.setArguments(bundle)
                                            CommonMethods.replaceFragmentWithoutBackStack(
                                                requireActivity().supportFragmentManager,
                                                subscriptionFragment
                                            )


                                        } else {
                                            val bundle = Bundle()
                                            val paymentMethodFragment = PaymentMethodFragment()
                                            bundle.putString(
                                                Constants.FRAG_NAME,
                                                LoginFragment::class.java.name
                                            )
                                            if (response.body()!!.plan_status == 0 && response.body()!!.plan_id != null) {
                                                bundle.putInt(
                                                    Constants.PLAN_STATUS,
                                                    response.body()!!.plan_status
                                                )
                                            } else
                                                bundle.putInt(Constants.PLAN_STATUS, -1)
                                            paymentMethodFragment.setArguments(bundle)
                                            CommonMethods.replaceFragmentWithoutBackStack(
                                                requireActivity().supportFragmentManager,
                                                paymentMethodFragment
                                            )
                                        }
                                    }

                                } else {
                                    CommonMethods.dismissProgressDialog()
                                    CommonMethods.showErrorMessage(
                                        context!!,
                                        response.errorBody()!!,
                                        response.code().toString(),
                                        requireActivity(),
                                        requireFragmentManager()
                                    )
                                }
                            }
                        })
                }


            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (CommonMethods.toast != null)
            CommonMethods.toast!!.cancel()
    }


}