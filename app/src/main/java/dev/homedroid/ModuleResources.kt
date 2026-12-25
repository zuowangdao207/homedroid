package dev.homedroid

import android.content.Context
import org.json.JSONObject

/** Typical memory and CPU use of a module, from assets/resources.json. */
data class ModuleResources(val ram: String, val cpu: String, val note: String) {
    /** "内存 150–200 MB · CPU 低": one localized line for cards and sheets. */
    fun summary(ctx: Context): String {
        val ramText = when (ram) {
            "model size + 0.3–1 GB" -> ctx.getString(R.string.apps_ui_ram_model)
            "20–40 MB idle, 100–250 MB while checking" -> ctx.getString(R.string.apps_ui_ram_idle_check)
            "up to 1 GB heap + Java overhead" -> ctx.getString(R.string.apps_ui_ram_java)
            else -> when {
                ram.startsWith("about ") -> ctx.getString(R.string.apps_ui_ram_about, ram.removePrefix("about "))
                ram.startsWith("under ") -> ctx.getString(R.string.apps_ui_ram_under, ram.removePrefix("under "))
                else -> ram
            }
        }
        val cpuText = when (cpu) {
            "low" -> ctx.getString(R.string.apps_ui_cpu_low)
            "medium" -> ctx.getString(R.string.apps_ui_cpu_medium)
            "high" -> ctx.getString(R.string.apps_ui_cpu_high)
            else -> cpu
        }
        return ctx.getString(R.string.apps_ui_resources_summary, ramText, cpuText)
    }

    fun json(): JSONObject = JSONObject().put("ram", ram).put("cpu", cpu).put("note", note)

    companion object {
        @Volatile private var cache: Map<String, ModuleResources>? = null

        fun all(ctx: Context): Map<String, ModuleResources> = cache
            ?: parse(ctx.assets.open("resources.json").bufferedReader().use { it.readText() }).also { cache = it }

        fun of(ctx: Context, id: String): ModuleResources? = all(ctx)[id]

        fun parse(json: String): Map<String, ModuleResources> {
            val o = JSONObject(json)
            return o.keys().asSequence().filterNot { it.startsWith("_") }.associateWith { id ->
                val r = o.getJSONObject(id)
                ModuleResources(r.getString("ram"), r.getString("cpu"), r.optString("note"))
            }
        }
    }
}
