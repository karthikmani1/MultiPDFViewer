package com.skm.multipdfviewer.pojo

import android.net.Uri
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize

@Entity(tableName = "pdf_table")
@Parcelize
data class PDFData(
    //var uri: Uri? = null,
    @ColumnInfo(name ="uri")
    var sUri: String? = null,
    @ColumnInfo(name = "name")
    var name: String? = null,
    /*@ColumnInfo(typeAffinity = ColumnInfo.BLOB)
    var pdfBArr: ByteArray? = null,*/
    @ColumnInfo(name = "fav")
    var like: Int? = 0,
    @ColumnInfo(name = "amount")
    var amount: Int? = 0,
    @ColumnInfo(name = "contact")
    var contact: Int? = 0,
    @ColumnInfo(name = "selected")
    var selected: Int? = 0,
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0

): Parcelable
