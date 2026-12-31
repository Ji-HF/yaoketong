package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.CustomerEntity
import com.example.data.local.DrugEntity
import com.example.data.local.PharmacyDatabase
import com.example.data.local.PurchaseRecordEntity
import com.example.data.local.StorePromotionEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class PharmacyRepository(private val database: PharmacyDatabase) {
    private val dao = database.pharmacyDao()

    val customers: Flow<List<CustomerEntity>> = dao.observeCustomers()
    val drugs: Flow<List<DrugEntity>> = dao.observeDrugs()
    val purchaseRecords: Flow<List<PurchaseRecordEntity>> = dao.observePurchaseRecords()
    val promotions: Flow<List<StorePromotionEntity>> = dao.observePromotions()

    suspend fun saveCustomer(customer: CustomerEntity): Long {
        return if (customer.id == 0L) {
            dao.insertCustomer(customer)
        } else {
            dao.updateCustomer(customer)
            customer.id
        }
    }

    suspend fun toggleCustomerStar(customerId: Long, starred: Boolean) {
        dao.updateCustomerStarred(customerId, starred)
    }

    suspend fun deleteCustomer(customer: CustomerEntity) {
        dao.deleteCustomer(customer)
    }

    suspend fun saveDrug(drug: DrugEntity): Long {
        return if (drug.id == 0L) {
            dao.insertDrug(drug)
        } else {
            dao.updateDrug(drug)
            drug.id
        }
    }

    suspend fun deleteDrug(drug: DrugEntity) {
        dao.deleteDrug(drug)
    }

    suspend fun updateDrugStock(drugId: Long, newStock: Int) {
        dao.updateDrugStock(drugId, newStock.coerceAtLeast(0))
    }

    suspend fun addPurchaseRecord(record: PurchaseRecordEntity): Long {
        return database.withTransaction {
            val id = dao.insertPurchaseRecord(record)
            dao.deductDrugStock(record.drugId, record.quantity)
            id
        }
    }

    suspend fun togglePharmacistVerified(recordId: Long, verified: Boolean) {
        dao.updatePharmacistVerified(recordId, verified)
    }

    suspend fun deletePurchaseRecord(record: PurchaseRecordEntity) {
        dao.deletePurchaseRecord(record)
    }

    suspend fun savePromotion(promotion: StorePromotionEntity): Long {
        return if (promotion.id == 0L) {
            dao.insertPromotion(promotion)
        } else {
            dao.updatePromotion(promotion)
            promotion.id
        }
    }

    suspend fun deletePromotion(promotion: StorePromotionEntity) {
        dao.deletePromotion(promotion)
    }

    suspend fun clearAllData() {
        database.withTransaction {
            dao.clearPurchaseRecords()
            dao.clearCustomers()
            dao.clearDrugs()
            dao.clearPromotions()
        }
    }

    /**
     * Explicit user-triggered demo dataset so store staff can explore all analytics,
     * trends, repurchase rates, age groups, disease categories, and leaderboards immediately.
     */
    suspend fun loadDemoDataset() {
        database.withTransaction {
            dao.clearPurchaseRecords()
            dao.clearCustomers()
            dao.clearDrugs()
            dao.clearPromotions()

            val now = System.currentTimeMillis()
            fun daysAgo(days: Int): Long {
                val cal = Calendar.getInstance()
                cal.timeInMillis = now
                cal.add(Calendar.DAY_OF_YEAR, -days)
                return cal.timeInMillis
            }

            fun daysFromNow(days: Int): Long {
                val cal = Calendar.getInstance()
                cal.timeInMillis = now
                cal.add(Calendar.DAY_OF_YEAR, days)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                return cal.timeInMillis
            }

            // 1. Customers across varied age groups and medical insurance types
            val cZhang = dao.insertCustomer(
                CustomerEntity(
                    name = "张建国",
                    phone = "138-****-5219",
                    gender = "男",
                    age = 64,
                    chronicTags = "高血压,高血脂",
                    allergyNote = "青霉素过敏",
                    insuranceType = "慢病特病",
                    insuranceCardLast4 = "6821",
                    insuranceCity = "杭州市",
                    insuranceBalance = 4280.50,
                    chronicCertActive = true,
                    isStarred = true,
                    createdAt = daysAgo(170)
                )
            )
            val cLi = dao.insertCustomer(
                CustomerEntity(
                    name = "李秀英",
                    phone = "139-****-8842",
                    gender = "女",
                    age = 58,
                    chronicTags = "2型糖尿病,高血压",
                    allergyNote = "无已知过敏",
                    insuranceType = "职工医保",
                    insuranceCardLast4 = "3049",
                    insuranceCity = "杭州市",
                    insuranceBalance = 3150.00,
                    chronicCertActive = true,
                    isStarred = true,
                    createdAt = daysAgo(165)
                )
            )
            val cWang = dao.insertCustomer(
                CustomerEntity(
                    name = "王明轩",
                    phone = "136-****-1190",
                    gender = "男",
                    age = 38,
                    chronicTags = "慢性胃炎",
                    allergyNote = "无",
                    insuranceType = "职工医保",
                    insuranceCardLast4 = "7712",
                    insuranceCity = "杭州市",
                    insuranceBalance = 1890.00,
                    chronicCertActive = false,
                    isStarred = false,
                    createdAt = daysAgo(140)
                )
            )
            val cChen = dao.insertCustomer(
                CustomerEntity(
                    name = "陈婉清",
                    phone = "158-****-3306",
                    gender = "女",
                    age = 27,
                    chronicTags = "季节性过敏",
                    allergyNote = "磺胺类过敏",
                    insuranceType = "职工医保",
                    insuranceCardLast4 = "9451",
                    insuranceCity = "上海市",
                    insuranceBalance = 960.00,
                    chronicCertActive = false,
                    isStarred = false,
                    createdAt = daysAgo(120)
                )
            )
            val cZhou = dao.insertCustomer(
                CustomerEntity(
                    name = "周德福",
                    phone = "135-****-7621",
                    gender = "男",
                    age = 76,
                    chronicTags = "冠心病,骨关节炎",
                    allergyNote = "头孢轻度皮疹",
                    insuranceType = "居民医保",
                    insuranceCardLast4 = "2185",
                    insuranceCity = "杭州市",
                    insuranceBalance = 1420.00,
                    chronicCertActive = true,
                    isStarred = true,
                    createdAt = daysAgo(160)
                )
            )
            val cLin = dao.insertCustomer(
                CustomerEntity(
                    name = "林思语",
                    phone = "186-****-6408",
                    gender = "女",
                    age = 33,
                    chronicTags = "偏头痛",
                    allergyNote = "无",
                    insuranceType = "异地医保",
                    insuranceCardLast4 = "5520",
                    insuranceCity = "苏州市",
                    insuranceBalance = 2240.00,
                    chronicCertActive = false,
                    isStarred = false,
                    createdAt = daysAgo(95)
                )
            )
            val cZhao = dao.insertCustomer(
                CustomerEntity(
                    name = "赵国强",
                    phone = "137-****-4093",
                    gender = "男",
                    age = 51,
                    chronicTags = "高血压,高尿酸",
                    allergyNote = "无",
                    insuranceType = "职工医保",
                    insuranceCardLast4 = "8104",
                    insuranceCity = "杭州市",
                    insuranceBalance = 5120.00,
                    chronicCertActive = false,
                    isStarred = false,
                    createdAt = daysAgo(110)
                )
            )
            val cSun = dao.insertCustomer(
                CustomerEntity(
                    name = "孙晓梅",
                    phone = "150-****-9277",
                    gender = "女",
                    age = 24,
                    chronicTags = "",
                    allergyNote = "无",
                    insuranceType = "自费",
                    insuranceCardLast4 = "",
                    insuranceCity = "本地",
                    insuranceBalance = 0.0,
                    chronicCertActive = false,
                    isStarred = false,
                    createdAt = daysAgo(45)
                )
            )
            // 慢病高危流失代表客户（历史按月复购，近52天未续方）
            val cLiu = dao.insertCustomer(
                CustomerEntity(
                    name = "刘国华",
                    phone = "138-****-6604",
                    gender = "男",
                    age = 67,
                    chronicTags = "2型糖尿病,高血压",
                    allergyNote = "无",
                    insuranceType = "慢病特病",
                    insuranceCardLast4 = "4902",
                    insuranceCity = "杭州市",
                    insuranceBalance = 2640.00,
                    chronicCertActive = true,
                    isStarred = true,
                    createdAt = daysAgo(155)
                )
            )

            // 2. Drugs (Rx & OTC with disease categories, insurance grades, inventory levels & expiry dates)
            val dAmlodipine = dao.insertDrug(
                DrugEntity(
                    name = "苯磺酸氨氯地平片(络活喜)",
                    specification = "5mg*28片/盒",
                    manufacturer = "辉瑞制药",
                    approvalNumber = "国药准字H10950224",
                    category = "心脑血管",
                    diseaseCategory = "高血压",
                    unitPrice = 42.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保甲类",
                    standardDosageDays = 28,
                    stockQuantity = 148,
                    batchNumber = "LH202508A",
                    expiryDateMillis = daysFromNow(360),
                    createdAt = daysAgo(180)
                )
            )
            val dAtorvastatin = dao.insertDrug(
                DrugEntity(
                    name = "阿托伐他汀钙片(立普妥)",
                    specification = "20mg*28片/盒",
                    manufacturer = "晖致制药",
                    approvalNumber = "国药准字H20051408",
                    category = "心脑血管",
                    diseaseCategory = "高血脂/冠心病",
                    unitPrice = 68.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保乙类",
                    standardDosageDays = 28,
                    stockQuantity = 96,
                    batchNumber = "LP202505B",
                    expiryDateMillis = daysFromNow(280),
                    createdAt = daysAgo(180)
                )
            )
            val dMetformin = dao.insertDrug(
                DrugEntity(
                    name = "盐酸二甲双胍缓释片(格华止)",
                    specification = "0.5g*30片/盒",
                    manufacturer = "默克制药",
                    approvalNumber = "国药准字H20023370",
                    category = "降糖慢病",
                    diseaseCategory = "糖尿病",
                    unitPrice = 34.5,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保甲类",
                    standardDosageDays = 30,
                    stockQuantity = 132,
                    batchNumber = "GH202509C",
                    expiryDateMillis = daysFromNow(410),
                    createdAt = daysAgo(180)
                )
            )
            val dDapagliflozin = dao.insertDrug(
                DrugEntity(
                    name = "达格列净片(安达唐)",
                    specification = "10mg*30片/盒",
                    manufacturer = "阿斯利康",
                    approvalNumber = "国药准字HJ20170119",
                    category = "降糖慢病",
                    diseaseCategory = "糖尿病",
                    unitPrice = 128.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保乙类",
                    standardDosageDays = 30,
                    stockQuantity = 44,
                    batchNumber = "AD202411D",
                    expiryDateMillis = daysFromNow(76), // 90天内近效期
                    createdAt = daysAgo(180)
                )
            )
            val dOmeprazole = dao.insertDrug(
                DrugEntity(
                    name = "艾司奥美拉唑镁肠溶片",
                    specification = "20mg*14片/盒",
                    manufacturer = "阿斯利康",
                    approvalNumber = "国药准字H20046379",
                    category = "消化用药",
                    diseaseCategory = "消化系统疾病",
                    unitPrice = 56.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保乙类",
                    standardDosageDays = 14,
                    stockQuantity = 58,
                    batchNumber = "AM202502E",
                    expiryDateMillis = daysFromNow(240),
                    createdAt = daysAgo(175)
                )
            )
            val dLianhua = dao.insertDrug(
                DrugEntity(
                    name = "连花清瘟胶囊",
                    specification = "0.35g*36粒/盒",
                    manufacturer = "以岭药业",
                    approvalNumber = "国药准字Z20040063",
                    category = "呼吸感冒",
                    diseaseCategory = "呼吸系统感染",
                    unitPrice = 24.8,
                    isPrescription = false,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保甲类",
                    standardDosageDays = 7,
                    stockQuantity = 210,
                    batchNumber = "QW202506F",
                    expiryDateMillis = daysFromNow(320),
                    createdAt = daysAgo(175)
                )
            )
            val dAmoxicillin = dao.insertDrug(
                DrugEntity(
                    name = "阿莫西林克拉维酸钾片",
                    specification = "0.375g*12片/盒",
                    manufacturer = "联邦制药",
                    approvalNumber = "国药准字H20003263",
                    category = "抗感染/外用",
                    diseaseCategory = "呼吸系统感染",
                    unitPrice = 29.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保甲类",
                    standardDosageDays = 6,
                    stockQuantity = 64,
                    batchNumber = "AX202407G",
                    expiryDateMillis = daysFromNow(21), // 30天内急预警
                    createdAt = daysAgo(175)
                )
            )
            val dGlucosamine = dao.insertDrug(
                DrugEntity(
                    name = "硫酸氨基葡萄糖胶囊",
                    specification = "0.25g*48粒/盒",
                    manufacturer = "海正药业",
                    approvalNumber = "国药准字H20041316",
                    category = "骨关节风湿",
                    diseaseCategory = "骨关节/风湿",
                    unitPrice = 86.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保乙类",
                    standardDosageDays = 24,
                    stockQuantity = 38,
                    batchNumber = "AG202503H",
                    expiryDateMillis = daysFromNow(295),
                    createdAt = daysAgo(170)
                )
            )
            val dLoratadine = dao.insertDrug(
                DrugEntity(
                    name = "氯雷他定片(开瑞坦)",
                    specification = "10mg*12片/盒",
                    manufacturer = "拜耳医药",
                    approvalNumber = "国药准字H10970410",
                    category = "呼吸感冒",
                    diseaseCategory = "过敏/皮肤病",
                    unitPrice = 32.0,
                    isPrescription = false,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保乙类",
                    standardDosageDays = 12,
                    stockQuantity = 115,
                    batchNumber = "KR202510J",
                    expiryDateMillis = daysFromNow(440),
                    createdAt = daysAgo(160)
                )
            )
            val dCalcium = dao.insertDrug(
                DrugEntity(
                    name = "碳酸钙D3片(钙尔奇)",
                    specification = "600mg*60片/瓶",
                    manufacturer = "赫力昂",
                    approvalNumber = "国药准字H10950029",
                    category = "维生素保健",
                    diseaseCategory = "骨关节/风湿",
                    unitPrice = 69.0,
                    isPrescription = false,
                    medicalInsuranceCovered = false,
                    insuranceGrade = "自费目录",
                    standardDosageDays = 60,
                    stockQuantity = 84,
                    batchNumber = "GE202501K",
                    expiryDateMillis = daysFromNow(145), // 180天内关注
                    createdAt = daysAgo(160)
                )
            )
            // 滞销/积压代表药品（高库存、长期未动销或近60天零销量）
            val dGinkgo = dao.insertDrug(
                DrugEntity(
                    name = "银杏叶提取物片(金纳多)",
                    specification = "40mg*20片/盒",
                    manufacturer = "威玛舒培",
                    approvalNumber = "国药准字HJ20140768",
                    category = "心脑血管",
                    diseaseCategory = "高血脂/冠心病",
                    unitPrice = 58.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保乙类",
                    standardDosageDays = 20,
                    stockQuantity = 162,
                    batchNumber = "JN202408M",
                    expiryDateMillis = daysFromNow(48), // 90天内近效期 + 滞销双风险
                    createdAt = daysAgo(210)
                )
            )
            dao.insertDrug(
                DrugEntity(
                    name = "复方丹参滴丸(大包装)",
                    specification = "27mg*180丸/瓶",
                    manufacturer = "天士力医药",
                    approvalNumber = "国药准字Z10950111",
                    category = "心脑血管",
                    diseaseCategory = "高血脂/冠心病",
                    unitPrice = 46.0,
                    isPrescription = true,
                    medicalInsuranceCovered = true,
                    insuranceGrade = "医保甲类",
                    standardDosageDays = 20,
                    stockQuantity = 138,
                    batchNumber = "DS202504N",
                    expiryDateMillis = daysFromNow(220),
                    createdAt = daysAgo(195)
                )
            )
            dao.insertDrug(
                DrugEntity(
                    name = "多维元素片(善存银片)",
                    specification = "60片/瓶",
                    manufacturer = "赫力昂",
                    approvalNumber = "国药准字H10950026",
                    category = "维生素保健",
                    diseaseCategory = "其他慢病",
                    unitPrice = 98.0,
                    isPrescription = false,
                    medicalInsuranceCovered = false,
                    insuranceGrade = "自费目录",
                    standardDosageDays = 60,
                    stockQuantity = 104,
                    batchNumber = "SC202406P",
                    expiryDateMillis = daysFromNow(15), // 30天内急预警
                    createdAt = daysAgo(180)
                )
            )

            // 3. Helper to insert purchase records cleanly
            suspend fun addOrder(
                customerId: Long,
                drugId: Long,
                qty: Int,
                price: Double,
                daysBefore: Int,
                paymentMethod: String,
                insuranceRatio: Double,
                isRx: Boolean,
                disease: String,
                rxNo: String = "",
                hospital: String = "",
                doctor: String = "",
                diagnosis: String = "",
                dosage: String = "",
                verified: Boolean = true
            ) {
                val total = price * qty
                val insPaid = ((total * insuranceRatio) * 100).toInt() / 100.0
                val selfPaid = ((total - insPaid) * 100).toInt() / 100.0
                dao.insertPurchaseRecord(
                    PurchaseRecordEntity(
                        customerId = customerId,
                        drugId = drugId,
                        quantity = qty,
                        unitPrice = price,
                        totalAmount = total,
                        paymentMethod = paymentMethod,
                        insurancePaidAmount = insPaid,
                        selfPaidAmount = selfPaid,
                        isPrescriptionOrder = isRx,
                        diseaseCategory = disease,
                        prescriptionNumber = rxNo,
                        prescribingHospital = hospital,
                        prescribingDoctor = doctor,
                        diagnosis = diagnosis,
                        dosageInstruction = dosage,
                        pharmacistVerified = verified,
                        purchasedAt = daysAgo(daysBefore)
                    )
                )
            }

            // 张建国 (High repurchase VIP: 100% SKU repurchase across Amlodipine + Atorvastatin!)
            for ((idx, d) in listOf(150, 120, 92, 62, 33, 5).withIndex()) {
                addOrder(
                    cZhang, dAmlodipine, qty = 2, price = 42.0, daysBefore = d,
                    paymentMethod = "医保统筹+自费", insuranceRatio = 0.85,
                    isRx = true, disease = "高血压",
                    rxNo = "RX-2026-01${idx + 1}A", hospital = "杭州市第一人民医院",
                    doctor = "陈明华 主任医师", diagnosis = "原发性高血压(2级)",
                    dosage = "口服，每日1次，每次5mg", verified = true
                )
                addOrder(
                    cZhang, dAtorvastatin, qty = 2, price = 68.0, daysBefore = d,
                    paymentMethod = "医保统筹+自费", insuranceRatio = 0.80,
                    isRx = true, disease = "高血脂/冠心病",
                    rxNo = "RX-2026-01${idx + 1}B", hospital = "杭州市第一人民医院",
                    doctor = "陈明华 主任医师", diagnosis = "高脂血症伴动脉硬化",
                    dosage = "口服，每晚1次，每次20mg", verified = idx != 5
                )
            }

            // 李秀英 (2型糖尿病 + 高血压: Metformin + Dapagliflozin + Amlodipine)
            for ((idx, d) in listOf(142, 112, 81, 50, 18).withIndex()) {
                addOrder(
                    cLi, dMetformin, qty = 2, price = 34.5, daysBefore = d,
                    paymentMethod = "医保刷卡", insuranceRatio = 0.90,
                    isRx = true, disease = "糖尿病",
                    rxNo = "RX-2026-02${idx + 1}M", hospital = "浙大一院内分泌科",
                    doctor = "刘芳 副主任医师", diagnosis = "2型糖尿病",
                    dosage = "餐后口服，每日2次，每次1片", verified = true
                )
                addOrder(
                    cLi, dDapagliflozin, qty = 1, price = 128.0, daysBefore = d,
                    paymentMethod = "医保统筹+自费", insuranceRatio = 0.75,
                    isRx = true, disease = "糖尿病",
                    rxNo = "RX-2026-02${idx + 1}D", hospital = "浙大一院内分泌科",
                    doctor = "刘芳 副主任医师", diagnosis = "2型糖尿病联合降糖",
                    dosage = "晨起口服，每日1次，每次10mg", verified = true
                )
            }
            addOrder(
                cLi, dAmlodipine, qty = 2, price = 42.0, daysBefore = 48,
                paymentMethod = "医保刷卡", insuranceRatio = 0.85,
                isRx = true, disease = "高血压",
                rxNo = "RX-2026-029H", hospital = "社区卫生服务中心",
                doctor = "周敏 主治医师", diagnosis = "高血压1级",
                dosage = "口服，每日1次，每次5mg", verified = true
            )
            addOrder(
                cLi, dAmlodipine, qty = 2, price = 42.0, daysBefore = 12,
                paymentMethod = "医保刷卡", insuranceRatio = 0.85,
                isRx = true, disease = "高血压",
                rxNo = "RX-2026-030H", hospital = "社区卫生服务中心",
                doctor = "周敏 主治医师", diagnosis = "高血压1级续方",
                dosage = "口服，每日1次，每次5mg", verified = false
            )

            // 周德福 (76岁 冠心病 + 骨关节炎)
            for ((idx, d) in listOf(128, 95, 60, 22).withIndex()) {
                addOrder(
                    cZhou, dAtorvastatin, qty = 1, price = 68.0, daysBefore = d,
                    paymentMethod = "医保统筹+自费", insuranceRatio = 0.70,
                    isRx = true, disease = "高血脂/冠心病",
                    rxNo = "RX-2026-04${idx + 1}C", hospital = "省人民医院心内科",
                    doctor = "黄志远 主任医师", diagnosis = "稳定性冠心病",
                    dosage = "晚间口服，每次20mg", verified = true
                )
            }
            for ((idx, d) in listOf(95, 45, 9).withIndex()) {
                addOrder(
                    cZhou, dGlucosamine, qty = 2, price = 86.0, daysBefore = d,
                    paymentMethod = "医保个人账户", insuranceRatio = 0.60,
                    isRx = true, disease = "骨关节/风湿",
                    rxNo = "RX-2026-05${idx + 1}G", hospital = "省人民医院骨科",
                    doctor = "吴涛 副主任医师", diagnosis = "膝骨关节炎",
                    dosage = "餐时口服，每日3次，每次2粒", verified = idx != 2
                )
            }
            addOrder(
                cZhou, dCalcium, qty = 2, price = 69.0, daysBefore = 60,
                paymentMethod = "现金/移动支付", insuranceRatio = 0.0,
                isRx = false, disease = "骨关节/风湿"
            )
            addOrder(
                cZhou, dCalcium, qty = 2, price = 69.0, daysBefore = 8,
                paymentMethod = "现金/移动支付", insuranceRatio = 0.0,
                isRx = false, disease = "骨关节/风湿"
            )

            // 赵国强 (51岁 高血压 + 感冒)
            for ((idx, d) in listOf(102, 71, 40, 11).withIndex()) {
                addOrder(
                    cZhao, dAmlodipine, qty = 2, price = 42.0, daysBefore = d,
                    paymentMethod = "医保刷卡", insuranceRatio = 0.85,
                    isRx = true, disease = "高血压",
                    rxNo = "RX-2026-06${idx + 1}Z", hospital = "市三医院内科",
                    doctor = "许磊 主治医师", diagnosis = "高血压病",
                    dosage = "口服，每日1次，每次1片", verified = true
                )
            }
            addOrder(
                cZhao, dLianhua, qty = 3, price = 24.8, daysBefore = 25,
                paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                isRx = false, disease = "呼吸系统感染"
            )

            // 王明轩 (38岁 慢性胃炎 + 感冒)
            for ((idx, d) in listOf(115, 74, 29).withIndex()) {
                addOrder(
                    cWang, dOmeprazole, qty = 2, price = 56.0, daysBefore = d,
                    paymentMethod = "医保刷卡", insuranceRatio = 0.75,
                    isRx = true, disease = "消化系统疾病",
                    rxNo = "RX-2026-07${idx + 1}W", hospital = "邵逸夫医院消化内科",
                    doctor = "陆颖 主治医师", diagnosis = "反流性食管炎/慢性胃炎",
                    dosage = "早餐前半小时吞服，每日1次", verified = true
                )
            }
            addOrder(
                cWang, dLianhua, qty = 2, price = 24.8, daysBefore = 15,
                paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                isRx = false, disease = "呼吸系统感染"
            )

            // 陈婉清 (27岁 过敏 + 呼吸道感染)
            addOrder(
                cChen, dLoratadine, qty = 2, price = 32.0, daysBefore = 88,
                paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                isRx = false, disease = "过敏/皮肤病"
            )
            addOrder(
                cChen, dLoratadine, qty = 2, price = 32.0, daysBefore = 21,
                paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                isRx = false, disease = "过敏/皮肤病"
            )
            addOrder(
                cChen, dAmoxicillin, qty = 2, price = 29.0, daysBefore = 14,
                paymentMethod = "医保刷卡", insuranceRatio = 0.85,
                isRx = true, disease = "呼吸系统感染",
                rxNo = "RX-2026-081C", hospital = "杭州市中医院呼吸科",
                doctor = "张洁 主治医师", diagnosis = "急性支气管炎",
                dosage = "口服，每日3次，每次1片", verified = false
            )

            // 林思语 (33岁 异地医保)
            addOrder(
                cLin, dLianhua, qty = 3, price = 24.8, daysBefore = 65,
                paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                isRx = false, disease = "呼吸系统感染"
            )
            addOrder(
                cLin, dLianhua, qty = 4, price = 24.8, daysBefore = 6,
                paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                isRx = false, disease = "呼吸系统感染"
            )
            addOrder(
                cLin, dAmoxicillin, qty = 2, price = 29.0, daysBefore = 6,
                paymentMethod = "医保刷卡", insuranceRatio = 0.80,
                isRx = true, disease = "呼吸系统感染",
                rxNo = "RX-2026-092L", hospital = "西湖区社区医院",
                doctor = "沈伟 医师", diagnosis = "细菌性咽扁桃体炎",
                dosage = "口服，每8小时1片", verified = true
            )

            // 孙晓梅 (24岁 自费新客)
            addOrder(
                cSun, dCalcium, qty = 1, price = 69.0, daysBefore = 19,
                paymentMethod = "现金/移动支付", insuranceRatio = 0.0,
                isRx = false, disease = "骨关节/风湿"
            )
            addOrder(
                cSun, dLianhua, qty = 2, price = 24.8, daysBefore = 1,
                paymentMethod = "现金/移动支付", insuranceRatio = 0.0,
                isRx = false, disease = "呼吸系统感染"
            )

            // 本周实时订单（确保本周客单价、今日/本周销售数据即时可查）
            addOrder(
                cZhang, dAmlodipine, qty = 2, price = 42.0, daysBefore = 0,
                paymentMethod = "医保统筹+自费", insuranceRatio = 0.85,
                isRx = true, disease = "高血压",
                rxNo = "RX-2026-098A", hospital = "杭州市第一人民医院",
                doctor = "陈明华 主任医师", diagnosis = "原发性高血压(2级)",
                dosage = "口服，每日1次，每次5mg", verified = true
            )
            addOrder(
                cLi, dDapagliflozin, qty = 1, price = 128.0, daysBefore = 1,
                paymentMethod = "医保统筹+自费", insuranceRatio = 0.75,
                isRx = true, disease = "糖尿病",
                rxNo = "RX-2026-099D", hospital = "浙大一院内分泌科",
                doctor = "刘芳 副主任医师", diagnosis = "2型糖尿病续方",
                dosage = "晨起口服，每日1次，每次10mg", verified = true
            )

            // 刘国华（67岁 慢病特病，此前连续按月购药，已超期52天未复购 -> 高危慢病流失预警）
            for ((idx, d) in listOf(140, 110, 80, 52).withIndex()) {
                addOrder(
                    cLiu, dMetformin, qty = 1, price = 34.5, daysBefore = d,
                    paymentMethod = "医保刷卡", insuranceRatio = 0.90,
                    isRx = true, disease = "糖尿病",
                    rxNo = "RX-2026-07${idx + 1}L", hospital = "杭州市第一人民医院",
                    doctor = "刘芳 副主任医师", diagnosis = "2型糖尿病",
                    dosage = "餐后口服，每日2次，每次1片", verified = true
                )
            }
            // 王明轩补充历史慢病记录，使其当前处于中度流失预警（最后购艾司奥美拉唑29天前，预计28天服完 -> 超期1天以上）
            addOrder(
                cWang, dOmeprazole, qty = 1, price = 56.0, daysBefore = 35,
                paymentMethod = "医保刷卡", insuranceRatio = 0.75,
                isRx = true, disease = "消化系统疾病",
                rxNo = "RX-2026-079W", hospital = "邵逸夫医院消化内科",
                doctor = "陆颖 主治医师", diagnosis = "慢性胃炎",
                dosage = "早餐前半小时吞服，每日1次", verified = true
            )

            // 补齐前半年（第7-12个月）历史采购记录，使近12个月销售趋势曲线完整连贯
            for ((idx, d) in listOf(330, 300, 270, 240, 210, 180).withIndex()) {
                addOrder(
                    cZhang, dAmlodipine, qty = 2, price = 42.0, daysBefore = d,
                    paymentMethod = "医保统筹+自费", insuranceRatio = 0.85,
                    isRx = true, disease = "高血压",
                    rxNo = "RX-2025-11${idx + 1}A", hospital = "杭州市第一人民医院",
                    doctor = "陈明华 主任医师", diagnosis = "原发性高血压(2级)",
                    dosage = "口服，每日1次，每次5mg", verified = true
                )
                addOrder(
                    cZhang, dAtorvastatin, qty = 1, price = 68.0, daysBefore = d,
                    paymentMethod = "医保统筹+自费", insuranceRatio = 0.80,
                    isRx = true, disease = "高血脂/冠心病",
                    rxNo = "RX-2025-11${idx + 1}B", hospital = "杭州市第一人民医院",
                    doctor = "陈明华 主任医师", diagnosis = "高脂血症",
                    dosage = "口服，每晚1次，每次20mg", verified = true
                )
            }
            for ((idx, d) in listOf(320, 285, 255, 220, 185).withIndex()) {
                addOrder(
                    cLi, dMetformin, qty = 2, price = 34.5, daysBefore = d,
                    paymentMethod = "医保刷卡", insuranceRatio = 0.90,
                    isRx = true, disease = "糖尿病",
                    rxNo = "RX-2025-12${idx + 1}M", hospital = "浙大一院内分泌科",
                    doctor = "刘芳 副主任医师", diagnosis = "2型糖尿病",
                    dosage = "餐后口服，每日2次，每次1片", verified = true
                )
                if (idx % 2 == 0) {
                    addOrder(
                        cLi, dDapagliflozin, qty = 1, price = 128.0, daysBefore = d,
                        paymentMethod = "医保统筹+自费", insuranceRatio = 0.75,
                        isRx = true, disease = "糖尿病",
                        rxNo = "RX-2025-12${idx + 1}D", hospital = "浙大一院内分泌科",
                        doctor = "刘芳 副主任医师", diagnosis = "2型糖尿病联合降糖",
                        dosage = "晨起口服，每日1次，每次10mg", verified = true
                    )
                }
            }
            for (d in listOf(335, 305, 245, 215, 190)) {
                addOrder(
                    cZhou, dGlucosamine, qty = 1, price = 86.0, daysBefore = d,
                    paymentMethod = "医保个人账户", insuranceRatio = 0.60,
                    isRx = true, disease = "骨关节/风湿",
                    rxNo = "RX-2025-13${d}G", hospital = "省人民医院骨科",
                    doctor = "吴涛 副主任医师", diagnosis = "膝骨关节炎",
                    dosage = "餐时口服，每日3次，每次2粒", verified = true
                )
            }
            for (d in listOf(325, 295, 260, 200)) {
                addOrder(
                    cZhao, dLianhua, qty = 3, price = 24.8, daysBefore = d,
                    paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                    isRx = false, disease = "呼吸系统感染"
                )
            }
            for (d in listOf(275, 230)) {
                addOrder(
                    cWang, dOmeprazole, qty = 2, price = 56.0, daysBefore = d,
                    paymentMethod = "医保刷卡", insuranceRatio = 0.75,
                    isRx = true, disease = "消化系统疾病",
                    rxNo = "RX-2025-14${d}W", hospital = "邵逸夫医院消化内科",
                    doctor = "陆颖 主治医师", diagnosis = "慢性胃炎",
                    dosage = "早餐前半小时吞服，每日1次", verified = true
                )
            }
            // 银杏叶提取物片仅在98天前售出1盒，形成典型的长期未动销滞销案例
            addOrder(
                cZhou, dGinkgo, qty = 1, price = 58.0, daysBefore = 98,
                paymentMethod = "医保个人账户", insuranceRatio = 0.70,
                isRx = true, disease = "高血脂/冠心病",
                rxNo = "RX-2026-099G", hospital = "省人民医院心内科",
                doctor = "黄志远 主任医师", diagnosis = "脑供血不足辅助改善",
                dosage = "口服，每日3次，每次1片", verified = true
            )

            // 补齐去年全年（12个月）基期演示数据，支持同月比（同比）、同年比与环比分析
            val prevYearCal = Calendar.getInstance()
            val prevYear = prevYearCal.get(Calendar.YEAR) - 1
            suspend fun addOrderOnDate(
                customerId: Long,
                drugId: Long,
                qty: Int,
                price: Double,
                year: Int,
                month: Int,
                day: Int,
                paymentMethod: String,
                insuranceRatio: Double,
                isRx: Boolean,
                disease: String,
                rxNo: String = "",
                hospital: String = "",
                doctor: String = ""
            ) {
                val c = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month - 1)
                    set(Calendar.DAY_OF_MONTH, day)
                    set(Calendar.HOUR_OF_DAY, 10)
                    set(Calendar.MINUTE, 30)
                }
                val total = price * qty
                val insPaid = ((total * insuranceRatio) * 100).toInt() / 100.0
                val selfPaid = ((total - insPaid) * 100).toInt() / 100.0
                dao.insertPurchaseRecord(
                    PurchaseRecordEntity(
                        customerId = customerId,
                        drugId = drugId,
                        quantity = qty,
                        unitPrice = price,
                        totalAmount = total,
                        paymentMethod = paymentMethod,
                        insurancePaidAmount = insPaid,
                        selfPaidAmount = selfPaid,
                        isPrescriptionOrder = isRx,
                        diseaseCategory = disease,
                        prescriptionNumber = rxNo,
                        prescribingHospital = hospital,
                        prescribingDoctor = doctor,
                        diagnosis = disease,
                        dosageInstruction = "遵医嘱按疗程服用",
                        pharmacistVerified = true,
                        purchasedAt = c.timeInMillis
                    )
                )
            }

            for (m in 1..12) {
                addOrderOnDate(
                    cZhang, dAmlodipine, qty = if (m % 3 == 0) 2 else 1, price = 42.0,
                    year = prevYear, month = m, day = 10,
                    paymentMethod = "医保统筹+自费", insuranceRatio = 0.85,
                    isRx = true, disease = "高血压",
                    rxNo = "RX-$prevYear-${m}01A", hospital = "杭州市第一人民医院", doctor = "陈明华 主任医师"
                )
                addOrderOnDate(
                    cLi, dMetformin, qty = if (m % 2 == 0) 2 else 1, price = 34.5,
                    year = prevYear, month = m, day = 14,
                    paymentMethod = "医保刷卡", insuranceRatio = 0.90,
                    isRx = true, disease = "糖尿病",
                    rxNo = "RX-$prevYear-${m}02M", hospital = "浙大一院内分泌科", doctor = "刘芳 副主任医师"
                )
                if (m in listOf(1, 2, 3, 10, 11, 12)) {
                    addOrderOnDate(
                        cZhao, dLianhua, qty = if (m == 12) 4 else 2, price = 24.8,
                        year = prevYear, month = m, day = 18,
                        paymentMethod = "医保个人账户", insuranceRatio = 1.0,
                        isRx = false, disease = "呼吸系统感染"
                    )
                }
                if (m % 2 == 1) {
                    addOrderOnDate(
                        cZhou, dAtorvastatin, qty = 1, price = 68.0,
                        year = prevYear, month = m, day = 20,
                        paymentMethod = "医保统筹+自费", insuranceRatio = 0.70,
                        isRx = true, disease = "高血脂/冠心病",
                        rxNo = "RX-$prevYear-${m}03C", hospital = "省人民医院心内科", doctor = "黄志远 主任医师"
                    )
                }
                if (m in listOf(4, 7, 11, 12)) {
                    addOrderOnDate(
                        cLi, dDapagliflozin, qty = 1, price = 128.0,
                        year = prevYear, month = m, day = 22,
                        paymentMethod = "医保统筹+自费", insuranceRatio = 0.75,
                        isRx = true, disease = "糖尿病",
                        rxNo = "RX-$prevYear-${m}04D", hospital = "浙大一院内分泌科", doctor = "刘芳 副主任医师"
                    )
                }
            }

            // 4. Seed sample store promotional events aligned with recent purchase spikes
            fun dayStartMillis(daysBefore: Int): Long {
                return Calendar.getInstance().apply {
                    timeInMillis = now
                    add(Calendar.DAY_OF_YEAR, -daysBefore)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            }

            fun dayEndMillis(daysBefore: Int): Long {
                return Calendar.getInstance().apply {
                    timeInMillis = now
                    add(Calendar.DAY_OF_YEAR, -daysBefore)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }.timeInMillis
            }

            dao.insertPromotion(
                StorePromotionEntity(
                    title = "慢病会员感恩日（测血压+续方满减）",
                    promoType = "会员日",
                    startDateMillis = dayStartMillis(6),
                    endDateMillis = dayEndMillis(5),
                    discountRule = "慢病续方满180减25 · 免费测血压血糖",
                    notes = "重点邀约高血压、糖尿病及呼吸科复购老客进店",
                    createdAt = dayStartMillis(6)
                )
            )
            dao.insertPromotion(
                StorePromotionEntity(
                    title = "冬季健康关怀周（买赠活动）",
                    promoType = "买赠活动",
                    startDateMillis = dayStartMillis(22),
                    endDateMillis = dayEndMillis(18),
                    discountRule = "慢病常备药满2盒赠医用口罩/钙片体验装",
                    notes = "联合社区义诊宣传，提升中老年客单价",
                    createdAt = dayStartMillis(22)
                )
            )
            dao.insertPromotion(
                StorePromotionEntity(
                    title = "心脑血管义诊与满减日",
                    promoType = "义诊/测血压",
                    startDateMillis = dayStartMillis(62),
                    endDateMillis = dayEndMillis(60),
                    discountRule = "免费动脉硬化初筛 · 处方续配积分双倍",
                    notes = "带动立普妥、络活喜及补钙产品连带销售",
                    createdAt = dayStartMillis(62)
                )
            )
            dao.insertPromotion(
                StorePromotionEntity(
                    title = "换季健康节大促",
                    promoType = "节日大促",
                    startDateMillis = dayStartMillis(95),
                    endDateMillis = dayEndMillis(92),
                    discountRule = "全场满200减30 · 会员专享9折",
                    notes = "秋季慢病备药高峰期促销活动",
                    createdAt = dayStartMillis(95)
                )
            )
        }
    }
}
