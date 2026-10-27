package com.skm.multipdfviewer.activity

import android.app.ProgressDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.skm.multipdfviewer.R

open class BaseActivity : AppCompatActivity() {

    var mProgressDialog: ProgressDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base)
    }

    fun showProgressDialog() {
        mProgressDialog = ProgressDialog(this)
        mProgressDialog!!.setCancelable(false)
        mProgressDialog!!.setMessage("Loading...")
        mProgressDialog!!.setCanceledOnTouchOutside(false)
        mProgressDialog!!.show()

    }

    fun dismissProgressDialog() {
        mProgressDialog?.dismiss()
    }

}