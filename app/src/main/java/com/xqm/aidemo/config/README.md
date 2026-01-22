# CloudBase 配置说明

## 配置步骤

1. 打开 `CloudBaseConfig.kt` 文件

2. 修改以下配置项：

   - **ENV_ID**: 你的 CloudBase 环境ID
     - 在 CloudBase 控制台 -> 环境设置中获取
     - 例如: `your-env-123456`

   - **REGION**: 你的环境区域
     - 例如: `ap-shanghai`（上海）、`ap-beijing`（北京）等

   - **ACCESS_KEY**: 访问密钥（可选）
     - 如果使用自定义密钥认证，请填写
     - 如果使用默认认证，可以保持为 `"your-access-key"`

   - **COLLECTION_NAME**: 数据库集合名称
     - 在 CloudBase 数据库中创建的集合名称
     - 例如: `"info_list"`

## 数据库集合结构

确保你的 CloudBase 数据库集合包含以下字段：

```json
{
  "title": "信息标题",
  "content": "信息内容",
  "date": "2024-01-16",
  "region": "北京",
  "type": "寻人"  // 或 "协查"
}
```

## 使用示例

配置完成后，信息发布页面会自动从 CloudBase 数据库加载数据。
