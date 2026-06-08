package com.stockware.dialog_fragments

import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.stockware.R
import com.stockware.utils.CommonMethods
import com.stockware.utils.Constants
import com.stockware.utils.GlideApp
import com.stockware.webservices.PojoEditCategoryResponse
import com.stockware.webservices.PojoUpload
import com.stockware.webservices.RestClient
import kotlinx.android.synthetic.main.dialog_toolbar.*
import kotlinx.android.synthetic.main.fragment_edit_category_dialog.*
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
    *dialog fragment for editing category
 */

class EditCategoryDialogFragment() : DialogFragment(), View.OnClickListener {
    private var mImagePath = ""
    private var imageFile: File? = null
    private var fileName: String? = null
    var categoryId: Int? = null
    var image: String? = null
    var name: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_category_dialog, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        categoryId = requireArguments().getInt("category_id")
        image = requireArguments().getString("image")
        name = requireArguments().getString("name")
        etCategoryName.setText(name)
        if (image != null) {
            tvEditCategory.visibility = View.GONE
            ivEditCategory.setPadding(0, 0, 0, 0)
            GlideApp.with(requireContext())
                .load(Constants.BASE_URL_IMAGE + image + Constants.IMAGE_SIZE)
                .into(ivEditCategory)
        } else {
            tvEditCategory.visibility = View.VISIBLE
            tvEditCategory.setBackgroundColor(
                CommonMethods.backgroundImageColor(
                    name!!.substring(
                        0,
                        1
                    ), requireContext()
                )
            )
            tvEditCategory.setText(name!!.substring(0, 1).toUpperCase())
        }

        //setting title of toolbar
        tvCenter.text = getString(R.string.editCategory)
        ivEditCategory.setOnClickListener(this)
        ivCancel.setOnClickListener(this)
        btnUpdate.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        if (v == ivCancel)
            dismiss()
        else if (v == ivEditCategory) {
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
        } else if (v == btnUpdate) {
            if (etCategoryName.text.toString().trim().isEmpty())
                CommonMethods.showToastMessage(requireContext(), getString(R.string.enterName))
            else if (etCategoryName.text.toString().trim().equals(name) && fileName==null)
                CommonMethods.showToastMessage(requireContext(), getString(R.string.noChanges))
           else if (!CommonMethods.isNetworkConnected(requireContext()))
                CommonMethods.showToastMessage(
                    requireContext(),
                    getString(R.string.networkErrorMsg)
                )
            else {
                val hashMap = HashMap<String, Any>()
                hashMap["id"] = categoryId!!
                if (name != etCategoryName.text.toString().trim())
                    hashMap["name"] = etCategoryName.text.toString().trim()
                if (fileName != null)
                    hashMap["image"] = fileName!!
                CommonMethods.showProgressDialog(requireContext())
                RestClient.get().editCategory(hashMap)
                    .enqueue(object : Callback<PojoEditCategoryResponse> {
                        override fun onFailure(
                            call: Call<PojoEditCategoryResponse>,
                            t: Throwable
                        ) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("failure ", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<PojoEditCategoryResponse>,
                            response: Response<PojoEditCategoryResponse>
                        ) {
                            CommonMethods.dismissProgressDialog()
                            Log.d("code", response.code().toString())
                            if (response.body() != null && response.isSuccessful) {
                                val intent = Intent(Constants.INTENT_FILTER_UPDATE_LIST)
                                LocalBroadcastManager.getInstance(context!!).sendBroadcast(intent)
                                dismiss()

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
                    tvEditCategory.visibility = View.GONE
                   ivEditCategory.setPadding(0,0,0,0)
                    GlideApp.with(requireContext())
                        .load(imageFile!!)
                        .into(ivEditCategory)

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
                                        response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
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
                        tvEditCategory.visibility = View.GONE
                        ivEditCategory.setPadding(0,0,0,0)
                        GlideApp.with(this).load(imageFile!!)
                            .into(ivEditCategory)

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
                                        response.errorBody()!!, response.code().toString(),requireActivity(),requireFragmentManager()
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