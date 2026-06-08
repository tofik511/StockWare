package com.stockware

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.stockware.webservices.FieldOrderDetail
import org.json.JSONObject
import org.junit.Test

import org.junit.Assert.*
import java.util.ArrayList

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun printHashmap(){
        val products = mutableListOf<HashMap<String, String>>()
        for(i in 1..5){
            val hashMap = HashMap<String, String>()
            hashMap.put("productId", "1")
            hashMap.put("productName", "abc")
            products.add(hashMap)
        }
        System.out.println(Gson().toJson(products))
    }

    @Test
    fun printOrderDetails(){
        val productsFieldHeader = ArrayList<FieldOrderDetail>()
        val jsonStr = "{ \"fields\": [ { \"field_name\": \"category\", \"field_type\": 2, \"field_order\": 1 }, { \"field_name\": \"product\", \"field_type\": 2, \"field_order\": 2 } ]," +
                "  \"products\": [" +
                "    {" +
                "      \"order_product_id\": 117," +
                "      \"category_id\": 170," +
                "      \"category\": \"vegetables\"," +
                "      \"product_id\": 608," +
                "      \"product\": \"Onion.\"," +
                "      \"units\": \"Bag\"," +
                "      \"qty_order\": \"100\"," +
                "      \"qty_purchased\": \"-1\"," +
                "      \"qty_recieved\": \"-1\"," +
                "      \"supplier\": null," +
                "      \"supplier_id\": \"\"," +
                "      \"cost_price\": \"-1\"," +
                "      \"notes\": \"\"," +
                "      \"docket\": \"0\"," +
                "      \"unit_qty\": \"-1\"" +
                "    }," +
                "    {" +
                "      \"order_product_id\": 118," +
                "      \"category_id\": 170," +
                "      \"category\": \"vegetables\"," +
                "      \"product_id\": 609," +
                "      \"product\": \"Tomato\"," +
                "      \"units\": \"Tray\"," +
                "      \"qty_order\": \"90\"," +
                "      \"qty_purchased\": \"80\"," +
                "      \"qty_recieved\": \"70\"," +
                "      \"supplier\": null," +
                "      \"supplier_id\": \"\"," +
                "      \"cost_price\": \"\"," +
                "      \"notes\": \"\"," +
                "      \"docket\": \"0\"," +
                "      \"unit_qty\": \"\"" +
                "    }," +
                "    {" +
                "      \"order_product_id\": 119," +
                "      \"category_id\": 172," +
                "      \"category\": \"remote\"," +
                "      \"product_id\": 428," +
                "      \"product\": \"Remote\"," +
                "      \"units\": \"Box\"," +
                "      \"qty_order\": \"100\"," +
                "      \"qty_purchased\": \"\"," +
                "      \"qty_recieved\": \"\"," +
                "      \"supplier\": null," +
                "      \"supplier_id\": \"\"," +
                "      \"cost_price\": \"\"," +
                "      \"notes\": \"\"," +
                "      \"docket\": \"0\"," +
                "      \"unit_qty\": \"\"" +
                "    }" +
                "  ]" +
                "}"
        val jsonObject = JSONObject(jsonStr)
        val type = object : TypeToken<List<FieldOrderDetail>>() {}.type

        productsFieldHeader.addAll(
            jsonObject.getJSONArray("fields") as List<FieldOrderDetail>
        )
        System.out.println(productsFieldHeader)
    }
}