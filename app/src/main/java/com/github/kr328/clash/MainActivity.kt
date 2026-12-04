package com.github.kr328.clash

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.github.kr328.clash.common.constants.Intents
import com.github.kr328.clash.common.util.intent
import com.github.kr328.clash.common.util.setUUID
import com.github.kr328.clash.common.util.ticker
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.core.util.trafficDownload
import com.github.kr328.clash.core.util.trafficTotal
import com.github.kr328.clash.core.util.trafficUpload
import com.github.kr328.clash.design.MainDesign
import com.github.kr328.clash.design.model.DarkMode
import com.github.kr328.clash.glass.*
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.clash.util.startClashService
import com.github.kr328.clash.util.stopClashService
import com.github.kr328.clash.util.withClash
import com.github.kr328.clash.util.withProfile
import kotlinx.coroutines.*
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/** Four native Compose pages backed by the existing VPN service and profile manager. */
class MainActivity : BaseActivity<MainDesign>() {
    private var screen by mutableStateOf(GlassState())
    private val refreshLock = Mutex()
    private val appearance by lazy { getSharedPreferences("glass_appearance", MODE_PRIVATE) }

    override suspend fun main() {
        screen = screen.copy(
            theme = when (uiStore.darkMode) { DarkMode.Auto -> 0; DarkMode.ForceLight -> 1; DarkMode.ForceDark -> 2 },
            material = appearance.getBoolean("material", false),
            glass = appearance.getBoolean("glass", true),
            uiScale = UiScale.read(this),
            proxySort = uiStore.proxySort,
        )
        setContentView(ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent { GlassApp(screen, ::dispatch) }
        })
        launch { safely { refresh() } }
        val ticks = ticker(1000)
        try {
            while (isActive) {
                select<Unit> {
                    events.onReceive { event ->
                        when (event) {
                            Event.ActivityStart -> {
                                screen = screen.copy(updatingProfiles = emptySet())
                                launch { safely { refresh() } }
                            }
                            Event.ServiceRecreated, Event.ClashStart, Event.ClashStop,
                            Event.ProfileLoaded, Event.ProfileChanged,
                            Event.ProfileUpdateCompleted, Event.ProfileUpdateFailed -> launch { safely { refresh() } }
                            else -> Unit
                        }
                    }
                    if (activityStarted && clashRunning) {
                        ticks.onReceive { safely { refreshTraffic() } }
                    }
                }
            }
        } finally { ticks.cancel() }
    }

    private suspend fun refresh() = refreshLock.withLock {
        val profiles = withProfile { queryAll() }
        val active = withProfile { queryActive() }
        val tunnel = withClash { queryTunnelState() }
        val dnsMode = withClash { queryOverride(Clash.OverrideSlot.Persist).dns.enhancedMode }
        val sort = uiStore.proxySort
        val groups = if (active != null) withClash {
            queryProxyGroupNames(false).map { name ->
                val group = queryProxyGroup(name, sort)
                GlassGroup(name, group.now, group.type == "Selector", group.proxies)
            }
        } else emptyList()
        val running = clashRunning
        screen = screen.copy(loading = false, running = running, profiles = profiles,
            active = active, mode = tunnel.mode, dnsMode = dnsMode, groups = groups, proxySort = sort)
        if (!running) screen = screen.copy(uploadRate = "0 B/s", downloadRate = "0 B/s", history = emptyList())
        else refreshTraffic()
    }

    private suspend fun refreshTraffic() {
        val (now, total) = withClash { queryTrafficNow() to queryTrafficTotal() }
        fun decode(v: Long): Float {
            val value = v and 0x3fffffffL
            val power = ((v ushr 30) and 3).toInt()
            return value.toFloat() * when (power) { 1 -> 1024f; 2 -> 1048576f; 3 -> 1073741824f; else -> 1f }
        }
        val sample = decode(now ushr 32) + decode(now and 0xffffffffL)
        screen = screen.copy(running = clashRunning, uploadRate = now.trafficUpload() + "/s",
            downloadRate = now.trafficDownload() + "/s", uploaded = total.trafficUpload(),
            downloaded = total.trafficDownload(), total = total.trafficTotal(),
            history = (screen.history + sample).takeLast(36))
    }

    private fun dispatch(action: GlassAction) {
        launch {
            safely {
                when (action) {
                    GlassAction.ToggleConnection -> toggleConnection()
                    GlassAction.Refresh -> refresh()
                    GlassAction.AddProfile -> open(NewProfileActivity::class.java)
                    GlassAction.LegacyProfiles -> open(ProfilesActivity::class.java)
                    GlassAction.LegacyProxy -> open(ProxyActivity::class.java)
                    GlassAction.Logs -> if (LogcatService.running) open(LogcatActivity::class.java) else open(LogsActivity::class.java)
                    GlassAction.Providers -> open(ProvidersActivity::class.java)
                    GlassAction.AppSettings -> open(AppSettingsActivity::class.java)
                    GlassAction.NetworkSettings -> open(NetworkSettingsActivity::class.java)
                    GlassAction.OverrideSettings -> open(OverrideSettingsActivity::class.java)
                    GlassAction.MetaSettings -> open(MetaFeatureSettingsActivity::class.java)
                    GlassAction.AccessControl -> open(AccessControlActivity::class.java)
                    GlassAction.Help -> open(HelpActivity::class.java)
                    GlassAction.DismissError -> screen = screen.copy(error = null)
                    GlassAction.UpdateAll -> {
                        screen.profiles.filter { it.imported && it.type != Profile.Type.File }.forEach { updateProfile(it) }
                    }
                    is GlassAction.Mode -> {
                        withClash {
                            val configuration = queryOverride(Clash.OverrideSlot.Session)
                            configuration.mode = action.value
                            patchOverride(Clash.OverrideSlot.Session, configuration)
                        }
                        screen = screen.copy(mode = action.value)
                    }
                    is GlassAction.FakeIp -> setFakeIpMode(action.value)
                    is GlassAction.SortProxies -> {
                        refreshLock.withLock { uiStore.proxySort = action.value }
                        refresh()
                    }
                    is GlassAction.SelectProxy -> selectProxy(action.group, action.name)
                    is GlassAction.TestGroup -> {
                        if (screen.testingGroup == null) {
                            screen = screen.copy(testingGroup = action.group)
                            try { withTimeout(90000) { withClash { healthCheck(action.group) } }; refresh() }
                            finally { screen = screen.copy(testingGroup = null) }
                        }
                    }
                    is GlassAction.Activate -> {
                        if (action.profile.imported) {
                            withProfile { setActive(action.profile) }; refresh()
                        } else startActivity(PropertiesActivity::class.intent.setUUID(action.profile.uuid))
                    }
                    is GlassAction.EditProfile -> startActivity(PropertiesActivity::class.intent.setUUID(action.profile.uuid))
                    is GlassAction.UpdateProfile -> updateProfile(action.profile)
                    is GlassAction.DeleteProfile -> {
                        withProfile { delete(action.profile.uuid) }; refresh()
                    }
                    is GlassAction.Theme -> {
                        uiStore.darkMode = when (action.value) { 1 -> DarkMode.ForceLight; 2 -> DarkMode.ForceDark; else -> DarkMode.Auto }
                        screen = screen.copy(theme = action.value)
                    }
                    is GlassAction.Material -> {
                        appearance.edit().putBoolean("material", action.value).apply()
                        screen = screen.copy(material = action.value)
                    }
                    is GlassAction.Glass -> {
                        appearance.edit().putBoolean("glass", action.value).apply()
                        screen = screen.copy(glass = action.value)
                    }
                    is GlassAction.Scale -> {
                        val percent = UiScale.normalize(action.value)
                        if (percent != screen.uiScale) {
                            UiScale.save(this@MainActivity, percent)
                            screen = screen.copy(uiScale = percent)
                            recreate()
                        }
                    }
                }
            }
        }
    }

    private suspend fun selectProxy(group: String, name: String) = refreshLock.withLock {
        val selected = withClash {
            check(patchSelector(group, name)) { "节点切换失败，请刷新后重试" }
            queryProxyGroup(group, ProxySort.Default).now
        }
        // Retain the displayed lists and scroll anchors when only selection changes.
        screen = screen.copy(groups = screen.groups.map {
            if (it.name == group) it.copy(selected = selected) else it
        })
        check(selected == name) { "节点切换未生效，请刷新后重试" }
    }

    private suspend fun setFakeIpMode(enabled: Boolean?) {
        if (screen.loading || screen.dnsModeChanging) return
        screen = screen.copy(dnsModeChanging = true, error = null)
        try {
            refreshLock.withLock {
                val requested = when (enabled) { true -> "fake-ip"; false -> "redir-host"; null -> null }
                val saved = withClash {
                    patchDnsMode(requested)
                    queryOverride(Clash.OverrideSlot.Persist).dns.enhancedMode
                }
                val expected = when (enabled) {
                    true -> com.github.kr328.clash.core.model.ConfigurationOverride.DnsEnhancedMode.FakeIp
                    false -> com.github.kr328.clash.core.model.ConfigurationOverride.DnsEnhancedMode.Mapping
                    null -> null
                }
                check(saved == expected) { "DNS 模式保存失败，请重试" }
                screen = screen.copy(dnsMode = saved)
            }
        } finally {
            screen = screen.copy(dnsModeChanging = false)
        }
    }

    private suspend fun updateProfile(profile: Profile) {
        val key = profile.uuid.toString()
        if (key in screen.updatingProfiles || profile.type == Profile.Type.File || !profile.imported) return
        screen = screen.copy(updatingProfiles = screen.updatingProfiles + key)
        try { withProfile { update(profile.uuid) } }
        catch (e: Exception) { screen = screen.copy(updatingProfiles = screen.updatingProfiles - key); throw e }
    }

    private suspend fun toggleConnection() {
        if (screen.busy) return
        if (!clashRunning && screen.active?.imported != true) {
            screen = screen.copy(error = "请先到「订阅」添加并启用一份配置")
            return
        }
        screen = screen.copy(busy = true, error = null)
        try {
            if (clashRunning) stopClashService()
            else {
                val request = startClashService()
                if (request != null) {
                    val result = startActivityForResult(ActivityResultContracts.StartActivityForResult(), request)
                    if (result.resultCode == RESULT_OK) startClashService()
                    else screen = screen.copy(error = "未获得 VPN 授权，连接未启动")
                }
            }
            delay(500)
            refresh()
        } finally { screen = screen.copy(busy = false) }
    }

    private suspend fun safely(block: suspend () -> Unit) {
        try { block() }
        catch (e: TimeoutCancellationException) { screen = screen.copy(loading = false, error = "操作超时，请稍后重试") }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { screen = screen.copy(loading = false, error = e.message ?: "操作失败，请稍后重试") }
    }

    private fun open(type: Class<*>) { startActivity(Intent(this, type)) }

    override fun onStopped(cause: String?) {
        super.onStopped(null)
        if (cause != null) screen = screen.copy(error = cause)
    }

    override fun onProfileUpdateCompleted(uuid: UUID?) {
        super.onProfileUpdateCompleted(uuid)
        screen = screen.copy(updatingProfiles = screen.updatingProfiles - uuid.toString())
        if (activityStarted) Toast.makeText(this, "订阅已更新", Toast.LENGTH_SHORT).show()
    }

    override fun onProfileUpdateFailed(uuid: UUID?, reason: String?) {
        super.onProfileUpdateFailed(uuid, reason)
        screen = screen.copy(updatingProfiles = screen.updatingProfiles - uuid.toString(), error = reason ?: "订阅更新失败")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= 33) {
            val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        setupShortcuts()
    }

    private fun setupShortcuts() {
        if (uiStore.hideAppIcon) return
        val flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or Intent.FLAG_ACTIVITY_NO_ANIMATION
        val shortcuts = listOf(
            Triple("toggle_clash", Intents.ACTION_TOGGLE_CLASH, "切换连接"),
            Triple("start_clash", Intents.ACTION_START_CLASH, "启动连接"),
            Triple("stop_clash", Intents.ACTION_STOP_CLASH, "断开连接"),
        ).mapIndexed { rank, (id, action, label) ->
            ShortcutInfoCompat.Builder(this, id).setShortLabel(label).setLongLabel(label)
                .setIcon(IconCompat.createWithResource(this, R.drawable.ic_toggle_all))
                .setIntent(Intent(action).setClassName(this, ExternalControlActivity::class.java.name).addFlags(flags))
                .setRank(rank).build()
        }
        ShortcutManagerCompat.setDynamicShortcuts(this, shortcuts)
    }
}
