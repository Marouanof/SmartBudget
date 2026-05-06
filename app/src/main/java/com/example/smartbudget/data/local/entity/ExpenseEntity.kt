package com.example.smartbudget.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_DEFAULT
        )
    ],
    indices = [Index("categoryId")]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val currency: String = "MAD",
    val date: String,           // ISO format: "YYYY-MM-DD"
    val categoryId: Long = 1,   // default = "Autre"
    val note: String = "",
    val paymentMethod: String = "Espèce",
    val createdAt: String = LocalDate.now().toString(),
    val updatedAt: String = LocalDate.now().toString()
)