package com.app.lockit.smartlock.utils

import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutionException

object IntruderManager {
    private const val TAG = "IntruderManager"
    private const val FOLDER_NAME = "intruders"

    @JvmStatic
    fun takeSelfie(context: Context, lifecycleOwner: LifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, imageCapture)
                        val folder = File(context.filesDir, FOLDER_NAME)
                        if (!folder.exists()) {
                            folder.mkdirs()
                        }
                        val timeStamp =
                            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                        val file = File(folder, "intruder_$timeStamp.jpg")
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                        imageCapture.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    Log.d(TAG, "Intruder selfie saved: ${file.absolutePath}")
                                    cameraProvider.unbindAll()
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    Log.e(TAG, "Photo capture failed: ${exception.message}", exception)
                                    cameraProvider.unbindAll()
                                }
                            }
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Use case binding failed", e)
                    }
                } catch (e: ExecutionException) {
                    Log.e(TAG, "CameraProvider initialization failed", e)
                } catch (e: InterruptedException) {
                    Log.e(TAG, "CameraProvider initialization failed", e)
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    @JvmStatic
    fun getIntruderLogs(context: Context): Array<File> {
        val folder = File(context.filesDir, FOLDER_NAME)
        if (folder.exists()) {
            return folder.listFiles { _, name -> name.endsWith(".jpg") } ?: emptyArray()
        }
        return emptyArray()
    }

    @JvmStatic
    fun deleteLog(file: File) {
        if (file.exists()) {
            file.delete()
        }
    }
}
