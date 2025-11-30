package com.example.robot_operatorapplication.openGS

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject
import kotlin.math.abs

/** GLSurfaceView wrapper with gesture handling.
 *  It queues camera updates to the renderer via queueEvent (GL thread safe).
 */
class MyGLSurfaceView @Inject constructor(
    @ActivityContext context: Context,
    private val renderer: RoomRenderer,
    private val camera: Camera               // same Camera instance from Hilt
) : GLSurfaceView(context) {
    private val scaleDetector: ScaleGestureDetector
    private var previousX = 0f
    private var previousY = 0f

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
        // pinch detector
        scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val factor = detector.scaleFactor
                queueEvent {
                    renderer.camera.zoomBy(factor)
                }
                return true
            }
        })
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
    }

    private var prevCentroidX = 0f
    private var prevCentroidY = 0f
    private var prevPointerCount = 0
    private val touchSlop = android.view.ViewConfiguration.get(context).scaledTouchSlop

    private fun computeCentroid(event: MotionEvent): Pair<Float,Float> {
        var sumX = 0f
        var sumY = 0f
        val count = event.pointerCount.coerceAtLeast(1)
        for (i in 0 until count) {
            sumX += event.getX(i)
            sumY += event.getY(i)
        }
        return Pair(sumX / count, sumY / count)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // keep scale detector for pinch/zoom
        scaleDetector.onTouchEvent(event)

        val (cx, cy) = computeCentroid(event)
        val pointers = event.pointerCount

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                prevCentroidX = cx
                prevCentroidY = cy
                prevPointerCount = pointers
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = cx - prevCentroidX
                val dy = cy - prevCentroidY

                // ignore tiny jitter
                if (!scaleDetector.isInProgress && (abs(dx) >= touchSlop || abs(dy) >= touchSlop)) {
                    if (pointers >= 2) {
                        // multi-finger -> PAN (centroid pixel delta)
                        queueEvent { renderer.gestureController.onPan(dx, dy) }
                    } else {
                        // single-finger -> ROTATE
                        queueEvent { renderer.gestureController.onDrag(dx, dy) }
                    }
                }
                prevCentroidX = cx
                prevCentroidY = cy
                prevPointerCount = pointers
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                // reset to avoid jumps when fingers lift
                prevCentroidX = cx
                prevCentroidY = cy
                prevPointerCount = pointers
            }
        }
        return true
    }
}
