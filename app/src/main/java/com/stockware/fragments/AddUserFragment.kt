package com.stockware.fragments

import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import com.stockware.R
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.utils.GlideApp
import com.stockware.webservices.PojoAddUser
import com.stockware.webservices.PojoUpload
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_account.ivChoosePic
import kotlinx.android.synthetic.main.fragment_add_supplier.*
import kotlinx.android.synthetic.main.fragment_add_user.*
import kotlinx.android.synthetic.main.fragment_add_user.btnDone
import kotlinx.android.synthetic.main.fragment_add_user.ccpPhoneNumber
import kotlinx.android.synthetic.main.fragment_add_user.etEmail
import kotlinx.android.synthetic.main.fragment_add_user.etPhoneNumber
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.IOException

/*
    *fragment for adding user
 */
class AddUserFragment : BaseFragment(), View.OnClickListener {
    var countryCode = "+61" // default for now Australia
    private var mImagePath = ""
//    var countryName="Australia"
    private var imageFile: File? = null
    private var fileName: String? = null

    override fun getLayout(): Int {
        return R.layout.fragment_add_user
    }

    override fun endMenuTextItemClicked() {

    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.addAUser), "", true)
        CommonMethods.emojiFilter(etEnterPass)
        ivChoosePic.setOnClickListener(this)
        btnDone.setOnClickListener(this)
        ccpPhoneNumber.setOnCountryChangeListener { selectedCountry ->
            countryCode = selectedCountry.phoneCode
            Log.d("phnCode", selectedCountry.phoneCode)
//            countryName= selectedCountry.name
            Log.d("countryName", selectedCountry.name)
        }
    }

    override fun onClick(v: View?) {
        if (v == ivChoosePic) {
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
        } else if (v == btnDone) {
            if (etNameAddUser.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(requireContext(), getString(R.string.enterNameMsg))
            else if (!CommonMethods.isValidEmail(etEmail.text.toString().trim()))
                CommonMethods.showToastMessage(requireContext(), getString(R.string.enterEmailMsg))
            else if(etPhoneNumber.text.toString().trim().length<6)
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.enterValidMobile)
                )
            else if (etEnterPass.text.toString().trim().length < 8)
                CommonMethods.showToastMessage(requireContext(), getString(R.string.passLenMsg))
            else if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(requireContext(), getString(R.string.networkErrorMsg))
            else {
                CommonMethods.showProgressDialog(requireContext())
                val hashMap = HashMap<String, Any>()
                hashMap["name"] = etNameAddUser.text.toString().trim()
                hashMap["email"] = etEmail.text.toString().trim()
                hashMap["password"] = etEnterPass.text.toString().trim()
                hashMap["phone"] =
                    etPhoneNumber.text.toString().trim().trimStart('0')
                if (countryCode != null)
                    if (countryCode[0].toString().equals("+"))
                        hashMap["country_code"] =
                            countryCode
                    else
                        hashMap["country_code"] =
                            "+" + countryCode

                if (fileName != null)
                    hashMap["image"] = fileName!!
                hashMap["business_id"] = ApplicationGlobal.profile!!.business_id

                RestClient.get().addUser(hashMap)
                    .enqueue(object : Callback<PojoAddUser> {
                        override fun onFailure(
                            call: Call<PojoAddUser>,
                            t: Throwable
                        ) {
                            CommonMethods.dismissProgressDialog()
                            CommonMethods.showToastMessage(requireContext(),getString(R.string.timeOutMsg))
                            Log.d("failure ", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<PojoAddUser>,
                            response: Response<PojoAddUser>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {

                                CommonMethods.showToastMessage(context!!, response.body()!!.message)
                                if(ApplicationGlobal.profile!!.has_sub_users==0)
                                ApplicationGlobal.profile!!.has_sub_users = 1  // for trial
                                CommonMethods.replaceFragmentWithoutBackStack(fragmentManager!!,UserListFragment())

                            } else {
                                CommonMethods.showErrorMessage(
                                    context!!,
                                    response.errorBody()!!,response.code().toString(),requireActivity(),requireFragmentManager()
                                )
                            }
                        }
                    })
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
                    PackageManager.PERMISSION_GRANTED && grantResults[1]==PackageManager.PERMISSION_GRANTED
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
                   ,requireContext())

                    GlideApp.with(this)
                        .load(imageFile)
                        .circleCrop()
                        .into(ivProfilePicAddUser)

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
                                    CommonMethods.showErrorMessage(
                                        context!!,
                                        response.errorBody()!!,response.code().toString(),requireActivity(),requireFragmentManager()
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
                        ,requireContext())
                        GlideApp.with(this)
                            .load(imageFile)
                            .circleCrop()
                            .into(ivProfilePicAddUser)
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
                                    CommonMethods.showErrorMessage(
                                        context!!,
                                        response.errorBody()!!,response.code().toString(),requireActivity(),requireFragmentManager()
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