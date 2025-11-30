package com.example.robot_operatorapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.robot_operatorapplication.local.AnnotationEntity
import com.example.robot_operatorapplication.repo.LocalRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(private val localRepo: LocalRepo) : ViewModel() {

    private val _annotations = MutableStateFlow<List<AnnotationEntity>>(emptyList())
    val annotations: StateFlow<List<AnnotationEntity>> = _annotations

    init {
        viewModelScope.launch { _annotations.value = localRepo.getAll() }
    }

    fun saveAnnotation(a: AnnotationEntity) {
        viewModelScope.launch {
            localRepo.insert(a)
            _annotations.value = localRepo.getAll()
        }
    }

}