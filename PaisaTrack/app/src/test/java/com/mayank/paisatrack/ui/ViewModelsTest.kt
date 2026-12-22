package com.mayank.paisatrack.ui

import com.mayank.paisatrack.domain.Budgets
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.PayMode
import com.mayank.paisatrack.domain.Txn
import com.mayank.paisatrack.domain.TxnType
import com.mayank.paisatrack.fakes.FakePreferences
import com.mayank.paisatrack.fakes.FakeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {
    @get:Rule val main = MainDispatcherRule()

    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = LocalDateTime.parse("2026-12-02T10:30")
    private val clock = Clock.fixed(now.atZone(zone).toInstant(), zone)
    private fun at(s: String) = LocalDateTime.parse(s).atZone(zone).toInstant().toEpochMilli()

    private val repo = FakeRepository()
    private val prefs = FakePreferences()

    private suspend fun seed() {
        repo.save(Txn(0, TxnType.EXPENSE, 30000, Category.FOOD, "Dosa", at("2026-12-01T13:00"), PayMode.UPI))
        repo.save(Txn(0, TxnType.EXPENSE, 1200000, Category.RENT, "", at("2026-12-01T09:00"), PayMode.BANK, "Priya"))
        repo.save(Txn(0, TxnType.INCOME, 5000000, Category.SALARY, "", at("2026-12-01T08:00"), PayMode.BANK))
        repo.save(Txn(0, TxnType.EXPENSE, 50000, Category.FOOD, "", at("2026-11-20T13:00"), PayMode.CASH))
    }

    // ------------------------------------------------------------ entry

    @Test fun newExpenseValidatesThenSavesWithCurrentTime() = runTest {
        val vm = EntryViewModel(repo, prefs, clock, 0, TxnType.EXPENSE, cats())
        advanceUntilIdle()
        vm.save(); assertEquals(EntryError.AMOUNT, vm.state.value.error)
        vm.setAmount("1,250.5"); vm.save(); assertEquals(EntryError.CATEGORY, vm.state.value.error)
        vm.setCategory(Category.GROCERY); vm.setNote("  milk   and bread "); vm.setMode(PayMode.CASH)
        vm.save(); advanceUntilIdle()
        assertTrue(vm.state.value.saved)
        val t = repo.txns.value.single()
        assertEquals(125050, t.amountPaise); assertEquals(Category.GROCERY, t.category)
        assertEquals("milk and bread", t.note); assertEquals(PayMode.CASH, t.mode)
        assertEquals(at("2026-12-02T10:30"), t.dateMillis)
    }

    @Test fun pastDateUsesNoonAndFutureDateIsRejected() = runTest {
        val vm = EntryViewModel(repo, prefs, clock, 0, TxnType.INCOME, cats())
        advanceUntilIdle()
        vm.setAmount("500"); vm.setCategory(Category.SALARY)
        vm.setDate(LocalDate.of(2026, 12, 3)); vm.save()
        assertEquals(EntryError.FUTURE_DATE, vm.state.value.error)
        vm.setDate(LocalDate.of(2026, 11, 28)); vm.save(); advanceUntilIdle()
        assertEquals(at("2026-11-28T12:00"), repo.txns.value.single().dateMillis)
    }

    @Test fun switchingTypeClearsCategoryOfOtherType() = runTest {
        val vm = EntryViewModel(repo, prefs, clock, 0, TxnType.EXPENSE, cats())
        advanceUntilIdle()
        vm.setCategory(Category.FOOD); vm.setType(TxnType.INCOME)
        assertNull(vm.state.value.category)
    }

    @Test fun editKeepsTimeAndDeleteRemoves() = runTest {
        seed()
        val id = repo.txns.value.first { it.note == "Dosa" }.id
        val vm = EntryViewModel(repo, prefs, clock, id, TxnType.EXPENSE, cats())
        advanceUntilIdle()
        assertEquals("300", vm.state.value.amount)
        vm.setAmount("320"); vm.save(); advanceUntilIdle()
        val t = repo.get(id)!!
        assertEquals(32000, t.amountPaise); assertEquals(at("2026-12-01T13:00"), t.dateMillis)
        val vm2 = EntryViewModel(repo, prefs, clock, id, TxnType.EXPENSE, cats())
        advanceUntilIdle(); vm2.delete(); advanceUntilIdle()
        assertNull(repo.get(id)); assertTrue(vm2.state.value.deleted)
    }

    // ------------------------------------------------------------ home

    @Test fun homeShowsMonthSummaryBudgetAndPerDay() = runTest {
        seed(); repo.budgets.value = Budgets(total = 1500000)
        val vm = HomeViewModel(repo, prefs, clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        advanceUntilIdle()
        val s = vm.state.value
        assertEquals(1230000, s.summary.expense); assertEquals(5000000, s.summary.income)
        assertEquals(270000, s.budget!!.left); assertEquals(30, s.daysLeft); assertEquals(9000, s.perDay)
        assertEquals(Category.RENT, s.topCategories.first().category)
        assertEquals(3, s.recent.size)
        vm.setMonth(YearMonth.of(2027, 1)); advanceUntilIdle()
        assertEquals(YearMonth.of(2026, 12), vm.state.value.month)
        vm.setMonth(YearMonth.of(2026, 11)); advanceUntilIdle()
        assertEquals(50000, vm.state.value.summary.expense); assertFalse(vm.state.value.isCurrentMonth)
    }

    // ------------------------------------------------------------ history

    @Test fun historyFiltersAndSearches() = runTest {
        seed()
        val vm = HistoryViewModel(repo, prefs, clock) { it.name }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        advanceUntilIdle()
        assertEquals(3, vm.state.value.days.sumOf { it.txns.size })
        vm.setFilter(TypeFilter.INCOME); advanceUntilIdle()
        assertEquals(listOf(Category.SALARY), vm.state.value.days.flatMap { it.txns }.map { it.category })
        vm.setFilter(TypeFilter.ALL); vm.setQuery("dosa"); advanceUntilIdle()
        assertEquals(-30000, vm.state.value.totalShown)
    }

    // ------------------------------------------------------------ budget

    @Test fun budgetRejectsBadInputAndBlankRemoves() = runTest {
        seed()
        val vm = BudgetViewModel(repo, clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        assertFalse(vm.setBudget(null, "abc"))
        assertTrue(vm.setBudget(Category.FOOD, "4,000")); advanceUntilIdle()
        assertEquals(400000L, repo.budgets.value.perCategory[Category.FOOD])
        val food = vm.state.value.rows.first()
        assertEquals(Category.FOOD, food.category); assertEquals(30000, food.spent)
        assertTrue(vm.setBudget(Category.FOOD, "")); advanceUntilIdle()
        assertTrue(repo.budgets.value.perCategory.isEmpty())
    }

    // ------------------------------------------------------------ settings

    @Test fun membersAddRenameRemove() = runTest {
        seed()
        val vm = SettingsViewModel(repo, prefs, clock, cats())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.addMember("Priya"); advanceUntilIdle()
        vm.addMember("priya"); advanceUntilIdle()
        assertEquals(SettingsEvent.MemberInvalid, vm.state.value.event); vm.consumeEvent()
        assertEquals(listOf("Priya"), prefs.state.value.members)
        vm.renameMember("Priya", "Priya S"); advanceUntilIdle()
        assertEquals(listOf("Priya S"), prefs.state.value.members)
        assertEquals("Priya S", repo.txns.value.first { it.category == Category.RENT }.member)
        vm.removeMember("Priya S"); advanceUntilIdle()
        assertTrue(prefs.state.value.members.isEmpty())
        assertTrue(repo.txns.value.all { it.member == "" })
    }

    @Test fun exportThenImportRestoresEverything() = runTest {
        seed(); repo.budgets.value = Budgets(1500000, mapOf(Category.FOOD to 400000))
        val vm = SettingsViewModel(repo, prefs, clock, cats())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        val csv = vm.exportCsv()
        repo.replaceAll(emptyList(), Budgets())
        vm.importCsv(csv); advanceUntilIdle()
        assertEquals(SettingsEvent.Imported(4, 0), vm.state.value.event)
        assertEquals(4, repo.txns.value.size)
        assertEquals(Budgets(1500000, mapOf(Category.FOOD to 400000)), repo.budgets.value)
        assertEquals(listOf("Priya"), prefs.state.value.members)
    }

    @Test fun importOfOtherFileChangesNothing() = runTest {
        seed()
        val vm = SettingsViewModel(repo, prefs, clock, cats())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.importCsv("hello,world"); advanceUntilIdle()
        assertEquals(SettingsEvent.ImportFailed, vm.state.value.event)
        assertEquals(4, repo.txns.value.size)
    }

    @Test fun onboardingIsRemembered() = runTest {
        val vm = RootViewModel(prefs)
        vm.finishOnboarding(); advanceUntilIdle()
        assertTrue(prefs.prefs.first().onboarded)
    }


    // ------------------------------------------------------------ item names and own categories

    @Test fun pastItemNamesAreSuggestedAndFillTheCategory() = runTest {
        seed()
        repo.save(Txn(0, TxnType.EXPENSE, 6000, Category.GROCERY, "Milk", at("2026-12-01T07:00"), PayMode.CASH))
        repo.save(Txn(0, TxnType.EXPENSE, 6000, Category.GROCERY, "Milk", at("2026-11-30T07:00"), PayMode.CASH))
        val vm = EntryViewModel(repo, prefs, clock, 0, TxnType.EXPENSE, cats())
        advanceUntilIdle()
        assertEquals(listOf("Milk", "Dosa"), vm.state.value.suggestions.map { it.name })
        vm.setNote("mi")
        val milk = vm.state.value.suggestions.single()
        vm.pickName(milk)
        assertEquals("Milk", vm.state.value.note)
        assertEquals(Category.GROCERY, vm.state.value.category)
        vm.setNote("Milk")
        assertTrue(vm.state.value.suggestions.isEmpty())
    }

    @Test fun ownCategoryCanBeAddedUsedAndDeleted() = runTest {
        val store = cats()
        val vm = EntryViewModel(repo, prefs, clock, 0, TxnType.EXPENSE, store)
        advanceUntilIdle()
        assertNull(vm.addCategory("  Tea  &  snacks ", "☕"))
        val tea = vm.state.value.category!!
        assertEquals("Tea & snacks", tea.customName)
        assertTrue(tea in vm.state.value.categories)
        assertEquals(com.mayank.paisatrack.data.CategoryStore.Problem.DUPLICATE, vm.addCategory("tea & SNACKS", "☕"))
        vm.setAmount("20"); vm.save(); advanceUntilIdle()
        assertEquals(tea, repo.txns.value.single().category)

        val settings = SettingsViewModel(repo, prefs, clock, store)
        settings.deleteCategory(tea); advanceUntilIdle()
        assertEquals(Category.OTHER_EXPENSE, repo.txns.value.single().category)
        assertTrue(store.list.isEmpty())
    }

    private fun cats() = com.mayank.paisatrack.data.CategoryStore({ "" }, {})
}

