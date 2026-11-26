package ch.daisiesapps.despesas.model

import kotlinx.serialization.Serializable

@Serializable
data class SettingEntry(
    val name: String,
    val value: String
)