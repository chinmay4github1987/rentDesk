package com.rentdesk.app.data.repository

import com.rentdesk.app.data.model.*
import com.rentdesk.app.network.AppwriteClient
import com.rentdesk.app.utils.Constants
import io.appwrite.ID
import io.appwrite.Query
import io.appwrite.models.Document
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppwriteRepository @Inject constructor() {

    private val db  get() = AppwriteClient.getDatabases()
    private val fn  get() = AppwriteClient.getFunctions()
    private val acc get() = AppwriteClient.getAccount()

    // ─── AUTH ──────────────────────────────────────────────────────────────────

    suspend fun login(email: String, password: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val session = acc.createEmailPasswordSession(email, password)
                session.userId
            }
        }

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val user = acc.create(ID.unique(), email, password, name)
            acc.createEmailPasswordSession(email, password)
            user.id
        }
    }

    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { acc.deleteSession("current") } as Result<Unit>
    }

    suspend fun getCurrentUserId(): Result<String> = withContext(Dispatchers.IO) {
        runCatching { acc.get().id }
    }

    // ─── TENANTS ──────────────────────────────────────────────────────────────

    suspend fun getTenants(brokerId: String): Result<List<Tenant>> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.listDocuments(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_TENANTS,
                    queries      = listOf(
                        Query.equal("broker_id", brokerId),
                        Query.limit(100)
                    )
                ).documents.map { it.toTenant() }
            }
        }

    suspend fun addTenant(tenant: Tenant): Result<Tenant> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.createDocument(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_TENANTS,
                    documentId   = ID.unique(),
                    data         = mapOf(
                        "broker_id"   to tenant.brokerId,
                        "property_id" to tenant.propertyId,
                        "name"        to tenant.name,
                        "email"       to tenant.email,
                        "phone"       to tenant.phone,
                        "lease_start" to tenant.leaseStart
                    )
                ).toTenant()
            }
        }

    // ─── PAYMENTS ─────────────────────────────────────────────────────────────

    suspend fun getAllPayments(brokerId: String): Result<List<RentPayment>> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.listDocuments(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_PAYMENTS,
                    queries      = listOf(
                        Query.equal("broker_id", brokerId),
                        Query.limit(200)
                    )
                ).documents.map { it.toPayment() }
            }
        }

    suspend fun getPaymentsForTenant(tenantId: String): Result<List<RentPayment>> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.listDocuments(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_PAYMENTS,
                    queries      = listOf(
                        Query.equal("tenant_id", tenantId),
                        Query.orderDesc("\$createdAt"),
                        Query.limit(24)
                    )
                ).documents.map { it.toPayment() }
            }
        }

    suspend fun getOverduePayments(brokerId: String): Result<List<RentPayment>> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.listDocuments(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_PAYMENTS,
                    queries      = listOf(
                        Query.equal("broker_id", brokerId),
                        Query.notEqual("status", Constants.STATUS_PAID),
                        Query.orderDesc("days_overdue"),
                        Query.limit(100)
                    )
                ).documents.map { it.toPayment() }
            }
        }

    suspend fun markAsPaid(paymentId: String, paidDate: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.updateDocument(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_PAYMENTS,
                    documentId   = paymentId,
                    data         = mapOf(
                        "status"       to Constants.STATUS_PAID,
                        "paid_date"    to paidDate,
                        "days_overdue" to 0
                    )
                )
                Unit
            }
        }

    suspend fun createPayment(payment: RentPayment): Result<RentPayment> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.createDocument(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_PAYMENTS,
                    documentId   = ID.unique(),
                    data         = mapOf(
                        "tenant_id"    to payment.tenantId,
                        "property_id"  to payment.propertyId,
                        "broker_id"    to payment.brokerId,
                        "month_year"   to payment.monthYear,
                        "amount"       to payment.amount,
                        "status"       to payment.status,
                        "due_date"     to payment.dueDate,
                        "days_overdue" to payment.daysOverdue
                    )
                ).toPayment()
            }
        }

    // ─── MESSAGES ─────────────────────────────────────────────────────────────

    suspend fun getMessages(brokerId: String, tenantId: String): Result<List<Message>> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.listDocuments(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_MESSAGES,
                    queries      = listOf(
                        Query.equal("broker_id", brokerId),
                        Query.equal("tenant_id", tenantId),
                        Query.orderAsc("\$createdAt"),
                        Query.limit(200)
                    )
                ).documents.map { it.toMessage() }
            }
        }

    suspend fun sendMessage(message: Message): Result<Message> =
        withContext(Dispatchers.IO) {
            runCatching {
                db.createDocument(
                    databaseId   = Constants.DATABASE_ID,
                    collectionId = Constants.COL_MESSAGES,
                    documentId   = ID.unique(),
                    data         = mapOf(
                        "broker_id"  to message.brokerId,
                        "tenant_id"  to message.tenantId,
                        "content"    to message.content,
                        "sent_by"    to message.sentBy,
                        "is_read"    to false,
                        "created_at" to message.createdAt
                    )
                ).toMessage()
            }
        }

    // ─── EMAIL FUNCTION ────────────────────────────────────────────────────────

    suspend fun sendEmail(request: EmailRequest): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("to",          request.to)
                    put("subject",     request.subject)
                    put("body",        request.body)
                    put("tenantName",  request.tenantName)
                    put("amount",      request.amount)
                    put("daysOverdue", request.daysOverdue)
                    put("brokerName",  request.brokerName)
                }.toString()

                val result = fn.createExecution(
                    functionId = Constants.FN_SEND_EMAIL,
                    body       = payload
                )
                JSONObject(result.responseBody).optBoolean("success", false)
            }
        }

    // ─── MAPPERS ──────────────────────────────────────────────────────────────

    private fun Document<Map<String, Any>>.toTenant() = Tenant(
        id         = id,
        brokerId   = data["broker_id"]   as? String ?: "",
        propertyId = data["property_id"] as? String ?: "",
        name       = data["name"]        as? String ?: "",
        email      = data["email"]       as? String ?: "",
        phone      = data["phone"]       as? String ?: "",
        leaseStart = data["lease_start"] as? String ?: ""
    )

    private fun Document<Map<String, Any>>.toPayment() = RentPayment(
        id          = id,
        tenantId    = data["tenant_id"]    as? String ?: "",
        propertyId  = data["property_id"]  as? String ?: "",
        brokerId    = data["broker_id"]    as? String ?: "",
        monthYear   = data["month_year"]   as? String ?: "",
        amount      = (data["amount"]      as? Number)?.toInt() ?: 0,
        status      = data["status"]       as? String ?: "",
        paidDate    = data["paid_date"]    as? String ?: "",
        dueDate     = data["due_date"]     as? String ?: "",
        daysOverdue = (data["days_overdue"] as? Number)?.toInt() ?: 0
    )

    private fun Document<Map<String, Any>>.toMessage() = Message(
        id        = id,
        brokerId  = data["broker_id"]  as? String ?: "",
        tenantId  = data["tenant_id"]  as? String ?: "",
        content   = data["content"]    as? String ?: "",
        sentBy    = data["sent_by"]    as? String ?: "",
        isRead    = data["is_read"]    as? Boolean ?: false,
        createdAt = data["created_at"] as? String ?: ""
    )
}