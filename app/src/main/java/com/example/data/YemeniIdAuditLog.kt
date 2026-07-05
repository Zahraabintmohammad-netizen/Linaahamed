package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "yemeni_id_audit_logs")
data class YemeniIdAuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cardId: Int, // Can be 0 or -1 if no card exists or unknown
    val cardName: String,
    val nationalNumber: String,
    val actionType: String, // "VIEW" | "CHIP_SCAN" | "QR_DECRYPT" | "FAVORITE_TOGGLE" | "BIOMETRIC_PASS" | "CARD_CREATED" | "CARD_DELETED"
    val descriptionAr: String,
    val descriptionEn: String,
    val status: String, // "SUCCESS" | "FAILED"
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
