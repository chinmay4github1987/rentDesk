package com.rentdesk.app.utils
object Constants {
    // ── Appwrite ──────────────────────────────────────────────────────────────
    const val ENDPOINT          = "https://cloud.appwrite.io/v1"
    const val PROJECT_ID        = "YOUR_PROJECT_ID"       // ← replace
    const val DATABASE_ID       = "rentdesk_db"

    // ── Collections ──────────────────────────────────────────────────────────
    const val COL_BROKERS       = "brokers"
    const val COL_PROPERTIES    = "properties"
    const val COL_TENANTS       = "tenants"
    const val COL_PAYMENTS      = "rent_payments"
    const val COL_MESSAGES      = "messages"

    // ── Functions ─────────────────────────────────────────────────────────────
    const val FN_SEND_EMAIL     = "69e76cd1002d25c9544a"

    // ── Payment statuses ─────────────────────────────────────────────────────
    const val STATUS_PAID       = "paid"
    const val STATUS_OVERDUE    = "overdue"
    const val STATUS_PENDING    = "pending"
    const val STATUS_PARTIAL    = "partial"

    // ── DataStore prefs ──────────────────────────────────────────────────────
    const val PREF_BROKER_ID    = "broker_id"
    const val PREF_BROKER_NAME  = "broker_name"
    const val PREF_BROKER_EMAIL = "broker_email"
}