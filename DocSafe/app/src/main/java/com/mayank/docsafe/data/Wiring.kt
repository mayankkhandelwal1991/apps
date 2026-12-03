package com.mayank.docsafe.data

import android.content.Context
import com.mayank.docsafe.R
import com.mayank.docsafe.domain.BackupSource
import com.mayank.docsafe.domain.DocCsv
import com.mayank.docsafe.domain.Expiry
import com.mayank.docsafe.reminders.ReminderContent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class DocBackup(private val repo: DocRepository) : BackupSource {
    override suspend fun export(): Pair<String, Int> = repo.snapshot().let { DocCsv.write(it) to it.size }

    override suspend fun import(text: String): Pair<Int, Int> {
        val p = DocCsv.parse(text)
        repo.replaceAll(p.docs)
        return p.docs.size to p.skipped
    }
}

/** Documents expiring within their reminder window, and those expired in the last 30 days. */
class DocReminders(private val repo: DocRepository) : ReminderContent {
    override suspend fun lines(ctx: Context, today: LocalDate): List<String> =
        Expiry.toRemind(repo.docs.first(), today).map { d ->
            val left = Expiry.daysLeft(d, today)!!
            val name = if (d.owner.isBlank()) d.title else "${d.title} (${d.owner})"
            when {
                left < 0 -> ctx.resources.getQuantityString(R.plurals.notif_expired, -left, name, -left)
                left == 0 -> ctx.getString(R.string.notif_expires_today, name)
                else -> ctx.resources.getQuantityString(R.plurals.notif_expires_in, left, name, left)
            }
        }
}
