package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val address: String,
    val initialBalance: Double,
    val type: String, // "customer" or "supplier"
    val imageUri: String? = null,
    val notes: String = "",
    val isDeleted: Boolean = false
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accountId: Int,
    val accountName: String,
    val description: String,
    val date: String, // e.g. "2024-11-24"
    val amount: Double, // Negative for expenses/debts, positive for earnings/repayments
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val extraCosts: Double = 0.0,
    val type: String, // "purchase", "payment", "sale", "receipt"
    val isDeleted: Boolean = false,
    val deletedAt: Long = 0L
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface DeyonakDao {
    @Query("SELECT * FROM accounts WHERE isDeleted = 0 ORDER BY id DESC")
    fun getAllAccounts(): Flow<List<Account>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account)

    @Update
    suspend fun updateAccount(account: Account)

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY date DESC, id DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE accountId = :accountId AND isDeleted = 0 ORDER BY date DESC")
    fun getTransactionsForAccount(accountId: Int): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    // Soft delete queries
    @Query("UPDATE accounts SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteAccount(id: Int)

    @Query("UPDATE transactions SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDeleteTransaction(id: Int, deletedAt: Long)

    @Query("SELECT * FROM transactions WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun getDeletedTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM accounts WHERE isDeleted = 1 ORDER BY id DESC")
    fun getDeletedAccounts(): Flow<List<Account>>

    @Query("UPDATE transactions SET isDeleted = 0 WHERE id = :id")
    suspend fun restoreTransaction(id: Int)

    @Query("UPDATE accounts SET isDeleted = 0 WHERE id = :id")
    suspend fun restoreAccount(id: Int)

    @Query("DELETE FROM transactions WHERE isDeleted = 1")
    suspend fun clearDeletedTransactions()

    @Query("DELETE FROM accounts WHERE isDeleted = 1")
    suspend fun clearDeletedAccounts()

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 100")
    fun getActivityLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLog)
}

@Database(entities = [Account::class, Transaction::class, ActivityLog::class], version = 2, exportSchema = false)
abstract class DeyonakDatabase : RoomDatabase() {
    abstract fun deyonakDao(): DeyonakDao
}

class DeyonakRepository(private val dao: DeyonakDao) {
    val allAccounts: Flow<List<Account>> = dao.getAllAccounts()
    val allTransactions: Flow<List<Transaction>> = dao.getAllTransactions()
    val deletedTransactions: Flow<List<Transaction>> = dao.getDeletedTransactions()
    val deletedAccounts: Flow<List<Account>> = dao.getDeletedAccounts()

    fun getTransactionsForAccount(accountId: Int): Flow<List<Transaction>> = dao.getTransactionsForAccount(accountId)

    suspend fun addAccount(account: Account) = dao.insertAccount(account)
    suspend fun updateAccount(account: Account) = dao.updateAccount(account)
    suspend fun softDeleteAccount(id: Int) = dao.softDeleteAccount(id)

    suspend fun addTransaction(transaction: Transaction) = dao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: Transaction) = dao.updateTransaction(transaction)
    suspend fun softDeleteTransaction(id: Int) = dao.softDeleteTransaction(id, System.currentTimeMillis())

    suspend fun restoreTransaction(id: Int) = dao.restoreTransaction(id)
    suspend fun restoreAccount(id: Int) = dao.restoreAccount(id)

    suspend fun emptyRecycleBin() {
        dao.clearDeletedTransactions()
        dao.clearDeletedAccounts()
    }

    val activityLogs: Flow<List<ActivityLog>> = dao.getActivityLogs()
    suspend fun addActivityLog(log: ActivityLog) = dao.insertActivityLog(log)

    companion object {
        @Volatile
        private var INSTANCE: DeyonakDatabase? = null

        fun getDatabase(context: Context): DeyonakDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DeyonakDatabase::class.java,
                    "deyonak_database"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
