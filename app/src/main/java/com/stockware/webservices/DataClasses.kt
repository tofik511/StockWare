package com.stockware.webservices

/*
* this class is for model classes
 */
data class PojoSignup(
    val token: String
)

//@Keep
data class PojoLogin(
    val is_email_verified: Int,
    val message: String,
    val owner_id: Int,
    val plan_id: Any,
    val plan_status: Int,
    val token: String,
    val plan_end_date: String,
    var is_unsubscribed: Int
)

data class ErrorResponse(
    val error: String,
    val error_description: String
)

data class ErrorResponseCase2(
    val error: String,
    val message: String
)

data class PojoMessageResponse(
    val message: String
)

data class PojoProfile(
    val business_id: Int,
    val company_name: String,
    val current_period_end: String,
    val current_period_start: String,
    val deactivated_at: Any,
    val email: String,
    var has_sub_users: Int,
    val id: Int,
    var image: String,
    val is_email_verified: Int,
    var last_template_used: Int,
    var name: String,
    val owner_id: Int?,
    var plan_id: Any,
    val plan_status: Int,
    val status: Any,
    val stripe_customer_id: String,
    val subscription_type: Int,
    var supplier_count: Int,
    var unseen_messsage: Int,
    var is_unsubscribed: Int,
    var phone: String,
    var country_code: String,
   var is_card_added :Int,
    var trial_ends_on: String

)

data class PojoAddUser(
    val message: String,
    val user_id: Int
)

data class PojoUpload(
    val file: String,
    val message: String
)


data class PojoUserListItem(
    val email: String,
    val id: Int,
    val image: String,
    val name: String,
    val phone: String,
    val country_code: String
)

data class PojoAddSupplier(
    val message: String,
    val supplier_id: Int
)


data class PojoCreateCategory(
    val category_id: Int,
    val message: String
)

class PojoCategoryList : ArrayList<PojoCategoryListItem>()

data class PojoCategoryListItem(
    val created_at: String,
    val id: Int,
    val image: String,
    val name: String
)

data class PojoEditCategoryResponse(
    val category_id: Int,
    val message: String
)

data class Product(
    val id: Long?,
    var name: String,
    var qty_in_stock: Double?
)

data class ProductInventory(
    var id: Long?,
    var name: String,
    var qty_in_stock: Double?,
    var units: String,
    var color: String,
    var available: Int?
)

data class ProductWithRowNo(
    var id: Long?,
    var name: String,
    var qty_in_stock: Double?,
    var units: String,
    var color: String,
    var available: Int,
    var rowNumber: Int
)

data class ProductRowCount(
    var product: ProductInventory,
    var rowNumber: Int
)

data class PojoApplyCouponResponse(
    val message: String,
    val percent_off: Int
)

data class PojoGetTemplatesResponseItem(
    val fields: List<Field>,
    val template_id: Int
)

data class Field(
    val field_id: String,
    val field_name_to_display: String,
    val field_name: String,
    val field_order: Int,
    val field_type: Int,
    val id: Int,
    val is_locked: Int,
    var field_width: Int
)

data class PojoPostTemplateResponse(
    val message: String,
    val template_id: Int
)

data class FieldOrder(
    val field_id: Any,
    val field_order: Int
)

data class FieldCreate(
    val name: String,
    val field_order: Int,
    val field_type: Int,
    val is_locked: Int,
    var field_width:Int
)

data class PojoCreateOrderResponse(
    val message: String,
    val order_id: Int
)

data class PojoGetOrdersResponseItem(
    val comment_count: Int,
    val created_at: String,
    val ordered_at: String,
    val id: Int,
    val order_number: String,
    val status: Int,
    val supplier: Int
)

data class PojoGetCommentsResponseItem(
    val comment: String,
    val comment_id: Int,
    val created_at: String,
    val image: String,
    val name: String
)

data class PojoPostCommentResponse(
    val comment_id: Int,
    val message: String
)

data class PojoSelectProductsResponse(
    val products: List<SelectProducts>
)

data class SelectProducts(
    val product_id: Int,
    val product: String
)

data class PojoCategoryProductsResponse(
    val categories: List<Category>
)

data class Category(
    val id: Int,
    val image: Any,
    val name: String,
    val products: List<Product>
)

data class PojoRefineByResponse(
    val products: List<RefineData>
)

data class RefineData(
    val category: String?,
    val category_id: Int?,
    val supplier: String?,
    val supplier_id: Int?,
    var isChecked: Boolean = false
)

data class PojoNotificationResponseItem(
    val created_at: String,
    val image: Any,
    val is_seen: Int,
    val name: String?,
    val message: String,
    val notification_type: Int,
    val order_id: Int,
    val title: String
)

data class PojoGetCardResponse(
    val card_last_four: String
)

data class RowSelection(
    var rowId: Int, var categoryId: Int, var productId: Int, var supplier_id: Int
)

data class PojoSendSupplierResponse(
    val message: String
)

data class NewProductsResponse(
    val category_id: String,
    val category_name: String,
    val products: List<ProductInventory>
)

data class Supplier(
    val business_id: Int,
    val company_name: String,
    val email: String,
    val id: Int,
    val name: String,
    val phone: String,
    val country_code: String
)

//data class ProductsBySupplierIdItem(
//    val id: Int,
//    val name: String,
//    val order_id: Int,
//    val qty_purchased: String,
//    val qty_received: String,
//    val supplier_id: String
//)


data class ProductsBySupplierId(
    val id: Int,
    val name: String,
    val order_id: Int,
    val order_product_id: Int,
    val qty_purchase: Any,
    val qty_received: String,
    val supplier_id: String,
    val units: String,
    val is_email_sent:Int?,
    var isSelected: Boolean =false

)

data class PojoUnitsResponeItem(
    val business_id: Int,
    val created_at: String,
    val id: Int,
    val unit: String
)


open class Cell(
    //  val data: HashMap<String, String>,val id:Int
    var data: Any?
)

open class fields(
    val fields: Field
)

class ColumnHeader(fields: Field) : fields(fields)

open class products(
    val products: ProductInventory
)

class RowHeader(products: ProductInventory) : products(products)
