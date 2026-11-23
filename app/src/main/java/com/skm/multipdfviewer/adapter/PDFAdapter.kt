package com.skm.multipdfviewer.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.skm.multipdfviewer.databinding.AdapterPdfBinding
import com.skm.multipdfviewer.databinding.AdapterPdfGridBinding
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.AppUtils

/*
class PDFAdapter(val mContext: Context,val mPDFList: List<PDFData>,
                 val cInterface:clickInterface,val type:String)
    : RecyclerView.Adapter<PDFAdapter.PDFViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PDFViewHolder {
        val mBinding = AdapterPdfBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PDFViewHolder(mBinding)
    }

    override fun getItemCount(): Int {
        return mPDFList.size
    }

    override fun onBindViewHolder(holder: PDFViewHolder, position: Int) {

        with(holder) {
            with(mPDFList[position]) {
                mBinding.txtName.text = this.name
                mBinding.cardView.setOnClickListener {
                    cInterface.clickEvent(position)
                }
                mBinding.txtNum.text = (position+1).toString()

                mBinding.imgSelected.setOnClickListener {

                    if (mPDFList[position].amount == 0) {
                        mPDFList[position].amount = 1
                        MainActivity.mPDFList[position].amount = 1
                        setCallAndAmount(mBinding,position)
                    }else {
                        mPDFList[position].amount = 0
                        MainActivity.mPDFList[position].amount = 0
                        setCallAndAmount(mBinding,position)
                    }

                }

                mBinding.imgCall.setOnClickListener {
                    if (mPDFList[position].contact == 0) {
                        cInterface.setCallDone(position,mPDFList[position].id,1)
                        mPDFList[position].contact = 1
                        MainActivity.mPDFList[position].contact = 1
                        setCallAndAmount(mBinding,position)
                    }else {
                        cInterface.setCallDone(position,mPDFList[position].id,0)
                        mPDFList[position].contact = 0
                        MainActivity.mPDFList[position].contact = 0
                        setCallAndAmount(mBinding,position)
                    }
                }

                Log.d("type",type)
                when(type) {
                    AppUtils.FAV -> {
                        mBinding.imgLay.visibility = View.VISIBLE
                        setCallAndAmount(mBinding,position)
                    }
                    else -> {
                        mBinding.imgLay.visibility = View.GONE
                    }
                }

                mBinding.imgDelete.setOnClickListener {
                    cInterface.deleteItem(position,mPDFList[position].id)
                }

            }
        }

    }

    private fun setCallAndAmount(mBinding: AdapterPdfBinding,position:Int) {

        if (mPDFList[position].contact == 0) {
            mBinding.imgCall.setColorFilter(ContextCompat.getColor(mContext, R.color.red),
                android.graphics.PorterDuff.Mode.MULTIPLY)
        }else {
            mBinding.imgCall.setColorFilter(ContextCompat.getColor(mContext, R.color.dark_green),
                android.graphics.PorterDuff.Mode.MULTIPLY)
        }

    }

    class PDFViewHolder(var mBinding: AdapterPdfBinding) : ViewHolder(mBinding.root)
    interface clickInterface {
        fun clickEvent(position: Int)
        fun deleteItem(position: Int,id:Long)
        fun setCallDone(position: Int,id:Long,value:Int)
    }

}*/

/*
class PDFAdapter(
    private val mContext: Context,
    private val cInterface: clickInterface, private val type: String
) : ListAdapter<PDFData, PDFAdapter.PDFViewHolder>(PDFDiffCallback) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PDFViewHolder {

        val mBinding = AdapterPdfBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return PDFViewHolder(mBinding)
    }

    override fun onBindViewHolder(
        holder: PDFViewHolder,
        position: Int
    ) {
        val item = getItem(position)
        val binding = holder.mBinding

        binding.txtName.text = item.name
        //binding.txtNum.text = (position + 1).toString()
        binding.txtSize.text = AppUtils.formatFileSize(item.size)

        binding.cardView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                cInterface.clickEvent(pos)
            }
        }

        Log.d("PDFAdapter", "type: $type")

        binding.imgDelete.setOnClickListener {
            val pos = holder.bindingAdapterPosition

            if (pos != RecyclerView.NO_POSITION) {
                cInterface.deleteItem(pos, getItem(pos).id)
            }
        }
    }

    private fun updateItem(
        position: Int,
        update: (PDFData) -> PDFData
    ) {
        val updatedList = currentList.toMutableList()

        updatedList[position] = update(updatedList[position])

        submitList(updatedList)
    }

    class PDFViewHolder(val mBinding: AdapterPdfBinding) :
        RecyclerView.ViewHolder(mBinding.root)

    interface clickInterface {
        fun clickEvent(position: Int)

        fun deleteItem(position: Int, id: Long)

    }
}*/


class PDFAdapter(
    private val mContext: Context,
    private val cInterface: clickInterface,
    private val type: String
) : ListAdapter<PDFData, RecyclerView.ViewHolder>(PDFDiffCallback) {

    companion object {
        private const val VIEW_TYPE_LIST = 0
        private const val VIEW_TYPE_GRID = 1
    }

    // Track selected PDF IDs
    private val selectedIds = mutableSetOf<Long>()
    val isSelectionMode: Boolean
        get() = selectedIds.isNotEmpty()

    var isGridView: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                notifyDataSetChanged()
            }
        }

    override fun getItemViewType(position: Int): Int {
        return if (isGridView) VIEW_TYPE_GRID else VIEW_TYPE_LIST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_LIST) {
            val listBinding = AdapterPdfBinding.inflate(inflater, parent, false)
            ListViewHolder(listBinding)
        } else {
            val gridBinding = AdapterPdfGridBinding.inflate(inflater, parent, false)
            GridViewHolder(gridBinding)
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val item = getItem(position)

        when (holder) {
            is GridViewHolder -> bindViews(
                holder = holder,
                item = item,
                txtName = holder.mBinding.txtName,
                txtSize = holder.mBinding.txtSize,
                cardView = holder.mBinding.cardView,
                imgSelectedTick = holder.mBinding.imgSelectedTick
            )
            is ListViewHolder -> bindViews(
                holder = holder,
                item = item,
                txtName = holder.mBinding.txtName,
                txtSize = holder.mBinding.txtSize,
                cardView = holder.mBinding.cardView,
                imgSelectedTick = holder.mBinding.imgSelectedTick
            )
        }
    }

    private fun bindViews(
        holder: RecyclerView.ViewHolder,
        item: PDFData,
        txtName: TextView,
        txtSize: TextView,
        cardView: View,
        imgSelectedTick: View
    ) {
        txtName.text = item.name
        txtSize.text = AppUtils.formatFileSize(item.size)

        val isSelected = selectedIds.contains(item.id)
        imgSelectedTick.visibility = if (isSelected) View.VISIBLE else View.GONE

        if (type == AppUtils.ALL) {
            // Long press starts selection mode
            cardView.setOnLongClickListener {
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    toggleSelection(getItem(pos).id)
                }
                true
            }
        }

        cardView.setOnClickListener {

            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                if (selectedIds.isNotEmpty() && type == AppUtils.ALL) {
                    toggleSelection(getItem(pos).id)
                } else {
                    cInterface.clickEvent(pos)
                }
            }

        }

        Log.d("PDFAdapter", "type: $type")

    }

    private fun toggleSelection(id: Long) {
        if (selectedIds.contains(id)) {
            selectedIds.remove(id)
        } else {
            selectedIds.add(id)
        }
        notifyDataSetChanged()
        cInterface.onSelectionChanged(selectedIds.size)
    }

    fun getSelectedItems(): List<PDFData> {
        return currentList.filter { selectedIds.contains(it.id) }
    }

    fun clearSelection() {
        selectedIds.clear()
        notifyDataSetChanged()
        cInterface.onSelectionChanged(0)
    }

    class ListViewHolder(val mBinding: AdapterPdfBinding) :
        RecyclerView.ViewHolder(mBinding.root)

    class GridViewHolder(val mBinding: AdapterPdfGridBinding) :
        RecyclerView.ViewHolder(mBinding.root)

    interface clickInterface {
        fun clickEvent(position: Int)
        fun deleteItem(position: Int, id: Long)
        fun onSelectionChanged(selectedCount: Int)
    }
}
