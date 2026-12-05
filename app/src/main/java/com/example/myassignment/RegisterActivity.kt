package com.example.myapp

import android.R
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        val etName = findViewById<EditText?>(R.id.etRegName)
        val etEmail = findViewById<EditText?>(R.id.etRegEmail)
        val etPass = findViewById<EditText?>(R.id.etRegPassword)
        val btn = findViewById<Button?>(R.id.btnRegister)

        btn.setOnClickListener(View.OnClickListener { v: View? ->
            if (etName.getText().toString().trim { it <= ' ' }.isEmpty()) {
                etName.setError("Name is required")
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(etEmail.getText().toString().trim { it <= ' ' })
                    .matches()
            ) {
                etEmail.setError("Please enter a valid email")
                return@setOnClickListener
            }
            if (etPass.getText().toString().length < 6) {
                etPass.setError("Password must be at least 6 characters")
                return@setOnClickListener
            }
            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
            finish()
        })
    }
}