package dev.homedroid

import android.content.Context

/** Stable JSON names for the shared Path-based icon system (no duplicate drawables), with search keywords. */
object MacroIcons {
    class Entry(val name: String, val icon: Icon, val keywords: String)
    private fun e(name: String, icon: Icon, keywords: String = "") = Entry(name, icon, keywords)
    val list = listOf(
        e("mic", Icon.Mic, "microphone audio record voice"), e("mic-off", Icon.MicOff, "mute microphone silent"),
        e("camera", Icon.Camera, "photo picture webcam"), e("video", Icon.Video, "film movie record stream"),
        e("image", Icon.Image, "picture photo gallery"), e("headphones", Icon.Headphones, "audio listen music"),
        e("volume-up", Icon.VolumeUp, "louder sound speaker"), e("volume-down", Icon.VolumeDown, "quieter sound speaker"),
        e("volume-mute", Icon.VolumeMute, "silent sound off"), e("music", Icon.Music, "song note audio"),
        e("play", Icon.Play, "start media"), e("pause", Icon.Pause, "media hold"), e("stop", Icon.Stop, "media end square"),
        e("next", Icon.Next, "skip forward track"), e("previous", Icon.Previous, "back rewind track"),
        e("lock", Icon.Lock, "secure private"), e("key", Icon.Key, "password secret"), e("fingerprint", Icon.Fingerprint, "biometric identity"),
        e("shield", Icon.Shield, "security protect"), e("screenshot", Icon.Screenshot, "capture screen snip"),
        e("browser", Icon.Globe, "web internet chrome firefox"), e("terminal", Icon.Terminal, "console shell command cli"),
        e("code", Icon.Code, "develop programming"), e("folder", Icon.Folder, "directory files open"),
        e("copy", Icon.Copy, "duplicate clipboard"), e("paste", Icon.Paste, "clipboard insert"),
        e("undo", Icon.Undo, "back revert"), e("redo", Icon.Redo, "forward repeat"), e("edit", Icon.Edit, "pencil write change"),
        e("home", Icon.Home, "house start"), e("light", Icon.Light, "lamp bulb idea"), e("sun", Icon.Sun, "bright day weather"),
        e("moon", Icon.Moon, "night dark sleep"), e("power", Icon.Power, "shutdown off on"), e("bolt", Icon.Bolt, "lightning flash energy fast"),
        e("plus", Icon.Plus, "add new"), e("minus", Icon.Minus, "remove subtract"), e("check", Icon.Check, "done ok tick yes"),
        e("close", Icon.Close, "cancel x no"), e("keyboard", Icon.Keyboard, "type keys"), e("mouse", Icon.Mouse, "click pointer"),
        e("gamepad", Icon.Gamepad, "game controller play"), e("heart", Icon.Heart, "love like favorite"), e("star", Icon.Sparkle, "sparkle favorite magic"),
        e("favorite", Icon.Star, "star rating bookmark"), e("search", Icon.Search, "find magnify zoom"), e("settings", Icon.Settings, "gear options preferences"),
        e("tune", Icon.Tune, "sliders adjust mixer equalizer"), e("refresh", Icon.Refresh, "reload sync update"),
        e("download", Icon.Download, "save get"), e("share", Icon.Share, "send export"), e("link", Icon.Link, "url chain"),
        e("clock", Icon.Clock, "time timer watch"), e("calendar", Icon.Calendar, "date schedule event"), e("bell", Icon.Bell, "notification alarm alert"),
        e("mail", Icon.Mail, "email letter message"), e("chat", Icon.Chat, "message talk discord slack comment"),
        e("phone", Icon.Phone, "mobile call"), e("computer", Icon.Dock, "pc desktop monitor screen"), e("server", Icon.Server, "host nas rack"),
        e("cloud", Icon.Cloud, "sync online weather"), e("wifi", Icon.Wifi, "wireless network signal"), e("network", Icon.Network, "lan traffic"),
        e("plug", Icon.Plug, "power socket"), e("battery", Icon.Battery, "charge energy"), e("cpu", Icon.Cpu, "processor chip"),
        e("memory", Icon.Memory, "ram"), e("storage", Icon.Storage, "disk drive database"), e("thermometer", Icon.Thermometer, "temperature heat"),
        e("eye", Icon.Eye, "view show visible"), e("info", Icon.Info, "help about"), e("warning", Icon.Warning, "caution danger triangle"),
        e("alert", Icon.Alert, "error problem exclamation"), e("trash", Icon.Trash, "delete bin remove"), e("bookmark", Icon.Bookmark, "save tag"),
        e("flag", Icon.Flag, "mark report"), e("pin", Icon.Pin, "location map place"), e("cart", Icon.Cart, "shop buy store"),
        e("gift", Icon.Gift, "present reward"), e("swatch", Icon.Swatch, "palette color paint theme"), e("contrast", Icon.Contrast, "theme dark light"),
        e("apps", Icon.Apps, "grid launcher windows"), e("grid", Icon.Keypad, "keypad deck macro"), e("page", Icon.Layers, "layers stack"),
        e("nodes", Icon.Nodes, "graph connect share"), e("logs", Icon.Logs, "list text lines"), e("open", Icon.OpenExternal, "launch external"),
        e("back", Icon.Undo, "return previous"),
    )
    val all = linkedMapOf<String, Icon>().apply { list.forEach { put(it.name, it.icon) } }
    fun get(name: String): Icon = all[name] ?: Icon.Keypad
    /** Chinese labels shown in the picker; saved values keep the stable English names. */
    private val zhNames = mapOf(
        "mic" to "麦克风", "mic-off" to "关闭麦克风", "camera" to "摄像头", "video" to "视频",
        "image" to "图片", "headphones" to "耳机", "volume-up" to "音量加", "volume-down" to "音量减",
        "volume-mute" to "静音", "music" to "音乐", "play" to "播放", "pause" to "暂停",
        "stop" to "停止", "next" to "下一曲", "previous" to "上一曲", "lock" to "锁定",
        "key" to "钥匙", "fingerprint" to "指纹", "shield" to "盾牌", "screenshot" to "截屏",
        "browser" to "浏览器", "terminal" to "终端", "code" to "代码", "folder" to "文件夹",
        "copy" to "复制", "paste" to "粘贴", "undo" to "撤销", "redo" to "重做",
        "edit" to "编辑", "home" to "主页", "light" to "灯", "sun" to "太阳",
        "moon" to "月亮", "power" to "电源", "bolt" to "闪电", "plus" to "加号",
        "minus" to "减号", "check" to "对勾", "close" to "关闭", "keyboard" to "键盘",
        "mouse" to "鼠标", "gamepad" to "游戏手柄", "heart" to "爱心", "star" to "闪光",
        "favorite" to "收藏", "search" to "搜索", "settings" to "设置", "tune" to "调节",
        "refresh" to "刷新", "download" to "下载", "share" to "分享", "link" to "链接",
        "clock" to "时钟", "calendar" to "日历", "bell" to "铃铛", "mail" to "邮件",
        "chat" to "聊天", "phone" to "手机", "computer" to "电脑", "server" to "服务器",
        "cloud" to "云", "wifi" to "Wi-Fi", "network" to "网络", "plug" to "插头",
        "battery" to "电池", "cpu" to "处理器", "memory" to "内存", "storage" to "存储",
        "thermometer" to "温度计", "eye" to "眼睛", "info" to "信息", "warning" to "警告",
        "alert" to "提醒", "trash" to "回收站", "bookmark" to "书签", "flag" to "旗帜",
        "pin" to "图钉", "cart" to "购物车", "gift" to "礼物", "swatch" to "调色板",
        "contrast" to "深浅对比", "apps" to "应用", "grid" to "九宫格", "page" to "页面",
        "nodes" to "节点", "logs" to "日志", "open" to "外部打开", "back" to "返回",
    )
    fun label(ctx: Context, name: String): String {
        val locales = ctx.resources.configuration.locales
        val chinese = locales.size() > 0 && locales.get(0).language.startsWith("zh")
        return if (chinese) zhNames[name] ?: name else name
    }
    /** Case-insensitive match of every word of [query] against the name, keywords or Chinese label; blank lists everything. */
    fun search(query: String): List<Entry> {
        val words = query.lowercase().split(' ', '-').filter { it.isNotBlank() }
        return list.filter { en ->
            val hay = en.name + " " + en.keywords + " " + (zhNames[en.name] ?: "")
            words.all { w -> hay.contains(w) }
        }
    }
}
