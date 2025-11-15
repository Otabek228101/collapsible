package com.example.collapsible.model

import java.time.Duration
import java.time.Instant
import kotlin.math.abs

data class Comment(
    val id: String,
    val parentId: String? = null,
    val authorName: String,
    val title: String? = null,
    val content: String,
    val timestamp: Instant,
    val tags: List<String> = emptyList(),
    val channel: String? = null,
    val replies: List<Comment> = emptyList()
)

fun countDescendants(comment: Comment): Int {
    var total = 0
    fun dfs(c: Comment) {
        total += c.replies.size
        c.replies.forEach { dfs(it) }
    }
    dfs(comment)
    return total
}

fun Instant.relativeTime(from: Instant = Instant.now()): String {
    val minutes = abs(Duration.between(this, from).toMinutes())
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> if (minutes == 1L) "1 minute ago" else "$minutes minutes ago"
        minutes < 60 * 24 -> {
            val h = minutes / 60
            if (h == 1L) "1 hour ago" else "$h hours ago"
        }
        minutes < 60 * 24 * 7 -> {
            val d = minutes / (60 * 24)
            if (d == 1L) "1 day ago" else "$d days ago"
        }
        else -> {
            val w = minutes / (60 * 24 * 7)
            if (w == 1L) "1 week ago" else "$w weeks ago"
        }
    }
}
