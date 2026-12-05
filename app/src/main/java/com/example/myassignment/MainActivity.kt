package com.example.myapp

import android.R
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var etEmail: EditText? = null
    private var etPassword: EditText? = null
    private var btnLogin: Button? = null
    private var tvRegister: TextView? = null
    private var tvForgotPassword: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etEmail = findViewById<EditText?>(R.id.etEmail)
        etPassword = findViewById<EditText?>(R.id.etPassword)
        btnLogin = findViewById<Button?>(R.id.btnLogin)
        tvRegister = findViewById<TextView?>(R.id.tvRegister)
        tvForgotPassword = findViewById<TextView?>(R.id.tvForgotPassword)

        btnLogin!!.setOnClickListener(View.OnClickListener { v: View? ->
            val email = etEmail!!.getText().toString().trim { it <= ' ' }
            val password = etPassword!!.getText().toString().trim { it <= ' ' }
            if (email.isEmpty()) {
                etEmail!!.setError("Email is required")
                etEmail!!.requestFocus()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail!!.setError("Please enter a valid email")
                etEmail!!.requestFocus()
            } else if (password.isEmpty()) {
                etPassword!!.setError("Password is required")
                etPassword!!.requestFocus()
            } else if (password.length < 6) {
                etPassword!!.setError("Password must be at least 6 characters")
                etPassword!!.requestFocus()
            } else {
                Toast.makeText(this@MainActivity, "Login Successful!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@MainActivity, DashboardActivity::class.java))
                finish()
            }
        })

        tvRegister!!.setOnClickListener(View.OnClickListener { v: View? ->
            startActivity(
                Intent(
                    this@MainActivity,
                    RegisterActivity::class.java
                )
            )
        })

        tvForgotPassword!!.setOnClickListener(View.OnClickListener { v: View? ->
            Toast.makeText(
                this@MainActivity,
                "Redirecting to password recovery...",
                Toast.LENGTH_SHORT
            ).show()
        })
    }
}