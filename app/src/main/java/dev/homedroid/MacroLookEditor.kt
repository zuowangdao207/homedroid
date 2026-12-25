package dev.homedroid

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

/**
 * Appearance sheet for the deck, a profile or a page. Every change is written to the in-memory deck
 * and reported through [changed] so the deck behind the sheet previews it live; nothing is saved
 * until the caller's primary action, and cancelling restores the original.
 */
@SuppressLint("SetTextI18n")
internal class MacroLookEditor(
    private val ui: MobileUi,
    private val model: JSONObject,
    private val profile: JSONObject,
    private val page: JSONObject,
    private val pickAsset: (kind: String, square: Boolean, then: (String) -> Unit) -> Unit,
    private val changed: () -> Unit,
) {
    private var scope = 0
    private lateinit var body: LinearLayout
    private fun s(id: Int, vararg args: Any) = ui.activity.getString(id, *args)
    private fun owner(): JSONObject = when (scope) { 1 -> profile; 2 -> page; else -> model }
    private fun look(): JSONObject = owner().optJSONObject("look") ?: JSONObject().also { owner().put("look", it) }
    private fun group(name: String): JSONObject = look().optJSONObject(name) ?: JSONObject().also { look().put(name, it) }

    /** Sets (or, for null, clears) one option; empty groups disappear, and any hand edit clears the theme tag. */
    private fun set(group: String, key: String, value: Any?, rebuild: Boolean = false) {
        val g = group(group)
        if (value == null) g.remove(key) else g.put(key, value)
        if (g.length() == 0) look().remove(group)
        look().remove("theme")
        if (look().length() == 0) owner().remove("look")
        changed(); if (rebuild) build()
    }
    private fun get(group: String, key: String): Any? = owner().optJSONObject("look")?.optJSONObject(group)?.opt(key)?.takeIf { it != JSONObject.NULL }
    private fun num(group: String, key: String, default: Int) = (get(group, key) as? Number)?.toInt() ?: default

    fun show(onSave: (JSONObject) -> Boolean, onCancel: () -> Unit) {
        val sheet = ui.sheet(s(R.string.ml_title), s(R.string.ml_subtitle))
        body = sheet.body
        sheet.onClosed = onCancel
        build()
        sheet.actions(s(R.string.ml_save)) { onSave(model) }
        sheet.show()
    }

    private fun heading(text: String) = body.addView(ui.text(text, TypeStyle.TitleSmall, ui.p.primary), ui.lp(top = 24))
    private fun note(text: String) = body.addView(ui.text(text, TypeStyle.BodySmall, ui.p.onSurfaceVariant), ui.lp(top = 6))

    private fun slider(title: String, group: String, key: String, min: Int, max: Int, default: Int, unit: String) {
        val value = num(group, key, default)
        val label = ui.text("$title · $value$unit", TypeStyle.LabelLarge, ui.p.onSurfaceVariant)
        body.addView(label, ui.lp(top = 14, start = 4))
        body.addView(SeekBar(ui.activity).apply {
            this.max = max - min; progress = value - min
            progressTintList = ColorStateList.valueOf(ui.p.primary); thumbTintList = ColorStateList.valueOf(ui.p.primary)
            contentDescription = title
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar, p: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    label.text = "$title · ${p + min}$unit"; set(group, key, p + min)
                }
                override fun onStartTrackingTouch(bar: SeekBar) {}
                override fun onStopTrackingTouch(bar: SeekBar) {}
            })
        }, ui.lp(-1, ui.dp(40)))
    }

    private fun colorField(title: String, group: String, key: String, fallback: String?, help: String? = null, onSet: (String?) -> Unit = { set(group, key, it) }) {
        val initial = (get(group, key) as? String) ?: fallback.orEmpty()
        val field = ui.field(body, title, initial, hint = "#RRGGBB", supporting = help)
        field.edit.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val v = s.toString().trim()
                if (v.isEmpty()) { field.error(null); onSet(null) }
                else if (Regex("#[0-9a-fA-F]{6}").matches(v)) { field.error(null); onSet(v) }
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        val row = ui.row()
        listOf("#000000", "#101418", "#1B2230", "#285A78", "#67509B", "#A53E54", "#23765A", "#F1E7D0", "#FFFFFF").forEach { c ->
            row.addView(TextView(ui.activity).apply {
                text = "●"; textSize = 26f; gravity = Gravity.CENTER; setTextColor(Color.parseColor(c)); contentDescription = "$title $c"; isFocusable = true
                background = ui.ripple(ui.shape(ui.p.surfaceHigh, 12), ui.shape(Color.WHITE, 12))
                setOnClickListener { field.edit.setText(c) }
            }, ui.lp(0, ui.dp(44), 1f, start = 1, end = 1))
        }
        body.addView(row, ui.lp(top = 6))
    }

    private fun choiceButton(title: String, options: List<Pair<String, String>>, group: String, key: String, default: String, rebuild: Boolean = false, then: ((String) -> Unit)? = null) {
        val current = (get(group, key) as? String) ?: default
        body.addView(ui.button("$title · ${options.firstOrNull { it.first == current }?.second ?: current}", ButtonKind.Tonal, Icon.ChevronDown) {
            ui.choose(title, options.map { it.second to null }, options.indexOfFirst { it.first == current }) { i ->
                val v = options[i].first
                if (then != null) then(v) else set(group, key, v, rebuild = true)
            }
        }, ui.lp(top = 12))
    }

    private fun build() {
        body.removeAllViews()
        body.addView(ui.segmented(listOf(s(R.string.ml_seg_deck), s(R.string.ml_seg_profile), s(R.string.ml_seg_page)), scope) { scope = it; build() }.view, ui.lp(top = 8))
        note(when (scope) {
            1 -> s(R.string.ml_scope_profile, profile.optString("name"))
            2 -> s(R.string.ml_scope_page, page.optString("name"))
            else -> s(R.string.ml_scope_deck)
        })

        heading(s(R.string.ml_themes))
        val themes = ui.row()
        MacroLookCore.themes.forEach { t ->
            themes.addView(ui.chip(t.name) {
                owner().put("look", JSONObject(t.look.toString())); changed(); build()
            }, ui.lp(-2, -2, end = 6))
        }
        body.addView(android.widget.HorizontalScrollView(ui.activity).apply { isHorizontalScrollBarEnabled = false; addView(themes) })
        val tag = owner().optJSONObject("look")?.optString("theme").orEmpty()
        note(if (tag.isNotEmpty()) s(R.string.ml_theme_note_custom, MacroLookCore.theme(tag)?.name ?: tag) else s(R.string.ml_theme_note_pick))
        body.addView(ui.button(s(R.string.ml_reset), ButtonKind.DangerText, Icon.Refresh) { owner().remove("look"); changed(); build() }, ui.lp(top = 4))

        heading(s(R.string.ml_background))
        val types = listOf("app", "color", "gradient", "image", "oled")
        val type = (get("bg", "type") as? String) ?: "app"
        body.addView(ui.segmented(listOf(s(R.string.ml_bg_app), s(R.string.ml_bg_color), s(R.string.ml_bg_gradient), s(R.string.ml_bg_image), s(R.string.ml_bg_oled)), types.indexOf(type).coerceAtLeast(0)) { i ->
            when (types[i]) {
                "app" -> { look().remove("bg"); look().remove("theme"); if (look().length() == 0) owner().remove("look"); changed() }
                "color" -> { set("bg", "type", "color"); if (get("bg", "color") == null) set("bg", "color", "#101418") }
                "gradient" -> { set("bg", "type", "gradient"); if (get("bg", "colors") == null) set("bg", "colors", JSONArray(listOf("#1B2230", "#0E121A"))) }
                "image" -> set("bg", "type", "image")
                else -> set("bg", "type", "oled")
            }
            build()
        }.view, ui.lp(top = 8))
        when (type) {
            "color" -> colorField(s(R.string.ml_bg_color_title), "bg", "color", "#101418")
            "gradient" -> {
                val stops = (get("bg", "colors") as? JSONArray)?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: listOf("#1B2230", "#0E121A")
                fun write(list: List<String?>) { val v = list.filterNotNull(); if (v.size >= 2) set("bg", "colors", JSONArray(v)) }
                val edit = stops.toMutableList<String?>().also { while (it.size < 3) it.add(null) }
                for (i in 0 until 3) colorField(if (i < 2) s(R.string.ml_grad_color, i + 1) else s(R.string.ml_grad_color_optional), "bg", "colors", edit[i]) { v -> edit[i] = v; write(edit) }
                choiceButton(s(R.string.ml_angle), (0 until 8).map { (it * 45).toString() to "${it * 45}°" }, "bg", "angle", "135", then = { set("bg", "angle", it.toInt()); build() })
            }
            "image" -> {
                val image = get("bg", "image") as? String
                body.addView(ui.button(s(if (image == null) R.string.ml_choose_image else R.string.ml_change_image), ButtonKind.Tonal, Icon.Image) {
                    pickAsset("image", false) { id -> set("bg", "image", id, rebuild = true) }
                }, ui.lp(top = 12))
                if (image != null) {
                    slider(s(R.string.ml_blur), "bg", "blur", 0, 25, 0, "")
                    slider(s(R.string.ml_dim), "bg", "dim", 0, 90, 0, "%")
                } else note(s(R.string.ml_image_note))
            }
        }

        heading(s(R.string.ml_font))
        val families = listOf(
            "system" to s(R.string.ml_family_system), "sans" to s(R.string.ml_family_sans), "serif" to s(R.string.ml_family_serif),
            "mono" to s(R.string.ml_family_mono), "rounded" to s(R.string.ml_family_rounded), "condensed" to s(R.string.ml_family_condensed),
            "custom" to s(R.string.ml_family_custom),
        )
        choiceButton(s(R.string.ml_family), families, "font", "family", "system", then = { v ->
            if (v == "custom") pickAsset("font", false) { id -> look().remove("theme"); group("font").put("family", "custom").put("custom", id); changed(); build() }
            else { group("font").remove("custom"); set("font", "family", v, rebuild = true) }
        })
        if (get("font", "family") == "custom") note(s(R.string.ml_custom_font_note))
        choiceButton(s(R.string.ml_weight), listOf(300, 400, 500, 600, 700, 800, 900).map { it.toString() to when (it) {
            300 -> s(R.string.ml_weight_light); 400 -> s(R.string.ml_weight_regular); 500 -> s(R.string.ml_weight_medium)
            600 -> s(R.string.ml_weight_semibold); 700 -> s(R.string.ml_weight_bold); 800 -> s(R.string.ml_weight_extrabold)
            else -> s(R.string.ml_weight_black)
        } }, "font", "weight", "500", then = { set("font", "weight", it.toInt(), rebuild = true) })
        slider(s(R.string.ml_text_size), "font", "scale", 50, 200, 100, "%")
        choiceButton(s(R.string.ml_label_position), listOf("below" to s(R.string.ml_pos_below), "inside" to s(R.string.ml_pos_inside), "none" to s(R.string.ml_pos_none)), "font", "position", "below")
        colorField(s(R.string.ml_text_color), "font", "color", null, s(R.string.ml_text_color_help))
        body.addView(ui.switchRow(null, s(R.string.ml_uppercase), null, get("font", "upper") == true) { set("font", "upper", if (it) true else null) }.row.view, ui.lp(top = 8))

        heading(s(R.string.ml_keys))
        slider(s(R.string.ml_corner_radius), "key", "radius", 0, 40, 20, " dp")
        slider(s(R.string.ml_gap), "key", "gap", 0, 24, 6, " dp")
        slider(s(R.string.ml_border), "key", "border", 0, 6, 1, " dp")
        colorField(s(R.string.ml_border_color), "key", "borderColor", null, s(R.string.ml_border_color_help))
        slider(s(R.string.ml_glow), "key", "glow", 0, 100, 0, "%")
        slider(s(R.string.ml_shadow), "key", "shadow", 0, 100, 0, "%")
        colorField(s(R.string.ml_key_color), "key", "color", null, s(R.string.ml_key_color_help))
        body.addView(ui.switchRow(null, s(R.string.ml_key_gradient), null, get("key", "gradient") != false) { set("key", "gradient", if (it) null else false) }.row.view, ui.lp(top = 8))

        heading(s(R.string.ml_icons))
        slider(s(R.string.ml_icon_size), "icon", "size", 16, 64, 30, " dp")
        colorField(s(R.string.ml_icon_tint), "icon", "tint", null, s(R.string.ml_icon_tint_help))
    }
}