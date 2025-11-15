package com.example.collapsible

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.collapsible.model.Comment
import com.example.collapsible.model.VisibleRow
import java.time.Instant

class ThreadViewModel : ViewModel() {
    var collapsedIds by mutableStateOf(setOf<String>())
        private set

    fun toggleCollapse(id: String) {
        collapsedIds = if (collapsedIds.contains(id)) collapsedIds - id else collapsedIds + id
    }

    fun buildVisible(): List<VisibleRow> {
        val roots = demoData()
        val out = mutableListOf<VisibleRow>()
        data class Frame(val comment: Comment, val depth: Int, val siblingIndex: Int, val siblingCount: Int)
        val queue = ArrayDeque<Frame>()
        roots.forEachIndexed { idx, c -> queue.addLast(Frame(c, 0, idx, roots.size)) }
        val hasNextAtDepth = mutableListOf<Boolean>()
        while (queue.isNotEmpty()) {
            val f = queue.removeFirst()
            if (f.depth >= hasNextAtDepth.size) hasNextAtDepth.add(false)
            hasNextAtDepth[f.depth] = f.siblingIndex < f.siblingCount - 1
            out.add(VisibleRow(f.comment, f.depth, hasNextAtDepth.toList()))
            if (collapsedIds.contains(f.comment.id)) continue
            val children = f.comment.replies
            children.forEachIndexed { idx, c -> queue.add(idx, Frame(c, f.depth + 1, idx, children.size)) }
        }
        return out
    }

    private fun demoData(): List<Comment> {
        val now = Instant.now()
        val leaf1 = Comment(
            id = "c1_1_1",
            parentId = "c1_1",
            authorName = "Alice",
            title = "Shipping vs perfection",
            content = "Yep — totally agree that shipping fast beats perfection.",
            timestamp = now.minusSeconds(60L * 20)
        )
        val child1 = Comment(
            id = "c1_1",
            parentId = "c1",
            authorName = "Bruno",
            title = "Lessons from a todo app",
            content = "I built a todo app for 6 months before realizing people just wanted a checkbox widget.",
            timestamp = now.minusSeconds(60L * 60 * 2),
            replies = listOf(leaf1)
        )
        val child2 = Comment(
            id = "c1_2",
            parentId = "c1",
            authorName = "Cora",
            title = "Architecture debt",
            content = "Counterpoint: architecture debt can kill momentum later. A week of design saves months of rewrites.",
            timestamp = now.minusSeconds(60L * 60 * 36)
        )
        val midChild = Comment(
            id = "c1_3",
            parentId = "c1",
            authorName = "Dmitri",
            title = "Cohort onboarding",
            content = "I tried cohort-based onboarding. Drop-off fell by 27%. Focus on one metric at a time.",
            timestamp = now.minusSeconds(60L * 60 * 50),
            replies = listOf(
                Comment(
                    id = "c1_3_1",
                    parentId = "c1_3",
                    authorName = "Elena",
                    title = "Platform segments",
                    content = "Do you segment by platform? iOS vs Android had different retention for us.",
                    timestamp = now.minusSeconds(60L * 60 * 4)
                ),
                Comment(
                    id = "c1_3_2",
                    parentId = "c1_3",
                    authorName = "Farid",
                    title = "Shorter signup",
                    content = "Same result here after we cut our signup form in half.",
                    timestamp = now.minusSeconds(60L * 30)
                )
            )
        )
        val root = Comment(
            id = "c1",
            authorName = "DreamSyntaxHiker",
            title = "I Tried to Build a Language-Learning App. It Didn’t Go as Planned.",
            content = "I spent 9 months building what I thought users wanted. Turns out they didn’t want my Frankenstein. They wanted working flashcards.",
            timestamp = now.minusSeconds(86400 * 2L),
            channel = "/ProductReflection",
            tags = listOf("Top 1% Poster"),
            replies = listOf(child1, child2, midChild)
        )
        return listOf(root)
    }
}
