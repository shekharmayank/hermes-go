package com.mnksh.hermesgo.domain.model

enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromString(raw: String): ThemeMode = when (raw.lowercase()) {
            "light" -> LIGHT
            "dark" -> DARK
            else -> SYSTEM
        }
    }
}
