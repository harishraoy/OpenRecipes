package com.mise.recipes.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mise.recipes.data.Matching
import com.mise.recipes.data.Recipe
import com.mise.recipes.ui.Instacart
import com.mise.recipes.ui.MiseViewModel
import com.mise.recipes.ui.components.ChipState
import com.mise.recipes.ui.components.EmptyState
import com.mise.recipes.ui.components.GhostButton
import com.mise.recipes.ui.components.GlassDisc
import com.mise.recipes.ui.components.IngredientChip
import com.mise.recipes.ui.components.MatchMeter
import com.mise.recipes.ui.components.SecondaryButton
import com.mise.recipes.ui.components.StepList
import com.mise.recipes.ui.components.rememberReduceMotion
import com.mise.recipes.ui.theme.EaseOutExpo
import com.mise.recipes.ui.theme.Mise
import com.mise.recipes.ui.theme.MiseType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(vm: MiseViewModel, onBack: () -> Unit) {
    val c = Mise.colors
    val context = LocalContext.current
    val state = vm.detail
    val recipe = state?.recipe
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val listState = rememberLazyListState()
    val pastHero by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val topFade by animateFloatAsState(if (pastHero) 1f else 0f, tween(250), label = "top-fade")

    Box(Modifier.fillMaxSize().background(c.ground)) {
        if (recipe == null) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().height(460.dp).background(c.surfaceHigh))
                if (state?.error != null) {
                    EmptyState("Not quite", "ready.", state.error, Modifier.padding(horizontal = 20.dp)) {
                        SecondaryButton("Try again", { vm.openRecipe(state.id) })
                    }
                }
            }
        } else {
            val suggestion = remember(recipe, vm.pantry, vm.assumeStaples) { Matching.score(recipe, vm.pantry, vm.assumeStaples) }
            val steps = remember(recipe) { Matching.splitSteps(recipe.instructions) }
            LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(bottom = bottom + 48.dp)) {
                item { Hero(recipe) }
                item {
                    MatchMeter(
                        suggestion.owned, suggestion.total,
                        if (suggestion.need.isEmpty()) "everything on hand, ready to cook" else "ingredients in your pantry",
                        Modifier.padding(start = 20.dp, end = 20.dp, top = 32.dp),
                    )
                }
                item {
                    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 40.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Ingredients", style = MiseType.headline, color = c.ink, modifier = Modifier.weight(1f))
                            if (suggestion.need.isNotEmpty()) {
                                Text("${suggestion.need.size} TO BUY", style = MiseType.label, color = c.ember)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            suggestion.have.forEach { IngredientChip(it.name, ChipState.Have, detail = it.measure) }
                            suggestion.need.forEach { line ->
                                IngredientChip(
                                    line.name, ChipState.Need, detail = line.measure,
                                    onClick = { Instacart.search(context, line.name) },
                                )
                            }
                        }
                        if (suggestion.need.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text("Tap a missing item to find it on Instacart.", style = MiseType.bodySm, color = c.inkMuted)
                            Spacer(Modifier.height(16.dp))
                            SecondaryButton(
                                "Copy shopping list",
                                { Instacart.copyList(context, suggestion.need.map { it.name }) },
                                icon = Icons.Outlined.ShoppingCart,
                            )
                        }
                    }
                }
                if (steps.isNotEmpty()) {
                    item {
                        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 40.dp)) {
                            Text("Method", style = MiseType.headline, color = c.ink)
                            Spacer(Modifier.height(4.dp))
                            StepList(steps)
                        }
                    }
                }
                item {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                        recipe.youtube?.let { url -> GhostButton("Watch the video", { Instacart.openUrl(context, url) }) }
                        recipe.source?.let { url -> GhostButton("Original recipe", { Instacart.openUrl(context, url) }) }
                    }
                }
            }
        }

        Box(
            Modifier.fillMaxWidth().height(top + 96.dp).graphicsLayer { alpha = topFade }
                .background(Brush.verticalGradient(0f to c.ground, 0.7f to c.ground.copy(alpha = 0.85f), 1f to Color.Transparent))
        )
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GlassDisc("Back", Icons.AutoMirrored.Outlined.ArrowBack, onClick = onBack)
            if (recipe != null) {
                val saved = vm.isSaved(recipe.id)
                GlassDisc(
                    if (saved) "Remove from saved" else "Save recipe",
                    if (saved) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                    onClick = { vm.toggleSave(recipe) },
                )
            }
        }
    }
}

@Composable
private fun Hero(recipe: Recipe) {
    val c = Mise.colors
    val reduce = rememberReduceMotion()
    val settle = remember(recipe.id) { Animatable(if (reduce) 1f else 1.06f) }
    LaunchedEffect(recipe.id) { if (!reduce) settle.animateTo(1f, tween(1800, easing = EaseOutExpo)) }
    Box(Modifier.fillMaxWidth().height(460.dp).background(c.surfaceHigh)) {
        AsyncImage(
            model = recipe.thumb,
            contentDescription = recipe.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = settle.value; scaleY = settle.value },
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0x66050505), 0.22f to Color.Transparent)))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.35f to Color.Transparent, 1f to c.scrim)))
        Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
            if (recipe.meta.isNotBlank()) {
                Text(recipe.meta.uppercase(), style = MiseType.label, color = c.onMedia.copy(alpha = 0.8f))
                Spacer(Modifier.height(8.dp))
            }
            Text(recipe.name, style = MiseType.title.copy(fontSize = 38.sp, lineHeight = 38.sp), color = c.onMedia)
        }
    }
}
