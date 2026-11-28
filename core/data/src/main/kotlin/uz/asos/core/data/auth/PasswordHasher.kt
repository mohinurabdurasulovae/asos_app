/*
 * PasswordHasher.kt
 * Module: :core:data   ·   Work package: WP-11
 *
 * PBKDF2-HMAC-SHA256 for the local accounts. Pure JVM (javax.crypto), so it works in unit tests.
 *
 *  - hash():          what LocalAccountStore keeps (random salt per account)
 *  - serverSubject(): the `subject` sent to POST /v1/auth/oauth. It is derived from login AND
 *                     password, so the server account can only be reached by someone who knows
 *                     both. The same login + password gives the same subject on every device.
 */
package uz.asos.core.data.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal object PasswordHasher {

    const val ITERATIONS = 60_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val SUBJECT_PREFIX = "asos-login:"

    private val random = SecureRandom()
    private val encoder = Base64.getEncoder()
    private val decoder = Base64.getDecoder()

    fun newSalt(): String = ByteArray(SALT_BYTES).also(random::nextBytes).let(encoder::encodeToString)

    fun hash(password: String, salt: String, iterations: Int = ITERATIONS): String =
        encoder.encodeToString(pbkdf2(password, decoder.decode(salt), iterations))

    /** Constant-time comparison. */
    fun matches(password: String, salt: String, iterations: Int, expectedHash: String): Boolean {
        val expected = runCatching { decoder.decode(expectedHash) }.getOrNull() ?: return false
        val saltBytes = runCatching { decoder.decode(salt) }.getOrNull() ?: return false
        return MessageDigest.isEqual(pbkdf2(password, saltBytes, iterations), expected)
    }

    fun serverSubject(login: String, password: String): String {
        val key = pbkdf2(password, "asos-subject:$login".toByteArray(Charsets.UTF_8), ITERATIONS)
        return SUBJECT_PREFIX + key.joinToString("") { "%02x".format(it) }
    }

    private fun pbkdf2(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
