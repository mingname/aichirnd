package com.xqm.aidemo.network

import android.util.Log
import com.xqm.aidemo.config.CloudBaseConfig
import com.xqm.aidemo.ui.InfoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * API 服务类
 */
object ApiService {
    private const val TAG = "ApiService"
    
    /**
     * 从 CloudBase 数据库获取信息列表
     */
    suspend fun getInfoList(): Result<List<InfoItem>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "开始获取信息列表...")
            // 查询条件（可选，可以根据需要添加筛选条件）
            val query = JSONObject().apply {
                // 示例：可以添加查询条件
                // put("type", "寻人")  // 只查询寻人类型
                // put("region", "北京")  // 只查询北京地区
            }

            // 调用 CloudBase MySQL RESTful API 查询
            val response = CloudBaseUtil.queryTable(
                tableName = CloudBaseConfig.TABLE_NAME,
                limit = 100,  // 限制返回100条
                order = "date.desc"  // 按日期降序排列
            )

            if (response != null) {
                Log.d(TAG, "收到响应，开始解析数据...")
                
                // MySQL RESTful API 直接返回数组或对象数组
                val infoList = mutableListOf<InfoItem>()
                
                try {
                    // 尝试解析为 JSON 数组
                    val jsonArray = org.json.JSONArray(response)
                    Log.d(TAG, "找到 ${jsonArray.length()} 条数据")
                    
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        infoList.add(
                            InfoItem(
                                title = item.optString("title", ""),
                                content = item.optString("content", ""),
                                date = item.optString("date", ""),
                                region = item.optString("region", ""),
                                type = item.optString("type", "")
                            )
                        )
                    }
                    Log.d(TAG, "成功解析 ${infoList.size} 条信息")
                    Result.success(infoList)
                } catch (e: org.json.JSONException) {
                    // 如果不是数组，尝试解析为单个对象
                    try {
                        val item = org.json.JSONObject(response)
                        infoList.add(
                            InfoItem(
                                title = item.optString("title", ""),
                                content = item.optString("content", ""),
                                date = item.optString("date", ""),
                                region = item.optString("region", ""),
                                type = item.optString("type", "")
                            )
                        )
                        Log.d(TAG, "成功解析 1 条信息（单个对象）")
                        Result.success(infoList)
                    } catch (e2: Exception) {
                        Log.e(TAG, "解析响应失败", e2)
                        Result.failure(Exception("解析响应失败: ${e2.message}"))
                    }
                }
            } else {
                Log.e(TAG, "请求失败: 响应为空，请检查 CloudBase 配置")
                Result.failure(Exception("请求失败: 响应为空，请检查 CloudBase 配置"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "获取信息列表异常", e)
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * 添加信息到 CloudBase 数据库
     */
    suspend fun addInfo(info: InfoItem): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "开始添加信息: ${info.title}")
            val data = JSONObject().apply {
                put("title", info.title)
                put("content", info.content)
                put("date", info.date)
                put("region", info.region)
                put("type", info.type)
            }

            val response = CloudBaseUtil.addDocument(
                tableName = CloudBaseConfig.TABLE_NAME,
                data = data
            )

            if (response != null) {
                val jsonObject = JSONObject(response)
                val code = jsonObject.optInt("code", -1)
                Log.d(TAG, "添加信息响应 code: $code")
                if (code == 0) {
                    Log.d(TAG, "添加信息成功")
                    Result.success(true)
                } else {
                    val message = jsonObject.optString("message", "添加失败")
                    Log.e(TAG, "添加信息失败: $message")
                    Result.failure(Exception("添加失败: $message"))
                }
            } else {
                Log.e(TAG, "添加信息失败: 响应为空")
                Result.failure(Exception("添加失败: 响应为空"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "添加信息异常", e)
            Result.failure(e)
        }
    }
}
