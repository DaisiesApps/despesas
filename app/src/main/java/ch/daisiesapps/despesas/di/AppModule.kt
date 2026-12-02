package ch.daisiesapps.despesas.di

import androidx.room.Room
import ch.daisiesapps.despesas.data.local.AppDatabase
import ch.daisiesapps.despesas.data.repository.CategoryRepository
import ch.daisiesapps.despesas.data.repository.ExpenseRepository
import ch.daisiesapps.despesas.data.repository.RoomCategoryRepository
import ch.daisiesapps.despesas.data.repository.RoomExpenseRepository
import ch.daisiesapps.despesas.data.repository.SettingsRepository
import ch.daisiesapps.despesas.data.repository.SharedPrefsSettingsRepository
import ch.daisiesapps.despesas.ui.expense.create.CreateExpenseViewModel
import ch.daisiesapps.despesas.ui.expense.list.ExpenseListViewModel
import ch.daisiesapps.despesas.ui.settings.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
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

    viewModel { params ->
        val args = params.getOrNull<CreateExpenseArgs>() ?: CreateExpenseArgs()
        CreateExpenseViewModel(
            expenseId = args.expenseId,
            initialCategoryId = args.categoryId,
            get(),
            get(),
            get())
    }
    viewModelOf(::ExpenseListViewModel)
    viewModelOf(::SettingsViewModel)
}

data class CreateExpenseArgs(
    val expenseId: String? = null,
    val categoryId: String? = null
)