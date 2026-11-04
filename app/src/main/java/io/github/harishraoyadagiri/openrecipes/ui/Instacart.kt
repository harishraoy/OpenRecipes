package io.github.harishraoyadagiri.openrecipes.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast

/**
 * Instacart has no public API for reading a shopper's cart, so OpenRecipes talks to it the Android way:
 * lists come in through the share sheet, and missing items go out as Instacart search links.
 */
object Instacart {
    private const val PACKAGE = "com.instacart.client"

    fun openApp(context: Context) {
        val launch = context.packageManager.getLaunchIntentForPackage(PACKAGE)
            ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instacart.com/"))
        start(context, launch)
    }

    fun search(context: Context, item: String) {
        start(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instacart.com/store/s?k=" + Uri.encode(item))))
    }

    fun copyList(context: Context, items: List<String>) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("Shopping list", items.joinToString("\n")))
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, "Shopping list copied", Toast.LENGTH_SHORT).show()
    }

    fun openUrl(context: Context, url: String) = start(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    private fun start(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No app can open that link", Toast.LENGTH_SHORT).show()
        }
    }
}
