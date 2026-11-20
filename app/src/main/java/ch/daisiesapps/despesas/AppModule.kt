package ch.daisiesapps.despesas

import ch.daisiesapps.despesas.data.repositories.CategoryRepository
import ch.daisiesapps.despesas.data.repositories.ExpenseRepository
import ch.daisiesapps.despesas.data.repositories.SharedPrefsCategoryRepository
import ch.daisiesapps.despesas.data.repositories.SharedPrefsExpenseRepository
import ch.daisiesapps.despesas.data.viewModels.CreateExpenseViewModel
import ch.daisiesapps.despesas.data.viewModels.ExpenseListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<ExpenseRepository> { SharedPrefsExpenseRepository(androidContext()) }
    single<CategoryRepository> { SharedPrefsCategoryRepository(androidContext()) }

    viewModelOf(::CreateExpenseViewModel)
    viewModelOf(::ExpenseListViewModel)
}