package com.example.robot_operatorapplication.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AnnotationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(annotation: AnnotationEntity): Long

    @Query("SELECT * FROM annotations WHERE wallId = :wallId")
    suspend fun getForWall(wallId: Int): List<AnnotationEntity>

    @Query("SELECT * FROM annotations")
    suspend fun getAll(): List<AnnotationEntity>
}