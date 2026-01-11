package com.example.fitgoalspro.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fitgoalspro.R
import com.example.fitgoalspro.data.AppDatabase
import kotlinx.coroutines.launch

class HistoryProgressActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history_progress)

        val lvHistory        = findViewById<ListView>(R.id.lv_history)
        val btnBackToMain    = findViewById<Button>(R.id.btn_back_to_main)
        val btnResetProgress = findViewById<Button>(R.id.btn_reset_progress)

        val dao = AppDatabase.getDatabase(this).progressDao()

        fun loadHistory() {
            lifecycleScope.launch {
                try {
                    val list = dao.getAllProgress()
                    val entries = list.map {
                        "Day: ${it.dayCount}, Steps: ${it.steps}, Hydration: ${it.hydration}%"
                    }
                    runOnUiThread {
                        lvHistory.adapter = ArrayAdapter(
                            this@HistoryProgressActivity,
                            android.R.layout.simple_list_item_1,
                            entries
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(
                            this@HistoryProgressActivity,
                            "Failed to load history: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }


        // initial load
        loadHistory()

        btnBackToMain.setOnClickListener {
            finish()
        }

        btnResetProgress.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset Progress")
                .setMessage("Are you sure you want to delete all saved progress? This cannot be undone.")
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch {
                        dao.deleteAllProgress()
                        runOnUiThread {
                            // clear the listview
                            lvHistory.adapter = ArrayAdapter<String>(
                                this@HistoryProgressActivity,
                                android.R.layout.simple_list_item_1,
                                emptyList()
                            )
                            Toast.makeText(
                                this@HistoryProgressActivity,
                                "All progress has been reset.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
