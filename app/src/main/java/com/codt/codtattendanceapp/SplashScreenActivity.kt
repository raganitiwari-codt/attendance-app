package com.codt.codtattendanceapp

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        val outerCircle = findViewById<ImageView>(R.id.ivcircle)
        val innerCircle = findViewById<ImageView>(R.id.ivtransparentcircle)
        val previewicon=findViewById<ImageView>(R.id.previewicon)
        val scanningBar=findViewById<View>(R.id.ivbar)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val dot1 = findViewById<ImageView>(R.id.dot1)
        val dot2 = findViewById<ImageView>(R.id.dot2)
        val dot3 = findViewById<ImageView>(R.id.dot3)

        startCircleRotation(outerCircle)
        startScanBarAnimation(scanningBar)
        startPulseAnimation(innerCircle)
        startPulseAnimation(outerCircle)
        startPreviewIconAnimation(previewicon)
        startProgressAnimation(progressBar)

        animateDot(dot1, 0)
        animateDot(dot2, 200)
        animateDot(dot3, 400)

        hideSystemUI()
        startKioskMode()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 3500)
    }
    private fun startCircleRotation(view: View) {
        ObjectAnimator.ofFloat(view, "rotation", 0f, 360f).apply {
            duration = 3000
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }
    }
    private fun startPulseAnimation(view: View) {

        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.1f, 1f).apply {
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.1f, 1f).apply {
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            duration = 1200
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun startScanBarAnimation(view: View) {
        view.post {
            val parentHeight = (view.parent as View).height

            ObjectAnimator.ofFloat(
                view,
                "translationY",
                0f,
                parentHeight - view.height.toFloat()
            ).apply {
                duration = 800
                repeatMode = ObjectAnimator.REVERSE
                repeatCount = 2
                interpolator = LinearInterpolator()
                start()
            }
        }
    }
    private fun startPreviewIconAnimation(view: View) {
        ObjectAnimator.ofFloat(view, "rotationY", 0f, 180f).apply {
            duration = 600
            repeatCount = 1
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }
    private fun startProgressAnimation(progressBar: ProgressBar) {
        ObjectAnimator.ofInt(progressBar, "progress", 0, 100).apply {
            duration = 2500
            interpolator = LinearInterpolator()
            start()
        }
    }

    private fun animateDot(view: View, delay: Long) {
        ObjectAnimator.ofFloat(view, "alpha", 0.3f, 1f).apply {
            duration = 600
            startDelay = delay
            repeatMode = ObjectAnimator.REVERSE
            repeatCount = ObjectAnimator.INFINITE
            start()
        }
    }
    private fun hideSystemUI() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_FULLSCREEN
    }

    @SuppressLint("ServiceCast")
    private fun startKioskMode() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(this, MyDeviceAdminReceiver::class.java)

        if (dpm.isDeviceOwnerApp(packageName)) {
            dpm.setLockTaskPackages(adminComponent, arrayOf(packageName))
            startLockTask()
        }
    }

}
