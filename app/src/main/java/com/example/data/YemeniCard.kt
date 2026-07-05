package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Entity(tableName = "yemeni_cards")
data class YemeniCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nationalNumber: String, // 11 digits
    val fullName: String, // Full quad name in Arabic
    val nationality: String = "يمني",
    val motherName: String, // Mother's name in Arabic
    val motherNationality: String = "يمنية",
    val gender: String, // "ذكر" | "أنثى"
    val bloodType: String, // O+, A+, etc.
    val dateOfBirth: String, // YYYY-MM-DD
    val placeOfBirth: String, // e.g. "صنعاء", "عدن", "تعز"
    val uzlahOfBirth: String = "", // e.g. "السبعين", "المعلا", "شرعب الرونة"
    val disabilityType: String = "", // e.g. "بصرية", "حركية", "سمعية", "ذهنية", "بلا" (or empty)
    val maritalStatus: String, // "أعزب", "متزوج", "مطلق", "أرمل"
    val profession: String, // occupation
    val qualification: String = "",
    val educationalStatus: String = "",
    val phoneNumber: String = "",
    val issueDate: String, // YYYY-MM-DD
    val expiryDate: String, // YYYY-MM-DD (typically 10 years after issue)
    val issuePlace: String, // e.g. "مصلحة الأحوال المدنية - صنعاء"
    val cardSerial: String, // unique serial e.g. "Aa000001"
    val address: String, // Address e.g. "اليمن، صنعاء، السبعين"
    val birthCountry: String = "اليمن",
    val birthGovernorate: String = "",
    val birthDistrict: String = "",
    val birthUzlah: String = "",
    val addressCountry: String = "اليمن",
    val addressGovernorate: String = "",
    val addressDistrict: String = "",
    val addressUzlah: String = "",
    val subProfession: String = "",
    val showUzlahOnCard: Boolean = true,
    val avatarPresetIndex: Int = 0, // Preset avatar index (0 to 5) for reliable offline photo display
    val customPhotoPath: String? = null, // URI string if they pick from device
    val isFavorite: Boolean = false,
    val signatureData: String? = null, // Serialized points list for handwritten signature verification
    val witness1Name: String = "",
    val witness1Id: String = "",
    val witness1Phone: String = "",
    val witness2Name: String = "",
    val witness2Id: String = "",
    val witness2Phone: String = "",
    val fingerprintRt: String = "",
    val fingerprintRi: String = "",
    val fingerprintLt: String = "",
    val fingerprintLi: String = "",
    val applicationDate: String = "",
    val timestamp: Long = System.currentTimeMillis()
) : Serializable {
    @androidx.room.Ignore
    var isDigitalSignatureValid: Boolean = false
    
    fun daysToExpiry(): Long = try {
        val expiry = LocalDate.parse(expiryDate)
        LocalDate.now().until(expiry, ChronoUnit.DAYS)
    } catch (e: Exception) {
        Long.MAX_VALUE 
    }
}
