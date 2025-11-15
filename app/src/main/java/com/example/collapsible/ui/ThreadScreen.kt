package com.example.collapsible.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Reply
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import com.example.collapsible.ThreadViewModel
import com.example.collapsible.model.VisibleRow
import com.example.collapsible.model.countDescendants
import com.example.collapsible.model.relativeTime
import com.example.collapsible.ui.theme.Palette
import com.example.collapsible.ui.theme.GUTTER_WIDTH_DP
import com.example.collapsible.ui.theme.NODE_CENTER_Y_DP
import com.example.collapsible.ui.theme.INDENT_STEP_DP
import com.example.collapsible.ui.theme.X_BASE_DP
import com.example.collapsible.ui.theme.CONNECTOR_STROKE_DP
import com.example.collapsible.ui.theme.PILL_RADIUS_DP
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(vm: ThreadViewModel) {
    val rows = vm.buildVisible()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Collapsible Thread", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                scrollBehavior = scrollBehavior
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
        ) {
            itemsIndexed(rows, key = { _, it -> it.comment.id }) { index, row ->
                val isCollapsed = vm.collapsedIds.contains(row.comment.id)
                val lineColor = MaterialTheme.colorScheme.outlineVariant
                val connectorDepth = if (row.depth == 0) 1 else row.depth
                val connectorXDp: Dp = X_BASE_DP + connectorDepth * INDENT_STEP_DP
                val hasChildren = row.comment.replies.isNotEmpty()

                // Проверяем, есть ли следующий элемент на том же уровне или глубже
                val nextRow = if (index < rows.lastIndex) rows[index + 1] else null
                val hasNextAtSameOrDeeperLevel = nextRow != null && nextRow.depth >= row.depth

                // МАСШТАБ для всего комментария в зависимости от глубины
                val scale = when (row.depth) {
                    0 -> 1.0f      // Root - 100% размер
                    1 -> 0.95f     // Level 1 - 95%
                    2 -> 0.90f     // Level 2 - 90%
                    3 -> 0.85f     // Level 3 - 85%
                    else -> 0.82f  // Level 4+ - 82%
                }

                val avatarSize = 40.dp
                val cardPad = 14.dp

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale)
                        .drawBehind {
                            drawConnectors(
                                row = row,
                                lineColor = lineColor,
                                hasNextVisible = hasNextAtSameOrDeeperLevel
                            )
                        }
                        .padding(start = GUTTER_WIDTH_DP, end = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(avatarSize)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = row.comment.authorName.firstOrNull()?.uppercase() ?: "U",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    // Card with content
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                            .padding(horizontal = cardPad, vertical = cardPad)
                    ) {
                        // Author and time
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.comment.authorName,
                                fontSize = 14.sp,
                                fontWeight = if (row.depth == 0) FontWeight.SemiBold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = row.comment.timestamp.relativeTime(Instant.now()),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.weight(1f))
                        }

                        // Tags
                        if (row.comment.tags.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Row {
                                row.comment.tags.forEach { tag ->
                                    AssistChip(
                                        onClick = {},
                                        label = { Text(tag, fontSize = 11.sp) },
                                        enabled = false,
                                        modifier = Modifier.height(26.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                            }
                        }

                        // Channel (only for root)
                        if (row.depth == 0 && row.comment.channel != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = row.comment.channel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Palette.Primary
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Title
                        Text(
                            text = row.comment.title ?: row.comment.content.take(64),
                            fontSize = if (row.depth == 0) 20.sp else 16.sp,
                            fontWeight = if (row.depth == 0) FontWeight.Bold else FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = if (row.depth == 0) 26.sp else 20.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        // Body text
                        Text(
                            text = row.comment.content,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 19.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        // Bottom actions
                        BottomActions(
                            isCollapsed = isCollapsed,
                            hiddenCount = if (isCollapsed) countDescendants(row.comment) else 0,
                            onToggle = { if (hasChildren) vm.toggleCollapse(row.comment.id) },
                            lineColor = lineColor,
                            connectorX = connectorXDp,
                            showToggle = hasChildren,
                            avatarSize = avatarSize,
                            cardPad = cardPad,
                            hasNextVisible = hasNextAtSameOrDeeperLevel,
                            isRoot = row.depth == 0
                        )
                    }
                }

                // Небольшой spacing между комментариями
                if (index < rows.lastIndex) {
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun BottomActions(
    isCollapsed: Boolean,
    hiddenCount: Int,
    onToggle: () -> Unit,
    lineColor: Color,
    connectorX: Dp,
    showToggle: Boolean,
    avatarSize: Dp,
    cardPad: Dp,
    hasNextVisible: Boolean,
    isRoot: Boolean
) {
    val leftInset = GUTTER_WIDTH_DP + avatarSize + 10.dp + cardPad
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                if (!isRoot) {
                    val xLocal = connectorX.toPx() - leftInset.toPx()
                    val stroke = CONNECTOR_STROKE_DP.toPx()
                    val y = size.height / 2f

                    // Для НЕ-root комментариев рисуем линию в BottomActions
                    if (hasNextVisible || isCollapsed) {
                        drawLine(
                            SolidColor(lineColor),
                            Offset(xLocal, 0f),
                            Offset(xLocal, y),
                            strokeWidth = stroke
                        )

                        if (hasNextVisible && !isCollapsed) {
                            drawLine(
                                SolidColor(lineColor),
                                Offset(xLocal, y),
                                Offset(xLocal, size.height),
                                strokeWidth = stroke
                            )
                        }
                    } else {
                        drawLine(
                            SolidColor(lineColor),
                            Offset(xLocal, 0f),
                            Offset(xLocal, y),
                            strokeWidth = stroke
                        )
                    }

                    drawLine(
                        SolidColor(lineColor),
                        Offset(xLocal, y),
                        Offset(xLocal + 10.dp.toPx(), y),
                        strokeWidth = stroke
                    )
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showToggle) {
            Spacer(Modifier.width(10.dp))
            if (isCollapsed) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(PILL_RADIUS_DP))
                        .clickable(onClick = onToggle)
                        .background(Palette.ActionCollapseBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = null,
                        tint = Palette.ActionText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Show $hiddenCount ${if (hiddenCount == 1) "reply" else "replies"}",
                        color = Palette.ActionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                IconButton(onClick = onToggle, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.Remove,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
        } else {
            Spacer(Modifier.weight(1f))
        }

        // Reply button
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Reply,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "Reply",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
    }
}