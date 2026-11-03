package com.mise.recipes.ui.screens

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
import com.mise.recipes.ui.MiseViewModel
import com.mise.recipes.ui.RecipesState
import com.mise.recipes.ui.components.DisplayHeadline
import com.mise.recipes.ui.components.EmptyState
import com.mise.recipes.ui.components.MicroLabel
import com.mise.recipes.ui.components.PrimaryButton
import com.mise.recipes.ui.components.RecipeCard
import com.mise.recipes.ui.components.SecondaryButton
import com.mise.recipes.ui.components.SkeletonCard
import com.mise.recipes.ui.components.enter
import com.mise.recipes.ui.theme.Mise
import com.mise.recipes.ui.theme.MiseType

@Composable
fun RecipesScreen(vm: MiseViewModel, onGoToPantry: () -> Unit) {
    val c = Mise.colors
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
                    "Add a few things you have, or share an Instacart list into Mise.",
                ) { PrimaryButton("Add ingredients", onGoToPantry) }
            }
            RecipesState.Loading -> {
                item {
                    Text(
                        "Looking through the recipe library…", style = MiseType.body, color = c.inkMuted,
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
                            style = MiseType.body, color = c.inkMuted,
                            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp).enter(2),
                        )
                    }
                    items(state.suggestions, key = { it.recipe.id }) { s ->
                        RecipeCard(s, onClick = { vm.openRecipe(s.recipe.id) })
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}
