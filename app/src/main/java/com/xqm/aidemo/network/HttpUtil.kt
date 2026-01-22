package com.xqm.aidemo.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * OkHttp 请求工具类
 */
object HttpUtil {
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    /**
     * GET 请求
     */
    suspend fun get(url: String): String? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            val response = client.newCall(request).execute()
            response.body?.string()
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    /**
     * POST 请求
     */
    suspend fun post(url: String, json: String): String? = withContext(Dispatchers.IO) {
        try {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = json.toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            response.body?.string()
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 模拟请求（用于测试，返回假数据）
     */
    suspend fun mockRequest(url: String, delayMillis: Long = 1000): String? = withContext(Dispatchers.IO) {
        try {
            // 模拟网络延迟
            delay(delayMillis)
            
            // 返回模拟的 JSON 数据
            """
            {
                "code": 200,
                "message": "success",
                "data": {
                    "list": [
                        {
                            "title": "寻找失踪儿童 - 小明",
                            "content": "姓名：小明，男，8岁，于2024年1月15日在XX市XX区走失。身高约120cm，走失时身穿蓝色外套。如有线索请联系当地警方。",
                            "date": "2024-01-16",
                            "region": "北京",
                            "type": "寻人"
                        },
                        {
                            "title": "协查通知 - 拐卖案件",
                            "content": "近期在XX省XX市发生一起拐卖儿童案件，嫌疑人特征：中年男性，约40岁，身高约175cm。请各地协助排查。",
                            "date": "2024-01-10",
                            "region": "全国",
                            "type": "协查"
                        },
                        {
                            "title": "寻找失踪儿童 - 小红",
                            "content": "姓名：小红，女，6岁，于2024年1月8日在XX市XX区走失。身高约110cm，走失时身穿粉色连衣裙。如有线索请立即报警。",
                            "date": "2024-01-09",
                            "region": "上海",
                            "type": "寻人"
                        },
                        {
                            "title": "成功案例 - 被拐儿童获救",
                            "content": "经过多地协作，成功解救一名被拐儿童，已安全返回家庭。感谢各地警方的通力合作。",
                            "date": "2024-01-05",
                            "region": "广东",
                            "type": "协查"
                        },
                        {
                            "title": "协查通知 - 可疑人员",
                            "content": "发现可疑人员携带儿童，特征：黑色轿车，车牌号XX。请各地注意排查，如有发现立即上报。",
                            "date": "2024-01-03",
                            "region": "全国",
                            "type": "协查"
                        }
                    ]
                }
            }
            """.trimIndent()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
