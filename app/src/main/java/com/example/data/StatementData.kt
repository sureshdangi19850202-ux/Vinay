package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.coroutines.flow.Flow

data class BankTransaction(
    val id: String,
    val date: String,
    val description: String,
    val amount: Double,
    val isDeposit: Boolean
)

@Entity(tableName = "statements")
data class BankStatement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val statementLabel: String, // Label given by the user to identify this statement
    val bankName: String,
    val bankAddress: String,
    val bankLogoType: String, // e.g. "Apex", "Global", "Pinnacle"
    val templateStyle: String, // e.g. "Classic", "Modern", "Luxury"
    val holderName: String,
    val accountNumber: String,
    val routingNumberOrIfsc: String,
    val holderAddress: String,
    val statementStartDate: String,
    val statementEndDate: String,
    val startingBalance: Double,
    val transactionsString: String // Custom serialized transactions
) {
    fun getTransactions(): List<BankTransaction> {
        if (transactionsString.isBlank()) return emptyList()
        return transactionsString.split("##TR_SEP##").mapNotNull { txStr ->
            val parts = txStr.split("||")
            if (parts.size >= 5) {
                BankTransaction(
                    id = parts[0],
                    date = parts[1],
                    description = parts[2],
                    amount = parts[3].toDoubleOrNull() ?: 0.0,
                    isDeposit = parts[4].toBoolean()
                )
            } else {
                null
            }
        }
    }

    companion object {
        fun serializeTransactions(list: List<BankTransaction>): String {
            return list.joinToString("##TR_SEP##") { tx ->
                "${tx.id}||${tx.date}||${tx.description.replace("|", " ").replace("#", " ")}||${tx.amount}||${tx.isDeposit}"
            }
        }
    }
}

@Dao
interface StatementDao {
    @Query("SELECT * FROM statements ORDER BY id DESC")
    fun getAllStatements(): Flow<List<BankStatement>>

    @Query("SELECT * FROM statements WHERE id = :id")
    suspend fun getStatementById(id: Long): BankStatement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatement(statement: BankStatement): Long

    @Query("DELETE FROM statements WHERE id = :id")
    suspend fun deleteStatementById(id: Long)
}

@Database(entities = [BankStatement::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun statementDao(): StatementDao
}

class StatementRepository(private val statementDao: StatementDao) {
    val allStatements: Flow<List<BankStatement>> = statementDao.getAllStatements()

    suspend fun getStatementById(id: Long): BankStatement? = statementDao.getStatementById(id)

    suspend fun insertStatement(statement: BankStatement): Long = statementDao.insertStatement(statement)

    suspend fun deleteStatementById(id: Long) = statementDao.deleteStatementById(id)
}
