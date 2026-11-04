package io.github.harishraoyadagiri.openrecipes.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.harishraoyadagiri.openrecipes.ui.OpenRecipesViewModel
import io.github.harishraoyadagiri.openrecipes.ui.RecipesState
import io.github.harishraoyadagiri.openrecipes.ui.components.DisplayHeadline
import io.github.harishraoyadagiri.openrecipes.ui.components.EmptyState
import io.github.harishraoyadagiri.openrecipes.ui.components.MicroLabel
import io.github.harishraoyadagiri.openrecipes.ui.components.PrimaryButton
import io.github.harishraoyadagiri.openrecipes.ui.components.RecipeCard
import io.github.harishraoyadagiri.openrecipes.ui.components.SecondaryButton
import io.github.harishraoyadagiri.openrecipes.ui.components.SkeletonCard
import io.github.harishraoyadagiri.openrecipes.ui.components.enter
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppTheme
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppType

@Composable
fun RecipesScreen(vm: OpenRecipesViewModel, onGoToPantry: () -> Unit) {
    val c = AppTheme.colors
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LaunchedEffect(vm.pantry, vm.assumeStaples) { vm.findRecipes() }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 48.dp, bottom = 140.dp),
    ) {
        item { MicroLabel("02", "Recipes", Modifier.enter(0)) }
        item {
            Spacer(Modifier.height(12.dp))
            DisplayHeadline("Dinner from", "what's here.", Modifier.enter(1))
        }
        when (val state = vm.recipes) {
            RecipesState.Idle -> item {
                EmptyState(
                    "Your pantry", "is empty.",
                    "Add a few things you have, or share an Instacart list into OpenRecipes.",
                ) { PrimaryButton("Add ingredients", onGoToPantry) }
            }
            RecipesState.Loading -> {
                item {
                    Text(
                        "Looking through the recipe library…", style = AppType.body, color = c.inkMuted,
                        modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
                    )
                }
                items(3) {
                    SkeletonCard()
                    Spacer(Modifier.height(24.dp))
                }
            }
            is RecipesState.Error -> item {
                EmptyState("Couldn't reach", "the kitchen.", state.message) {
                    SecondaryButton("Try again", { vm.findRecipes(force = true) })
                }
            }
            is RecipesState.Ready -> {
                if (state.suggestions.isEmpty()) {
                    item {
                        EmptyState(
                            "No recipes", "match yet.",
                            "Try adding a protein or a staple like rice, pasta or eggs.",
                        ) { PrimaryButton("Add ingredients", onGoToPantry) }
                    }
                } else {
                    item {
                        val ready = state.suggestions.count { it.need.isEmpty() }
                        val summary = buildString {
                            append("${state.suggestions.size} recipes")
                            if (ready > 0) append(" · $ready ready to cook")
                        }
                        Text(
                            "Sorted by how much of each one you already have. $summary.",
                            style = AppType.body, color = c.inkMuted,
                            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp).enter(2),
                        )
                    }
                    items(state.suggestions, key = { it.recipe.id }) { s ->
                        RecipeCard(s, onClick = { vm.openRecipe(s.recipe.id) })
                        Spacer(Modifier.height(24.dp))
                    }
                    item {
                        Text(
                            "Recipes and photos from TheMealDB.",
                            style = AppType.bodySm, color = c.inkFaint,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
