package com.spendingbuddy.app.ui.system

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.LocalIndication
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendingbuddy.app.ui.LocalPennyTokens
import com.spendingbuddy.app.ui.LocalReducedMotion
import com.spendingbuddy.app.ui.PennyMotion
import com.spendingbuddy.app.ui.PennyShapes

enum class PennyButtonVariant { Primary, Secondary, Tertiary, Destructive }
enum class PennyButtonSize(val height: androidx.compose.ui.unit.Dp) { Large(56.dp), Medium(48.dp), Small(36.dp) }

@Composable
fun PennyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: PennyButtonVariant = PennyButtonVariant.Primary,
    size: PennyButtonSize = PennyButtonSize.Medium,
    enabled: Boolean = true,
    haptics: Boolean = true,
    leadingIcon: ImageVector? = null,
    content: @Composable RowScope.() -> Unit
) {
    val t = LocalPennyTokens.current
    val view = LocalView.current
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) .97f else 1f, PennyMotion.snappy(reduced), label = "buttonScale")
    LaunchedEffect(pressed, enabled) { if (pressed && enabled) PennyHaptics.perform(view, PennyHaptic.Tick, haptics) }
    val fill = when (variant) {
        PennyButtonVariant.Primary -> t.accent
        PennyButtonVariant.Secondary, PennyButtonVariant.Destructive -> t.surface2
        PennyButtonVariant.Tertiary -> Color.Transparent
    }
    val ink = when (variant) {
        PennyButtonVariant.Primary -> t.onAccent
        PennyButtonVariant.Tertiary -> t.accent
        PennyButtonVariant.Destructive -> t.danger
        PennyButtonVariant.Secondary -> t.text
    }
    Box(
        modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape).clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            Modifier.height(size.height).fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(CircleShape).background(fill.copy(alpha = if (enabled) 1f else .4f))
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides ink.copy(alpha = if (enabled) 1f else .4f)) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                    if (leadingIcon != null) {
                        Icon(leadingIcon, null, Modifier.size(20.dp))
                        Spacer(Modifier.width(PennySpacing.Space2))
                    }
                    content()
                }
            }
        }
    }
}

@Composable
fun PennyCard(modifier: Modifier = Modifier, raised: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val t = LocalPennyTokens.current
    Column(
        modifier.clip(PennyShapes.Lg).background(t.surface)
            .then(if (t.dark) Modifier.border(1.dp, t.border, PennyShapes.Lg) else Modifier)
            .padding(if (raised) PennySpacing.Space5 else PennySpacing.Space4),
        content = content
    )
}

@Composable
fun PennyRow(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    onClick: (() -> Unit)? = null
) {
    val t = LocalPennyTokens.current
    Row(
        modifier.defaultMinSize(minHeight = if (detail.isBlank()) 64.dp else 72.dp)
            .clip(PennyShapes.Md).background(t.surface)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = PennySpacing.Space4, vertical = PennySpacing.Space3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) { Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { leading() }; Spacer(Modifier.width(PennySpacing.Space3)) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = t.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodyMedium, color = t.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        trailing()
    }
}

@Composable
fun PennyChip(text: String, selected: Boolean, modifier: Modifier = Modifier, tint: Color? = null, haptics: Boolean = true, enabled: Boolean = true, onClick: () -> Unit) {
    val t = LocalPennyTokens.current
    val view = LocalView.current
    val color = tint ?: t.accent
    Row(
        modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).padding(vertical = 6.dp)
            .clip(PennyShapes.Sm)
            .background(if (selected) color.copy(alpha = .14f) else t.surface2)
            .selectable(selected = selected, enabled = enabled, role = Role.Checkbox) {
                PennyHaptics.perform(view, PennyHaptic.Tick, haptics)
                onClick()
            }.padding(horizontal = PennySpacing.Space3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) color else t.text)
        if (selected) { Spacer(Modifier.width(PennySpacing.Space1)); Icon(Icons.Rounded.Check, null, tint = color, modifier = Modifier.size(16.dp)) }
    }
}

@Composable
fun PennySegmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, haptics: Boolean = true) {
    val t = LocalPennyTokens.current
    val view = LocalView.current
    val reduced = LocalReducedMotion.current
    BoxWithConstraints(modifier.height(48.dp).clip(CircleShape).background(t.surface2).selectableGroup()) {
        val width = maxWidth / options.size
        val x by animateDpAsState(width * selected, PennyMotion.snappy(reduced), label = "segmentThumb")
        Box(Modifier.offset(x = x).width(width).fillMaxHeight().padding(3.dp).clip(CircleShape).background(t.surface))
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { index, value ->
                Box(Modifier.weight(1f).fillMaxHeight().selectable(selected == index, role = Role.RadioButton) {
                    if (selected != index) {
                        PennyHaptics.perform(view, PennyHaptic.Tick, haptics)
                        onSelect(index)
                    }
                }, contentAlignment = Alignment.Center) {
                    Text(value, style = MaterialTheme.typography.labelLarge, color = if (selected == index) t.text else t.muted)
                }
            }
        }
    }
}

@Composable
fun PennyField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, error: String? = null) {
    val t = LocalPennyTokens.current
    var focused by remember { mutableStateOf(false) }
    Column(modifier) {
        BasicTextField(
            value, onValueChange,
            Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(PennyShapes.Md)
                .background(t.surface2).then(if (focused) Modifier.border(2.dp, t.accent, PennyShapes.Md) else Modifier)
                .padding(horizontal = PennySpacing.Space4, vertical = PennySpacing.Space2)
                .onFocusChanged { focused = it.isFocused },
            enabled = enabled, singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = t.text),
            cursorBrush = SolidColor(t.accent),
            decorationBox = { inner ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center) {
                    if (focused || value.isNotEmpty()) Text(label, style = MaterialTheme.typography.bodySmall, color = t.muted)
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && !focused) Text(label, style = MaterialTheme.typography.bodyLarge, color = t.muted)
                        inner()
                    }
                }
            }
        )
        if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = t.danger, modifier = Modifier.padding(start = PennySpacing.Space4, top = PennySpacing.Space1))
    }
}

@Composable
fun PennyRings(
    today: Float,
    week: Float,
    calm: Float,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 132.dp,
    stroke: androidx.compose.ui.unit.Dp = 13.dp,
    overLimit: Boolean = false
) {
    val t = LocalPennyTokens.current
    val reduced = LocalReducedMotion.current
    val values = listOf(today, week, calm)
    val colors = listOf(t.accent, t.ringWeek, t.ringCalm)
    val levels = values.mapIndexed { i, value ->
        val animated by animateFloatAsState(value.coerceAtLeast(0f), if (reduced) snap() else tween(900, delayMillis = i * 60), label = "ring$i")
        animated
    }
    Canvas(modifier.size(size).clearAndSetSemantics { this.contentDescription = contentDescription }) {
        val strokePx = stroke.toPx()
        val gap = strokePx * .42f
        val outerRadius = this.size.minDimension / 2f - strokePx / 2f
        values.indices.forEach { i ->
            val width = strokePx
            val radius = outerRadius - i * (strokePx + gap)
            val arcSize = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
            val topLeft = androidx.compose.ui.geometry.Offset(center.x - radius, center.y - radius)
            val color = if (i == 0 && overLimit) t.danger else colors[i]
            val style = Stroke(width, cap = StrokeCap.Round)
            drawArc(color.copy(alpha = .18f), -90f, 360f, false, topLeft, arcSize, style = style)
            val level = levels[i]
            if (level > 0f) drawArc(color, -90f, 360f * level.coerceAtMost(1f), false, topLeft, arcSize, style = style)
            if (level > 1f) {
                val second = (level - 1f).coerceAtMost(1f)
                val secondStyle = if (i == 0 && overLimit) Stroke(width, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))) else style
                drawArc(lerp(color, Color.Black, .28f), -90f, 360f * second, false, topLeft, arcSize, style = secondStyle)
            }
        }
    }
}

@Composable
fun RollingNumber(value: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.displayMedium, color: Color = LocalPennyTokens.current.text) {
    val reduced = LocalReducedMotion.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        value.forEachIndexed { index, digit ->
            key(index) {
                AnimatedContent(digit, transitionSpec = {
                    if (reduced) androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                    else (slideInVertically(tween(350, delayMillis = (value.length - index - 1) * 25)) { it } togetherWith slideOutVertically(tween(250)) { -it })
                }, label = "rollingNumber") {
                    Text(it.toString(), style = style.copy(fontFeatureSettings = "tnum"), color = color)
                }
            }
        }
    }
}

data class PennyNavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun PennyNavBar(items: List<PennyNavItem>, selectedRoute: String?, onSelect: (String) -> Unit, modifier: Modifier = Modifier, haptics: Boolean = true) {
    val t = LocalPennyTokens.current
    val view = LocalView.current
    val reduced = LocalReducedMotion.current
    val large = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.4f
    val index = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    BoxWithConstraints(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 6.dp)) {
        val width = maxWidth / items.size
        val x by animateDpAsState(width * index + 4.dp, PennyMotion.smooth(reduced), label = "navIndicator")
        Row(Modifier.fillMaxWidth().height(if (large) 80.dp else 64.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(t.surface).border(1.dp, t.border, CircleShape).selectableGroup()) {
            items.forEachIndexed { i, item ->
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .then(if (i == index) Modifier.background(t.accent.copy(alpha = .14f), CircleShape) else Modifier)
                        .selectable(i == index, role = Role.Tab) {
                            if (i != index) { PennyHaptics.perform(view, PennyHaptic.Tick, haptics); onSelect(item.route) }
                        }.padding(vertical = if (large) 6.dp else 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    Icon(item.icon, item.label, tint = if (i == index) t.accent else t.muted, modifier = Modifier.size(22.dp))
                    Text(item.label, style = if (large) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelMedium, color = if (i == index) t.text else t.muted, maxLines = 1)
                }
            }
        }
        Box(Modifier.offset(x = x).width(width - 8.dp).height(2.dp).align(Alignment.TopStart).background(t.accent, CircleShape))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PennyTray(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val t = LocalPennyTokens.current
    val reduced = LocalReducedMotion.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { dismissEnabled || it != SheetValue.Hidden }
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss, modifier = modifier,
        dragHandle = null, containerColor = Color.Transparent, tonalElevation = 0.dp,
        shape = androidx.compose.ui.graphics.RectangleShape,
        contentWindowInsets = { WindowInsets(0.dp) },
        sheetState = sheetState
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp).navigationBarsPadding()) {
            Column(
                Modifier.fillMaxWidth().clip(PennyShapes.Xl).background(t.surface)
                    .then(if (t.dark) Modifier.border(1.dp, t.border, PennyShapes.Xl) else Modifier)
                    .animateContentSize(PennyMotion.smooth(reduced))
            ) {
                Box(Modifier.fillMaxWidth().padding(top = PennySpacing.Space3, bottom = PennySpacing.Space2), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(width = 36.dp, height = 4.dp).clip(CircleShape).background(t.muted.copy(alpha = .45f)))
                }
                Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = PennySpacing.Space5, vertical = PennySpacing.Space2), content = content)
            }
        }
    }
}
