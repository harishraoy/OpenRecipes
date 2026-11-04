package io.github.harishraoyadagiri.openrecipes.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.harishraoyadagiri.openrecipes.ui.components.BottomNav
import io.github.harishraoyadagiri.openrecipes.ui.components.Tab
import io.github.harishraoyadagiri.openrecipes.ui.screens.DetailScreen
import io.github.harishraoyadagiri.openrecipes.ui.screens.ImportSheet
import io.github.harishraoyadagiri.openrecipes.ui.screens.PantryScreen
import io.github.harishraoyadagiri.openrecipes.ui.screens.RecipesScreen
import io.github.harishraoyadagiri.openrecipes.ui.screens.SavedScreen
import io.github.harishraoyadagiri.openrecipes.ui.theme.EaseOutExpo
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppTheme

private val TabIcons = mapOf(
    Tab.Pantry to Icons.Outlined.Home,
    Tab.Recipes to Icons.Outlined.Search,
    Tab.Saved to Icons.Outlined.FavoriteBorder,
)

@Composable
fun OpenRecipesApp(vm: OpenRecipesViewModel) {
    val c = AppTheme.colors
    var tab by rememberSaveable { mutableStateOf(Tab.Pantry) }

    Box(Modifier.fillMaxSize().background(c.ground)) {
        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "tab",
        ) { current ->
            when (current) {
                Tab.Pantry -> PantryScreen(vm, onFindRecipes = { tab = Tab.Recipes })
                Tab.Recipes -> RecipesScreen(vm, onGoToPantry = { tab = Tab.Pantry })
                Tab.Saved -> SavedScreen(vm)
            }
        }

        // Keeps scrolled content from running under the status bar on every tab.
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Column(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(statusTop).background(c.ground))
            Box(Modifier.fillMaxWidth().height(20.dp).background(Brush.verticalGradient(listOf(c.ground, Color.Transparent))))
        }

        BottomNav(
            current = tab,
            icons = TabIcons,
            onSelect = { tab = it },
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 20.dp),
        )

        AnimatedVisibility(
            visible = vm.detailOpen,
            enter = fadeIn(tween(300)) + slideInVertically(tween(400, easing = EaseOutExpo)) { it / 10 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(250)) { it / 12 },
        ) {
            DetailScreen(vm, onBack = vm::closeRecipe)
        }
    }

    ImportSheet(vm)

    BackHandler(enabled = vm.detailOpen) { vm.closeRecipe() }
    BackHandler(enabled = !vm.detailOpen && tab != Tab.Pantry) { tab = Tab.Pantry }
}
