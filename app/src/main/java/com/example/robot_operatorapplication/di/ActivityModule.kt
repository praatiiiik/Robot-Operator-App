package com.example.robot_operatorapplication.di

import android.content.Context
import android.opengl.GLSurfaceView
import com.example.robot_operatorapplication.openGS.Camera
import com.example.robot_operatorapplication.openGS.GestureController
import com.example.robot_operatorapplication.openGS.MyGLSurfaceView
import com.example.robot_operatorapplication.openGS.RoomGeometry
import com.example.robot_operatorapplication.openGS.RoomRenderer
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.scopes.ActivityScoped

@Module
@InstallIn(ActivityComponent::class)
object GlSurfaceModule {

    @Provides
    @ActivityScoped
    fun provideMyGLSurfaceView(@ActivityContext context: Context, roomRender: RoomRenderer, camera: Camera
    ): MyGLSurfaceView {
        return MyGLSurfaceView(context,roomRender,camera).apply {
            // configure default render mode or other defaults here
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }
}

@Module
@InstallIn(ActivityComponent::class)
object CameraModule {
    @Provides
    @ActivityScoped
    fun provideCamera(): Camera = Camera()
}


@EntryPoint
@InstallIn(ActivityComponent::class)
interface CameraEntryPoint {
    fun camera(): Camera
}

@Module
@InstallIn(ActivityComponent::class)
object RenderModule {
    @Provides
    @ActivityScoped
    fun provideRoomRenderer(camera: Camera, roomGeometry: RoomGeometry, gestureController: GestureController): RoomRenderer {
        return RoomRenderer(camera, roomGeometry, gestureController)
    }
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface RoomRendererEntryPoint {
    fun roomRender(): RoomRenderer
}

@Module
@InstallIn(ActivityComponent::class)
object RoomGeometryModule {
    @Provides
    @ActivityScoped
    fun provideRoomGeometry(): RoomGeometry {
        return RoomGeometry()
    }
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface RoomGeometryEntryPoint {
    fun roomGeometry(): RoomGeometry
}

@Module
@InstallIn(ActivityComponent::class)
object GestureControllerModule {
    @Provides
    @ActivityScoped
    fun provideGestureController(camera: Camera): GestureController {
        return GestureController(camera)
    }
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface GestureControllerEntryPoint {
    fun gestureController(): GestureController
}