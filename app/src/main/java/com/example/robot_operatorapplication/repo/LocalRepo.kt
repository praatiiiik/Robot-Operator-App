package com.example.robot_operatorapplication.repo

import com.example.robot_operatorapplication.local.AnnotationEntity


interface LocalRepo {

    //Insert Functions
    suspend fun insert(data : AnnotationEntity): Long
    suspend fun getAll() : List<AnnotationEntity>
    suspend fun getForWall(wallId: Int) : List<AnnotationEntity>

}