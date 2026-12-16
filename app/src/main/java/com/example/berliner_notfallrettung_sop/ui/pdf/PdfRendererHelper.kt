package com.example.berliner_notfallrettung_sop.ui.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.PointerInputScope
import java.io.File
import java.io.FileOutputStream

object PdfRendererHelper {
    fun loadPdfFile(context: Context): File? {
        val file = File(context.cacheDir, "sop_2026.pdf")
        if (file.exists() && (file.length() > 0)) return file
        return try {
            val assetStream = try {
                context.assets.open("Medizinische_Handlungsanweisungen_Berliner_Notfallrettung_2026.pdf")
            } catch (_: Exception) {
                context.classLoader.getResourceAsStream("Medizinische_Handlungsanweisungen_Berliner_Notfallrettung_2026.pdf")
            }
            if (assetStream == null) return null
            assetStream.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            file
        } catch (_: Exception) {
            null
        }
    }

    fun renderPdfPage(pdfFile: File, pageIndex: Int, densityMultiplier: Float = 3.0f): Bitmap? {
        return try {
            val descriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(descriptor)
            if ((pageIndex < 0) || (pageIndex >= renderer.pageCount)) {
                renderer.close()
                descriptor.close()
                return null
            }
            val page = renderer.openPage(pageIndex)
            val width = (page.width * densityMultiplier).toInt()
            val height = (page.height * densityMultiplier).toInt()
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            renderer.close()
            descriptor.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

suspend fun PointerInputScope.detectPinchZoomOnly(
    onZoom: (zoomChange: Float) -> Unit,
) {
    awaitEachGesture {
        var zoom = 1f
        var pastTouchSlop = false
        val touchSlop = viewConfiguration.touchSlop

        awaitFirstDown(requireUnconsumed = false)
        do {
            val event = awaitPointerEvent()
            val canceled = event.changes.any { it.isConsumed }
            if (!canceled) {
                val zoomChange = event.calculateZoom()
                if (!pastTouchSlop) {
                    zoom *= zoomChange
                    val centroidSize = event.calculateCentroidSize()
                    val zoomMotion = kotlin.math.abs(1f - zoom) * centroidSize
                    if (zoomMotion > touchSlop) {
                        pastTouchSlop = true
                    }
                }
                if (pastTouchSlop && (zoomChange != 1f)) {
                    onZoom(zoomChange)
                    event.changes.forEach { it.consume() }
                }
            }
        } while (!canceled && event.changes.any { it.pressed })
    }
}
