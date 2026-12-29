package com.nexio.pixiv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.scrolledge.scrollEdge
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.nexioui.topappbar.collapsibleTopInset
import com.nexio.pixiv.data.ExternalOpen
import com.nexio.pixiv.data.I18n.t
import com.nexio.pixiv.data.MuteStore
import com.nexio.pixiv.data.PixivRepository
import com.nexio.pixiv.data.PublicWorkComment
import com.nexio.pixiv.ui.components.CodesignCard
import com.nexio.pixiv.ui.components.CodesignTextButton
import com.nexio.pixiv.ui.components.NexioSubPage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Artwork and novel discussion, rendered with Canvas's shared secondary-page shell.
 * Read only in app; writing stays on the official work page. */
@Composable
internal fun WorkCommentsScreen(
    workId: Long,
    novel: Boolean,
    title: String,
    onBack: () -> Unit,
    onOpenUser: (Long) -> Unit,
) {
    val repository = remember { PixivRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var rows by remember(workId, novel) { mutableStateOf<List<PublicWorkComment>>(emptyList()) }
    var offset by remember(workId, novel) { mutableStateOf(0) }
    var more by remember(workId, novel) { mutableStateOf(true) }
    var busy by remember(workId, novel) { mutableStateOf(false) }
    var failed by remember(workId, novel) { mutableStateOf(false) }
    var closed by remember(workId, novel) { mutableStateOf(false) }
    val replies = remember(workId, novel) { mutableStateMapOf<Long, List<PublicWorkComment>>() }
    val replyNext = remember(workId, novel) { mutableStateMapOf<Long, Int>() }
    val replyBusy = remember(workId, novel) { mutableStateMapOf<Long, Boolean>() }
    val replyFailed = remember(workId, novel) { mutableStateMapOf<Long, Boolean>() }

    fun fetch(reset: Boolean = false) {
        if (busy || (!reset && !more)) return
        busy = true; failed = false
        scope.launch {
            try {
                val start = if (reset) 0 else offset
                val page = repository.workComments(novel, workId, start)
                rows = (if (reset) page.items else rows + page.items).distinctBy { it.id }
                offset = start + page.rawCount
                more = page.hasNext
                closed = page.closed
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { failed = true }
            finally { busy = false }
        }
    }
    fun fetchReplies(id: Long) {
        if (replyBusy[id] == true || replyNext[id] == 0) return
        replyBusy[id] = true; replyFailed[id] = false
        scope.launch {
            try {
                val index = replyNext[id] ?: 1
                val page = repository.workCommentReplies(novel, id, index)
                replies[id] = (replies[id].orEmpty() + page.items).distinctBy { it.id }
                replyNext[id] = if (page.hasNext) index + 1 else 0
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { replyFailed[id] = true }
            finally { replyBusy[id] = false }
        }
    }
    LaunchedEffect(workId, novel) { fetch(reset = true) }
    NexioSubPage(title = t("评论"), subtitle = title, onBack = onBack,
        recordKey = listOf(rows.size, busy, failed, closed, replies.size)) { behavior, _, _ ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().scrollEdge(listState, behavior)
                .collapsibleTopInset(behavior).nestedScroll(behavior.nestedScrollConnection),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp,
                top = subPageTopPadding(hasSmallTitle = false), bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (closed) item { NexioText(t("评论区已关闭"), color = NexioTheme.colorScheme.onSurfaceVariant) }
            else if (busy && rows.isEmpty()) item { NexioText(t("加载中…")) }
            else if (!busy && !failed && rows.isEmpty()) item { NexioText(t("暂无评论")) }
            items(rows.filterNot { MuteStore.hiddenUser(it.authorId) }, key = { it.id }) { row ->
                CodesignCard(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CommentTextRow(row, onOpenUser)
                        replies[row.id].orEmpty().filterNot { MuteStore.hiddenUser(it.authorId) }.forEach { reply ->
                            Column(Modifier.padding(start = 16.dp)) { CommentTextRow(reply, onOpenUser) }
                        }
                        if (row.hasReplies && replyNext[row.id] != 0) {
                            CodesignTextButton(
                                text = if (replyBusy[row.id] == true) t("加载中…") else if (replyFailed[row.id] == true) t("重试") else if (replies[row.id].isNullOrEmpty()) t("查看回复") else t("加载更多"),
                                enabled = replyBusy[row.id] != true, onClick = { fetchReplies(row.id) },
                            )
                        }
                    }
                }
            }
            if (failed || more && rows.isNotEmpty()) item {
                CodesignTextButton(text = if (failed) t("重试") else if (busy) t("加载中…") else t("加载更多"),
                    enabled = !busy, onClick = { fetch(reset = rows.isEmpty()) }, modifier = Modifier.fillMaxWidth())
            }
            item {
                CodesignTextButton(text = t("在浏览器打开"), onClick = {
                    ExternalOpen.open(context, if (novel) "https://www.pixiv.net/novel/show.php?id=$workId"
                        else "https://www.pixiv.net/artworks/$workId")
                }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CommentTextRow(row: PublicWorkComment, onOpenUser: (Long) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CodesignTextButton(text = row.author.ifBlank { t("匿名用户") },
            enabled = row.authorId > 0, onClick = { onOpenUser(row.authorId) })
        NexioText(row.date, color = NexioTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
    if (row.text.isNotBlank()) NexioText(row.text, color = NexioTheme.colorScheme.onSurface)
    else if (row.stampId != null) NexioText(t("贴纸评论"), color = NexioTheme.colorScheme.onSurfaceVariant)
}
