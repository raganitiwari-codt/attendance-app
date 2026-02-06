package com.codt.codtattendanceapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.marginStart

class MainActivity : AppCompatActivity() {
    private var logoClickCount = 0
    private var lastClickTime = 0L
    private var isCautionRemoved=false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        setContentView(R.layout.activity_front_page)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION

        var ivLogo=findViewById<ImageView>(R.id.ivlogo)
        var setting=findViewById<ImageView>(R.id.ivsetting)
        var cvcheckin=findViewById<CardView>(R.id.cvcheckin)
        var cvcheckout=findViewById<CardView>(R.id.cvcheckout)

        ivLogo.setOnClickListener {
            val currentTime = System.currentTimeMillis()

            if (currentTime - lastClickTime > 2000) {
                logoClickCount = 0
                Log.e("Current Time", "$currentTime", )
            }
            logoClickCount++
            lastClickTime = currentTime

            if (logoClickCount == 5) {
                Log.e("logo Click Count", "$logoClickCount", )
                Log.e("Current Time", "$currentTime", )
                logoClickCount = 0
                showRemoveCautionPasswordDialog()
            }
        }

        setting.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        cvcheckin.setOnClickListener {
            val intent = Intent(this, CameraActivity::class.java)
            intent.putExtra("type", "Check_In")
            startActivity(intent)
        }
        cvcheckout.setOnClickListener {
            val intent = Intent(this, CameraActivity::class.java)
            intent.putExtra("type", "Check_Out")
            startActivity(intent)
        }
    }

    private fun showRemoveCautionPasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.activity_alert_dialog, null)
        val editText = dialogView.findViewById<EditText>(R.id.etPassword)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Remove Caution")
            .setMessage("Admin password required")
            .setCancelable(false)
            .setView(dialogView)
            .setPositiveButton("Confirm") { _, _ ->
                val enteredPassword = editText.text.toString()
                if (enteredPassword == getAdminPassword()) {
                    removeCaution()
                } else {
                    Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()

        dialog.window?.setBackgroundDrawableResource(R.drawable.bg_dialog)
    }

    private fun removeCaution() {
        try {
            isCautionRemoved=true
            stopLockTask()
            Toast.makeText(this, "Caution mode removed", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to remove caution mode", Toast.LENGTH_SHORT).show()
        }
    }
    private fun getAdminPassword(): String {
        return "codt@1234"
    }
    override fun onResume() {
        super.onResume()
        if (!isCautionRemoved) {
            try {
                startLockTask()
            } catch (e: Exception) {}
        } else {
            stopLockTask()
        }
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        }
    }

}