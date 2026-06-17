package com.example.fp_ppb_b_v_xedoc.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.fp_ppb_b_v_xedoc.data.dao.GymDao
import com.example.fp_ppb_b_v_xedoc.data.entity.ExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.UserEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanExerciseEntity

@Database(
    entities = [
        UserEntity::class,
        ExerciseEntity::class,
        WorkoutPlanEntity::class,
        WorkoutPlanExerciseEntity::class,
        WorkoutLogEntity::class,
        WorkoutLogExerciseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun gymDao(): GymDao

    companion object {
        @Volatile private var INSTANCE: GymDatabase? = null

        fun get(context: Context): GymDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GymDatabase::class.java,
                    "gym_app.db"
                ).build().also { INSTANCE = it }
            }
    }
}
