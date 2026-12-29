package com.nexio.pixiv.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser

internal data class PublicWorkComment(
    val id: Long,
    val authorId: Long,
    val author: String,
    val text: String,
    val date: String,
    val hasReplies: Boolean,
    val stampId: String?,
)
internal data class PublicCommentPage(
    val items: List<PublicWorkComment>,
    val hasNext: Boolean,
    val rawCount: Int,
    val closed: Boolean,
)

/** Explicit closed response is distinct from an error or an empty page. */
internal object PublicComments {
    private fun JsonObject.value(key: String): String =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString.orEmpty()
    private fun JsonObject.flag(key: String): Boolean =
        get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean == true

    fun parse(raw: String): PublicCommentPage {
        val root = JsonParser.parseString(raw).asJsonObject
        val body = root.get("body")?.takeIf { it.isJsonObject }?.asJsonObject
        val message = root.value("message").lowercase()
        val flags = listOf("isCommentsClosed", "commentsClosed", "isCommentClosed", "commentClosed",
            "isCommentsDisabled", "commentsDisabled", "isCommentDisabled", "commentDisabled")
        val closed = flags.any { root.flag(it) || body?.flag(it) == true } ||
            ("评论" in message && ("关闭" in message || "關閉" in message)) ||
            ("comment" in message && ("closed" in message || "disabled" in message)) ||
            ("コメント" in message && ("締め切" in message || "オフ" in message))
        if (closed) return PublicCommentPage(emptyList(), false, 0, true)
        require(!root.flag("error")) { "Comments unavailable" }
        val array = body?.get("comments")?.takeIf { it.isJsonArray }?.asJsonArray
            ?: error("Invalid comment response")
        val items = array.mapNotNull { element ->
            val obj = element.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            val id = obj.value("id").toLongOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
            PublicWorkComment(id, obj.value("userId").toLongOrNull() ?: 0L, obj.value("userName"),
                obj.value("comment"), obj.value("commentDate"), obj.flag("hasReplies"),
                obj.value("stampId").takeIf { s -> s.isNotBlank() })
        }.distinctBy { it.id }
        return PublicCommentPage(items, body?.flag("hasNext") == true && array.size() > 0, array.size(), false)
    }
}
