@file:OptIn(androidx.camera.core.ExperimentalGetImage::class)

package com.codt.codtattendanceapp

import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.*
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors
import kotlin.math.sqrt

class FaceActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var interpreter: Interpreter

    private var isProcessing = false
    private var isLoggedIn = false
    private var employeeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        previewView = findViewById(R.id.ivcamera)
        employeeId = intent.getIntExtra("employee_id", -1)

        loadTFLiteModel()
        startCamera()
    }

    override fun onDestroy() {
        super.onDestroy()
        interpreter.close()
    }

    private fun loadTFLiteModel() {
        val buffer = loadModelFile("facenet.tflite")
        interpreter = Interpreter(buffer, Interpreter.Options().apply { setNumThreads(4) })
    }

    private fun loadModelFile(modelName: String): ByteBuffer {
        val afd = assets.openFd(modelName)
        val input = afd.createInputStream()
        val channel = input.channel
        return channel.map(java.nio.channels.FileChannel.MapMode.READ_ONLY, afd.startOffset, afd.declaredLength)
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)

        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val analyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(Executors.newSingleThreadExecutor(), FaceAnalyzer())
                }

            provider.unbindAll()
            provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analyzer)
        }, ContextCompat.getMainExecutor(this))
    }

    // ---------------- FACE ANALYZER ----------------

    inner class FaceAnalyzer : ImageAnalysis.Analyzer {
        private val detector = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setMinFaceSize(0.15f)
                .enableTracking()
                .build()
        )

        @androidx.annotation.OptIn(ExperimentalGetImage::class)
        override fun analyze(imageProxy: ImageProxy) {
            if (isProcessing || isLoggedIn) {
                imageProxy.close()
                return
            }

            val mediaImage = imageProxy.image
            if (mediaImage == null) {
                imageProxy.close()
                return
            }

            val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            detector.process(inputImage)
                .addOnSuccessListener { faces ->
                    if (faces.isNotEmpty()) {
                        isProcessing = true
                        lifecycleScope.launch(Dispatchers.Default) {
                            processFace(imageProxy, faces[0])
                        }
                    } else {
                        imageProxy.close()
                    }
                }
                .addOnFailureListener {
                    Log.e("FACE", "Detection failed", it)
                    imageProxy.close()
                }
        }
    }

    // ---------------- PROCESS FACE ----------------

    private suspend fun processFace(imageProxy: ImageProxy, face: Face) {
        try {
            val bitmap = imageProxy.toBitmap()
            val faceBitmap = cropFace(bitmap, face)

            if (faceBitmap.width <= 1 || faceBitmap.height <= 1) {
                Log.e("FACE", "Face too small")
                return
            }

            val embedding = l2Normalize(getFaceEmbedding(faceBitmap))
            val found = matchFaceWithDatabase(embedding)
            if (found) isLoggedIn = true
            Log.e("FACE", "Face bitmap size: ${faceBitmap.width} x ${faceBitmap.height}")


        } catch (e: Exception) {
            Log.e("FACE", "Process error", e)
        } finally {
            imageProxy.close()
            isProcessing = false
        }
    }

    // ---------------- FACE EMBEDDING ----------------

    private fun getFaceEmbedding(bitmap: Bitmap): FloatArray {
        val inputBuffer = preprocessImageByteBuffer(bitmap)
        val outputBuffer = ByteBuffer.allocateDirect(1 * 512 * 4).order(ByteOrder.nativeOrder())
        interpreter.run(inputBuffer, outputBuffer)
        val embedding = FloatArray(512)
        outputBuffer.rewind()
        outputBuffer.asFloatBuffer().get(embedding)
        return embedding
    }

    private fun preprocessImageByteBuffer(bitmap: Bitmap): ByteBuffer {
        val inputSize = 160
        val resized = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val buffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4).order(ByteOrder.nativeOrder())

        for (y in 0 until inputSize) {
            for (x in 0 until inputSize) {
                val p = resized.getPixel(x, y)
                buffer.putFloat(((p shr 16 and 0xFF) - 127.5f) / 128f)
                buffer.putFloat(((p shr 8 and 0xFF) - 127.5f) / 128f)
                buffer.putFloat(((p and 0xFF) - 127.5f) / 128f)
            }
        }

        buffer.rewind()
        return buffer
    }

    private suspend fun matchFaceWithDatabase(liveEmbedding: FloatArray): Boolean {
        val employees = SupabaseClient.client.postgrest
            .from("employee")
            .select(Columns.list("employee_id", "face_embedding"))
            .decodeList<EmployeeDetails>()

        Log.d("FACE", "Employees fetched: ${employees.size}")

        for (emp in employees) {
            if (emp.face_embedding.isNullOrBlank()) continue

            val dbEmbedding = stringToFloatArray(emp.face_embedding)?.let { l2Normalize(it) } ?: continue
            val distance = cosineDistance(liveEmbedding, dbEmbedding)
            Log.d("FACE", "Distance to ${emp.employee_id}: $distance")

            if (distance < 0.6f) { // Adjust threshold if needed
                withContext(Dispatchers.Main) {
                    isLoggedIn = true
                    loginSuccess(emp.employee_id)
                }
                return true
            }
        }

        return false
    }

    private fun stringToFloatArray(s: String): FloatArray? {
        return try {
            s.removePrefix("[").removeSuffix("]").split(",").map { it.trim().toFloat() }.toFloatArray()
        } catch (e: Exception) {
            null
        }
    }

    private fun cosineDistance(a: FloatArray, b: FloatArray): Float {
        var dot = 0f
        var na = 0f
        var nb = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            na += a[i] * a[i]
            nb += b[i] * b[i]
        }
        return 1f - (dot / (sqrt(na) * sqrt(nb)))
    }

    private fun l2Normalize(e: FloatArray): FloatArray {
        var sum = 0f
        for (v in e) sum += v * v
        val norm = sqrt(sum)
        if (norm == 0f) return e
        return e.map { it / norm }.toFloatArray()
    }

    private fun cropFace(bitmap: Bitmap, face: Face): Bitmap {
        val box = face.boundingBox

        // Clamp coordinates to bitmap
        var left = box.left.coerceAtLeast(0)
        var top = box.top.coerceAtLeast(0)
        var right = box.right.coerceAtMost(bitmap.width)
        var bottom = box.bottom.coerceAtMost(bitmap.height)

        val width = right - left
        val height = bottom - top

        // Use the smaller side to make a square inside the face box
        val size = minOf(width, height)

        right = (left + size).coerceAtMost(bitmap.width)
        bottom = (top + size).coerceAtMost(bitmap.height)

        val finalWidth = right - left
        val finalHeight = bottom - top

        if (finalWidth <= 0 || finalHeight <= 0) {
            Log.e("FACE", "Invalid crop: ${finalWidth}x${finalHeight}")
            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        }

        val cropped = Bitmap.createBitmap(bitmap, left, top, finalWidth, finalHeight)
        Log.d("FACE", "Cropped Face bitmap size: ${cropped.width}x${cropped.height}")
        return cropped
    }





    private fun ImageProxy.toBitmap(): Bitmap {
        val yBuffer = planes[0].buffer
        val uBuffer = planes[1].buffer
        val vBuffer = planes[2].buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val nv21 = ByteArray(ySize + uSize + vSize)
        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        val yuv = YuvImage(nv21, ImageFormat.NV21, width, height, null)
        val out = ByteArrayOutputStream()
        yuv.compressToJpeg(Rect(0, 0, width, height), 100, out)
        var bitmap = BitmapFactory.decodeByteArray(out.toByteArray(), 0, out.size())

        val matrix = Matrix()
        matrix.postRotate(imageInfo.rotationDegrees.toFloat())
        bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

        return bitmap
    }


    private fun loginSuccess(empId: Int) {
        Toast.makeText(this, "Face Login Success", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, CheckInActivity::class.java).putExtra("employee_id", empId))
        finish()
    }
}
