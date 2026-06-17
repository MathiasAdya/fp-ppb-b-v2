package com.example.fp_ppb_b_v_xedoc.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "workout_plans_exercises",
    primaryKeys = ["workout_plans_id", "exercises_id"],
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_plans_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercises_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("workout_plans_id"), Index("exercises_id")]
)
data class WorkoutPlanExerciseEntity(
    @ColumnInfo(name = "workout_plans_id") val workoutPlansId: String,
    @ColumnInfo(name = "exercises_id") val exercisesId: String,
    val type: String,
    val sets: Int,
    val reps: Int,
    val weights: Int
)
