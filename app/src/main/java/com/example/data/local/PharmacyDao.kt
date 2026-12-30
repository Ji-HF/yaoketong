package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PharmacyDao {

    @Query("SELECT * FROM customers ORDER BY isStarred DESC, createdAt DESC")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM drugs ORDER BY createdAt DESC")
    fun observeDrugs(): Flow<List<DrugEntity>>

    @Query("SELECT * FROM purchase_records ORDER BY purchasedAt DESC")
    fun observePurchaseRecords(): Flow<List<PurchaseRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Query("UPDATE customers SET isStarred = :starred WHERE id = :customerId")
    suspend fun updateCustomerStarred(customerId: Long, starred: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrug(drug: DrugEntity): Long

    @Update
    suspend fun updateDrug(drug: DrugEntity)

    @Delete
    suspend fun deleteDrug(drug: DrugEntity)

    @Query("UPDATE drugs SET stockQuantity = CASE WHEN stockQuantity - :delta < 0 THEN 0 ELSE stockQuantity - :delta END WHERE id = :drugId")
    suspend fun deductDrugStock(drugId: Long, delta: Int)

    @Query("UPDATE drugs SET stockQuantity = :newStock WHERE id = :drugId")
    suspend fun updateDrugStock(drugId: Long, newStock: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseRecord(record: PurchaseRecordEntity): Long

    @Update
    suspend fun updatePurchaseRecord(record: PurchaseRecordEntity)

    @Delete
    suspend fun deletePurchaseRecord(record: PurchaseRecordEntity)

    @Query("UPDATE purchase_records SET pharmacistVerified = :verified WHERE id = :recordId")
    suspend fun updatePharmacistVerified(recordId: Long, verified: Boolean)

    @Query("SELECT * FROM store_promotions ORDER BY startDateMillis DESC, createdAt DESC")
    fun observePromotions(): Flow<List<StorePromotionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromotion(promotion: StorePromotionEntity): Long

    @Update
    suspend fun updatePromotion(promotion: StorePromotionEntity)

    @Delete
    suspend fun deletePromotion(promotion: StorePromotionEntity)

    @Query("DELETE FROM store_promotions")
    suspend fun clearPromotions()

    @Query("DELETE FROM purchase_records")
    suspend fun clearPurchaseRecords()

    @Query("DELETE FROM customers")
    suspend fun clearCustomers()

    @Query("DELETE FROM drugs")
    suspend fun clearDrugs()

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun countCustomers(): Int
}
