package com.xqm.aidemo.config

/**
 * CloudBase 配置类
 * 请根据实际情况修改以下配置
 */
object CloudBaseConfig {
    // 环境ID，从 CloudBase 控制台获取
    const val ENV_ID = "hz-1g0gfmuhb2aeab8b"
    
    // 区域，如：ap-shanghai, ap-beijing 等
    const val REGION = "ap-shanghai"
    
    // 访问密钥（可选，如果使用自定义密钥认证）
    const val ACCESS_KEY = "your-access-key"
    
    // Access Token (JWT Token)
    const val ACCESS_TOKEN = "eyJhbGciOiJSUzI1NiIsImtpZCI6IjlkMWRjMzFlLWI0ZDAtNDQ4Yi1hNzZmLWIwY2M2M2Q4MTQ5OCJ9.eyJpc3MiOiJodHRwczovL2h6LTFnMGdmbXVoYjJhZWFiOGIuYXAtc2hhbmdoYWkudGNiLWFwaS50ZW5jZW50Y2xvdWRhcGkuY29tIiwic3ViIjoiYW5vbiIsImF1ZCI6Imh6LTFnMGdmbXVoYjJhZWFiOGIiLCJleHAiOjQwNzI3NDkxNTksImlhdCI6MTc2OTA2NTk1OSwibm9uY2UiOiJmUW1tY3JHR1RnNnhwR2REZG1WTnFnIiwiYXRfaGFzaCI6ImZRbW1jckdHVGc2eHBHZERkbVZOcWciLCJuYW1lIjoiQW5vbnltb3VzIiwic2NvcGUiOiJhbm9ueW1vdXMiLCJwcm9qZWN0X2lkIjoiaHotMWcwZ2ZtdWhiMmFlYWI4YiIsInVzZXJfdHlwZSI6IiIsImNsaWVudF90eXBlIjoiY2xpZW50X3VzZXIiLCJpc19zeXN0ZW1fYWRtaW4iOmZhbHNlfQ.jLGmMqo1V4Hsz5qSd30eWZ6WgR2g_HSKHeNs23eAvUwh7hsX5whvxK-uCb7CFrK7VNfhYChUBS3w9671_zXSSl61K_Grklv0ZV_rezaNfh_JnSuSCcOZIdNVmZkOMZLJFcIn9ioYkbk0KWCPXB8JI6cB6X5on2C3gqcXBMZcdXA7hfgZbQC2pqbVIH5wBo3rFx7uuxFXdKQ2ADfE-BUJspHpnrG16eEPFXCkcimL0XNK3_4MLLbY4tXKmav3kY7nyaCGRVu_ZqYTZolTiCDATuy8k-8P6RNUJqNEr7paBtakr05pZ9LGp9wxWnFNjKpXe14xh1_NvaNgdfe2CJVdDA"
    
    // 数据库表名（MySQL RESTful API 使用表名）
    const val TABLE_NAME = "info_list"
    
    // 构建基础URL - MySQL RESTful API
    fun getBaseUrl(): String {
        return "https://${ENV_ID}.api.tcloudbasegateway.com"
    }
    
    // 构建 MySQL RESTful API 路径
    // 格式: /v1/rdb/rest/{table}
    fun getTableUrl(tableName: String): String {
        return "${getBaseUrl()}/v1/rdb/rest/$tableName"
    }
}
