package com.mayank.kittybook.data

import com.mayank.kittybook.data.db.ContributionEntity
import com.mayank.kittybook.data.db.GroupEntity
import com.mayank.kittybook.data.db.KittyDao
import com.mayank.kittybook.data.db.MemberEntity
import com.mayank.kittybook.data.db.PayoutEntity
import com.mayank.kittybook.domain.Contribution
import com.mayank.kittybook.domain.Group
import com.mayank.kittybook.domain.Member
import com.mayank.kittybook.domain.PayMode
import com.mayank.kittybook.domain.Payout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

fun YearMonth.toIndex(): Int = year * 12 + monthValue - 1
fun monthOf(index: Int): YearMonth = YearMonth.of(Math.floorDiv(index, 12), Math.floorMod(index, 12) + 1)

class KittyRepository(private val dao: KittyDao) {
    val groups: Flow<List<Group>> = dao.observeGroups().map { l -> l.map { it.toDomain() } }
    val members: Flow<List<Member>> = dao.observeMembers().map { l -> l.map { it.toDomain() } }
    val contributions: Flow<List<Contribution>> = dao.observeContributions().map { l -> l.map { it.toDomain() } }
    val payouts: Flow<List<Payout>> = dao.observePayouts().map { l -> l.map { it.toDomain() } }
    val groupCount: Flow<Int> = dao.observeGroupCount()

    suspend fun group(id: Long) = dao.group(id)?.toDomain()
    suspend fun membersOf(id: Long) = dao.membersOf(id).map { it.toDomain() }
    suspend fun saveGroup(g: Group, members: List<Member>): Long = dao.saveGroup(g.toEntity(), members.map { it.toEntity() })
    suspend fun setClosed(g: Group, closed: Boolean) = dao.upsertGroup(g.copy(closed = closed).toEntity())
    suspend fun deleteGroup(id: Long) = dao.deleteGroup(id)

    suspend fun pay(c: Contribution) = dao.upsertContribution(c.toEntity())
    suspend fun unpay(memberId: Long, round: Int) = dao.deleteContribution(memberId, round)
    suspend fun setPayout(p: Payout) = dao.upsertPayout(p.toEntity())
    suspend fun clearPayout(groupId: Long, round: Int) = dao.deletePayout(groupId, round)

    data class Snapshot(val groups: List<Group>, val members: List<Member>, val contrib: List<Contribution>, val payouts: List<Payout>)

    suspend fun snapshot() = Snapshot(dao.groups().map { it.toDomain() }, dao.members().map { it.toDomain() }, dao.contributions().map { it.toDomain() }, dao.payouts().map { it.toDomain() })
    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.groups.map { it.toEntity() }, s.members.map { it.toEntity() }, s.contrib.map { it.toEntity() }, s.payouts.map { it.toEntity() })

    companion object {
        fun GroupEntity.toDomain() = Group(id, name, amountPaise, monthOf(startMonth), dueDay, note, closed)
        fun Group.toEntity() = GroupEntity(id, name, amountPaise, start.toIndex(), dueDay, note, closed)
        fun MemberEntity.toDomain() = Member(id, groupId, name, phone, position)
        fun Member.toEntity() = MemberEntity(id, groupId, name, phone, position)
        fun ContributionEntity.toDomain() = Contribution(groupId, memberId, round, paidPaise, LocalDate.ofEpochDay(epochDay), PayMode.fromCode(mode) ?: PayMode.CASH)
        fun Contribution.toEntity() = ContributionEntity(groupId, memberId, round, paidPaise, date.toEpochDay(), mode.code)
        fun PayoutEntity.toDomain() = Payout(groupId, round, memberId, amountPaise, LocalDate.ofEpochDay(epochDay))
        fun Payout.toEntity() = PayoutEntity(groupId, round, memberId, amountPaise, date.toEpochDay())
    }
}
