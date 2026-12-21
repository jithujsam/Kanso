package com.lostf1sh.pixelplayeross.utils

/**
 * Shared helper for computing allowed parent directories by applying blocked rules.
 */
object DirectoryFilterUtils {
    suspend fun computeAllowedParentDirs(
        allowedDirs: Set<String>,
        blockedDirs: Set<String>,
        getAllParentDirs: suspend () -> List<String>,
        normalizePath: (String) -> String,
        selectedFoldersOnly: Boolean = false
    ): Pair<List<String>, Boolean> {
        if (!selectedFoldersOnly && blockedDirs.isEmpty()) return Pair(emptyList(), false)

        val resolver = DirectoryRuleResolver(
            allowed = allowedDirs.map(normalizePath).toSet(),
            blocked = blockedDirs.map(normalizePath).toSet(),
            selectedFoldersOnly = selectedFoldersOnly
        )
        val allParentDirs = getAllParentDirs()
        val allowedParentDirs = allParentDirs.filter { parentDir ->
            !resolver.isBlocked(normalizePath(parentDir))
        }
        return Pair(allowedParentDirs, true)
    }
}
