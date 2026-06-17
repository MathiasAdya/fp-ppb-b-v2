package com.example.fp_ppb_b_v_xedoc.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.fp_ppb_b_v_xedoc.data.entity.ExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.UserEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.model.PlanExerciseDetail
import com.example.fp_ppb_b_v_xedoc.data.model.VolumeStat
import com.example.fp_ppb_b_v_xedoc.data.model.WorkoutLogExerciseDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Insert
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email OR username = :username LIMIT 1")
    suspend fun findDuplicateUser(email: String, username: String): UserEntity?

    @Query("SELECT * FROM users WHERE (email = :identity OR username = :identity) AND passwordHash = :passwordHash LIMIT 1")
    suspend fun login(identity: String, passwordHash: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUser(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUser(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: WorkoutPlanEntity)

    @Query("DELETE FROM workout_plans_exercises WHERE workout_plans_id = :planId")
    suspend fun deletePlanExercises(planId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanExercises(exercises: List<WorkoutPlanExerciseEntity>)

    @Query("SELECT * FROM workout_plans WHERE users_id = :userId ORDER BY modified_at DESC")
    fun observePlans(userId: String): Flow<List<WorkoutPlanEntity>>

    @Query("SELECT * FROM workout_plans WHERE id = :planId LIMIT 1")
    suspend fun getPlan(planId: String): WorkoutPlanEntity?

    @Query(
        """
        SELECT wpe.workout_plans_id AS workoutPlansId, e.id AS exerciseId, wpe.type AS type,
               e.name AS exerciseName, e.display_image AS imageRes, wpe.sets AS sets,
               wpe.reps AS reps, wpe.weights AS weights
        FROM workout_plans_exercises wpe
        INNER JOIN exercises e ON e.id = wpe.exercises_id
        WHERE wpe.workout_plans_id = :planId
        ORDER BY e.name
        """
    )
    suspend fun getPlanExerciseDetails(planId: String): List<PlanExerciseDetail>

    @Query("DELETE FROM workout_plans WHERE id = :planId")
    suspend fun deletePlan(planId: String)

    @Insert
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLogExercises(exercises: List<WorkoutLogExerciseEntity>)

    @Query("SELECT * FROM workout_logs WHERE users_id = :userId ORDER BY complete_at DESC")
    fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs WHERE id = :logId LIMIT 1")
    suspend fun getWorkoutLog(logId: String): WorkoutLogEntity?

    @Query(
        """
        SELECT wle.workout_logs_id AS workoutLogsId, e.id AS exerciseId, wle.type AS type,
               e.name AS exerciseName, e.display_image AS imageRes,
               wle.sets_completed AS setsCompleted, wle.reps AS reps, wle.weights AS weights
        FROM workout_logs_exercises wle
        INNER JOIN exercises e ON e.id = wle.exercises_id
        WHERE wle.workout_logs_id = :logId
        ORDER BY e.name
        """
    )
    suspend fun getWorkoutLogExerciseDetails(logId: String): List<WorkoutLogExerciseDetail>

    @Query(
        """
        SELECT strftime('%Y-W%W', datetime(wl.complete_at / 1000, 'unixepoch')) AS week,
               wl.name AS workout,
               e.name AS exercise,
               SUM(wle.sets_completed * wle.reps * wle.weights) AS volume
        FROM workout_logs wl
        INNER JOIN workout_logs_exercises wle ON wle.workout_logs_id = wl.id
        INNER JOIN exercises e ON e.id = wle.exercises_id
        WHERE wl.users_id = :userId
        GROUP BY week, workout, exercise
        ORDER BY week DESC, workout, exercise
        """
    )
    fun observeVolumeStats(userId: String): Flow<List<VolumeStat>>

    @Transaction
    suspend fun replacePlanExercises(planId: String, exercises: List<WorkoutPlanExerciseEntity>) {
        deletePlanExercises(planId)
        insertPlanExercises(exercises)
    }
}
