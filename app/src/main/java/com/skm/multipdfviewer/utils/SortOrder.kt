package com.skm.multipdfviewer.utils

enum class SortOrder(val key: String) {
    NORMAL_ORDER("normal"),
    NEWEST("newest"),
    NAME_ASC("name_asc"),
    NAME_DESC("name_desc"),
    SIZE_ASC("size_asc"),
    SIZE_DESC("size_desc");

    companion object {
        fun fromKey(key: String?): SortOrder =
            entries.firstOrNull { it.key == key } ?: NEWEST
    }
}