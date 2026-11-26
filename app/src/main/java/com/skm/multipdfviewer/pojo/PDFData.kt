package com.skm.multipdfviewer.pojo

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pdf_table")
data class PDFData(
    @ColumnInfo(name = "uri")
    var sUri: String? = null,
    @ColumnInfo(name = "name")
    var name: String? = null,
    @ColumnInfo(name = "fav")
    var like: Int? = 0,
    @ColumnInfo(name = "amount")
    var amount: Int? = 0,
    @ColumnInfo(name = "contact")
    var contact: Int? = 0,
    @ColumnInfo(name = "selected")
    var selected: Int? = 0,
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    @ColumnInfo(name = "size")
    var size: Long = 0,
    @ColumnInfo(name = "last_page")
    var lastPage: Int = 0
)
