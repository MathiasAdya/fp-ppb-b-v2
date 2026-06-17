package com.example.fp_ppb_b_v_xedoc.data.repository

import android.content.Context
import com.example.fp_ppb_b_v_xedoc.data.ExerciseCatalog
import com.example.fp_ppb_b_v_xedoc.data.dao.GymDao
import com.example.fp_ppb_b_v_xedoc.data.entity.UserEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.model.EditableExercise
import com.example.fp_ppb_b_v_xedoc.data.model.VolumeStat
import com.example.fp_ppb_b_v_xedoc.data.model.WorkoutLogWithExercises
import com.example.fp_ppb_b_v_xedoc.data.model.WorkoutPlanWithExercises
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.security.MessageDigest
import java.util.UUID

class GymRepository(
    private val context: Context,
    private val dao: GymDao
) {
    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    val activeUserId: String?
        get() = prefs.getString("active_user_id", null)

    suspend fun seedCatalog() {
        dao.insertExercises(ExerciseCatalog.seedEntities())
    }

    suspend fun register(
        email: String,
        username: String,
        password: String,
        dateOfBirth: String?
    ): Result<UserEntity> {
        val cleanEmail = email.trim()
        val cleanUsername = username.trim()
        if (cleanEmail.isBlank() || cleanUsername.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email, username, and password are required."))
        }
        if (dao.findDuplicateUser(cleanEmail, cleanUsername) != null) {
            return Result.failure(IllegalArgumentException("Email or username already exists."))
        }
        val now = System.currentTimeMillis()
        val user = UserEntity(
            id = UUID.randomUUID().toString(),
            email = cleanEmail,
            username = cleanUsername,
            dateOfBirth = dateOfBirth?.trim()?.ifBlank { null },
            passwordHash = password.sha256(),
            createdAt = now,
            updatedAt = now
        )
        dao.insertUser(user)
        setActiveUser(user.id)
        return Result.success(user)
    }

    suspend fun login(identity: String, password: String): Result<UserEntity> {
        val user = dao.login(identity.trim(), password.sha256())
            ?: return Result.failure(IllegalArgumentException("Invalid credentials."))
        setActiveUser(user.id)
        return Result.success(user)
    }

    fun logout() {
        prefs.edit().remove("active_user_id").apply()
    }

    fun setActiveUser(userId: String) {
        prefs.edit().putString("active_user_id", userId).apply()
    }

    fun observeActiveUser(): Flow<UserEntity?> =
        activeUserId?.let { dao.observeUser(it) } ?: flowOf(null)

    suspend fun updateProfile(username: String, email: String, dateOfBirth: String?): Result<Unit> {
        val user = activeUserId?.let { dao.getUser(it) }
            ?: return Result.failure(IllegalStateException("No active user."))
        val now = System.currentTimeMillis()
        dao.updateUser(
            user.copy(
                username = username.trim(),
                email = email.trim(),
                dateOfBirth = dateOfBirth?.trim()?.ifBlank { null },
                updatedAt = now
            )
        )
        return Result.success(Unit)
    }

    fun observePlans(): Flow<List<WorkoutPlanEntity>> =
        activeUserId?.let { dao.observePlans(it) } ?: flowOf(emptyList())

    suspend fun getPlanWithExercises(planId: String): WorkoutPlanWithExercises? {
        val plan = dao.getPlan(planId) ?: return null
        return WorkoutPlanWithExercises(plan, dao.getPlanExerciseDetails(planId))
    }

    suspend fun savePlan(planId: String?, name: String, rows: List<EditableExercise>): Result<String> {
        val userId = activeUserId ?: return Result.failure(IllegalStateException("No active user."))
        if (name.trim().isBlank()) return Result.failure(IllegalArgumentException("Workout name is required."))
        if (rows.isEmpty()) return Result.failure(IllegalArgumentException("Add at least one exercise."))
        val now = System.currentTimeMillis()
        val id = planId ?: UUID.randomUUID().toString()
        val existing = planId?.let { dao.getPlan(it) }
        val plan = WorkoutPlanEntity(
            id = id,
            name = name.trim(),
            createdAt = existing?.createdAt ?: now,
            modifiedAt = now,
            usersId = userId
        )
        return runCatching {
            val exercises = rows.map { row ->
                val sets = row.sets.toIntOrNull()
                val reps = row.reps.toIntOrNull()
                require(sets != null && sets > 0) { "Sets must be a positive number." }
                require(reps != null && reps > 0) { "Reps must be a positive number." }
                require(row.weight in ExerciseCatalog.weights) { "Invalid weight option." }
                val option = ExerciseCatalog.option(row.type, row.exerciseName)
                WorkoutPlanExerciseEntity(
                    workoutPlansId = id,
                    exercisesId = option.id,
                    type = option.type,
                    sets = sets,
                    reps = reps,
                    weights = row.weight
                )
            }
            require(exercises.distinctBy { it.exercisesId }.size == exercises.size) {
                "Each exercise can only appear once per plan."
            }
            dao.insertPlan(plan)
            dao.replacePlanExercises(id, exercises)
            id
        }
    }

    suspend fun deletePlan(planId: String) {
        dao.deletePlan(planId)
    }

    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>> =
        activeUserId?.let { dao.observeWorkoutLogs(it) } ?: flowOf(emptyList())

    suspend fun getWorkoutLogWithExercises(logId: String): WorkoutLogWithExercises? {
        val log = dao.getWorkoutLog(logId) ?: return null
        return WorkoutLogWithExercises(log, dao.getWorkoutLogExerciseDetails(logId))
    }

    suspend fun finishWorkout(
        plan: WorkoutPlanWithExercises,
        completedSets: Map<String, Int>,
        durationMillis: Long
    ): Result<String> {
        val userId = activeUserId ?: return Result.failure(IllegalStateException("No active user."))
        val logId = UUID.randomUUID().toString()
        val log = WorkoutLogEntity(
            id = logId,
            name = plan.plan.name,
            usersId = userId,
            duration = durationMillis,
            completeAt = System.currentTimeMillis()
        )
        val rows = plan.exercises.mapNotNull { exercise ->
            val sets = (completedSets[exercise.exerciseId] ?: 0).coerceIn(0, exercise.sets)
            if (sets == 0) return@mapNotNull null
            WorkoutLogExerciseEntity(
                workoutLogsId = logId,
                exercisesId = exercise.exerciseId,
                type = exercise.type,
                setsCompleted = sets,
                reps = exercise.reps,
                weights = exercise.weights
            )
        }
        return runCatching {
            dao.insertWorkoutLog(log)
            dao.insertWorkoutLogExercises(rows)
            logId
        }
    }

    fun observeVolumeStats(): Flow<List<VolumeStat>> =
        activeUserId?.let { dao.observeVolumeStats(it) } ?: flowOf(emptyList())

    private fun String.sha256(): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
