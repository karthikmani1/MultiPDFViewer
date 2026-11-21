package com.skm.multipdfviewer.adapter

import androidx.recyclerview.widget.DiffUtil
import com.skm.multipdfviewer.pojo.PDFData

object PDFDiffCallback : DiffUtil.ItemCallback<PDFData>() {

    // Checks whether two items represent the same PDF
    override fun areItemsTheSame(
        oldItem: PDFData,
        newItem: PDFData
    ): Boolean {
        return oldItem.id == newItem.id
    }

    // Checks whether the contents of the PDF have changed
    override fun areContentsTheSame(
        oldItem: PDFData,
        newItem: PDFData
    ): Boolean {
        return oldItem == newItem
    }
}
