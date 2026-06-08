package com.stockware.utils

class Constants {
    companion object {


        const val PRIVACY_POLICY_URL = "https://stockware.com.au/app/privacy-policy"
        const val TERMS_OF_SERVICE_URL = "https://stockware.com.au/app/terms-and-conditions"

        //        const val TERMS_OF_SERVICE_URL = "https://stockware.com.au:8082/app/terms-and-conditions"
        const val HELP_FAQ_URL = "https://stockware.com.au/app/helpFaq"

        // staging base url
        const val BASE_API_URL = "https://stockware.com.au:3000/api/"
        const val SOCKET_URL = "https://stockware.com.au:3001/"
        //live
//        const val BASE_API_URL = "https://stockware.com.au:3000/api/"
//        const val SOCKET_URL = "https://stockware.com.au:3000/"


        const val JPEG_FILE_PREFIX: String = "IMG_"
        const val JPEG_FILE_SUFFIX: String = ".jpg"
        const val REQUEST_CODE_CAMERA = 1
        const val REQUEST_CODE_GALLERY = 2
        const val PERMISSION_CODE = 1000

        //BUNDLE_EXTRAS
        const val FRAG_NAME = "fragName"
        const val ORDER_ID = "orderId"
        const val ORDER_STATUS = "status"
        const val ORDER_DATE = "orderDate"
        const val COMMENT_COUNT = "commentCount"
        const val ORDER_NUMBER = "orderNumber"
        const val PRODUCTS_ID = "productId"
        const val PLAN_STATUS = "planStatus"
        const val CATEGORY_ID = "categoryId"
        const val CHANGE_ORDER_TEMPLATE = "changeOrderTemplate"
        const val CHANGE_ORDER_TEMPLATE_CUSTOM = "changeOrderTemplateCustom"
        const val SUPPLIER_ID = "supplierId"
        const val INTENT_FILTER_TEMPLATE_ID = "templateId"
        const val TEMPLATE_ID = "templateId"
        const val SUPPLIER_COMPANY = "supplierCompany"
        const val UNIT_NAME = "unitName"
        const val UNIT_ID = "unitId"

        const val PUSH_NOTIFICATION = "notification"
        const val ON_RECEIVED = "onReceived"
        const val PUSH_NOTIFICATION_SPLASH = "pushSplash"
        const val EXTRA_PUSH_TYPE = "pushType"

        const val TYPE = "type"
        const val DUPLICATE_TYPE = "duplicateType"
        const val FIELDS = "fields"
        const val PRODUCTS = "products"
        const val STRING = "string"
        const val PRIVACY_POLICY = "Privacy Policy"
        const val ARRAY_SIZE = "arraySize"
        const val ORDER_CREATE_DATE = "orderCreateDate"

        const val UPDATE_FIELDS = "updateFields"
        const val WITH_ID = 1
        const val WITHOUT_ID = 2
        const val ORDER_CHANGED = 3
        const val EDIT_TEMPLATE_ADD_FIELD = 4

        const val ERROR_CODE400 = "400"
        const val ERROR_CODE401 = "401"
        const val ERROR_CODE403 = "403"
        const val ERROR_CODE404 = "404"
        const val ERROR_CODE500 = "500"

        const val AVAILABLE_TRUE = 1
        const val AVAILABLE_FALSE = 0
        const val NOT_SELECTED = 2
        const val REQUIRED_TRUE = 1
        const val REQUIRED_FALSE = 0


        //INTENT FILTERS
        const val INTENT_FILTER_SELECTED_SUPPLIER = "supplier"
        const val INTENT_FILTER_UPDATE_LIST = "addCategory"
        const val INTENT_FILTER_PROMO_APPLIED = "promoApplied"
        const val INTENT_FILTER_UPDATE_FIELDS = "updateFields"
        const val INTENT_FILTER_SELECTED_PRODUCTS = "selectedProducts"
        const val INTENT_FILTER_MY_ORDERS = "filterOrders"
        const val INTENT_FILTER_APPLY_FILTERS = "applyFilters"
        const val INTENT_FILTER_UPDATE_USER_LIST = "userList"
        const val INTENT_FILTER_UPDATE_SUPPLIER_LIST = "supplierLsit"
        const val INTENT_FILTER_ORDER_DETAIL_COMMENT_COUNT = "orderDetailCommentCount"
        const val INTENT_FILTER_NOTIFICATION = "notification"
        const val INTENT_FILTER_SELECTED_CATEGORY = "selectedCategory"
        const val INTENT_FILTER_SELECTED_SUPPLIER_ID = "selectedSupplierId"
        const val INTENT_FILTER_ADD_UNIT = "addUnit"
        const val INTENT_FILTER_ADD_CARD = "addCard"


        // device type for android
        const val DEVICE_TYPE_ANDROID = 1

        // for email verification
        const val IS_EMAIL_VERIFIED = 1


        // for resend email
        const val RESEND_EMAIL_VERIFICATION = 1
        const val RESEND_EMAIL_FORGET_PASSWORD = 2

        //for getting image

        const val BASE_URL_IMAGE = BASE_API_URL + "aws/file?filename="
        const val IMAGE_SIZE = "&folder=Original"


        //for field type
        const val TEXT = 1
        const val NUMBER = 2
        const val BOOLEAN = 3
        const val PRICE=4

        //for  fields locked or not
        const val IS_LOCKED = 1
        const val NOT_LOCKED = 0

        //for status of order
        const val IN_PROGRESS = 0
        const val RECEIVED = 1

        //for sorting
        const val SORT = "sort"
        const val CATEGORY_ASCENDING = 1
        const val CATEGORY_DESCENDING = 2
        const val PRODUCT_ASCENDING = 3
        const val PRODUCT_DESCENDING = 4
        const val RECEIVED_ASCENDING = 5
        const val RECEIVED_DESCENDING = 6
        const val PURCHASED_ASCENDING = 7
        const val PURCHASED_DESCENDING = 8
        const val REQUIRED_ASCENDING = 9
        const val REQUIRED_DESCENDING = 10

        //for refineBy
        const val SELECTED_SUPPLIER = "selectedSupplier"
        const val SELECTED_CATEGORY = "selectedCategory"

        //for subscription type
        const val ENTERPRISE_SUBSCRIPTION = "enterprise"
        const val BUSINESS_SUBSCRIPTION = "business"

        //for notification type
        const val NOTIFICATION_CREATE_ORDER = 1
        const val NOTIFICATION_ORDER_COMPLETE = 2
        const val NOTIFICATION_COMMENT = 3
        const val NOTIFICATION_PLAN_RENEW = 4
        const val NOTIFICATION_ADMIN = 5

        //for filtryBy
        const val FILTER_BY = "filterBy"

        //values for sending in filters
        const val PURCHASED = 2
        const val REQUIRED = 3
    }
}