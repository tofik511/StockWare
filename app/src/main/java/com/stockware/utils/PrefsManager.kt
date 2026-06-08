package com.stockware.utils

import android.content.Context
import android.content.SharedPreferences


class PrefsManager(context: Context) {
    val PREFS_FILENAME = "com.stockware.utils.prefs"
    private var mSharedPreferences: SharedPreferences
    private var mEditor: SharedPreferences.Editor

    init {
        mSharedPreferences = context.getSharedPreferences(PREFS_FILENAME, Context.MODE_PRIVATE)
        mEditor = mSharedPreferences.edit()
    }
    /*
       * getting and setting of session id that we got at loginSignUp
        */
    fun getSessionId(): String {
        return mSharedPreferences.getString("sessionId", "").toString()
    }
    fun setSessionId(sessionId: String) {
        mEditor.putString("sessionId", sessionId)
        mEditor.apply()
    }
    /*
      * getting and setting of session id that we got at loginSignUp
       */
    fun getEmailId(): String {
        return mSharedPreferences.getString("emailId", "").toString()
    }
    fun setEmailId(emailId: String) {
        mEditor.putString("emailId", emailId)
        mEditor.apply()
    }
    /*
     * getting and setting if email verified or not
      */
    fun isEmailVerified(): Boolean {
        return mSharedPreferences.getBoolean("emailVerified", false)
    }
    fun setEmailVerified(emailVerified: Boolean) {
        mEditor.putBoolean("emailVerified", emailVerified)
        mEditor.apply()
    }
    /*
      * getting and setting if payment method added or not
       */
    fun isSubscriptionDone(): Boolean {
        return mSharedPreferences.getBoolean("subscription", false)
    }
    fun setSubscription(subscription: Boolean) {
        mEditor.putBoolean("subscription",subscription)
        mEditor.apply()
    }

    /*
      * getting and setting fcmId from firebase
       */

    fun getFcmToken():String{
        return mSharedPreferences.getString("fcmToken","").toString()
    }
    fun setFcmToken(fcmToken:String){
        mEditor.putString("fcmToken",fcmToken)
        mEditor.apply()
    }

    fun getSubscriptionType():Int{
        return mSharedPreferences.getInt("subscriptionType",-1)
    }
    fun setSubscriptionType(subscriptionType:Int){
        mEditor.putInt("subscriptionType",subscriptionType)
        mEditor.apply()
    }

    fun getPlanId():String{
        return mSharedPreferences.getString("plan_id","").toString()
    }
    fun setPlanID(plan_id:String){
        mEditor.putString("plan_id",plan_id)
        mEditor.apply()
    }
//    fun isSubUser():String{
//        return mSharedPreferences.getString("plan_id","").toString()
//    }
//    fun setSubUser(plan_id:String){
//        mEditor.putString("plan_id",plan_id)
//        mEditor.apply()
//    }

    /*
      * getting and setting device_id
       */
    fun getDeviceId():String{
        return mSharedPreferences.getString("deviceId","").toString()
    }

    fun setDeviceId(deviceId:String){
        mEditor.putString("deviceId",deviceId)
        mEditor.apply()
    }

    /*
         * getting and setting if Login Done or not
           */
    fun isLogin(): Boolean {
        return mSharedPreferences.getBoolean("isLogin", false)
    }

    fun setLogin(isLogin: Boolean) {
        mEditor.putBoolean("isLogin", isLogin)
        mEditor.apply()
    }

    /*
    * getting and setting profile
     */
    fun getProfile(): String {
        return mSharedPreferences.getString("profile", "").toString()
    }

    fun setProfile(profile: String) {
        mEditor.putString("profile", profile)
        mEditor.apply()
    }

    fun isSubUser(): Boolean {
        return mSharedPreferences.getBoolean("subUser", false)
    }

    fun setSubUser(subUser: Boolean) {
        mEditor.putBoolean("subUser", subUser)
        mEditor.apply()
    }

    /*
  * in case of logout or forbidden this message will be called
  * clearing profle and session id in ApplicationGlobal
  * clear shared preferneces
   */
    fun logout() {
        ApplicationGlobal.sessionId = ""
        ApplicationGlobal.profile = null
        setSessionId("")
        setProfile("")
        setLogin(false)
        setPlanID("")
        setProfile("")
        setSubUser(false)
        setSubscription(false)
        setEmailId("")  //to be confirmed
        setEmailVerified(false)  //to be confirmed
//        setSubscription(false)

    }

}