package com.skm.multipdfviewer.utils

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.Locale


object AppUtils {
    const val POSITION = "POSITION"
    const val DATA = "DATA"
    const val LISTDATA = "LISTDATA"
    const val FAV = "FAV"
    const val ALL = "ALL"
    const val OPEN = "OPEN"
    const val FILTER = "FILTER"

    // https://stackoverflow.com/questions/2975197/convert-file-uri-to-file-in-android

    fun convertUriFromStr(sUri:String):Uri {
        return Uri.parse(sUri)
    }

    fun uriToByteArray(context: Context, uri: Uri): ByteArray? {
        val contentResolver: ContentResolver = context.contentResolver
        val inputStream: InputStream? = contentResolver.openInputStream(uri)

        // Check if InputStream is null
        if (inputStream == null) return null

        // Use ByteArrayOutputStream to read all data from InputStream
        val byteArrayOutputStream = ByteArrayOutputStream()
        val buffer = ByteArray(1024*4)
        var bytesRead: Int

        try {
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            try {
                inputStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return byteArrayOutputStream.toByteArray()
    }

    @Throws(IOException::class)
    fun readBytes(context: Context, uri: Uri): ByteArray? =
        context.contentResolver.openInputStream(uri)?.buffered()?.use { it.readBytes() }

    fun formatFileSize(size: Long): String {
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 ->
                String.format(Locale.US, "%.2f KB", size / 1024.0)
            else ->
                String.format(
                    Locale.US,
                    "%.2f MB",
                    size / (1024.0 * 1024.0)
                )
        }
    }

}