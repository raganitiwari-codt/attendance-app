package com.codt.codtattendanceapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity: AppCompatActivity() {
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSignIn: Button
    private lateinit var toggleIcon: ImageView
    private var repository = EmployeeRepository()
    var isPasswordVisible = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        etEmail = findViewById<EditText>(R.id.etemail)
        etPassword = findViewById<EditText>(R.id.etpassword)
        btnSignIn = findViewById<Button>(R.id.btnsignin)
        toggleIcon = findViewById<ImageView>(R.id.ivpassword)

        btnSignIn.isEnabled = false
        btnSignIn.setBackgroundResource(R.drawable.bg_inactive_sign_in)

        setupButtonState()

        toggleIcon.setOnClickListener {
            if (isPasswordVisible) {
                etPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                toggleIcon.setImageResource(R.drawable.hidepassword)
                isPasswordVisible = false
            } else {
                etPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                toggleIcon.setImageResource(R.drawable.showpassword)
                isPasswordVisible = true
            }
            etPassword.setSelection(etPassword.text.length)
        }

        btnSignIn.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.scaleX = 0.95f
                    v.scaleY = 0.95f
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.scaleX = 1f
                    v.scaleY = 1f
                }
            }
            false
        }

        btnSignIn.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            CoroutineScope(Dispatchers.IO).launch {
                val success = repository.login(email, password)
                withContext(Dispatchers.Main) {
                    if (success) {
                        Toast.makeText(this@LoginActivity, "Login Successful", Toast.LENGTH_SHORT)
                            .show()
                        startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                    } else {
                        Toast.makeText(this@LoginActivity, "Login Failed", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        }

    }

    private fun setupButtonState() {
        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val email = etEmail.text.toString().trim()
                val password = etPassword.text.toString().trim()

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    btnSignIn.isEnabled = true
                    btnSignIn.setBackgroundResource(R.drawable.bg_active_sign_in)
                } else {
                    btnSignIn.isEnabled = false
                    btnSignIn.setBackgroundResource(R.drawable.bg_inactive_sign_in)
                }
            }

            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
            }
        }

        etEmail.addTextChangedListener(watcher)
        etPassword.addTextChangedListener(watcher)

    }
}