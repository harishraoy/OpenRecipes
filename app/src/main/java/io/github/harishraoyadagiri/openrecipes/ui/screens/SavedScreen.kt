package io.github.harishraoyadagiri.openrecipes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.harishraoyadagiri.openrecipes.ui.OpenRecipesViewModel
import io.github.harishraoyadagiri.openrecipes.ui.components.DisplayHeadline
import io.github.harishraoyadagiri.openrecipes.ui.components.EmptyState
import io.github.harishraoyadagiri.openrecipes.ui.components.Hairline
import io.github.harishraoyadagiri.openrecipes.ui.components.MicroLabel
import io.github.harishraoyadagiri.openrecipes.ui.components.enter
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppTheme
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppType
import io.github.harishraoyadagiri.openrecipes.ui.theme.TileShape

@Composable
fun SavedScreen(vm: OpenRecipesViewModel) {
    val c = AppTheme.colors
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 48.dp, bottom = 140.dp),
    ) {
        item { MicroLabel("03", "Saved", Modifier.enter(0)) }
        item {
            Spacer(Modifier.height(12.dp))
            DisplayHeadline("Kept for", "later.", Modifier.enter(1))
            Spacer(Modifier.height(16.dp))
        }
        if (vm.saved.isEmpty()) {
            item { EmptyState("Nothing saved", "yet.", "Tap the heart on any recipe to keep it here.") }
        } else {
            itemsIndexed(vm.saved, key = { _, s -> s.id }) { i, s ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(TileShape)
                        .clickable(role = Role.Button) { vm.openRecipe(s.id) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = s.thumb, contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(72.dp).clip(TileShape).background(c.surfaceHigh),
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        if (s.meta.isNotBlank()) {
                            Text(s.meta.uppercase(), style = AppType.label, color = c.inkFaint)
                            Spacer(Modifier.height(4.dp))
                        }
                        Text(
                            s.name, style = AppType.title.copy(fontSize = 22.sp, lineHeight = 24.sp), color = c.ink,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = c.inkFaint)
                }
                if (i < vm.saved.lastIndex) Hairline()
            }
        }
    }
}
