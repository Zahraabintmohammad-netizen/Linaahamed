package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable
import com.example.ui.screens.CardCryptoUtils

@Entity(tableName = "secondary_documents")
data class SecondaryDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentNationalNumber: String,
    val encryptedDocumentType: String,
    val encryptedDocumentTitle: String,
    val encryptedDocumentNumber: String,
    val encryptedHolderName: String,
    val encryptedIssueDate: String,
    val encryptedExpiryDate: String,
    val encryptedIssuingAuthority: String,
    val encryptedSecuritySerial: String,
    val encryptedExtraNotes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable {

    fun getDecryptedType(): String = CardCryptoUtils.decryptString(encryptedDocumentType)
    fun getDecryptedTitle(): String = CardCryptoUtils.decryptString(encryptedDocumentTitle)
    fun getDecryptedNumber(): String = CardCryptoUtils.decryptString(encryptedDocumentNumber)
    fun getDecryptedHolderName(): String = CardCryptoUtils.decryptString(encryptedHolderName)
    fun getDecryptedIssueDate(): String = CardCryptoUtils.decryptString(encryptedIssueDate)
    fun getDecryptedExpiryDate(): String = CardCryptoUtils.decryptString(encryptedExpiryDate)
    fun getDecryptedIssuingAuthority(): String = CardCryptoUtils.decryptString(encryptedIssuingAuthority)
    fun getDecryptedSecuritySerial(): String = CardCryptoUtils.decryptString(encryptedSecuritySerial)
    fun getDecryptedExtraNotes(): String? = encryptedExtraNotes?.let { CardCryptoUtils.decryptString(it) }

    companion object {
        fun createEncrypted(
            parentNationalNumber: String,
            documentType: String,
            documentTitle: String,
            documentNumber: String,
            holderName: String,
            issueDate: String,
            expiryDate: String,
            issuingAuthority: String,
            securitySerial: String,
            extraNotes: String?
        ): SecondaryDocument {
            return SecondaryDocument(
                parentNationalNumber = parentNationalNumber,
                encryptedDocumentType = CardCryptoUtils.encryptString(documentType),
                encryptedDocumentTitle = CardCryptoUtils.encryptString(documentTitle),
                encryptedDocumentNumber = CardCryptoUtils.encryptString(documentNumber),
                encryptedHolderName = CardCryptoUtils.encryptString(holderName),
                encryptedIssueDate = CardCryptoUtils.encryptString(issueDate),
                encryptedExpiryDate = CardCryptoUtils.encryptString(expiryDate),
                encryptedIssuingAuthority = CardCryptoUtils.encryptString(issuingAuthority),
                encryptedSecuritySerial = CardCryptoUtils.encryptString(securitySerial),
                encryptedExtraNotes = extraNotes?.let { CardCryptoUtils.encryptString(it) }
            )
        }
    }
}
