package io.github.harishraoyadagiri.openrecipes

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.harishraoyadagiri.openrecipes.ui.OpenRecipesApp
import io.github.harishraoyadagiri.openrecipes.ui.OpenRecipesViewModel
import io.github.harishraoyadagiri.openrecipes.ui.theme.OpenRecipesTheme

class MainActivity : ComponentActivity() {
    private val vm: OpenRecipesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) handleShare(intent)
        setContent {
            OpenRecipesTheme {
                OpenRecipesApp(vm)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShare(intent)
    }

    private fun handleShare(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND || intent.type?.startsWith("text/") != true) return
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        vm.receiveShared(text)
    }
}
