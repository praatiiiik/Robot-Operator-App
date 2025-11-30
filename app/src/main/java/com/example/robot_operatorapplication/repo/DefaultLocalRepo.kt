package com.example.robot_operatorapplication.repo

import android.content.Context
import com.example.robot_operatorapplication.local.AnnotationDao
import com.example.robot_operatorapplication.local.AnnotationEntity
import javax.inject.Inject

class DefaultLocalRepo @Inject constructor(
    private val dao: AnnotationDao,
    val context: Context
) : LocalRepo {

    override suspend fun insert(a: AnnotationEntity) = dao.insert(a)
    override suspend fun getAll() = dao.getAll()
    override suspend fun getForWall(wallId: Int) = dao.getForWall(wallId)

}