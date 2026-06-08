package com.stockware.utils

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.media.ExifInterface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Environment
import android.text.InputFilter
import android.text.SpannableString
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.stockware.R
import com.stockware.activities.SplashActivity
import com.stockware.fragments.WebViewFragment
import com.stockware.webservices.ErrorResponse
import com.stockware.webservices.ErrorResponseCase2
import com.stockware.webservices.PojoMessageResponse
import com.stockware.webservices.RestClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Converter
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.HashMap

class CommonMethods {
    companion object {

        var dialog: Dialog? = null
        var toast: Toast? = null

        /*
                * methods for fragment transactions
                 */
        fun addFragment(fragmentManager: FragmentManager, fragment: Fragment) {
            with(fragmentManager.beginTransaction()) {
                add(R.id.fragmentContainer, fragment)
                commit()
            }
        }

        fun replaceFragmentWithBackStack(
            fragmentManager: FragmentManager, fragment: Fragment

        ) {
            with(fragmentManager.beginTransaction()) {
                replace(R.id.fragmentContainer, fragment)
                addToBackStack(null)
                commit()
            }
        }

        fun replaceFragmentWithoutBackStack(
            fragmentManager: FragmentManager, fragment: Fragment
        ) {
            if(fragmentManager != null &&!fragmentManager.isStateSaved())
            with(fragmentManager.beginTransaction()) {
                replace(R.id.fragmentContainer, fragment)
                commit()
            }
        }

        /*
               check if email is valid
        */
        fun isValidEmail(email: String): Boolean {
            return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        }

        /*
                   fun for setting style of SpanStrings
         */
        fun spanStringRed(
            message: String,
            activity: Activity,
            fragmentManager: FragmentManager
        ): SpannableString {
            val ss = SpannableString(message)
            val clickableSpan: ClickableSpan = object : ClickableSpan() {
                override fun onClick(textView: View) {
                    val bundle = Bundle()
//                            if(message.equals("Privacy Policy"))
//                                bundle.putString(Constants.FRAG_NAME, R.string.privacyPolicy.toString())
//                    else
                    bundle.putString(Constants.STRING, message)
                    replaceFragmentWithBackStack(
                        fragmentManager,
                        WebViewFragment().apply { arguments = bundle })

                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false
                    ds.color = ContextCompat.getColor(activity, R.color.colorAccent)
                    ds.isUnderlineText = false
                    ds.typeface =
                        Typeface.create(
                            ResourcesCompat.getFont(activity, R.font.proxima_nova_bold),
                            Typeface.BOLD
                        )
                }
            }
            ss.setSpan(clickableSpan, 0, ss.length, 0)
            return ss
        }

        fun spanStringGrey(message: String, activity: Activity): SpannableString {
            val ss = SpannableString(message)

            val clickableSpan: ClickableSpan = object : ClickableSpan() {
                override fun onClick(textView: View) {

                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false
                    ds.color = ContextCompat.getColor(activity, R.color.secondaryTextColor)
                    ds.isUnderlineText = false
                    ds.typeface =
                        Typeface.create(
                            ResourcesCompat.getFont(activity, R.font.proximanova_regular),
                            Typeface.NORMAL
                        )
                }
            }
            ss.setSpan(clickableSpan, 0, ss.length, 0)
            return ss
        }

        fun showToastMessage(context: Context, msg: String) {
            toast = Toast.makeText(context, msg, Toast.LENGTH_SHORT)
            toast!!.show()
        }

        fun destroyToastMessage() {
            toast!!.cancel()

        }

        fun getfile(imgPath: String?): Bitmap? {
            val mOrientation: Int
            var bMapRotate: Bitmap? = null
            try {
                if (imgPath != null) {
                    val exif = ExifInterface(imgPath)
                    mOrientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)

                    val options = BitmapFactory.Options()
                    options.inJustDecodeBounds = true
                    BitmapFactory.decodeFile(imgPath, options)
                    options.inSampleSize = calculateInSampleSize(options, 400, 400)
                    options.inJustDecodeBounds = false
                    bMapRotate = BitmapFactory.decodeFile(imgPath, options)
                    if (mOrientation == 6) {
                        val matrix = Matrix()
                        matrix.postRotate(90f)
                        bMapRotate = Bitmap.createBitmap(
                            bMapRotate!!, 0, 0,
                            bMapRotate.width, bMapRotate.height,
                            matrix, true
                        )
                    } else if (mOrientation == 8) {
                        val matrix = Matrix()
                        matrix.postRotate(270f)
                        bMapRotate = Bitmap.createBitmap(
                            bMapRotate!!, 0, 0,
                            bMapRotate.width, bMapRotate.height,
                            matrix, true
                        )
                    } else if (mOrientation == 3) {
                        val matrix = Matrix()
                        matrix.postRotate(180f)
                        bMapRotate = Bitmap.createBitmap(
                            bMapRotate!!, 0, 0,
                            bMapRotate.width, bMapRotate.height,
                            matrix, true
                        )
                    }
                }
            } catch (e: OutOfMemoryError) {
                bMapRotate = null
                e.printStackTrace()
            } catch (e: IOException) {
                e.printStackTrace()
            } catch (e: Exception) {
                bMapRotate = null
                e.printStackTrace()
            }
            return bMapRotate
        }

        /*
        * calculate size
         */
        fun calculateInSampleSize(
            options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int
        ): Int {
            try {
                val height = options.outHeight
                val width = options.outWidth
                var inSampleSize = 1
                if (height > reqHeight || width > reqWidth) {
                    val halfHeight = height / 2
                    val halfWidth = width / 2
                    while (halfHeight / inSampleSize > reqHeight && halfWidth / inSampleSize > reqWidth) {
                        inSampleSize *= 2
                    }
                }
                return inSampleSize
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return 0
        }

        fun setUpPhotoFile(mContext: Context): File? {

            var imageF: File? = null
            val directoryPath =
                mContext.getExternalFilesDir(null)!!.absolutePath + File.separator + "PICS"
            try {
                if (Environment.MEDIA_MOUNTED == Environment
                        .getExternalStorageState()
                ) {
                    val storageDir = File(directoryPath).parentFile

                    if (storageDir != null) {
                        if (!storageDir.mkdirs()) {
                            if (!storageDir.exists()) {
                                Log.d("CameraSample", "failed to create directory")
                                return null
                            }
                        }
                    }
                    imageF = File.createTempFile(
                        Constants.JPEG_FILE_PREFIX
                                + System.currentTimeMillis() + "_",
                        Constants.JPEG_FILE_SUFFIX, storageDir
                    )
                } else {
                    Log.v(
                        mContext.getString(R.string.app_name),
                        "External storage is not mounted READ/WRITE."
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return imageF
        }

        fun saveImageToExternalStorage(finalBitmap: Bitmap, context: Context): File {
            val file: File

//            val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
//                .toString()
            val root1 = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES).toString()
            val myDir = File(root1 + "/PICS")
            myDir.mkdirs()
            val fname = (Constants.JPEG_FILE_PREFIX + System.currentTimeMillis()
                    + Constants.JPEG_FILE_SUFFIX)
            file = File(myDir, fname)
            if (file.exists())
                file.delete()
            try {
                val out = FileOutputStream(file)
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
                out.flush()
                out.close()
                return file
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return file
        }

        fun hideKeyBoardFrom(context: Context, view: View) {
            val imm: InputMethodManager =
                context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        fun logOutDialog(context: Context, activity: Activity, fragmentManager: FragmentManager) {
            val builder = AlertDialog.Builder(context)
            builder.setTitle(context.getString(R.string.logOut))
            builder.setMessage(context.getString(R.string.logoutDialogMsg))
            builder.setNegativeButton(R.string.no,
                DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })

            builder.setPositiveButton(context.getString(R.string.yes)) { dialog, which ->
                if (!isNetworkConnected(context))
                    showToastMessage(context, context.getString(R.string.networkErrorMsg))
                else {
                    showProgressDialog(context)
                    val hashMap = HashMap<String, String>()
                    hashMap["fcm_id"] = ApplicationGlobal.prefsManager.getFcmToken()
                    RestClient.get().logoutUser(hashMap).enqueue(object :
                        Callback<PojoMessageResponse> {
                        override fun onFailure(call: Call<PojoMessageResponse>, t: Throwable) {
                            dismissProgressDialog()
                            Log.d("failure", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<PojoMessageResponse>,
                            response: Response<PojoMessageResponse>
                        ) {
                            dismissProgressDialog()

                            if (response.body() != null && response.isSuccessful) {
                                ApplicationGlobal.prefsManager.logout()

                                ApplicationGlobal.isLogout = true
                                fragmentManager.popBackStack(
                                    null,
                                    FragmentManager.POP_BACK_STACK_INCLUSIVE
                                )
                                val intent = Intent(
                                    context,
                                    SplashActivity::class.java
                                )
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                activity.startActivity(intent)
                                NotificationManagerCompat.from(context).cancelAll()

                            } else {
                                showErrorMessage(
                                    context,
                                    response.errorBody()!!,
                                    response.code().toString(),
                                    activity,
                                    fragmentManager
                                )
                            }
                        }

                    })
                }


            }

            val dialog = builder.create()
            dialog.setOnShowListener {
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(ContextCompat.getColor(context, R.color.secondaryTextColor))
            }
            dialog.show()
        }

        fun dpToPx(dp: Int, context: Context): Int {
            return (dp * context.resources.displayMetrics.density).toInt()
        }

        /*
            method for network connection check
        */
        fun isNetworkConnected(context: Context): Boolean {
            var result = false
            val connectivityManager =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val networkCapabilities = connectivityManager.activeNetwork ?: return false
            val actNw =
                connectivityManager.getNetworkCapabilities(networkCapabilities) ?: return false
            result = when {
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
                actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
                else -> false
            }
            return result
        }

        /*
       for Showing progress dialog
        */
        fun showProgressDialog(context: Context) {
            if (dialog == null) {
                dialog = Dialog(context)
                dialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
                dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                dialog!!.setCancelable(false)
                dialog!!.setContentView(R.layout.dialog_progress_bar)
                dialog!!.show()
            }
        }

        fun dismissProgressDialog() {
            if (dialog != null) {
                dialog!!.dismiss()
                dialog = null
            }
        }

        /*
            *function for showing error msg
         */
        fun showErrorMessage(
            context: Context,
            responseBody: ResponseBody,
            code: String,
            activity: Activity,
            fragmentManager: FragmentManager
        ) {

            if (code.equals(Constants.ERROR_CODE404)) {
                val errorConverter = RestClient.getRetrofitInstance()
                    .responseBodyConverter<ErrorResponseCase2>(
                        ErrorResponseCase2::class.java,
                        arrayOfNulls<Annotation>(0)
                    )
                try {
                    val error = errorConverter.convert(responseBody)
                    showToastMessage(context, error!!.message)
                } catch (e: Exception) {
                    showToastMessage(context, "Unknown error occured")
                }

            } else if (code.equals(Constants.ERROR_CODE401)) {
                showToastMessage(context, "Session expired.")
                ApplicationGlobal.prefsManager.logout()

                ApplicationGlobal.isLogout = true
                fragmentManager.popBackStack(
                    null,
                    FragmentManager.POP_BACK_STACK_INCLUSIVE
                )
                val intent = Intent(
                    context,
                    SplashActivity::class.java
                )
                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                activity.startActivity(intent)
                NotificationManagerCompat.from(context).cancelAll()
            } else if (code.equals(Constants.ERROR_CODE500))
                showToastMessage(context, "Server error")
            else {
                val errorConverter = RestClient.getRetrofitInstance()
                    .responseBodyConverter<ErrorResponse>(
                        ErrorResponse::class.java,
                        arrayOfNulls<Annotation>(0)
                    )
                try {
                    val error = errorConverter.convert(responseBody)
                    showToastMessage(context, error!!.error_description)
                } catch (e: Exception) {
                    showToastMessage(context, "Unknown error occured")
                }

            }

        }

        fun backgroundImageColor(firstChar: String, context: Context): Int {
            val colorName: Int
            if (firstChar.equals("A") || firstChar.equals("G") || firstChar.equals("M") || firstChar.equals(
                    "S"
                ) || firstChar.equals("Y") ||
                firstChar.equals("a") || firstChar.equals("g") || firstChar.equals("m") || firstChar.equals(
                    "s"
                ) || firstChar.equals("y")
            )
                colorName = ContextCompat.getColor(context, R.color.pinkColor)
            else if (firstChar.equals("B") || firstChar.equals("H") || firstChar.equals("N") || firstChar.equals(
                    "T"
                ) || firstChar.equals("Z")
                || firstChar.equals("b") || firstChar.equals("h") || firstChar.equals("n") || firstChar.equals(
                    "t"
                ) || firstChar.equals("z")
            )
                colorName = ContextCompat.getColor(context, R.color.orangeColor)
            else if (firstChar.equals("C") || firstChar.equals("I") || firstChar.equals("O") || firstChar.equals(
                    "U"
                ) ||
                firstChar.equals("c") || firstChar.equals("i") || firstChar.equals("o") || firstChar.equals(
                    "u"
                )
            )
                colorName = ContextCompat.getColor(context, R.color.yellowColorImg)
            else if (firstChar.equals("D") || firstChar.equals("J") || firstChar.equals("P") || firstChar.equals(
                    "V"
                ) ||
                firstChar.equals("d") || firstChar.equals("j") || firstChar.equals("p") || firstChar.equals(
                    "v"
                )
            )
                colorName = ContextCompat.getColor(context, R.color.greenColorImg)
            else if (firstChar.equals("E") || firstChar.equals("K") || firstChar.equals("Q") || firstChar.equals(
                    "W"
                )
                || firstChar.equals("e") || firstChar.equals("k") || firstChar.equals("q") || firstChar.equals(
                    "w"
                )
            )
                colorName = ContextCompat.getColor(context, R.color.blueColor)
            else if (firstChar.equals(",") || firstChar.equals(".") || firstChar.equals("(") ||
                firstChar.equals(")") || firstChar.equals("&") || firstChar.equals(";") ||
                firstChar.equals("*") || firstChar.equals("!") || firstChar.equals("-") || firstChar.equals(
                    ":"
                ) || firstChar.equals("/")
            )
                colorName = ContextCompat.getColor(context, R.color.greyColor)
            else
                colorName = ContextCompat.getColor(context, R.color.purpleColor)

            return colorName
        }

        //function for filtering emojis
        fun emojiFilter(etPass: EditText) {
            etPass.setFilters(arrayOf(
                InputFilter { source, start, end, dst, dstart, dend ->
                    for (i in start until end) {
                        val type = Character.getType(source[i])
                        //System.out.println("Type : " + type);
                        if (type == Character.SURROGATE.toInt() || type == Character.OTHER_SYMBOL.toInt()) {
                            return@InputFilter ""
                        }
                    }
                    null
                }
            ))
        }

        //        fun getTimeWithFormat(dateTimeString: String, pattern: String): String {
//            val dateFormat: DateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
//            val timeFormat = SimpleDateFormat(pattern)
//            try {
//                return timeFormat.format(dateFormat.parse(dateTimeString))
//            } catch (e: java.lang.Exception) {
//                e.printStackTrace()
//            }
//            return ""
//        }
        //fun for getting date from time format
//        fun getDateWithFormat(dateTimeString: String, pattern: String): String {
//            try { //10-Feb-2018 13:49:17
//                val dateParser = SimpleDateFormat(pattern, Locale.getDefault())
//                dateParser.timeZone = TimeZone.getDefault()
//                val dateFormatter = SimpleDateFormat(
//                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()
//                )
//                val date = dateFormatter.parse(dateTimeString)
//                return dateParser.format(date)
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//            return ""
//        }
        fun getUTCtoLocalTime(ourDate: String, pattern: String): String? {
            var ourDate: String? = ourDate
            try {
                val formatter =
                    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                formatter.timeZone = TimeZone.getTimeZone("UTC")
                val value = formatter.parse(ourDate)
                val dateFormatter =
                    SimpleDateFormat(pattern) //this format changeable
                dateFormatter.timeZone = TimeZone.getDefault()
                ourDate = dateFormatter.format(value)
                //Log.d("ourDate", ourDate);
            } catch (e: java.lang.Exception) {
                ourDate = "00-00-0000 00:00"
            }
            return ourDate
        }

        fun getPattern(ourDate: String, pattern: String): String? {
            var ourDate: String? = ourDate
            try {
                val formatter =
                    SimpleDateFormat("yyyy-MM-dd")

                val value = formatter.parse(ourDate)
                val dateFormatter =
                    SimpleDateFormat(pattern) //this format changeable
                ourDate = dateFormatter.format(value)
                //Log.d("ourDate", ourDate);
            } catch (e: java.lang.Exception) {
                ourDate = "00-00-0000"
            }
            return ourDate
        }

        fun makeStatusBarGradient(color: String, context: Activity) {
            val colorCodes = color.split("/").toTypedArray()
            if (!colorCodes[0].startsWith("#"))
                colorCodes[0] = "#${colorCodes[0]}"

            if (!colorCodes[colorCodes.lastIndex].startsWith("#"))
                colorCodes[colorCodes.lastIndex] = "#${colorCodes[1]}"


            if (colorCodes[0].length < 7)
                colorCodes[0] = "#6300BF"

            if (colorCodes[colorCodes.lastIndex].length < 7)
                colorCodes[colorCodes.lastIndex] = "#FF3FEA"

            val colors = intArrayOf(
                Color.parseColor(colorCodes[0]),
                Color.parseColor(colorCodes[colorCodes.lastIndex])
            )

            val gd = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                colors
            )
            gd.cornerRadius = 0f

            context.window?.apply { setBackgroundDrawable(gd) }
        }
    }
}
