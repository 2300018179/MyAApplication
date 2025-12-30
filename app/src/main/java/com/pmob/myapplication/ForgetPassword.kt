package com.pmob.myapplication

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ForgetPassword : AppCompatActivity() {
    private lateinit var edtEmail: EditText
    private lateinit var btnConfirm: Button
    private lateinit var btnBack: ImageView
    private lateinit var auth: FirebaseAuth
    // ===================== LIFECYCLE =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.forget_password)
        initFirebase()
        initView()
        initAction()
    }
    // ===================== Init =====================
    private fun initFirebase() {
        auth = FirebaseAuth.getInstance()
    }
    private fun initView() {
        edtEmail = findViewById(R.id.edtEmail)
        btnConfirm = findViewById(R.id.btnConfrim)
        btnBack = findViewById(R.id.btnBack)
    }
    private fun initAction() {
        btnBack.setOnClickListener { finish() }
        btnConfirm.setOnClickListener {
            resetPassword()
        }
    }
    // ===================== Reset password =====================
    private fun resetPassword() {
        val email = edtEmail.text.toString().trim()
        when {
            email.isEmpty() -> {
                toast("Email harus diisi!")
            }
            !email.contains("@") -> {
                toast("Email tidak valid!")
            }
            else -> {
                sendResetEmail(email)
            }
        }
    }
    private fun sendResetEmail(email: String) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                toast("Link reset password telah dikirim")
                finish()
            }
            .addOnFailureListener {
                toast("Gagal mengirim email reset password")
            }
    }
    // ===================== Util =====================
    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
