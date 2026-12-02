package ch.daisiesapps.despesas.model

fun pickFrequent(all: List<Category>, frequentIds: List<String>, count: Int): List<Category> {
    val byId = all.associateBy { it.id }
    return (frequentIds.mapNotNull(byId::get) + all)
        .distinctBy { it.id }
        .take(count)
}