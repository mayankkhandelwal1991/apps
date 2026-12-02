package com.mayank.udhaaros.data.firebase

import com.google.android.gms.tasks.Task
import com.mayank.udhaaros.data.repo.WriteResult
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/**
 * Firestore applies writes to the local cache immediately and syncs later when
 * offline. Waiting for the server would freeze the UI with no network, so we
 * wait briefly: a rejection (e.g. security rules) surfaces as an exception, and
 * a slow/offline commit is reported as queued.
 */
suspend fun Task<Void>.awaitOrQueued(timeoutMs: Long = 4_000): WriteResult = try {
    withTimeout(timeoutMs) { await() }
    WriteResult.SYNCED
} catch (_: TimeoutCancellationException) {
    WriteResult.QUEUED_OFFLINE
}
