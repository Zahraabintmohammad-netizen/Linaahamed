package com.example.ui.screens

import android.util.Base64
import com.example.data.YemeniCard
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import androidx.compose.ui.geometry.Offset

object CardCryptoUtils {
    private const val ALGORITHM = "AES"
    
    // 16-byte secure AES-128 symmetric key for decentralized identity verification
    private val KEY = "YemenMOISecurKey".toByteArray(Charsets.UTF_8)

    /**
     * Encrypts a plain-text string using the master symmetric AES key
     */
    fun encryptString(plainText: String): String {
        if (plainText.isEmpty()) return ""
        return try {
            val keySpec = SecretKeySpec(KEY, ALGORITHM)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.DEFAULT or Base64.NO_WRAP)
        } catch (e: Exception) {
            plainText
        }
    }

    /**
     * Decrypts an AES-encrypted string using the master symmetric key
     */
    fun decryptString(encryptedText: String): String {
        if (encryptedText.isEmpty()) return ""
        return try {
            val keySpec = SecretKeySpec(KEY, ALGORITHM)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, keySpec)
            val decodedBytes = Base64.decode(encryptedText, Base64.DEFAULT or Base64.NO_WRAP)
            val decryptedBytes = cipher.doFinal(decodedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            encryptedText
        }
    }

    /**
     * Generates a secure HMAC-SHA256 signature for federal cryptographic verification
     */
    fun computeHmac(data: String): String {
        return try {
            val key = "YemenFederalGovSecurityKey2026"
            val mac = javax.crypto.Mac.getInstance("HmacSHA256")
            val secretKey = SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA256")
            mac.init(secretKey)
            val hmacBytes = mac.doFinal(data.toByteArray(Charsets.UTF_8))
            hmacBytes.joinToString("") { String.format("%02x", it) }
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Encrypts the basic info of a Yemeni ID card into a secure Base64 string prefixed with YEMID://
     * and signs it cryptographically under a government-signed HMAC seal.
     */
    fun encryptCard(card: YemeniCard): String {
        val rawFields = listOf(
            "nn:${card.nationalNumber}",
            "fn:${card.fullName}",
            "mn:${card.motherName}",
            "gd:${card.gender}",
            "bt:${card.bloodType}",
            "db:${card.dateOfBirth}",
            "pb:${card.placeOfBirth}",
            "ms:${card.maritalStatus}",
            "pf:${card.profession}",
            "id:${card.issueDate}",
            "ed:${card.expiryDate}",
            "ip:${card.issuePlace}",
            "cs:${card.cardSerial}",
            "ad:${card.address}",
            "sg:${card.signatureData ?: ""}"
        )
        val plainTextToSign = rawFields.joinToString("|")
        val hmacSig = computeHmac(plainTextToSign)
        val rawData = (rawFields + "ds:$hmacSig").joinToString("|")

        return try {
            val keySpec = SecretKeySpec(KEY, ALGORITHM)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec)
            val encryptedBytes = cipher.doFinal(rawData.toByteArray(Charsets.UTF_8))
            // URL-safe Base64 without newlines or trailing padding characters for scanner precision
            val base64Data = Base64.encodeToString(encryptedBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            "YEMID://$base64Data"
        } catch (e: Exception) {
            e.printStackTrace()
            "YEMID_ERR_ENCRYPT"
        }
    }

    /**
     * Decrypts a secure verification string, parses the fields, and verifies the 
     * embedded cryptographic digital signature.
     * Returns null if decryption fails or format is invalid.
     */
    fun decryptCard(encryptedString: String): YemeniCard? {
        val cleanInput = encryptedString.trim()
        if (!cleanInput.startsWith("YEMID://")) return null
        val base64Part = cleanInput.substringAfter("YEMID://")
        return try {
            val keySpec = SecretKeySpec(KEY, ALGORITHM)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, keySpec)
            val decodedBytes = Base64.decode(base64Part, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val decryptedBytes = cipher.doFinal(decodedBytes)
            val rawData = String(decryptedBytes, Charsets.UTF_8)
            
            // Check cryptographic digital signature validity
            val sigIndex = rawData.lastIndexOf("|ds:")
            val isSignatureValid = if (sigIndex != -1) {
                val plainTextToVerify = rawData.substring(0, sigIndex)
                val signature = rawData.substring(sigIndex + 4) // skip "|ds:"
                val calculatedSignature = computeHmac(plainTextToVerify)
                signature.equals(calculatedSignature, ignoreCase = true)
            } else {
                false
            }

            // Build key-value map
            val parts = rawData.split("|").associate { field ->
                val splitIndex = field.indexOf(':')
                if (splitIndex != -1) {
                    field.substring(0, splitIndex) to field.substring(splitIndex + 1)
                } else {
                    "" to ""
                }
            }

            val nationalNumber = parts["nn"] ?: return null
            val fullName = parts["fn"] ?: return null

            val card = YemeniCard(
                nationalNumber = nationalNumber,
                fullName = fullName,
                motherName = parts["mn"] ?: "",
                gender = parts["gd"] ?: "ذكر",
                bloodType = parts["bt"] ?: "O+",
                dateOfBirth = parts["db"] ?: "",
                placeOfBirth = parts["pb"] ?: "",
                maritalStatus = parts["ms"] ?: "",
                profession = parts["pf"] ?: "",
                issueDate = parts["id"] ?: "",
                expiryDate = parts["ed"] ?: "",
                issuePlace = parts["ip"] ?: "",
                cardSerial = parts["cs"] ?: "",
                address = parts["ad"] ?: "",
                avatarPresetIndex = try { (nationalNumber.lastOrNull()?.digitToIntOrNull() ?: 1) % 5 } catch(e: Exception) { 1 },
                signatureData = parts["sg"]?.ifBlank { null }
            )
            card.isDigitalSignatureValid = isSignatureValid
            card
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Serializes coordinates into a compact string layout: "x1,y1;x2,y2N"
     */
    fun serializeSignature(strokes: List<List<Offset>>, width: Float, height: Float): String {
        if (strokes.isEmpty() || width <= 0f || height <= 0f) return ""
        return strokes.joinToString(separator = "N") { stroke ->
            stroke.joinToString(separator = ";") { offset ->
                val normX = ((offset.x / width) * 100).toInt().coerceIn(0, 100)
                val normY = ((offset.y / height) * 100).toInt().coerceIn(0, 100)
                "$normX,$normY"
            }
        }
    }

    /**
     * Reconstructs stroke list from compact text format
     */
    fun deserializeSignature(data: String, targetWidth: Float, targetHeight: Float): List<List<Offset>> {
        if (data.isBlank() || targetWidth <= 0f || targetHeight <= 0f) return emptyList()
        return try {
            data.split("N").map { strokeStr ->
                strokeStr.split(";").mapNotNull { pointStr ->
                    val coords = pointStr.split(",")
                    if (coords.size == 2) {
                        val normX = coords[0].toFloatOrNull() ?: 0f
                        val normY = coords[1].toFloatOrNull() ?: 0f
                        Offset((normX / 100f) * targetWidth, (normY / 100f) * targetHeight)
                    } else null
                }
            }.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
