package com.example.robot_operatorapplication.openGS


import android.util.Log
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/** Basic camera supporting orbit (azimuth/elevation), pan (translate center), zoom (distance) */
// Camera.kt replacement (paste into same file or replace existing Camera class)
class Camera {
    // orbit & target
    private var azimuth = 20f
    private var elevation = 20f
    var distance = 10f
        private set

    // world target (center of orbit)
    private var centerX = 0f
    private var centerY = 0f
    private var centerZ = 0f

    // constraints (set by renderer based on room + projection)
    private var minDistance = 2f
    private var maxDistance = 80f
    private var roomHalfWidth = 3f
    private var roomHalfDepth = 4f
    private var safeMargin = 1.05f // 5% extra space

    // projection parameters (updated by renderer)
    private var fovYDeg = 60f
    private var aspect = 1f

    // keep previous offsets in camera or controller
    private var smoothCenterX = centerX
    private var smoothCenterZ = centerZ

    // set projection params so camera can compute fit constraints
    fun setProjection(fovYDegrees: Float, aspectRatio: Float) {
        fovYDeg = fovYDegrees
        aspect = aspectRatio
        recomputeDistanceLimits()
    }

    // set room bounds (width, depth) so camera can clamp center/pan
    fun setRoomBounds(roomWidth: Float, roomDepth: Float) {
        roomHalfWidth = roomWidth / 2f
        roomHalfDepth = roomDepth / 2f
        recomputeDistanceLimits()

    }

    // compute conservative minDistance so bounding sphere of room fits in frustum
    private fun recomputeDistanceLimits() {
        // compute bounding sphere radius for the room box (approx)
        // we use center at target, radius = sqrt((w/2)^2 + (h/2)^2 + (d/2)^2)
        // approx room height as same as width for safety or pass wall height if you have it
        val halfW = roomHalfWidth
        val halfD = roomHalfDepth
        val halfH = max(halfW, halfD) // conservative height guess (or set real wallHeight)
        val R = kotlin.math.sqrt(halfW*halfW + halfH*halfH + halfD*halfD)

        // convert fov to radians
        val theta = Math.toRadians((fovYDeg / 2.0)).toFloat()
        // conservative min distance to fit the sphere: d >= R / sin(theta)
        // if theta is tiny, avoid divide-by-zero
        val denom = kotlin.math.sin(theta).coerceAtLeast(1e-4f)
        val computedMin = (R / denom) * safeMargin

        // also compute a more lenient alternative using tan if you prefer:
        // val computedMinTan = (R / kotlin.math.tan(theta)) * safeMargin

        minDistance = computedMin.coerceAtLeast(0.5f)
        // limit maxDistance relative to scene
        maxDistance = (minDistance * 12f).coerceAtLeast(minDistance + 10f)
        // clamp current distance
        distance = distance.coerceIn(minDistance, maxDistance)
    }

    // call when user zooms
    fun zoomBy(scaleFactor: Float) {
        // scaleFactor > 1 -> zoom in
        val newDist = (distance / scaleFactor).coerceIn(minDistance, maxDistance)
        distance = newDist
        // optionally enforce pan limits because footprint changes with distance

    }

    // orbit rotation
    fun orbitBy(deltaAz: Float, deltaEl: Float) {
        azimuth = (azimuth + deltaAz) % 360f
        elevation = (elevation + deltaEl).coerceIn(-60f, 60f) // tighter clamp to avoid seeing beyond walls
    }

    // pan target; dx/dz are in screen pixels from gesture — map to world units externally or inside
    fun panBy(dxWorld: Float, dzWorld: Float) {
        Log.d("test", "panBy: $dxWorld, $dzWorld")
        // Move the orbit target AND the camera eye together
        centerX += dxWorld
        centerZ += dzWorld

        // Optional: clamp inside room so camera doesn't go outside
        val maxX = roomHalfWidth - 0.2f
        val minX = -maxX
        val maxZ = roomHalfDepth - 0.2f
        val minZ = -maxZ

        centerX = centerX.coerceIn(minX, maxX)
        centerZ = centerZ.coerceIn(minZ, maxZ)
        val alpha = 0.2f // 0..1 smaller = smoother but more lag
        smoothCenterX = smoothCenterX * (1 - alpha) + centerX * alpha
        smoothCenterZ = smoothCenterZ * (1 - alpha) + centerZ * alpha
    }

    /** Replace / add this method in your Camera class.
     *  dxPixels, dyPixels are the finger movement in screen pixels.
     *  sensitivity controls how many world units per pixel at distance=1.0 (tune it).
     *  allowVertical controls whether dragging vertically also lifts/lowers the target (centerY).
     */
    // smoothing state
    private var targetCenterX = 0f
    private var targetCenterY = 0f
    private var targetCenterZ = 0f

    // smoothing strength: fraction of remaining distance applied each frame (0..1).
// bigger => faster (less smooth). Try 0.12 - 0.2 for responsive but smooth.
    private var panSmoothingAlpha = 0.14f

    fun panByScreenDelta(dxPixels: Float, dyPixels: Float, sensitivity: Float = 0.0035f) {
        val radAz = Math.toRadians(azimuth.toDouble()).toFloat()
        val rightX = cos(radAz)
        val rightZ = sin(radAz)
        val forwardX = sin(radAz)
        val forwardZ = cos(radAz)
        val scale = sensitivity * distance
        val signX = 1f
        val signY = 1f

        val offsetX = (dxPixels * signX) * scale * rightX + (dyPixels * signY) * scale * forwardX
        val offsetZ = (dxPixels * signX) * scale * rightZ + (dyPixels * signY) * scale * forwardZ

        // update *target* center (not immediate center)
        targetCenterX += offsetX
        targetCenterZ += offsetZ

        // clamp target inside room bounds
        val maxX = roomHalfWidth - 0.04f
        val minX = -maxX
        val maxZ = roomHalfDepth - 0.04f
        val minZ = -maxZ
        targetCenterX = targetCenterX.coerceIn(minX, maxX)
        targetCenterZ = targetCenterZ.coerceIn(minZ, maxZ)
    }
    fun computeViewMatrix(outView: FloatArray) {
        // Smooth the actual center toward the target
        centerX += (targetCenterX - centerX) * panSmoothingAlpha
        centerY += (targetCenterY - centerY) * panSmoothingAlpha
        centerZ += (targetCenterZ - centerZ) * panSmoothingAlpha

        // enforce distance limits as before
        distance = distance.coerceIn(minDistance, maxDistance)

        val radAz = Math.toRadians(azimuth.toDouble()).toFloat()
        val radEl = Math.toRadians(elevation.toDouble()).toFloat()
        val ex = centerX + distance * kotlin.math.cos(radEl) * kotlin.math.sin(radAz)
        val ey = centerY + distance * kotlin.math.sin(radEl)
        val ez = centerZ + distance * kotlin.math.cos(radEl) * kotlin.math.cos(radAz)
        android.opengl.Matrix.setLookAtM(outView, 0, ex, ey, ez, centerX, centerY, centerZ, 0f, 1f, 0f)
    }



    // optional getter for debugging
    fun getCenter(): FloatArray = floatArrayOf(centerX, centerY, centerZ)
}
