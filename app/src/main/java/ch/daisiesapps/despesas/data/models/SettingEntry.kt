package ch.daisiesapps.despesas.data.models

import kotlinx.serialization.Serializable

@Serializable
data class SettingEntry(
    val name: String,
    val value: String
)