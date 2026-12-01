package com.chacha.live.logo

/**
 * 本地台标库的名字索引：精确命中优先，没命中再按忽略大小写与分隔符的归一化名匹配。
 * 归一化只在库内唯一时生效，避免把台标配错。
 */
class LogoIndex(names: Collection<String> = emptyList()) {

    private val exact = names.toHashSet()

    private val normalized = names
        .groupBy { normalize(it) }
        .filterValues { it.size == 1 }
        .mapValues { it.value.single() }

    fun find(candidates: List<String>): String? {
        for (candidate in candidates) {
            if (candidate in exact) {
                return candidate
            }
        }
        for (candidate in candidates) {
            normalized[normalize(candidate)]?.let { return it }
        }
        return null
    }

    private fun normalize(name: String): String =
        name.lowercase().filterNot { it.isWhitespace() || it == '-' || it == '_' || it == '·' }
}
