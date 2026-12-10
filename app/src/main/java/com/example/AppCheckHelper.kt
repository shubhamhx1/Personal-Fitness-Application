package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

// App Check contract keys. These strings are defined by the Firebase SDK and
// the runtime harness, so do not rename them.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val APPCHECK_TOKEN_STORE_PREFIX = "com.google.firebase.appcheck.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val HARNESS_DEBUG_TOKEN_KEY = "aistudio_harness_debug_token"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        // 1. Ensure FirebaseApp is initialized
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val debugPrefs = context.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )

        val intentDebugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
        val savedHarnessToken = debugPrefs.getString(HARNESS_DEBUG_TOKEN_KEY, null)

        if (BuildConfig.DEBUG && (!intentDebugToken.isNullOrEmpty() || !savedHarnessToken.isNullOrEmpty())) {
            // 2. AI Studio Emulator / Harness Debug Mode:
            // A valid provisioned debug token was provided via Intent extra (or saved from an earlier launch).
            val activeDebugToken = if (!intentDebugToken.isNullOrEmpty()) intentDebugToken else savedHarnessToken!!
            // CRITICAL: MUST use commit() instead of apply() so the secret is written
            // synchronously before DebugAppCheckProviderFactory reads it.
            debugPrefs.edit()
                .putString(DEBUG_SECRET_KEY, activeDebugToken)
                .putString(HARNESS_DEBUG_TOKEN_KEY, activeDebugToken)
                .commit()

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed with provisioned harness token.")
        } else {
            // 3. Physical Device Install (or Release Build) where no harness debug token was injected:
            // If a previous launch on the phone ran DebugAppCheckProviderFactory without a harness token,
            // it wrote an unprovisioned local random UUID to DEBUG_SECRET_KEY and cached an invalid token.
            // Purge both synchronously before installing RecaptchaAppCheckProviderFactory.
            if (debugPrefs.contains(DEBUG_SECRET_KEY)) {
                debugPrefs.edit()
                    .remove(DEBUG_SECRET_KEY)
                    .commit()
                context.getSharedPreferences(
                    "$APPCHECK_TOKEN_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                ).edit().clear().commit()
                Log.d(TAG, "Cleared stale unprovisioned debug token from device storage.")
            }

            // Look up recaptcha_site_key safely without throwing Resources.NotFoundException
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
                .let { id -> if (id != 0) id else R.string.recaptcha_site_key }

            val siteKey = if (resId != 0) runCatching { context.getString(resId) }.getOrDefault("") else ""
            if (siteKey.isNotBlank()) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed for device attestation.")
            } else {
                Log.e(TAG, "recaptcha_site_key resource string is blank or missing.")
            }
        }
    } catch (e: Exception) {
        // Log explicitly to keep App Check attestation failures visible
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
