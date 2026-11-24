package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.notification.model.UncertainMessageRecord
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Diagnostic and Recovery Store for Uncertain Banking Messages.
 *
 * Ensures that if a message contains financial amounts or bank identifiers but cannot be
 * confidently classified (>0.50 confidence or missing verified transaction markers),
 * it is safely retained with full diagnostic context rather than silently disappearing.
 *
 * Diagnostic data enables detection rule improvement and offline manual review without
 * polluting the confirmed financial ledger or issuing false-positive notifications.
 */
object UncertainMessageStore {

    private const val MAX_DIAGNOSTIC_RECORDS = 500
    private val records = CopyOnWriteArrayList<UncertainMessageRecord>()
    private val recordsById = ConcurrentHashMap<String, UncertainMessageRecord>()

    fun recordUncertainMessage(
        rawText: String,
        timestamp: Long = System.currentTimeMillis(),
        channel: String,
        sender: String? = null,
        rejectionReason: String,
        confidenceScore: Float = 0.0f,
        detectedAmountMinor: Long? = null
    ): UncertainMessageRecord {
        val sanitized = NotificationFilter.sanitizeForStorage(rawText)
        val id = UUID.randomUUID().toString()
        val record = UncertainMessageRecord(
            id = id,
            rawSnippet = sanitized,
            timestamp = timestamp,
            channel = channel,
            sender = sender,
            rejectionReason = rejectionReason,
            confidenceScore = confidenceScore,
            detectedAmountMinor = detectedAmountMinor
        )

        records.add(0, record)
        recordsById[id] = record

        // Enforce bounded memory retention
        if (records.size > MAX_DIAGNOSTIC_RECORDS) {
            val removed = records.removeAt(records.lastIndex)
            recordsById.remove(removed.id)
        }

        return record
    }

    fun getAllRecords(): List<UncertainMessageRecord> = records.toList()

    fun getRecordById(id: String): UncertainMessageRecord? = recordsById[id]

    fun getRecordsCount(): Int = records.size

    fun clear() {
        records.clear()
        recordsById.clear()
    }
}
