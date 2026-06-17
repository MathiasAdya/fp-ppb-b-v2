package com.example.fp_ppb_b_v_xedoc.data.model

import androidx.annotation.DrawableRes
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanEntity

data class ExerciseOption(
    val type: String,
    val name: String,
    val id: String,
    @DrawableRes val imageRes: Int
)

data class PlanExerciseDetail(
    val workoutPlansId: String,
    val exerciseId: String,
    val type: String,
    val exerciseName: String,
    @DrawableRes val imageRes: Int,
    val sets: Int,
    val reps: Int,
    val weights: Int
)

data class WorkoutPlanWithExercises(
    val plan: WorkoutPlanEntity,
    val exercises: List<PlanExerciseDetail>
)

data class WorkoutLogExerciseDetail(
    val workoutLogsId: String,
    val exerciseId: String,
    val type: String,
    val exerciseName: String,
    @DrawableRes val imageRes: Int,
    val setsCompleted: Int,
    val reps: Int,
    val weights: Int
)

data class WorkoutLogWithExercises(
    val log: WorkoutLogEntity,
    val exercises: List<WorkoutLogExerciseDetail>
)

data class VolumeStat(
    val week: String,
    val workout: String,
    val exercise: String,
    val volume: Long
)

data class EditableExercise(
    val type: String = "Squat",
    val exerciseName: String = "Bodyweight Squat",
    val sets: String = "3",
    val reps: String = "10",
    val weight: Int = 5
)
