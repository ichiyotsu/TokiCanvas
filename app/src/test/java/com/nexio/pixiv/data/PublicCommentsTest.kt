package com.nexio.pixiv.data

import org.junit.Assert.*
import org.junit.Test

class PublicCommentsTest {
    @Test fun paginationAndDuplicateRowsPreserveRawOffset() {
        val page = PublicComments.parse("""{"error":false,"body":{"hasNext":true,"comments":[
            {"id":"1","userId":"10","userName":"A","comment":"test","hasReplies":true},
            {"id":"1","userName":"A","comment":"duplicate"},{"id":"bad"}]}}""")
        assertEquals(3, page.rawCount)
        assertEquals(1, page.items.size)
        assertTrue(page.items[0].hasReplies)
        assertTrue(page.hasNext)
    }
    @Test fun closedCommentsAreNotAnEmptyOrFailedPage() {
        assertTrue(PublicComments.parse("""{"error":true,"message":"comments disabled"}""").closed)
    }
    @Test(expected = IllegalArgumentException::class)
    fun serverErrorRemainsFailure() {
        PublicComments.parse("""{"error":true,"message":"login required"}""")
    }
}
