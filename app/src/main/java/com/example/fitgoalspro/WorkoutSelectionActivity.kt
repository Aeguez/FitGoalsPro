package com.example.fitgoalspro.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.fitgoalspro.R
import com.example.fitgoalspro.fragments.WorkoutSelectionFragment

class WorkoutSelectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_selection)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, WorkoutSelectionFragment())
            .commit()
    }

}
