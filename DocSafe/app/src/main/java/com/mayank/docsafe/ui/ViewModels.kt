package com.mayank.docsafe.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.docsafe.data.DocRepository
import com.mayank.docsafe.data.PhotoStore
import com.mayank.docsafe.data.prefs.PreferenceStore
import com.mayank.docsafe.domain.Category
import com.mayank.docsafe.domain.Doc
import com.mayank.docsafe.domain.Expiry
import com.mayank.docsafe.domain.Photo
import com.mayank.docsafe.domain.Status
import com.mayank.docsafe.domain.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

// ---------------------------------------------------------------- documents (home)

data class DocsState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val attention: List<Doc> = emptyList(),
    val shown: List<Doc> = emptyList(),
    val owners: List<String> = emptyList(),
    val owner: String? = null,
    val query: String = "",
    val total: Int = 0,
    val expired: Int = 0,
    val soon: Int = 0,
    val photoCount: Map<Long, Int> = emptyMap(),
    val remindersOn: Boolean = true,
)

class DocsViewModel(repo: DocRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val owner = MutableStateFlow<String?>(null)
    private val query = MutableStateFlow("")

    val state: StateFlow<DocsState> = combine(repo.docs, repo.photoRows, prefs.prefs, owner, query) { d, ph, p, o, q ->
        val today = LocalDate.now(clock)
        val owners = d.map { it.owner }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }.sortedBy { it.lowercase() }
        val sel = o?.takeIf { want -> owners.any { it.equals(want, true) } }
        val needle = q.trim().lowercase()
        val shown = d.filter { sel == null || it.owner.equals(sel, true) }
            .filter { needle.isEmpty() || it.title.lowercase().contains(needle) || it.owner.lowercase().contains(needle) || it.number.lowercase().contains(needle) }
        DocsState(
            false, today, Expiry.attention(d, today), shown, owners, sel, q, d.size,
            d.count { Expiry.status(it, today) == Status.EXPIRED }, d.count { Expiry.status(it, today) == Status.SOON },
            ph.groupingBy { it.docId }.eachCount(), p.remindersOn,
        )
    }.stateIn(viewModelScope, WhileSubscribed, DocsState())

    fun setOwner(o: String?) { owner.value = o }
    fun setQuery(v: String) { query.value = v.take(40) }
}

// ---------------------------------------------------------------- one document

data class DocState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val doc: Doc? = null, val photos: List<Photo> = emptyList(), val busy: Boolean = false)

class DocViewModel(private val repo: DocRepository, private val store: PhotoStore, private val clock: Clock, private val id: Long) : ViewModel() {
    private val busy = MutableStateFlow(false)
    /** Set when a picked file could not be read as a picture. */
    val photoFailed = MutableStateFlow(false)

    val state: StateFlow<DocState> = combine(repo.docs, repo.photoRows, busy) { d, p, b ->
        DocState(false, LocalDate.now(clock), d.firstOrNull { it.id == id }, p.filter { it.docId == id }, b)
    }.stateIn(viewModelScope, WhileSubscribed, DocState())

    fun addPhoto(uri: Uri) = viewModelScope.launch {
        if (state.value.photos.size >= Validation.PHOTOS_MAX) return@launch
        busy.value = true
        val name = store.import(uri)
        if (name == null) photoFailed.value = true else repo.addPhoto(id, name)
        busy.value = false
    }

    fun deletePhoto(p: Photo) = viewModelScope.launch { repo.deletePhoto(p) }
    fun renew(d: LocalDate) = viewModelScope.launch { repo.setExpiry(id, d) }
    fun deleteDoc() = viewModelScope.launch { repo.deleteDoc(id) }
}

// ---------------------------------------------------------------- document edit

data class DocEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val title: String = "", val category: Category = Category.ID, val owner: String = "", val number: String = "",
    val hasExpiry: Boolean = true, val expiry: LocalDate = LocalDate.MIN, val remindDays: Int = 30, val note: String = "",
    val created: LocalDate = LocalDate.MIN, val owners: List<String> = emptyList(),
    val titleError: Boolean = false, val savedId: Long? = null,
)

class DocEditViewModel(private val repo: DocRepository, clock: Clock, private val id: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(DocEditState(expiry = today.plusYears(1), created = today))
    val state: StateFlow<DocEditState> = _s.asStateFlow()
    private var remindTouched = false

    init {
        viewModelScope.launch {
            val owners = repo.snapshot().map { it.owner }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }.sortedBy { it.lowercase() }
            val d = if (id > 0) repo.doc(id) else null
            _s.update {
                if (d == null) it.copy(loading = false, owners = owners)
                else it.copy(loading = false, isEdit = true, title = d.title, category = d.category, owner = d.owner, number = d.number,
                    hasExpiry = d.expiry != null, expiry = d.expiry ?: today.plusYears(1), remindDays = d.remindDays, note = d.note,
                    created = d.created, owners = owners).also { remindTouched = true }
            }
        }
    }

    fun setTitle(v: String) = _s.update { it.copy(title = v.take(Validation.TITLE_MAX), titleError = false) }
    /** Picking a type also suggests how early to remind, until the user picks that themselves. */
    fun setCategory(c: Category) = _s.update { it.copy(category = c, remindDays = if (remindTouched) it.remindDays else c.remindDays) }
    fun setOwner(v: String) = _s.update { it.copy(owner = v.take(Validation.OWNER_MAX)) }
    fun setNumber(v: String) = _s.update { it.copy(number = v.take(Validation.NUMBER_MAX)) }
    fun setHasExpiry(v: Boolean) = _s.update { it.copy(hasExpiry = v) }
    fun setExpiry(d: LocalDate) = _s.update { it.copy(expiry = d) }
    fun setRemindDays(v: Int) { remindTouched = true; _s.update { it.copy(remindDays = v) } }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val title = Validation.cleanText(s.title, Validation.TITLE_MAX)
        if (title.isEmpty()) { _s.update { it.copy(titleError = true) }; return@launch }
        val saved = repo.saveDoc(Doc(if (id > 0) id else 0, title, s.category, Validation.cleanText(s.owner, Validation.OWNER_MAX),
            Validation.cleanText(s.number, Validation.NUMBER_MAX), if (s.hasExpiry) s.expiry else null, s.remindDays,
            Validation.cleanMultiline(s.note, Validation.NOTE_MAX), s.created))
        _s.update { it.copy(savedId = saved) }
    }
}
