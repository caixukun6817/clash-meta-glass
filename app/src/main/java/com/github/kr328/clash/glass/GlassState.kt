package com.github.kr328.clash.glass

import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.service.model.Profile

/** UI data comes from the original cross-process managers. No sample subscriptions or nodes. */
data class GlassGroup(val name: String, val selected: String, val selectable: Boolean, val proxies: List<Proxy>)

data class GlassState(
    val loading: Boolean = true,
    val running: Boolean = false,
    val busy: Boolean = false,
    val mode: TunnelState.Mode = TunnelState.Mode.Rule,
    val dnsMode: ConfigurationOverride.DnsEnhancedMode? = null,
    val dnsModeChanging: Boolean = false,
    val profiles: List<Profile> = emptyList(),
    val active: Profile? = null,
    val groups: List<GlassGroup> = emptyList(),
    val proxySort: ProxySort = ProxySort.Default,
    val uploadRate: String = "0 B/s",
    val downloadRate: String = "0 B/s",
    val uploaded: String = "0 B",
    val downloaded: String = "0 B",
    val total: String = "0 B",
    val history: List<Float> = emptyList(),
    val testingGroup: String? = null,
    val updatingProfiles: Set<String> = emptySet(),
    val error: String? = null,
    val theme: Int = 0,
    val material: Boolean = false,
    val glass: Boolean = true,
    val uiScale: Int = UiScale.DEFAULT,
)

sealed interface GlassAction {
    data object ToggleConnection : GlassAction
    data object Refresh : GlassAction
    data object AddProfile : GlassAction
    data object UpdateAll : GlassAction
    data object Logs : GlassAction
    data object Providers : GlassAction
    data object LegacyProfiles : GlassAction
    data object LegacyProxy : GlassAction
    data object AppSettings : GlassAction
    data object NetworkSettings : GlassAction
    data object OverrideSettings : GlassAction
    data object MetaSettings : GlassAction
    data object AccessControl : GlassAction
    data object Help : GlassAction
    data object DismissError : GlassAction
    data class Mode(val value: TunnelState.Mode) : GlassAction
    data class FakeIp(val value: Boolean?) : GlassAction
    data class SortProxies(val value: ProxySort) : GlassAction
    data class SelectProxy(val group: String, val name: String) : GlassAction
    data class TestGroup(val group: String) : GlassAction
    data class Activate(val profile: Profile) : GlassAction
    data class EditProfile(val profile: Profile) : GlassAction
    data class UpdateProfile(val profile: Profile) : GlassAction
    data class DeleteProfile(val profile: Profile) : GlassAction
    data class Theme(val value: Int) : GlassAction
    data class Material(val value: Boolean) : GlassAction
    data class Glass(val value: Boolean) : GlassAction
    data class Scale(val value: Int) : GlassAction
}
