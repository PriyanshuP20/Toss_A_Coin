package com.littlebridge.tossacoin.utils

import android.content.Context
import android.util.Base64
import android.util.Log
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.IntegrityTokenRequest
import com.google.auth.oauth2.GoogleCredentials
import com.littlebridge.tossacoin.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.InputStream
import java.security.SecureRandom

object PlayIntegrityHelper {
    private const val TAG = "PlayIntegrity"
    private const val SCOPE = "https://www.googleapis.com/auth/playintegrity"

    fun requestAndVerifyIntegrityToken(context: Context) {
        val nonce = generateNonce()

        Log.d(TAG, "Requesting integrity token...")
        val integrityManager = IntegrityManagerFactory.create(context)
        val integrityTokenRequest = IntegrityTokenRequest.builder()
            .setNonce(nonce)
            .build()

        integrityManager.requestIntegrityToken(integrityTokenRequest)
            .addOnSuccessListener { response ->
                val token = response.token()
                Log.d(TAG, "Integrity Token requested successfully.")
                Log.d(TAG, "Encrypted Token: $token")
                
                // MOCK BACKEND: Decode token via Google Play Developer API
                decodeTokenWithGoogleApi(context, token)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to request integrity token", e)
            }
    }

    private fun decodeTokenWithGoogleApi(context: Context, token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 1. Get OAuth Access Token using credentials.json
                Log.d(TAG, "Reading credentials.json to get access token...")
                val credentialsStream: InputStream = context.resources.openRawResource(R.raw.credentials)
                val credentials = GoogleCredentials.fromStream(credentialsStream)
                    .createScoped(listOf(SCOPE))
                
                credentials.refreshIfExpired()
                val accessToken = credentials.accessToken.tokenValue
                
                if (accessToken == null) {
                    Log.e(TAG, "Failed to generate access token from credentials.json")
                    return@launch
                }

                // 2. Make POST request to Play Integrity API
                val packageName = context.packageName
                val url = "https://playintegrity.googleapis.com/v1/$packageName:decodeIntegrityToken"
                
                val jsonBody = """
                    {
                      "integrity_token": "$token"
                    }
                """.trimIndent()
                
                val requestBody = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
                
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .addHeader("Authorization", "Bearer $accessToken")
                    .addHeader("Content-Type", "application/json")
                    .build()

                Log.d(TAG, "Making API request to decode token...")
                val client = OkHttpClient()
                val response = client.newCall(request).execute()
                val responseString = response.body?.string()
                
                if (response.isSuccessful) {
                    Log.d(TAG, "Decoded Integrity Payload:\n$responseString")
                } else {
                    Log.e(TAG, "Failed to decode token. HTTP ${response.code}: $responseString")
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error in mock backend decoding: ${e.message}", e)
                Log.e(TAG, "Did you replace the placeholder in res/raw/credentials.json with your actual Service Account JSON?")
            }
        }
    }

    private fun generateNonce(): String {
        val nonceBytes = ByteArray(32)
        SecureRandom().nextBytes(nonceBytes)
        return Base64.encodeToString(nonceBytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }
}
