package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

sealed interface FirebaseInitStatus {
    data object Ready : FirebaseInitStatus
    data class Unavailable(val reason: String) : FirebaseInitStatus
}

fun ensureFirebaseInitialized(context: Context): Boolean {
    val appContext = context.applicationContext ?: context
    return runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty() || FirebaseApp.initializeApp(appContext) != null
    }.onFailure { err ->
        Log.e(TAG, "FirebaseApp initialization check failed", err)
    }.getOrDefault(false)
}

fun checkFirebaseStatus(context: Context): FirebaseInitStatus {
    val appContext = context.applicationContext ?: context
    return try {
        val alreadyInitialized = FirebaseApp.getApps(appContext).isNotEmpty()
        if (!alreadyInitialized) {
            val options = com.google.firebase.FirebaseOptions.fromResource(appContext)
            if (options == null) {
                return FirebaseInitStatus.Unavailable(
                    "Firebase configuration (app/google-services.json) is missing in this APK build. Rebuild the APK from the updated project root."
                )
            }
            val app = FirebaseApp.initializeApp(appContext, options)
            if (app == null) {
                return FirebaseInitStatus.Unavailable("FirebaseApp failed to initialize from bundled options.")
            }
        }
        FirebaseInitStatus.Ready
    } catch (t: Throwable) {
        Log.e(TAG, "FirebaseApp initialization failed", t)
        FirebaseInitStatus.Unavailable("Firebase initialization error: ${t.localizedMessage ?: t::class.java.simpleName}")
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (!ensureFirebaseInitialized(context)) {
            Log.w(TAG, "Skipping App Check setup because default FirebaseApp is not initialized (missing google-services.json?).")
            return
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to initialize Firebase App Check", t)
    }
}
