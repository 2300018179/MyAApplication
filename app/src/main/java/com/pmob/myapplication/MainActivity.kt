package com.pmob.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {
    private lateinit var btnAdmin: ImageView
    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var txtForgetPassword: TextView
    private lateinit var btnLogin: Button
    private lateinit var txtRegister: TextView
    private lateinit var auth: FirebaseAuth
    // ================= Lifecycle =================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initFirebase()
        initView()
        initAction()
    }
    override fun onStart() {
        super.onStart()
        // Auto login jika user sudah login
        if (auth.currentUser != null) {
            startActivity(Intent(this, Home::class.java))
            finish()
        }
    }
    // ===================== Init =====================
    private fun initFirebase() {
        auth = FirebaseAuth.getInstance()
    }
    private fun initView() {
        btnAdmin = findViewById(R.id.btnAdmin)
        edtEmail = findViewById(R.id.inputEmail)
        edtPassword = findViewById(R.id.inputPassword)
        txtForgetPassword = findViewById(R.id.txtForget)
        btnLogin = findViewById(R.id.btnLogin)
        txtRegister = findViewById(R.id.txtRegister)
    }
    private fun initAction() {
        // Login sebagai admin
        btnAdmin.setOnClickListener {
            Toast.makeText(this, "Login sebagai Admin", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, Admin::class.java))
        }
        // Forget password
        txtForgetPassword.setOnClickListener {
            startActivity(Intent(this, ForgetPassword::class.java))
        }
        // Register
        txtRegister.setOnClickListener {
            startActivity(Intent(this, Registration::class.java))
        }
        // Login sebagai user
        btnLogin.setOnClickListener {
            loginUser()
        }
    }
    private fun loginUser() {
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString().trim()
        when {
            email.isEmpty() || password.isEmpty() -> {
                toast("Semua field harus diisi!")
            }
            !email.contains("@") -> {
                toast("Email tidak valid!")
            }
            else -> {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        toast("Login berhasil!")
                        startActivity(Intent(this, Home::class.java))
                        finish()
                    }
                    .addOnFailureListener {
                        toast("Login gagal: ${it.message}")
                    }
            }
        }
    }
    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
