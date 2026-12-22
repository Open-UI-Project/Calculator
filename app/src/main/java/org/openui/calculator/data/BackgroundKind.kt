package org.openui.calculator.data

enum class BackgroundKind(val storageKey: String) {
    None("none"),
    Image("image"),
    Gif("gif"),
    Video("video");

    companion object {
        fun fromKey(key: String?): BackgroundKind =
            entries.firstOrNull { it.storageKey == key } ?: None
    }
}
