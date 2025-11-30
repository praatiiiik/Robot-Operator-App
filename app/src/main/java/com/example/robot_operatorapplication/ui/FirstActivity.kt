package com.example.robot_operatorapplication.ui

import android.opengl.GLSurfaceView
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.robot_operatorapplication.openGS.MyGLSurfaceView
import com.example.robot_operatorapplication.ui.theme.Robot_OperatorApplicationTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue
import javax.inject.Inject

@AndroidEntryPoint
class FirstActivity : ComponentActivity() {

    val vm: MainActivityViewModel by viewModels()
    @Inject
    lateinit var myGLSurfaceView: MyGLSurfaceView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Robot_OperatorApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    OpenGLRoomComposable(myGLSurfaceView)
                }
            }
        }
    }
}


@Composable
fun OpenGLRoomComposable(myGLSurfaceView: MyGLSurfaceView) {
    AndroidView(
        factory = {
            myGLSurfaceView
        },
        modifier = Modifier.fillMaxSize()
    )
}