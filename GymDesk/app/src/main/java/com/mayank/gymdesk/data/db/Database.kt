package com.mayank.gymdesk.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "plans")
data class PlanEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val months: Int, val days: Int, val pricePaise: Long, val archived: Boolean)

@Entity(tableName = "members")
data class MemberEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val phone: String, val batch: String, val note: String, val joinedEpochDay: Long)

@Entity(tableName = "memberships", indices = [Index("memberId")])
data class MembershipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long, val planName: String, val startEpochDay: Long, val endEpochDay: Long, val pricePaise: Long,
)

@Entity(tableName = "payments", indices = [Index("memberId")])
data class PaymentEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val memberId: Long, val epochDay: Long, val amountPaise: Long, val mode: String, val note: String)

@Entity(tableName = "checkins", primaryKeys = ["memberId", "epochDay"], indices = [Index("epochDay")])
data class CheckInEntity(val memberId: Long, val epochDay: Long)

@Dao
interface GymDao {
    @Query("SELECT * FROM plans ORDER BY archived, months, days, id") fun observePlans(): Flow<List<PlanEntity>>
    @Query("SELECT * FROM plans ORDER BY id") suspend fun plans(): List<PlanEntity>
    @Upsert suspend fun upsertPlan(p: PlanEntity): Long
    @Query("DELETE FROM plans WHERE id = :id") suspend fun deletePlan(id: Long)

    @Query("SELECT * FROM members ORDER BY name COLLATE NOCASE") fun observeMembers(): Flow<List<MemberEntity>>
    @Query("SELECT * FROM members ORDER BY id") suspend fun members(): List<MemberEntity>
    @Query("SELECT * FROM members WHERE id = :id") suspend fun member(id: Long): MemberEntity?
    @Upsert suspend fun upsertMember(m: MemberEntity): Long

    @Query("SELECT * FROM memberships ORDER BY startEpochDay DESC, id DESC") fun observeMemberships(): Flow<List<MembershipEntity>>
    @Query("SELECT * FROM memberships ORDER BY id") suspend fun memberships(): List<MembershipEntity>
    @Upsert suspend fun upsertMembership(s: MembershipEntity): Long
    @Query("DELETE FROM memberships WHERE id = :id") suspend fun deleteMembership(id: Long)

    @Query("SELECT * FROM payments ORDER BY epochDay DESC, id DESC") fun observePayments(): Flow<List<PaymentEntity>>
    @Query("SELECT * FROM payments ORDER BY id") suspend fun payments(): List<PaymentEntity>
    @Upsert suspend fun upsertPayment(p: PaymentEntity): Long
    @Query("DELETE FROM payments WHERE id = :id") suspend fun deletePayment(id: Long)

    @Query("SELECT * FROM checkins WHERE epochDay >= :fromEpochDay") fun observeCheckIns(fromEpochDay: Long): Flow<List<CheckInEntity>>
    @Query("SELECT * FROM checkins WHERE memberId = :id ORDER BY epochDay DESC") fun observeCheckInsOf(id: Long): Flow<List<CheckInEntity>>
    @Query("SELECT * FROM checkins") suspend fun checkIns(): List<CheckInEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertCheckIn(c: CheckInEntity)
    @Query("DELETE FROM checkins WHERE memberId = :id AND epochDay = :epochDay") suspend fun deleteCheckIn(id: Long, epochDay: Long)

    @Query("SELECT COUNT(*) FROM members") fun observeMemberCount(): Flow<Int>

    /** A new member with the first membership and any amount paid at joining, together. */
    @Transaction
    suspend fun insertMember(m: MemberEntity, s: MembershipEntity?, p: PaymentEntity?): Long {
        val id = upsertMember(m)
        if (s != null) upsertMembership(s.copy(memberId = id))
        if (p != null) upsertPayment(p.copy(memberId = id))
        return id
    }

    @Transaction
    suspend fun renew(s: MembershipEntity, p: PaymentEntity?) { upsertMembership(s); if (p != null) upsertPayment(p) }

    @Query("DELETE FROM members WHERE id = :id") suspend fun deleteMemberRow(id: Long)
    @Query("DELETE FROM memberships WHERE memberId = :id") suspend fun deleteMembershipsOf(id: Long)
    @Query("DELETE FROM payments WHERE memberId = :id") suspend fun deletePaymentsOf(id: Long)
    @Query("DELETE FROM checkins WHERE memberId = :id") suspend fun deleteCheckInsOf(id: Long)

    @Transaction
    suspend fun deleteMember(id: Long) { deleteCheckInsOf(id); deletePaymentsOf(id); deleteMembershipsOf(id); deleteMemberRow(id) }

    @Query("DELETE FROM plans") suspend fun clearPlans()
    @Query("DELETE FROM members") suspend fun clearMembers()
    @Query("DELETE FROM memberships") suspend fun clearMemberships()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Query("DELETE FROM checkins") suspend fun clearCheckIns()
    @Insert suspend fun insertPlans(l: List<PlanEntity>)
    @Insert suspend fun insertMembers(l: List<MemberEntity>)
    @Insert suspend fun insertMemberships(l: List<MembershipEntity>)
    @Insert suspend fun insertPayments(l: List<PaymentEntity>)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertCheckIns(l: List<CheckInEntity>)

    @Transaction
    suspend fun replaceAll(pl: List<PlanEntity>, m: List<MemberEntity>, s: List<MembershipEntity>, p: List<PaymentEntity>, c: List<CheckInEntity>) {
        clearCheckIns(); clearPayments(); clearMemberships(); clearMembers(); clearPlans()
        insertPlans(pl); insertMembers(m); insertMemberships(s); insertPayments(p); insertCheckIns(c)
    }
}

@Database(entities = [PlanEntity::class, MemberEntity::class, MembershipEntity::class, PaymentEntity::class, CheckInEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): GymDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "gymdesk.db").build()
    }
}
