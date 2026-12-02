package ch.daisiesapps.despesas.widget

import androidx.glance.action.ActionParameters

const val EXTRA_CATEGORY_ID = "category_id"
const val ACTION_NEW_EXPENSE = "ch.daisiesapps.despesas.NEW_EXPENSE"

val CategoryIdKey = ActionParameters.Key<String>(EXTRA_CATEGORY_ID)