package com.example.fp_ppb_b_v_xedoc.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fp_ppb_b_v_xedoc.data.ExerciseCatalog
import com.example.fp_ppb_b_v_xedoc.data.entity.UserEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutLogEntity
import com.example.fp_ppb_b_v_xedoc.data.entity.WorkoutPlanEntity
import com.example.fp_ppb_b_v_xedoc.data.model.EditableExercise
import com.example.fp_ppb_b_v_xedoc.data.model.VolumeStat
import com.example.fp_ppb_b_v_xedoc.data.model.WorkoutLogWithExercises
import com.example.fp_ppb_b_v_xedoc.data.model.WorkoutPlanWithExercises
import com.example.fp_ppb_b_v_xedoc.data.repository.GymRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

data class PlanEditorState(
    val planId: String? = null,
    val name: String = "",
    val rows: List<EditableExercise> = listOf(EditableExercise()),
    val message: String? = null
)

data class WorkoutSessionState(
    val plan: WorkoutPlanWithExercises? = null,
    val startedAt: Long = 0L,
    val completedSets: Map<String, Int> = emptyMap(),
    val message: String? = null
) {
    val allComplete: Boolean
        get() = plan?.exercises?.all { (completedSets[it.exerciseId] ?: 0) >= it.sets } == true
}

@OptIn(ExperimentalCoroutinesApi::class)
class GymViewModel(private val repository: GymRepository) : ViewModel() {
    private val activeUserId = MutableStateFlow(repository.activeUserId)
    private val reloadKey = MutableStateFlow(0)

    val activeUser: StateFlow<UserEntity?> = activeUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(null) else repository.observeActiveUser()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val plans: StateFlow<List<WorkoutPlanEntity>> = reloadKey.flatMapLatest {
        repository.observePlans()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val logs: StateFlow<List<WorkoutLogEntity>> = reloadKey.flatMapLatest {
        repository.observeWorkoutLogs()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats: StateFlow<List<VolumeStat>> = reloadKey.flatMapLatest {
        repository.observeVolumeStats()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val editorState = MutableStateFlow(PlanEditorState())
    val sessionState = MutableStateFlow(WorkoutSessionState())
    val selectedLog = MutableStateFlow<WorkoutLogWithExercises?>(null)
    val authMessage = MutableStateFlow<String?>(null)
    val profileMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch { repository.seedCatalog() }
    }

    fun register(email: String, username: String, password: String, dateOfBirth: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.register(email, username, password, dateOfBirth)
                .onSuccess {
                    activeUserId.value = it.id
                    reloadKey.value += 1
                    authMessage.value = null
                    onSuccess()
                }
                .onFailure { authMessage.value = it.message }
        }
    }

    fun login(identity: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.login(identity, password)
                .onSuccess {
                    activeUserId.value = it.id
                    reloadKey.value += 1
                    authMessage.value = null
                    onSuccess()
                }
                .onFailure { authMessage.value = it.message }
        }
    }

    fun logout() {
        repository.logout()
        activeUserId.value = null
        reloadKey.value += 1
    }

    fun updateProfile(username: String, email: String, dateOfBirth: String?) {
        viewModelScope.launch {
            repository.updateProfile(username, email, dateOfBirth)
                .onSuccess { profileMessage.value = "Profile updated." }
                .onFailure { profileMessage.value = it.message }
        }
    }

    fun newPlan() {
        editorState.value = PlanEditorState()
    }

    fun loadPlan(planId: String) {
        viewModelScope.launch {
            val plan = repository.getPlanWithExercises(planId) ?: return@launch
            editorState.value = PlanEditorState(
                planId = plan.plan.id,
                name = plan.plan.name,
                rows = plan.exercises.map {
                    EditableExercise(
                        type = it.type,
                        exerciseName = it.exerciseName,
                        sets = it.sets.toString(),
                        reps = it.reps.toString(),
                        weight = it.weights
                    )
                }
            )
        }
    }

    fun setPlanName(name: String) {
        editorState.value = editorState.value.copy(name = name, message = null)
    }

    fun addExerciseRow() {
        editorState.value = editorState.value.copy(rows = editorState.value.rows + EditableExercise())
    }

    fun removeExerciseRow(index: Int) {
        val rows = editorState.value.rows.toMutableList()
        if (rows.size > 1) rows.removeAt(index)
        editorState.value = editorState.value.copy(rows = rows)
    }

    fun updateExerciseRow(index: Int, row: EditableExercise) {
        val normalized = if (row.exerciseName in ExerciseCatalog.byType[row.type].orEmpty()) {
            row
        } else {
            row.copy(exerciseName = ExerciseCatalog.exercisesFor(row.type).first().name)
        }
        editorState.value = editorState.value.copy(
            rows = editorState.value.rows.mapIndexed { i, existing -> if (i == index) normalized else existing },
            message = null
        )
    }

    fun savePlan(onSuccess: () -> Unit) {
        val state = editorState.value
        viewModelScope.launch {
            repository.savePlan(state.planId, state.name, state.rows)
                .onSuccess {
                    editorState.value = state.copy(message = null)
                    reloadKey.value += 1
                    onSuccess()
                }
                .onFailure { editorState.value = state.copy(message = it.message) }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            repository.deletePlan(planId)
            reloadKey.value += 1
        }
    }

    fun startWorkout(planId: String) {
        viewModelScope.launch {
            val plan = repository.getPlanWithExercises(planId) ?: return@launch
            sessionState.value = WorkoutSessionState(
                plan = plan,
                startedAt = System.currentTimeMillis(),
                completedSets = plan.exercises.associate { it.exerciseId to 0 }
            )
        }
    }

    fun completeSet(exerciseId: String, delta: Int) {
        val state = sessionState.value
        val exercise = state.plan?.exercises?.firstOrNull { it.exerciseId == exerciseId } ?: return
        val next = ((state.completedSets[exerciseId] ?: 0) + delta).coerceIn(0, exercise.sets)
        sessionState.value = state.copy(
            completedSets = state.completedSets + (exerciseId to next),
            message = null
        )
    }

    fun finishWorkout(requireAllComplete: Boolean, onSuccess: () -> Unit) {
        val state = sessionState.value
        val plan = state.plan ?: return
        if (requireAllComplete && !state.allComplete) {
            sessionState.value = state.copy(message = "Complete every set before finishing.")
            return
        }
        viewModelScope.launch {
            repository.finishWorkout(plan, state.completedSets, System.currentTimeMillis() - state.startedAt)
                .onSuccess {
                    sessionState.value = WorkoutSessionState()
                    reloadKey.value += 1
                    onSuccess()
                }
                .onFailure { sessionState.value = state.copy(message = it.message) }
        }
    }

    fun loadLog(logId: String) {
        viewModelScope.launch {
            selectedLog.value = repository.getWorkoutLogWithExercises(logId)
        }
    }
}

class GymViewModelFactory(private val repository: GymRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GymViewModel(repository) as T
    }
}
