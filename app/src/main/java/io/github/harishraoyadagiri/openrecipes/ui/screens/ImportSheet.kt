package io.github.harishraoyadagiri.openrecipes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.harishraoyadagiri.openrecipes.ui.Instacart
import io.github.harishraoyadagiri.openrecipes.ui.OpenRecipesViewModel
import io.github.harishraoyadagiri.openrecipes.ui.components.ChipState
import io.github.harishraoyadagiri.openrecipes.ui.components.DisplayHeadline
import io.github.harishraoyadagiri.openrecipes.ui.components.GhostButton
import io.github.harishraoyadagiri.openrecipes.ui.components.IngredientChip
import io.github.harishraoyadagiri.openrecipes.ui.components.MicroLabel
import io.github.harishraoyadagiri.openrecipes.ui.components.PrimaryButton
import io.github.harishraoyadagiri.openrecipes.ui.components.SecondaryButton
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppTheme
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppType
import io.github.harishraoyadagiri.openrecipes.ui.theme.Pill

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ImportSheet(vm: OpenRecipesViewModel) {
    val draft = vm.importDraft ?: return
    val c = AppTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember(draft.raw) { mutableStateOf(draft.raw) }
    val box = RoundedCornerShape(16.dp)

    ModalBottomSheet(
        onDismissRequest = vm::dismissImport,
        sheetState = sheetState,
        containerColor = c.surface,
        contentColor = c.ink,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        dragHandle = { Box(Modifier.padding(top = 12.dp).size(36.dp, 4.dp).clip(Pill).background(c.lineStrong)) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp),
        ) {
            Spacer(Modifier.height(20.dp))
            MicroLabel("+", "Import")
            Spacer(Modifier.height(12.dp))
            DisplayHeadline("Add from", "a list.", style = AppType.title)
            Spacer(Modifier.height(12.dp))
            Text(
                "In Instacart, open your list or cart and tap Share, then pick OpenRecipes. Or paste any grocery list below.",
                style = AppType.body, color = c.inkMuted,
            )
            Spacer(Modifier.height(16.dp))
            SecondaryButton("Open Instacart", { Instacart.openApp(context) }, icon = Icons.Outlined.ShoppingCart)
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.fillMaxWidth().heightIn(min = 120.dp).clip(box).background(c.ground)
                    .border(1.dp, c.lineStrong, box).padding(16.dp)
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    textStyle = AppType.body.copy(color = c.ink),
                    cursorBrush = SolidColor(c.herb),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (text.isEmpty()) Text("eggs, 2 lb chicken thighs, spinach…", style = AppType.body, color = c.inkFaint)
                        inner()
                    },
                )
            }
            Spacer(Modifier.height(4.dp))
            GhostButton("Read list", { vm.readImportText(text) })
            if (draft.linkOnly) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "That share only had a link, not the items. In Instacart, copy the item names and paste them above.",
                    style = AppType.bodySm, color = c.inkMuted,
                )
            } else if (draft.raw.isNotBlank() && draft.items.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("No new ingredients found in that text.", style = AppType.bodySm, color = c.inkMuted)
            }
            if (draft.items.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("FOUND ${draft.items.size} · TAP TO SKIP ONE", style = AppType.label, color = c.inkFaint)
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    draft.items.forEach { item ->
                        IngredientChip(
                            item,
                            if (item in draft.selected) ChipState.Have else ChipState.Neutral,
                            onClick = { vm.toggleImportItem(item) },
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton(
                    "Add ${draft.selected.size} to pantry", vm::confirmImport,
                    enabled = draft.selected.isNotEmpty(),
                )
            }
        }
    }
}
