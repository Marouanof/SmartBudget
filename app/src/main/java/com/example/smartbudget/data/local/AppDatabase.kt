package com.example.smartbudget.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smartbudget.data.local.dao.*
import com.example.smartbudget.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExpenseEntity::class,
        CategoryEntity::class,
        MonthlyBudgetEntity::class,
        RecurringExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
    abstract fun monthlyBudgetDao(): MonthlyBudgetDao
    abstract fun recurringExpenseDao(): RecurringExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartbudget_db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDefaults(
                        database.categoryDao(),
                        database.expenseDao(),
                        database.recurringExpenseDao()
                    )
                }
            }
        }

        suspend fun populateDefaults(
            categoryDao: CategoryDao,
            expenseDao: ExpenseDao,
            recurringDao: RecurringExpenseDao
        ) {
            val defaultCategories = listOf(
                CategoryEntity(id = 1, name = "Alimentation", icon = "🍔", color = "#F44336"),
                CategoryEntity(id = 2, name = "Transport",    icon = "🚗", color = "#2196F3"),
                CategoryEntity(id = 3, name = "Logement",     icon = "🏠", color = "#4CAF50"),
                CategoryEntity(id = 4, name = "Santé",        icon = "💊", color = "#E91E63"),
                CategoryEntity(id = 5, name = "Loisirs",      icon = "🎮", color = "#9C27B0"),
                CategoryEntity(id = 6, name = "Études",       icon = "📚", color = "#FF9800"),
                CategoryEntity(id = 7, name = "Autre",        icon = "💰", color = "#607D8B")
            )
            defaultCategories.forEach { categoryDao.insert(it) }

            listOf(
                RecurringExpenseEntity(label = "Abonnement Internet", amount = 199.0, categoryId = 3, dayOfMonth = 5),
                RecurringExpenseEntity(label = "Bus mensuel",         amount = 60.0,  categoryId = 2, dayOfMonth = 1),
                RecurringExpenseEntity(label = "Netflix",             amount = 45.0,  categoryId = 5, dayOfMonth = 10)
            ).forEach { recurringDao.insert(it) }

            val today = java.time.LocalDate.now()
            val m0 = today.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"))
            val m1 = today.minusMonths(1).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"))

            listOf(
                ExpenseEntity(amount = 85.0,  date = "$m0-01", categoryId = 1, note = "Supermarché Marjane"),
                ExpenseEntity(amount = 12.0,  date = "$m0-01", categoryId = 2, note = "Taxi"),
                ExpenseEntity(amount = 45.0,  date = "$m0-02", categoryId = 1, note = "Boulangerie + fruits"),
                ExpenseEntity(amount = 200.0, date = "$m0-03", categoryId = 3, note = "Électricité"),
                ExpenseEntity(amount = 30.0,  date = "$m0-04", categoryId = 5, note = "Cinéma"),
                ExpenseEntity(amount = 150.0, date = "$m0-05", categoryId = 6, note = "Livres scolaires"),
                ExpenseEntity(amount = 60.0,  date = "$m0-06", categoryId = 2, note = "Bus mensuel"),
                ExpenseEntity(amount = 25.0,  date = "$m0-07", categoryId = 4, note = "Pharmacie"),
                ExpenseEntity(amount = 90.0,  date = "$m0-08", categoryId = 1, note = "Courses semaine"),
                ExpenseEntity(amount = 50.0,  date = "$m0-09", categoryId = 5, note = "Restaurant"),
                ExpenseEntity(amount = 18.0,  date = "$m0-10", categoryId = 2, note = "Taxi aéroport"),
                ExpenseEntity(amount = 120.0, date = "$m0-11", categoryId = 4, note = "Consultation médecin"),
                ExpenseEntity(amount = 35.0,  date = "$m0-12", categoryId = 1, note = "Café + déjeuner"),
                ExpenseEntity(amount = 75.0,  date = "$m0-13", categoryId = 6, note = "Impression rapport"),
                ExpenseEntity(amount = 40.0,  date = "$m0-14", categoryId = 5, note = "Netflix + Spotify"),
                ExpenseEntity(amount = 300.0, date = "$m0-15", categoryId = 3, note = "Internet mensuel"),
                ExpenseEntity(amount = 55.0,  date = "$m0-16", categoryId = 1, note = "Supermarché"),
                ExpenseEntity(amount = 22.0,  date = "$m0-17", categoryId = 2, note = "Taxi"),
                ExpenseEntity(amount = 80.0,  date = "$m0-18", categoryId = 7, note = "Cadeau ami"),
                ExpenseEntity(amount = 95.0,  date = "$m1-01", categoryId = 1, note = "Courses Carrefour"),
                ExpenseEntity(amount = 60.0,  date = "$m1-02", categoryId = 2, note = "Bus mensuel"),
                ExpenseEntity(amount = 250.0, date = "$m1-03", categoryId = 3, note = "Loyer partiel"),
                ExpenseEntity(amount = 40.0,  date = "$m1-05", categoryId = 5, note = "Sortie bowling"),
                ExpenseEntity(amount = 130.0, date = "$m1-06", categoryId = 6, note = "Cours en ligne"),
                ExpenseEntity(amount = 15.0,  date = "$m1-07", categoryId = 4, note = "Médicaments"),
                ExpenseEntity(amount = 70.0,  date = "$m1-09", categoryId = 1, note = "Fruits & légumes"),
                ExpenseEntity(amount = 25.0,  date = "$m1-10", categoryId = 2, note = "Taxi"),
                ExpenseEntity(amount = 45.0,  date = "$m1-12", categoryId = 5, note = "Jeu vidéo"),
                ExpenseEntity(amount = 110.0, date = "$m1-14", categoryId = 4, note = "Lunettes"),
                ExpenseEntity(amount = 65.0,  date = "$m1-16", categoryId = 1, note = "Supermarché"),
                ExpenseEntity(amount = 200.0, date = "$m1-20", categoryId = 3, note = "Facture eau"),
                ExpenseEntity(amount = 35.0,  date = "$m1-22", categoryId = 7, note = "Divers")
            ).forEach { expenseDao.insert(it) }
        }
    }
}