package com.nexio.pixiv.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import com.haooz.softglass.shape.continuousClip

/** 设置行圆角：组内首尾行裁成与卡片一致的 G2 圆角，中间行直角。 */
@Composable
fun Modifier.preferenceClip(position: RowPosition): Modifier = when (position) {
    RowPosition.Single -> this.continuousClip(12.dp)
    RowPosition.First -> this.clip(
        ContinuousRoundedRectangle(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 8.dp, bottomStart = 8.dp),
    )
    RowPosition.Last -> this.clip(
        ContinuousRoundedRectangle(topStart = 8.dp, topEnd = 8.dp, bottomEnd = 12.dp, bottomStart = 12.dp),
    )
    RowPosition.Middle -> this.continuousClip(8.dp)
}

enum class RowPosition { Single, First, Middle, Last }
