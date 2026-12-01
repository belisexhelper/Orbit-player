package com.orbitplayer.core

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** All user settings. Stored as one JSON object, so new fields get their default automatically. */
data class AppSettings(
    // Appearance
    val theme: String = "slate", // slate | oled | light (light: phone/tablet only)
    val fontScale: Float = 1.0f, // 0.9 | 1.0 | 1.15 | 1.3
    val livePreview: Boolean = false,
    val showChannelNumbers: Boolean = true,
    val cleanChannelNames: Boolean = false, // hide country prefixes like "RS:" (off = full names)
    val bannerSeconds: Int = 4,
    // Player
    val playerEngine: String = "auto", // auto (ExoPlayer, VLC when needed) | exo | vlc
    val buffer: String = "medium", // movies & series: small | medium | large | xlarge
    val liveBuffer: String = "medium", // live TV: fast | medium | large | xlarge
    /** live: raise the buffer for a server whose channels stall (by the length of each stall, up to 30 s) */
    val autoLiveBuffer: Boolean = true,
    val hardwareDecoding: Boolean = true,
    val streamFormat: String = "ts", // ts | m3u8 (Xtream live)
    val autoReconnect: Boolean = true,
    /** live: a connection that sends nothing for a few seconds is replaced right away (unstable servers) */
    val fastReconnect: Boolean = true,
    val aspect: String = "fit", // fit | fill | zoom
    val autoPlayNext: Boolean = true,
    // Subtitles
    val subtitlesByDefault: Boolean = false,
    val subtitleLanguage: String = "en",
    val subtitleSize: String = "normal", // small | normal | large
    val subtitleBackground: Boolean = true,
    // Parental
    val parentalPin: String = "",
    val hideAdult: Boolean = true,
    val adultKeywords: String = "xxx,adult,18+,for adults",
    // Data
    val playlistRefreshHours: Int = 24,
    val epgRefreshHours: Int = 12,
    val epgPastDays: Int = 7,
    // Startup
    val startOnLastChannel: Boolean = false,
    val autostartOnBoot: Boolean = false,
    val autoUpdateCheck: Boolean = true,
    val confirmExit: Boolean = true,
    val kioskMode: Boolean = false, // lock the device to the launcher (full lock on enrolled devices)
    // Which sections are shown (controlled from the panel)
    val showLive: Boolean = true,
    val showMovies: Boolean = true,
    val showSeries: Boolean = true,
    val showDownloads: Boolean = true,
    val showSpeedtest: Boolean = true,
    // The "Launcher & kiosk" settings section is hidden unless the panel turns it on.
    val showLauncherKiosk: Boolean = false,
) {
    /** Movies & series: how far ahead the player loads */
    val vodBufferMs: Int
        get() = when (buffer) {
            "small" -> 10_000
            "large" -> 60_000
            "xlarge" -> 120_000
            else -> 30_000
        }

    /** Live TV: how much the player collects before the picture starts (= the cushion for a bad connection) */
    val liveBufferMs: Int
        get() = when (liveBuffer) {
            "fast" -> 1_500
            "large" -> 6_000
            "xlarge" -> 10_000
            else -> 3_000
        }

    val adultWords: List<String> get() = adultKeywords.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }

    fun toJson(): JSONObject = JSONObject()
        .put("theme", theme).put("fontScale", fontScale.toDouble()).put("livePreview", livePreview)
        .put("showChannelNumbers", showChannelNumbers).put("stripChannelPrefix", cleanChannelNames).put("bannerSeconds", bannerSeconds)
        .put("playerEngine", playerEngine).put("buffer", buffer).put("liveBuffer", liveBuffer).put("autoLiveBuffer", autoLiveBuffer).put("hardwareDecoding", hardwareDecoding).put("streamFormat", streamFormat)
        .put("autoReconnect", autoReconnect).put("fastReconnect", fastReconnect).put("aspect", aspect).put("autoPlayNext", autoPlayNext)
        .put("subtitlesByDefault", subtitlesByDefault).put("subtitleLanguage", subtitleLanguage)
        .put("subtitleSize", subtitleSize).put("subtitleBackground", subtitleBackground)
        .put("parentalPin", parentalPin).put("hideAdult", hideAdult).put("adultKeywords", adultKeywords)
        .put("playlistRefreshHours", playlistRefreshHours).put("epgRefreshHours", epgRefreshHours).put("epgKeepPastDays", epgPastDays)
        .put("playLastChannelOnStart", startOnLastChannel).put("autostartOnBoot", autostartOnBoot).put("confirmExit", confirmExit).put("kioskMode", kioskMode).put("autoUpdateCheck", autoUpdateCheck)
        .put("showLive", showLive).put("showMovies", showMovies).put("showSeries", showSeries).put("showDownloads", showDownloads).put("showSpeedtest", showSpeedtest)
        .put("showLauncherKiosk", showLauncherKiosk)

    companion object {
        fun fromJson(o: JSONObject, defaults: AppSettings = AppSettings()): AppSettings = defaults.copy(
            theme = o.optString("theme", defaults.theme),
            fontScale = o.optDouble("fontScale", defaults.fontScale.toDouble()).toFloat().coerceIn(0.8f, 1.5f),
            livePreview = o.optBoolean("livePreview", defaults.livePreview),
            showChannelNumbers = o.optBoolean("showChannelNumbers", defaults.showChannelNumbers),
            cleanChannelNames = o.optBoolean("stripChannelPrefix", defaults.cleanChannelNames),
            bannerSeconds = o.optInt("bannerSeconds", defaults.bannerSeconds).coerceIn(2, 15),
            playerEngine = o.optString("playerEngine", defaults.playerEngine),
            buffer = o.optString("buffer", defaults.buffer),
            autoLiveBuffer = o.optBoolean("autoLiveBuffer", defaults.autoLiveBuffer),
            // before there were two settings, the one buffer setting was meant for live TV too
            liveBuffer = o.optString("liveBuffer", when (o.optString("buffer", "")) {
                "small" -> "fast"; "large" -> "large"; "xlarge" -> "xlarge"; else -> defaults.liveBuffer
            }),
            hardwareDecoding = o.optBoolean("hardwareDecoding", defaults.hardwareDecoding),
            streamFormat = o.optString("streamFormat", defaults.streamFormat),
            autoReconnect = o.optBoolean("autoReconnect", defaults.autoReconnect),
            fastReconnect = o.optBoolean("fastReconnect", defaults.fastReconnect),
            aspect = o.optString("aspect", defaults.aspect),
            autoPlayNext = o.optBoolean("autoPlayNext", defaults.autoPlayNext),
            subtitlesByDefault = o.optBoolean("subtitlesByDefault", defaults.subtitlesByDefault),
            subtitleLanguage = o.optString("subtitleLanguage", defaults.subtitleLanguage),
            subtitleSize = o.optString("subtitleSize", defaults.subtitleSize),
            subtitleBackground = o.optBoolean("subtitleBackground", defaults.subtitleBackground),
            parentalPin = o.optString("parentalPin", defaults.parentalPin),
            hideAdult = o.optBoolean("hideAdult", defaults.hideAdult),
            adultKeywords = o.optString("adultKeywords", defaults.adultKeywords),
            playlistRefreshHours = o.optInt("playlistRefreshHours", defaults.playlistRefreshHours).coerceIn(1, 24 * 14),
            epgRefreshHours = o.optInt("epgRefreshHours", defaults.epgRefreshHours).coerceIn(1, 24 * 7),
            epgPastDays = o.optInt("epgKeepPastDays", defaults.epgPastDays).coerceIn(0, 14),
            startOnLastChannel = o.optBoolean("playLastChannelOnStart", defaults.startOnLastChannel),
            autostartOnBoot = o.optBoolean("autostartOnBoot", defaults.autostartOnBoot),
            confirmExit = o.optBoolean("confirmExit", defaults.confirmExit),
            kioskMode = o.optBoolean("kioskMode", defaults.kioskMode),
            autoUpdateCheck = o.optBoolean("autoUpdateCheck", defaults.autoUpdateCheck),
            showLive = o.optBoolean("showLive", defaults.showLive),
            showMovies = o.optBoolean("showMovies", defaults.showMovies),
            showSeries = o.optBoolean("showSeries", defaults.showSeries),
            showDownloads = o.optBoolean("showDownloads", defaults.showDownloads),
            showSpeedtest = o.optBoolean("showSpeedtest", defaults.showSpeedtest),
            showLauncherKiosk = o.optBoolean("showLauncherKiosk", defaults.showLauncherKiosk),
        )
    }

    /** Merges settings pushed from the panel (nested shape: ui/player/subtitles/parental/data/app). */
    fun withServerSettings(s: JSONObject): AppSettings {
        val ui = s.optJSONObject("ui")
        val player = s.optJSONObject("player")
        val subs = s.optJSONObject("subtitles")
        val parental = s.optJSONObject("parental")
        val data = s.optJSONObject("data")
        val app = s.optJSONObject("app")
        fun themeMap(v: String?) = when (v) { "light" -> "light"; "dark" -> if (theme == "oled") "oled" else "slate"; else -> theme }
        fun aspectMap(v: String?) = when (v) { "fit", "fill", "zoom" -> v; else -> aspect }
        return copy(
            theme = themeMap(ui?.optString("theme")),
            showLive = ui?.optBoolean("showLive", showLive) ?: showLive,
            showMovies = ui?.optBoolean("showMovies", showMovies) ?: showMovies,
            showSeries = ui?.optBoolean("showSeries", showSeries) ?: showSeries,
            showDownloads = ui?.optBoolean("showDownloads", showDownloads) ?: showDownloads,
            showSpeedtest = ui?.optBoolean("showSpeedtest", showSpeedtest) ?: showSpeedtest,
            showLauncherKiosk = ui?.optBoolean("showLauncherKiosk", showLauncherKiosk) ?: showLauncherKiosk,
            playerEngine = player?.optString("engine")?.takeIf { it in listOf("exo", "vlc", "auto") } ?: playerEngine,
            hardwareDecoding = player?.optBoolean("hardwareDecoding", hardwareDecoding) ?: hardwareDecoding,
            autoReconnect = player?.optBoolean("autoReconnect", autoReconnect) ?: autoReconnect,
            aspect = aspectMap(player?.optString("aspect")),
            subtitlesByDefault = subs?.optBoolean("enabledByDefault", subtitlesByDefault) ?: subtitlesByDefault,
            subtitleLanguage = subs?.optString("preferredLanguage")?.takeIf { it.isNotBlank() } ?: subtitleLanguage,
            subtitleSize = subs?.optString("size")?.takeIf { it in listOf("small", "normal", "large") } ?: subtitleSize,
            subtitleBackground = subs?.optBoolean("background", subtitleBackground) ?: subtitleBackground,
            parentalPin = parental?.optString("pin") ?: parentalPin,
            hideAdult = parental?.optBoolean("hideAdultGroups", hideAdult) ?: hideAdult,
            adultKeywords = parental?.optString("adultKeywords")?.takeIf { it.isNotBlank() } ?: adultKeywords,
            playlistRefreshHours = data?.optInt("playlistRefreshHours", playlistRefreshHours)?.coerceIn(1, 24 * 14) ?: playlistRefreshHours,
            epgRefreshHours = data?.optInt("epgRefreshHours", epgRefreshHours)?.coerceIn(1, 24 * 7) ?: epgRefreshHours,
            epgPastDays = data?.optInt("epgDaysBack", epgPastDays)?.coerceIn(0, 14) ?: epgPastDays,
            autostartOnBoot = app?.optBoolean("autostartOnBoot", autostartOnBoot) ?: autostartOnBoot,
            startOnLastChannel = app?.optString("startScreen")?.let { it == "last_channel" } ?: startOnLastChannel,
        )
    }
}

/** Settings + small pieces of app state, kept in SharedPreferences. */
class Store(context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("orbit", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings = runCatching { AppSettings.fromJson(JSONObject(sp.getString("settings", "{}") ?: "{}")) }
        .getOrDefault(AppSettings())

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        sp.edit().putString("settings", next.toJson().toString()).apply()
    }

    /** Applies settings pushed from the management panel. */
    fun applyServerSettings(s: JSONObject) = update { it.withServerSettings(s) }

    fun replaceAll(s: AppSettings) = update { s }

    private fun str(k: String) = sp.getString(k, "") ?: ""
    private fun putStr(k: String, v: String) = sp.edit().putString(k, v).apply()

    var activePlaylistId: String
        get() = str("active_playlist")
        set(v) = putStr("active_playlist", v)

    var lastChannelKey: String
        get() = str("last_channel")
        set(v) = putStr("last_channel", v)

    var lastGroupKey: String
        get() = str("last_group")
        set(v) = putStr("last_group", v)

    /** Most recent first */
    var recentChannels: List<String>
        get() = jsonList("recent_channels")
        set(v) = putJsonList("recent_channels", v.take(20))

    var searchHistory: List<String>
        get() = jsonList("search_history")
        set(v) = putJsonList("search_history", v.take(15))

    var hiddenGroups: Set<String>
        get() = sp.getStringSet("hidden_groups", emptySet()) ?: emptySet()
        set(v) = sp.edit().putStringSet("hidden_groups", v).apply()

    var hiddenChannels: Set<String>
        get() = sp.getStringSet("hidden_channels", emptySet()) ?: emptySet()
        set(v) = sp.edit().putStringSet("hidden_channels", v).apply()

    var lockedGroups: Set<String>
        get() = sp.getStringSet("locked_groups", emptySet()) ?: emptySet()
        set(v) = sp.edit().putStringSet("locked_groups", v).apply()

    private fun jsonList(k: String): List<String> = runCatching {
        val a = JSONArray(sp.getString(k, "[]"))
        (0 until a.length()).map { a.getString(it) }
    }.getOrDefault(emptyList())

    private fun putJsonList(k: String, v: List<String>) = putStr(k, JSONArray(v).toString())

    /** For backup */
    fun exportState(): JSONObject = JSONObject()
        .put("settings", _settings.value.toJson())
        .put("hiddenGroups", JSONArray(hiddenGroups.toList()))
        .put("hiddenChannels", JSONArray(hiddenChannels.toList()))
        .put("lockedGroups", JSONArray(lockedGroups.toList()))

    fun importState(o: JSONObject) {
        o.optJSONObject("settings")?.let { replaceAll(AppSettings.fromJson(it)) }
        fun set(a: JSONArray?) = a?.let { arr -> (0 until arr.length()).map { arr.getString(it) }.toSet() }
        set(o.optJSONArray("hiddenGroups"))?.let { hiddenGroups = it }
        set(o.optJSONArray("hiddenChannels"))?.let { hiddenChannels = it }
        set(o.optJSONArray("lockedGroups"))?.let { lockedGroups = it }
    }
}
