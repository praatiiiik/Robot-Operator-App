**3D Room Annotation System – Android (OpenGL ES + Compose + Hilt + Room)**

This project implements an interactive 3D Room Viewer using OpenGL ES 2.0 in Android, along with a complete annotation system that allows users to mark rectangular areas on room walls.
It uses a modern Android tech stack — Kotlin, Jetpack Compose, Hilt, and Room — to maintain clean architecture and smooth performance.

#Video: https://drive.google.com/file/d/1fQlPkKGnq-1BWEIYVZnoCmi4uGb6yy1q/view?usp=drive_link

This README includes setup instructions, architecture decisions, library usage, and limitations, as required for assignment submission.

**🚀 Features**

3D Room Rendering using OpenGL ES 2.0

Camera Controls

Orbit Rotation

Pinch Zoom

Horizontal Pan

Modern UI

Fully implemented with Jetpack Compose

Minimal, clean interface

Dependency Injection with Hilt

Local Persistence with Room

Clean Architecture: UI → ViewModel → Repository → Room/OpenGL

**🛠️ Tech Stack & Libraries**
**Programming Languages**

Kotlin (Primary)

Java (for selected OpenGL utility classes)

**Frameworks & Components**
Component	Purpose
OpenGL ES 2.0	Custom 3D rendering + shaders
GLSurfaceView	Rendering surface for OpenGL
Jetpack Compose	UI layer
Hilt (Dagger)	Dependency injection
Room Database	Storing annotations
ViewModel + StateFlow	State management
GestureDetector + ScaleGestureDetector	Touch, drag, pan, zoom
