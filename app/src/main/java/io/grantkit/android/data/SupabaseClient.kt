package io.grantkit.android.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.grantkit.android.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object SupabaseManager {
    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_ANON_KEY
    ) {
        install(Auth) {
            scheme = "io.grantkit.android"
            host = "auth-callback"
        }
        install(Postgrest)
    }

    val sessionStatus: Flow<SessionStatus> get() = client.auth.sessionStatus

    val isLoggedIn: Flow<Boolean> get() = sessionStatus.map { status ->
        status is SessionStatus.Authenticated
    }

    val userEmail: String? get() = client.auth.currentUserOrNull()?.email

    suspend fun signInWithGoogle() {
        client.auth.signInWith(Google)
    }

    suspend fun signOut() {
        client.auth.signOut()
    }

    // Grants
    suspend fun getActiveGrants(): List<Grant> {
        return client.from("grants")
            .select {
                filter {
                    isExact("archived_at", null)
                }
                order("deadline", Order.ASCENDING)
            }
            .decodeList()
    }

    suspend fun getArchivedGrants(): List<Grant> {
        return client.from("grants")
            .select {
                filter {
                    not { isExact("archived_at", null) }
                }
                order("archived_at", Order.DESCENDING)
            }
            .decodeList()
    }

    suspend fun getGrant(id: String): Grant? {
        return client.from("grants")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeSingleOrNull()
    }

    suspend fun archiveGrant(id: String, reason: String = "other") {
        client.from("grants")
            .update(buildJsonObject {
                put("archived_at", java.time.Instant.now().toString())
                put("archived_reason", reason)
                put("status", "archived")
            }) {
                filter {
                    eq("id", id)
                }
            }
    }

    suspend fun restoreGrant(id: String, newStatus: String = "draft") {
        client.from("grants")
            .update(buildJsonObject {
                put("archived_at", null as String?)
                put("archived_reason", null as String?)
                put("status", newStatus)
            }) {
                filter {
                    eq("id", id)
                }
            }
    }

    // Responses
    suspend fun getResponses(grantId: String): List<Response> {
        return client.from("responses")
            .select {
                filter {
                    eq("grant_id", grantId)
                }
                order("key", Order.ASCENDING)
            }
            .decodeList()
    }

    suspend fun updateResponse(id: String, content: String, status: String) {
        client.from("responses")
            .update(buildJsonObject {
                put("content", content)
                put("status", status)
            }) {
                filter {
                    eq("id", id)
                }
            }
    }

    // Internal Documents
    suspend fun getInternalDocuments(grantId: String): List<InternalDocument> {
        return client.from("internal_documents")
            .select {
                filter {
                    eq("grant_id", grantId)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList()
    }
}
