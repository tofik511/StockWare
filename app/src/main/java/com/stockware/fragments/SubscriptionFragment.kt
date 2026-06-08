package com.stockware.fragments

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.MainActivity
import com.stockware.activities.SplashActivity
import com.stockware.dialog_fragments.AddCardForSubsFragment
import com.stockware.dialog_fragments.AddCreditCardFragment
import com.stockware.dialog_fragments.EmailVerifyFragment
import com.stockware.dialog_fragments.PromoCodeDialogFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.*
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.common_toolbar.*
import kotlinx.android.synthetic.main.fragment_add_credit_card.*
import kotlinx.android.synthetic.main.fragment_payment_method.*
import kotlinx.android.synthetic.main.fragment_subscription.*
import kotlinx.android.synthetic.main.fragment_subscription.etCardDate
import kotlinx.android.synthetic.main.fragment_subscription.etCardNo
import kotlinx.android.synthetic.main.fragment_subscription.etCvv
import kotlinx.android.synthetic.main.fragment_subscription.etPromoCode
import kotlinx.android.synthetic.main.fragment_subscription.ivBusinessSubscription
import kotlinx.android.synthetic.main.fragment_subscription.ivEnterpriseSubscription
import kotlinx.android.synthetic.main.fragment_subscription.llCard
import kotlinx.android.synthetic.main.fragment_subscription.rlBusinessSubscription
import kotlinx.android.synthetic.main.fragment_subscription.rlEnterpriseSubscription
import kotlinx.android.synthetic.main.fragment_subscription.tvBusinessSubsc
import kotlinx.android.synthetic.main.fragment_subscription.tvCheck
import kotlinx.android.synthetic.main.fragment_subscription.tvEnterpriseSubscription
import kotlinx.android.synthetic.main.fragment_subscription.tvRadioBtn1
import kotlinx.android.synthetic.main.fragment_subscription.tvRadioBtn2
import kotlinx.android.synthetic.main.fragment_subscription.tvRadioBtn3
import kotlinx.android.synthetic.main.fragment_subscription.tvRadioBtn4
import kotlinx.android.synthetic.main.fragment_subscription.tvRadioBtn5
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*


/*
    *this fragment is for showing subscription
 */

class SubscriptionFragment : BaseFragment(), View.OnClickListener {
    private var isApiHit = false

    override fun endMenuTextItemClicked() {
        if (arguments != null && requireArguments().containsKey(Constants.FRAG_NAME)) {
            CommonMethods.logOutDialog(
                requireContext(),
                requireActivity(),
                requireActivity().supportFragmentManager
            )
        } else {
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle(getString(R.string.unSubscribe))
            builder.setMessage(getString(R.string.unSubscribeMsg))
            builder.setNegativeButton(R.string.no,
                DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })

            builder.setPositiveButton(getString(R.string.yes)) { dialog, which ->
                if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else {
                    CommonMethods.showProgressDialog(requireContext())

                    RestClient.get().deleteSubscription().enqueue(object :
                        Callback<PojoMessageResponse> {
                        override fun onFailure(call: Call<PojoMessageResponse>, t: Throwable) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("failure", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<PojoMessageResponse>,
                            response: Response<PojoMessageResponse>
                        ) {
                            CommonMethods.dismissProgressDialog()

                            if (response.body() != null && response.isSuccessful) {
                                CommonMethods.showToastMessage(
                                    requireContext(),
                                    response.body()!!.message
                                )
                                tvEnd.visibility = View.GONE
                                ApplicationGlobal.profile!!.is_unsubscribed = 1
                                if (ApplicationGlobal.profile!!.is_unsubscribed == 1)
                                    tvPlanRenewDate.text =
                                        getString(R.string.planExpiryDate) + CommonMethods.getUTCtoLocalTime(
                                            ApplicationGlobal.profile!!.current_period_end.toString(),
                                            getString(R.string.datePattern)
                                        )
                                NotificationManagerCompat.from(requireContext()).cancelAll()

                            } else {
                                CommonMethods.showErrorMessage(
                                    requireContext(),
                                    response.errorBody()!!,
                                    response.code().toString(),
                                    requireActivity(),
                                    requireActivity().supportFragmentManager
                                )
                            }
                        }

                    })
                }


            }

            val dialog = builder.create()
            dialog.setOnShowListener {
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.secondaryTextColor
                        )
                    )
            }
            dialog.show()
        }
    }

    override fun getLayout(): Int {
        return R.layout.fragment_subscription
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (arguments != null && requireArguments().containsKey(Constants.PLAN_STATUS)) {
            setToolbar(getString(R.string.subscription), "", false)
            tvEnd.text = getString(R.string.logOut)
        } else {
            setToolbar(getString(R.string.subscription), "", true)
            tvEnd.text = getString(R.string.unSubscribe)
        }

        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().getProfile()
                .enqueue(object : Callback<PojoProfile> {
                    override fun onFailure(
                        call: Call<PojoProfile>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("failure", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<PojoProfile>,
                        response: Response<PojoProfile>
                    ) {
                        if (response.body() != null && response.isSuccessful) {
                            Log.d("code", response.code().toString())
                            CommonMethods.dismissProgressDialog()
                            ApplicationGlobal.prefsManager.setProfile(
                                Gson().toJson(
                                    response.body()
                                )
                            )
                            ApplicationGlobal.profile = response.body()


                        } else {
                            CommonMethods.dismissProgressDialog()
                            CommonMethods.showErrorMessage(
                                requireContext(),
                                response.errorBody()!!,
                                response.code().toString(),
                                requireActivity(),
                                requireFragmentManager()
                            )
                        }
                    }
                })
        }
        if (arguments != null && requireArguments().containsKey(Constants.FRAG_NAME)) {
            tvPlanRenewDate.text =
                "Your subscirption is expired"
        } else if (ApplicationGlobal.profile!!.is_card_added != 1) {

            tvEnd.visibility = View.GONE
            tvCard.visibility = View.GONE
            llCard.visibility = View.GONE
            llAddCard.visibility = View.VISIBLE
            tvPlanRenewDate.text =
                getString(R.string.trialExpire) + CommonMethods.getUTCtoLocalTime(
                    ApplicationGlobal.profile!!.current_period_end.toString(),
                    getString(R.string.datePattern)
                )

        } else if (ApplicationGlobal.profile!!.is_unsubscribed == 1) {
            tvEnd.visibility = View.GONE
            tvPlanRenewDate.text =
                getString(R.string.planExpiryDate) + CommonMethods.getUTCtoLocalTime(
                    ApplicationGlobal.profile!!.current_period_end.toString(),
                    getString(R.string.datePattern)
                )
        } else
            tvPlanRenewDate.text =
                getString(R.string.planRenewDate) + CommonMethods.getUTCtoLocalTime(
                    ApplicationGlobal.profile!!.current_period_end.toString(),
                    getString(R.string.datePattern)
                )
        if (arguments != null && requireArguments().containsKey(Constants.FRAG_NAME)) {
            businessSubscription()
        } else if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                .equals(Constants.BUSINESS_SUBSCRIPTION)
        )
            businessSubscription()
        else
            enterpriseSubscription()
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

        // gets your previous attributes in XML, plus adds AllCaps filter
        etPromoCode.filters = etPromoCode.filters + InputFilter.AllCaps()


//        etPromoCode.setFilters(arrayOf<InputFilter>(AllCaps()))
//        etPromoCode.setFilters(arrayOf<InputFilter>(LengthFilter(10)))

        tvChangeCard.setOnClickListener(this)
        rlEnterpriseSubscription.setOnClickListener(this)
        rlBusinessSubscription.setOnClickListener(this)
        tvCheck.setOnClickListener(this)
        btnChoosePlan.setOnClickListener(this)
        btnAddCard.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v) {
            rlBusinessSubscription -> {
                // if business subscription is selected
                businessSubscription()

            }
            rlEnterpriseSubscription -> {
                // if enterprise subscription is selected
                enterpriseSubscription()
            }
            btnChoosePlan -> {

                val hashMap = HashMap<String, String>()
                if (btnChoosePlan.text.toString().equals("choose advance plan"))
                    hashMap["plan_id"] = Constants.BUSINESS_SUBSCRIPTION
                else
                    hashMap["plan_id"] = Constants.ENTERPRISE_SUBSCRIPTION


                if (ApplicationGlobal.profile!!.is_unsubscribed != null &&
                    ApplicationGlobal.profile!!.is_unsubscribed == 1
                ) {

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
                                    if (btnChoosePlan.text.toString()
                                            .equals(getString(R.string.chooseAdvancePlan))
                                    ) {
                                        ApplicationGlobal.profile!!.plan_id =
                                            Constants.BUSINESS_SUBSCRIPTION
                                        ApplicationGlobal.prefsManager.setPlanID(Constants.BUSINESS_SUBSCRIPTION)
                                    } else {
                                        ApplicationGlobal.profile!!.plan_id =
                                            Constants.ENTERPRISE_SUBSCRIPTION
                                        ApplicationGlobal.prefsManager.setPlanID(Constants.ENTERPRISE_SUBSCRIPTION)
                                    }
                                    ApplicationGlobal.profile!!.is_unsubscribed = 0
                                    if (ApplicationGlobal.profile!!.is_unsubscribed == 1) {
                                        tvEnd.visibility = View.GONE
                                        tvPlanRenewDate.text =
                                            getString(R.string.planExpiryDate) + CommonMethods.getUTCtoLocalTime(
                                                ApplicationGlobal.profile!!.current_period_end.toString(),
                                                getString(R.string.datePattern)
                                            )
                                    } else {
                                        tvEnd.visibility = View.VISIBLE
                                        tvPlanRenewDate.text =
                                            getString(R.string.planRenewDate) + CommonMethods.getUTCtoLocalTime(
                                                ApplicationGlobal.profile!!.current_period_end.toString(),
                                                getString(R.string.datePattern)
                                            )
                                    }

                                    if (arguments != null && requireArguments().containsKey(
                                            Constants.PLAN_STATUS
                                        )
                                    ) {
                                        val intent = Intent(context, MainActivity::class.java)
                                        //for clearing the previous activity
                                        intent.flags =
                                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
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
                } else {
                    if (hashMap["plan_id"]!!.equals(
                            ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                        )
                    )
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.usingSamePLan)
                        )
                    else if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                            .equals(Constants.BUSINESS_SUBSCRIPTION) &&
                        ApplicationGlobal.profile!!.has_sub_users > 3
                    )
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.youShouldDeleteUser)
                        )
                    else {
                        CommonMethods.showProgressDialog(requireContext())
                        RestClient.get().changeSubscription(hashMap)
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

                                        if (btnChoosePlan.text.toString()
                                                .equals(getString(R.string.chooseAdvancePlan))
                                        ) {
                                            ApplicationGlobal.profile!!.plan_id =
                                                Constants.BUSINESS_SUBSCRIPTION
                                            ApplicationGlobal.prefsManager.setPlanID(Constants.BUSINESS_SUBSCRIPTION)
                                        } else {
                                            ApplicationGlobal.profile!!.plan_id =
                                                Constants.ENTERPRISE_SUBSCRIPTION
                                            ApplicationGlobal.prefsManager.setPlanID(Constants.ENTERPRISE_SUBSCRIPTION)
                                        }
                                        Log.d("planId", ApplicationGlobal.prefsManager.getPlanId())

                                        CommonMethods.showToastMessage(
                                            requireContext(),
                                            response.body()!!.message
                                        )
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
            btnAddCard -> {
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
                else if (etCardDate.text.toString().trim().length < 5)
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.dateMsg))
                else {
                    val hashMap = HashMap<String, Any>()
                    hashMap["number"] = etCardNo.text.toString().trim()
                    hashMap["exp_month"] =
                        etCardDate.text.toString().substring(0, 2) // for checking
                    hashMap["exp_year"] = etCardDate.text.toString().substring(3, 5)
                    hashMap["cvc"] = etCvv.text.toString().trim()
                    CommonMethods.showProgressDialog(requireContext())
                    RestClient.get().addCard(hashMap)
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
                                    CommonMethods.showToastMessage(
                                        requireContext(),
                                        response.body()!!.message
                                    )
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
                                                    Log.d(
                                                        "unseen",
                                                        ApplicationGlobal.profile!!.unseen_messsage.toString()
                                                    )
                                                } else {
                                                    CommonMethods.showErrorMessage(
                                                        requireContext(),
                                                        response.errorBody()!!,
                                                        response.code().toString(),
                                                        requireActivity(),
                                                        requireFragmentManager()
                                                    )
                                                }
                                            }
                                        })
                                    requireActivity().onBackPressed()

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
            tvCheck -> {
                if (etPromoCode.text.toString().trim().length < 6) {
                    CommonMethods.showToastMessage(requireContext(), getString(R.string.promoMsg))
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
                                    val bundle = Bundle()
                                    bundle.putString("promo", etPromoCode.text.toString().trim())
                                    bundle.putInt(
                                        "percent_off",
                                        response.body()!!.percent_off
                                    )
                                    val promoCodeDialogFragment = PromoCodeDialogFragment()
                                    promoCodeDialogFragment.setArguments(bundle)
                                    promoCodeDialogFragment.show(
                                        requireActivity().supportFragmentManager,
                                        (PromoCodeDialogFragment::class.java.name)
                                    )
                                } else {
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
            tvChangeCard -> {
                AddCreditCardFragment().show(
                    requireActivity().supportFragmentManager,
                    (AddCreditCardFragment::class.java.name)
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isApiHit) {
            getCard()
            isApiHit = true
        }

    }

    fun businessSubscription() {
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
        btnChoosePlan.text = getString(R.string.chooseAdvancePlan)
    }

    fun enterpriseSubscription() {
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
        btnChoosePlan.text = getString(R.string.chooseBasicPlan)
    }

    fun getCard() {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.networkErrorMsg)
            )
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().getCard()
                .enqueue(object : Callback<PojoGetCardResponse> {
                    override fun onFailure(
                        call: Call<PojoGetCardResponse>,
                        t: Throwable
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("failure ", t.message.toString())
                    }

                    override fun onResponse(
                        call: Call<PojoGetCardResponse>,
                        response: Response<PojoGetCardResponse>
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("code", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {
                            tvCardNumber.text =
                                getString(R.string.cardNo) + response.body()!!.card_last_four
                        } else {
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