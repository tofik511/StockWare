package com.stockware.fragments

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.stockware.R
import com.stockware.activities.AccountTabActivity
import com.stockware.activities.SplashActivity
import com.stockware.dialog_fragments.ChangePasswordFragment
import com.stockware.utils.ApplicationGlobal
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.utils.GlideApp
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.PojoProfile
import com.stockware.webservices.PojoUpload
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.fragment_account.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.HashMap


/*
    *This fragment is for user account
 */

class AccountFragment : BaseFragment(), View.OnClickListener {
    private var mImagePath = ""
    private var imageFile: File? = null
    private var fileName = ""
    private var picClicked = false
    private var picUpdated = false

    override fun getLayout(): Int {
        return R.layout.fragment_account
    }

    override fun endMenuTextItemClicked() {
        val intent = Intent(context, AccountTabActivity::class.java)
        intent.putExtra(
            Constants.FRAG_NAME, (EditProfileFragment::class.java.name)
        )
        startActivity(intent)
    }


    @SuppressLint("ClickableViewAccessibility")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setToolbar(getString(R.string.myAccount), "Edit Profile", false)


        //setting onClickListener
        ivChoosePic.setOnClickListener(this)
        cvAddUser.setOnClickListener(this)
        cvAddSupplier.setOnClickListener(this)
        cvMySubscription.setOnClickListener(this)
        cvLogout.setOnClickListener(this)
        cvChangePassword.setOnClickListener(this)
        cvHelpFq.setOnClickListener(this)
        cvAddUnits.setOnClickListener(this)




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
        } else if (v == cvLogout) {
            CommonMethods.logOutDialog(
                requireContext(),
                requireActivity(),
                requireActivity().supportFragmentManager
            )
        } else if (v == cvChangePassword) {

            ChangePasswordFragment().show(
                requireActivity().supportFragmentManager,
                "changePass"
            )  // for checking purpose
        }


        else {
            val intent = Intent(context, AccountTabActivity::class.java)
            when (v) {
                cvHelpFq -> {
                    intent.putExtra(
                        Constants.FRAG_NAME, (WebViewFragment::class.java.name)
                    )
                }
                cvAddUser -> {
                    if (ApplicationGlobal.profile!!.has_sub_users == 0)      //when no user is added
                        intent.putExtra(
                            Constants.FRAG_NAME, (AddUserFragment::class.java.name)
                        )
                    else         //                when users are added
                        intent.putExtra(Constants.FRAG_NAME, (UserListFragment::class.java.name))

                }
                cvAddSupplier -> {
                    if (ApplicationGlobal.profile!!.supplier_count == 0)       //when no supplier is added
                        intent.putExtra(
                            Constants.FRAG_NAME, (AddSupplierFragment::class.java.name)
                        )
                    else   //when suppliers are added
                        intent.putExtra(
                            Constants.FRAG_NAME,
                            (SupplierListFragment::class.java.name)
                        )
                }
                cvMySubscription -> {
                    intent.putExtra(
                        Constants.FRAG_NAME, (SubscriptionFragment::class.java.name)
                    )
                }
                cvAddUnits -> {
                    intent.putExtra(
                        Constants.FRAG_NAME, (UnitsListFragment::class.java.name)
                    )
                }
            }
            startActivity(intent)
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
                        CommonMethods.getfile(mImagePath)!!, requireContext()
                    )
                    picClicked = true
                    tvProfilePic.visibility = View.GONE
                    GlideApp.with(this)
                        .load(imageFile).circleCrop()
                        .into(ivProfilePic)


                    if (imageFile != null) {
                        CommonMethods.showProgressDialog(requireContext())
                        val fileRequestBody = imageFile!!.asRequestBody("image/jpeg".toMediaTypeOrNull())
//                        val fileRequestBody =
//                            RequestBody.create(imageFile!!,"image/jpeg".toMediaTypeOrNull())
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
                                    setToolbar(
                                        getString(R.string.account),
                                        getString(R.string.update),
                                        false
                                    )
                                    picUpdated = true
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
                            CommonMethods.getfile(picturePath)!!, requireContext()
                        )
                        picClicked = true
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
                                    setToolbar(
                                        getString(R.string.account),
                                        getString(R.string.update),
                                        false
                                    )
                                    picUpdated = true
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

    override fun onResume() {
        super.onResume()
        if (ApplicationGlobal.prefsManager.getProfile().isEmpty()) {
            if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                CommonMethods.showProgressDialog(requireContext())
                RestClient.get().getProfile()
                    .enqueue(object : Callback<PojoProfile> {
                        override fun onFailure(
                            call: Call<PojoProfile>,
                            t: Throwable
                        ) {
                            CommonMethods.dismissProgressDialog()
                            CommonMethods.showToastMessage(
                                requireContext(),
                                getString(R.string.timeOutMsg)
                            )
                            Log.d("failure", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<PojoProfile>,
                            response: Response<PojoProfile>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            if (response.body() != null && response.isSuccessful) {
                                Log.d("code", response.code().toString())
                                ApplicationGlobal.prefsManager.setProfile(
                                    Gson().toJson(
                                        response.body()
                                    )
                                )
                                ApplicationGlobal.profile = response.body()
                                setProfileView()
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
        } else
            setProfileView()
    }

    fun setProfileView() {
        tvName.setText(ApplicationGlobal.profile!!.name)
        if (ApplicationGlobal.profile!!.phone != null)
            tvPhoneNumber.text =
                ApplicationGlobal.profile!!.country_code + " " + ApplicationGlobal.profile!!.phone
        tvEmail.text = ApplicationGlobal.profile!!.email

        if (ApplicationGlobal.profile!!.owner_id != null) {
            cvAddUser.visibility = View.GONE
            cvMySubscription.visibility = View.GONE
        } else {
            cvAddUser.visibility = View.VISIBLE
            cvMySubscription.visibility = View.VISIBLE
            if(ApplicationGlobal.profile!!.is_card_added!=1)
                tvRenewDate.text =
                    getString(R.string.trialExpire) + CommonMethods.getUTCtoLocalTime(
                        ApplicationGlobal.profile!!.current_period_end.toString(),
                        getString(R.string.datePattern)
                    )
          else  if (ApplicationGlobal.profile!!.is_unsubscribed == 1)
                tvRenewDate.text =
                    getString(R.string.subscriptionExpire) + CommonMethods.getUTCtoLocalTime(
                        ApplicationGlobal.profile!!.current_period_end.toString(),
                        getString(R.string.datePattern)
                    )
            else
                tvRenewDate.text =
                    getString(R.string.subscriptionRenew) + CommonMethods.getUTCtoLocalTime(
                        ApplicationGlobal.profile!!.current_period_end.toString(),
                        getString(R.string.datePattern)
                    )
        }
//            Log.d("pic",ApplicationGlobal.profile!!.image .toString())
        if (!picClicked) {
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

        }
        if (picUpdated)
            setToolbar(
                getString(R.string.account),
                getString(R.string.update),
                false
            )
        if (ApplicationGlobal.profile!!.has_sub_users == 0) {
            tvAddUser.text = getString(R.string.addAUser)
        } else
            tvAddUser.text = getString(R.string.users)
        if (ApplicationGlobal.profile!!.supplier_count == 0)
            tvAddSupplier.text = getString(R.string.addSupplier)
        else
            tvAddSupplier.text = getString(R.string.suppliers)
    }

}