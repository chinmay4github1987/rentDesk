package com.rentdesk.app.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// ─────────────────────────────────────────────────────────────────────────────
// Tenant
// ─────────────────────────────────────────────────────────────────────────────
@Parcelize
data class Tenant(
    val id: String = "",
    val brokerId: String = "",
    val propertyId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val leaseStart: String = "",
    // Joined from latest payment
    var rentStatus: String = "pending",
    var amountDue: Int = 0,
    var daysOverdue: Int = 0,
    // Joined from property
    var unitNumber: String = "",
    var address: String = "",
    var monthlyRent: Int = 0
) : Parcelable {

    /** "Ravi Kumar" → "RK" */
    val initials: String
        get() = name
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }

    /** True when this tenant has an unpaid balance */
    val hasUnpaidBalance: Boolean
        get() = rentStatus != "paid" && amountDue > 0
}

// ─────────────────────────────────────────────────────────────────────────────
// Property
// ─────────────────────────────────────────────────────────────────────────────
@Parcelize
data class Property(
    val id: String = "",
    val brokerId: String = "",
    val address: String = "",
    val unitNumber: String = "",
    val monthlyRent: Int = 0,
    val ownerName: String = "",
    val ownerPhone: String = ""
) : Parcelable

// ─────────────────────────────────────────────────────────────────────────────
// RentPayment
// ─────────────────────────────────────────────────────────────────────────────
@Parcelize
data class RentPayment(
    val id: String = "",
    val tenantId: String = "",
    val propertyId: String = "",
    val brokerId: String = "",
    /** Format: "2026-04" */
    val monthYear: String = "",
    val amount: Int = 0,
    /** "paid" | "overdue" | "pending" | "partial" */
    val status: String = "",
    val paidDate: String = "",
    val dueDate: String = "",
    val daysOverdue: Int = 0
) : Parcelable {

    /** "2026-04" → "Apr 2026" */
    val monthLabel: String
        get() {
            val parts = monthYear.split("-")
            if (parts.size < 2) return monthYear
            val months = listOf(
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
            )
            val month = parts[1].toIntOrNull() ?: return monthYear
            return "${months.getOrElse(month - 1) { "" }} ${parts[0]}"
        }

    val isPaid: Boolean get() = status == "paid"
    val isOverdue: Boolean get() = status == "overdue"
}

// ─────────────────────────────────────────────────────────────────────────────
// Message
// ─────────────────────────────────────────────────────────────────────────────
@Parcelize
data class Message(
    val id: String = "",
    val brokerId: String = "",
    val tenantId: String = "",
    val content: String = "",
    /** "broker" | "tenant" */
    val sentBy: String = "",
    val isRead: Boolean = false,
    val createdAt: String = ""
) : Parcelable {

    val isSentByBroker: Boolean get() = sentBy == "broker"

    /** "2026-04-21T09:41:00" → "09:41" */
    val timeLabel: String
        get() = try {
            val t = createdAt.split("T").getOrNull(1) ?: ""
            t.take(5)
        } catch (e: Exception) { "" }
}

// ─────────────────────────────────────────────────────────────────────────────
// Broker (Auth user)
// ─────────────────────────────────────────────────────────────────────────────
@Parcelize
data class Broker(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val agencyName: String = ""
) : Parcelable

// ─────────────────────────────────────────────────────────────────────────────
// Dashboard summary
// ─────────────────────────────────────────────────────────────────────────────
data class DashboardSummary(
    val totalTenants: Int = 0,
    val paidCount: Int = 0,
    val overdueCount: Int = 0,
    val pendingCount: Int = 0,
    val partialCount: Int = 0
)

// ─────────────────────────────────────────────────────────────────────────────
// Email request payload
// ─────────────────────────────────────────────────────────────────────────────
data class EmailRequest(
    val to: String,
    val subject: String,
    val body: String,
    val tenantName: String,
    val amount: Int,
    val daysOverdue: Int,
    val brokerName: String
)

// ─────────────────────────────────────────────────────────────────────────────
// Auth state
// ─────────────────────────────────────────────────────────────────────────────
sealed class AuthState {
    object Loading : AuthState()
    data class LoggedIn(val broker: Broker) : AuthState()
    object LoggedOut : AuthState()
}

// ─────────────────────────────────────────────────────────────────────────────
// UI State wrappers
// ─────────────────────────────────────────────────────────────────────────────
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    object Empty : UiState<Nothing>()
}

// ─────────────────────────────────────────────────────────────────────────────
// Filter options
// ─────────────────────────────────────────────────────────────────────────────
enum class RentFilter(val label: String, val key: String) {
    ALL("All", "all"),
    PAID("Paid", "paid"),
    OVERDUE("Overdue", "overdue"),
    PENDING("Pending", "pending"),
    PARTIAL("Partial", "partial");

    companion object {
        fun fromKey(key: String) = values().find { it.key == key } ?: ALL
    }
}