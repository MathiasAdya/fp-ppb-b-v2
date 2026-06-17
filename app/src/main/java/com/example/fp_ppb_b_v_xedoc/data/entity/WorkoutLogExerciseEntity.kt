package com.example.fp_ppb_b_v_xedoc.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "workout_logs_exercises",
    primaryKeys = ["workout_logs_id", "exercises_id"],
    foreignKeys = [
        ForeignKey(
            entity = WorkoutLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_logs_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercises_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("workout_logs_id"), Index("exercises_id")]
)
data class WorkoutLogExerciseEntity(
    @ColumnInfo(name = "workout_logs_id") val workoutLogsId: String,
    @ColumnInfo(name = "exercises_id") val exercisesId: String,
    val type: String,
    @ColumnInfo(name = "sets_completed") val setsCompleted: Int,
    val reps: Int,
    val weights: Int
)
