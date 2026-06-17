package com.example.fp_ppb_b_v_xedoc.data

import com.example.fp_ppb_b_v_xedoc.R
import com.example.fp_ppb_b_v_xedoc.data.entity.ExerciseEntity
import com.example.fp_ppb_b_v_xedoc.data.model.ExerciseOption

object ExerciseCatalog {
    val weights = listOf(5, 10, 25, 50, 100)

    val byType: Map<String, List<String>> = mapOf(
        "Squat" to listOf("Bodyweight Squat", "Goblet Squat", "Back Squat", "Front Squat", "Box Squat"),
        "Hinge" to listOf("Deadlift", "Romanian Deadlift", "Kettlebell Swing", "Good Morning", "Hip Thrust"),
        "Lunge" to listOf("Walking Lunge", "Reverse Lunge", "Bulgarian Split Squat", "Lateral Lunge"),
        "Push" to listOf("Push-Up", "Bench Press", "Overhead Press", "Dumbbell Shoulder Press", "Incline Bench Press"),
        "Pull" to listOf("Pull-Up", "Bent-Over Dumbbell Row", "Lat Pulldown", "Inverted Row"),
        "Rotation" to listOf("Russian Twist", "Cable Woodchopper", "Medicine Ball Rotational Throw", "Bicycle Crunch", "Landmine Twist")
    )

    val all: List<ExerciseOption> = byType.flatMap { (type, names) ->
        names.map { name -> ExerciseOption(type, name, name.toId(), imageFor(name)) }
    }

    fun exercisesFor(type: String): List<ExerciseOption> = all.filter { it.type == type }

    fun option(type: String, name: String): ExerciseOption =
        all.firstOrNull { it.type == type && it.name == name } ?: exercisesFor(type).first()

    fun seedEntities(): List<ExerciseEntity> = all.map {
        ExerciseEntity(id = it.id, name = it.name, displayImage = it.imageRes)
    }

    private fun String.toId(): String = lowercase()
        .replace("-", "_")
        .replace(" ", "_")

    private fun imageFor(name: String): Int = when (name) {
        "Bodyweight Squat" -> R.drawable.bodyweight_squat
        "Goblet Squat" -> R.drawable.goblet_squat
        "Back Squat" -> R.drawable.back_squat
        "Front Squat" -> R.drawable.front_squat
        "Box Squat" -> R.drawable.box_squat
        "Deadlift" -> R.drawable.deadlift
        "Romanian Deadlift" -> R.drawable.romanian_deadlift
        "Kettlebell Swing" -> R.drawable.kettlebell_swing
        "Good Morning" -> R.drawable.good_morning
        "Hip Thrust" -> R.drawable.hip_thrust
        "Walking Lunge" -> R.drawable.walking_lunge
        "Reverse Lunge" -> R.drawable.reverse_lunge
        "Bulgarian Split Squat" -> R.drawable.bulgarian_split_squat
        "Lateral Lunge" -> R.drawable.lateral_lunge
        "Push-Up" -> R.drawable.push_up
        "Bench Press" -> R.drawable.bench_press
        "Overhead Press" -> R.drawable.overhead_press
        "Dumbbell Shoulder Press" -> R.drawable.dumbbell_shoulder_press
        "Incline Bench Press" -> R.drawable.incline_bench_press
        "Pull-Up" -> R.drawable.pull_up
        "Bent-Over Dumbbell Row" -> R.drawable.bent_over_dumbbell_row
        "Lat Pulldown" -> R.drawable.lat_pulldown
        "Inverted Row" -> R.drawable.inverted_row
        "Russian Twist" -> R.drawable.russian_twist
        "Cable Woodchopper" -> R.drawable.cable_woodchopper
        "Medicine Ball Rotational Throw" -> R.drawable.medicine_ball_rotational_throw
        "Bicycle Crunch" -> R.drawable.bicycle_crunch
        else -> R.drawable.landmine_twist
    }
}
