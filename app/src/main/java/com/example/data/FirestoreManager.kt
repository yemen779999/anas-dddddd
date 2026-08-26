package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task

object FirestoreManager {
    private const val TAG = "FirestoreManager"

    // Helper to await Task success/failure
    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                continuation.resumeWithException(task.exception ?: RuntimeException("Firestore task failed"))
            }
        }
    }

    /**
     * Initializes Firebase dynamically using custom configurations if not already initialized
     */
    fun getFirestore(context: Context, projectId: String, apiKey: String, appId: String): FirebaseFirestore? {
        return try {
            val apps = FirebaseApp.getApps(context)
            if (apps.isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setProjectId(projectId.ifBlank { "deyonak-premium-db" })
                    .setApiKey(apiKey.ifBlank { "AIzaSyDeyonakPlaceholderApiKeyForCloud" })
                    .setApplicationId(appId.ifBlank { "1:1234567890:android:1234567890abcdef" })
                    .build()
                FirebaseApp.initializeApp(context.applicationContext, options)
                Log.d(TAG, "Firebase initialized dynamically with Project ID: $projectId")
            }
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing Firestore: ${e.message}", e)
            null
        }
    }

    /**
     * Firestore Schema Documentation:
     * 
     * Collection: businesses/{businessPhone}
     *   - accounts/ (Collection of Account documents)
     *   - transactions/ (Collection of Transaction documents - Debt/Accounting entries)
     *   - logs/ (Collection of ActivityLog documents - Account Logs)
     *   - metadata/ (Document for backup metadata)
     */
    
    /**
     * Uploads local accounts and transactions to Firestore as a cloud backup
     */
    suspend fun uploadBackup(
        context: Context,
        projectId: String,
        apiKey: String,
        appId: String,
        businessPhone: String,
        accounts: List<Account>,
        transactions: List<Transaction>,
        onProgress: (String) -> Unit
    ): Boolean {
        val db = getFirestore(context, projectId, apiKey, appId) ?: return false
        val safePhone = businessPhone.replace(Regex("[^0-9]"), "").ifBlank { "0501234567" }
        
        try {
            onProgress("البدء في تجهيز النسخة السحابية...")
            val businessDocRef = db.collection("businesses").document(safePhone)
            
            // 1. Upload Accounts
            onProgress("جاري رفع بيانات العملاء والموردين (${accounts.size} حسابات)...")
            for ((index, acc) in accounts.withIndex()) {
                val accMap = hashMapOf(
                    "id" to acc.id,
                    "name" to acc.name,
                    "phone" to acc.phone,
                    "address" to acc.address,
                    "initialBalance" to acc.initialBalance,
                    "type" to acc.type,
                    "notes" to acc.notes,
                    "isDeleted" to acc.isDeleted,
                    "lastUpdated" to System.currentTimeMillis()
                )
                businessDocRef.collection("accounts").document(acc.id.toString())
                    .set(accMap, SetOptions.merge())
                    .await()
                
                if (index % 5 == 0 || index == accounts.lastIndex) {
                    onProgress("تم رفع ${index + 1} من ${accounts.size} حسابات...")
                }
            }

            // 2. Upload Transactions
            onProgress("جاري رفع سجل المعاملات والديون (${transactions.size} معاملات)...")
            for ((index, tr) in transactions.withIndex()) {
                val trMap = hashMapOf(
                    "id" to tr.id,
                    "accountId" to tr.accountId,
                    "accountName" to tr.accountName,
                    "description" to tr.description,
                    "date" to tr.date,
                    "amount" to tr.amount,
                    "quantity" to tr.quantity,
                    "unitPrice" to tr.unitPrice,
                    "extraCosts" to tr.extraCosts,
                    "type" to tr.type,
                    "isDeleted" to tr.isDeleted,
                    "deletedAt" to tr.deletedAt,
                    "lastUpdated" to System.currentTimeMillis()
                )
                businessDocRef.collection("transactions").document(tr.id.toString())
                    .set(trMap, SetOptions.merge())
                    .await()
                
                if (index % 10 == 0 || index == transactions.lastIndex) {
                    onProgress("تم رفع ${index + 1} من ${transactions.size} معاملات...")
                }
            }
            
            // Update metadata
            val metaMap = hashMapOf(
                "lastBackupTime" to System.currentTimeMillis(),
                "accountsCount" to accounts.size,
                "transactionsCount" to transactions.size,
                "device" to android.os.Build.MODEL
            )
            businessDocRef.set(metaMap, SetOptions.merge()).await()
            
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading backup: ${e.message}", e)
            return false
        }
    }
    
    suspend fun logActivity(context: Context, projectId: String, apiKey: String, appId: String, businessPhone: String, log: ActivityLog) {
        val db = getFirestore(context, projectId, apiKey, appId) ?: return
        val safePhone = businessPhone.replace(Regex("[^0-9]"), "").ifBlank { "0501234567" }
        
        val logMap = hashMapOf(
            "id" to log.id,
            "action" to log.action,
            "details" to log.details,
            "timestamp" to log.timestamp
        )
        
        db.collection("businesses").document(safePhone)
            .collection("logs").document(log.timestamp.toString())
            .set(logMap, SetOptions.merge())
            .await()
    }

    /**
     * Downloads cloud backup from Firestore
     */
    suspend fun downloadBackup(
        context: Context,
        projectId: String,
        apiKey: String,
        appId: String,
        businessPhone: String,
        onProgress: (String) -> Unit
    ): Pair<List<Account>, List<Transaction>>? {
        val db = getFirestore(context, projectId, apiKey, appId) ?: return null
        val safePhone = businessPhone.replace(Regex("[^0-9]"), "").ifBlank { "0501234567" }
        
        try {
            onProgress("الاتصال بالخادم السحابي...")
            val businessDocRef = db.collection("businesses").document(safePhone)
            
            // 1. Download Accounts
            onProgress("جاري تحميل بيانات الحسابات من السحابة...")
            val accountsSnap = businessDocRef.collection("accounts").get().await()
            val accountsList = mutableListOf<Account>()
            
            for (doc in accountsSnap.documents) {
                val id = doc.getLong("id")?.toInt() ?: continue
                val name = doc.getString("name") ?: ""
                val phone = doc.getString("phone") ?: ""
                val address = doc.getString("address") ?: ""
                val initialBalance = doc.getDouble("initialBalance") ?: 0.0
                val type = doc.getString("type") ?: "customer"
                val notes = doc.getString("notes") ?: ""
                val isDeleted = doc.getBoolean("isDeleted") ?: false
                
                accountsList.add(
                    Account(
                        id = id,
                        name = name,
                        phone = phone,
                        address = address,
                        initialBalance = initialBalance,
                        type = type,
                        notes = notes,
                        isDeleted = isDeleted
                    )
                )
            }
            
            // 2. Download Transactions
            onProgress("جاري تحميل كشوفات الذمم والديون...")
            val transSnap = businessDocRef.collection("transactions").get().await()
            val transList = mutableListOf<Transaction>()
            
            for (doc in transSnap.documents) {
                val id = doc.getLong("id")?.toInt() ?: continue
                val accountId = doc.getLong("accountId")?.toInt() ?: 0
                val accountName = doc.getString("accountName") ?: ""
                val description = doc.getString("description") ?: ""
                val date = doc.getString("date") ?: ""
                val amount = doc.getDouble("amount") ?: 0.0
                val quantity = doc.getLong("quantity")?.toInt() ?: 1
                val unitPrice = doc.getDouble("unitPrice") ?: 0.0
                val extraCosts = doc.getDouble("extraCosts") ?: 0.0
                val type = doc.getString("type") ?: "sale"
                val isDeleted = doc.getBoolean("isDeleted") ?: false
                val deletedAt = doc.getLong("deletedAt") ?: 0L
                
                transList.add(
                    Transaction(
                        id = id,
                        accountId = accountId,
                        accountName = accountName,
                        description = description,
                        date = date,
                        amount = amount,
                        quantity = quantity,
                        unitPrice = unitPrice,
                        extraCosts = extraCosts,
                        type = type,
                        isDeleted = isDeleted,
                        deletedAt = deletedAt
                    )
                )
            }
            
            return Pair(accountsList, transList)
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading backup: ${e.message}", e)
            return null
        }
    }
}
