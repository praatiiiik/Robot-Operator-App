package com.example.robot_operatorapplication.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "annotations")
data class AnnotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val wallId: Int,      // 0=front,1=back,2=left,3=right (or use string names)
    val u: Float,         // left coordinate in wall-local uv [0..1]
    val v: Float,         // top coordinate in wall-local uv [0..1]
    val width: Float,     // width in uv [0..1]
    val height: Float,    // height in uv [0..1]
    val type: String,     // "spray", "sand", "obstacle"
    val note: String? = null
)