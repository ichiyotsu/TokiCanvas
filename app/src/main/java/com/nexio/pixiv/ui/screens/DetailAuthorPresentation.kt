package com.nexio.pixiv.ui.screens

internal const val RelatedHeadingKey = "related-title"
internal const val RelatedTailKey = "related-tail"
private const val RelatedWorkPrefix = "related-work:"

internal fun relatedWorkKey(id: Long): String = RelatedWorkPrefix + id

internal fun isRelatedWorkKey(key: Any): Boolean =
    key == RelatedTailKey || (key is String && key.startsWith(RelatedWorkPrefix))

/** Only switch after the recommendations header crosses the bottom of the floating subtitle.
 * Once that header is recycled, the visible recommendations/tail maintain the active section. */
internal fun relatedSubtitleActive(
    hasRelated: Boolean,
    headingOffset: Int?,
    relatedAtBoundary: Boolean,
    boundary: Int,
): Boolean = hasRelated && (headingOffset?.let { it <= boundary } ?: relatedAtBoundary)

/** Narrow and accessibility-scaled widths place intro on a second line rather than truncating the author. */
internal fun authorIntroInline(widthDp: Float, fontScale: Float): Boolean =
    widthDp >= 260f * fontScale.coerceAtLeast(1f)

/** Directional masks are applied only where more horizontal content actually exists. */
internal fun authorWorksFade(canScrollBackward: Boolean, canScrollForward: Boolean): Pair<Boolean, Boolean> =
    canScrollBackward to canScrollForward
