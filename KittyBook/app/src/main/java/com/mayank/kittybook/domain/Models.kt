package com.mayank.kittybook.domain

import java.time.LocalDate
import java.time.YearMonth

/** [code]s are stored in the database and backups: never change them once released. */
enum class PayMode(val code: String, val emoji: String) {
    CASH("cash", "💵"), UPI("upi", "📱"), OTHER("other", "🏦");
    companion object { fun fromCode(c: String) = entries.firstOrNull { it.code == c } }
}

/**
 * A kitty / BC / committee: every member pays [amountPaise] each month (round) from [start], by [dueDay];
 * each round one member takes the pot. There are as many rounds as members.
 */
data class Group(val id: Long = 0, val name: String, val amountPaise: Long, val start: YearMonth, val dueDay: Int = 5, val note: String = "", val closed: Boolean = false)

data class Member(val id: Long = 0, val groupId: Long, val name: String, val phone: String = "", val position: Int = 0)

/** What [memberId] paid for [round] (0-based). */
data class Contribution(val groupId: Long, val memberId: Long, val round: Int, val paidPaise: Long, val date: LocalDate, val mode: PayMode = PayMode.CASH)

/** Who took the pot in [round], and how much they got (less than the pot if the group runs bids or keeps a cut). */
data class Payout(val groupId: Long, val round: Int, val memberId: Long, val amountPaise: Long, val date: LocalDate)

data class MemberRound(val member: Member, val paid: Long, val due: Long, val wonRound: Int?)

data class RoundView(val round: Int, val month: YearMonth, val dueDate: LocalDate, val members: List<MemberRound>, val payout: Payout?) {
    val collected: Long get() = members.sumOf { it.paid }
    val expected: Long get() = members.sumOf { it.paid + it.due }
    val unpaid: List<MemberRound> get() = members.filter { it.due > 0 }
}

data class GroupCard(val group: Group, val members: List<Member>, val rounds: Int, val current: Int, val now: RoundView?, val dues: Long, val finished: Boolean)

object Kitty {
    fun monthOf(g: Group, round: Int): YearMonth = g.start.plusMonths(round.toLong())
    fun dueDate(g: Group, round: Int): LocalDate = monthOf(g, round).let { it.atDay(g.dueDay.coerceIn(1, it.lengthOfMonth())) }

    /** The round for [today]: before start → 0, after the last round → the last one. */
    fun currentRound(g: Group, rounds: Int, today: LocalDate): Int {
        if (rounds == 0) return 0
        val diff = (YearMonth.from(today).year - g.start.year) * 12 + (YearMonth.from(today).monthValue - g.start.monthValue)
        return diff.coerceIn(0, rounds - 1)
    }

    fun round(g: Group, members: List<Member>, contrib: List<Contribution>, payouts: List<Payout>, round: Int): RoundView {
        val paid = contrib.filter { it.round == round }.groupBy { it.memberId }.mapValues { (_, l) -> l.sumOf { it.paidPaise } }
        val won = payouts.associate { it.memberId to it.round }
        return RoundView(round, monthOf(g, round), dueDate(g, round),
            members.sortedBy { it.position }.map { m -> val p = paid[m.id] ?: 0; MemberRound(m, p, (g.amountPaise - p).coerceAtLeast(0), won[m.id]) },
            payouts.firstOrNull { it.round == round })
    }

    /** Dues of every round up to [upTo] (rounds whose due date has come). */
    fun duesUpTo(g: Group, members: List<Member>, contrib: List<Contribution>, upTo: Int): List<Pair<RoundView, MemberRound>> =
        (0..upTo).flatMap { r -> val v = round(g, members, contrib, emptyList(), r); v.unpaid.map { v to it } }

    fun card(g: Group, members: List<Member>, contrib: List<Contribution>, payouts: List<Payout>, today: LocalDate): GroupCard {
        val n = members.size
        val cur = currentRound(g, n, today)
        val lastDue = (0 until n).lastOrNull { dueDate(g, it) <= today } ?: -1
        val dues = if (lastDue >= 0) duesUpTo(g, members, contrib, lastDue).sumOf { it.second.due } else 0
        val finished = g.closed || (n > 0 && payouts.size >= n && dues == 0L)
        return GroupCard(g, members, n, cur, if (n > 0) round(g, members, contrib, payouts, cur) else null, dues, finished)
    }

    /** Pot for a round: everyone's share (the taker's own share included). */
    fun pot(g: Group, members: Int): Long = g.amountPaise * members
}

object Validation {
    const val NAME_MAX = 40
    const val NOTE_MAX = 120
    const val PHONE_MAX = 15
    const val MEMBERS_MAX = 60
    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun cleanPhone(s: String): String = s.trim().let { (if (it.startsWith("+")) "+" else "") + it.filter(Char::isDigit) }.take(PHONE_MAX + 1)
    fun phoneOk(s: String): Boolean = s.isEmpty() || s.count(Char::isDigit) in 10..PHONE_MAX
}

object Phone {
    /** Digits with country code for a wa.me link, or null. Ten-digit numbers are taken as Indian (+91). */
    fun international(phone: String): String? {
        val plus = phone.trim().startsWith("+")
        var d = phone.filter(Char::isDigit)
        if (plus) return d.takeIf { it.length in 10..15 }
        if (d.length == 11 && d.startsWith("0")) d = d.drop(1)
        return when {
            d.length == 10 -> "91$d"
            d.length == 12 && d.startsWith("91") -> d
            else -> null
        }
    }
}
