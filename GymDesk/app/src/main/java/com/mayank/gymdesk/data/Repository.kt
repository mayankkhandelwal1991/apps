package com.mayank.gymdesk.data

import com.mayank.gymdesk.data.db.CheckInEntity
import com.mayank.gymdesk.data.db.GymDao
import com.mayank.gymdesk.data.db.MemberEntity
import com.mayank.gymdesk.data.db.MembershipEntity
import com.mayank.gymdesk.data.db.PaymentEntity
import com.mayank.gymdesk.data.db.PlanEntity
import com.mayank.gymdesk.domain.CheckIn
import com.mayank.gymdesk.domain.Member
import com.mayank.gymdesk.domain.Membership
import com.mayank.gymdesk.domain.PayMode
import com.mayank.gymdesk.domain.Payment
import com.mayank.gymdesk.domain.Plan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class GymRepository(private val dao: GymDao) {
    val plans: Flow<List<Plan>> = dao.observePlans().map { l -> l.map { it.toDomain() } }
    val members: Flow<List<Member>> = dao.observeMembers().map { l -> l.map { it.toDomain() } }
    val memberships: Flow<List<Membership>> = dao.observeMemberships().map { l -> l.map { it.toDomain() } }
    val payments: Flow<List<Payment>> = dao.observePayments().map { l -> l.mapNotNull { it.toDomain() } }
    val memberCount: Flow<Int> = dao.observeMemberCount()

    fun checkInsSince(d: LocalDate): Flow<List<CheckIn>> = dao.observeCheckIns(d.toEpochDay()).map { l -> l.map { it.toDomain() } }
    fun checkInsOf(id: Long): Flow<List<CheckIn>> = dao.observeCheckInsOf(id).map { l -> l.map { it.toDomain() } }

    suspend fun savePlan(p: Plan) = dao.upsertPlan(p.toEntity())
    suspend fun deletePlan(id: Long) = dao.deletePlan(id)

    suspend fun member(id: Long) = dao.member(id)?.toDomain()
    suspend fun saveMember(m: Member) = dao.upsertMember(m.toEntity())
    suspend fun addMember(m: Member, s: Membership?, p: Payment?): Long = dao.insertMember(m.toEntity(), s?.toEntity(), p?.toEntity())
    suspend fun deleteMember(id: Long) = dao.deleteMember(id)
    suspend fun renew(s: Membership, p: Payment?) = dao.renew(s.toEntity(), p?.toEntity())
    suspend fun saveMembership(s: Membership) = dao.upsertMembership(s.toEntity())
    suspend fun deleteMembership(id: Long) = dao.deleteMembership(id)
    suspend fun savePayment(p: Payment) = dao.upsertPayment(p.toEntity())
    suspend fun deletePayment(id: Long) = dao.deletePayment(id)
    suspend fun setCheckIn(id: Long, d: LocalDate, on: Boolean) = if (on) dao.insertCheckIn(CheckInEntity(id, d.toEpochDay())) else dao.deleteCheckIn(id, d.toEpochDay())

    data class Snapshot(val plans: List<Plan>, val members: List<Member>, val ships: List<Membership>, val pays: List<Payment>, val checks: List<CheckIn>)

    suspend fun snapshot() = Snapshot(dao.plans().map { it.toDomain() }, dao.members().map { it.toDomain() }, dao.memberships().map { it.toDomain() },
        dao.payments().mapNotNull { it.toDomain() }, dao.checkIns().map { it.toDomain() })

    suspend fun replaceAll(s: Snapshot) = dao.replaceAll(s.plans.map { it.toEntity() }, s.members.map { it.toEntity() }, s.ships.map { it.copy(id = 0).toEntity() },
        s.pays.map { it.copy(id = 0).toEntity() }, s.checks.map { it.toEntity() })

    companion object {
        fun PlanEntity.toDomain() = Plan(id, name, months, days, pricePaise, archived)
        fun Plan.toEntity() = PlanEntity(id, name, months, days, pricePaise, archived)
        fun MemberEntity.toDomain() = Member(id, name, phone, batch, note, LocalDate.ofEpochDay(joinedEpochDay))
        fun Member.toEntity() = MemberEntity(id, name, phone, batch, note, joined.toEpochDay())
        fun MembershipEntity.toDomain() = Membership(id, memberId, planName, LocalDate.ofEpochDay(startEpochDay), LocalDate.ofEpochDay(endEpochDay), pricePaise)
        fun Membership.toEntity() = MembershipEntity(id, memberId, planName, start.toEpochDay(), end.toEpochDay(), pricePaise)
        fun PaymentEntity.toDomain() = PayMode.fromCode(mode)?.let { Payment(id, memberId, LocalDate.ofEpochDay(epochDay), amountPaise, it, note) }
        fun Payment.toEntity() = PaymentEntity(id, memberId, date.toEpochDay(), amountPaise, mode.code, note)
        fun CheckInEntity.toDomain() = CheckIn(memberId, LocalDate.ofEpochDay(epochDay))
        fun CheckIn.toEntity() = CheckInEntity(memberId, date.toEpochDay())
    }
}
