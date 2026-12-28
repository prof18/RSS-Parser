package com.prof18.rssparser.internal

/**
 * An Atom feed or entry can have more than one link. The higher the priority, the more likely the
 * link points to the web page of that feed or entry.
 */
internal object AtomLinkPriority {
    const val NONE = -1
    private const val RELATED = 0
    private const val OTHER = 1
    private const val MISSING_REL = 2
    private const val ALTERNATE = 3

    fun fromRel(rel: String?): Int {
        val normalized = rel?.lowercase()
        return when {
            normalized == "alternate" -> ALTERNATE
            normalized.isNullOrBlank() -> MISSING_REL
            normalized == "related" -> RELATED
            else -> OTHER
        }
    }
}
