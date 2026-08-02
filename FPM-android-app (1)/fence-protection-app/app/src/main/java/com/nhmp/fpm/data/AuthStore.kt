package com.nhmp.fpm.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Local, per-device officer authentication (FPM.md §3).
 * Officer ID + passcode, salted SHA-256, no data ever leaves the device.
 */
private val Context.authDataStore by preferencesDataStore(name = "fpm_auth")

class AuthStore(private val context: Context) {

    private object K {
        val OFFICER_ID = stringPreferencesKey("officer_id")
        val PASS_HASH = stringPreferencesKey("pass_hash")
        val SALT = stringPreferencesKey("salt")
        val LOGGED_IN = booleanPreferencesKey("logged_in")
    }

    val session: Flow<AuthSession> = context.authDataStore.data.map { p ->
        val id = p[K.OFFICER_ID]
        AuthSession(onboarded = id != null, loggedIn = id != null && p[K.LOGGED_IN] == true, officerId = id)
    }

    suspend fun currentOfficerId(): String? =
        context.authDataStore.data.first()[K.OFFICER_ID]

    suspend fun isLoggedIn(): Boolean {
        val p = context.authDataStore.data.first()
        return p[K.OFFICER_ID] != null && p[K.LOGGED_IN] == true
    }

    suspend fun createAccount(officerId: String, passcode: String) {
        val salt = randomSalt()
        context.authDataStore.edit { p ->
            p[K.OFFICER_ID] = officerId.trim()
            p[K.SALT] = salt
            p[K.PASS_HASH] = sha256(salt + passcode)
            p[K.LOGGED_IN] = true
        }
    }

    suspend fun login(officerId: String, passcode: String): Boolean {
        val p = context.authDataStore.data.first()
        val storedId = p[K.OFFICER_ID] ?: return false
        val salt = p[K.SALT] ?: return false
        val hash = p[K.PASS_HASH] ?: return false
        val ok = storedId.equals(officerId.trim(), ignoreCase = true) && hash == sha256(salt + passcode)
        if (ok) context.authDataStore.edit { it[K.LOGGED_IN] = true }
        return ok
    }

    suspend fun logout() {
        context.authDataStore.edit { it[K.LOGGED_IN] = false }
    }

    private fun randomSalt(): String {
        val bytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
