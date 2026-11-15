package com.skm.multipdfviewer.activity

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.databinding.ActivityPdfviewBinding
import com.skm.multipdfviewer.db.AppDatabase
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.AppUtils
import com.skm.multipdfviewer.utils.shortToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PDFViewActivity : BaseActivity() {

    private lateinit var mBinding: ActivityPdfviewBinding
    private var cPos = 0
    private var mPDFList: ArrayList<PDFData>? = null
    private var pdfData: PDFData? = null
    private lateinit var context: Context
    val dataBase by lazy { AppDatabase.getDatabase(this).mDataBaseDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityPdfviewBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        context = this@PDFViewActivity

        try {

            if (intent!=null) {
                //pdfData = intent.getParcelableExtra(AppUtils.DATA) as? PDFData
                //mPDFList = intent.getParcelableArrayListExtra(AppUtils.LISTDATA)
                cPos = intent.getIntExtra(AppUtils.POSITION,0)

                //Log.d("Intent",""+mPDFList?.size)
                //Log.d("Intent",""+pdfData.toString())

                MainActivity.mPDFList.let {
                    if(it.size>0) {
                        mBinding.imgLay.visibility = View.VISIBLE
                    }
                }
            }

        }catch (e:Exception){
            Log.e("Exception",e.toString())
            e.printStackTrace()
        }

        mBinding.txtNxt.setOnClickListener {
            callNext()
        }

        mBinding.txtPre.setOnClickListener {
            callPrevious()
        }
        mPDFList = MainActivity.mPDFList
        Log.d("ListSize "," " +MainActivity.mPDFList.size)

        setPdfData()
        setSwipeGesture()

        //mBinding.idPDFView.fromBytes("[B@304e159".toByteArray()).load()

        mBinding.imgLike.setOnClickListener {
            updateFav(1)
        }

        mBinding.imgDisLike.setOnClickListener {
            updateFav(2)
        }

    }

    private fun updateFav(fav: Int) {
        //try {
            lifecycleScope.launch(Dispatchers.IO) {
                dataBase.updateFav(fav,mPDFList!![cPos].id)
                MainActivity.mPDFList[cPos].like = fav
                withContext(Dispatchers.Main){
                    when(fav) {
                        1 -> {
                            like()
                        }
                        2-> {
                            dislike()
                        }
                    }
                }
            }
        /*}catch (e:Exception){
            e.printStackTrace()
        }*/
    }

    private fun dislike() {
        mBinding.imgLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
        mBinding.imgDisLike.setColorFilter(ContextCompat.getColor(context, R.color.red), android.graphics.PorterDuff.Mode.MULTIPLY)
    }

    private fun like() {
        mBinding.imgLike.setColorFilter(ContextCompat.getColor(context, R.color.dark_green), android.graphics.PorterDuff.Mode.MULTIPLY)
        mBinding.imgDisLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
    }

    private fun callPrevious() {
        try {
            if(cPos>0){
                cPos--
                setPdfData()
            }else {
                shortToast("No Previous PDF")
            }
        }catch (e:Exception){
            Log.e("Exception",e.toString())
            e.printStackTrace()
        }
    }

    private fun callNext() {
        try {
            if(cPos<mPDFList!!.size-1){
                cPos++
                setPdfData()
            }else {
                shortToast("No Next PDF")
            }
        }catch (e:Exception){
            Log.e("Exception",e.toString())
            e.printStackTrace()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setSwipeGesture() {

        /*mBinding.idPDFView.setOnTouchListener(object : SwipeGesture(context) {
            override fun onSwipeLeft() {
                super.onSwipeLeft()
                callPrevious()
            }

            override fun onSwipeRight() {
                super.onSwipeRight()
                callNext()
            }
        })*/

    }

    private fun setPdfData() {

        try{

            mPDFList?.let { list ->

                list[cPos].sUri?.let { uriStr ->
                    Log.d("PDF_URI", uriStr.toString())
                    val uri = Uri.parse(uriStr)

                    Log.d("PDF_URI", uri.toString())
                    Log.d("PDF_SCHEME", uri.scheme ?: "null")

                    mBinding.idPDFView
                        .fromUri(uri)
                        .load()

                    checkFav(list[cPos].like)
                    mBinding.txt.text = list[cPos].name
                }
            }


        }catch (e: Exception){
            e.printStackTrace()
        }

        /*try{
            mPDFList?.let {
                //try{
                it[cPos].sUri?.let { uri ->
                    Log.d("String","Done "+uri)

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        //val str = uri.split("raw:")[1]
                        //Log.d("String","Done "+str)

                        //mBinding.idPDFView.fromFile(File(str)).load()

                        val uri = Uri.parse(it[cPos].sUri)

                        mBinding.idPDFView
                            .fromUri(uri)
                            .load()

                    }else {
                        mBinding.idPDFView.fromFile(File(uri)).load()
                    }

                    checkFav(it[cPos].like)

                    //mBinding.idPDFView.fromUri(AppUtils.convertUriFromStr(uri)).load()
                } //?: mBinding.idPDFView.fromUri(AppUtils.convertUriFromStr(it[cPos].sUri!!)).load()
                *//* }catch (e:Exception){
                     Log.d("String err",e.message.toString())
                     e.printStackTrace()
                 }*//*

                mBinding.txt.text = it[cPos].name

            }
        }catch (e: Exception){
            e.printStackTrace()
        }*/

        /*pdfData?.let {
            try {
                it.pdfBArr?.let { uri ->
                    Log.d("String ","Done "+uri)
                    mBinding.idPDFView.fromBytes(uri).load()
                    //mBinding.idPDFView.fromUri(AppUtils.convertUriFromStr(uri)).load()
                }// ?: mBinding.idPDFView.fromUri(it.uri).load()
            }catch (e:Exception){
                Log.d("String err ",e.message.toString())
                e.printStackTrace()
            }
        }*/

    }

    private fun checkFav(like: Int?) {
        when(like) {
            1 -> {
                like()
            }
            2 -> {
                dislike()
            }
            else -> {
                mBinding.imgLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
                mBinding.imgDisLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
            }

        }
    }

}