package com.rentdesk.app.data.model

data class AppwriteUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String  // "broker" or "tenant"
)

data class Tenant(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val unitNumber: String,
    val monthlyRent: Long,
    val rentStatus: String,   // "paid" | "overdue" | "pending" | "partial"
    val daysOverdue: Int = 0,
    val brokerId: String
) {
    val initials: String
        get() = name.split(" ")
            .take(2)
            .joinToString("") { it.first().uppercase() }
}