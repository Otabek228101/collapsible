package com.example.collapsible.model

data class VisibleRow(
    val comment: Comment,
    val depth: Int,
    val hasNextAtDepth: List<Boolean>
)
