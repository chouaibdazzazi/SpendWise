package com.spendwise.app.data.repository

import com.spendwise.app.data.local.dao.CategoryExpenseTotal
import com.spendwise.app.data.local.dao.TransactionDao
import com.spendwise.app.data.local.entity.TransactionEntity
import com.spendwise.app.data.session.SessionManager
import com.spendwise.app.models.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val sessionManager: SessionManager
) {
    fun observeAll(): Flow<List<TransactionEntity>> =
        transactionDao.observeAllForUser(sessionManager.currentUserId())

    fun observeLatest(limit: Int): Flow<List<TransactionEntity>> =
        transactionDao.observeLatestForUser(sessionManager.currentUserId(), limit)

    fun observeForPeriod(startDate: Long, endDate: Long): Flow<List<TransactionEntity>> =
        transactionDao.observeForPeriod(
            sessionManager.currentUserId(),
            startDate,
            endDate
        )

    fun search(query: String): Flow<List<TransactionEntity>> =
        transactionDao.searchForUser(sessionManager.currentUserId(), query.trim())

    fun observeTotal(
        type: TransactionType,
        startDate: Long,
        endDate: Long
    ): Flow<Double> = transactionDao.observeTotalForPeriod(
        sessionManager.currentUserId(),
        type,
        startDate,
        endDate
    )

    fun observeExpensesByCategory(
        startDate: Long,
        endDate: Long
    ): Flow<List<CategoryExpenseTotal>> =
        transactionDao.observeExpensesByCategoryForPeriod(
            sessionManager.currentUserId(),
            startDate,
            endDate
        )

    suspend fun insert(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction.copy(userId = sessionManager.currentUserId()))

    suspend fun update(transaction: TransactionEntity): Int =
        transactionDao.update(transaction.copy(userId = sessionManager.currentUserId()))

    suspend fun delete(id: Long): Int = transactionDao.deleteLogically(
        id,
        sessionManager.currentUserId(),
        System.currentTimeMillis()
    )

    suspend fun seedInitialTransactionsIfEmpty() {
        val userId = sessionManager.currentUserId()
        val now = System.currentTimeMillis()

        // Données de démonstration du premier lancement, à retirer quand la saisie réelle sera disponible.
        val samples = listOf(
            TransactionEntity(
                userId = userId,
                type = TransactionType.EXPENSE,
                amount = 250.0,
                category = "Restaurant",
                description = "Restaurant",
                paymentMethod = "Carte",
                date = now
            ),
            TransactionEntity(
                userId = userId,
                type = TransactionType.INCOME,
                amount = 2300.0,
                category = "Freelance",
                description = "Mission freelance",
                paymentMethod = "Virement",
                date = now - dayInMillis
            ),
            TransactionEntity(
                userId = userId,
                type = TransactionType.EXPENSE,
                amount = 340.0,
                category = "Factures",
                description = "Facture d’électricité",
                paymentMethod = "Carte",
                date = now - 2 * dayInMillis
            ),
            TransactionEntity(
                userId = userId,
                type = TransactionType.EXPENSE,
                amount = 65.0,
                category = "Café",
                description = "Café des Habous",
                paymentMethod = "Espèces",
                date = now - 3 * dayInMillis
            ),
            TransactionEntity(
                userId = userId,
                type = TransactionType.EXPENSE,
                amount = 180.0,
                category = "Transport",
                description = "Tramway Casa",
                paymentMethod = "Carte",
                date = now - 4 * dayInMillis
            ),
            TransactionEntity(
                userId = userId,
                type = TransactionType.EXPENSE,
                amount = 820.0,
                category = "Courses",
                description = "Courses Marjane",
                paymentMethod = "Carte",
                date = now - 5 * dayInMillis
            ),
            TransactionEntity(
                userId = userId,
                type = TransactionType.EXPENSE,
                amount = 4500.0,
                category = "Logement",
                description = "Loyer",
                paymentMethod = "Virement",
                date = now - 6 * dayInMillis
            ),
            TransactionEntity(
                userId = userId,
                type = TransactionType.INCOME,
                amount = 12500.0,
                category = "Salaire",
                description = "Salaire",
                paymentMethod = "Virement",
                date = now - 7 * dayInMillis
            )
        )
        transactionDao.insertDemoTransactionsIfEmpty(userId, samples)
    }

    private companion object {
        const val dayInMillis = 24L * 60L * 60L * 1000L
    }
}
