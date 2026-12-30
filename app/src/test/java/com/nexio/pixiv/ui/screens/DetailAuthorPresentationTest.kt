package com.nexio.pixiv.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailAuthorPresentationTest {
    @Test fun recommendationsTitleChangesOnlyAtHeaderBoundary() {
        assertFalse(relatedSubtitleActive(true, -11, false, -12))
        assertTrue(relatedSubtitleActive(true, -12, false, -12))
        assertTrue(relatedSubtitleActive(true, -33, true, -12))
        assertFalse(relatedSubtitleActive(true, 50, false, -12))
        assertFalse(relatedSubtitleActive(false, -33, true, -12))
    }

    @Test fun recycledHeadingUsesRecommendationKeysAndTail() {
        assertTrue(isRelatedWorkKey(relatedWorkKey(123)))
        assertTrue(isRelatedWorkKey(RelatedTailKey))
        assertFalse(isRelatedWorkKey(RelatedHeadingKey))
        assertFalse(isRelatedWorkKey("author-group"))
        assertFalse(isRelatedWorkKey(123L))
        assertTrue(relatedSubtitleActive(true, null, true, 0))
        assertFalse(relatedSubtitleActive(true, null, false, 0))
    }

    @Test fun introStaysInlineOnlyWhenSpaceAllows() {
        assertTrue(authorIntroInline(304f, 1f))
        assertFalse(authorIntroInline(240f, 1f))
        assertFalse(authorIntroInline(304f, 1.5f))
        assertTrue(authorIntroInline(600f, 1.5f))
    }

    @Test fun edgeFadeOnlyWhereMoreContentExists() {
        assertEquals(false to false, authorWorksFade(false, false))
        assertEquals(false to true, authorWorksFade(false, true))
        assertEquals(true to false, authorWorksFade(true, false))
        assertEquals(true to true, authorWorksFade(true, true))
    }
}
