package com.mayank.padhaiplan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.padhaiplan.data.RunningTimer
import com.mayank.padhaiplan.data.StudyRepository
import com.mayank.padhaiplan.data.prefs.PreferenceStore
import com.mayank.padhaiplan.domain.Session
import com.mayank.padhaiplan.domain.Study
import com.mayank.padhaiplan.domain.Subject
import com.mayank.padhaiplan.domain.SubjectProgress
import com.mayank.padhaiplan.domain.Topic
import com.mayank.padhaiplan.domain.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

/** Shared actions on the timer and topics, used by the Today and Subject screens. */
abstract class StudyActions(protected val repo: StudyRepository, protected val clock: Clock) : ViewModel() {
    fun startTimer(subjectId: Long) = viewModelScope.launch {
        repo.timer.first()?.let { repo.stopTimer(it, Instant.now(clock), clock.zone) }
        repo.startTimer(subjectId, Instant.now(clock))
    }

    fun stopTimer(save: Boolean) = viewModelScope.launch {
        repo.timer.first()?.let { repo.stopTimer(it, Instant.now(clock), clock.zone, save) }
    }

    fun toggleTopic(t: Topic) = viewModelScope.launch {
        repo.saveTopic(if (t.done) t.copy(doneOn = null) else t.copy(doneOn = LocalDate.now(clock)))
    }

    fun revised(t: Topic) = viewModelScope.launch { repo.saveTopic(t.copy(revisions = t.revisions + 1)) }

    /** Manual entry. Returns false when the time is invalid or the date is in the future. */
    suspend fun logSession(subjectId: Long, hours: String, minutes: String, date: LocalDate, note: String): Boolean {
        val m = Validation.parseMinutes(hours, minutes) ?: return false
        if (date > LocalDate.now(clock)) return false
        repo.saveSession(Session(0, subjectId, date, m, Validation.cleanText(note, Validation.NOTE_MAX)))
        return true
    }
}

// ---------------------------------------------------------------- today

data class TodayState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val subjects: List<Subject> = emptyList(),
    val due: List<Topic> = emptyList(),
    val exams: List<Pair<Subject, Int>> = emptyList(),
    val minutesToday: Int = 0,
    val dailyGoal: Int = 0,
    val streak: Int = 0,
    val timer: RunningTimer? = null,
    val remindersOn: Boolean = true,
) {
    fun subject(id: Long) = subjects.firstOrNull { it.id == id }
}

class TodayViewModel(repo: StudyRepository, prefs: PreferenceStore, clock: Clock) : StudyActions(repo, clock) {
    val state: StateFlow<TodayState> = combine(repo.subjects, repo.topics, repo.sessions, repo.timer, prefs.prefs) { s, t, x, timer, p ->
        val today = LocalDate.now(clock)
        TodayState(
            loading = false, today = today, subjects = s,
            due = Study.dueTopics(t, today, withinDays = 2),
            exams = s.mapNotNull { sub -> sub.examDate?.let { Study.daysUntil(it, today) }?.takeIf { it in 0..30 }?.let { sub to it } }.sortedBy { it.second },
            minutesToday = Study.minutesOn(x, today), dailyGoal = Study.dailyGoal(s), streak = Study.streak(x, today),
            timer = timer, remindersOn = p.remindersOn,
        )
    }.stateIn(viewModelScope, WhileSubscribed, TodayState())
}

// ---------------------------------------------------------------- subjects list

data class SubjectsState(val loading: Boolean = true, val list: List<SubjectProgress> = emptyList())

class SubjectsViewModel(repo: StudyRepository, clock: Clock) : ViewModel() {
    val state: StateFlow<SubjectsState> = combine(repo.subjects, repo.topics, repo.sessions) { s, t, x ->
        SubjectsState(false, Study.progress(s, t, x, LocalDate.now(clock)))
    }.stateIn(viewModelScope, WhileSubscribed, SubjectsState())
}

// ---------------------------------------------------------------- one subject

data class SubjectState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val progress: SubjectProgress? = null,
    val topics: List<Topic> = emptyList(),
    val sessions: List<Session> = emptyList(),
    val totalMinutes: Int = 0,
    val timer: RunningTimer? = null,
)

class SubjectViewModel(repo: StudyRepository, clock: Clock, private val id: Long) : StudyActions(repo, clock) {
    val state: StateFlow<SubjectState> = combine(repo.subjects, repo.topics, repo.sessions, repo.timer) { s, t, x, timer ->
        val today = LocalDate.now(clock)
        val sub = s.firstOrNull { it.id == id }
        val mine = x.filter { it.subjectId == id }
        SubjectState(
            false, today, sub?.let { Study.progress(listOf(it), t, x, today).first() },
            t.filter { it.subjectId == id }, mine, mine.sumOf { it.minutes }, timer,
        )
    }.stateIn(viewModelScope, WhileSubscribed, SubjectState())

    /** Adds or renames a topic. Returns false when the title is empty. */
    suspend fun saveTopic(existing: Topic?, title: String, due: LocalDate?): Boolean {
        val clean = Validation.cleanText(title, Validation.TOPIC_MAX)
        if (clean.isEmpty()) return false
        repo.saveTopic((existing ?: Topic(subjectId = id, title = clean)).copy(title = clean, dueDate = due))
        return true
    }

    fun deleteTopic(t: Topic) = viewModelScope.launch { repo.deleteTopic(t.id) }
    fun deleteSession(s: Session) = viewModelScope.launch { repo.deleteSession(s.id) }
    fun deleteSubject() = viewModelScope.launch { repo.deleteSubject(id) }
}

// ---------------------------------------------------------------- subject edit

data class SubjectEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val colorIndex: Int = 0, val emojiIndex: Int = 0,
    val hasExam: Boolean = false, val exam: LocalDate = LocalDate.MIN, val weeklyGoal: Int = 120,
    val nameError: Boolean = false, val savedId: Long? = null,
)

class SubjectEditViewModel(private val repo: StudyRepository, clock: Clock, private val id: Long) : ViewModel() {
    private val _s = MutableStateFlow(SubjectEditState(exam = LocalDate.now(clock).plusMonths(1)))
    val state: StateFlow<SubjectEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val s = if (id > 0) repo.subject(id) else null
            val count = repo.subjects.first().size
            _s.update {
                if (s == null) it.copy(loading = false, colorIndex = count, emojiIndex = count)
                else it.copy(loading = false, isEdit = true, name = s.name, colorIndex = s.colorIndex, emojiIndex = s.emojiIndex,
                    hasExam = s.examDate != null, exam = s.examDate ?: it.exam, weeklyGoal = s.weeklyGoalMinutes)
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setColor(i: Int) = _s.update { it.copy(colorIndex = i) }
    fun setEmoji(i: Int) = _s.update { it.copy(emojiIndex = i) }
    fun setHasExam(v: Boolean) = _s.update { it.copy(hasExam = v) }
    fun setExam(d: LocalDate) = _s.update { it.copy(exam = d) }
    fun setGoal(m: Int) = _s.update { it.copy(weeklyGoal = m) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        if (name.isEmpty()) { _s.update { it.copy(nameError = true) }; return@launch }
        val saved = repo.saveSubject(Subject(if (id > 0) id else 0, name, s.colorIndex, s.emojiIndex, if (s.hasExam) s.exam else null, s.weeklyGoal))
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- progress

data class ProgressState(
    val loading: Boolean = true,
    val week: List<Pair<LocalDate, Int>> = emptyList(),
    val subjects: List<SubjectProgress> = emptyList(),
    val streak: Int = 0,
    val totalMinutes: Int = 0,
    val topicsDone: Int = 0,
    val topicsTotal: Int = 0,
    val recent: List<Pair<Session, Subject?>> = emptyList(),
) {
    val weekMinutes: Int get() = week.sumOf { it.second }
}

class ProgressViewModel(repo: StudyRepository, clock: Clock) : ViewModel() {
    val state: StateFlow<ProgressState> = combine(repo.subjects, repo.topics, repo.sessions) { s, t, x ->
        val today = LocalDate.now(clock)
        val byId = s.associateBy { it.id }
        ProgressState(
            false, Study.lastWeek(x, today), Study.progress(s, t, x, today), Study.streak(x, today),
            x.sumOf { it.minutes }, t.count { it.done }, t.size, x.take(30).map { it to byId[it.subjectId] },
        )
    }.stateIn(viewModelScope, WhileSubscribed, ProgressState())
}
