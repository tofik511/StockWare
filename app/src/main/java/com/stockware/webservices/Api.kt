package com.stockware.webservices

import com.google.gson.JsonElement
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.*


interface Api {

    //for signup
    @POST("signup")
    fun signup(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoSignup>

    //for login
    @POST("login")
    fun login(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoLogin>

    //for forgot password
    @POST("forgot/password")
    fun forgotPassword(
        @Body hashMap: HashMap<String, String>
    ): Call<PojoMessageResponse>

    //for resend Email
    @GET("resend/email")
    fun resendEmail(
        @Query("email") email: String,
        @Query("type") type: Int
    ): Call<PojoMessageResponse>


    //for getting profile
    @GET("profile")
    fun getProfile(): Call<PojoProfile>


    //for adding user
    @POST("sub/user")
    fun addUser(@Body hashMap: HashMap<String, Any>): Call<PojoAddUser>

    //for getting Users List
    @GET("sub/users")
    fun getUsers(): Call<List<PojoUserListItem>>

    //deleting user from list
    @DELETE("sub/user")
    fun deleteUser(@Query("sub_user_id") sub_user_id: Int): Call<PojoMessageResponse>

    // for uploading picture
    @Multipart
    @POST("upload/aws")
    fun uploadPicture(
        @Part part: MultipartBody.Part
    ): Call<PojoUpload>

    @PUT("profile")
    fun editProfile(@Body hashMap: HashMap<String, String>): Call<PojoMessageResponse>

    @PUT("change/password")
    fun changePassword(@Body hashMap: HashMap<String, String>): Call<PojoMessageResponse>

    //for adding supplier
    @POST("supplier")
    fun addSupplier(@Body hashMap: HashMap<String, Any>): Call<PojoAddSupplier>

    //for getting Suppliers List
    @GET("suppliers")
    fun getSuppliers(): Call<List<Supplier>>

    //deleting supplier from list
    @DELETE("supplier")
    fun deleteSupplier(@Query("supplier_id") supplier_id: Int): Call<PojoMessageResponse>

    //for logout
    @PUT("logout")
    fun logoutUser(@Body hashMap: HashMap<String, String>): Call<PojoMessageResponse>

    //for creating Category
    @POST("category")
    fun createCategory(
        @Body hashMap: HashMap<String, String>
    ): Call<PojoCreateCategory>

    //for getting categories List
    @GET("category")
    fun getCategories(): Call<PojoCategoryList>

    //deleting category from list
    @HTTP(method = "DELETE", path = "category", hasBody = true)
    fun deleteCategory(@Body hashMap: HashMap<String, Int>): Call<PojoMessageResponse>

    //for editing category
    @PUT("category")
    fun editCategory(@Body hashMap: HashMap<String, Any>): Call<PojoEditCategoryResponse>

    //for getting product list
    @GET("products")
    fun getProducts(@Query("category_id") category_id: Int): Call<NewProductsResponse>

    //for adding or deleting products
    @POST("products")
    fun updateProducts(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>

    @POST("subscription")
    fun addSubscription(
        @Body hashMap: HashMap<String, String>
    ): Call<PojoMessageResponse>

    @PUT("card")
    fun addCard(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>

    @PUT("subscription")
    fun changeSubscription(
        @Body hashMap: HashMap<String, String>
    ): Call<PojoMessageResponse>

    //for matching promo
    @GET("promo/code")
    fun getPromoCode(@Query("promo") promo: String): Call<PojoApplyCouponResponse>

    //for applying coupon
    @PUT("subscription/coupon")
    fun applyCoupon(
        @Body hashMap: HashMap<String, String>
    ): Call<PojoMessageResponse>

    //for getting templates List
    @GET("templates")
    fun getTemplates(): Call<List<PojoGetTemplatesResponseItem>>

    //for getting particular template
    @GET("template")
    fun getTemplate(@Query("template_id") template_id: Int): Call<List<Field>>

    @POST("template/field")
    fun addField(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>

    //deleting fields from list
    @HTTP(method = "DELETE", path = "template/field", hasBody = true)
    fun deleteFields(@Body hashMap: HashMap<String, Any>): Call<PojoMessageResponse>

    @PUT("template/field")
    fun editFields(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>


    @POST("template")
    fun addTemplate(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoPostTemplateResponse>

    @POST("order")
    fun createOrder(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoCreateOrderResponse>

    //for getting orders
    @GET("orders")
    fun getOrders(
        @Query("filter_by") filter_by: Int?,
        @Query("start_date") start_date: String?,
        @Query("end_date") end_date: String?
    ): Call<List<PojoGetOrdersResponseItem>>

    //for editing order
    @PUT("order")
    fun editOrder(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>

    //for getting orderDetail
    @GET("order")
    fun getOrderDetail(
        @Query("order_id") order_id: Int,
        @Query("filter_by_category") filter_by_category: ArrayList<String>?,
        @Query("filter_by_supplier") filter_by_supplier: ArrayList<Int>?,
        @Query("sort_by") sort_by: Int?,
        @Query("filter_by") filter_by:Int?
    ): Call<JsonElement>

    //for getting comments
    @GET("order/comments")
    fun getComments(@Query("order_id") order_id: Int): Call<List<PojoGetCommentsResponseItem>>

    //for posting comment
    @POST("order/comment")
    fun postComment(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoPostCommentResponse>


    @DELETE("order")
    fun deleteOrder(@Query("order_id") order_id: Int): Call<PojoMessageResponse>


    //for sending mail to supplier
    @POST("send/supplier")
    fun sendSupplier(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoSendSupplierResponse>

    //for getting productsList from order detail Api
    @GET("order")
    fun getProductsList(@Query("order_id") order_id: Int): Call<PojoSelectProductsResponse>


    //for getting categories and suppliers from order detail Api
    @GET("order")
    fun getRefineByList(@Query("order_id") order_id: Int): Call<PojoRefineByResponse>


    //for getting category and product list
    @GET("category/products")
    fun getCategoryProducts(): Call<PojoCategoryProductsResponse>

    //for getting notifications
    @GET("notifications")
    fun getNotifications(): Call<List<PojoNotificationResponseItem>>

    //for making notifications seen
    @PUT("notifications")
    fun putNotifications(): Call<PojoMessageResponse>

    @GET("card")
    fun getCard(): Call<PojoGetCardResponse>

    //for adding n editing order
    @POST("produts")
    fun updateOrder(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>


    //for editing fields in template using orderId
    @GET("order/fields")
    fun getEditOrderFields(@Query("order_id") order_id: Int): Call<List<Field>>

    //for adding field in edit template
    @POST("order/field")
    fun addFieldEditTemplate(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>

    //for editing edit template fields
    @PUT("order/field")
    fun editFieldsEditTemplate(
        @Body hashMap: HashMap<String, Any>
    ): Call<PojoMessageResponse>

    //deleting fields from EditOrderTemplates
    @HTTP(method = "DELETE", path = "order/field", hasBody = true)
    fun deleteFieldsEditTemplate(@Body hashMap: HashMap<String, Any>): Call<PojoMessageResponse>

    //get Supplier by order id
    @GET("order/supplier")
    fun getSupplierByOrderId(@Query("order_id") order_id: Int): Call<List<Supplier>>

    @GET("supplier/products")
    fun getProductsBySupplier(
        @Query("order_id") order_id: Int,
        @Query("supplier_id") supplier_id: Int
    ): Call<List<ProductsBySupplierId>>

    //getSupplierById
    @GET("supplier")
    fun getSupplierById(@Query("supplier_id") supplier_id: Int): Call<Supplier>

    //updateSupplier
    @PUT("supplier")
    fun updateSupplier(@Body hashMap: HashMap<String, Any>): Call<PojoMessageResponse>

    //getUnits
    @GET("units")
    fun getUnits(): Call<List<PojoUnitsResponeItem>>

    //addUnit
    @POST("unit")
    fun addUnit(@Body hashMap: HashMap<String, String>): Call<PojoMessageResponse>

    //editUnit
    @PUT("unit")
    fun editUnit(@Body hashMap: HashMap<String, Any>): Call<PojoMessageResponse>

    //deleteUnit
    @DELETE("unit")
    fun deleteUnit(@Query("unit_id") unit_id: Int): Call<PojoMessageResponse>

    //delete subscription
    @HTTP(method = "DELETE", path = "subscription", hasBody = false)
    fun deleteSubscription(): Call<PojoMessageResponse>

    //searchSuppliers
    //for getting Suppliers List
    @GET("suppliers")
    fun searchSupplier(@Query("keyword") keyword: String): Call<List<Supplier>>
    //clear qty stock
    @PUT("category/products/stock-quantity")
    fun clearQtyStock(@Body hashMap: HashMap<String, Any>): Call<PojoMessageResponse>
    @PUT("order/date")
    fun editOrderDate(@Body hashMap: HashMap<String, Any>): Call<PojoMessageResponse>


    @HTTP(method = "DELETE", path = "template", hasBody = true)
    fun deleteTemplate(@Body hashMap: HashMap<String, Any>): Call<PojoMessageResponse>
}