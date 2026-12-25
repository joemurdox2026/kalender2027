package com.joemurdox2026.kalender2027.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import com.joemurdox2026.kalender2027.R

object SafeUrlHelper {

    fun isSafeHttpsUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        return try {
            val uri = java.net.URI(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun sanitizeHttpsUrl(rawUrl: String?): String? {
        if (!isSafeHttpsUrl(rawUrl)) return null
        return rawUrl?.trim()
    }

    fun openSafeUrl(context: Context, rawUrl: String?) {
        val safeUrl = sanitizeHttpsUrl(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(
                context,
                "Tautan tidak aman atau tidak valid (hanya HTTPS yang diizinkan).",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val uri = Uri.parse(safeUrl)
        try {
            val navyColor = ContextCompat.getColor(context, R.color.navy_primary)
            val colorScheme = CustomTabColorSchemeParams.Builder()
                .setToolbarColor(navyColor)
                .setNavigationBarColor(navyColor)
                .build()
            val customTabsIntent = CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colorScheme)
                .setShowTitle(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                .build()
            customTabsIntent.launchUrl(context, uri)
        } catch (_: Exception) {
            try {
                val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                }
                context.startActivity(fallback)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Tidak dapat membuka browser untuk tautan ini.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
