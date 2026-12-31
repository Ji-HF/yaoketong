package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val phone: String,
    val gender: String = "女",
    val age: Int = 45,
    val chronicTags: String = "",
    val allergyNote: String = "",
    // 社保/医保信息
    val insuranceType: String = "职工医保",
    val insuranceCardLast4: String = "",
    val insuranceCity: String = "本地医保",
    val insuranceBalance: Double = 0.0,
    val chronicCertActive: Boolean = false,
    val isStarred: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "drugs")
data class DrugEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val specification: String,
    val manufacturer: String = "",
    val approvalNumber: String = "",
    val category: String = "心脑血管",
    val diseaseCategory: String = "高血压",
    val unitPrice: Double,
    val isPrescription: Boolean = false,
    val medicalInsuranceCovered: Boolean = true,
    val insuranceGrade: String = "医保甲类",
    val standardDosageDays: Int = 28,
    val stockQuantity: Int = 50,
    val minStockThreshold: Int = 15,
    val batchNumber: String = "",
    val expiryDateMillis: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "purchase_records",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DrugEntity::class,
            parentColumns = ["id"],
            childColumns = ["drugId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["drugId"]),
        Index(value = ["purchasedAt"])
    ]
)
data class PurchaseRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerId: Long,
    val drugId: Long,
    val quantity: Int,
    val unitPrice: Double,
    val totalAmount: Double,
    // 社保结算明细
    val paymentMethod: String = "医保刷卡",
    val insurancePaidAmount: Double = 0.0,
    val selfPaidAmount: Double = 0.0,
    // 处方药信息及疾病分类
    val isPrescriptionOrder: Boolean = false,
    val diseaseCategory: String = "",
    val prescriptionNumber: String = "",
    val prescribingHospital: String = "",
    val prescribingDoctor: String = "",
    val diagnosis: String = "",
    val dosageInstruction: String = "",
    val pharmacistVerified: Boolean = false,
    val purchasedAt: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(
    tableName = "store_promotions",
    indices = [
        Index(value = ["startDateMillis"]),
        Index(value = ["endDateMillis"])
    ]
)
data class StorePromotionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val promoType: String = "会员日",
    val startDateMillis: Long,
    val endDateMillis: Long,
    val discountRule: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

object PharmacyConstants {
    val insuranceTypes = listOf("职工医保", "居民医保", "慢病特病", "异地医保", "自费")
    val insuranceGrades = listOf("医保甲类", "医保乙类", "自费目录")
    val paymentMethods = listOf("医保刷卡", "医保统筹+自费", "医保个人账户", "现金/移动支付")
    val drugCategories = listOf("心脑血管", "降糖慢病", "呼吸感冒", "消化用药", "骨关节风湿", "抗感染/外用", "维生素保健")
    val promoTypes = listOf("会员日", "满减/折扣", "买赠活动", "义诊/测血压", "节日大促", "滞销清仓")
    val diseaseCategories = listOf(
        "高血压",
        "糖尿病",
        "高血脂/冠心病",
        "呼吸系统感染",
        "消化系统疾病",
        "骨关节/风湿",
        "过敏/皮肤病",
        "其他慢病"
    )
}
