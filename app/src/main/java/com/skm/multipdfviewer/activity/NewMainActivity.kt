package com.skm.multipdfviewer.activity

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.adapter.PDFAdapter
import com.skm.multipdfviewer.db.AppDatabase
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.shortToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NewMainActivity : BaseActivity() {

    lateinit var bottomNavigationView: BottomNavigationView
    lateinit var navController: NavController

    //https://www.youtube.com/watch?v=hV8d3zfa5V0
    lateinit var navHost: NavHostFragment
    lateinit var graph: NavGraph

    var fab: FloatingActionButton? = null


    val dataBase by lazy { AppDatabase.getDatabase(this).mDataBaseDao() }
    private var pdfPickerLauncher: ActivityResultLauncher<Intent>? = null

    private lateinit var mAdapter: PDFAdapter
    private lateinit var mContext:Context

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_main)

        mContext = this@NewMainActivity

        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        bottomNavigationView.inflateMenu(R.menu.multi_pdf_menu)

        navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHost.navController
        val navInflater = navController.navInflater

        graph = navInflater.inflate(R.navigation.nav_graph)
        fab = findViewById(R.id.fab)

        navController.graph = graph

        NavigationUI.setupWithNavController(bottomNavigationView, navController)

        fab!!.setOnClickListener {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                selectPDF()
            } else {

                if ((ActivityCompat.checkSelfPermission(
                        this@NewMainActivity,
                        android.Manifest.permission.READ_EXTERNAL_STORAGE)
                            != PackageManager
                        .PERMISSION_GRANTED)) {
                    ActivityCompat.requestPermissions(
                        this@NewMainActivity,
                        arrayOf<String>(
                            android.Manifest.permission.READ_EXTERNAL_STORAGE,
                            android.Manifest.permission.WRITE_EXTERNAL_STORAGE),
                        1)
                } else {
                    selectPDF()
                }

            }
        }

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
                        Log.d(TAG, pdfUri.toString())

                        val fileSize = getFileSize(pdfUri)
                        Log.d(TAG, "PDF Size: $fileSize bytes")

                        var path: String? = ""
                        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
                            path = pdfUri.path;
                        }else {
                            contentResolver.takePersistableUriPermission(pdfUri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            path = pdfUri.toString()
                        }

                        val pdfData = PDFData(path, pdfName,size = fileSize)
                        pdfList.add(pdfData)

                        setDataInTable(pdfList)
                    }else {
                        val multiplePDF = result.data?.clipData

                        getDataFromStorage(multiplePDF)

                    }

                }
            } else {
                Toast.makeText(this@NewMainActivity,
                    "No PDF selected", Toast.LENGTH_SHORT).show()
            }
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
                    Log.d(TAG, "getAllPDF: "+ mPDFList.size)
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

        if (pdfList.isEmpty()) return

        lifecycleScope.launch {

            try {

                withContext(Dispatchers.IO) {
                    dataBase.insertFiles(pdfList)
                }

                dismissProgressDialog()

            } catch (e: Exception) {

                dismissProgressDialog()
                Log.e(TAG, "Insert error", e)
            }
        }
    }

    private fun selectPDF() {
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

    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 1 && grantResults.size > 0) {
            selectPDF()
        } else {
           shortToast("Permission Denied")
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
                        contentResolver.takePersistableUriPermission(uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )

                        val name = getFileName(uri)
                        val fileSize = getFileSize(uri)
                        Log.d(TAG, "PDF Sizes: $fileSize bytes")

                        val pdfData = PDFData(uri.toString(), name = name,
                            size = fileSize)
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

    private fun getFileSize(uri: Uri): Long {
        var fileSize = 0L

        contentResolver.query(
            uri,
            arrayOf(OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->

            if (cursor.moveToFirst()) {
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)

                if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                    fileSize = cursor.getLong(sizeIndex)
                }
            }
        }

        return fileSize
    }

    companion object {
        private const val TAG = "PDFPROCESS"
        var mPDFList = ArrayList<PDFData>()
    }

}