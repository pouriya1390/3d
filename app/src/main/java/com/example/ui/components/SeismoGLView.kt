package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.EarthLayerId
import com.example.engine.EarthSceneState
import com.example.engine.SeismoGLRenderer
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.WarningAmber

fun supportsOpenGlEs2(context: Context): Boolean {
    return try {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = am?.deviceConfigurationInfo ?: return true
        info.reqGlEsVersion >= 0x20000
    } catch (_: Throwable) {
        true
    }
}

/**
 * Interactive 3D OpenGL ES 2.0 viewport wrapper for Jetpack Compose.
 * Supports free orbital drag, pinch-to-zoom, tap ray-casting for Earth layer selection,
 * lifecycle-safe pause/resume, and a clear Persian fallback message if GL ES 2.0 is unavailable.
 */
@Composable
fun SeismoGLView(
    sceneState: EarthSceneState,
    onLayerTapped: (EarthLayerId) -> Unit = {},
    interactive: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val hasGlEs2 = remember(context) { supportsOpenGlEs2(context) }

    if (!hasGlEs2) {
        TechnicalPanel(
            modifier = modifier.padding(16.dp).testTag("gl_fallback_panel"),
            borderColor = WarningAmber.copy(alpha = 0.5f),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = "هشدار گرافیک سه‌بعدی",
                    tint = WarningAmber,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "موتور گرافیک سه‌بعدی (OpenGL ES 2.0) روی این دستگاه در دسترس نیست.",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "سایر بخش‌های علمی مانند آزمایشگاه لرزه‌نگار، دانشنامه و مأموریت‌ها همچنان فعال هستند.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    val renderer = remember { SeismoGLRenderer(onLayerTapped = onLayerTapped) }
    val glSurfaceView = remember(context) {
        object : GLSurfaceView(context) {
            private var prevX = 0f
            private var prevY = 0f
            private var isScaling = false

            private val scaleDetector = ScaleGestureDetector(
                context,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                        isScaling = true
                        return true
                    }

                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        if (interactive) {
                            renderer.zoomBy(detector.scaleFactor)
                        }
                        return true
                    }

                    override fun onScaleEnd(detector: ScaleGestureDetector) {
                        isScaling = false
                    }
                },
            )

            private val tapDetector = GestureDetector(
                context,
                object : GestureDetector.SimpleOnGestureListener() {
                    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                        if (interactive) {
                            queueEvent { renderer.handleTap(e.x, e.y) }
                        }
                        return true
                    }
                },
            )

            override fun onTouchEvent(event: MotionEvent): Boolean {
                if (!interactive) return false
                parent?.requestDisallowInterceptTouchEvent(true)
                scaleDetector.onTouchEvent(event)
                tapDetector.onTouchEvent(event)

                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        prevX = event.x
                        prevY = event.y
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (!isScaling && event.pointerCount == 1) {
                            val dx = event.x - prevX
                            val dy = event.y - prevY
                            // Invert X drag slightly so orbiting feels natural in right-handed space
                            renderer.rotateBy(-dx, dy)
                        }
                        prevX = event.x
                        prevY = event.y
                    }
                    MotionEvent.ACTION_UP -> {
                        performClick()
                        parent?.requestDisallowInterceptTouchEvent(false)
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        parent?.requestDisallowInterceptTouchEvent(false)
                    }
                }
                return true
            }

            override fun performClick(): Boolean {
                super.performClick()
                return true
            }
        }.apply {
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            preserveEGLContextOnPause = true
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
            contentDescription = "نمای سه‌بعدی تعاملی زمین در SEISMO 3D"
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glSurfaceView.onResume()
                Lifecycle.Event.ON_PAUSE -> glSurfaceView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glSurfaceView.onPause()
        }
    }

    AndroidView(
        factory = { glSurfaceView },
        update = {
            renderer.sceneState = sceneState
        },
        modifier = modifier.testTag("seismo_3d_viewport"),
    )
}
