package com.example.robot_operatorapplication.openGS

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.max
import kotlin.math.min

/** Bridges touch gestures to camera updates with tuned sensitivities. */
class GestureController(private val camera: Camera) {
    // called from GLSurfaceView.queueEvent with dx,dy pixels and view size
    fun onDrag(dx: Float, dy: Float) {
        val rotateSpeed = 0.10f
        camera.orbitBy(-dx * rotateSpeed, -dy * rotateSpeed)
    }

    // new pan which maps pixel deltas to world units using camera distance & heuristic scaling
    fun onPan(dxPixels: Float, dyPixels: Float) {
        // Convert pixel movement → world movement
        val panScale = 0.005f * camera.distance // adjustable speed
        val dxWorld = -dxPixels * panScale      // invert for natural feel
        val dzWorld =  dyPixels * panScale      // forward/backwards

        //camera.panBy(dxWorld, dzWorld)
        // dx, dy are centroid pixel deltas from touch handler
        camera.panByScreenDelta(dxWorld, dzWorld, sensitivity = 0.0035f)

    }
}

/** Simple shader helper to compile + link program */
object ShaderHelper {
    fun loadShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            val info = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            throw RuntimeException("Shader compile failed: $info")
        }
        return shader
    }

    fun buildProgram(vs: String, fs: String): Int {
        val v = loadShader(GLES20.GL_VERTEX_SHADER, vs)
        val f = loadShader(GLES20.GL_FRAGMENT_SHADER, fs)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, v)
        GLES20.glAttachShader(program, f)
        GLES20.glLinkProgram(program)
        val linkStatus = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] != GLES20.GL_TRUE) {
            val info = GLES20.glGetProgramInfoLog(program)
            GLES20.glDeleteProgram(program)
            throw RuntimeException("Program link failed: $info")
        }
        return program
    }
}