package com.plushledger.auth

import com.plushledger.sync.SupabaseClient
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.plushledger.security.PinHasher
import com.plushledger.security.SecureStore

data class UserSession(
    val userId: String,
    val displayName: String,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val phone: String? = null,
    val email: String? = null
)

class SessionStore(private val secureStore: SecureStore) {
    fun ensureVersion2Defaults() {
        if (secureStore.getBoolean("v2_defaults_applied")) return
        secureStore.putBoolean("secure_screen", false)
        secureStore.putBoolean("lock_on_launch", false)
        secureStore.putBoolean("biometric_unlock", false)
        secureStore.putBoolean("v2_defaults_applied", true)
    }

    @Synchronized
    fun currentSession(): UserSession? {
        val userId = secureStore.getString("user_id") ?: return null
        return UserSession(
            userId = userId,
            displayName = secureStore.getString("display_name") ?: "本地账本",
            accessToken = secureStore.getString("access_token"),
            refreshToken = secureStore.getString("refresh_token"),
            phone = secureStore.getString("phone"),
            email = secureStore.getString("email")
        )
    }

    private val refreshLock = Mutex()

    @Synchronized
    fun saveSession(session: UserSession) {
        secureStore.putStrings(mapOf(
            "user_id" to session.userId, "display_name" to session.displayName,
            "access_token" to session.accessToken, "refresh_token" to session.refreshToken,
            "phone" to session.phone, "email" to session.email
        ))
    }

    @Synchronized
    fun replaceIfCurrent(expected: UserSession, replacement: UserSession) {
        val active = currentSession()
        check(active != null && active.userId == expected.userId && replacement.userId == expected.userId &&
            active.accessToken == expected.accessToken && active.refreshToken == expected.refreshToken) {
            "登录已变化，请重试"
        }
        saveSession(replacement)
    }

    // Serialise rotating refresh tokens across profile, auth and sync requests.
    suspend fun renew(previous: UserSession, client: SupabaseClient): String = refreshLock.withLock {
        val current = currentSession() ?: error("请重新登录")
        check(current.userId == previous.userId) { "账号已切换" }
        if (current.accessToken != previous.accessToken) {
            return@withLock current.accessToken ?: error("请重新登录")
        }
        val remote = client.refreshSession(current.refreshToken ?: error("登录已过期，请重新登录"))
        check(remote.userId == current.userId) { "登录身份不一致" }
        replaceIfCurrent(current, current.copy(accessToken = remote.accessToken, refreshToken = remote.refreshToken))
        remote.accessToken
    }

    fun updateDisplayName(displayName: String) {
        secureStore.putString("display_name", displayName)
    }

    fun updateIdentity(email: String?, phone: String?) {
        secureStore.putString("email", email)
        secureStore.putString("phone", phone)
    }

    @Synchronized
    fun clearSession() {
        secureStore.remove("user_id", "display_name", "access_token", "refresh_token", "phone", "email")
    }

    fun hasLocalPassword(username: String): Boolean {
        val key = localCredentialKey(username)
        return secureStore.getString("${key}_salt") != null && secureStore.getString("${key}_hash") != null
    }

    fun saveLocalPassword(username: String, password: String) {
        val key = localCredentialKey(username)
        val record = PinHasher.createPassword(password)
        secureStore.putString("${key}_salt", record.salt)
        secureStore.putString("${key}_hash", record.hash)
    }

    fun verifyLocalPassword(username: String, password: String): Boolean {
        val key = localCredentialKey(username)
        val salt = secureStore.getString("${key}_salt") ?: return false
        val hash = secureStore.getString("${key}_hash") ?: return false
        return PinHasher.verify(password, salt, hash)
    }

    fun hasPin(): Boolean = secureStore.getString("pin_hash") != null && secureStore.getString("pin_salt") != null

    fun setPin(pin: String) {
        val record = PinHasher.create(pin)
        secureStore.putString("pin_salt", record.salt)
        secureStore.putString("pin_hash", record.hash)
    }

    fun verifyPin(pin: String): Boolean {
        val salt = secureStore.getString("pin_salt") ?: return false
        val hash = secureStore.getString("pin_hash") ?: return false
        return PinHasher.verify(pin, salt, hash)
    }

    fun isSecureScreenEnabled(): Boolean = secureStore.getBoolean("secure_screen", false)

    fun setSecureScreenEnabled(enabled: Boolean) {
        secureStore.putBoolean("secure_screen", enabled)
    }

    fun isLockOnLaunchEnabled(): Boolean = secureStore.getBoolean("lock_on_launch", false)

    fun setLockOnLaunchEnabled(enabled: Boolean) {
        secureStore.putBoolean("lock_on_launch", enabled)
    }

    fun isBiometricUnlockEnabled(): Boolean = secureStore.getBoolean("biometric_unlock", false)

    fun setBiometricUnlockEnabled(enabled: Boolean) {
        secureStore.putBoolean("biometric_unlock", enabled)
    }

    fun isDarkModeEnabled(): Boolean = secureStore.getBoolean("dark_mode", false)

    fun setDarkModeEnabled(enabled: Boolean) {
        secureStore.putBoolean("dark_mode", enabled)
    }

    fun themeTone(): String = secureStore.getString("theme_tone") ?: "warm"

    fun setThemeTone(tone: String) {
        secureStore.putString("theme_tone", tone)
    }

    fun areAutomaticUpdatePromptsEnabled(): Boolean = secureStore.getBoolean("automatic_update_prompts", true)

    fun setAutomaticUpdatePromptsEnabled(enabled: Boolean) {
        secureStore.putBoolean("automatic_update_prompts", enabled)
    }

    fun defaultAccountId(userId: String): String? = secureStore.getString("default_account_$userId")

    fun setDefaultAccountId(userId: String, accountId: String) {
        secureStore.putString("default_account_$userId", accountId)
    }

    private fun localCredentialKey(username: String): String =
        PinHasher.stableLocalUserId("credential:${username.trim().lowercase()}")
}
