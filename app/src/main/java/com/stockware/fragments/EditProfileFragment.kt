package com.stockware.fragments

import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.KeyEvent
import android.view.View
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.SplashActivity
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.utils.GlideApp
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.PojoUpload
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_edit_profile.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.HashMap
import android.widget.TextView
import android.widget.TextView.OnEditorActionListener
import android.view.inputmethod.EditorInfo
import kotlinx.android.synthetic.main.fragment_edit_profile.ccpPhoneNumber
import kotlinx.android.synthetic.main.fragment_edit_profile.etCompanyName
import kotlinx.android.synthetic.main.fragment_edit_profile.etName
import kotlinx.android.synthetic.main.fragment_edit_profile.etPhoneNumber
import kotlinx.android.synthetic.main.fragment_signup.*
import okhttp3.RequestBody.Companion.asRequestBody


class EditProfileFragment : BaseFragment(), View.OnClickListener {
    private var mImagePath = ""
    private var imageFile: File? = null
    private var fileName = ""
    var countryCode = "+61"


    override fun endMenuTextItemClicked() {

    }

    override fun getLayout(): Int {
        return R.layout.fragment_edit_profile
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        toolbar.setNavigationIcon(R.drawable.back_toolbar)
        toolbar.setNavigationOnClickListener { requireActivity().onBackPressed() }
        toolbar.title = getString(R.string.editProfile)

        etName.setText(ApplicationGlobal.profile!!.name)
        etCompanyName.setText(ApplicationGlobal.profile!!.company_name)
//        etName.setOnEditorActionListener(OnEditorActionListener { v, actionId, event ->
////           if(event!=null)
//            if ((actionId == EditorInfo.IME_ACTION_NEXT )) {
//                //do something here.
//                    Log.d("enterPress","yes")
//                 true
//            }
//            false
//        })
//        tvEmailId.text=ApplicationGlobal.profile!!.email
        if (ApplicationGlobal.profile!!.phone != null) {
            etPhoneNumber.setText(ApplicationGlobal.profile!!.phone)
        }


        if (ApplicationGlobal.profile!!.country_code != null)
            ccpPhoneNumber.setCountryForPhoneCode(ApplicationGlobal.profile!!.country_code.
            substring(1,ApplicationGlobal.profile!!.country_code.length).toInt())


        if (ApplicationGlobal.profile!!.image != null) {
            tvProfilePic.visibility = View.GONE

            GlideApp.with(requireContext())
                .load(Constants.BASE_URL_IMAGE + ApplicationGlobal.profile!!.image + Constants.IMAGE_SIZE)
                .placeholder(R.drawable.circular_placeholder).circleCrop()
                .into(ivProfilePic)
        } else {
            tvProfilePic.visibility = View.VISIBLE
            (tvProfilePic.getBackground() as GradientDrawable).setColor(
                CommonMethods.backgroundImageColor(
                    ApplicationGlobal.profile!!.name.substring(0, 1),
                    requireContext()
                )
            )
            tvProfilePic.setText(
                ApplicationGlobal.profile!!.name.substring(0, 1).toUpperCase()
            )
        }
        ivChoosePic.setOnClickListener(this)
        btnUpdate.setOnClickListener(this)
        ccpPhoneNumber.setOnCountryChangeListener { selectedCountry ->
            countryCode = selectedCountry.phoneCode
            Log.d("phnCode", selectedCountry.phoneCode)
        }
    }

    override fun onClick(v: View?) {
        when (v!!.id) {
            R.id.ivChoosePic -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (ActivityCompat.checkSelfPermission(
                            requireContext(),
                            android.Manifest.permission.CAMERA
                        )
                        == PackageManager.PERMISSION_DENIED ||
                        ActivityCompat.checkSelfPermission(
                            requireContext(),
                            android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                        == PackageManager.PERMISSION_DENIED
                    ) {
                        //permission was not enabled
                        val permission = arrayOf(
                            android.Manifest.permission.CAMERA,
                            android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                        //show popup to request permission
                        requestPermissions(permission, Constants.PERMISSION_CODE)
                    } else {
                        //permission already granted
                        pictureOption()
                    }
                } else {
                    //system os is < marshmallow
                    pictureOption()
                }
            }
            R.id.btnUpdate -> {
                var countryCodeWithPlus = ""
                if (countryCode[0].toString().equals("+"))
                    countryCodeWithPlus =
                        countryCode
                else
                    countryCodeWithPlus =
                        "+" + countryCode
                if (etName.text.toString().trim().isEmpty())
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterNameMsg)
                    )
                else if (etPhoneNumber.text.toString().trim().isEmpty())
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterPhoneNo)
                    )
                else if (etPhoneNumber.text.toString().trim().length < 6)
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterValidMobile)
                    )
                else if (etCompanyName.text.toString().trim().isEmpty())
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.enterCompanyNameMsg)
                    )
                else if(ApplicationGlobal.profile!!.name.equals(etName.text.toString().trim())&& ApplicationGlobal.profile!!.phone.equals(
                        etPhoneNumber.text.toString().trim()) && fileName=="" && countryCodeWithPlus==ApplicationGlobal.profile!!.country_code
                    &&ApplicationGlobal.profile!!.company_name.equals(etCompanyName.text.toString().trim()))
                CommonMethods.showToastMessage(requireContext(),"Nothing to Update")

                else if (!CommonMethods.isNetworkConnected(requireContext()))
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.networkErrorMsg)
                    )
                else {
                    CommonMethods.showProgressDialog(requireContext())
                    val hashMap = HashMap<String, String>()
                    if (!ApplicationGlobal.profile!!.name.equals(etName.text.toString().trim()))
                        hashMap["name"] = etName.text.toString().trim()
                    if (!ApplicationGlobal.profile!!.company_name.equals(etCompanyName.text.toString().trim()))
                        hashMap["company_name"] = etCompanyName.text.toString().trim()
                    if (!ApplicationGlobal.profile!!.phone.equals(
                            etPhoneNumber.text.toString().trim()
                        )
                    ) {
                        hashMap["phone"] = etPhoneNumber.text.toString().trim()
                        hashMap["country_code"] =
                            countryCodeWithPlus
                    } else if (ApplicationGlobal.profile!!.country_code != countryCodeWithPlus) {
                        hashMap["phone"] = etPhoneNumber.text.toString().trim()
                        hashMap["country_code"] =
                            countryCodeWithPlus
                    }
                    if (fileName != "")
                        hashMap["image"] = fileName

                    RestClient.get().editProfile(hashMap)
                        .enqueue(object : Callback<PojoMessageResponse> {
                            override fun onFailure(call: Call<PojoMessageResponse>, t: Throwable) {
                                CommonMethods.dismissProgressDialog()
                            }

                            override fun onResponse(
                                call: Call<PojoMessageResponse>,
                                response: Response<PojoMessageResponse>
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {

                                    CommonMethods.showToastMessage(requireContext(),response.body()!!.message)
                                    //hit get profile as response is diff of put profile
                                    CommonMethods.hideKeyBoardFrom(context!!, view!!)
                                    ApplicationGlobal.profile!!.name = etName.text.toString().trim()
                                    if (fileName != null && fileName.isNotEmpty())
                                        ApplicationGlobal.profile!!.image = fileName
                                    else {
                                        if (ApplicationGlobal.profile!!.image != null) {
                                            tvProfilePic.visibility = View.GONE
                                            GlideApp.with(requireContext())
                                                .load(Constants.BASE_URL_IMAGE + ApplicationGlobal.profile!!.image + Constants.IMAGE_SIZE)
                                                .placeholder(R.drawable.circular_placeholder)
                                                .circleCrop()
                                                .into(ivProfilePic)
                                        } else {
                                            tvProfilePic.visibility = View.VISIBLE
                                            (tvProfilePic.background as GradientDrawable).setColor(
                                                CommonMethods.backgroundImageColor(
                                                    etName.text.toString().trim().substring(0, 1),
                                                    requireContext()
                                                )
                                            )
                                            tvProfilePic.setText(
                                                etName.text.toString().trim().substring(0, 1)
                                                    .toUpperCase()
                                            )
                                        }
                                    }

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
                                                    if (ApplicationGlobal.profile!!.is_unsubscribed != null && ApplicationGlobal.profile!!.is_unsubscribed == 1) {
                                                        val sdf = SimpleDateFormat("yyyy-MM-dd")
                                                        val currentDate = sdf.format(Date())
                                                        if (CommonMethods.getUTCtoLocalTime(
                                                                response.body()!!.current_period_end,
                                                                "yyyy-MM-dd"
                                                            ).equals
                                                                (currentDate)
                                                        ) {
                                                            ApplicationGlobal.prefsManager.logout()
                                                            ApplicationGlobal.isLogout = true
                                                            requireActivity().supportFragmentManager
                                                                .popBackStack(
                                                                    null,
                                                                    FragmentManager.POP_BACK_STACK_INCLUSIVE
                                                                )
                                                            val intent = Intent(
                                                                requireActivity(),
                                                                SplashActivity::class.java
                                                            )
                                                            intent.flags =
                                                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                            startActivity(intent)
                                                        }
                                                    }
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
    }

    private fun pictureOption() {
        val options =
            arrayOf<CharSequence>(
                getString(R.string.takePhoto),
                getString(R.string.chooseFromGallery),
                getString(R.string.cancel)
            )
        val builder: AlertDialog.Builder = AlertDialog.Builder(context)
        builder.setTitle(getString(R.string.addPhoto))
        builder.setItems(options, DialogInterface.OnClickListener { dialog, item ->
            when {
                options[item] == getString(R.string.takePhoto) -> {
                    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                    var f: File? = null
                    try {
                        f = CommonMethods.setUpPhotoFile(requireContext())
                        mImagePath = f!!.absolutePath
                        val imageUri = FileProvider.getUriForFile(
                            requireContext(),
                            requireActivity().packageName.toString() + ".provider",  //(use your app signature + ".provider" )
                            f
                        )
                        intent.putExtra(
                            MediaStore.EXTRA_OUTPUT,
                            imageUri
                        )
                    } catch (e: IOException) {
                        e.printStackTrace()
                        f = null
                        mImagePath = null!!
                    }
                    startActivityForResult(
                        intent,
                        1
                    )
                }
                options[item] == getString(R.string.chooseFromGallery) -> {
                    val intent = Intent(
                        Intent.ACTION_PICK,
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    )
                    startActivityForResult(intent, 2)
                }
                options[item] == getString(R.string.cancel) -> {
                    dialog.dismiss()
                }
            }
        })
        builder.show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        //called when user presses ALLOW or DENY from Permission Request Popup
        when (requestCode) {
            Constants.PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] ==
                    PackageManager.PERMISSION_GRANTED && grantResults[1] == PackageManager.PERMISSION_GRANTED
                ) {
                    //permission from popup was granted
                    pictureOption()
                } else {
                    //permission from popup was denied
                    CommonMethods.showToastMessage(
                        requireContext(),
                        getString(R.string.toastMsgPermissionDenied)
                    )

                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
//        called when image was captured from camera intent
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == Constants.REQUEST_CODE_CAMERA) {
                if (CommonMethods.getfile(mImagePath) != null) {
                    imageFile = CommonMethods.saveImageToExternalStorage(
                        CommonMethods.getfile(mImagePath)!!
                        , requireContext()
                    )
                    tvProfilePic.visibility = View.GONE
                    GlideApp.with(this)
                        .load(imageFile).circleCrop()
                        .into(ivProfilePic)


                    if (imageFile != null) {
                        CommonMethods.showProgressDialog(requireContext())

                        val fileRequestBody = imageFile!!.asRequestBody("image/jpeg".toMediaTypeOrNull())
                        RestClient.get().uploadPicture(
                            MultipartBody.Part.createFormData(
                                "file",
                                imageFile!!.name,
                                fileRequestBody
                            )
                        ).enqueue(object : Callback<PojoUpload> {
                            override fun onFailure(call: Call<PojoUpload>, t: Throwable) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", t.message!!)
                            }

                            override fun onResponse(
                                call: Call<PojoUpload>,
                                response: Response<PojoUpload>
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
                                    fileName = response.body()!!.file

                                } else {
                                    fileName = ""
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

            } else if (requestCode == Constants.REQUEST_CODE_GALLERY) {
                if (data != null) {
                    val selectedImage = data.data
                    val filePathColumn = arrayOf(MediaStore.Images.Media.DATA)
                    val cursor = requireContext().contentResolver.query(
                        selectedImage!!,
                        filePathColumn, null, null, null
                    )
                    cursor?.moveToFirst()
                    val columnIndex = cursor?.getColumnIndex(filePathColumn[0])
                    val picturePath = cursor?.getString(columnIndex!!)
                    if (CommonMethods.getfile(picturePath) != null) {
                        imageFile = CommonMethods.saveImageToExternalStorage(
                            CommonMethods.getfile(picturePath)!!
                            , requireContext()
                        )

                        tvProfilePic.visibility = View.GONE
                        GlideApp.with(this).load(imageFile).circleCrop()
                            .into(ivProfilePic)

                    }
                    cursor?.close()

                    if (imageFile != null) {
                        CommonMethods.showProgressDialog(requireContext())
                        val fileRequestBody = imageFile!!.asRequestBody("image/jpeg".toMediaTypeOrNull())
                        RestClient.get().uploadPicture(
                            MultipartBody.Part.createFormData(
                                "file",
                                imageFile!!.name,
                                fileRequestBody
                            )
                        ).enqueue(object : Callback<PojoUpload> {
                            override fun onFailure(call: Call<PojoUpload>, t: Throwable) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", t.message!!)
                            }

                            override fun onResponse(
                                call: Call<PojoUpload>,
                                response: Response<PojoUpload>
                            ) {
                                CommonMethods.dismissProgressDialog()
                                Log.d("code", response.code().toString())
                                if (response.body() != null && response.isSuccessful) {
                                    fileName = response.body()!!.file


                                } else {
                                    fileName = ""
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
    }
}