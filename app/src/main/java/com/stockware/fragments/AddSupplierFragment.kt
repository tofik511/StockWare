package com.stockware.fragments

import android.os.Bundle
import android.util.Log
import com.stockware.R
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.webservices.PojoAddSupplier
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import com.stockware.webservices.Supplier
import io.michaelrocks.libphonenumber.android.NumberParseException
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil
import kotlinx.android.synthetic.main.fragment_add_supplier.*
import kotlinx.android.synthetic.main.fragment_add_supplier.ccpPhoneNumber
import kotlinx.android.synthetic.main.fragment_add_supplier.etPhoneNumber
import kotlinx.android.synthetic.main.fragment_edit_profile.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/*
    *fragment for adding supplier
 */
class AddSupplierFragment : BaseFragment() {
    var countryCode = "+61" // default for now Australia
    var supplierInfo: Supplier? = null
//    var countryName="Australia"
    private lateinit var phoneNumberUtil: PhoneNumberUtil
    val hashMap = HashMap<String, Any>()
    override fun getLayout(): Int {
        return R.layout.fragment_add_supplier
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.addSupplier), "", true)

        if (arguments != null) {
            setToolbar(getString(R.string.editSupplier), "", true)
            btnDone.setText(R.string.update)
            if (requireArguments().containsKey(Constants.SUPPLIER_ID)) {
                if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else {
                    CommonMethods.showProgressDialog(requireContext())
                    RestClient.get()
                        .getSupplierById(requireArguments().getInt(Constants.SUPPLIER_ID))
                        .enqueue(object : Callback<Supplier> {
                            override fun onFailure(
                                call: Call<Supplier>,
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
                                call: Call<Supplier>,
                                response: Response<Supplier>
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
                                    supplierInfo = response.body()
                                    etSupplierName.setText(supplierInfo!!.name)
                                    etSupplierCompany.setText(supplierInfo!!.company_name)
                                    etEmail.setText(supplierInfo!!.email)
                                    phoneNumberUtil =
                                        PhoneNumberUtil.createInstance(requireContext())
                                    var code = getCountryIsoCode(supplierInfo!!.phone)
                                    Log.d("countryCode", code!!)
                                    ccpPhoneNumber.setCountryForPhoneCode(supplierInfo!!.country_code.
                                    substring(1,supplierInfo!!.country_code.length).toInt())
                                    etPhoneNumber.setText(supplierInfo!!.phone)
//                                    etPhoneNumber.setText(
//                                        supplierInfo!!.phone.substring(
//                                            ccpPhoneNumber.selectedCountryCode.length + 1
//                                        )
//                                    )
                                    Log.d("infoSupplier", "$supplierInfo")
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
        } else {
            setToolbar(getString(R.string.addSupplier), "", true)
            btnDone.setText(R.string.done)
        }


        ccpPhoneNumber.setOnCountryChangeListener { selectedCountry ->
            countryCode = selectedCountry.phoneCode
            Log.d("phnCode", selectedCountry.phoneCode)
//            countryName= selectedCountry.name
//            Toast.makeText(
//                context,
//                "Updated " + selectedCountry.name,
//                Toast.LENGTH_SHORT
//            ).show()
        }
        btnDone.setOnClickListener {
            hashMap.clear()
            if (etSupplierName.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.supplierNameMsg)
                )
            else if (etSupplierCompany.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.supplierCompanyMsg)
                )
            else if(etEmail.text.trim().toString().isEmpty() && etPhoneNumber.text.toString().trim()    //checking if both fileds are empty
                    .isEmpty())
                CommonMethods.showToastMessage(
                    requireContext(),
                    "Please enter email or phone number."
                )
            else if(!etEmail.text.trim().toString().isEmpty() && !etPhoneNumber.text.toString()
                    .trim().isEmpty()   )  //checking if email and phn no are  not empty)
            {
                if (!CommonMethods.isValidEmail(etEmail.text.toString().trim()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterEmailMsg)
                    )
                else if (etPhoneNumber.text.toString().trim().length < 6)
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterValidMobile)
                    )
                else {
                    hashMap["name"] = etSupplierName.text.toString().trim()
                    hashMap["email"] = etEmail.text.toString().trim()
                    hashMap["phone"] =
                        etPhoneNumber.text.toString().trim().trimStart('0')
//                    hashMap["country_name"] = countryName
                    if (countryCode != null)
                        if (countryCode[0].toString().equals("+"))
                    hashMap["country_code"] =
                        countryCode
                        else
                    hashMap["country_code"] =
                        "+" + countryCode

                    if (arguments != null) {
                        hashMap["id"] = requireArguments().getInt(Constants.SUPPLIER_ID)
                        hashMap["company_name"] = etSupplierCompany.text.toString().trim()
                        updateSupplier(hashMap)
                    } else {
                        hashMap["company"] = etSupplierCompany.text.toString().trim()
                        addSupplier(hashMap)
                    }

                }
            }
            else {
            //if enterprise plan
            if (ApplicationGlobal.profile!!.plan_id.toString().toLowerCase()
                    .equals(Constants.ENTERPRISE_SUBSCRIPTION)
            ) {
                if(etEmail.text.toString().trim().isEmpty())  //if email is empty
               CommonMethods.showToastMessage(requireContext(),getString(R.string.plzEnterEmail))
               else if(!etEmail.text.toString().trim().isEmpty()){    //if email is not empty
                    if (!CommonMethods.isValidEmail(etEmail.text.toString().trim()))
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.enterEmailMsg)
                        )
                    else{
                        hashMap["name"] = etSupplierName.text.toString().trim()
                        hashMap["email"] = etEmail.text.toString().trim()
//                        hashMap["country_name"] = countryName  TODO
                        if (arguments != null) {
                            hashMap["id"] = requireArguments().getInt(Constants.SUPPLIER_ID)
                            hashMap["company_name"] = etSupplierCompany.text.toString().trim()
                            updateSupplier(hashMap)
                        } else {
                            hashMap["company"] = etSupplierCompany.text.toString().trim()
                            addSupplier(hashMap)
                        }

                    }
                }
            }  //if plan is business
            else {
                hashMap["name"] = etSupplierName.text.toString().trim()
                if (!etEmail.text.toString().trim().isEmpty()) {   //if email is not empty
                    if (!CommonMethods.isValidEmail(etEmail.text.toString().trim()))
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.enterEmailMsg)
                        )
                    else{
                        hashMap["email"] = etEmail.text.toString().trim()
                        if (arguments != null) {
                            hashMap["id"] = requireArguments().getInt(Constants.SUPPLIER_ID)
                            hashMap["company_name"] = etSupplierCompany.text.toString().trim()
                            updateSupplier(hashMap)
                        } else {
                            hashMap["company"] = etSupplierCompany.text.toString().trim()
                            addSupplier(hashMap)
                        }
                    }

                } else if (!etPhoneNumber.text.toString().trim().isEmpty()) {   //if mob no is not empty
//                    if (etPhoneNumber.text.toString().trim().length < 6)
                    if (etPhoneNumber.text.toString().trim().length < 6)
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.enterValidMobile)
                        )
                    else {
//                        hashMap["country_name"] = countryName
                        hashMap["phone"] =
                           etPhoneNumber.text.toString().trim().trimStart('0')
                        if (countryCode != null)
                            if (countryCode[0].toString().equals("+"))
                                hashMap["country_code"] =
                                    countryCode
                            else
                                hashMap["country_code"] =
                                    "+" + countryCode
                        if (arguments != null) {
                            hashMap["id"] = requireArguments().getInt(Constants.SUPPLIER_ID)
                            hashMap["company_name"] = etSupplierCompany.text.toString().trim()
                            updateSupplier(hashMap)
                        } else {
                            hashMap["company"] = etSupplierCompany.text.toString().trim()
                            addSupplier(hashMap)
                        }
                    }
                }
            }
        }
        }
    }

    fun addSupplier(hashMap: HashMap<String, Any>) {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.networkErrorMsg)
            )
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().addSupplier(hashMap)
                .enqueue(object : Callback<PojoAddSupplier> {
                    override fun onFailure(
                        call: Call<PojoAddSupplier>,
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
                        call: Call<PojoAddSupplier>,
                        response: Response<PojoAddSupplier>
                    ) {
                        CommonMethods.dismissProgressDialog()
                        Log.d("code", response.code().toString())
                        if (response.body() != null && response.isSuccessful) {
                            CommonMethods.showToastMessage(
                                context!!,
                                response.body()!!.message
                            )
                            if (ApplicationGlobal.profile!!.supplier_count == 0)
                                ApplicationGlobal.profile!!.supplier_count = 1  // for trial
                            CommonMethods.replaceFragmentWithoutBackStack(
                                fragmentManager!!,
                                SupplierListFragment()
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

    fun updateSupplier(hashMap: HashMap<String, Any>) {
        if (!CommonMethods.isNetworkConnected(requireContext()))
            CommonMethods.showToastMessage(
                requireContext(),
                getString(R.string.networkErrorMsg)
            )
        else {
            CommonMethods.showProgressDialog(requireContext())
            RestClient.get().updateSupplier(hashMap)
                .enqueue(object : Callback<PojoMessageResponse> {
                    override fun onFailure(call: Call<PojoMessageResponse>, t: Throwable) {
                        CommonMethods.dismissProgressDialog()
                        CommonMethods.showToastMessage(
                            requireContext(),
                            getString(R.string.timeOutMsg)
                        )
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
                            activity!!.onBackPressed()
                        }
                    }

                })
        }
    }

    private fun getCountryIsoCode(number: String): String? {
        val validatedNumber = if (number.startsWith("+")) number else "+$number"

        val phoneNumber = try {
            phoneNumberUtil.parse(validatedNumber, null)
        } catch (e: NumberParseException) {
            Log.e("TAG", "error during parsing a number")
            null
        }
        if (phoneNumber == null) return null
        return phoneNumberUtil.getRegionCodeForCountryCode(phoneNumber.countryCode)
    }
}