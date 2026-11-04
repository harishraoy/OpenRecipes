package io.github.harishraoyadagiri.openrecipes.ui.components

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.harishraoyadagiri.openrecipes.data.Suggestion
import io.github.harishraoyadagiri.openrecipes.ui.theme.CardShape
import io.github.harishraoyadagiri.openrecipes.ui.theme.EaseOutExpo
import io.github.harishraoyadagiri.openrecipes.ui.theme.EaseRoll
import io.github.harishraoyadagiri.openrecipes.ui.theme.EaseStandard
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppTheme
import io.github.harishraoyadagiri.openrecipes.ui.theme.AppType
import io.github.harishraoyadagiri.openrecipes.ui.theme.Pill
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/** Entrance: fade + 20dp rise over 800ms, staggered 90ms by reading order. */
@Composable
fun Modifier.enter(index: Int): Modifier {
    val reduce = rememberReduceMotion()
    val progress = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduce) {
            delay(index * 90L)
            progress.animateTo(1f, tween(800, easing = EaseOutExpo))
        }
    }
    val rise = with(LocalDensity.current) { 20.dp.toPx() }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * rise
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val c = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, tween(150, easing = EaseStandard), label = "press")
    val turn by animateFloatAsState(if (pressed) -45f else 0f, tween(500, easing = EaseRoll), label = "arrow")
    Row(
        modifier
            .graphicsLayer {
                scaleX = scale; scaleY = scale
                alpha = if (enabled) 1f else 0.4f
            }
            .shadow(if (c.isDark) 0.dp else 6.dp, Pill)
            .height(48.dp)
            .clip(Pill)
            .background(c.primary)
            .clickable(interaction, ripple(color = c.onPrimary), enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(start = 24.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = AppType.button, color = c.onPrimary)
        Spacer(Modifier.width(16.dp))
        Box(Modifier.size(36.dp).clip(CircleShape).background(c.onPrimary), contentAlignment = Alignment.Center) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = c.primary,
                modifier = Modifier.size(18.dp).rotate(turn),
            )
        }
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val c = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, tween(150, easing = EaseStandard), label = "press")
    Row(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .height(48.dp)
            .clip(Pill)
            .border(1.dp, c.lineStrong, Pill)
            .clickable(interaction, ripple(color = c.ink), role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = c.ink, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = AppType.button, color = c.ink)
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Row(
        modifier
            .clip(Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = AppType.button, color = c.inkMuted)
        Spacer(Modifier.width(2.dp))
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = c.inkMuted, modifier = Modifier.size(18.dp))
    }
}

enum class ChipState { Have, Need, Neutral }

@Composable
fun IngredientChip(
    name: String,
    state: ChipState,
    modifier: Modifier = Modifier,
    detail: String? = null,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    val c = AppTheme.colors
    val bg = when (state) {
        ChipState.Have -> c.herbSoft
        ChipState.Need -> c.emberSoft
        ChipState.Neutral -> c.surfaceHigh
    }
    Row(
        modifier
            .heightIn(min = 36.dp)
            .clip(Pill)
            .background(bg)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(start = 14.dp, end = if (onRemove != null) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state == ChipState.Need) {
            Text("NEED", style = AppType.label.copy(fontSize = 10.sp, letterSpacing = 0.16.em), color = c.ember)
        } else {
            Box(Modifier.size(6.dp).clip(CircleShape).background(if (state == ChipState.Have) c.herb else c.inkMuted))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            name, style = AppType.bodySm.copy(fontWeight = FontWeight.Medium), color = c.ink,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
        )
        if (!detail.isNullOrBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(detail, style = AppType.bodySm, color = c.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (onRemove != null) {
            Spacer(Modifier.width(2.dp))
            Box(
                Modifier.size(32.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Close, contentDescription = "Remove $name", tint = c.inkMuted, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun IngredientInput(value: String, onValueChange: (String) -> Unit, onSubmit: () -> Unit, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(Pill)
            .background(c.surface)
            .border(if (focused) 2.dp else 1.dp, if (focused) c.herb else c.lineStrong, Pill)
            .padding(start = 20.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f).onFocusChanged { focused = it.isFocused },
            singleLine = true,
            textStyle = AppType.body.copy(color = c.ink),
            cursorBrush = SolidColor(c.herb),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text("Add an ingredient, e.g. spinach", style = AppType.body, color = c.inkFaint, maxLines = 1)
                    }
                    inner()
                }
            },
        )
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(c.primary)
                .clickable(role = Role.Button, onClick = onSubmit),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add ingredient", tint = c.onPrimary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun GlassDisc(
    contentDescription: String?,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    rotation: Float = 0f,
    onClick: (() -> Unit)? = null,
) {
    val c = AppTheme.colors
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(c.glass)
            .border(1.dp, c.glassRim, CircleShape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = c.onGlass, modifier = Modifier.size(20.dp).rotate(rotation))
    }
}

@Composable
fun MatchPill(owned: Int, total: Int, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Row(
        modifier.clip(Pill).background(c.glass).border(1.dp, c.glassRim, Pill).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(c.herb))
        Spacer(Modifier.width(8.dp))
        Text(
            if (owned == total) "Ready to cook · all $total on hand" else "$owned of $total in your pantry",
            style = AppType.bodySm.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
            color = c.onGlass,
        )
    }
}

@Composable
fun RecipeCard(suggestion: Suggestion, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    val recipe = suggestion.recipe
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, tween(200, easing = EaseStandard), label = "press")
    val zoom by animateFloatAsState(if (pressed) 1.05f else 1f, tween(700, easing = EaseOutExpo), label = "zoom")
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(4f / 5f)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(if (c.isDark) 12.dp else 6.dp, CardShape)
            .clip(CardShape)
            .background(c.surfaceHigh)
            .clickable(interaction, ripple(color = c.onMedia), role = Role.Button, onClick = onClick),
    ) {
        AsyncImage(
            model = recipe.thumb,
            contentDescription = recipe.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = zoom; scaleY = zoom },
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.35f to Color.Transparent, 1f to c.scrim)))
        GlassDisc(null, Icons.AutoMirrored.Outlined.ArrowForward, Modifier.align(Alignment.TopEnd).padding(16.dp), rotation = -45f)
        Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
            if (recipe.meta.isNotBlank()) {
                Text(recipe.meta.uppercase(), style = AppType.label, color = c.onMedia.copy(alpha = 0.8f))
                Spacer(Modifier.height(8.dp))
            }
            Text(
                recipe.name, style = AppType.title.copy(fontSize = 30.sp, lineHeight = 30.sp), color = c.onMedia,
                maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            MatchPill(suggestion.owned, suggestion.total)
        }
    }
}

@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().aspectRatio(4f / 5f).clip(CardShape).background(AppTheme.colors.surfaceHigh))
}

@Composable
fun MatchMeter(owned: Int, total: Int, label: String, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    val reduce = rememberReduceMotion()
    val progress = remember(owned, total) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(owned, total) {
        if (!reduce) progress.animateTo(1f, tween(1500, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)))
    }
    val fraction = if (total == 0) 0f else owned.toFloat() / total
    Column(modifier.widthIn(max = 280.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${(owned * progress.value).roundToInt()}", style = AppType.stat, color = c.ink)
            Text("/$total", style = AppType.stat, color = c.inkFaint)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).clip(Pill).background(c.line)) {
            Box(Modifier.fillMaxWidth(fraction * progress.value).fillMaxHeight().clip(Pill).background(c.herb))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = AppType.bodySm, color = c.inkMuted)
    }
}

@Composable
fun MicroLabel(index: String, text: String, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(index, style = AppType.label, color = c.inkFaint)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.width(32.dp).height(1.dp).background(c.lineStrong))
        Spacer(Modifier.width(12.dp))
        Text(text.uppercase(), style = AppType.label, color = c.inkFaint)
    }
}

@Composable
fun DisplayHeadline(first: String, accent: String, modifier: Modifier = Modifier, style: TextStyle = AppType.display) {
    val c = AppTheme.colors
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = c.ink)) { append(first) }
            append("\n")
            withStyle(SpanStyle(color = c.inkMuted, fontStyle = FontStyle.Italic)) { append(accent) }
        },
        style = style,
        modifier = modifier,
    )
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(AppTheme.colors.line))
}

@Composable
fun StepList(steps: List<String>, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Column(modifier.widthIn(max = 520.dp)) {
        steps.forEachIndexed { i, step ->
            Row(Modifier.padding(vertical = 20.dp)) {
                Text(
                    "%02d".format(i + 1), style = AppType.label, color = c.inkFaint,
                    modifier = Modifier.width(28.dp).padding(top = 5.dp),
                )
                Spacer(Modifier.width(16.dp))
                Text(step, style = AppType.body, color = c.ink)
            }
            if (i < steps.lastIndex) Hairline()
        }
    }
}

enum class Tab(val label: String) { Pantry("Pantry"), Recipes("Recipes"), Saved("Saved") }

@Composable
fun BottomNav(current: Tab, icons: Map<Tab, ImageVector>, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Row(
        modifier
            .shadow(if (c.isDark) 24.dp else 12.dp, Pill)
            .clip(Pill)
            .background(c.surface)
            .border(1.dp, c.line, Pill)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Tab.entries.forEach { tab ->
            val selected = tab == current
            val bg by animateColorAsState(if (selected) c.primary else Color.Transparent, tween(200, easing = EaseStandard), label = "nav-bg")
            val fg by animateColorAsState(if (selected) c.onPrimary else c.inkMuted, tween(200, easing = EaseStandard), label = "nav-fg")
            Row(
                Modifier
                    .height(44.dp)
                    .clip(Pill)
                    .background(bg)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icons.getValue(tab), contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tab.label, style = AppType.button, color = fg)
            }
        }
    }
}

@Composable
fun ImportBadge(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Row(
        modifier
            .clip(Pill)
            .background(c.surface)
            .border(1.dp, c.line, Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.clip(Pill).background(c.primary).padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text("Share", style = AppType.button.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = c.onPrimary)
        }
        Spacer(Modifier.width(12.dp))
        Text(
            buildAnnotatedString {
                append("Send your ")
                withStyle(SpanStyle(color = c.ink, fontWeight = FontWeight.Medium)) { append("Instacart list") }
                append(" here")
            },
            style = AppType.bodySm,
            color = c.inkMuted,
        )
    }
}

@Composable
fun EmptyState(first: String, accent: String, body: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    val c = AppTheme.colors
    Column(modifier.fillMaxWidth().padding(top = 32.dp)) {
        DisplayHeadline(first, accent, style = AppType.title)
        Spacer(Modifier.height(12.dp))
        Text(body, style = AppType.body, color = c.inkMuted)
        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}
