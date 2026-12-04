package com.github.kr328.clash.service

import android.content.Context
import com.github.kr328.clash.common.log.Log
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.bridge.Bridge
import kotlinx.serialization.json.*
import com.github.kr328.clash.core.model.*
import com.github.kr328.clash.service.data.Selection
import com.github.kr328.clash.service.data.SelectionDao
import com.github.kr328.clash.service.remote.IClashManager
import com.github.kr328.clash.service.remote.ILogObserver
import com.github.kr328.clash.service.store.ServiceStore
import com.github.kr328.clash.service.util.sendOverrideChanged
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.ReceiveChannel

/** Serialize DNS preparation with Binder reads and writes of native overrides. */
internal object ConfigurationOverrideLock

class ClashManager(private val context: Context) : IClashManager,
    CoroutineScope by CoroutineScope(Dispatchers.IO) {
    private val store = ServiceStore(context)
    private var logReceiver: ReceiveChannel<LogMessage>? = null

    override fun queryTunnelState(): TunnelState {
        return Clash.queryTunnelState()
    }

    override fun queryTrafficNow(): Long = Clash.queryTrafficNow()

    override fun queryTrafficTotal(): Long {
        return Clash.queryTrafficTotal()
    }

    override fun queryProxyGroupNames(excludeNotSelectable: Boolean): List<String> {
        return Clash.queryGroupNames(excludeNotSelectable)
    }

    override fun queryProxyGroup(name: String, proxySort: ProxySort): ProxyGroup {
        return Clash.queryGroup(name, proxySort)
    }

    override fun queryConfiguration(): UiConfiguration {
        return Clash.queryConfiguration()
    }

    override fun queryProviders(): ProviderList {
        return ProviderList(Clash.queryProviders())
    }

    override fun queryOverride(slot: Clash.OverrideSlot): ConfigurationOverride {
        return synchronized(ConfigurationOverrideLock) { Clash.queryOverride(slot) }
    }

    override fun patchSelector(group: String, name: String): Boolean {
        return Clash.patchSelector(group, name).also {
            val current = store.activeProfile ?: return@also

            if (it) {
                SelectionDao().setSelected(Selection(current, group, name))
            } else {
                SelectionDao().removeSelected(current, group)
            }
        }
    }

    override fun patchOverride(slot: Clash.OverrideSlot, configuration: ConfigurationOverride) {
        synchronized(ConfigurationOverrideLock) { Clash.patchOverride(slot, configuration) }

        context.sendOverrideChanged()
    }

    override fun clearOverride(slot: Clash.OverrideSlot) {
        synchronized(ConfigurationOverrideLock) { Clash.clearOverride(slot) }
        context.sendOverrideChanged()
    }

    /** Patch just the DNS mode, retaining all known and unknown override keys. */
    override fun patchDnsMode(mode: String?) = synchronized(ConfigurationOverrideLock) {
        require(mode == null || mode == "fake-ip" || mode == "redir-host" || mode == "normal")
        val slot = Clash.OverrideSlot.Persist.ordinal
        val root = Json.parseToJsonElement(Bridge.nativeReadOverride(slot)).jsonObject.toMutableMap()
        val existing = root["dns"]
        check(existing == null || existing == JsonNull || existing is JsonObject) { "DNS 覆写格式无效，请先检查覆写配置" }
        val dns = (existing as? JsonObject)?.toMutableMap() ?: mutableMapOf()
        if (mode == null) dns.remove("enhanced-mode") else dns["enhanced-mode"] = JsonPrimitive(mode)
        if (dns.isEmpty()) root.remove("dns") else root["dns"] = JsonObject(dns)
        val updated = JsonObject(root)
        Bridge.nativeWriteOverride(slot, updated.toString())
        check(Json.parseToJsonElement(Bridge.nativeReadOverride(slot)) == updated) { "DNS 模式保存失败，请重试" }
        context.sendOverrideChanged()
    }

    override suspend fun healthCheck(group: String) {
        return Clash.healthCheck(group).await()
    }

    override suspend fun updateProvider(type: Provider.Type, name: String) {
        return Clash.updateProvider(type, name).await()
    }

    override fun setLogObserver(observer: ILogObserver?) {
        synchronized(this) {
            logReceiver?.apply {
                cancel()

                Clash.forceGc()
            }

            if (observer != null) {
                logReceiver = Clash.subscribeLogcat().also { c ->
                    launch {
                        try {
                            while (isActive) {
                                observer.newItem(c.receive())
                            }
                        } catch (e: CancellationException) {
                            // intended behavior
                            // ignore
                        } catch (e: Exception) {
                            Log.w("UI crashed", e)
                        } finally {
                            withContext(NonCancellable) {
                                c.cancel()

                                Clash.forceGc()
                            }
                        }
                    }
                }
            }
        }
    }
}