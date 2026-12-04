@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.github.kr328.clash.glass

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.view.WindowCompat
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.service.model.Profile
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDark
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLight

private data class Palette(
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val title: Color,
    val muted: Color,
    val border: Color,
    val accent: Color,
    val soft: Color,
    val good: Color,
)
private val Light = Palette(false, Color(0xFFF6F8FC), Color(0xFFEEF4FF), Color(0xFF18232F), Color(0xFF7B8794), Color(0xFFD8E1ED), Color(0xFF086D9D), Color(0xFFD4E8FF), Color(0xFF549682))
private val Dark = Palette(true, Color(0xFF10151E), Color(0xFF1B2635), Color(0xFFE6EDF6), Color(0xFF98A8BB), Color(0xFF344355), Color(0xFF86CCF6), Color(0xFF263F56), Color(0xFF80C7AD))
private val LocalPalette = staticCompositionLocalOf { Light }
private val LocalMaterial = staticCompositionLocalOf { false }

@Composable
fun GlassApp(state: GlassState, dispatch: (GlassAction) -> Unit) {
    val dark = when (state.theme) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    val p = if (dark) Dark else Light
    val context = LocalContext.current
    SideEffect {
        (context as? Activity)?.window?.let {
            it.statusBarColor = android.graphics.Color.TRANSPARENT
            it.navigationBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(it, it.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    val materialColors = if (dark) darkColorScheme(primary = p.accent, background = p.background, surface = p.surface, onSurface = p.title)
        else lightColorScheme(primary = p.accent, background = p.background, surface = p.surface, onSurface = p.title)
    CompositionLocalProvider(LocalPalette provides p, LocalMaterial provides state.material) {
        MaterialTheme(colorScheme = materialColors) {
            MiuixTheme(colors = if (dark) miuixDark(primary = p.accent, background = p.background, surface = p.surface)
                else miuixLight(primary = p.accent, background = p.background, surface = p.surface)) {
                MainPages(state, dispatch)
            }
        }
    }
}

@Composable
private fun MainPages(state: GlassState, dispatch: (GlassAction) -> Unit) {
    val p = LocalPalette.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val pageLayer = rememberGraphicsLayer()
    val haptic = LocalHapticFeedback.current
    val holder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    fun navigate(index: Int) {
        if (index != tab) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            tab = index
            if (index == 1 || index == 2) dispatch(GlassAction.Refresh)
        }
    }
    BackHandler(tab != 0) { tab = 0 }
    Box(Modifier.fillMaxSize().background(p.background)) {
        Box(Modifier.fillMaxSize().drawWithContent {
            pageLayer.record { this@drawWithContent.drawContent() }
            drawLayer(pageLayer)
        }) {
            Box(Modifier.fillMaxSize().background(p.background))
            AnimatedContent(tab, transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) }, label = "page") { page ->
                holder.SaveableStateProvider(page) {
                    when (page) {
                        0 -> HomePage(state, dispatch, ::navigate)
                        1 -> NodesPage(state, dispatch) { navigate(2) }
                        2 -> ProfilesPage(state, dispatch)
                        else -> SettingsPage(state, dispatch)
                    }
                }
            }
        }
        if (state.error != null) {
            Surface(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(16.dp),
                shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.errorContainer, shadowElevation = 8.dp) {
                Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(state.error, Modifier.weight(1f), fontSize = 13.sp, color = MaterialTheme.colorScheme.onErrorContainer, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    IconButton({ dispatch(GlassAction.DismissError) }) { Icon(Icons.Rounded.Close, "关闭提示") }
                }
            }
        }
        GlassNavigation(tab, state.glass, pageLayer, ::navigate,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 20.dp).widthIn(max = 480.dp))
    }
}

/** Only the captured page is blurred. The navigation labels live in a different layer. */
@Composable
private fun GlassNavigation(selected: Int, glass: Boolean, backdrop: GraphicsLayer, select: (Int) -> Unit, modifier: Modifier) {
    val p = LocalPalette.current
    var position by remember { mutableStateOf(Offset.Zero) }
    val blurLayer = rememberGraphicsLayer()
    val shape = RoundedCornerShape(34.dp)
    val labels = listOf("首页", "节点", "订阅", "设置")
    val icons = listOf(Icons.Rounded.Home, Icons.Rounded.Dns, Icons.Rounded.Bookmark, Icons.Rounded.Settings)
    val scrubber = remember { NavigationScrubber(labels.size) }
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    var pressed by remember { mutableStateOf(false) }
    val lifted = pressed || dragPosition != null
    val expansion by animateFloatAsState(if (lifted) 1f else 0f,
        spring(dampingRatio = .72f, stiffness = 650f), label = "capsule-expansion")
    val currentSelect by rememberUpdatedState(select)
    val animatedPosition by animateFloatAsState(dragPosition ?: selected.toFloat(),
        animationSpec = if (dragPosition != null) snap() else spring(dampingRatio = .78f, stiffness = 420f), label = "liquid-selection")
    val displayedPosition by rememberUpdatedState(dragPosition ?: animatedPosition)
    val highlighted = (dragPosition ?: selected.toFloat()).roundToInt().coerceIn(0, labels.lastIndex)
    val capsuleElevation by animateDpAsState(if (lifted) (if (glass) 18.dp else 12.dp) else if (glass) 5.dp else 0.dp,
        tween(120), label = "selection-lift")
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(modifier.height(64.dp).shadow(16.dp, shape, clip = false, ambientColor = p.accent.copy(alpha = .22f), spotColor = Color.Black.copy(alpha = .22f))
        .onGloballyPositioned { position = it.boundsInRoot().topLeft }) {
        // Clip only the backdrop; the animated selection must extend beyond the bar.
        Box(Modifier.matchParentSize().clip(shape).drawWithCache {
            onDrawBehind {
                if (glass && Build.VERSION.SDK_INT >= 31) {
                    blurLayer.renderEffect = BlurEffect(24.dp.toPx(), 24.dp.toPx(), TileMode.Clamp)
                    blurLayer.record(size = IntSize(size.width.roundToInt(), size.height.roundToInt())) {
                        translate(-position.x, -position.y) { drawLayer(backdrop) }
                    }
                    drawLayer(blurLayer)
                }
                drawRect(if (glass) (if (p.dark) Color(0xDB233144) else Color(0xDCEFF5FF)) else p.surface)
                if (glass) drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = if (p.dark) .12f else .65f), Color.Transparent, p.accent.copy(alpha = .04f))))
            }
        }.border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = if (p.dark) .28f else .95f), p.border.copy(alpha = .5f))), shape))
        val itemWidth = (maxWidth - 12.dp) / labels.size
        val itemWidthPx = with(density) { itemWidth.toPx() }
        val insetPx = with(density) { 6.dp.toPx() }
        Box(Modifier.fillMaxSize().pointerInput(Unit) {
            try {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    pressed = true
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.changes.none { it.pressed }) break
                    }
                    pressed = false
                }
            } finally {
                pressed = false
            }
        }.pointerInput(itemWidthPx, insetPx, rtl) {
            try {
                detectHorizontalDragGestures(
                    onDragStart = { start ->
                        dragPosition = scrubber.begin(start.x, itemWidthPx, insetPx, displayedPosition, rtl)
                    },
                    onHorizontalDrag = { change, _ -> dragPosition = scrubber.move(change.position.x) },
                    onDragEnd = {
                        val destination = scrubber.finish()
                        dragPosition = null
                        if (destination != null) currentSelect(destination)
                    },
                    onDragCancel = { scrubber.cancel(); dragPosition = null }
                )
            } finally {
                scrubber.cancel()
                dragPosition = null
            }
        }) {
            Box(Modifier.padding(6.dp).offset(x = itemWidth * displayedPosition).width(itemWidth).fillMaxHeight()
                .graphicsLayer {
                    scaleX = 1f + .12f * expansion
                    scaleY = 1f + .46f * expansion
                    translationY = -3.dp.toPx() * expansion
                    clip = false
                }
                .shadow(capsuleElevation, RoundedCornerShape(34.dp), clip = false)
                .background(Brush.verticalGradient(listOf(p.accent.copy(alpha = if (p.dark) .27f else .23f), p.accent.copy(alpha = .13f))), RoundedCornerShape(34.dp))
                .border(1.dp, Color.White.copy(alpha = if (p.dark) .14f else .7f), RoundedCornerShape(34.dp)))
            Row(Modifier.fillMaxSize().padding(6.dp).selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
                labels.forEachIndexed { index, label ->
                    val color by animateColorAsState(if (highlighted == index) p.accent else p.title, label = "tab-tint")
                    Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(32.dp))
                        .selectable(selected == index, onClick = { currentSelect(index) }, role = Role.Tab),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(icons[index], null, Modifier.size(22.dp), tint = color)
                        Spacer(Modifier.height(2.dp))
                        Text(label, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = if (highlighted == index) FontWeight.Bold else FontWeight.Medium, color = color)
                    }
                }
            }
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String, actionIcon: ImageVector? = null, actionLabel: String = "", onAction: () -> Unit = {}) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = p.title, letterSpacing = (-.5).sp)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, fontSize = 12.sp, lineHeight = 17.sp, color = p.muted)
        }
        if (actionIcon != null) IconButton(onAction, Modifier.size(48.dp).background(p.surface, CircleShape)) {
            Icon(actionIcon, actionLabel, tint = p.accent, modifier = Modifier.size(21.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, eyebrow: String = "", modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Row(modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = p.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
        if (eyebrow.isNotEmpty()) Text(eyebrow, Modifier.padding(start = 8.dp), color = p.muted.copy(alpha = .75f), fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun AppCard(modifier: Modifier = Modifier, color: Color = LocalPalette.current.surface, padding: Dp = 14.dp,
    cornerRadius: Dp = 22.dp, borderColor: Color = LocalPalette.current.border.copy(alpha = .8f),
    content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(cornerRadius)
    val frame = modifier.border(0.8.dp, borderColor, shape)
    if (LocalMaterial.current) Card(frame, shape = shape, colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.padding(padding), content = content)
    } else MiuixCard(modifier = frame, cornerRadius = cornerRadius, insideMargin = PaddingValues(padding), color = color, content = content)
}

@Composable
private fun HomePage(s: GlassState, dispatch: (GlassAction) -> Unit, navigate: (Int) -> Unit) {
    val p = LocalPalette.current
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp).padding(bottom = 100.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(30.dp).background(p.soft, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Bolt, null, Modifier.size(20.dp), p.accent)
                }
                Text("Clash Meta", Modifier.padding(start = 9.dp), color = p.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text("随时出发，自在连接", color = p.muted, fontSize = 10.sp)
        }
        ConnectionHero(s, dispatch)
        Spacer(Modifier.height(10.dp))
        SectionTitle("连接概览", "OVERVIEW")
        AppCard(Modifier.fillMaxWidth().clickable { navigate(1) }) {
            FeatureRow(Icons.Rounded.Tune, "当前节点", currentNode(s),
                if (s.active == null) "添加订阅，开启你的第一次连接" else s.active.name)
        }
        Spacer(Modifier.height(12.dp))
        var showModes by remember { mutableStateOf(false) }
        AppCard(Modifier.fillMaxWidth().clickable { showModes = true }) {
            FeatureRow(Icons.Rounded.GppGood, "代理规则", modeName(s.mode), modeDescription(s.mode), tint = Color(0xFF9383B1))
        }
        if (showModes) ModeDialog(s.mode, { showModes = false }) { dispatch(GlassAction.Mode(it)); showModes = false }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppCard(Modifier.weight(1f).heightIn(min = 124.dp).clickable { navigate(2) }, padding = 14.dp) {
                MiniHeading(Icons.Rounded.BarChart, "剩余流量", p.good)
                Spacer(Modifier.height(10.dp))
                val active = s.active
                val remaining = active?.takeIf { it.total > 0 }?.let { max(0L, it.total - it.upload - it.download) }
                Text(remaining?.let(::formatBytes) ?: "—", color = p.title, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(Modifier.height(8.dp))
                if (remaining != null && active != null) {
                    val ratio = (remaining.toDouble() / active.total).toFloat().coerceIn(0f, 1f)
                    LinearProgressIndicator(progress = { ratio }, Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = p.accent, trackColor = p.border)
                    Text("${(ratio * 100).roundToInt()}% 剩余", Modifier.padding(top = 8.dp), color = p.good, fontSize = 11.sp)
                } else Text(if (active == null) "添加订阅后显示" else "订阅未提供额度", color = p.muted, fontSize = 11.sp)
            }
            AppCard(Modifier.weight(1f).heightIn(min = 124.dp).clickable { navigate(2) }, padding = 14.dp) {
                MiniHeading(Icons.Rounded.Schedule, "到期时间", Color(0xFFAD9375))
                Spacer(Modifier.height(10.dp))
                val expiry = s.active?.expire ?: 0L
                Text(if (expiry > 0) formatExpiry(expiry) else "—", color = p.title, fontSize = if (expiry > 0) 18.sp else 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(Modifier.height(8.dp))
                Text(if (s.active == null) "尚未添加订阅" else if (expiry <= 0) "订阅未提供期限" else if (expiryMillis(expiry) < System.currentTimeMillis()) "订阅已到期" else "在订阅页管理套餐", color = p.muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        TrafficCard(s)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Icon(Icons.Rounded.VerifiedUser, null, Modifier.size(12.dp), p.muted.copy(alpha = .6f))
            Text("你的网络，由你掌控", Modifier.padding(start = 5.dp), fontSize = 10.sp, color = p.muted.copy(alpha = .7f))
        }
    }
}

private fun currentNode(s: GlassState): String {
    if (s.mode == TunnelState.Mode.Direct) return "DIRECT"
    val first = if (s.mode == TunnelState.Mode.Global) s.groups.firstOrNull { it.name == "GLOBAL" }
        else s.groups.firstOrNull { it.name != "GLOBAL" && it.selected.isNotBlank() }
    var selected = first?.selected?.ifBlank { null } ?: return "尚未选择节点"
    val seen = mutableSetOf<String>()
    while (seen.add(selected)) {
        val next = s.groups.firstOrNull { it.name == selected }?.selected
        if (next.isNullOrBlank()) break
        selected = next
    }
    return selected
}

@Composable
private fun ConnectionHero(s: GlassState, dispatch: (GlassAction) -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(24.dp)
    val connected by animateColorAsState(if (s.running) p.accent else if (p.dark) Color(0xFF73918D) else Color(0xFF91A49B), label = "power-color")
    val haptic = LocalHapticFeedback.current
    Box(Modifier.fillMaxWidth().clip(shape).background(Brush.linearGradient(
        if (p.dark) listOf(Color(0xFF19364D), Color(0xFF1A263A)) else listOf(Color(0xFFD7E9FF), Color(0xFFEDF4FF))))
        .border(.8.dp, p.border, shape)) {
        Canvas(Modifier.matchParentSize()) {
            val center = Offset(size.width / 2, size.height * .43f)
            listOf(.31f, .48f, .64f).forEach { r -> drawCircle(p.accent.copy(alpha = .045f), size.width * r, center, style = Stroke(0.6.dp.toPx())) }
        }
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.clip(CircleShape).background(p.background.copy(alpha = .65f)).border(.6.dp, p.border, CircleShape).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(5.dp).background(if (s.running) p.good else Color(0xFF96A68D), CircleShape))
                    Text(if (s.busy) "正在切换" else if (s.running) "已连接" else "未连接", Modifier.padding(start = 6.dp), fontSize = 11.sp, color = p.accent)
                }
                Spacer(Modifier.weight(1f))
                Text(if (s.running) "连接自由，保持在线" else "让每一次连接，都更自由", color = p.accent, fontSize = 9.sp)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(p.accent.copy(alpha = .8f), size.minDimension / 2 - 2.dp.toPx(), style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))))
                }
                Box(Modifier.size(72.dp).shadow(8.dp, CircleShape).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(connected, connected.copy(alpha = .80f))))
                    .clickable(enabled = !s.busy, role = Role.Button, onClickLabel = if (s.running) "断开连接" else "启动连接") {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        dispatch(GlassAction.ToggleConnection)
                    }.semantics { contentDescription = if (s.running) "断开 VPN 连接" else "启动 VPN 连接" }, contentAlignment = Alignment.Center) {
                    if (s.busy) CircularProgressIndicator(Modifier.size(30.dp), color = Color.White, strokeWidth = 2.dp)
                    else Icon(Icons.Rounded.PowerSettingsNew, null, Modifier.size(40.dp), Color.White.copy(alpha = .94f))
                }
                Box(Modifier.align(Alignment.BottomEnd).offset(x = (-6).dp, y = (-7).dp).size(17.dp)
                    .background(if (s.running) p.good else connected, CircleShape).border(3.dp, if (p.dark) p.surface else Color(0xFFE9F2FF), CircleShape))
            }
            Spacer(Modifier.height(8.dp))
            Text(if (s.running) "已连接，自在探索" else "轻点，连接世界", fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, color = p.accent, letterSpacing = .5.sp)
            Text(if (s.running) s.active?.name.orEmpty() else "安全连接，从此刻开始", Modifier.padding(top = 4.dp), fontSize = 11.sp, lineHeight = 16.sp, color = p.accent.copy(alpha = .76f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            TextButton({ dispatch(GlassAction.Logs) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ReceiptLong, null, Modifier.size(14.dp), tint = p.muted)
                Text("查看运行日志", Modifier.padding(start = 6.dp), fontSize = 11.sp, lineHeight = 16.sp, color = p.muted)
            }
            HorizontalDivider(Modifier.padding(bottom = 8.dp), color = p.border)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.GppGood, null, Modifier.size(14.dp), p.accent)
                Text("你的网络，由你掌控", Modifier.padding(start = 5.dp), fontSize = 10.sp, lineHeight = 14.sp, color = p.accent)
                Spacer(Modifier.weight(1f))
                Text(if (s.loading) "正在读取" else if (s.running) "${modeName(s.mode)} · 运行中" else "待连接", fontSize = 10.sp, lineHeight = 14.sp, color = p.accent)
            }
        }
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, label: String, title: String, summary: String, tint: Color = LocalPalette.current.accent) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(tint.copy(alpha = .10f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(21.dp), tint) }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(label, color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
            Text(title, Modifier.padding(top = 2.dp), fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 19.sp, color = p.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(summary, Modifier.padding(top = 2.dp), color = p.muted, fontSize = 11.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, null, Modifier.size(19.dp), p.muted.copy(alpha = .65f))
    }
}

@Composable
private fun MiniHeading(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(16.dp), color)
        Text(text, Modifier.padding(start = 7.dp), fontSize = 11.sp, lineHeight = 16.sp, color = LocalPalette.current.muted)
    }
}

@Composable
private fun TrafficCard(s: GlassState) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("实时网速", fontSize = 12.sp, color = p.muted)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(5.dp).background(if (s.running) p.good else p.muted.copy(alpha = .5f), CircleShape))
            Text(if (s.running) "每秒更新" else "网络待命", Modifier.padding(start = 5.dp), color = p.muted, fontSize = 10.sp)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                MiniHeading(Icons.Rounded.ArrowUpward, "上传速度", p.good)
                Text(s.uploadRate, Modifier.padding(top = 4.dp), color = p.title, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Column(Modifier.weight(1f)) {
                MiniHeading(Icons.Rounded.ArrowDownward, "下载速度", p.good)
                Text(s.downloadRate, Modifier.padding(top = 4.dp), color = p.title, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        Canvas(Modifier.fillMaxWidth().height(24.dp).padding(top = 6.dp)) {
            if (s.history.size >= 2) {
                val top = max(s.history.maxOrNull() ?: 1f, 1f)
                val path = Path()
                s.history.forEachIndexed { i, v ->
                    val x = i.toFloat() / (s.history.size - 1) * size.width
                    val y = size.height - (v / top * size.height * .85f)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, p.good.copy(alpha = .7f), style = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            } else drawLine(p.border, Offset(0f, size.height * .8f), Offset(size.width, size.height * .8f), 1.dp.toPx())
        }
        HorizontalDivider(Modifier.padding(top = 6.dp, bottom = 8.dp), color = p.border)
        Row(Modifier.fillMaxWidth()) {
            Text("本次已用流量", color = p.muted, fontSize = 11.sp, lineHeight = 16.sp)
            Spacer(Modifier.weight(1f))
            Text(s.total, color = p.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Text("↑  ${s.uploaded}", color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
            Spacer(Modifier.weight(1f))
            Text("↓  ${s.downloaded}", color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun NodesPage(s: GlassState, dispatch: (GlassAction) -> Unit, subscriptions: () -> Unit) {
    val p = LocalPalette.current
    val profileKey = s.active?.uuid?.toString().orEmpty()
    var groupName by rememberSaveable(profileKey) { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var modes by remember { mutableStateOf(false) }
    var sorting by remember { mutableStateOf(false) }
    val group = s.groups.firstOrNull { it.name == groupName }
        ?: s.groups.firstOrNull { (s.mode == TunnelState.Mode.Global) == (it.name == "GLOBAL") }
        ?: s.groups.firstOrNull()
    val proxies = group?.proxies?.filter {
        query.isBlank() || it.name.contains(query, true) || it.title.contains(query, true) || it.subtitle.contains(query, true)
    }.orEmpty()
    val groupStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            PageTitle("节点", "切换代理组，选择合适的节点", Icons.Rounded.Refresh, "刷新节点") { dispatch(GlassAction.Refresh) }
        }
        if (group != null) {
            val buttonState = rememberLazyListState()
            LaunchedEffect(profileKey, group.name, s.groups.map { it.name }) {
                val index = s.groups.indexOfFirst { it.name == group.name }
                val layout = buttonState.layoutInfo
                val button = layout.visibleItemsInfo.firstOrNull { it.index == index }
                if (index >= 0 && (button == null || button.offset < layout.viewportStartOffset ||
                        button.offset + button.size > layout.viewportEndOffset)) {
                    buttonState.animateScrollToItem(index)
                }
            }
            LazyRow(
                state = buttonState,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).selectableGroup(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(s.groups, key = { it.name }) { candidate ->
                    val selected = candidate.name == group.name
                    val shape = RoundedCornerShape(14.dp)
                    val fill by animateColorAsState(if (selected) p.soft else p.surface, label = "group-button-fill")
                    val border by animateColorAsState(if (selected) p.accent else p.border, label = "group-button-border")
                    Box(
                        modifier = Modifier.widthIn(min = 88.dp, max = 220.dp).heightIn(min = 48.dp)
                            .clip(shape).background(fill).border(if (selected) 1.dp else .8.dp, border, shape)
                            .selectable(selected, role = Role.Tab, onClick = { groupName = candidate.name })
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(candidate.name, fontSize = 13.sp, lineHeight = 18.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) p.accent else p.title,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        groupStates.SaveableStateProvider("nodes:$profileKey:${group?.name.orEmpty()}") {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    AppCard(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { modes = true }, padding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.GppGood, null, Modifier.size(20.dp), p.accent)
                            Text("代理模式", Modifier.weight(1f).padding(start = 10.dp), color = p.title, fontSize = 14.sp)
                            Text(modeName(s.mode), fontSize = 12.sp, color = p.accent)
                            Icon(Icons.Rounded.ExpandMore, null, tint = p.muted)
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    AppCard(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { sorting = true }, padding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Sort, null, Modifier.size(20.dp), p.accent)
                            Text("排序方式", Modifier.weight(1f).padding(start = 10.dp), color = p.title, fontSize = 14.sp)
                            Text(proxySortName(s.proxySort), fontSize = 12.sp, color = p.accent)
                            Icon(Icons.Rounded.ExpandMore, null, tint = p.muted)
                        }
                    }
                }
                if (group != null) item(span = { GridItemSpan(maxLineSpan) }) {
                    OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp),
                        textStyle = LocalTextStyle.current.copy(color = p.title, fontSize = 13.sp, lineHeight = 18.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = p.title, unfocusedTextColor = p.title,
                            focusedContainerColor = p.surface, unfocusedContainerColor = p.surface,
                            focusedBorderColor = p.accent, unfocusedBorderColor = p.border, cursorColor = p.accent,
                            focusedLeadingIconColor = p.accent, unfocusedLeadingIconColor = p.muted,
                            focusedTrailingIconColor = p.accent, unfocusedTrailingIconColor = p.muted,
                            focusedPlaceholderColor = p.muted, unfocusedPlaceholderColor = p.muted),
                        placeholder = { Text("搜索当前组的节点或地区", fontSize = 13.sp, lineHeight = 18.sp) }, leadingIcon = { Icon(Icons.Rounded.Search, null, Modifier.size(20.dp)) },
                        trailingIcon = if (query.isNotEmpty()) { { IconButton({ query = "" }, Modifier.size(48.dp)) { Icon(Icons.Rounded.Close, "清除搜索") } } } else null)
                }
                if (s.loading) item(span = { GridItemSpan(maxLineSpan) }) { LoadingCard() }
                else if (group == null) item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyCard(Icons.Rounded.Dns, "还没有可用节点", "先添加并启用一份订阅或本地配置，\n这里会显示配置中的代理组。", "添加订阅", subscriptions)
                }
                if (group != null) {
                    item(key = "header-${group.name}", span = { GridItemSpan(maxLineSpan) }) {
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(group.name, color = p.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(if (group.selectable) "${group.proxies.size} 个节点 · 轻点切换" else "自动选择 · ${group.proxies.size} 个节点", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                            TextButton(onClick = { dispatch(GlassAction.TestGroup(group.name)) }, enabled = s.testingGroup == null && group.proxies.isNotEmpty()) {
                                if (s.testingGroup == group.name) CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 1.5.dp)
                                else Icon(Icons.Rounded.Speed, null, Modifier.size(16.dp))
                                Text(if (s.testingGroup == group.name) " 测速中" else " 测速", fontSize = 11.sp)
                            }
                        }
                    }
                    gridItems(proxies, key = { "${group.name.length}:${group.name}:${it.name}" }, contentType = { "node" }) { proxy ->
                        val selected = proxy.name == group.selected
                        AppCard(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 94.dp).clip(RoundedCornerShape(12.dp))
                                .then(if (group.selectable) Modifier.selectable(selected, role = Role.RadioButton,
                                    onClick = { dispatch(GlassAction.SelectProxy(group.name, proxy.name)) }) else Modifier),
                            color = if (selected) p.soft.copy(alpha = if (p.dark) .9f else .65f) else p.surface,
                            padding = 12.dp,
                            cornerRadius = 12.dp,
                            borderColor = if (selected) p.accent else p.border.copy(alpha = .8f),
                        ) {
                            Text(proxy.title.ifBlank { proxy.name }, fontSize = 12.sp, lineHeight = 16.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) p.accent else p.title, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(proxy.subtitle.ifBlank { proxy.type }, Modifier.padding(top = 4.dp), fontSize = 10.sp, lineHeight = 14.sp,
                                color = p.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (proxy.delay in 1..65534) "${proxy.delay} ms" else if (proxy.delay >= 65535) "超时" else "未测速",
                                    modifier = Modifier.weight(1f),
                                    color = if (proxy.delay in 1..299) p.good else if (proxy.delay >= 65535) MaterialTheme.colorScheme.error else p.muted,
                                    fontSize = 10.sp, lineHeight = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (selected) Icon(Icons.Rounded.CheckCircle, "当前选中", Modifier.padding(start = 4.dp).size(14.dp), p.accent)
                            }
                        }
                    }
                    if (proxies.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                        if (query.isNotEmpty()) EmptyCard(Icons.Rounded.SearchOff, "未找到匹配节点", "试试其他地区或线路名称")
                        else EmptyCard(Icons.Rounded.Dns, "这个代理组暂无节点", "可以刷新配置，或切换到其他代理组。")
                    }
                }
                if (s.groups.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                    TextButton({ dispatch(GlassAction.Providers) }, Modifier.fillMaxWidth()) { Text("管理代理集与规则集", fontSize = 12.sp) }
                }
            }
        }
    }
    if (modes) ModeDialog(s.mode, { modes = false }) { dispatch(GlassAction.Mode(it)); modes = false }
    if (sorting) ProxySortDialog(s.proxySort, { sorting = false }) {
        if (it != s.proxySort) dispatch(GlassAction.SortProxies(it))
        sorting = false
    }
}

@Composable
private fun ProfilesPage(s: GlassState, dispatch: (GlassAction) -> Unit) {
    val p = LocalPalette.current
    var deleting by remember { mutableStateOf<Profile?>(null) }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PageTitle("订阅", "把喜欢的线路，收进你的连接收藏", Icons.Rounded.Add, "添加订阅或导入配置") { dispatch(GlassAction.AddProfile) } }
        item {
            AppCard(Modifier.fillMaxWidth(), color = p.soft.copy(alpha = .7f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bookmarks, null, Modifier.size(30.dp), p.accent)
                    Column(Modifier.weight(1f).padding(start = 13.dp)) {
                        Text("${s.profiles.size} 份配置", color = p.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp)
                        Text(s.active?.let { "正在使用 · ${it.name}" } ?: "添加订阅链接或导入本地配置", Modifier.padding(top = 3.dp), color = p.muted, fontSize = 11.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button({ dispatch(GlassAction.AddProfile) }, Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Rounded.Add, null, Modifier.size(16.dp)); Text("添加配置", fontSize = 12.sp) }
                    OutlinedButton({ dispatch(GlassAction.UpdateAll) }, Modifier.weight(1f).heightIn(min = 48.dp), enabled = s.profiles.any { it.imported && it.type != Profile.Type.File } && s.updatingProfiles.isEmpty(), shape = RoundedCornerShape(14.dp)) {
                        Text(if (s.updatingProfiles.isNotEmpty()) "正在更新…" else "更新全部", fontSize = 12.sp)
                    }
                }
            }
        }
        if (s.loading) item { LoadingCard() }
        if (!s.loading && s.profiles.isEmpty()) item {
            EmptyCard(Icons.Rounded.BookmarkBorder, "从第一份订阅开始", "支持订阅链接、本地 YAML 配置与二维码。\n已有配置会直接显示在这里。")
        }
        items(s.profiles, key = { it.uuid.toString() }) { profile ->
            var menu by remember { mutableStateOf(false) }
            val active = profile.active || profile.uuid == s.active?.uuid
            val updating = profile.uuid.toString() in s.updatingProfiles
            AppCard(Modifier.fillMaxWidth().clickable { dispatch(GlassAction.Activate(profile)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).background(if (active) p.soft else p.background, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                        Icon(if (profile.type == Profile.Type.File) Icons.Rounded.Description else Icons.Rounded.Bookmark, null, Modifier.size(21.dp), if (active) p.accent else p.muted)
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(profile.name.ifBlank { "未命名配置" }, color = p.title, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (updating) "正在更新配置…" else if (!profile.imported) "尚未导入 · 轻点完成配置" else if (profile.pending) "有待保存的修改" else if (active) "当前使用" else "轻点启用", Modifier.padding(top = 3.dp), color = if (active) p.accent else p.muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    Box {
                        IconButton({ menu = true }, Modifier.size(48.dp)) { Icon(Icons.Rounded.MoreHoriz, "管理 ${profile.name}", tint = p.muted) }
                        DropdownMenu(menu, { menu = false }, shape = RoundedCornerShape(18.dp), containerColor = p.surface,
                            tonalElevation = 0.dp, shadowElevation = 8.dp, border = androidx.compose.foundation.BorderStroke(.8.dp, p.border)) {
                            val menuColors = MenuDefaults.itemColors(textColor = p.title, leadingIconColor = p.accent,
                                disabledTextColor = p.muted.copy(alpha = .55f), disabledLeadingIconColor = p.muted.copy(alpha = .55f))
                            DropdownMenuItem(text = { Text("编辑配置", fontSize = 13.sp, lineHeight = 18.sp) }, colors = menuColors,
                                contentPadding = PaddingValues(horizontal = 14.dp), modifier = Modifier.heightIn(min = 48.dp),
                                onClick = { menu = false; dispatch(GlassAction.EditProfile(profile)) }, leadingIcon = { Icon(Icons.Rounded.Edit, null, Modifier.size(20.dp)) })
                            if (profile.type != Profile.Type.File && profile.imported) DropdownMenuItem(text = { Text("更新订阅", fontSize = 13.sp, lineHeight = 18.sp) }, enabled = !updating, colors = menuColors,
                                contentPadding = PaddingValues(horizontal = 14.dp), modifier = Modifier.heightIn(min = 48.dp),
                                onClick = { menu = false; dispatch(GlassAction.UpdateProfile(profile)) }, leadingIcon = { Icon(Icons.Rounded.Refresh, null, Modifier.size(20.dp)) })
                            DropdownMenuItem(text = { Text("删除配置", fontSize = 13.sp, lineHeight = 18.sp) },
                                colors = MenuDefaults.itemColors(textColor = MaterialTheme.colorScheme.error, leadingIconColor = MaterialTheme.colorScheme.error),
                                contentPadding = PaddingValues(horizontal = 14.dp), modifier = Modifier.heightIn(min = 48.dp),
                                onClick = { menu = false; deleting = profile }, leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(20.dp)) })
                        }
                    }
                }
                if (profile.total > 0) {
                    val used = (profile.upload + profile.download).coerceAtLeast(0L)
                    val fraction = (used.toDouble() / profile.total).toFloat().coerceIn(0f, 1f)
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = p.accent, trackColor = p.border)
                    Text("已用 ${formatBytes(used)} / ${formatBytes(profile.total)}", Modifier.padding(top = 6.dp), color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (profile.type == Profile.Type.File) "本地配置" else "远程订阅", color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text(if (profile.expire > 0) "到期 ${formatExpiry(profile.expire)}" else "未提供到期信息", color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        }
        item {
            TextButton({ dispatch(GlassAction.LegacyProfiles) }, Modifier.fillMaxWidth()) {
                Text("更多管理 · 分享 / 复制 / 文件", fontSize = 11.sp)
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.padding(start = 6.dp).size(14.dp))
            }
        }
    }
    deleting?.let { profile ->
        AlertDialog(onDismissRequest = { deleting = null },
            modifier = Modifier.border(.8.dp, p.border, RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
            containerColor = p.surface, titleContentColor = p.title, textContentColor = p.muted, tonalElevation = 0.dp,
            title = { Text("删除这份配置？", fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold) },
            text = { Text("将从本机移除「${profile.name}」。${if (profile.active) "这是当前启用的配置。" else ""}订阅服务本身不会取消。", modifier = Modifier.verticalScroll(rememberScrollState()), fontSize = 13.sp, lineHeight = 20.sp) },
            confirmButton = { TextButton({ dispatch(GlassAction.DeleteProfile(profile)); deleting = null }, Modifier.heightIn(min = 48.dp)) { Text("删除", fontSize = 13.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton({ deleting = null }, Modifier.heightIn(min = 48.dp)) { Text("保留", fontSize = 13.sp, lineHeight = 18.sp, color = p.accent) } })
    }
}

@Composable
private fun SettingsPage(s: GlassState, dispatch: (GlassAction) -> Unit) {
    val p = LocalPalette.current
    var about by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 100.dp)) {
        PageTitle("设置", "简单一点，自在一点")
        SectionTitle("界面与外观", "APPEARANCE")
        AppCard(Modifier.fillMaxWidth(), padding = 0.dp) {
            SettingRow(Icons.Rounded.AutoAwesome, "Miuix 风格", if (s.material) "当前：Material 3" else "当前：Miuix", trailing = {
                AppSwitch(!s.material) { dispatch(GlassAction.Material(!it)) }
            })
            RowDivider()
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text("深浅外观", color = p.title, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("跟随系统", "浅色", "深色").forEachIndexed { index, text ->
                        FilterChip(selected = s.theme == index, onClick = { dispatch(GlassAction.Theme(index)) },
                            label = { Text(text, fontSize = 11.sp, lineHeight = 16.sp) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            colors = FilterChipDefaults.filterChipColors(containerColor = p.surface, labelColor = p.muted,
                                selectedContainerColor = p.soft, selectedLabelColor = p.accent))
                    }
                }
            }
            RowDivider()
            SettingRow(Icons.Rounded.BlurOn, "液态玻璃", if (Build.VERSION.SDK_INT >= 31) "实时背景模糊与柔光悬浮底栏" else "半透明悬浮底栏 · 实时模糊需 Android 12+", trailing = {
                AppSwitch(s.glass) { dispatch(GlassAction.Glass(it)) }
            })
        }
        Spacer(Modifier.height(10.dp))
        InterfaceScaleCard(s.uiScale) { dispatch(GlassAction.Scale(it)) }
        Spacer(Modifier.height(12.dp))
        SectionTitle("连接与核心", "CONNECTION")
        AppCard(Modifier.fillMaxWidth(), padding = 0.dp) {
            FakeIpSetting(s, dispatch)
            RowDivider()
            SettingRow(Icons.Rounded.Wifi, "网络设置", "VPN、DNS 与网络栈", { dispatch(GlassAction.NetworkSettings) })
            RowDivider()
            SettingRow(Icons.Rounded.Tune, "覆写配置", "端口、规则与高级选项", { dispatch(GlassAction.OverrideSettings) })
            RowDivider()
            SettingRow(Icons.Rounded.Layers, "Meta 特性", "内核增强功能", { dispatch(GlassAction.MetaSettings) })
            RowDivider()
            SettingRow(Icons.Rounded.Apps, "应用访问控制", "选择哪些应用通过代理", { dispatch(GlassAction.AccessControl) })
            RowDivider()
            SettingRow(Icons.Rounded.Storage, "代理集与规则集", "管理配置引用的远程资源", { dispatch(GlassAction.Providers) })
        }
        Spacer(Modifier.height(12.dp))
        SectionTitle("应用与支持", "APPLICATION")
        AppCard(Modifier.fillMaxWidth(), padding = 0.dp) {
            SettingRow(Icons.Rounded.SettingsSuggest, "应用设置", "通知、后台与启动行为", { dispatch(GlassAction.AppSettings) })
            RowDivider()
            SettingRow(Icons.AutoMirrored.Rounded.ReceiptLong, "运行日志", "查看连接与内核事件", { dispatch(GlassAction.Logs) })
            RowDivider()
            SettingRow(Icons.AutoMirrored.Rounded.HelpOutline, "使用帮助", "连接说明与常见问题", { dispatch(GlassAction.Help) })
            RowDivider()
            SettingRow(Icons.Rounded.Info, "关于", "Clash Meta · Glass", { about = true })
        }
        Text("Clash Meta · 轻点，连接世界", Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp), color = p.muted.copy(alpha = .65f), fontSize = 10.sp, lineHeight = 14.sp)
    }
    if (about) AlertDialog(onDismissRequest = { about = false },
        modifier = Modifier.border(.8.dp, p.border, RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
        containerColor = p.surface, iconContentColor = p.accent, titleContentColor = p.title, textContentColor = p.muted, tonalElevation = 0.dp,
        icon = { Icon(Icons.Rounded.Bolt, null, Modifier.size(24.dp)) },
        title = { Text("Clash Meta · Glass", fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold) },
        text = { Text("基于 Clash Meta for Android 2.11.37。\n\n原有 VPN 与内核保持不变，界面使用 Jetpack Compose、Miuix 0.3.0 与 Material 3。\n\nClash Meta for Android：GPL-3.0\nMiuix：Apache-2.0\nJetpack Compose：Apache-2.0\nSnakeYAML 2.7：Apache-2.0\n\n保留原项目署名、许可证及第三方通知。", modifier = Modifier.verticalScroll(rememberScrollState()), fontSize = 13.sp, lineHeight = 20.sp) },
        confirmButton = { TextButton({ about = false }, Modifier.heightIn(min = 48.dp)) { Text("知道了", fontSize = 13.sp, lineHeight = 18.sp, color = p.accent) } })
}

@Composable
private fun FakeIpSetting(s: GlassState, dispatch: (GlassAction) -> Unit) {
    val p = LocalPalette.current
    val available = !s.loading && !s.dnsModeChanging
    val following = s.dnsMode == null
    val description = when (s.dnsMode) {
        ConfigurationOverride.DnsEnhancedMode.FakeIp -> "已强制使用 Fake-IP"
        ConfigurationOverride.DnsEnhancedMode.Mapping -> "已强制真实 IP · redir-host"
        ConfigurationOverride.DnsEnhancedMode.None -> "已强制真实 IP · normal"
        null -> "跟随当前订阅的 DNS 模式"
    }
    Column {
        SettingRow(Icons.Rounded.Dns, "Fake-IP", description, trailing = {
            AppSwitch(s.dnsMode == ConfigurationOverride.DnsEnhancedMode.FakeIp, enabled = available,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).semantics { contentDescription = "Fake-IP 开关" }) {
                dispatch(GlassAction.FakeIp(it))
            }
        })
        Row(Modifier.fillMaxWidth().padding(start = 46.dp, end = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (s.dnsModeChanging) "正在保存…" else "开启使用虚拟 IP，关闭使用真实 IP", Modifier.weight(1f),
                color = p.muted, fontSize = 10.sp, lineHeight = 16.sp)
            FilterChip(selected = following, onClick = { if (!following) dispatch(GlassAction.FakeIp(null)) },
                enabled = available, label = { Text("跟随配置", fontSize = 11.sp, lineHeight = 16.sp) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(containerColor = p.surface, labelColor = p.muted,
                    selectedContainerColor = p.soft, selectedLabelColor = p.accent))
        }
    }
}

@Composable
private fun InterfaceScaleCard(current: Int, apply: (Int) -> Unit) {
    val p = LocalPalette.current
    var percent by rememberSaveable(current) { mutableIntStateOf(current) }
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ZoomIn, null, Modifier.size(21.dp), p.accent)
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text("界面缩放", color = p.title, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
                Text("文字、按钮与卡片一起调整", Modifier.padding(top = 2.dp), color = p.muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
            Text("$percent%", color = p.accent, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = percent.toFloat(), onValueChange = { percent = UiScale.normalize(it.roundToInt()) },
            valueRange = UiScale.MIN.toFloat()..UiScale.MAX.toFloat(), steps = (UiScale.MAX - UiScale.MIN) / UiScale.STEP - 1,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp).semantics { contentDescription = "界面缩放百分比" })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("缩小 ${UiScale.MIN}%", color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
            Text("放大 ${UiScale.MAX}%", color = p.muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { percent = UiScale.DEFAULT; apply(UiScale.DEFAULT) },
                enabled = current != UiScale.DEFAULT || percent != UiScale.DEFAULT, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) {
                Text("恢复 100%", fontSize = 12.sp)
            }
            Button(onClick = { apply(percent) }, enabled = percent != current, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) {
                Text("应用", fontSize = 12.sp)
            }
        }
        Text("应用后会重新载入界面并保存比例，连接服务保持运行。", Modifier.padding(top = 6.dp), color = p.muted, fontSize = 10.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun AppSwitch(checked: Boolean, enabled: Boolean = true, modifier: Modifier = Modifier, change: (Boolean) -> Unit) {
    if (LocalMaterial.current) Switch(checked, change, modifier = modifier, enabled = enabled)
    else MiuixSwitch(checked, change, modifier = modifier, enabled = enabled)
}

@Composable
private fun RowDivider() { HorizontalDivider(Modifier.padding(start = 46.dp, end = 14.dp), color = LocalPalette.current.border.copy(alpha = .65f), thickness = .6.dp) }

@Composable
private fun SettingRow(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)? = null, trailing: (@Composable () -> Unit)? = null) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(21.dp), p.accent)
        Column(Modifier.weight(1f).padding(start = 11.dp, end = 8.dp)) {
            Text(title, color = p.title, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, Modifier.padding(top = 2.dp), color = p.muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
        if (trailing != null) trailing() else Icon(Icons.Rounded.ChevronRight, null, Modifier.size(18.dp), p.muted)
    }
}

@Composable
private fun EmptyCard(icon: ImageVector, title: String, detail: String, action: String? = null, onAction: () -> Unit = {}) {
    val p = LocalPalette.current
    AppCard(Modifier.fillMaxWidth(), padding = 18.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(52.dp).background(p.soft.copy(alpha = .7f), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(25.dp), p.accent) }
            Text(title, Modifier.padding(top = 12.dp), color = p.title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
            Text(detail, Modifier.padding(top = 6.dp), color = p.muted, fontSize = 12.sp, lineHeight = 18.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            if (action != null) Button(onAction, Modifier.padding(top = 10.dp).heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) { Text(action, fontSize = 13.sp, lineHeight = 18.sp) }
        }
    }
}

@Composable
private fun LoadingCard() {
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(19.dp), strokeWidth = 2.dp)
            Text("正在读取配置…", Modifier.padding(start = 12.dp), fontSize = 12.sp, color = LocalPalette.current.muted)
        }
    }
}

@Composable
private fun ModeDialog(current: TunnelState.Mode, dismiss: () -> Unit, choose: (TunnelState.Mode) -> Unit) {
    val p = LocalPalette.current
    AlertDialog(onDismissRequest = dismiss,
        modifier = Modifier.border(.8.dp, p.border, RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
        containerColor = p.surface, titleContentColor = p.title, textContentColor = p.muted, tonalElevation = 0.dp,
        title = { Text("代理模式", fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            listOf(TunnelState.Mode.Rule, TunnelState.Mode.Global, TunnelState.Mode.Direct).let { modes ->
                (if (current == TunnelState.Mode.Script) modes + TunnelState.Mode.Script else modes).forEach { mode ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(12.dp))
                        .selectable(current == mode, role = Role.RadioButton, onClick = { choose(mode) }).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(current == mode, null, colors = RadioButtonDefaults.colors(selectedColor = p.accent, unselectedColor = p.muted))
                        Column(Modifier.padding(start = 10.dp)) {
                            Text(modeName(mode), fontSize = 14.sp, lineHeight = 20.sp, color = p.title, fontWeight = FontWeight.Medium)
                            Text(modeDescription(mode), fontSize = 11.sp, lineHeight = 16.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }
    }, confirmButton = { TextButton(dismiss, Modifier.heightIn(min = 48.dp)) { Text("关闭", fontSize = 13.sp, lineHeight = 18.sp, color = p.accent) } })
}

@Composable
private fun ProxySortDialog(current: ProxySort, dismiss: () -> Unit, choose: (ProxySort) -> Unit) {
    val p = LocalPalette.current
    AlertDialog(onDismissRequest = dismiss,
        modifier = Modifier.border(.8.dp, p.border, RoundedCornerShape(22.dp)), shape = RoundedCornerShape(22.dp),
        containerColor = p.surface, titleContentColor = p.title, textContentColor = p.muted, tonalElevation = 0.dp,
        title = { Text("排序方式", fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
            listOf(ProxySort.Default, ProxySort.Title, ProxySort.Delay).forEach { sort ->
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(12.dp))
                    .selectable(current == sort, role = Role.RadioButton, onClick = { choose(sort) }).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(current == sort, null, colors = RadioButtonDefaults.colors(selectedColor = p.accent, unselectedColor = p.muted))
                    Column(Modifier.padding(start = 10.dp)) {
                        Text(proxySortName(sort), fontSize = 14.sp, lineHeight = 20.sp, color = p.title, fontWeight = FontWeight.Medium)
                        Text(proxySortDescription(sort), fontSize = 11.sp, lineHeight = 16.sp, color = p.muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
    }, confirmButton = { TextButton(dismiss, Modifier.heightIn(min = 48.dp)) { Text("关闭", fontSize = 13.sp, lineHeight = 18.sp, color = p.accent) } })
}

private fun proxySortName(sort: ProxySort) = when (sort) {
    ProxySort.Default -> "配置顺序"
    ProxySort.Title -> "名称排序"
    ProxySort.Delay -> "延迟排序"
}
private fun proxySortDescription(sort: ProxySort) = when (sort) {
    ProxySort.Default -> "保持配置中的节点顺序"
    ProxySort.Title -> "按节点名称排序"
    ProxySort.Delay -> "按延迟排序，测速或刷新后顺序可能变化"
}

private fun modeName(mode: TunnelState.Mode) = when (mode) {
    TunnelState.Mode.Rule -> "规则模式"
    TunnelState.Mode.Global -> "全局模式"
    TunnelState.Mode.Direct -> "直连模式"
    TunnelState.Mode.Script -> "脚本模式"
}
private fun modeDescription(mode: TunnelState.Mode) = when (mode) {
    TunnelState.Mode.Rule -> "按规则智能分流，兼顾速度与体验"
    TunnelState.Mode.Global -> "所有流量使用选定的代理线路"
    TunnelState.Mode.Direct -> "所有流量直接连接网络"
    TunnelState.Mode.Script -> "按照配置中的脚本决定线路"
}
private fun formatBytes(bytes: Long): String {
    val b = bytes.coerceAtLeast(0).toDouble()
    return when {
        b >= 1099511627776.0 -> String.format(Locale.getDefault(), "%.1f TB", b / 1099511627776.0)
        b >= 1073741824.0 -> String.format(Locale.getDefault(), "%.1f GB", b / 1073741824.0)
        b >= 1048576.0 -> String.format(Locale.getDefault(), "%.1f MB", b / 1048576.0)
        b >= 1024.0 -> String.format(Locale.getDefault(), "%.1f KB", b / 1024.0)
        else -> "${b.toLong()} B"
    }
}
private fun expiryMillis(expiry: Long): Long = if (expiry in 1..9999999999L) expiry * 1000 else expiry
private fun formatExpiry(expiry: Long): String = DateFormat.getDateInstance(DateFormat.SHORT).format(Date(expiryMillis(expiry)))
