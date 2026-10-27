package com.skm.multipdfviewer.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.activity.MainActivity
import com.skm.multipdfviewer.databinding.AdapterPdfBinding
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.AppUtils

class PDFAdapter(val mContext: Context,val mPDFList: ArrayList<PDFData>,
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

        /*if (mPDFList[position].amount == 0) {
            mBinding.imgBuy.setColorFilter(ContextCompat.getColor(mContext, R.color.red),
                android.graphics.PorterDuff.Mode.MULTIPLY)
        }else {
            mBinding.imgBuy.setColorFilter(ContextCompat.getColor(mContext, R.color.dark_green),
                android.graphics.PorterDuff.Mode.MULTIPLY)
        }*/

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

}