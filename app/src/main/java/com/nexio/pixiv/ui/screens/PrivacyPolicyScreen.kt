package com.nexio.pixiv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.haooz.nexioui.scrolledge.scrollEdge
import com.haooz.nexioui.topappbar.collapsibleTopInset
import com.nexio.pixiv.ui.components.CanvasDesign
import com.nexio.pixiv.ui.components.NexioSubPage
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexio.pixiv.ui.components.CodesignCard as Card
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.nexio.pixiv.data.I18n.t

/** 隐私政策全文页：标题 + 更新日期 + 分节卡片。 */
@Composable
internal fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    NexioSubPage(
        title = t("隐私政策"),
        subtitle = PrivacyPolicyText.updated,
        onBack = onBack,
    ) { behavior, _, _ ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().navigationBarsPadding()
                .scrollEdge(listState, behavior)
                .collapsibleTopInset(behavior)
                .nestedScroll(behavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = CanvasDesign.PageEdge, end = CanvasDesign.PageEdge,
                top = subPageTopPadding(hasSmallTitle = false), bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(CanvasDesign.GroupGap),
        ) {
            item {
                NexioText(
                    t("Pexiov 隐私政策"),
                    style = NexioTheme.textStyles.title3,
                    color = NexioTheme.colorScheme.onSurface,
                )
            }
            items(PrivacyPolicyText.sections) { section ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
                        NexioText(
                            text = section.title,
                            style = NexioTheme.textStyles.title3,
                            color = NexioTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(10.dp))
                        section.paragraphs.forEach { paragraph ->
                            NexioText(
                                text = paragraph,
                                style = NexioTheme.textStyles.body2,
                                color = NexioTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
