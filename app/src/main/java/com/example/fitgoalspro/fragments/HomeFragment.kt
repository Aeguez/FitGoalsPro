package com.example.fitgoalspro.fragments

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.fitgoalspro.R
import com.example.fitgoalspro.activities.HistoryProgressActivity
import com.example.fitgoalspro.activities.WorkoutSelectionActivity
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog


class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var prefs: SharedPreferences

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateUI()

    prefs = requireActivity().getSharedPreferences("FitGoalsPrefs", AppCompatActivity.MODE_PRIVATE)

        val tvDayNumber = view.findViewById<TextView>(R.id.tv_day_number)
        val tvSteps     = view.findViewById<TextView>(R.id.tv_steps)
        val tvHydration = view.findViewById<TextView>(R.id.tv_hydration)
        val tvGoal = view.findViewById<TextView>(R.id.tv_goal)
        val btnWorkoutSelection = view.findViewById<Button>(R.id.btn_workout_selection)
        val btnViewProgress     = view.findViewById<Button>(R.id.btn_view_progress)

        btnWorkoutSelection.setOnClickListener {
            startActivity(Intent(requireContext(), WorkoutSelectionActivity::class.java))
        }

        btnViewProgress.setOnClickListener {
            startActivity(Intent(requireContext(), HistoryProgressActivity::class.java))
        }

        val btnSetGoal = view.findViewById<Button>(R.id.btn_set_goal)

        btnSetGoal.setOnClickListener {
            val input = EditText(requireContext())
            input.inputType = android.text.InputType.TYPE_CLASS_NUMBER

            AlertDialog.Builder(requireContext())
                .setTitle("Set Step Goal")
                .setMessage("Enter your new daily step goal:")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val newGoal = input.text.toString().toIntOrNull()
                    if (newGoal != null && newGoal > 0) {
                        prefs.edit().putInt("STEP_GOAL", newGoal).apply()
                        tvGoal?.text = "Goal: $newGoal steps"
                        Toast.makeText(requireContext(), "New goal set!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Invalid input", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }


        // Load saved values
        val dayCount  = prefs.getInt("DAY_COUNT", 1)
        val steps     = prefs.getInt("CURRENT_STEPS", 0)
        val hydration = prefs.getInt("CURRENT_HYDRATION", 0)

        tvDayNumber.text = "Day: $dayCount"
        tvSteps.text     = "Steps: $steps"
        tvHydration.text = "Hydration: $hydration%"
    }
    private fun updateUI() {
        val prefs = requireActivity().getSharedPreferences("FitGoalsPrefs", AppCompatActivity.MODE_PRIVATE)

        val tvDayNumber  = view?.findViewById<TextView>(R.id.tv_day_number)
        val tvSteps      = view?.findViewById<TextView>(R.id.tv_steps)
        val tvHydration  = view?.findViewById<TextView>(R.id.tv_hydration)

        val dayCount     = prefs.getInt("DAY_COUNT", 1)
        val steps        = prefs.getInt("CURRENT_STEPS", 0)
        val hydration    = prefs.getInt("CURRENT_HYDRATION", 0)

        val goalSteps = prefs.getInt("STEP_GOAL", 5000)
        val tvGoal = view?.findViewById<TextView>(R.id.tv_goal)

        tvDayNumber?.text = "Day: $dayCount"
        tvSteps?.text     = "Steps: $steps"
        tvHydration?.text = "Hydration: $hydration%"
    }
    override fun onResume() {
        super.onResume()
        updateUI()
    }

}
