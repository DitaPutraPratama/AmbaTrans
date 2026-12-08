package com.ambatrans.app.bubble

import com.ambatrans.app.data.SettingsStore

/** What the bubble menu lets the user change besides the mode. */
enum class Picker { ENGINE, SOURCE, TARGET }

/** Pure rules behind the bubble menu's engine and language pickers. */
object QuickChoices {
    /** ML Kit, every engine with an API key, and the current one even without a key. */
    fun engines(current: String, hasKey: (String) -> Boolean): List<String> =
        SettingsStore.ENGINES.filter { it == SettingsStore.ENGINE_MLKIT || it == current || hasKey(it) }

    /**
     * The pair after picking [code] on [side]. Picking the other side's language swaps the two;
     * returns null when that swap is impossible (the target cannot be "auto") or nothing changes.
     */
    fun pickLanguage(source: String, target: String, side: Picker, code: String): Pair<String, String>? {
        val next = when {
            side == Picker.SOURCE && code == target -> code to source
            side == Picker.SOURCE -> code to target
            code == source -> target to code
            else -> source to code
        }
        if (next.second == SettingsStore.AUTO || next == (source to target)) return null
        return next
    }
}
