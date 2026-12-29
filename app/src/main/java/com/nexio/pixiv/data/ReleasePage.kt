package com.nexio.pixiv.data

/** Exact user-owned public release channel. */
internal object ReleasePage {
    const val BASE = "https://github.com/ichiyotsu/TokiCanvas/releases"
    const val LATEST = BASE
    fun tag(location: String?): String? {
        if (location == null) return null
        val absolute = if (location.startsWith('/')) "https://github.com$location" else location
        val prefix = "$BASE/tag/"
        if (!absolute.startsWith(prefix)) return null
        return absolute.removePrefix(prefix).takeIf { UpdateChecker.testNumber(it) != null }
    }
}
