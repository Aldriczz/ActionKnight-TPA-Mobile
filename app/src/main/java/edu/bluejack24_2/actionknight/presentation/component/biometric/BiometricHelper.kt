package edu.bluejack24_2.actionknight.presentation.component.biometric

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import java.security.KeyStore
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.util.Base64

class BiometricHelper(
    private val context: Context,
    private val activity: FragmentActivity
) {
    companion object {
        private const val KEY_NAME = "ActionKnightBiometricKey"
        private const val SHARED_PREFS_NAME = "BiometricPrefs"
        private const val ENCRYPTED_DATA_KEY = "encrypted_credentials"
        private const val IV_KEY = "initialization_vector"
        private const val TAG = "BiometricHelper"
    }

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE)

    fun isBiometricAvailable(): BiometricStatus {
        return try {
            val biometricManager = BiometricManager.from(context)
            when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.AVAILABLE
                else -> BiometricStatus.NOT_AVAILABLE
            }
        } catch (e: Exception) {
            BiometricStatus.NOT_AVAILABLE
        }
    }

    fun saveCredentials(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        android.util.Log.d(TAG, "saveCredentials called with email=$email")
        try {
            val cipher = getCipher()
            val secretKey = getOrCreateSecretKey()
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            android.util.Log.d(TAG, "Cipher and key setup successful, showing biometric prompt")

            val biometricPrompt = BiometricPrompt(activity,
                ContextCompat.getMainExecutor(context),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        onError("Authentication failed: $errString")
                    }

                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        android.util.Log.d(TAG, "onAuthenticationSucceeded called")
                        result.cryptoObject?.cipher?.let { authenticatedCipher ->
                            android.util.Log.d(TAG, "Cipher retrieved from cryptoObject")
                            try {
                                val credentials = "$email:$password"
                                android.util.Log.d(TAG, "About to encrypt credentials")
                                val encryptedData = authenticatedCipher.doFinal(credentials.toByteArray())
                                val iv = authenticatedCipher.iv
                                android.util.Log.d(TAG, "Encryption successful, saving to SharedPreferences")

                                sharedPreferences.edit()
                                    .putString(ENCRYPTED_DATA_KEY, Base64.getEncoder().encodeToString(encryptedData))
                                    .putString(IV_KEY, Base64.getEncoder().encodeToString(iv))
                                    .apply()

                                android.util.Log.d(TAG, "Credentials saved successfully")
                                onSuccess()
                            } catch (e: Exception) {
                                android.util.Log.e(TAG, "Exception during encryption/save: ${e.message}")
                                onError("Failed to save credentials")
                            }
                        } ?: run {
                            android.util.Log.e(TAG, "CryptoObject cipher is null")
                            onError("Encryption failed")
                        }
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onError("Authentication failed. Please try again.")
                    }
                }
            )

            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Save Login Credentials")
                .setSubtitle("Use your biometric to securely save your login credentials")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .build()

            biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))

        } catch (e: Exception) {
            onError("Failed to setup biometric authentication")
        }
    }

    fun getCredentials(
        onSuccess: (email: String, password: String) -> Unit,
        onError: (String) -> Unit
    ) {
        android.util.Log.d(TAG, "getCredentials called")
        val encryptedData = sharedPreferences.getString(ENCRYPTED_DATA_KEY, null)
        val ivString = sharedPreferences.getString(IV_KEY, null)

        android.util.Log.d(TAG, "Retrieved data - encrypted: ${encryptedData != null}, iv: ${ivString != null}")

        if (encryptedData == null || ivString == null) {
            android.util.Log.e(TAG, "No saved credentials found")
            onError("No saved credentials found")
            return
        }

        try {
            val cipher = getCipher()
            val secretKey = getOrCreateSecretKey()
            val iv = Base64.getDecoder().decode(ivString)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, IvParameterSpec(iv))

            val biometricPrompt = BiometricPrompt(activity,
                ContextCompat.getMainExecutor(context),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        onError("Authentication failed: $errString")
                    }

                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        result.cryptoObject?.cipher?.let { authenticatedCipher ->
                            try {
                                val encryptedBytes = Base64.getDecoder().decode(encryptedData)
                                val decryptedData = authenticatedCipher.doFinal(encryptedBytes)
                                val credentials = String(decryptedData)

                                val parts = credentials.split(":")
                                if (parts.size == 2) {
                                    onSuccess(parts[0], parts[1])
                                } else {
                                    onError("Invalid saved credentials")
                                }
                            } catch (e: Exception) {
                                onError("Failed to decrypt credentials")
                            }
                        } ?: onError("Decryption failed")
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onError("Authentication failed. Please try again.")
                    }
                }
            )

            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Login")
                .setSubtitle("Use your biometric to login quickly and securely")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .build()

            biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))

        } catch (e: Exception) {
            onError("Failed to setup biometric authentication")
        }
    }

    fun hasStoredCredentials(): Boolean {
        val hasEncrypted = sharedPreferences.contains(ENCRYPTED_DATA_KEY)
        val hasIV = sharedPreferences.contains(IV_KEY)
        android.util.Log.d(TAG, "hasStoredCredentials: encrypted=$hasEncrypted, iv=$hasIV")
        return hasEncrypted && hasIV
    }

    fun clearStoredCredentials() {
        sharedPreferences.edit()
            .remove(ENCRYPTED_DATA_KEY)
            .remove(IV_KEY)
            .apply()
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        if (keyStore.containsAlias(KEY_NAME)) {
            return keyStore.getKey(KEY_NAME, null) as SecretKey
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            KEY_NAME,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return keyGenerator.generateKey()
    }

    private fun getCipher(): Cipher {
        return Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/" +
                KeyProperties.BLOCK_MODE_CBC + "/" +
                KeyProperties.ENCRYPTION_PADDING_PKCS7)
    }
}

enum class BiometricStatus {
    AVAILABLE,
    NOT_AVAILABLE
}
