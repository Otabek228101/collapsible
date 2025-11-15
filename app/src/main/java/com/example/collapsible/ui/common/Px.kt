package com.example.collapsible.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

@Composable
fun Dp.toPxF(): Float = with(LocalDensity.current) { this@toPxF.toPx() }
