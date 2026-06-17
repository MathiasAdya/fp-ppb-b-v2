package com.example.fp_ppb_b_v_xedoc.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_logs",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["users_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("users_id")]
)
data class WorkoutLogEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "users_id") val usersId: String,
    val duration: Long,
    @ColumnInfo(name = "complete_at") val completeAt: Long
)
