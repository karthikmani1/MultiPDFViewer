package com.skm.multipdfviewer.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.skm.multipdfviewer.pojo.PDFData
import kotlinx.coroutines.flow.Flow

@Dao
interface DatabaseDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFiles(pdfData: ArrayList<PDFData>):List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFiles(pdfData:PDFData):Long

    @Query("SELECT * FROM pdf_table")
    fun getAllFiles(): List<PDFData>//Flow<List<PDFData>>

    @Query("UPDATE pdf_table SET fav = :fav WHERE id LIKE :id")
    suspend fun updateFav(fav: Int, id: Long)

    @Query("DELETE FROM pdf_table")
    suspend fun deleteTable()

    @Query("SELECT * FROM pdf_table WHERE fav LIKE :fav")
    fun getFav(fav: Int): Flow<List<PDFData>>

    @Query("DELETE FROM pdf_table WHERE id LIKE :id")
    suspend fun deleteRow(id: Long)

    @Query("UPDATE pdf_table SET contact = :contact WHERE id LIKE :id")
    suspend fun updateCallStatus(contact: Int, id: Long)

    @Query("DELETE FROM pdf_table WHERE fav != 1")
    suspend fun deleteExceptLiked()

}