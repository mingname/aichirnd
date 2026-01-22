package com.xqm.aidemo.network

import android.util.Log
import com.xqm.aidemo.config.CloudBaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

/**
 * CloudBase HTTP API 工具类
 */
object CloudBaseUtil {
    private const val TAG = "CloudBaseUtil"
    
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    /**
     * 查询数据库表（MySQL RESTful API）
     * @param tableName 表名
     * @param select 选择字段（可选，如 "title,content,date"）
     * @param filters 过滤条件（可选，如 mapOf("type" to "eq.寻人")）
     * @param limit 返回数量限制（可选）
     * @param offset 跳过数量（可选）
     * @param order 排序（可选，如 "date.desc"）
     * @return 查询结果 JSON 字符串
     */
    suspend fun queryTable(
        tableName: String,
        select: String? = null,
        filters: Map<String, String>? = null,
        limit: Int? = null,
        offset: Int? = null,
        order: String? = null
    ): String? = withContext(Dispatchers.IO) {
        try {
            // 构建 URL 参数
            val urlBuilder = StringBuilder(CloudBaseConfig.getTableUrl(tableName))
            val params = mutableListOf<String>()
            
            if (select != null) {
                params.add("select=${java.net.URLEncoder.encode(select, "UTF-8")}")
            }
            
            filters?.forEach { (key, value) ->
                params.add("${java.net.URLEncoder.encode(key, "UTF-8")}=${java.net.URLEncoder.encode(value, "UTF-8")}")
            }
            
            if (limit != null) {
                params.add("limit=$limit")
            }
            
            if (offset != null) {
                params.add("offset=$offset")
            }
            
            if (order != null) {
                params.add("order=${java.net.URLEncoder.encode(order, "UTF-8")}")
            }
            
            if (params.isNotEmpty()) {
                urlBuilder.append("?").append(params.joinToString("&"))
            }
            
            val url = urlBuilder.toString()
            
            // 日志：请求信息
            Log.d(TAG, "========== 查询数据库请求 ==========")
            Log.d(TAG, "URL: $url")
            Log.d(TAG, "Method: GET")

            // 构建请求
            val requestBuilder = Request.Builder()
                .url(url)
                .get()
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "count=exact")  // 获取总数
            
            // 添加 Authorization Bearer Token
            if (CloudBaseConfig.ACCESS_TOKEN.isNotEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer ${CloudBaseConfig.ACCESS_TOKEN}")
                Log.d(TAG, "Authorization: Bearer ${CloudBaseConfig.ACCESS_TOKEN.take(20)}...")
            }

            val request = requestBuilder.build()

            // 执行请求
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            // 日志：响应信息
            Log.d(TAG, "========== 查询数据库响应 ==========")
            Log.d(TAG, "Status Code: ${response.code}")
            Log.d(TAG, "Response Body: $responseBody")
            Log.d(TAG, "=====================================")
            
            if (response.isSuccessful) {
                responseBody
            } else {
                throw IOException("请求失败: ${response.code} - $responseBody")
            }
        } catch (e: IOException) {
            e.printStackTrace()
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 查询数据库集合（兼容旧方法，内部调用 queryTable）
     */
    suspend fun queryDatabase(
        collectionName: String,
        query: JSONObject? = null,
        limit: Int? = null,
        skip: Int? = null
    ): String? {
        // 将 JSONObject 查询条件转换为 Map
        val filters = mutableMapOf<String, String>()
        query?.let {
            it.keys().forEach { key ->
                val value = it.optString(key)
                if (value.isNotEmpty()) {
                    filters[key] = "eq.$value"  // 默认使用等值查询
                }
            }
        }
        
        return queryTable(
            tableName = collectionName,
            filters = if (filters.isNotEmpty()) filters else null,
            limit = limit,
            offset = skip
        )
    }

    /**
     * 添加数据到数据库表（MySQL RESTful API）
     * @param tableName 表名
     * @param data 要添加的数据（JSONObject）
     * @return 操作结果 JSON 字符串
     */
    suspend fun addDocument(
        tableName: String,
        data: JSONObject
    ): String? = withContext(Dispatchers.IO) {
        try {
            val requestBodyString = data.toString()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = requestBodyString.toRequestBody(mediaType)

            val url = CloudBaseConfig.getTableUrl(tableName)
            
            // 日志：请求信息
            Log.d(TAG, "========== 添加文档请求 ==========")
            Log.d(TAG, "URL: $url")
            Log.d(TAG, "Method: POST")
            Log.d(TAG, "Request Body: $requestBodyString")

            val requestBuilder = Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")  // 返回插入的数据
            
            // 添加 Authorization Bearer Token
            if (CloudBaseConfig.ACCESS_TOKEN.isNotEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer ${CloudBaseConfig.ACCESS_TOKEN}")
                Log.d(TAG, "Authorization: Bearer ${CloudBaseConfig.ACCESS_TOKEN.take(20)}...")
            }

            val request = requestBuilder.build()
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            // 日志：响应信息
            Log.d(TAG, "========== 添加文档响应 ==========")
            Log.d(TAG, "Status Code: ${response.code}")
            Log.d(TAG, "Response Body: $responseBody")
            Log.d(TAG, "====================================")
            
            if (response.isSuccessful) {
                responseBody
            } else {
                throw IOException("添加失败: ${response.code} - $responseBody")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 更新数据库文档（MySQL RESTful API）
     * @param tableName 表名
     * @param filters 查询条件（如 mapOf("id" to "eq.1")）
     * @param data 更新数据
     * @return 操作结果 JSON 字符串
     */
    suspend fun updateDocument(
        tableName: String,
        filters: Map<String, String>,
        data: JSONObject
    ): String? = withContext(Dispatchers.IO) {
        try {
            // 构建 URL 参数（过滤条件）
            val urlBuilder = StringBuilder(CloudBaseConfig.getTableUrl(tableName))
            val params = mutableListOf<String>()
            
            filters.forEach { (key, value) ->
                params.add("${java.net.URLEncoder.encode(key, "UTF-8")}=${java.net.URLEncoder.encode(value, "UTF-8")}")
            }
            
            if (params.isNotEmpty()) {
                urlBuilder.append("?").append(params.joinToString("&"))
            }
            
            val url = urlBuilder.toString()
            val requestBodyString = data.toString()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = requestBodyString.toRequestBody(mediaType)
            
            // 日志：请求信息
            Log.d(TAG, "========== 更新文档请求 ==========")
            Log.d(TAG, "URL: $url")
            Log.d(TAG, "Method: PATCH")
            Log.d(TAG, "Request Body: $requestBodyString")

            val requestBuilder = Request.Builder()
                .url(url)
                .patch(body)
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
            
            // 添加 Authorization Bearer Token
            if (CloudBaseConfig.ACCESS_TOKEN.isNotEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer ${CloudBaseConfig.ACCESS_TOKEN}")
                Log.d(TAG, "Authorization: Bearer ${CloudBaseConfig.ACCESS_TOKEN.take(20)}...")
            }

            val request = requestBuilder.build()
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            // 日志：响应信息
            Log.d(TAG, "========== 更新文档响应 ==========")
            Log.d(TAG, "Status Code: ${response.code}")
            Log.d(TAG, "Response Body: $responseBody")
            Log.d(TAG, "====================================")
            
            if (response.isSuccessful) {
                responseBody
            } else {
                throw IOException("更新失败: ${response.code} - $responseBody")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 删除数据库文档（MySQL RESTful API）
     * @param tableName 表名
     * @param filters 查询条件（如 mapOf("id" to "eq.1")）
     * @return 操作结果 JSON 字符串
     */
    suspend fun deleteDocument(
        tableName: String,
        filters: Map<String, String>
    ): String? = withContext(Dispatchers.IO) {
        try {
            // 构建 URL 参数（过滤条件）
            val urlBuilder = StringBuilder(CloudBaseConfig.getTableUrl(tableName))
            val params = mutableListOf<String>()
            
            filters.forEach { (key, value) ->
                params.add("${java.net.URLEncoder.encode(key, "UTF-8")}=${java.net.URLEncoder.encode(value, "UTF-8")}")
            }
            
            if (params.isNotEmpty()) {
                urlBuilder.append("?").append(params.joinToString("&"))
            }
            
            val url = urlBuilder.toString()
            
            // 日志：请求信息
            Log.d(TAG, "========== 删除文档请求 ==========")
            Log.d(TAG, "URL: $url")
            Log.d(TAG, "Method: DELETE")

            val requestBuilder = Request.Builder()
                .url(url)
                .delete()
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
            
            // 添加 Authorization Bearer Token
            if (CloudBaseConfig.ACCESS_TOKEN.isNotEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer ${CloudBaseConfig.ACCESS_TOKEN}")
                Log.d(TAG, "Authorization: Bearer ${CloudBaseConfig.ACCESS_TOKEN.take(20)}...")
            }

            val request = requestBuilder.build()
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            // 日志：响应信息
            Log.d(TAG, "========== 删除文档响应 ==========")
            Log.d(TAG, "Status Code: ${response.code}")
            Log.d(TAG, "Response Body: $responseBody")
            Log.d(TAG, "====================================")
            
            if (response.isSuccessful) {
                responseBody
            } else {
                throw IOException("删除失败: ${response.code} - $responseBody")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
