package com.skm.multipdfviewer.utils

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.skm.multipdfviewer.activity.NewMainActivity
import com.skm.multipdfviewer.activity.PDFViewActivity
import com.skm.multipdfviewer.activity.SettingsActivity
import com.skm.multipdfviewer.pojo.PDFData


fun Activity.shortToast(msg:String) {
    Toast.makeText(this,msg, Toast.LENGTH_SHORT).show()
}
fun Fragment.shortToast(msg:String) {
    Toast.makeText(activity,msg, Toast.LENGTH_SHORT).show()
}

fun Activity.longToast(msg:String) {
    Toast.makeText(this,msg, Toast.LENGTH_LONG).show()
}
fun Fragment.longToast(msg:String) {
    Toast.makeText(activity,msg, Toast.LENGTH_LONG).show()
}

fun Fragment.showCurrencyDialog(dialogLayout: Int): Dialog {

    val mDialog = Dialog(requireActivity())
    mDialog.setContentView(dialogLayout)
    mDialog.setCanceledOnTouchOutside(true)

    val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
    val height = (resources.displayMetrics.heightPixels * 0.40).toInt()
    mDialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

    return mDialog
}

fun Activity.callPDFView(pos:Int) {
//fun Activity.callPDFView(pos:Int,data: ArrayList<PDFData>) {
    val intent = Intent(this, PDFViewActivity::class.java)
    intent.putExtra(AppUtils.POSITION,pos)
    //intent.putParcelableArrayListExtra(AppUtils.LISTDATA,data)
    startActivity(intent)
}

fun Fragment.callPDFView(pos:Int) {
    val intent = Intent(requireContext(), PDFViewActivity::class.java)
    intent.putExtra(AppUtils.POSITION,pos)
    startActivity(intent)
}

fun Activity.callPDFView() {
    val intent = Intent(this, PDFViewActivity::class.java)
    //intent.putExtra(AppUtils.DATA,data)
    startActivity(intent)
}


fun Activity.showYesNoDialog(dialogLayout: Int): Dialog {

    val mDialog = Dialog(this)
    mDialog.setContentView(dialogLayout)
    mDialog.setCanceledOnTouchOutside(false)

    val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
    mDialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)

    return mDialog
}

fun Activity.openMainActivity() {
    startActivity(Intent(this, NewMainActivity::class.java))
    finish()
}

fun Activity.openSettingsActivity() {
    startActivity(Intent(this, SettingsActivity::class.java))
}
