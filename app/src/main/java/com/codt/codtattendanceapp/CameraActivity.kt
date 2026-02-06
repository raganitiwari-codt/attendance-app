package com.codt.codtattendanceapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.codt.codtattendanceapp.AttendanceRepository.insertAttendance
import com.codt.codtattendanceapp.utils.FaceUtils
import com.google.android.gms.location.LocationServices
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.launch
import org.tensorflow.lite.Interpreter
import java.io.File
import java.util.Locale
import java.util.concurrent.Executor
import kotlin.math.log


class CameraActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var btnCapture: Button
    private lateinit var tvTitle: TextView
    private lateinit var progress: View
    private lateinit var imageCapture: ImageCapture
    private lateinit var interpreter: Interpreter

    private var employeeId = 0
    private var type = ""

    private val LOCATION_PERMISSION_REQUEST = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        var ivSettingIcon=findViewById<ImageView>(R.id.ivsetting)
        previewView = findViewById(R.id.ivcamera)
        btnCapture = findViewById(R.id.btnCaptureimg)
        tvTitle = findViewById(R.id.tvcheckmsg)
        progress = findViewById(R.id.progress_bar)

        interpreter = FaceUtils.loadModel(this)

        type = intent.getStringExtra("type") ?: ""
        tvTitle.text =
            if (type == "Check_In") "Check-In Face Scan"
            else "Check-Out Face Scan"

        startCamera()
        Handler().postDelayed(Runnable{
            captureImage()
        },3000)

        ivSettingIcon.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

//        btnCapture.setOnClickListener { captureImage() }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(previewView.surfaceProvider)

            imageCapture = ImageCapture.Builder().build()

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_FRONT_CAMERA,
                preview,
                imageCapture
            )
        }, ContextCompat.getMainExecutor(this))
    }

    private fun captureImage() {
        progress.visibility= View.VISIBLE
        val file = File(externalMediaDirs.first(), "${System.currentTimeMillis()}.jpg")

        imageCapture.takePicture(
            ImageCapture.OutputFileOptions.Builder(file).build(),
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    processFace(file)
                }

                override fun onError(exception: ImageCaptureException) {
                    progress.visibility= View.GONE
                    Toast.makeText(this@CameraActivity, "Capture Failed", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        )
    }

    private fun processFace(file: File) {
        val original = BitmapFactory.decodeFile(file.absolutePath)
        val bitmap = FaceUtils.unMirror(original)
        val detector = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .build()
        )

        lifecycleScope.launch {

            val cropped = FaceUtils.detectAndCropFace(detector, bitmap)
            Log.e("Cropped Image ===>>>>", "$cropped ", )
            if (cropped == null) {
                Log.e("Cropped face", "$cropped", )
                progress.visibility= View.GONE
                Toast.makeText(this@CameraActivity, "No face detected", Toast.LENGTH_SHORT).show()
                deleteCapturedImage(file)
                finish()
                return@launch
            }

            val liveEmbedding = FaceUtils.normalize(
                FaceUtils.getEmbedding(interpreter, cropped)
            )

            val employeeId = FaceUtils.matchFace(
                this@CameraActivity,
                interpreter,
                liveEmbedding
            )

            progress.visibility= View.GONE
            Log.e("Employee id===========", "${employeeId} ")
            if (employeeId != null) {
                onFaceMatched(employeeId)
                deleteCapturedImage(file)
            } else {
                Toast.makeText(this@CameraActivity, "Face not matched", Toast.LENGTH_LONG).show()
                deleteCapturedImage(file)
                finish()
                onBackPressedDispatcher.onBackPressed()
            }
        }

    }

    private fun onFaceMatched(employeeId: Int) {

        Toast.makeText(this, "Face Matched", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {

            Log.e("Latest Matched Employee Id---------", "${employeeId} ", )
            val latestAttendanceType= getLatestAttendanceType(employeeId)
            Log.e("EMPLOYEE ID+++++++========", "${employeeId}",)

            Log.e("Latest Attendance Type ==================", "${latestAttendanceType}")
            Log.e("Type...........", "${latestAttendanceType==type}", )

            if (latestAttendanceType==null){
                val deviceInfo=getDeviceInfo()
                Log.e("Login Device ======", "$deviceInfo", )
                requestLocationPermission()
               // Log.e("Live Location====", "$liveLocation ", )
                if (type=="Check_In"){
                    insertAttendance(employeeId,type)
                }else{
                    Toast.makeText(this@CameraActivity,"Please Check_in", Toast.LENGTH_SHORT).show()
                    return@launch
                }
            }else if (latestAttendanceType=="Check_In"){
                val deviceInfo=getDeviceInfo()
                Log.e("Login Device ======", "$deviceInfo", )
                requestLocationPermission()
                //Log.e("Live Location====", "$liveLocation ", )
                if(type=="Check_Out"){
                    insertAttendance(employeeId,type)
                }else{
                    Toast.makeText(this@CameraActivity,"You already checked_in", Toast.LENGTH_SHORT).show()

                    val intent =Intent(this@CameraActivity, AlreadyCheckInActivity::class.java)
                    intent.putExtra("employee_id", employeeId)
                    startActivity(intent)
                    finish()
                    return@launch
                }
            }else if (latestAttendanceType=="Check_Out"){
                requestLocationPermission()
                //Log.e("Live Location====", "$liveLocation ", )
                val deviceInfo=getDeviceInfo()
                Log.e("Login Device ======", "$deviceInfo", )
                if (type=="Check_In"){
                    insertAttendance(employeeId,type)
                }else{
                    startActivity(Intent(this@CameraActivity, CheckOutErrorActivity::class.java))
                    Toast.makeText(this@CameraActivity,"You already check_out", Toast.LENGTH_SHORT).show()
                    return@launch
                }
            }

            val intent = if (type == "Check_In") {
                Log.e("Attendance Type : ", "${type}", )
                Intent(this@CameraActivity, CheckInActivity::class.java)
            } else {
                Intent(this@CameraActivity, CheckOutActivity::class.java)
            }
            intent.putExtra("employee_id", employeeId)
            startActivity(intent)
            finish()
        }
    }
    private fun deleteCapturedImage(imageFile: File?) {
        if (imageFile != null && imageFile.exists()) {
            val deleted = imageFile.delete()
            Log.d("Deleted Image =====>>>>>>", "Image deleted: $deleted")
        } else {
            Log.w("Deleted Image =====>>>>>>", "Image file is null or does not exist")
        }
    }
    fun getDeviceInfo(): String {
        return "${Build.BRAND} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            Log.d("GPS", "Permission granted → retrying location")
            Log.e("GPS Permission Granted ====", "$requestCode ", )
            currentLiveLocation()
        } else {
            Log.e("GPS Permission Denied ====", "$requestCode ", )
            Log.e("GPS", "Permission denied by user")
        }
    }

    private fun requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
        } else {
            currentLiveLocation()
        }
    }

    private fun getPlaceName(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)

            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]

                val area = address.subLocality ?: ""
                val city = address.locality ?: ""
                val state = address.adminArea ?: ""
                val country = address.countryName ?: ""

                listOf(area, city, state, country)
                    .filter { it.isNotEmpty() }
                    .joinToString(", ")
            } else {
                "Location not found"
            }
        } catch (e: Exception) {
            Log.e("Geocoder", "Failed to get address", e)
            "Location unavailable"
        }
    }

    private fun currentLiveLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
            return
        }

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    Log.e("GPS Location====", "$location ", )
                    val latitude = location.latitude
                    val longitude = location.longitude

                    val placeName = getPlaceName(latitude, longitude)
                    Log.d("GPS", "Lat: $latitude, Lng: $longitude")
                    Log.d("GPS Place", placeName)

                    Toast.makeText(
                        this,
                        "Location: $placeName",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Log.d("GPS", "Location NULL (GPS ON but no cached location yet)")
                    Log.e("GPS Location NULL====", "$location ", )
                }
            }
            .addOnFailureListener { e ->
                Log.e("GPS", "Failed to get location", e)
            }
    }

}



