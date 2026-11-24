package com.creditcardmanager.app.data.local

import androidx.room.TypeConverter
import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.DueDateRuleType
import com.creditcardmanager.app.domain.model.PaymentMethod
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.ReconciliationStatus
import com.creditcardmanager.app.domain.model.RecurrenceFrequency
import com.creditcardmanager.app.domain.model.TransactionType

class Converters {

    @TypeConverter
    fun fromCardNetwork(network: CardNetwork): String = network.name

    @TypeConverter
    fun toCardNetwork(name: String): CardNetwork = runCatching { CardNetwork.valueOf(name) }.getOrDefault(CardNetwork.OTHER)

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(name: String): TransactionType = runCatching { TransactionType.valueOf(name) }.getOrDefault(TransactionType.PURCHASE)

    @TypeConverter
    fun fromPaymentMethod(method: PaymentMethod): String = method.name

    @TypeConverter
    fun toPaymentMethod(name: String): PaymentMethod = runCatching { PaymentMethod.valueOf(name) }.getOrDefault(PaymentMethod.OTHER)

    @TypeConverter
    fun fromPaymentStatus(status: PaymentStatus): String = status.name

    @TypeConverter
    fun toPaymentStatus(name: String): PaymentStatus = runCatching { PaymentStatus.valueOf(name) }.getOrDefault(PaymentStatus.PENDING)

    @TypeConverter
    fun fromRecurrenceFrequency(freq: RecurrenceFrequency): String = freq.name

    @TypeConverter
    fun toRecurrenceFrequency(name: String): RecurrenceFrequency = runCatching { RecurrenceFrequency.valueOf(name) }.getOrDefault(RecurrenceFrequency.MONTHLY)

    @TypeConverter
    fun fromReconciliationStatus(status: ReconciliationStatus): String = status.name

    @TypeConverter
    fun toReconciliationStatus(name: String): ReconciliationStatus = runCatching { ReconciliationStatus.valueOf(name) }.getOrDefault(ReconciliationStatus.UNVERIFIED)

    @TypeConverter
    fun fromDueDateRuleType(rule: DueDateRuleType): String = rule.name

    @TypeConverter
    fun toDueDateRuleType(name: String): DueDateRuleType = runCatching { DueDateRuleType.valueOf(name) }.getOrDefault(DueDateRuleType.DAYS_AFTER_STATEMENT)

    @TypeConverter
    fun fromIntList(list: List<Int>?): String = list?.joinToString(",") ?: ""

    @TypeConverter
    fun toIntList(data: String?): List<Int> {
        if (data.isNullOrBlank()) return emptyList()
        return data.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    @TypeConverter
    fun fromEmiStatus(status: com.creditcardmanager.app.domain.model.EmiStatus): String = status.name

    @TypeConverter
    fun toEmiStatus(name: String): com.creditcardmanager.app.domain.model.EmiStatus =
        runCatching { com.creditcardmanager.app.domain.model.EmiStatus.valueOf(name) }.getOrDefault(com.creditcardmanager.app.domain.model.EmiStatus.ACTIVE)

    @TypeConverter
    fun fromEmiType(type: com.creditcardmanager.app.domain.model.EmiType): String = type.name

    @TypeConverter
    fun toEmiType(name: String): com.creditcardmanager.app.domain.model.EmiType =
        runCatching { com.creditcardmanager.app.domain.model.EmiType.valueOf(name) }.getOrDefault(com.creditcardmanager.app.domain.model.EmiType.STANDARD_INTEREST)

    @TypeConverter
    fun fromDetectedTransactionStatus(status: com.creditcardmanager.app.domain.detection.DetectedTransactionStatus): String = status.name

    @TypeConverter
    fun toDetectedTransactionStatus(name: String): com.creditcardmanager.app.domain.detection.DetectedTransactionStatus =
        runCatching { com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.valueOf(name) }.getOrDefault(com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.PENDING)
}
