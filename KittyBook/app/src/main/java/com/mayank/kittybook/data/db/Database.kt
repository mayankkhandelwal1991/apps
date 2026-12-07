package com.mayank.kittybook.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Months are stored as year * 12 + (month - 1). */
@Entity(tableName = "kitty_groups")
data class GroupEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val amountPaise: Long, val startMonth: Int, val dueDay: Int, val note: String, val closed: Boolean)

@Entity(tableName = "members", indices = [Index("groupId")])
data class MemberEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val groupId: Long, val name: String, val phone: String, val position: Int)

@Entity(tableName = "contributions", primaryKeys = ["memberId", "round"], indices = [Index("groupId")])
data class ContributionEntity(val groupId: Long, val memberId: Long, val round: Int, val paidPaise: Long, val epochDay: Long, val mode: String)

@Entity(tableName = "payouts", primaryKeys = ["groupId", "round"], indices = [Index("memberId")])
data class PayoutEntity(val groupId: Long, val round: Int, val memberId: Long, val amountPaise: Long, val epochDay: Long)

@Dao
interface KittyDao {
    @Query("SELECT * FROM kitty_groups ORDER BY closed, name COLLATE NOCASE") fun observeGroups(): Flow<List<GroupEntity>>
    @Query("SELECT * FROM kitty_groups ORDER BY id") suspend fun groups(): List<GroupEntity>
    @Query("SELECT * FROM kitty_groups WHERE id = :id") suspend fun group(id: Long): GroupEntity?
    @Upsert suspend fun upsertGroup(g: GroupEntity): Long

    @Query("SELECT * FROM members ORDER BY groupId, position") fun observeMembers(): Flow<List<MemberEntity>>
    @Query("SELECT * FROM members ORDER BY id") suspend fun members(): List<MemberEntity>
    @Query("SELECT * FROM members WHERE groupId = :gid ORDER BY position") suspend fun membersOf(gid: Long): List<MemberEntity>
    @Upsert suspend fun upsertMember(m: MemberEntity): Long
    @Query("DELETE FROM members WHERE id = :id") suspend fun deleteMemberRow(id: Long)
    @Query("DELETE FROM contributions WHERE memberId = :id") suspend fun deleteContribOfMember(id: Long)
    @Query("DELETE FROM payouts WHERE memberId = :id") suspend fun deletePayoutsOfMember(id: Long)

    @Query("SELECT * FROM contributions") fun observeContributions(): Flow<List<ContributionEntity>>
    @Query("SELECT * FROM contributions") suspend fun contributions(): List<ContributionEntity>
    @Upsert suspend fun upsertContribution(c: ContributionEntity)
    @Query("DELETE FROM contributions WHERE memberId = :mid AND round = :round") suspend fun deleteContribution(mid: Long, round: Int)

    @Query("SELECT * FROM payouts") fun observePayouts(): Flow<List<PayoutEntity>>
    @Query("SELECT * FROM payouts") suspend fun payouts(): List<PayoutEntity>
    @Upsert suspend fun upsertPayout(p: PayoutEntity)
    @Query("DELETE FROM payouts WHERE groupId = :gid AND round = :round") suspend fun deletePayout(gid: Long, round: Int)

    /** Saves a group and its members; members missing from [members] are removed with their payments and payouts. */
    @Transaction
    suspend fun saveGroup(g: GroupEntity, members: List<MemberEntity>): Long {
        val id = upsertGroup(g).let { if (g.id > 0) g.id else it }
        val keep = members.filter { it.id > 0 }.map { it.id }.toSet()
        membersOf(id).filter { it.id !in keep }.forEach { deleteMember(it.id) }
        members.forEachIndexed { i, m -> upsertMember(m.copy(groupId = id, position = i)) }
        return id
    }

    @Transaction
    suspend fun deleteMember(id: Long) { deleteContribOfMember(id); deletePayoutsOfMember(id); deleteMemberRow(id) }

    @Query("DELETE FROM contributions WHERE groupId = :id") suspend fun deleteContribOfGroup(id: Long)
    @Query("DELETE FROM payouts WHERE groupId = :id") suspend fun deletePayoutsOfGroup(id: Long)
    @Query("DELETE FROM members WHERE groupId = :id") suspend fun deleteMembersOfGroup(id: Long)
    @Query("DELETE FROM kitty_groups WHERE id = :id") suspend fun deleteGroupRow(id: Long)
    @Transaction
    suspend fun deleteGroup(id: Long) { deleteContribOfGroup(id); deletePayoutsOfGroup(id); deleteMembersOfGroup(id); deleteGroupRow(id) }

    @Query("DELETE FROM kitty_groups") suspend fun clearGroups()
    @Query("DELETE FROM members") suspend fun clearMembers()
    @Query("DELETE FROM contributions") suspend fun clearContributions()
    @Query("DELETE FROM payouts") suspend fun clearPayouts()
    @Insert suspend fun insertGroups(l: List<GroupEntity>)
    @Insert suspend fun insertMembers(l: List<MemberEntity>)
    @Insert suspend fun insertContributions(l: List<ContributionEntity>)
    @Insert suspend fun insertPayouts(l: List<PayoutEntity>)

    @Transaction
    suspend fun replaceAll(g: List<GroupEntity>, m: List<MemberEntity>, c: List<ContributionEntity>, p: List<PayoutEntity>) {
        clearPayouts(); clearContributions(); clearMembers(); clearGroups()
        insertGroups(g); insertMembers(m); insertContributions(c); insertPayouts(p)
    }

    @Query("SELECT COUNT(*) FROM kitty_groups") fun observeGroupCount(): Flow<Int>
}

@Database(entities = [GroupEntity::class, MemberEntity::class, ContributionEntity::class, PayoutEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): KittyDao

    companion object {
        fun create(context: Context, inMemory: Boolean = false): AppDatabase =
            if (inMemory) Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
            else Room.databaseBuilder(context, AppDatabase::class.java, "kittybook.db").build()
    }
}
