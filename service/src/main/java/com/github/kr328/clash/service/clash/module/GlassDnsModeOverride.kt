package com.github.kr328.clash.service.clash.module

import java.io.File
import kotlinx.serialization.json.*
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.constructor.SafeConstructor

/** A reversible, session-only DNS overlay. User profiles and persistent resolvers are never rewritten. */
internal class GlassDnsModeOverride {
    private data class Field(val before: JsonElement?, val applied: JsonElement)
    private data class Scope(val before: JsonElement?, val fields: Map<String, Field>)
    private var owned: Map<String, Scope> = emptyMap()

    fun prepare(configuration: File, persisted: String, session: String): String {
        val root = Json.parseToJsonElement(session).jsonObject.toMutableMap()
        // External edits win: restore only values that still equal our last injection.
        for ((name, scope) in owned) {
            val current = root[name] as? JsonObject ?: continue
            val values = current.toMutableMap()
            for ((key, field) in scope.fields) {
                if (values[key] == field.applied) {
                    if (field.before == null) values.remove(key) else values[key] = field.before
                }
            }
            if (values.isNotEmpty()) root[name] = JsonObject(values)
            else when (scope.before) {
                null -> root.remove(name)
                JsonNull -> root[name] = JsonNull
                else -> root[name] = JsonObject(emptyMap())
            }
        }
        val saved = Json.parseToJsonElement(persisted).jsonObject
        val persistentDns = objectOrEmpty(saved["dns"])
        val modeValue = persistentDns["enhanced-mode"]
        val mode = if (modeValue == null || modeValue == JsonNull) null
            else (modeValue as? JsonPrimitive)?.content
        require(mode == null || mode in setOf("fake-ip", "redir-host", "normal")) { "不支持的 DNS 模式" }
        val next = mutableMapOf<String, Scope>()
        if (mode != null) {
            val sessionDns = objectOrEmpty(root["dns"])
            val enabled = booleanOrNull(sessionDns["enable"])
                ?: booleanOrNull(persistentDns["enable"])
                ?: profileDnsEnabled(configuration)
            fun inject(name: String, fields: Map<String, JsonElement>) {
                val before = root[name]
                val values = objectOrEmpty(before).toMutableMap()
                val changes = mutableMapOf<String, Field>()
                for ((key, value) in fields) {
                    if (values[key] != value) {
                        changes[key] = Field(values[key], value)
                        values[key] = value
                    }
                }
                if (changes.isNotEmpty()) {
                    root[name] = JsonObject(values)
                    next[name] = Scope(before, changes)
                }
            }
            val dns = if (enabled) mutableMapOf() else fallbackDns.toMutableMap()
            dns["enhanced-mode"] = JsonPrimitive(mode)
            inject("dns", dns)
            if (!enabled) inject("clash-for-android", mapOf("append-system-dns" to JsonPrimitive(true)))
        }
        // Commit ownership only after parsing and preparation both succeed.
        val result = JsonObject(root).toString()
        owned = next
        return result
    }

    private fun objectOrEmpty(value: JsonElement?): JsonObject {
        if (value == null || value == JsonNull) return JsonObject(emptyMap())
        require(value is JsonObject) { "DNS 覆写格式无效" }
        return value
    }

    private fun booleanOrNull(value: JsonElement?): Boolean? {
        if (value == null || value == JsonNull) return null
        require(value is JsonPrimitive && !value.isString && value.booleanOrNull != null) { "DNS 启用选项必须为布尔值" }
        return value.booleanOrNull
    }

    private fun profileDnsEnabled(configuration: File): Boolean {
        try {
            val options = LoaderOptions().apply {
                setMaxAliasesForCollections(4096)
                setNestingDepthLimit(80)
                setCodePointLimit(16 * 1024 * 1024)
            }
            val document = configuration.bufferedReader().use { Yaml(SafeConstructor(options)).load<Any?>(it) }
                ?: return false
            require(document is Map<*, *>)
            val dns = document["dns"] ?: return false
            require(dns is Map<*, *>)
            val enabled = dns["enable"] ?: return false
            require(enabled is Boolean)
            return enabled
        } catch (e: Exception) {
            throw IllegalArgumentException("无法读取 DNS 配置，请检查 YAML 格式；加密配置可先在覆写配置中明确启用 DNS", e)
        }
    }

    companion object {
        // Mirrors DefaultRawConfig().DNS plus native/config/process.go's disabled-DNS fallback.
        // Explicit null resets Go map/pointer fields; {} would merge instead of clearing them.
        private val fallbackDns: Map<String, JsonElement> = buildJsonObject {
            put("enable", true)
            put("prefer-h3", false)
            put("ipv6", false)
            put("ipv6-timeout", 100)
            put("use-hosts", true)
            put("use-system-hosts", true)
            put("respect-rules", false)
            put("nameserver", strings("223.5.5.5", "119.29.29.29", "8.8.4.4", "1.0.0.1"))
            put("fallback", JsonNull)
            put("fallback-filter", buildJsonObject {
                put("geoip", true)
                put("geoip-code", "CN")
                put("ipcidr", JsonArray(emptyList()))
                put("domain", JsonNull)
                put("geosite", JsonArray(emptyList()))
            })
            put("fallback-lazy-query", false)
            put("listen", "")
            put("listen-routing-mark", 0)
            put("fake-ip-range", "28.0.0.0/8")
            put("fake-ip-range6", "")
            put("fake-ip-filter", strings(
                "+.stun.*.*", "+.stun.*.*.*", "+.stun.*.*.*.*", "+.stun.*.*.*.*.*",
                "lens.l.google.com", "*.n.n.srv.nintendo.net", "+.stun.playstation.net",
                "xbox.*.*.microsoft.com", "*.*.xboxlive.com", "*.msftncsi.com",
                "*.msftconnecttest.com", "*.mcdn.bilivideo.cn", "WORKGROUP"))
            put("fake-ip-filter-mode", "blacklist")
            put("fake-ip-disable-mapping", false)
            put("fake-ip-ttl", 1)
            put("default-nameserver", strings("114.114.114.114", "223.5.5.5", "8.8.8.8", "1.0.0.1"))
            put("cache-algorithm", "")
            put("cache-max-size", 0)
            put("nameserver-policy", JsonNull)
            put("proxy-server-nameserver", JsonNull)
            put("proxy-server-nameserver-policy", JsonNull)
            put("direct-nameserver", JsonNull)
            put("direct-nameserver-follow-policy", false)
        }
        private fun strings(vararg values: String) = JsonArray(values.map(::JsonPrimitive))
    }
}
