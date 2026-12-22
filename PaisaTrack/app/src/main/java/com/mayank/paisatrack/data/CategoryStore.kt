package com.mayank.paisatrack.data

import android.content.Context
import androidx.core.content.edit
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.CustomCategories
import com.mayank.paisatrack.domain.TxnType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The user's own categories, saved on the phone (a small private settings file) and loaded into
 * [CustomCategories] as soon as the app starts, before any entry is read. [changes] ticks on every change.
 */
class CategoryStore(private val load: () -> String, private val store: (String) -> Unit) {
    /** On the phone: a small private settings file. */
    constructor(context: Context) : this(
        { context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, "").orEmpty() },
        { s -> context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit { putString(KEY, s) } },
    )

    private val _changes = MutableStateFlow(0)
    val changes: StateFlow<Int> = _changes.asStateFlow()

    init {
        CustomCategories.list = CustomCategories.decode(load())
    }

    val list: List<Category> get() = CustomCategories.list

    enum class Problem { NAME, DUPLICATE, TOO_MANY }

    /** Adds a category; returns it, or the reason it could not be added. */
    fun add(name: String, type: TxnType, emoji: String): Result<Category> {
        val clean = CustomCategories.cleanName(name) ?: return Result.failure(Failure(Problem.NAME))
        if (list.size >= CustomCategories.MAX) return Result.failure(Failure(Problem.TOO_MANY))
        if (list.any { it.type == type && it.customName.equals(clean, ignoreCase = true) }) return Result.failure(Failure(Problem.DUPLICATE))
        val c = Category(CustomCategories.newCode(clean), type, emoji, CustomCategories.COLORS[list.size % CustomCategories.COLORS.size], clean)
        save(list + c)
        return Result.success(c)
    }

    fun edit(c: Category, name: String, emoji: String): Boolean {
        val clean = CustomCategories.cleanName(name) ?: return false
        if (list.any { it != c && it.type == c.type && it.customName.equals(clean, ignoreCase = true) }) return false
        save(list.map { if (it == c) Category(c.code, c.type, emoji, c.color, clean) else it })
        return true
    }

    /** Removes the category from the list. Move its entries first (ExpenseRepository.recategorize). */
    fun remove(c: Category) = save(list - c)

    /** Adds categories found in a backup file that are not here yet. */
    fun merge(found: List<Category>) {
        val new = found.filter { f -> list.none { it.code == f.code } }
        if (new.isNotEmpty()) save((list + new).take(CustomCategories.MAX))
    }

    private fun save(l: List<Category>) {
        CustomCategories.list = l
        store(CustomCategories.encode(l))
        _changes.value++
    }

    class Failure(val problem: Problem) : Exception(problem.name)

    private companion object {
        const val FILE = "custom_categories"
        const val KEY = "list"
    }
}
