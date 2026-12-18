package com.bagas.gitartrack.logic

import java.security.MessageDigest
import java.security.SecureRandom

/** Hash password dengan SHA-256 + salt acak. Format tersimpan: "saltHex:hashHex". */
object PasswordHasher {

    fun hash(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return toHex(salt) + ":" + toHex(digest(salt, password))
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        return try {
            val salt = hexToBytes(parts[0])
            toHex(digest(salt, password)) == parts[1]
        } catch (e: NumberFormatException) {
            false
        }
    }

    private fun digest(salt: ByteArray, password: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        return md.digest(password.toByteArray(Charsets.UTF_8))
    }

    private fun toHex(bytes: ByteArray): String =
        bytes.joinToString("") { String.format("%02x", it.toInt() and 0xff) }

    private fun hexToBytes(hex: String): ByteArray =
        ByteArray(hex.length / 2) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
}
