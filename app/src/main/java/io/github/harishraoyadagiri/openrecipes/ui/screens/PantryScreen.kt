package io.github.harishraoyadagiri.openrecipes.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.harishraoyadagiri.openrecipes.ui.OpenRecipesViewModel
import io.github.harishraoyadagiri.openrecipes.ui.components.ChipState
import io.github.harishraoyadagiri.openrecipes.ui.components.DisplayHeadline
import io.github.harishraoyadagiri.openrecipes.ui.components.GhostButton
import io.github.harishraoyadagiri.openrecipes.ui.components.ImportBadge
import io.github.harishraoyadagiri.openrecipes.ui.components.IngredientChip
import io.github.harishraoyadagiri.openrecipes.ui.components.IngredientInput
import io.github.harishraoyadagiri.openrecipes.ui.components.MicroLabel
import io.github.harishraoyadagiri.openrecipes.ui.components.PrimaryButton
import io.github.harishraoyadagiri.openrecipes.ui.components.enter
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppTheme
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppType

private val QUICK_ADD = listOf(
    "eggs", "onion", "garlic", "rice", "pasta", "chicken", "tomatoes", "potatoes",
    "cheddar cheese", "butter", "milk", "lemon", "spinach", "beef", "carrots", "flour",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantryScreen(vm: OpenRecipesViewModel, onFindRecipes: () -> Unit) {
    val c = AppTheme.colors
    var input by rememberSaveable { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 48.dp, bottom = 220.dp),
        ) {
            item { MicroLabel("01", "Pantry", Modifier.enter(0)) }
            item {
                Spacer(Modifier.height(12.dp))
                DisplayHeadline("What's in", "your kitchen?", Modifier.enter(1))
            }
            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Add what you have. OpenRecipes finds dinners that use the most of it.",
                    style = AppType.body, color = c.inkMuted, modifier = Modifier.enter(2),
                )
            }
            item {
                Column(Modifier.padding(top = 24.dp).enter(3)) {
                    if (vm.pantry.size < 3) {
                        ImportBadge(onClick = vm::openImport)
                        Spacer(Modifier.height(16.dp))
                    }
                    IngredientInput(
                        value = input,
                        onValueChange = { input = it },
                        onSubmit = {
                            vm.addIngredients(input)
                            input = ""
                        },
                    )
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(top = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("In your pantry", style = AppType.headline, color = c.ink, modifier = Modifier.weight(1f))
                    if (vm.pantry.isNotEmpty()) GhostButton("Clear", { confirmClear = true })
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                if (vm.pantry.isEmpty()) {
                    Text(
                        "Nothing here yet. Type an ingredient above, or tap a suggestion below.",
                        style = AppType.bodySm, color = c.inkMuted,
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        vm.pantry.forEach { item ->
                            IngredientChip(item, ChipState.Have, onRemove = { vm.remove(item) })
                        }
                    }
                }
            }
            val quick = QUICK_ADD.filter { it !in vm.pantry }
            if (quick.isNotEmpty()) {
                item {
                    Text("Quick add", style = AppType.headline, color = c.ink, modifier = Modifier.padding(top = 32.dp, bottom = 12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quick.forEach { item ->
                            IngredientChip(item, ChipState.Neutral, onClick = { vm.addIngredients(item) })
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(top = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Count the basics", style = AppType.body, color = c.ink)
                        Text("Salt, pepper, oil and water are treated as on hand.", style = AppType.bodySm, color = c.inkMuted)
                    }
                    Spacer(Modifier.width(16.dp))
                    Switch(
                        checked = vm.assumeStaples,
                        onCheckedChange = vm::updateStaples,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = c.herb, checkedThumbColor = c.onHerb,
                            uncheckedTrackColor = c.surfaceHigh, uncheckedThumbColor = c.inkMuted,
                            uncheckedBorderColor = c.lineStrong,
                        ),
                    )
                }
            }
            item {
                Spacer(Modifier.height(16.dp))
                GhostButton("Paste or import a grocery list", vm::openImport)
            }
        }

        if (vm.pantry.isNotEmpty()) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(200.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, c.ground)))
            )
            PrimaryButton(
                "Find recipes", onFindRecipes,
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp),
            )
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = c.surface,
            title = { Text("Clear your pantry?", style = AppType.headline, color = c.ink) },
            text = { Text("This removes all ${vm.pantry.size} ingredients. Saved recipes stay.", style = AppType.body, color = c.inkMuted) },
            confirmButton = {
                TextButton(onClick = { vm.clearPantry(); confirmClear = false }) {
                    Text("Clear", style = AppType.button, color = c.ink)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Keep", style = AppType.button, color = c.inkMuted)
                }
            },
        )
    }
}
