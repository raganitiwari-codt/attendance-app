//package com.codt.codtattendanceapp
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.graphics.Rect
//import com.google.android.gms.tasks.Tasks
//import com.google.mlkit.vision.common.InputImage
//import com.google.mlkit.vision.face.*
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.withContext
//import org.tensorflow.lite.Interpreter
//import java.nio.ByteBuffer
//import java.nio.ByteOrder
//import kotlin.math.sqrt
//
//class FaceMatcher(context: Context) {
//
//    private val interpreter: Interpreter
//    private val faceDetector: FaceDetector
//
//    init {
//        // Load FaceNet
//        val model = context.assets.open("facenet.tflite").readBytes()
//        val buffer = ByteBuffer.allocateDirect(model.size).apply {
//            order(ByteOrder.nativeOrder())
//            put(model)
//            rewind()
//        }
//        interpreter = Interpreter(buffer)
//
//        // ML Kit Face Detector
//        val options = FaceDetectorOptions.Builder()
//            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
//            .build()
//
//        faceDetector = FaceDetection.getClient(options)
//    }
//
//    suspend fun matchFaces(bitmap1: Bitmap, bitmap2: Bitmap): FaceMatchResult {
//        val face1 = detectAndCropFace(bitmap1)
//        val face2 = detectAndCropFace(bitmap2)
//
//        if (face1 == null || face2 == null)
//            return FaceMatchResult(false, 0.0)
//
//        val emb1 = getEmbedding(face1)
//        val emb2 = getEmbedding(face2)
//
//        val similarity = cosineSimilarity(emb1, emb2)
//        val isMatch = similarity > 0.8        // threshold
//
//        return FaceMatchResult(isMatch, similarity)
//    }
//
//    suspend fun detectAndCropFace(bitmap: Bitmap): Bitmap? = withContext(Dispatchers.IO) {
//        val image = InputImage.fromBitmap(bitmap, 0)
//        val options = FaceDetectorOptions.Builder()
//            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
//            .build()
//        val detector = FaceDetection.getClient(options)
//
//        val faces: List<Face> = Tasks.await(detector.process(image))
//        if (faces.isEmpty()) return@withContext null
//
//        val box = faces[0].boundingBox
//        val left = box.left.coerceAtLeast(0)
//        val top = box.top.coerceAtLeast(0)
//        val width = box.width().coerceAtMost(bitmap.width - left)
//        val height = box.height().coerceAtMost(bitmap.height - top)
//
//        return@withContext Bitmap.createBitmap(bitmap, left, top, width, height)
//    }
//
//    private suspend fun getEmbedding(bitmap: Bitmap): FloatArray {
//        val resized = Bitmap.createScaledBitmap(bitmap, 160, 160, true)
//
//        val input = ByteBuffer.allocateDirect(1 * 160 * 160 * 3 * 4)
//        input.order(ByteOrder.nativeOrder())
//
//        for (y in 0 until 160) {
//            for (x in 0 until 160) {
//                val pixel = resized.getPixel(x, y)
//
//                input.putFloat(((pixel shr 16 and 0xFF) - 128f) / 128f)
//                input.putFloat(((pixel shr 8 and 0xFF) - 128f) / 128f)
//                input.putFloat(((pixel and 0xFF) - 128f) / 128f)
//            }
//        }
//
//        val output = Array(1) { FloatArray(512) }
//        interpreter.run(input, output)
//
//        return output[0]
//    }
//
//    private suspend fun cosineSimilarity(a: FloatArray, b: FloatArray): Double {
//        var dot = 0.0
//        var normA = 0.0
//        var normB = 0.0
//
//        for (i in a.indices) {
//            dot += (a[i] * b[i])
//            normA += a[i] * a[i]
//            normB += b[i] * b[i]
//        }
//        return dot / (sqrt(normA) * sqrt(normB))
//    }
//}
//
//data class FaceMatchResult(
//    val isMatch: Boolean,
//    val similarityScore: Double
//)