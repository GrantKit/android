package io.grantkit.android.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Grant(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val name: String,
    val foundation: String,
    val program: String? = null,
    @SerialName("amount_requested") val amountRequested: Long? = null,
    @SerialName("duration_years") val durationYears: Int? = null,
    val deadline: String? = null,
    val status: String = "draft",
    @SerialName("solicitation_url") val solicitationUrl: String? = null,
    @SerialName("repo_url") val repoUrl: String? = null,
    @SerialName("share_token") val shareToken: String? = null,
    @SerialName("archived_at") val archivedAt: String? = null,
    @SerialName("archived_reason") val archivedReason: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    val isArchived: Boolean get() = archivedAt != null
}

@Serializable
data class Response(
    val id: String,
    @SerialName("grant_id") val grantId: String,
    val key: String,
    val title: String,
    val question: String? = null,
    val content: String? = null,
    @SerialName("word_limit") val wordLimit: Int? = null,
    @SerialName("char_limit") val charLimit: Int? = null,
    val status: String = "empty",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    val wordCount: Int get() = content?.trim()?.split("\\s+".toRegex())?.filter { it.isNotEmpty() }?.size ?: 0
    val charCount: Int get() = content?.length ?: 0

    val isOverLimit: Boolean get() = when {
        wordLimit != null -> wordCount > wordLimit
        charLimit != null -> charCount > charLimit
        else -> false
    }

    val percentage: Float get() = when {
        wordLimit != null && wordLimit > 0 -> (wordCount.toFloat() / wordLimit) * 100
        charLimit != null && charLimit > 0 -> (charCount.toFloat() / charLimit) * 100
        else -> 0f
    }
}

@Serializable
data class InternalDocument(
    val id: String,
    @SerialName("grant_id") val grantId: String,
    @SerialName("doc_type") val docType: String,
    val title: String,
    val recipient: String? = null,
    val content: String? = null,
    val status: String = "draft",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)
