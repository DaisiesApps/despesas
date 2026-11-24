package ch.daisiesapps.despesas

import androidx.room.Room
import ch.daisiesapps.despesas.data.repositories.CategoryRepository
import ch.daisiesapps.despesas.data.repositories.ExpenseRepository
import ch.daisiesapps.despesas.data.repositories.RoomCategoryRepository
import ch.daisiesapps.despesas.data.repositories.RoomExpenseRepository
import ch.daisiesapps.despesas.data.repositories.SettingsRepository
import ch.daisiesapps.despesas.data.repositories.SharedPrefsSettingsRepository
import ch.daisiesapps.despesas.data.viewModels.CreateExpenseViewModel
import ch.daisiesapps.despesas.data.viewModels.ExpenseListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "app.db").build()
    }
    single { get<AppDatabase>().expenseDao() }
    single { get<AppDatabase>().categoryDao() }

    single<ExpenseRepository> { RoomExpenseRepository(get()) }
    single<CategoryRepository> { RoomCategoryRepository(get()) }
    single<SettingsRepository> { SharedPrefsSettingsRepository(androidContext()) }

    viewModelOf(::CreateExpenseViewModel)
    viewModelOf(::ExpenseListViewModel)
}