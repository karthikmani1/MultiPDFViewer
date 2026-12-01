package com.skm.multipdfviewer.activity

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.widget.FrameLayout
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.google.android.gms.ads.AdView
import com.google.android.material.snackbar.Snackbar
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.databinding.ActivityNewMainBinding
import com.skm.multipdfviewer.db.AppDatabase
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.AdManager
import com.skm.multipdfviewer.utils.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NewMainActivity : BaseActivity() {


    lateinit var binding: ActivityNewMainBinding

    lateinit var navController: NavController
    lateinit var navHost: NavHostFragment
    lateinit var graph: NavGraph

    val dataBase by lazy { AppDatabase.getDatabase(this).mDataBaseDao() }
    private var pdfPickerLauncher: ActivityResultLauncher<Intent>? = null

    private var bannerAdView: AdView? = null
    private var appUpdateManager: AppUpdateManager? = null

    private val updateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) {
            // User declined or canceled the update
        }
    }

    private val installStateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            showRestartSnackbar()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adContainer = findViewById<FrameLayout>(R.id.adContainerView)
        AdManager.initializeWithConsent(this) {
            adContainer.post {
                bannerAdView = AdManager.loadAdaptiveBanner(this, adContainer)
            }
        }

        checkForAppUpdate()

        binding.bottomNavigationView.inflateMenu(R.menu.multi_pdf_menu)

        navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        navController = navHost.navController
        val navInflater = navController.navInflater

        graph = navInflater.inflate(R.navigation.nav_graph)
        navController.graph = graph

        NavigationUI.setupWithNavController(binding.bottomNavigationView, navController)

        binding.fab.setOnClickListener {
            selectPDF()
        }

        binding.btnSettings.setOnClickListener {
            openSettingsActivity()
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
                            path = pdfUri.path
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
                shortToast("No PDF selected")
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


    override fun onPause() {
        bannerAdView?.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        bannerAdView?.resume()

        appUpdateManager?.appUpdateInfo?.addOnSuccessListener { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                showRestartSnackbar()
            }
        }

    }

    override fun onDestroy() {
        bannerAdView?.destroy()

        appUpdateManager?.unregisterListener(installStateListener)

        super.onDestroy()
    }

    private fun checkForAppUpdate() {
        try {
            appUpdateManager = AppUpdateManagerFactory.create(this)
            appUpdateManager?.registerListener(installStateListener)

            appUpdateManager?.appUpdateInfo?.addOnSuccessListener { info ->
                val isUpdateAvailable =
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)

                if (isUpdateAvailable && !isFinishing && !isDestroyed) {
                    try {
                        appUpdateManager?.startUpdateFlowForResult(
                            info,
                            updateLauncher,
                            AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                        )
                    }catch (e: Exception){
                        e.printStackTrace()
                    }
                }
            }?.addOnFailureListener { exp ->
                Log.d("AppUpdate", "Update check skipped: ${exp.message}")
            }
        }catch (e: Exception){
            e.printStackTrace()
        }
    }

    private fun showRestartSnackbar() {
        if (isFinishing || isDestroyed) return
        val rootView = findViewById<android.view.View>(R.id.main) ?: return

        Snackbar.make(rootView,
            "New update downloaded and ready!",
            Snackbar.LENGTH_INDEFINITE
        ).setAction("Restart") {
            appUpdateManager?.completeUpdate()
        }.show()
    }


    companion object {
        private const val TAG = "PDFPROCESS"
        var mPDFList = ArrayList<PDFData>()
    }

}