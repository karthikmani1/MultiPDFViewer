package com.skm.multipdfviewer.activity

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.databinding.ActivityPdfviewBinding
import com.skm.multipdfviewer.db.AppDatabase
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.AdManager
import com.skm.multipdfviewer.utils.AppUtils
import com.skm.multipdfviewer.utils.HeartBurstView
import com.skm.multipdfviewer.utils.longToast
import com.skm.multipdfviewer.utils.shortToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PDFViewActivity : BaseActivity() {

    private lateinit var mBinding: ActivityPdfviewBinding
    private var cPos = 0
    private var mPDFList: ArrayList<PDFData>? = null
    private lateinit var context: Context
    val dataBase by lazy { AppDatabase.getDatabase(this).mDataBaseDao() }

    val TAG = "ViewPDF_Log::"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityPdfviewBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        AdManager.preloadInterstitial(this)

        context = this@PDFViewActivity
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        try {

            if (intent!=null) {
                cPos = intent.getIntExtra(AppUtils.POSITION,0)

                NewMainActivity.mPDFList.let {
                    if(it.size>0) {
                        mBinding.imgLay.visibility = View.VISIBLE
                        mBinding.txtTotal.text = it.size.toString()
                        updatePosition()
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
        mPDFList = NewMainActivity.mPDFList
        Log.d("ListSize "," " +NewMainActivity.mPDFList.size)

        setPdfData()

        mBinding.imgLike.setOnClickListener {
            updateFav(1)
        }

        /*mBinding.imgDisLike.setOnClickListener {
            updateFav(2)
        }*/

        mBinding.imgBack.setOnClickListener {
            exitWithAd()
        }

        onBackPressedDispatcher.addCallback(this) {
            exitWithAd()
        }

        mBinding.imgLike.setOnClickListener {
            mBinding.imgLike.isSelected = !mBinding.imgLike.isSelected

            if (mBinding.imgLike.isSelected) {
                playHeartBurst(mBinding.imgLike)
                updateFav(1)
            }else {
                // Unfavourite: Small bounce
                mBinding.imgLike.animate().cancel()

                mBinding.imgLike.animate()
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(100)
                    .withEndAction {

                        mBinding.imgLike.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(150)
                            .start()
                    }
                    .start()

                updateFav(2)
            }
        }

        mBinding.imgShare.setOnClickListener {
            sharePdf(mPDFList?.get(cPos))
        }

    }

    private fun updateFav(fav: Int) {
        //try {
            lifecycleScope.launch(Dispatchers.IO) {
                dataBase.updateFav(fav,mPDFList!![cPos].id)
                NewMainActivity.mPDFList[cPos].like = fav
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
        mBinding.imgLike.isSelected = false
        //mBinding.imgLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
        //mBinding.imgDisLike.setColorFilter(ContextCompat.getColor(context, R.color.red), android.graphics.PorterDuff.Mode.MULTIPLY)
    }

    private fun like() {
        mBinding.imgLike.isSelected = true
        //mBinding.imgLike.setColorFilter(ContextCompat.getColor(context, R.color.dark_green), android.graphics.PorterDuff.Mode.MULTIPLY)
        //mBinding.imgDisLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
    }

    private fun callPrevious() {
        try {
            if(cPos>0){
                cPos--
                updatePosition()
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
                updatePosition()
                setPdfData()
            }else {
                shortToast("No Next PDF")
            }
        }catch (e:Exception){
            Log.e("Exception",e.toString())
            e.printStackTrace()
        }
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
                        .defaultPage(list[cPos].lastPage)
                        .onLoad { totalPages ->
                            val currentDisplay = (mBinding.idPDFView.currentPage + 1).coerceIn(1, totalPages)
                            mBinding.tvPdfPage.text = "Page $currentDisplay / $totalPages"
                        }
                        .onPageChange { page, pageCount ->

                            mBinding.tvPdfPage.text = "Page ${page + 1} / $pageCount"

                            list[cPos].lastPage = page
                            mPDFList?.getOrNull(cPos)?.lastPage = page
                            NewMainActivity.mPDFList.getOrNull(cPos)?.lastPage = page

                            lifecycleScope.launch(Dispatchers.IO) {
                                dataBase.updateLastPage(page, list[cPos].id)
                            }
                        }
                        .load()

                    checkFav(list[cPos].like)
                    mBinding.txt.text = list[cPos].name
                }
            }


        }catch (e: Exception){
            e.printStackTrace()
        }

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
                mBinding.imgLike.isSelected = false
                //mBinding.imgLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
                //mBinding.imgDisLike.setColorFilter(ContextCompat.getColor(context, R.color.white), android.graphics.PorterDuff.Mode.MULTIPLY)
            }

        }
    }

    fun updatePosition(){
        val pos = cPos
        mBinding.txtPos.text = (pos+1).toString()
    }

    private fun sharePdf(data: PDFData?) {

        data?.let { pdfData ->

            val storedUri = pdfData.sUri ?: return

            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    // 1. Create a temporary file in cacheDir
                    val shareFolder = File(cacheDir, "shared_pdfs").apply { mkdirs() }
                    val safeFileName = (pdfData.name ?: "document.pdf").let {
                        if (it.endsWith(".pdf", ignoreCase = true)) it else "$it.pdf"
                    }
                    val tempFile = File(shareFolder, safeFileName)

                    // 2. Copy bytes from content:// URI or raw file path
                    if (storedUri.startsWith("content://")) {
                        val sourceUri = Uri.parse(storedUri)
                        contentResolver.openInputStream(sourceUri)?.use { input ->
                            tempFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        } ?: throw IllegalStateException("Cannot open PDF stream")
                    } else {
                        File(storedUri).inputStream().use { input ->
                            tempFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    }

                    // 3. Generate shareable FileProvider URI
                    // Note: Ensure "${packageName}.fileprovider" matches android:authorities in AndroidManifest.xml
                    val shareUri = FileProvider.getUriForFile(
                        this@PDFViewActivity,
                        "${packageName}.fileprovider",
                        tempFile
                    )

                    // 4. Launch Share Sheet on Main thread
                    withContext(Dispatchers.Main) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, shareUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivity(Intent.createChooser(shareIntent, "Share PDF"))
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "Error sharing PDF: ${e.message}")
                    withContext(Dispatchers.Main) {
                        longToast("Unable to share PDF. File may have been moved or deleted.")
                    }
                }
            }

        }

    }

    fun exitWithAd(){
        AdManager.showInterstitialOnExit(this) {
            finish()
        }
    }


    private fun playHeartBurst(imgLike: ImageView) {

        val parent = imgLike.parent as? ViewGroup ?: return

        // Create particle overlay
        val burstView = HeartBurstView(this)

        // Position overlay over the parent layout
        burstView.layout(
            0,
            0,
            parent.width,
            parent.height
        )

        parent.overlay.add(burstView)

        // Get heart position relative to parent
        val heartLocation = IntArray(2)
        val parentLocation = IntArray(2)

        imgLike.getLocationOnScreen(heartLocation)
        parent.getLocationOnScreen(parentLocation)

        val centerX =
            (heartLocation[0] - parentLocation[0]) +
                    imgLike.width / 2f

        val centerY =
            (heartLocation[1] - parentLocation[1]) +
                    imgLike.height / 2f

        // Start particle animation
        burstView.startBurst(centerX, centerY)

        // Heart bounce animation
        imgLike.animate().cancel()

        imgLike.scaleX = 1f
        imgLike.scaleY = 1f

        val scaleX = ObjectAnimator.ofFloat(
            imgLike,
            View.SCALE_X,
            1f, 1.25f, 0.95f, 1.08f, 1f
        )

        val scaleY = ObjectAnimator.ofFloat(
            imgLike,
            View.SCALE_Y,
            1f, 1.25f, 0.95f, 1.08f, 1f
        )

        AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            duration = 1000
            interpolator = OvershootInterpolator(1.2f)
            start()
        }

        // Remove particles after animation
        burstView.postDelayed({
            burstView.cancelAnimation()
            parent.overlay.remove(burstView)
        }, 1200L)
    }


}