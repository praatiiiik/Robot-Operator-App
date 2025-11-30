package com.example.robot_operatorapplication.openGS

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.FloatBuffer
import javax.inject.Inject
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.div
import kotlin.math.max
import kotlin.unaryMinus

/** Renderer that draws a simple room with lighting and camera matrices. */


class RoomRenderer @Inject constructor(
    val camera: Camera,
    val room: RoomGeometry,
    val gestureController: GestureController
) : GLSurfaceView.Renderer {
    // camera & controller


    // shader program
    private var program = 0

    // Matrices
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    // uniform/attrib locations
    private var uMVP = 0
    private var uModel = 0
    private var uLightDir = 0
    private var uColor = 0
    private var aPosition = 0
    private var aNormal = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.92f, 0.95f, 0.98f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        // compile shaders
        program = ShaderHelper.buildProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        // get locations
        aPosition = GLES20.glGetAttribLocation(program, "aPosition")
        aNormal = GLES20.glGetAttribLocation(program, "aNormal")
        uMVP = GLES20.glGetUniformLocation(program, "uMVP")
        uModel = GLES20.glGetUniformLocation(program, "uModel")
        uLightDir = GLES20.glGetUniformLocation(program, "uLightDir")
        uColor = GLES20.glGetUniformLocation(program, "uColor")

        // init geometry
        room.init(aPosition, aNormal)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / max(1f, height.toFloat())
        Matrix.perspectiveM(projectionMatrix, 0, 60f, ratio, 0.1f, 100f)

        // Important: tell camera the projection parameters and room size so it can compute constraints
        camera.setProjection(60f, ratio)

        // if you have a RoomGeometry instance (room) with width/depth:
        camera.setRoomBounds(room.roomWidth, room.roomDepth)
    }


    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // compute view matrix from camera
        camera.computeViewMatrix(viewMatrix)

        // vpMatrix = projection * view
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        GLES20.glUseProgram(program)

        // set light direction in world space (normalized)
        val lightDir = floatArrayOf(0.3f, 0.7f, 0.6f) // coming from above-front-right
        val norm = normalize(lightDir)
        GLES20.glUniform3f(uLightDir, norm[0], norm[1], norm[2])

        // Draw floor
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 0f, 0f)
        drawMesh(room.floorBuffer, room.floorVertexCount, floatArrayOf(0.8f, 0.8f, 0.78f, 1f))

        // Draw walls (four)
        // front wall (positive z)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 0f, room.roomDepth / 2f)
        drawMesh(room.wallBufferFront, room.wallVertexCount, floatArrayOf(0.9f, 0.87f, 0.85f, 1f))

        // back wall (negative z)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 0f, -room.roomDepth / 2f)
        drawMesh(room.wallBufferBack, room.wallVertexCount, floatArrayOf(0.9f, 0.87f, 0.85f, 1f))

        // left wall (negative x)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, -room.roomWidth / 2f, 0f, 0f)
        drawMesh(room.wallBufferLeft, room.wallVertexCount, floatArrayOf(0.92f, 0.9f, 0.88f, 1f))

        // right wall (positive x)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, room.roomWidth / 2f, 0f, 0f)
        drawMesh(room.wallBufferRight, room.wallVertexCount, floatArrayOf(0.92f, 0.9f, 0.88f, 1f))
    }

    private fun drawMesh(vertexBuffer: FloatBuffer, vertexCount: Int, color: FloatArray) {
        // set model & mvp uniforms
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvpMatrix, 0)
        // set color
        GLES20.glUniform4f(uColor, color[0], color[1], color[2], color[3])

        // vertex layout: (pos.x,pos.y,pos.z, nx,ny,nz) interleaved
        val stride = 6 * 4

        vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(aPosition)
        GLES20.glVertexAttribPointer(aPosition, 3, GLES20.GL_FLOAT, false, stride, vertexBuffer)

        vertexBuffer.position(3)
        GLES20.glEnableVertexAttribArray(aNormal)
        GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, stride, vertexBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)

        GLES20.glDisableVertexAttribArray(aPosition)
        GLES20.glDisableVertexAttribArray(aNormal)
    }

    private fun normalize(v: FloatArray): FloatArray {
        val len = kotlin.math.sqrt((v[0]*v[0] + v[1]*v[1] + v[2]*v[2]).toDouble()).toFloat()
        if (len == 0f) return floatArrayOf(0f, 1f, 0f)
        return floatArrayOf(v[0]/len, v[1]/len, v[2]/len)
    }

    companion object {
        // Vertex shader: position & normal -> world space lighting
        private const val VERTEX_SHADER = """
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            uniform mat4 uMVP;
            uniform mat4 uModel;
            varying vec3 vNormal;
            varying vec3 vPosition;
            void main() {
                vNormal = normalize((uModel * vec4(aNormal, 0.0)).xyz);
                vPosition = (uModel * vec4(aPosition, 1.0)).xyz;
                gl_Position = uMVP * vec4(aPosition, 1.0);
            }
        """

        // Fragment shader: simple ambient + diffuse lighting
        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uLightDir; // normalized world space
            uniform vec4 uColor;
            varying vec3 vNormal;
            varying vec3 vPosition;
            void main() {
                // ambient
                float ambient = 0.25;
                // diffuse
                float diff = max(dot(normalize(vNormal), normalize(uLightDir)), 0.0);
                float diffuse = diff * 0.75;
                vec3 color = (ambient + diffuse) * uColor.rgb;
                gl_FragColor = vec4(color, uColor.a);
            }
        """
    }
}