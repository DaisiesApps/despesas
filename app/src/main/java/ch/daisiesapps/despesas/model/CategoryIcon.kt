package ch.daisiesapps.despesas.model

enum class CategoryIcon(val key: String) {
    Food("food"),
    Transport("transport"),
    Home("home"),
    Shopping("shopping"),
    Health("health"),
    Leisure("leisure"),
    Travel("travel"),
    Education("education"),
    Gift("gift"),
    Pets("pets"),
    Clothing("clothing"),
    Energy("energy"),
    Phone("phone"),
    Bills("bills"),
    Other("other");

    companion object {
        fun fromKey(key: String): CategoryIcon = entries.firstOrNull { it.key == key } ?: Other
    }
}
