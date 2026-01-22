package com.xqm.aidemo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 静态数据：各地联系方式
data class ContactInfo(
    val region: String,
    val organization: String,
    val phone: String,
    val address: String
)

val contactList = listOf(
    ContactInfo("北京", "北京市公安局打拐办", "010-110", "北京市东城区"),
    ContactInfo("上海", "上海市公安局打拐办", "021-110", "上海市黄浦区"),
    ContactInfo("广东", "广东省公安厅打拐办", "020-110", "广州市越秀区"),
    ContactInfo("江苏", "江苏省公安厅打拐办", "025-110", "南京市鼓楼区"),
    ContactInfo("浙江", "浙江省公安厅打拐办", "0571-110", "杭州市上城区"),
    ContactInfo("山东", "山东省公安厅打拐办", "0531-110", "济南市历下区"),
    ContactInfo("河南", "河南省公安厅打拐办", "0371-110", "郑州市金水区"),
    ContactInfo("四川", "四川省公安厅打拐办", "028-110", "成都市锦江区"),
    ContactInfo("湖北", "湖北省公安厅打拐办", "027-110", "武汉市武昌区"),
    ContactInfo("湖南", "湖南省公安厅打拐办", "0731-110", "长沙市芙蓉区"),
    ContactInfo("安徽", "安徽省公安厅打拐办", "0551-110", "合肥市庐阳区"),
    ContactInfo("福建", "福建省公安厅打拐办", "0591-110", "福州市鼓楼区"),
    ContactInfo("河北", "河北省公安厅打拐办", "0311-110", "石家庄市长安区"),
    ContactInfo("山西", "山西省公安厅打拐办", "0351-110", "太原市迎泽区"),
    ContactInfo("辽宁", "辽宁省公安厅打拐办", "024-110", "沈阳市和平区"),
    ContactInfo("吉林", "吉林省公安厅打拐办", "0431-110", "长春市南关区"),
    ContactInfo("黑龙江", "黑龙江省公安厅打拐办", "0451-110", "哈尔滨市道里区"),
    ContactInfo("陕西", "陕西省公安厅打拐办", "029-110", "西安市碑林区"),
    ContactInfo("云南", "云南省公安厅打拐办", "0871-110", "昆明市五华区"),
    ContactInfo("贵州", "贵州省公安厅打拐办", "0851-110", "贵阳市云岩区")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("各地联系方式") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // 说明
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "全国打拐联系方式",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "以下为全国各地打击拐卖儿童相关组织的联系方式，如需帮助请及时联系。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // 联系方式列表
            contactList.forEach { contact ->
                ContactCard(contact = contact)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ContactCard(contact: ContactInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = contact.region,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = contact.organization,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(
                    text = "电话：",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = contact.phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(
                    text = "地址：",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = contact.address,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
