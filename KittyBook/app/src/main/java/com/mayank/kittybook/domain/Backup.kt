package com.mayank.kittybook.domain

import java.time.YearMonth

/**
 * Backup file:
 *     # KittyBook backup,1
 *     group,id,name,amount,start_month,due_day,note,closed
 *     member,id,group_id,name,phone,position
 *     paid,group_id,member_id,round,amount,date,mode
 *     payout,group_id,round,member_id,amount,date
 */
object KittyCsv {
    const val MAGIC = "# KittyBook backup"
    const val VERSION = 1

    data class Parsed(val groups: List<Group>, val members: List<Member>, val contrib: List<Contribution>, val payouts: List<Payout>, val skipped: Int) {
        val count: Int get() = groups.size + members.size + contrib.size + payouts.size
    }

    fun write(g: List<Group>, m: List<Member>, c: List<Contribution>, p: List<Payout>): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,amount,start_month,due_day,note,closed\n")
        g.forEach { append(CsvKit.row("group", it.id.toString(), it.name, Money.toEditable(it.amountPaise), it.start.toString(), it.dueDay.toString(), it.note, CsvKit.yn(it.closed))) }
        append("record,id,group_id,name,phone,position\n")
        m.forEach { append(CsvKit.row("member", it.id.toString(), it.groupId.toString(), it.name, it.phone, it.position.toString())) }
        append("record,group_id,member_id,round,amount,date,mode\n")
        c.forEach { append(CsvKit.row("paid", it.groupId.toString(), it.memberId.toString(), it.round.toString(), Money.toEditable(it.paidPaise), it.date.toString(), it.mode.code)) }
        append("record,group_id,round,member_id,amount,date\n")
        p.forEach { append(CsvKit.row("payout", it.groupId.toString(), it.round.toString(), it.memberId.toString(), Money.toEditable(it.amountPaise), it.date.toString())) }
    }

    fun parse(text: String): Parsed {
        val g = LinkedHashMap<Long, Group>(); val m = LinkedHashMap<Long, Member>()
        val c = LinkedHashMap<Triple<Long, Long, Int>, Contribution>(); val p = LinkedHashMap<Pair<Long, Int>, Payout>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "group" -> row.takeIf { it.size >= 8 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val amt = Money.parseToPaise(it[3]) ?: return@let null
                    val start = runCatching { YearMonth.parse(it[4].trim()) }.getOrNull() ?: return@let null
                    val day = it[5].trim().toIntOrNull()?.takeIf { d -> d in 1..31 } ?: return@let null
                    if (id in g) null else Group(id, name, amt, start, day, CsvKit.clean(it[6], Validation.NOTE_MAX), it[7].trim() == "yes").also { x -> g[id] = x }
                } != null
                "member" -> row.takeIf { it.size >= 6 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val gid = it[2].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[3], Validation.NAME_MAX).ifEmpty { return@let null }
                    val pos = it[5].trim().toIntOrNull() ?: return@let null
                    if (id in m) null else Member(id, gid, name, Validation.cleanPhone(it[4]), pos).also { x -> m[id] = x }
                } != null
                "paid" -> row.takeIf { it.size >= 7 }?.let {
                    val gid = it[1].toLongOrNull() ?: return@let null
                    val mid = it[2].toLongOrNull() ?: return@let null
                    val r = it[3].trim().toIntOrNull()?.takeIf { x -> x >= 0 } ?: return@let null
                    val amt = Money.parseToPaise(it[4]) ?: return@let null
                    val date = CsvKit.date(it[5]) ?: return@let null
                    val mode = PayMode.fromCode(it[6].trim()) ?: return@let null
                    Contribution(gid, mid, r, amt, date, mode).also { x -> c[Triple(gid, mid, r)] = x }
                } != null
                "payout" -> row.takeIf { it.size >= 6 }?.let {
                    val gid = it[1].toLongOrNull() ?: return@let null
                    val r = it[2].trim().toIntOrNull()?.takeIf { x -> x >= 0 } ?: return@let null
                    val mid = it[3].toLongOrNull() ?: return@let null
                    val amt = Money.parseToPaise(it[4]) ?: return@let null
                    val date = CsvKit.date(it[5]) ?: return@let null
                    Payout(gid, r, mid, amt, date).also { x -> p[gid to r] = x }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val members = m.values.filter { it.groupId in g }
        val ids = members.associateBy { it.id }
        val contrib = c.values.filter { ids[it.memberId]?.groupId == it.groupId }
        val payouts = p.values.filter { ids[it.memberId]?.groupId == it.groupId }
        return Parsed(g.values.toList(), members, contrib, payouts, skipped + (m.size - members.size) + (c.size - contrib.size) + (p.size - payouts.size))
    }
}
