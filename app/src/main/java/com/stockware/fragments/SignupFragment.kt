package com.stockware.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.provider.Settings.Secure
import android.text.method.LinkMovementMethod
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.stockware.R
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoSignup
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_add_supplier.*
import kotlinx.android.synthetic.main.fragment_login.btnSignUp
import kotlinx.android.synthetic.main.fragment_login.tvTermsCondition
import kotlinx.android.synthetic.main.fragment_signup.*
import kotlinx.android.synthetic.main.fragment_signup.ccpPhoneNumber
import kotlinx.android.synthetic.main.fragment_signup.etPhoneNumber
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/*
    this is signUp fragment
 */

class SignupFragment : BaseFragment() {
    var countryCode = "+61"
    override fun getLayout(): Int {
        return R.layout.fragment_signup
    }

    override fun endMenuTextItemClicked() {

    }


    @SuppressLint("HardwareIds")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.signUp), "  ", true)
        //setting spannable text
        CommonMethods.emojiFilter(etEnterPassSignup)
        tvTermsCondition.movementMethod = LinkMovementMethod.getInstance()
        tvTermsCondition.append(
            CommonMethods.spanStringGrey(
                getString(R.string.iAccept),
                requireActivity()
            )
        )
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

        ccpPhoneNumber.setOnCountryChangeListener { selectedCountry ->
            countryCode = selectedCountry.phoneCode
            Log.d("phnCode", selectedCountry.phoneCode)
//            Toast.makeText(
//                context,
//                "Updated " + selectedCountry.name,
//                Toast.LENGTH_SHORT
//            ).show()
        }

        setToolbar(getString(R.string.signUp), "", true)
        btnSignUp.setOnClickListener {

            if (etName.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(requireContext(), getString(R.string.enterNameMsg))
            else if (etPhoneNumber.text.toString().trim().length < 6)
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.enterValidMobile)
                )
            else if (!CommonMethods.isValidEmail(etEmailSignup.text.toString().trim()))
                CommonMethods.showToastMessage(requireContext(), getString(R.string.enterEmailMsg))
            else if (etEnterPassSignup.text.toString().trim().length < 8)
                CommonMethods.showToastMessage(requireContext(), getString(R.string.passLenMsg))
            else if (etCompanyName.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.enterCompanyNameMsg)
                )
            else if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                CommonMethods.showProgressDialog(requireContext())

                FirebaseMessaging.getInstance().token.addOnSuccessListener { result ->
                    if(result != null){
                        ApplicationGlobal.prefsManager.setFcmToken(result)
                        Log.e("newToken", result)
                        // DO your thing with your firebase token
                    }
                }
                ApplicationGlobal.prefsManager.setDeviceId(
                    Secure.getString(
                        requireContext().contentResolver,
                        Secure.ANDROID_ID
                    )
                )
                val hashMap = HashMap<String, Any>()
                hashMap["name"] = etName.text.toString().trim()
                hashMap["email"] = etEmailSignup.text.toString().trim()
                hashMap["phone"] =
                    etPhoneNumber.text.toString().trim().trimStart('0')
                if (countryCode != null)
                    if (countryCode[0].toString().equals("+"))
                        hashMap["country_code"] =
                            countryCode
                    else
                        hashMap["country_code"] =
                            "+" + countryCode
                hashMap["password"] = etEnterPassSignup.text.toString().trim()
                hashMap["company_name"] = etCompanyName.text.toString().trim()
                hashMap["fcm_id"] = ApplicationGlobal.prefsManager.getFcmToken()
                hashMap["device_id"] = ApplicationGlobal.prefsManager.getDeviceId()
                hashMap["device_type"] = Constants.DEVICE_TYPE_ANDROID

                RestClient.get().signup(hashMap)
                    .enqueue(object : Callback<PojoSignup> {
                        override fun onFailure(
                            call: Call<PojoSignup>,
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
                            call: Call<PojoSignup>,
                            response: Response<PojoSignup>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                ApplicationGlobal.prefsManager.setSessionId(response.body()!!.token)
                                ApplicationGlobal.sessionId =
                                    ApplicationGlobal.prefsManager.getSessionId()
                                ApplicationGlobal.prefsManager.setEmailId(
                                    etEmailSignup.text.toString().trim()
                                )
                                Log.d("token", ApplicationGlobal.sessionId)
                                //setting login done
                                ApplicationGlobal.prefsManager.setLogin(true)
                                val bundle = Bundle()
                                val paymentMethodFragment = PaymentMethodFragment()

                                bundle.putString(
                                    Constants.FRAG_NAME,
                                    SignupFragment::class.java.name
                                )
                                paymentMethodFragment.setArguments(bundle)
//                                fragmentManager!!.popBackStackImmediate()

                                CommonMethods.replaceFragmentWithBackStack(
                                    requireActivity().supportFragmentManager,
                                    paymentMethodFragment
                                )
//                                CommonMethods.replaceFragmentWithBackStack(
//                                    fragmentManager!!,
//                                    PaymentMethodFragment()
//                                )
                            } else {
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