package com.skm.multipdfviewer.fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.*
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.activity.NewMainActivity.Companion.mPDFList
import com.skm.multipdfviewer.adapter.PDFAdapter
import com.skm.multipdfviewer.databinding.FragmentHomeBinding
import com.skm.multipdfviewer.db.AppDatabase
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.AppUtils
import com.skm.multipdfviewer.utils.callPDFView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class HomeFragment : Fragment(),PDFAdapter.clickInterface {

    val TAG = "HomeFragment"
    val dataBase by lazy { AppDatabase.getDatabase(requireContext()).mDataBaseDao() }

    private lateinit var mAdapter: PDFAdapter
    private lateinit var binding: FragmentHomeBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(layoutInflater,container,false)
        // Inflate the layout for this fragment

        binding.viewToggle.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.btnGrid -> {
                    // Switch to Grid view
                    mAdapter.isGridView = true
                    binding.recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
                }
                R.id.btnList -> {
                    // Switch to List view
                    Log.d(TAG, "onCreateView: Btnlist")
                    mAdapter.isGridView = false
                    binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
                }
            }
        }


        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: ")

        mAdapter = PDFAdapter(requireContext(), this,
            AppUtils.ALL)
        binding.recyclerView.adapter = mAdapter

        observePDFs()
    }

    private fun observePDFs() {
        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataBase.getAllFile().collect { pdfList ->
                    // Update RecyclerView data
                    callAdapter(pdfList)
                }
            }

        }
    }

    private fun callAdapter(pdfList: List<PDFData>) {
        Log.d(TAG," " +pdfList.size)

        if (pdfList!=null && pdfList.isNotEmpty()) {
            mPDFList.clear()
            mPDFList.addAll(pdfList)
            //mPDFList = ArrayList()
            //mPDFList = pdfList.toCollection(ArrayList())

            mAdapter.submitList(
                pdfList.map { it.copy() }
            )
            //binding.recyclerView.adapter = mAdapter
        }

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

}