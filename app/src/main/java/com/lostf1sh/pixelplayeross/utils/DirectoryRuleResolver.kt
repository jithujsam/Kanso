package com.lostf1sh.pixelplayeross.utils

/**
 * Resolves directory allow/deny rules using the nearest ancestor match strategy.
 * A more specific rule (longer path) always overrides a parent rule. Allowed rules
 * take precedence over blocked rules at the same depth to enable explicit overrides
 * inside excluded trees.
 */
class DirectoryRuleResolver(
    allowed: Set<String>,
    blocked: Set<String>,
    private val selectedFoldersOnly: Boolean = false
) {
    private val allowedRoots = allowed.mapNotNull { normalize(it) }.toSet()
    private val blockedRoots = blocked.mapNotNull { normalize(it) }.toSet()

    val isFilteringActive: Boolean
        get() = selectedFoldersOnly || blockedRoots.isNotEmpty()

    private val hasRules = allowedRoots.isNotEmpty() || blockedRoots.isNotEmpty()

    fun isBlocked(path: String): Boolean {
        if (selectedFoldersOnly) {
            if (allowedRoots.isEmpty()) return true
            val deepestAllowLen = deepestMatchLen(allowedRoots, path)
            if (deepestAllowLen == -1) return true
            val deepestBlockLen = deepestMatchLen(blockedRoots, path)
            return deepestBlockLen > deepestAllowLen
        }

        if (!hasRules) return false

        val deepestBlockLen = deepestMatchLen(blockedRoots, path)
        if (deepestBlockLen == -1) return false

        val deepestAllowLen = deepestMatchLen(allowedRoots, path)
        return deepestBlockLen > deepestAllowLen
    }

    private fun deepestMatchLen(roots: Set<String>, path: String): Int {
        var deepest = -1
        for (root in roots) {
            if (isParentOrSame(root, path) && root.length > deepest) {
                deepest = root.length
            }
        }
        return deepest
    }

    private fun normalize(path: String?): String? {
        if (path.isNullOrBlank()) return null
        return if (path.endsWith("/")) path.dropLast(1) else path
    }

    private fun isParentOrSame(root: String, path: String): Boolean {
        if (!path.startsWith(root, ignoreCase = true)) return false
        if (path.length == root.length) return true
        return path[root.length] == '/'
    }
}
