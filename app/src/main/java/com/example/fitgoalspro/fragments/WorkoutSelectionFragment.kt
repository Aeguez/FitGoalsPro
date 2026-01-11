package com.example.fitgoalspro.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.fitgoalspro.R
import com.example.fitgoalspro.data.AppDatabase
import com.example.fitgoalspro.data.ProgressEntry
import kotlinx.coroutines.launch

class WorkoutSelectionFragment : Fragment(R.layout.fragment_workout_selection) {

    // Persisted
    private lateinit var prefs: SharedPreferences
    private var dayCount   = 1
    private var steps      = 0
    private var hydration  = 0

    // Selection
    private var selectedCategory         = "None"
    private var selectedExercise         = "None"
    private var selectedSpecificExercise = "None"

    private val exercises = mapOf(
        "Aerobic"     to listOf("Walking","Running","Cycling"),
        "Flexibility" to listOf("Yoga","Stretching"),
        "Strength"    to listOf("Weightlifting","Push‑ups"),
        "Intensity"   to listOf("HIIT","Sprints")
    )
    private val specificExercises = mapOf(
        "Walking"       to listOf("Brisk Walking","Treadmill Walking","Outdoor Walking"),
        "Running"       to listOf("Sprinting","Marathon Training","Jogging"),
        "Cycling"       to listOf("Stationary Cycling","Road Biking","Mountain Biking"),
        "Yoga"          to listOf("Hatha Yoga","Vinyasa Yoga","Power Yoga"),
        "Stretching"    to listOf("Morning Stretch","Full Body Stretch","Leg Stretch"),
        "Weightlifting" to listOf("Bench Press","Deadlifts","Squats"),
        "Push‑ups"      to listOf("Standard Push‑ups","Diamond Push‑ups","Wide Arm Push‑ups"),
        "HIIT"          to listOf("Tabata Workout","Circuit Training","Interval Sprints"),
        "Sprints"       to listOf("100m Sprint","400m Sprint","Hill Sprints")
    )
    private val progressIncrement = 25

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs     = requireActivity()
            .getSharedPreferences("FitGoalsPrefs", Context.MODE_PRIVATE)
        dayCount  = prefs.getInt("DAY_COUNT", 1)
        steps     = prefs.getInt("CURRENT_STEPS", 0)
        hydration = prefs.getInt("CURRENT_HYDRATION", 0)
        val savedProg = prefs.getInt("CURRENT_PROGRESS", 0)

        val tvCategory   = view.findViewById<TextView>(R.id.tv_selected_category)
        val tvExercise   = view.findViewById<TextView>(R.id.tv_selected_exercise)
        val tvSpecific   = view.findViewById<TextView>(R.id.tv_selected_specific)
        val tvHydration  = view.findViewById<TextView>(R.id.tv_hydration)
        val progressBar  = view.findViewById<ProgressBar>(R.id.progress_bar_workout)

        val btnCategory   = view.findViewById<Button>(R.id.btn_select_category)
        val btnExercise   = view.findViewById<Button>(R.id.btn_select_exercise)
        val btnSpecific   = view.findViewById<Button>(R.id.btn_select_specific_exercise)
        val btnRandom     = view.findViewById<Button>(R.id.btn_generate_random)
        val btnStart      = view.findViewById<Button>(R.id.btn_start_workout)
        val btnDrinkWater = view.findViewById<Button>(R.id.btn_drink_water)
        val btnBack       = view.findViewById<Button>(R.id.btn_back_to_main)

        // init UI
        progressBar.max      = 100
        progressBar.progress = savedProg
        tvCategory.text      = "Category: $selectedCategory"
        tvExercise.text      = "Exercise: $selectedExercise"
        tvSpecific.text      = "Specific: $selectedSpecificExercise"
        tvHydration.text     = "Hydration: $hydration%"

        // Category
        btnCategory.setOnClickListener {
            showDialog("Select Category", exercises.keys.toList()) { cat ->
                selectedCategory = cat
                tvCategory.text  = "Category: $cat"
                resetExerciseAndSpecific(tvExercise, tvSpecific)
            }
        }

        // Exercise
        btnExercise.setOnClickListener {
            if (selectedCategory == "None") {
                Toast.makeText(requireContext(), "Select a category first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showDialog("Select Exercise", exercises[selectedCategory]!!) { ex ->
                selectedExercise = ex
                tvExercise.text  = "Exercise: $ex"
                resetSpecificOnly(tvSpecific)
            }
        }

        // Specific
        btnSpecific.setOnClickListener {
            if (selectedExercise == "None") {
                Toast.makeText(requireContext(), "Select an exercise first", Toast.LENGTH_SHORT).show()
            } else {
                showDialog("Select Specific", specificExercises[selectedExercise]!!) { sp ->
                    selectedSpecificExercise = sp
                    tvSpecific.text          = "Specific: $sp"
                }
            }
        }

        // Random
        btnRandom.setOnClickListener {
            val cat = exercises.keys.random()
            val ex  = exercises[cat]!!.random()
            val sp  = specificExercises[ex]!!.random()
            selectedCategory         = cat
            selectedExercise         = ex
            selectedSpecificExercise = sp
            tvCategory.text          = "Category: $cat"
            tvExercise.text          = "Exercise: $ex"
            tvSpecific.text          = "Specific: $sp"
        }

        // Hydration
        btnDrinkWater.setOnClickListener {
            hydration = (hydration + 10).coerceAtMost(100)
            prefs.edit().putInt("CURRENT_HYDRATION", hydration).apply()
            tvHydration.text = "Hydration: $hydration%"
            Toast.makeText(requireContext(), "Hydration: $hydration%", Toast.LENGTH_SHORT).show()
        }

        // Start
        btnStart.setOnClickListener {
            if (selectedCategory == "None" || selectedExercise == "None" || selectedSpecificExercise == "None") {
                Toast.makeText(requireContext(), "Please select a workout before starting.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedCategory == "Aerobic" || selectedCategory == "Intensity") {
                val gain = (100..500).random()
                steps += gain
                prefs.edit().putInt("CURRENT_STEPS", steps).apply()
                Toast.makeText(requireContext(), "+$gain steps (Total: $steps)", Toast.LENGTH_SHORT).show()
            }

            val newProg = (progressBar.progress + progressIncrement).coerceAtMost(progressBar.max)
            progressBar.progress = newProg
            prefs.edit().putInt("CURRENT_PROGRESS", newProg).apply()

            if (newProg == progressBar.max) {
                Toast.makeText(requireContext(),
                    "Workout Complete! Next: Day ${dayCount + 1}",
                    Toast.LENGTH_LONG).show()
                saveAndReset(progressBar)
            }
        }


        // Back
        val btnBackToMain = view.findViewById<Button>(R.id.btn_back_to_main)
        btnBackToMain.setOnClickListener {
            requireActivity().finish()
        }
    }

    private fun resetExerciseAndSpecific(tvE: TextView, tvS: TextView) {
        selectedExercise = "None"
        selectedSpecificExercise = "None"
        tvE.text = "Exercise: None"
        tvS.text = "Specific: None"
    }
    private fun resetSpecificOnly(tvS: TextView) {
        selectedSpecificExercise = "None"
        tvS.text = "Specific: None"
    }
    private fun showDialog(title: String, options: List<String>, onPick: (String)->Unit) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setItems(options.toTypedArray()){_,i->onPick(options[i])}
            .setNegativeButton("Cancel",null)
            .show()
    }
    private fun saveAndReset(pb: ProgressBar) {
        lifecycleScope.launch {
            AppDatabase.getDatabase(requireContext())
                .progressDao()
                .insert( ProgressEntry(
                    dayCount = dayCount,
                    steps    = steps,
                    hydration= hydration
                ))
        }
        dayCount++
        prefs.edit().apply{
            putInt("DAY_COUNT", dayCount)
            putInt("CURRENT_STEPS", 0)
            putInt("CURRENT_HYDRATION", 0)
            putInt("CURRENT_PROGRESS", 0)
            apply()
        }
        steps = 0; hydration = 0
        pb.progress = 0
    }
}
