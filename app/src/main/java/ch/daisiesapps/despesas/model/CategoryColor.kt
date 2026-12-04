package ch.daisiesapps.despesas.model

enum class CategoryColor(val key: String) {
    Orange("orange"),
    Blue("blue"),
    Brown("brown"),
    Pink("pink"),
    Red("red"),
    Purple("purple"),
    Cyan("cyan"),
    Indigo("indigo"),
    Coral("coral"),
    Lime("lime"),
    Violet("violet"),
    Amber("amber"),
    Teal("teal"),
    Green("green"),
    BlueGrey("blue_grey");

    companion object {
        fun fromKey(key: String): CategoryColor = entries.firstOrNull { it.key == key } ?: BlueGrey
    }
}
