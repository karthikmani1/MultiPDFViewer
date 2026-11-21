/*
package com.skm.multipdfviewer.activity

import android.app.Dialog
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.adapter.PDFAdapter
import com.skm.multipdfviewer.databinding.ActivityMainBinding
import com.skm.multipdfviewer.db.AppDatabase
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.AppUtils
import com.skm.multipdfviewer.utils.callPDFView
import com.skm.multipdfviewer.utils.showYesNoDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream


class MainActivity : BaseActivity(),PDFAdapter.clickInterface {
    val dataBase by lazy { AppDatabase.getDatabase(this).mDataBaseDao() }
    private var pdfPickerLauncher: ActivityResultLauncher<Intent>? = null

    private lateinit var binding: ActivityMainBinding

    private lateinit var mAdapter: PDFAdapter
    private lateinit var mContext:Context
    lateinit var iActDialog: Dialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)
        mContext = this@MainActivity

        pdfPickerLauncher = registerForActivityResult<Intent, ActivityResult>(
            ActivityResultContracts.StartActivityForResult()
        ) { result: ActivityResult ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                if (data != null) {
                    val pdfList = ArrayList<PDFData>()
                    val pdfUri = data.data

                    if (pdfUri!=null) {
                        val pdfName = pdfUri.let { getFileName(it) }
                        //Log.d(TAG, "onCreate: $pdfName")
                        Log.d(TAG, pdfUri.toString())

                        //val b1 = AppUtils.uriToByteArray(mContext,pdfUri)

                        val pdfByteArr: ByteArray? = AppUtils.readBytes(mContext,pdfUri)
                        //val path = getPath(mContext,pdfUri) //pdfUri.path
                       // val path1 = getRealPathFromURI(pdfUri) //pdfUri.path
                        var path: String? = ""
                        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
                            path = pdfUri.path;
                        }else {
                            // ✅ Persist permission (MANDATORY for Android 11+)
                            contentResolver.takePersistableUriPermission(
                                pdfUri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                            path = pdfUri.toString()
                        }

                        */
/*b1?.let {
                            for (i in it.indices) {
                                Log.d("NEW BYTE ARR","" +it[i].toString())
                            }
                        }*//*


                        val pdfData = PDFData(path, pdfName)
                        //val pdfData = PDFData(pdfUri.toString(), pdfName,pdfByteArr)
                        pdfList.add(pdfData)

                        setDataInTable(pdfList)
                    }else {
                        //https://stackoverflow.com/questions/19585815/select-multiple-images-from-android-gallery
                        val multiplePDF = result.data?.clipData

                        getDataFromStorage(multiplePDF)

                        */
/*lifecycleScope.launch(Dispatchers.IO) {
                            if (multiplePDF != null) {
                                for (i in 0 until multiplePDF.itemCount) {

                                    try{
                                        val item: ClipData.Item = multiplePDF.getItemAt(i)
                                        val uri = item.uri
                                        //Log.d(TAG, "onCreate: $uri")
                                        val name = getFileName(uri)
                                        val pdfByteArr: ByteArray? = AppUtils.readBytes(mContext,uri)
                                        //val pdfData = PDFData(uri,uri.toString(), name)
                                        val pdfData = PDFData(uri.toString(), name)
                                        pdfList.add(pdfData)
                                    }catch (e:Exception){
                                        e.printStackTrace()
                                    }

                                }
                                setDataInTable(pdfList)
                            }
                        }*//*

                    }

                }
            } else {
                Toast.makeText(this@MainActivity,
                    "No PDF selected", Toast.LENGTH_SHORT).show()
            }
        }


        // Set click listener on button
        binding.btSelect.setOnClickListener(
            View.OnClickListener {


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // Android 13+ (API 33+) → NO permission needed for PDF
                    //openPdfPicker()
                    selectPDF()
                } else {

                    // check condition
                    if ((ActivityCompat.checkSelfPermission(
                            this@MainActivity,
                            android.Manifest.permission.READ_EXTERNAL_STORAGE)
                                != PackageManager
                            .PERMISSION_GRANTED)) {
                        // When permission is not granted
                        // Result permission
                        ActivityCompat.requestPermissions(
                            this@MainActivity,
                            arrayOf<String>(
                                android.Manifest.permission.READ_EXTERNAL_STORAGE,
                                android.Manifest.permission.WRITE_EXTERNAL_STORAGE),
                            1)
                    } else {
                        // When permission is granted
                        // Create method
                        selectPDF()
                    }

                }


            })

        binding.btnViewAll.setOnClickListener {
            if (mPDFList.size>0) {
                callPDFView()
            }
        }

        binding.btnClear.setOnClickListener {
            if (mPDFList.isNotEmpty()) {
                removeAllData()
            }
        }

        binding.imgLike.setOnClickListener {
            getAllPDF(AppUtils.FAV)
            setVisibility(View.VISIBLE)
        }
        binding.imgClr.setOnClickListener {
            //if (mPDFList.isNotEmpty()) {
                getAllPDF(AppUtils.ALL)
                setVisibility(View.GONE)
            //}
        }

        getAllPDF(AppUtils.ALL)

    }

    private fun setVisibility(view: Int) {
        binding.imgClr.visibility = view
    }

    */
/*private fun getDataFromStorage(multiplePDF: ClipData?) {
        val pdfList = ArrayList<PDFData>()
        lifecycleScope.launch(Dispatchers.IO) {

            withContext(Dispatchers.Main) {
                showProgressDialog()
            }

            if (multiplePDF != null) {
                //for (i in 0 until multiplePDF.itemCount step 50)
                for (i in 0 until multiplePDF.itemCount) {

                    //try{
                        val item: ClipData.Item = multiplePDF.getItemAt(i)
                        val uri = item.uri
                        //Log.d(TAG, "onCreate: $uri")
                        val name = getFileName(uri)
                        //val pdfByteArr: ByteArray? = AppUtils.readBytes(mContext,uri)
                        //val pdfData = PDFData(uri,uri.toString(), name)
                        //val pdfData = PDFData(uri.toString(), name)
                        //val pdfData = PDFData(uri.toString(), name,pdfByteArr)


                        val path = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            uri.path
                        } else {
                            //getRealPathFromURI(this@MainActivity, uri)
                            copyUriToInternalStorage(this@MainActivity, uri, name ?: "temp_pdf_$i.pdf")
                        }

                    Log.d("PDF Path::: ",path.toString())

                        val pdfData = PDFData(path, name)
                        pdfList.add(pdfData)
                    *//*
*/
/*}catch (e:Exception){
                        e.printStackTrace()
                    }*//*
*/
/*

                }

                setDataInTable(pdfList)
            }
        }

    }*//*


    private fun getDataFromStorage(multiplePDF: ClipData?) {

        val pdfList = ArrayList<PDFData>()

        lifecycleScope.launch(Dispatchers.IO) {

            withContext(Dispatchers.Main) {
                showProgressDialog()
            }

            multiplePDF?.let { clipData ->

                try {
                    for (i in 0 until clipData.itemCount) {

                        val uri = clipData.getItemAt(i).uri
                        //Log.d("Selected PDF::: ","" + uri)
                        //Log.d("Selected PDF::: ",uri.toString())

                        // Persist permission (MANDATORY for Android 11+)
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )

                        val name = getFileName(uri)

                        // Store URI string — NOT path
                        val pdfData = PDFData(
                            uri.toString(),
                            name = name
                        )

                        pdfList.add(pdfData)
                    }
                }catch (e: Exception){
                    Log.d(TAG, "getDataFromStorage: "+e.message)
                }

                withContext(Dispatchers.Main) {
                    setDataInTable(pdfList)
                }
            }
        }
    }


    fun copyUriToInternalStorage(context: Context, uri: Uri, fileName: String): String? {
        try {
            // 1. Open the InputStream from the content URI
            context.contentResolver.openInputStream(uri)?.use { inputStream ->

                // 2. Create a temporary file in your app's cache directory
                val tempFile = File(context.cacheDir, fileName)

                // 3. Open an OutputStream to the temporary file
                FileOutputStream(tempFile).use { outputStream ->

                    // 4. Copy the data from InputStream to OutputStream
                    inputStream.copyTo(outputStream)
                }
                // 5. Return the absolute path of the new temporary file
                return tempFile.absolutePath
            }
        } catch (e: Exception) {
            // Handle file I/O or security exceptions
            e.printStackTrace()
        }
        return null
    }

    fun getRealPathFromURI(context: Context, contentUri: Uri): String? {
        // MediaStore (and general)
        if ("content".equals(contentUri.scheme, ignoreCase = true)) {
            val projection = arrayOf(MediaStore.Images.Media.DATA) // Using DATA column
            var cursor: Cursor? = null
            try {
                cursor = context.contentResolver.query(contentUri, projection, null, null, null)
                if (cursor != null && cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                    return cursor.getString(columnIndex)
                }
            } catch (e: Exception) {
                // Log the exception
                e.printStackTrace()
            } finally {
                cursor?.close()
            }
        }
        // File
        else if ("file".equals(contentUri.scheme, ignoreCase = true)) {
            return contentUri.path
        }
        return null
    }

    private fun removeAllData() {
        try {
            iActDialog = showYesNoDialog(R.layout.dialog_app_update)

            val btnYes: TextView = iActDialog.findViewById(R.id.btn_yes)
            val btnCancel: TextView = iActDialog.findViewById(R.id.btn_cancel)

            btnCancel.setOnClickListener {
                iActDialog.dismiss()
            }

            btnYes.setOnClickListener {
                iActDialog.dismiss()
                removeAllPDF()
            }

            iActDialog.show()
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    private fun getAllPDF(type:String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    showProgressDialog()
                }

                when(type) {
                    AppUtils.FAV -> {
                        dataBase.getFav(1).collect {
                            showResult(it,type)
                        }
                    }
                    else -> {
                        val list = dataBase.getAllFiles()
                        showResult(list,type)
                        */
/*dataBase.getAllFiles().collect {
                            showResult(it,type)
                        }*//*

                    }
                }

            }catch (e:Exception){
                e.printStackTrace()
            }
        }
    }

    suspend fun showResult(it: List<PDFData>,type:String) {
        mPDFList = ArrayList()

        if (it!=null && it.size>0) {
            mPDFList = it.toCollection(ArrayList())
        }

        withContext(Dispatchers.Main) {
            //update UI here.
            Log.d(TAG, "getAllPDF: "+mPDFList.toString())
            dismissProgressDialog()
            callAdapter(type)
        }
    }

    private fun removeAllPDF() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                //dataBase.deleteTable() //delete all records
                dataBase.deleteExceptLiked() //delete except liked data...

                withContext(Dispatchers.Main) {
                    //update UI here.
                    mPDFList.clear()
                    Log.d(TAG, "getAllPDF: "+mPDFList.size)
                    if (::mAdapter.isInitialized) {
                        mAdapter.notifyDataSetChanged()
                    }
                }
            }catch (e:Exception){
                e.printStackTrace()
            }
        }
    }

    private fun setDataInTable(pdfList: ArrayList<PDFData>) {
        lifecycleScope.launch(Dispatchers.IO) {
            if (pdfList.size>0){
                try {
                    val res = dataBase.insertFiles(pdfList)
                    //Log.d(TAG," " +res.toString())
                    if (res!=null && res.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            dismissProgressDialog()
                        }
                        getAllPDF(AppUtils.ALL)
                    }
                }catch (e:Exception){
                    withContext(Dispatchers.Main) {
                        dismissProgressDialog()
                    }
                    e.printStackTrace()
                }
            }
        }
    }

    private fun callAdapter(type:String) {
        Log.d(TAG," " +mPDFList.size)
        mAdapter = PDFAdapter(mContext,mPDFList,this,type)
        binding.recyclerView.adapter = mAdapter
    }

    private fun selectPDF() {
        // Initialize intent

        //if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/pdf"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
            }

            pdfPickerLauncher?.launch(intent)

        */
/*}else {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            intent.setType("application/pdf")
            pdfPickerLauncher?.launch(intent)
        }*//*


    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )


        // check condition
        if (requestCode == 1 && grantResults.size > 0
        ) {
            // When permission is granted
            // Call method
            selectPDF()
        } else {
            // When permission is denied
            // Display toast
            Toast
                .makeText(
                    applicationContext,
                    "Permission Denied",
                    Toast.LENGTH_SHORT
                )
                .show()
        }
    }

    private fun getFileName(uri: Uri): String? {
        var result: String? = ""
        try {
            if (uri.scheme == "content") {
                contentResolver.query(uri, null, null, null, null).use { cursor ->
                    if (cursor != null && cursor.moveToFirst()) {
                        val columnIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (columnIndex != -1) {
                            result = cursor.getString(columnIndex)
                        }
                    }
                }
            }
            if (result == null) {
                result = uri.lastPathSegment
            }
        }catch (e:Exception){
            e.printStackTrace()
        }
        return result
    }

    override fun clickEvent(position: Int) {
        try {
            callPDFView(position)
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override fun deleteItem(position: Int, id: Long) {

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                dataBase.deleteRow(id)
                mPDFList.removeAt(position)
                withContext(Dispatchers.Main) {
                    if (::mAdapter.isInitialized) {
                        mAdapter.notifyDataSetChanged()
                    }
                }
            }catch (e:Exception){
                e.printStackTrace()
            }
        }

    }

    override fun setCallDone(position: Int, id: Long, value: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            dataBase.updateCallStatus(value,id)
            //mPDFList[position].contact = value
        }
    }

    fun getPath(context: Context, uri: Uri?): String {
        var result: String? = null
        val proj = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = context.contentResolver.query(uri!!, proj, null, null, null)
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                val column_index = cursor.getColumnIndexOrThrow(proj[0])
                result = cursor.getString(column_index)
            }
            cursor.close()
        }
        if (result == null) {
            result = "Not found"
        }
        return result
    }

    private fun getRealPathFromURI(uri: Uri): String {
        var thePath = "Not found"
        val filePathColumn = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
        val cursor = contentResolver.query(uri, filePathColumn, null, null, null)
        if (cursor!!.moveToFirst()) {
            val columnIndex = cursor!!.getColumnIndex(filePathColumn[0])
            thePath = cursor!!.getString(columnIndex)
        }
        cursor!!.close()
        return thePath
    }

    companion object {
        private const val TAG = "PDFPROCESS"
        var mPDFList = ArrayList<PDFData>()
    }

}*/
