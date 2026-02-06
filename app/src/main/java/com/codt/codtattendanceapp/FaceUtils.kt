package com.codt.codtattendanceapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.codt.codtattendanceapp.EmployeeFace
import com.codt.codtattendanceapp.SupabaseClient
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.*
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.sqrt

object FaceUtils {

    private const val INPUT_SIZE = 112
    private const val EMBEDDING_SIZE = 192
    private const val THRESHOLD = 0.55f

    // ---------- Load TFLite Model ----------
    fun loadModel(context: Context): Interpreter {
        val fd = context.assets.openFd("mobile_facenet.tflite")
        val input = FileInputStream(fd.fileDescriptor)
        val channel = input.channel
        val buffer = channel.map(
            FileChannel.MapMode.READ_ONLY,
            fd.startOffset,
            fd.declaredLength
        )
        return Interpreter(buffer)
    }

    // ---------- Get Face Embedding ----------
    fun getEmbedding(interpreter: Interpreter, bitmap: Bitmap): FloatArray {
        val resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)

        val inputBuffer =
            ByteBuffer.allocateDirect(1 * INPUT_SIZE * INPUT_SIZE * 3 * 4)
        inputBuffer.order(ByteOrder.nativeOrder())

        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val px = resized.getPixel(x, y)
                inputBuffer.putFloat(((px shr 16 and 0xFF) - 127.5f) / 128f)
                inputBuffer.putFloat(((px shr 8 and 0xFF) - 127.5f) / 128f)
                inputBuffer.putFloat(((px and 0xFF) - 127.5f) / 128f)
            }
        }

        val output = Array(1) { FloatArray(EMBEDDING_SIZE) }
        interpreter.run(inputBuffer, output)
        return output[0]
    }



    // ---------- Match Face With Supabase ----------
    suspend fun matchFace(
        context: Context,
        interpreter: Interpreter,
        liveEmbedding: FloatArray
    ): Int? = withContext(Dispatchers.IO) {

        val detector = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .build()
        )

        val employees = SupabaseClient.client.postgrest
            .from("employee")
            .select(Columns.list("employee_id, profile_image_url"))
            .decodeList<EmployeeFace>()

        for (emp in employees) {

            val imageUrl = emp.profile_image_url ?: continue
            val savedBitmap = downloadImage(imageUrl) ?: continue

            val unMirroredSaved = unMirror(savedBitmap)

            val croppedSaved = detectAndCropFace(detector, unMirroredSaved)
                ?: detectAndCropFace(detector, savedBitmap)
                ?: continue

            //val croppedSaved = detectAndCropFace(detector, savedBitmap) ?: continue
            //val savedEmbedding = getEmbedding(interpreter, croppedSaved)
            val savedEmbedding = normalize(
                getEmbedding(interpreter, croppedSaved)
            )
            val score = cosineSimilarity(liveEmbedding, savedEmbedding)
            Log.e("FaceMatch", "Emp ${emp.employee_id} score=$score $THRESHOLD ${score >= THRESHOLD}",)

            if (score >= THRESHOLD) {
                return@withContext emp.employee_id
            }
        }
        null
    }

    // ---------- Detect & Crop Face ----------
    suspend fun detectAndCropFace(
        detector: FaceDetector,
        bitmap: Bitmap
    ): Bitmap? = withContext(Dispatchers.IO) {

        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val faces = detector.process(image).await()

            if (faces.isEmpty()) return@withContext null

            val box = faces[0].boundingBox

            Bitmap.createBitmap(
                bitmap,
                box.left.coerceAtLeast(0),
                box.top.coerceAtLeast(0),
                box.width().coerceAtMost(bitmap.width - box.left),
                box.height().coerceAtMost(bitmap.height - box.top)
            )
        } catch (e: Exception) {
            null
        }
    }


    private fun downloadImage(url: String): Bitmap? =
        try { BitmapFactory.decodeStream(URL(url).openStream()) }
        catch (e: Exception) { null }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        var dot = 0f
        var magA = 0f
        var magB = 0f

        for (i in a.indices) {
            dot += a[i] * b[i]
            magA += a[i] * a[i]
            magB += b[i] * b[i]
        }
        return dot / (sqrt(magA) * sqrt(magB))
    }
    fun unMirror(bitmap: Bitmap): Bitmap {
        val matrix = android.graphics.Matrix()
        matrix.preScale(-1f, 1f)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, false)
    }
    fun normalize(embedding: FloatArray): FloatArray {
        var sum = 0f
        for (v in embedding) sum += v * v
        val norm = kotlin.math.sqrt(sum)
        return embedding.map { it / norm }.toFloatArray()
    }


}
