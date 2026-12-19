package com.ambatrans.app.bubble

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import com.ambatrans.app.R
import com.ambatrans.app.data.SettingsStore
import com.ambatrans.app.ocr.LanguageCatalog
import com.ambatrans.app.translate.AiProvider
import com.ambatrans.app.translate.ModelManager
import java.util.Locale

/** Content of the bubble menu: the main page (mode, engine, languages) and the picker lists. */
class MenuPages(private val context: Context, private val store: SettingsStore) {
    private val views = MenuViews(context)

    /** Mode cards pick right away; the engine and language cards open their picker via [onOpen]. */
    fun main(themed: Context, onMode: (String) -> Unit, onOpen: (Picker) -> Unit): View {
        val gap = views.dp(GAP_DP)
        val cards = listOf(
            views.card(
                themed,
                context.getString(R.string.mode_full),
                R.drawable.ic_mode_full,
                selected = store.translateMode == SettingsStore.MODE_FULL,
            ) { onMode(SettingsStore.MODE_FULL) },
            views.card(
                themed,
                context.getString(R.string.mode_region),
                R.drawable.ic_mode_region,
                selected = store.translateMode == SettingsStore.MODE_REGION,
            ) { onMode(SettingsStore.MODE_REGION) },
            views.card(
                themed,
                engineName(store.translateEngine),
                R.drawable.ic_engine,
                caption = context.getString(R.string.menu_engine),
            ) { onOpen(Picker.ENGINE) },
            views.card(
                themed,
                languageName(store.sourceLang),
                R.drawable.ic_stat_translate,
                caption = context.getString(R.string.menu_source),
            ) { onOpen(Picker.SOURCE) },
            views.card(
                themed,
                languageName(store.targetLang),
                R.drawable.ic_stat_translate,
                caption = context.getString(R.string.menu_target),
            ) { onOpen(Picker.TARGET) },
        )
        return LinearLayout(themed).apply {
            orientation = LinearLayout.VERTICAL
            cards.forEachIndexed { i, card -> addView(card, views.fullWidth(if (i > 0) gap else 0)) }
        }
    }

    /** A titled, scrollable list of choices; the current one is highlighted and scrolled into view. */
    fun picker(themed: Context, picker: Picker, onBack: () -> Unit, onPick: (String) -> Unit): View {
        val (title, current, choices) = when (picker) {
            Picker.ENGINE -> Triple(
                R.string.menu_engine,
                store.translateEngine,
                QuickChoices.engines(store.translateEngine) { store.apiKey(it).isNotBlank() }
                    .map { it to engineName(it) },
            )
            Picker.SOURCE -> Triple(R.string.menu_source, store.sourceLang, sourceLanguages())
            Picker.TARGET -> Triple(R.string.menu_target, store.targetLang, targetLanguages())
        }
        val list = LinearLayout(themed).apply { orientation = LinearLayout.VERTICAL }
        var selectedRow: View? = null
        choices.forEach { (value, label) ->
            val row = views.row(themed, label, selected = value == current) { onPick(value) }
            if (value == current) selectedRow = row
            list.addView(row, views.fullWidth())
        }
        val scroll = ScrollView(themed).apply {
            isVerticalScrollBarEnabled = true
            addView(list)
        }
        scroll.post { selectedRow?.let { scroll.scrollTo(0, it.top - it.height) } }
        val header = views.card(
            themed,
            context.getString(title),
            R.drawable.ic_back,
            onClick = onBack,
        ).apply {
            elevation = 0f
            contentDescription = context.getString(R.string.menu_back)
            minimumWidth = views.dp(PICKER_MIN_WIDTH_DP)
        }
        return views.panel(themed).apply {
            addView(header, views.fullWidth())
            addView(scroll, views.fullWidth())
        }
    }

    /**
     * Stores [value] picked in [picker] and returns the notice to display, or null when nothing
     * changed. An impossible language swap (target "auto") returns an error notice.
     */
    fun applyChoice(picker: Picker, value: String): ChoiceNotice? {
        if (picker == Picker.ENGINE) {
            if (value == store.translateEngine) return null
            store.set(SettingsStore.KEY_TRANSLATE_ENGINE, value)
            return ChoiceNotice(context.getString(R.string.toast_engine_changed, engineName(value)))
        }
        val (source, target) = store.sourceLang to store.targetLang
        val pair = QuickChoices.pickLanguage(source, target, picker, value)
        if (pair == null) {
            val current = if (picker == Picker.SOURCE) source else target
            if (value == current) return null
            return ChoiceNotice(context.getString(R.string.toast_same_language), error = true)
        }
        store.setLanguages(pair.first, pair.second)
        val message = context.getString(
            R.string.toast_languages_changed,
            languageName(pair.first),
            languageName(pair.second),
        )
        return ChoiceNotice(message)
    }

    fun engineName(engine: String): String = context.getString(
        when (AiProvider.of(engine)) {
            AiProvider.GROQ -> R.string.engine_groq
            AiProvider.GEMINI -> R.string.engine_gemini
            AiProvider.CEREBRAS -> R.string.engine_cerebras
            AiProvider.MISTRAL -> R.string.engine_mistral
            AiProvider.OPENAI -> R.string.engine_openai
            AiProvider.DEEPSEEK -> R.string.engine_deepseek
            null -> if (engine == SettingsStore.ENGINE_DEEPL) R.string.engine_deepl else R.string.engine_mlkit
        },
    )

    /** Indonesian language name from the platform's locale data, e.g. "en" -> "Inggris". */
    // ponytail: names come from ICU, so a few may differ from the Flutter list (lib/core/languages.dart).
    fun languageName(code: String): String {
        if (code == SettingsStore.AUTO) return context.getString(R.string.lang_auto)
        val name = Locale.forLanguageTag(code).getDisplayLanguage(INDONESIAN)
        return name.replaceFirstChar { it.titlecase(INDONESIAN) }
    }

    private fun sourceLanguages(): List<Pair<String, String>> =
        listOf(SettingsStore.AUTO to languageName(SettingsStore.AUTO)) +
            named(LanguageCatalog.sourceLanguages(ModelManager.supportedLanguages()))

    private fun targetLanguages() = named(ModelManager.supportedLanguages())

    private fun named(codes: List<String>) = codes.map { it to languageName(it) }.sortedBy { it.second }

    private companion object {
        const val GAP_DP = 8f
        const val PICKER_MIN_WIDTH_DP = 200f
        val INDONESIAN: Locale = Locale.forLanguageTag("id")
    }
}

data class ChoiceNotice(val message: String, val error: Boolean = false)
