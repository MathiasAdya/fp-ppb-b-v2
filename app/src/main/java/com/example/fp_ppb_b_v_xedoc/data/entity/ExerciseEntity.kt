package com.example.fp_ppb_b_v_xedoc.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "display_image") val displayImage: Int,
    @ColumnInfo(name = "display_image_type") val displayImageType: Int = 1
)
