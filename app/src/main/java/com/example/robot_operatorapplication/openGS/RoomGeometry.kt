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

class RoomGeometry {
    // room dimensions (world units)
    val roomWidth = 6f
    val roomDepth = 8f
    val wallHeight = 2.8f

    // buffers and vertex counts for floor and walls
    lateinit var floorBuffer: FloatBuffer
    var floorVertexCount = 0

    lateinit var wallBufferFront: FloatBuffer
    lateinit var wallBufferBack: FloatBuffer
    lateinit var wallBufferLeft: FloatBuffer
    lateinit var wallBufferRight: FloatBuffer
    var wallVertexCount = 0

    fun init(aPositionHandle: Int, aNormalHandle: Int) {
        // Floor: build two triangles centered at origin (y = 0)
        val hw = roomWidth / 2f
        val hd = roomDepth / 2f
        // vertices in CCW, two triangles: (x,z)
        val floorVerts = floatArrayOf(
            // Triangle 1
            -hw, 0f, -hd, 0f, 1f, 0f,
            hw, 0f, -hd, 0f, 1f, 0f,
            -hw, 0f,  hd, 0f, 1f, 0f,
            // Triangle 2
            hw, 0f, -hd, 0f, 1f, 0f,
            hw, 0f,  hd, 0f, 1f, 0f,
            -hw, 0f,  hd, 0f, 1f, 0f
        )
        floorVertexCount = floorVerts.size / 6
        floorBuffer = ByteBuffer.allocateDirect(floorVerts.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        floorBuffer.put(floorVerts).position(0)

        // Walls: build each wall as two triangles (vertical), normals pointing inward (so light works)
        // front wall (z = +hd) facing -z (normal 0,0,-1)
        val front = buildWall(-hw, hw, 0f, wallHeight, hd, 0f, 0f, -1f)
        wallBufferFront = front
        // back wall (z = -hd) facing +z
        val back = buildWall(-hw, hw, 0f, wallHeight, -hd, 0f, 0f, 1f)
        wallBufferBack = back
        // left wall (x = -hw) facing +x
        val left = buildWall(-hd, hd, 0f, wallHeight, -hw, 1f, 0f, 0f, leftWall = true)
        wallBufferLeft = left
        // right wall (x = +hw) facing -x
        val right = buildWall(-hd, hd, 0f, wallHeight, hw, -1f, 0f, 0f, leftWall = true)
        wallBufferRight = right

        wallVertexCount = front.capacity() / (6)
    }

    /** Helper to construct wall vertex buffer.
     * If leftWall==true: parameters interpreted for x constant walls (swap axes)
     * For simplicity we pack vertices for two triangles.
     */
    private fun buildWall(minA: Float, maxA: Float, y0: Float, y1: Float, constCoord: Float, nx: Float, ny: Float, nz: Float, leftWall: Boolean = false): FloatBuffer {
        // If leftWall=true, treat 'a' as z range and constCoord as x
        val v = if (!leftWall) {
            // wall perpendicular to z axis, constCoord = z, varying x from minA..maxA
            floatArrayOf(
                // triangle 1
                minA, y0, constCoord, nx, ny, nz,
                maxA, y0, constCoord, nx, ny, nz,
                minA, y1, constCoord, nx, ny, nz,
                // triangle 2
                maxA, y0, constCoord, nx, ny, nz,
                maxA, y1, constCoord, nx, ny, nz,
                minA, y1, constCoord, nx, ny, nz
            )
        } else {
            // wall perpendicular to x axis, constCoord = x, varying z from minA..maxA
            floatArrayOf(
                // triangle 1
                constCoord, y0, minA, nx, ny, nz,
                constCoord, y0, maxA, nx, ny, nz,
                constCoord, y1, minA, nx, ny, nz,
                // triangle 2
                constCoord, y0, maxA, nx, ny, nz,
                constCoord, y1, maxA, nx, ny, nz,
                constCoord, y1, minA, nx, ny, nz
            )
        }
        val fb = ByteBuffer.allocateDirect(v.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        fb.put(v).position(0)
        return fb
    }
}