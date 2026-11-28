package com.skm.multipdfviewer.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.*
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.activity.NewMainActivity.Companion.mPDFList
import com.skm.multipdfviewer.adapter.PDFAdapter
import com.skm.multipdfviewer.databinding.FragmentHomeBinding
import com.skm.multipdfviewer.db.AppDatabase
import com.skm.multipdfviewer.pojo.PDFData
import com.skm.multipdfviewer.utils.*
import com.skm.multipdfviewer.utils.callPDFView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.skm.multipdfviewer.databinding.DialogSortOptionsBinding

class HomeFragment : Fragment(),PDFAdapter.clickInterface {

    val TAG = "HomeFragment"
    val dataBase by lazy { AppDatabase.getDatabase(requireContext()).mDataBaseDao() }

    private lateinit var mAdapter: PDFAdapter
    private lateinit var binding: FragmentHomeBinding
    var filteredList = ArrayList<PDFData>()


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

        binding.etSearchPdf.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(p0: Editable?) {

            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                filterPDFs(p0?.toString().orEmpty())
            }

        })

        binding.btnClearSearch.setOnClickListener {
            if (binding.etSearchPdf.text.toString().isNotEmpty()) {
                binding.etSearchPdf.setText("")
            }
        }

        binding.btnCloseSelection.setOnClickListener {
            mAdapter.clearSelection()
        }

        binding.btnDeleteSelected.setOnClickListener {
            val itemsToDelete = mAdapter.getSelectedItems()
            if (itemsToDelete.isNotEmpty()) {
                val count = itemsToDelete.size
                val title = if (count == 1) "Delete PDF" else "Delete PDF's"
                val message = if (count == 1) {
                    "Are you sure you want to remove \"${itemsToDelete.first().name ?: "this PDF"}\" from your list?"
                } else {
                    "Are you sure you want to remove these $count selected PDFs from your list?"
                }

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(title)
                    .setMessage(message)
                    .setNegativeButton("Cancel") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .setPositiveButton("Delete") { dialog, _ ->
                        deleteMultiplePdfs(itemsToDelete)
                        mAdapter.clearSelection()
                        dialog.dismiss()
                    }
                    .show()
            }
        }

        binding.btnSort.setOnClickListener {
            showSortBottomSheet()
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mAdapter = PDFAdapter(requireContext(), this, AppUtils.ALL)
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

            binding.emptyFavLayout.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE

            mAdapter.submitList(
                pdfList.map { it.copy() }
            )
            //binding.recyclerView.adapter = mAdapter

            //applySortAndFilter()

        }else {
            binding.emptyFavLayout.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        }

    }

    override fun clickEvent(position: Int) {
        try {
            if (filteredList.isNotEmpty()){
                mPDFList = filteredList
            }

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

    private fun filterPDFs(query: String) {
        val searchText = query.trim()
        /*val filteredList = if (searchText.isEmpty()) {
            mPDFList
        } else {
            mPDFList.filter { pdf ->
                pdf.name.toString().contains(searchText, ignoreCase = true)
            }
        }mAdapter.submitList(filteredList.map { it.copy() })*/

        if (searchText.isEmpty()) {
            observePDFs()
        } else {

            filteredList = mPDFList.filter { pdf ->
                pdf.name.toString().contains(searchText, ignoreCase = true)
            } as ArrayList<PDFData>

            mAdapter.submitList(filteredList.map { it.copy() })

            // Modifies mPDFList directly...
            /*mPDFList.retainAll { pdf ->
                pdf.name.toString().contains(searchText, ignoreCase = true)
            }
            mAdapter.submitList(mPDFList.map { it.copy() })*/
        }

    }

    override fun onSelectionChanged(selectedCount: Int) {
        if (selectedCount > 0) {
            binding.selectionActionBar.visibility = View.VISIBLE
            binding.txtSelectedCount.text = "$selectedCount Selected"
        } else {
            binding.selectionActionBar.visibility = View.GONE
        }
    }

    private fun deleteMultiplePdfs(selectedItems: List<PDFData>) {
        val idsToDelete = selectedItems.map { it.id }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 1. Delete all selected rows from Room Database in one query
                dataBase.deleteMultipleRows(idsToDelete)

                withContext(Dispatchers.Main) {
                    if (::mAdapter.isInitialized) {
                        mAdapter.clearSelection()
                    }
                }

                /*val idSet = idsToDelete.toSet()
                mPDFList.removeAll { it.id in idSet }

                // 3. Update UI on the Main thread
                withContext(Dispatchers.Main) {
                    if (::mAdapter.isInitialized) {
                        mAdapter.clearSelection()
                        mAdapter.submitList(mPDFList.toList()) // Since PDFAdapter extends ListAdapter
                    }
                }*/
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    private fun showSortBottomSheet() {
        val dialog = BottomSheetDialog(requireContext())
        val sheetBinding = DialogSortOptionsBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        val currentOrder = AppPrefs.getSortOrder(requireContext())

        // Show checkmark next to the active sort option
        sheetBinding.checkNormal.visibility = if (currentOrder == SortOrder.NORMAL_ORDER) View.VISIBLE else View.GONE
        sheetBinding.checkNewest.visibility = if (currentOrder == SortOrder.NEWEST) View.VISIBLE else View.GONE
        sheetBinding.checkNameAsc.visibility = if (currentOrder == SortOrder.NAME_ASC) View.VISIBLE else View.GONE
        sheetBinding.checkNameDesc.visibility = if (currentOrder == SortOrder.NAME_DESC) View.VISIBLE else View.GONE
        sheetBinding.checkSizeAsc.visibility = if (currentOrder == SortOrder.SIZE_ASC) View.VISIBLE else View.GONE
        sheetBinding.checkSizeDesc.visibility = if (currentOrder == SortOrder.SIZE_DESC) View.VISIBLE else View.GONE

        fun selectOrder(order: SortOrder) {
            AppPrefs.setSortOrder(requireContext(), order)
            applySortAndFilter()
            dialog.dismiss()
        }

        sheetBinding.optionNormalOrder.setOnClickListener { selectOrder(SortOrder.NORMAL_ORDER) }
        sheetBinding.optionNewest.setOnClickListener { selectOrder(SortOrder.NEWEST) }
        sheetBinding.optionNameAsc.setOnClickListener { selectOrder(SortOrder.NAME_ASC) }
        sheetBinding.optionNameDesc.setOnClickListener { selectOrder(SortOrder.NAME_DESC) }
        sheetBinding.optionSizeAsc.setOnClickListener { selectOrder(SortOrder.SIZE_ASC) }
        sheetBinding.optionSizeDesc.setOnClickListener { selectOrder(SortOrder.SIZE_DESC) }

        dialog.show()

    }

    private fun applySortAndFilter() {
        val query = binding.etSearchPdf.text?.toString()?.trim().orEmpty()
        val filteredList = if (query.isEmpty()) {
            mPDFList
        } else {
            mPDFList.filter { it.name?.contains(query, ignoreCase = true) == true }
        }

        val sortedList = when (AppPrefs.getSortOrder(requireContext())) {
            SortOrder.NORMAL_ORDER -> filteredList.sortedBy { it.id }
            SortOrder.NEWEST -> filteredList.sortedByDescending { it.id }
            SortOrder.NAME_ASC -> filteredList.sortedBy { it.name?.lowercase().orEmpty() }
            SortOrder.NAME_DESC -> filteredList.sortedByDescending { it.name?.lowercase().orEmpty() }
            SortOrder.SIZE_ASC -> filteredList.sortedBy { it.size }
            SortOrder.SIZE_DESC -> filteredList.sortedByDescending { it.size }
        }

        mPDFList = ArrayList(sortedList)

        mAdapter.submitList(mPDFList) // Or update your adapter's list & notifyDataSetChanged()
    }



}