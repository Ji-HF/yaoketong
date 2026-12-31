package com.example.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomerEntity
import com.example.data.local.DrugEntity
import com.example.data.local.PharmacyConstants
import com.example.data.local.PurchaseRecordEntity
import com.example.data.local.StorePromotionEntity
import com.example.domain.PharmacyAnalytics
import com.example.ui.components.formatCurrency
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomerFormSheet(
    existing: CustomerEntity?,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var gender by remember { mutableStateOf(existing?.gender ?: "女") }
    var ageText by remember { mutableStateOf((existing?.age ?: 48).toString()) }
    var chronicTags by remember { mutableStateOf(existing?.chronicTags ?: "") }
    var allergyNote by remember { mutableStateOf(existing?.allergyNote ?: "") }
    var insuranceType by remember { mutableStateOf(existing?.insuranceType ?: PharmacyConstants.insuranceTypes.first()) }
    var insuranceCity by remember { mutableStateOf(existing?.insuranceCity ?: "本地医保") }
    var insuranceCardLast4 by remember { mutableStateOf(existing?.insuranceCardLast4 ?: "") }
    var insuranceBalanceText by remember { mutableStateOf(if ((existing?.insuranceBalance ?: 0.0) > 0.0) existing?.insuranceBalance.toString() else "") }
    var chronicCertActive by remember { mutableStateOf(existing?.chronicCertActive ?: false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "新增客户与社保档案" else "编辑客户档案",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("客户姓名 *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("customer_name_input")
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("年龄") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("customer_age_input")
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("性别", style = MaterialTheme.typography.labelLarge)
                listOf("女", "男").forEach { g ->
                    FilterChip(
                        selected = gender == g,
                        onClick = { gender = g },
                        label = { Text(g) }
                    )
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("联系电话") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = chronicTags,
                onValueChange = { chronicTags = it },
                label = { Text("慢病标签（逗号分隔，如 高血压,糖尿病）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = allergyNote,
                onValueChange = { allergyNote = it },
                label = { Text("药物过敏史备注") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()
            Text(
                text = "社保 / 医保信息",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PharmacyConstants.insuranceTypes.forEach { type ->
                    FilterChip(
                        selected = insuranceType == type,
                        onClick = { insuranceType = type },
                        label = { Text(type) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = insuranceCity,
                    onValueChange = { insuranceCity = it },
                    label = { Text("参保地") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = insuranceCardLast4,
                    onValueChange = { insuranceCardLast4 = it.take(6) },
                    label = { Text("社保卡后4位") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = insuranceBalanceText,
                onValueChange = { insuranceBalanceText = it },
                label = { Text("医保个人账户参考余额 (¥)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("门诊慢特病认定", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "开启后在客户档案中标注慢特病统筹资格",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = chronicCertActive,
                    onCheckedChange = { chronicCertActive = it }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    enabled = name.trim().isNotEmpty(),
                    onClick = {
                        val age = ageText.toIntOrNull()?.coerceIn(1, 120) ?: 45
                        val balance = insuranceBalanceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        onSave(
                            CustomerEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                phone = phone.trim(),
                                gender = gender,
                                age = age,
                                chronicTags = chronicTags.trim(),
                                allergyNote = allergyNote.trim(),
                                insuranceType = insuranceType,
                                insuranceCardLast4 = insuranceCardLast4.trim(),
                                insuranceCity = insuranceCity.trim(),
                                insuranceBalance = balance,
                                chronicCertActive = chronicCertActive,
                                isStarred = existing?.isStarred ?: false,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_customer_button")
                ) {
                    Text("保存档案")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DrugFormSheet(
    onDismiss: () -> Unit,
    onSave: (DrugEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("20mg*28片/盒") }
    var manufacturer by remember { mutableStateOf("") }
    var approvalNumber by remember { mutableStateOf("") }
    var unitPriceText by remember { mutableStateOf("45.0") }
    var stockText by remember { mutableStateOf("60") }
    var dosageDaysText by remember { mutableStateOf("28") }
    var batchNumber by remember { mutableStateOf("") }
    var expiryDateText by remember { mutableStateOf("") }
    var isRx by remember { mutableStateOf(true) }
    var diseaseCategory by remember { mutableStateOf(PharmacyConstants.diseaseCategories.first()) }
    var insuranceGrade by remember { mutableStateOf(PharmacyConstants.insuranceGrades.first()) }
    val expDateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).apply { isLenient = false } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "新增药品目录",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("药品通用名 / 商品名 *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drug_name_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = spec,
                    onValueChange = { spec = it },
                    label = { Text("规格 *") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = unitPriceText,
                    onValueChange = { unitPriceText = it },
                    label = { Text("零售价 ¥ *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.8f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("处方药（Rx）", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "开启后采购开单将自动展开处方与审方登记",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isRx, onCheckedChange = { isRx = it })
            }

            Text("对应疾病种类", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PharmacyConstants.diseaseCategories.forEach { disease ->
                    FilterChip(
                        selected = diseaseCategory == disease,
                        onClick = { diseaseCategory = disease },
                        label = { Text(disease) }
                    )
                }
            }

            Text("医保目录等级", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PharmacyConstants.insuranceGrades.forEach { grade ->
                    FilterChip(
                        selected = insuranceGrade == grade,
                        onClick = { insuranceGrade = grade },
                        label = { Text(grade) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("当前库存(盒)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dosageDaysText,
                    onValueChange = { dosageDaysText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("用药周期(天)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = batchNumber,
                    onValueChange = { batchNumber = it.take(20) },
                    label = { Text("批号（选填）") },
                    singleLine = true,
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = expiryDateText,
                    onValueChange = { expiryDateText = it.take(10) },
                    label = { Text("有效期至 YYYY-MM-DD") },
                    placeholder = { Text("2027-06-30") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("drug_expiry_input")
                )
            }

            OutlinedTextField(
                value = manufacturer,
                onValueChange = { manufacturer = it },
                label = { Text("生产企业") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = approvalNumber,
                onValueChange = { approvalNumber = it },
                label = { Text("国药准字批准文号") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                Spacer(modifier = Modifier.width(8.dp))
                val parsedPrice = unitPriceText.toDoubleOrNull() ?: 0.0
                val parsedExpiryMillis = remember(expiryDateText) {
                    val trimmed = expiryDateText.trim()
                    if (trimmed.length != 10) null
                    else try {
                        expDateFmt.parse(trimmed)?.time?.let { PharmacyAnalytics.normalizeDayStart(it) }
                    } catch (_: Exception) {
                        null
                    }
                }
                Button(
                    enabled = name.trim().isNotEmpty() && spec.trim().isNotEmpty() && parsedPrice > 0.0,
                    onClick = {
                        onSave(
                            DrugEntity(
                                name = name.trim(),
                                specification = spec.trim(),
                                manufacturer = manufacturer.trim(),
                                approvalNumber = approvalNumber.trim(),
                                category = diseaseCategory,
                                diseaseCategory = diseaseCategory,
                                unitPrice = parsedPrice,
                                isPrescription = isRx,
                                medicalInsuranceCovered = insuranceGrade != "自费目录",
                                insuranceGrade = insuranceGrade,
                                standardDosageDays = dosageDaysText.toIntOrNull()?.coerceIn(1, 365) ?: 28,
                                stockQuantity = stockText.toIntOrNull()?.coerceIn(0, 9999) ?: 50,
                                batchNumber = batchNumber.trim(),
                                expiryDateMillis = parsedExpiryMillis
                            )
                        )
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_drug_button")
                ) {
                    Text("保存药品")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PurchaseFormSheet(
    customers: List<CustomerEntity>,
    drugs: List<DrugEntity>,
    preselectedCustomerId: Long? = null,
    preselectedDrugId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (PurchaseRecordEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCustomer by remember {
        mutableStateOf(
            customers.firstOrNull { it.id == preselectedCustomerId } ?: customers.firstOrNull()
        )
    }
    var selectedDrug by remember {
        mutableStateOf(
            drugs.firstOrNull { it.id == preselectedDrugId } ?: drugs.firstOrNull()
        )
    }
    var customerMenuExpanded by remember { mutableStateOf(false) }
    var drugMenuExpanded by remember { mutableStateOf(false) }

    var quantityText by remember { mutableStateOf("2") }
    var paymentMethod by remember { mutableStateOf(PharmacyConstants.paymentMethods.first()) }
    var insuranceRatio by remember { mutableStateOf(0.80) }

    // Prescription fields
    var isRxOrder by remember(selectedDrug?.id) { mutableStateOf(selectedDrug?.isPrescription ?: false) }
    var diseaseCategory by remember(selectedDrug?.id) {
        mutableStateOf(selectedDrug?.diseaseCategory?.ifBlank { "高血压" } ?: "高血压")
    }
    var rxNumber by remember { mutableStateOf("RX-2026-${(1000..9999).random()}") }
    var hospital by remember { mutableStateOf("市人民医院") }
    var doctor by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("口服，遵医嘱每日1次") }
    var pharmacistVerified by remember { mutableStateOf(true) }

    val qty = quantityText.toIntOrNull()?.coerceIn(1, 99) ?: 1
    val unitPrice = selectedDrug?.unitPrice ?: 0.0
    val totalAmount = unitPrice * qty
    val effectiveInsRatio = if (paymentMethod == "现金/移动支付" || selectedCustomer?.insuranceType == "自费") 0.0 else insuranceRatio
    val insurancePaid = ((totalAmount * effectiveInsRatio) * 100).toInt() / 100.0
    val selfPaid = ((totalAmount - insurancePaid) * 100).toInt() / 100.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "新增客户采购与处方开单",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            if (customers.isEmpty() || drugs.isEmpty()) {
                Text(
                    text = "请先添加至少一位客户和一款药品（或在首页一键加载演示数据），再进行采购开单。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("知道了")
                }
                return@ModalBottomSheet
            }

            // Customer selector
            ExposedDropdownMenuBox(
                expanded = customerMenuExpanded,
                onExpandedChange = { customerMenuExpanded = !customerMenuExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCustomer?.let { "${it.name}（${it.age}岁 · ${it.insuranceType}）" } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("采购客户 *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = customerMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = customerMenuExpanded,
                    onDismissRequest = { customerMenuExpanded = false }
                ) {
                    customers.forEach { c ->
                        DropdownMenuItem(
                            text = { Text("${c.name} · ${c.age}岁 · ${c.insuranceType}") },
                            onClick = {
                                selectedCustomer = c
                                if (c.insuranceType == "自费") {
                                    paymentMethod = "现金/移动支付"
                                }
                                customerMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Drug selector
            ExposedDropdownMenuBox(
                expanded = drugMenuExpanded,
                onExpandedChange = { drugMenuExpanded = !drugMenuExpanded }
            ) {
                OutlinedTextField(
                    value = selectedDrug?.let { "${it.name}（${formatCurrency(it.unitPrice)}）" } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("采购药品 *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = drugMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = drugMenuExpanded,
                    onDismissRequest = { drugMenuExpanded = false }
                ) {
                    drugs.forEach { d ->
                        DropdownMenuItem(
                            text = {
                                Text("${d.name} · ${if (d.isPrescription) "Rx" else "OTC"} · ${formatCurrency(d.unitPrice)}")
                            },
                            onClick = {
                                selectedDrug = d
                                isRxOrder = d.isPrescription
                                if (d.diseaseCategory.isNotBlank()) diseaseCategory = d.diseaseCategory
                                drugMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("数量 (盒)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("purchase_quantity_input")
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("应付总额", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = formatCurrency(totalAmount),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Payment & Medical Insurance split
            Text("社保结算方式", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PharmacyConstants.paymentMethods.forEach { pm ->
                    FilterChip(
                        selected = paymentMethod == pm,
                        onClick = {
                            paymentMethod = pm
                            insuranceRatio = when (pm) {
                                "医保刷卡", "医保个人账户" -> 1.0
                                "医保统筹+自费" -> 0.80
                                else -> 0.0
                            }
                        },
                        label = { Text(pm) }
                    )
                }
            }

            Text(
                text = "结算拆分：医保支付 ${formatCurrency(insurancePaid)}  |  自费 ${formatCurrency(selfPaid)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.secondary
            )

            // Prescription details
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "处方药信息登记（Rx）",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isRxOrder) RxBadgeText else MaterialTheme.colorScheme.onSurface
                )
                Switch(checked = isRxOrder, onCheckedChange = { isRxOrder = it })
            }

            if (isRxOrder) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RxBadgeBg.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("处方对应疾病种类", style = MaterialTheme.typography.labelMedium, color = RxBadgeText)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PharmacyConstants.diseaseCategories.forEach { dc ->
                                FilterChip(
                                    selected = diseaseCategory == dc,
                                    onClick = { diseaseCategory = dc },
                                    label = { Text(dc) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = rxNumber,
                            onValueChange = { rxNumber = it },
                            label = { Text("处方编号") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = hospital,
                                onValueChange = { hospital = it },
                                label = { Text("开方医院") },
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = doctor,
                                onValueChange = { doctor = it },
                                label = { Text("开方医师") },
                                singleLine = true,
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                        OutlinedTextField(
                            value = diagnosis,
                            onValueChange = { diagnosis = it },
                            label = { Text("临床诊断") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = dosage,
                            onValueChange = { dosage = it },
                            label = { Text("用法用量") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("执业药师审方通过", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = pharmacistVerified, onCheckedChange = { pharmacistVerified = it })
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    enabled = selectedCustomer != null && selectedDrug != null && qty > 0,
                    onClick = {
                        val cust = selectedCustomer ?: return@Button
                        val drg = selectedDrug ?: return@Button
                        onSave(
                            PurchaseRecordEntity(
                                customerId = cust.id,
                                drugId = drg.id,
                                quantity = qty,
                                unitPrice = drg.unitPrice,
                                totalAmount = totalAmount,
                                paymentMethod = paymentMethod,
                                insurancePaidAmount = insurancePaid,
                                selfPaidAmount = selfPaid,
                                isPrescriptionOrder = isRxOrder,
                                diseaseCategory = if (isRxOrder) diseaseCategory else drg.diseaseCategory,
                                prescriptionNumber = if (isRxOrder) rxNumber.trim() else "",
                                prescribingHospital = if (isRxOrder) hospital.trim() else "",
                                prescribingDoctor = if (isRxOrder) doctor.trim() else "",
                                diagnosis = if (isRxOrder) diagnosis.trim() else "",
                                dosageInstruction = if (isRxOrder) dosage.trim() else "",
                                pharmacistVerified = if (isRxOrder) pharmacistVerified else true,
                                purchasedAt = System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_purchase_button")
                ) {
                    Text("确认开单入账")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PromotionFormSheet(
    existing: StorePromotionEntity?,
    onDismiss: () -> Unit,
    onSave: (StorePromotionEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA) }
    val todayMillis = remember { PharmacyAnalytics.normalizeDayStart(System.currentTimeMillis()) }

    val initialStart = existing?.startDateMillis ?: todayMillis
    val initialDuration = if (existing != null) {
        val diff = ((PharmacyAnalytics.normalizeDayStart(existing.endDateMillis) -
            PharmacyAnalytics.normalizeDayStart(existing.startDateMillis)) / (1000L * 60L * 60L * 24L)).toInt()
        (diff + 1).coerceIn(1, 60)
    } else {
        1
    }

    var title by remember { mutableStateOf(existing?.title ?: "今日门店促销活动") }
    var promoType by remember { mutableStateOf(existing?.promoType ?: PharmacyConstants.promoTypes.first()) }
    var startDateText by remember { mutableStateOf(dateFmt.format(Date(initialStart))) }
    var durationDays by remember { mutableStateOf(initialDuration) }
    var discountRule by remember { mutableStateOf(existing?.discountRule ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    fun setDaysAgoPreset(daysAgo: Int, spanDays: Int) {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -daysAgo)
        }
        startDateText = dateFmt.format(cal.time)
        durationDays = spanDays
    }

    val parsedStartDate: Long? = remember(startDateText) {
        try {
            val trimmed = startDateText.trim()
            if (trimmed.length != 10) null
            else {
                dateFmt.isLenient = false
                dateFmt.parse(trimmed)?.time?.let { PharmacyAnalytics.normalizeDayStart(it) }
            }
        } catch (_: Exception) {
            null
        }
    }

    val computedEndMillis = remember(parsedStartDate, durationDays) {
        parsedStartDate?.let { start ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = start
                add(Calendar.DAY_OF_YEAR, (durationDays - 1).coerceAtLeast(0))
            }
            PharmacyAnalytics.normalizeDayEnd(cal.timeInMillis)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "记录门店促销活动" else "编辑门店活动记录",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("活动名称 *") },
                placeholder = { Text("例如：慢病会员日满减、今日进店特惠") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("promo_title_input")
            )

            Text("活动类型", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PharmacyConstants.promoTypes.forEach { type ->
                    FilterChip(
                        selected = promoType == type,
                        onClick = { promoType = type },
                        label = { Text(type) }
                    )
                }
            }

            Text("快速选择日期", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = startDateText == dateFmt.format(Date(todayMillis)) && durationDays == 1,
                    onClick = { setDaysAgoPreset(0, 1) },
                    label = { Text("仅今天") },
                    modifier = Modifier.testTag("promo_preset_today")
                )
                FilterChip(
                    selected = false,
                    onClick = { setDaysAgoPreset(1, 1) },
                    label = { Text("昨天") }
                )
                FilterChip(
                    selected = false,
                    onClick = { setDaysAgoPreset(2, 3) },
                    label = { Text("近3天") }
                )
                FilterChip(
                    selected = false,
                    onClick = { setDaysAgoPreset(6, 7) },
                    label = { Text("近7天") }
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = startDateText,
                    onValueChange = { startDateText = it.take(10) },
                    label = { Text("开始日期 (YYYY-MM-DD)") },
                    isError = parsedStartDate == null,
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("promo_start_date_input")
                )
                OutlinedTextField(
                    value = durationDays.toString(),
                    onValueChange = { raw ->
                        val parsed = raw.filter { ch -> ch.isDigit() }.take(2).toIntOrNull()
                        if (parsed != null) durationDays = parsed.coerceIn(1, 60)
                    },
                    label = { Text("持续天数") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.7f)
                        .testTag("promo_duration_input")
                )
            }

            if (parsedStartDate != null && computedEndMillis != null) {
                Text(
                    text = "活动周期：${dateFmt.format(Date(parsedStartDate))} 至 ${dateFmt.format(Date(computedEndMillis))}（共${durationDays}天），期间订单将自动归入活动增效分析。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = "请按 YYYY-MM-DD 格式填写有效日期（例如 2026-12-29）",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedTextField(
                value = discountRule,
                onValueChange = { discountRule = it },
                label = { Text("优惠力度 / 活动内容") },
                placeholder = { Text("例如：满100减20、会员9折、免费测血压") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("promo_rule_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("复盘备注（选填）") },
                placeholder = { Text("例如：天气、客流反馈、主推药品等") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("取消") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    enabled = title.trim().isNotEmpty() && parsedStartDate != null && computedEndMillis != null,
                    onClick = {
                        val start = parsedStartDate ?: return@Button
                        val end = computedEndMillis ?: return@Button
                        onSave(
                            StorePromotionEntity(
                                id = existing?.id ?: 0L,
                                title = title.trim(),
                                promoType = promoType,
                                startDateMillis = start,
                                endDateMillis = end,
                                discountRule = discountRule.trim(),
                                notes = notes.trim(),
                                createdAt = existing?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_promotion_button")
                ) {
                    Text("保存活动记录")
                }
            }
        }
    }
}
