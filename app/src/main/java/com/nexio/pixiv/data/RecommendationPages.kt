package com.nexio.pixiv.data

import com.google.gson.JsonParser

/** A recommendation cursor can only extend a list once, and must retain its endpoint. */
internal class RecommendationPages(private val endpoint: String) {
    private val seen = HashSet<String>()

    fun reset() = seen.clear()

    fun accept(candidate: String?): String? {
        if (candidate.isNullOrBlank() || !candidate.startsWith("$endpoint?")) return null
        return candidate.takeIf { seen.add(it) }
    }
}

/** Unlike a real empty page, a malformed/error payload must remain retryable. */
internal fun validateRecommendationResponse(body: String, contentKey: String) {
    val root = JsonParser.parseString(body)
    require(root.isJsonObject && root.asJsonObject.get(contentKey)?.isJsonArray == true) {
        "Invalid recommendation response"
    }
}
