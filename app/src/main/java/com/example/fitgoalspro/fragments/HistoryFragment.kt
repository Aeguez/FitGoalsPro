package com.example.fitgoalspro.fragments

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.fitgoalspro.R
import com.example.fitgoalspro.data.AppDatabase
import com.example.fitgoalspro.data.ProgressEntry
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HistoryFragment : Fragment(R.layout.fragment_history) {

    private lateinit var lvHistory: ListView
    private lateinit var btnBack: Button
    private lateinit var btnReset: Button
    private lateinit var adapter: ArrayAdapter<String>

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find views
        lvHistory = view.findViewById(R.id.lv_history)
        btnBack   = view.findViewById(R.id.btn_back_to_main)
        btnReset  = view.findViewById(R.id.btn_reset_progress)

        // Set up a simple adapter
        adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            mutableListOf()
        )
        lvHistory.adapter = adapter

        // Get your DAO
        val dao = AppDatabase.getDatabase(requireContext()).progressDao()

        // Collect the Flow — this runs on Dispatchers.Main but Room does IO automatically
        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            dao.getAllProgressFlow().collect { list ->
                // map your entries to display strings
                val display = list.map { e ->
                    "Day: ${e.dayCount}, Steps: ${e.steps}, Hydration: ${e.hydration}%"
                }
                adapter.clear()
                adapter.addAll(display)
            }
        }

        // Wire up Back
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Wire up Reset
        btnReset.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.reset_progress)
                .setMessage(R.string.reset_progress_message)
                .setPositiveButton(R.string.yes) { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        dao.deleteAllProgress()
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }
}
