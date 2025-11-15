package com.example.collapsible.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.example.collapsible.model.VisibleRow
import com.example.collapsible.ui.theme.CONNECTOR_STROKE_DP
import com.example.collapsible.ui.theme.INDENT_STEP_DP
import com.example.collapsible.ui.theme.NODE_CENTER_Y_DP
import com.example.collapsible.ui.theme.X_BASE_DP

fun DrawScope.drawConnectors(
    row: VisibleRow,
    lineColor: Color,
    hasNextVisible: Boolean = false
) {
    val stroke = CONNECTOR_STROKE_DP.toPx()
    val centerY = NODE_CENTER_Y_DP.toPx()

    // Рисуем вертикальные линии для всех предыдущих уровней вложенности
    for (d in 1 until row.depth) {
        val x = (X_BASE_DP + d * INDENT_STEP_DP).toPx()

        // Проверяем по hasNextAtDepth, продолжается ли ветка на этом уровне
        if (d < row.hasNextAtDepth.size && row.hasNextAtDepth[d]) {
            // Ветка продолжается - рисуем НЕПРЕРЫВНУЮ линию через весь элемент
            drawLine(
                SolidColor(lineColor),
                Offset(x, 0f),
                Offset(x, size.height),
                strokeWidth = stroke
            )
        } else {
            // Ветка заканчивается - линия только до центра
            drawLine(
                SolidColor(lineColor),
                Offset(x, 0f),
                Offset(x, centerY),
                strokeWidth = stroke
            )
        }
    }

    // Рисуем линию для текущего уровня
    val baseDepth = if (row.depth == 0) 1 else row.depth
    val xCurr = (X_BASE_DP + baseDepth * INDENT_STEP_DP).toPx()

    if (row.depth == 0) {
        // Для ROOT комментария - линия идет вниз если есть replies
        if (row.comment.replies.isNotEmpty()) {
            // Линия от centerY (где кнопка Reply) вниз
            drawLine(
                SolidColor(lineColor),
                Offset(xCurr, centerY),
                Offset(xCurr, size.height),
                strokeWidth = stroke
            )
        }
        // НЕ рисуем горизонтальную линию для root
    } else {
        // Для вложенных комментариев
        // Линия сверху до центра всегда есть
        drawLine(
            SolidColor(lineColor),
            Offset(xCurr, 0f),
            Offset(xCurr, centerY),
            strokeWidth = stroke
        )

        // Линия вниз если есть продолжение
        if (row.comment.replies.isNotEmpty() || hasNextVisible) {
            drawLine(
                SolidColor(lineColor),
                Offset(xCurr, centerY),
                Offset(xCurr, size.height),
                strokeWidth = stroke
            )
        }

        // Горизонтальная линия к контенту (только для НЕ-root)
        drawLine(
            SolidColor(lineColor),
            Offset(xCurr, centerY),
            Offset(xCurr + 10.dp.toPx(), centerY),
            strokeWidth = stroke
        )
    }
}