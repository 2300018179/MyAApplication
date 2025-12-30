package com.pmob.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Registration : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var btnBack: ImageView
    private lateinit var inputNama: EditText
    private lateinit var inputEmail: EditText
    private lateinit var inputPassword: EditText
    private lateinit var btnRegister: Button
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.registration)
        initView()
        initFirebase()
        setupAction()
    }
    // ===================== Init =====================
    private fun initView() {
        btnBack = findViewById(R.id.btnBack)
        inputNama = findViewById(R.id.inputNama)
        inputEmail = findViewById(R.id.inputEmail)
        inputPassword = findViewById(R.id.inputPassword)
        btnRegister = findViewById(R.id.btnRegister)
    }
    private fun initFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }
    private fun setupAction() {
        btnBack.setOnClickListener {
            finish()
        }
        btnRegister.setOnClickListener {
            handleRegister()
        }
    }
    // ===================== Register =====================
    private fun handleRegister() {
        val nama = inputNama.text.toString().trim()
        val email = inputEmail.text.toString().trim()
        val password = inputPassword.text.toString()
        val passwordPattern =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#\$%^&+=!]).{8,}$"
        if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
            toast("Semua field harus diisi!")
            return
        }
        if (!email.contains("@")) {
            toast("Email tidak valid!")
            return
        }
        if (!Regex(passwordPattern).matches(password)) {
            toast(
                "Password harus 8+ karakter,\n" +
                        "mengandung huruf besar, kecil, angka, dan simbol!"
            )
            return
        }
        // ================= Firebase auth =================
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                saveUserToFirestore(uid, nama, email)
            }
            .addOnFailureListener {
                toast("Registrasi gagal: ${it.message}")
            }
    }
    // ===================== Firestore =====================
    private fun saveUserToFirestore(
        uid: String,
        nama: String,
        email: String
    ) {
        val userData = hashMapOf(
            "uid" to uid,
            "nama" to nama,
            "email" to email,
            "createdAt" to System.currentTimeMillis()
        )
        firestore.collection("users")
            .document(uid)
            .set(userData)
            .addOnSuccessListener {
                toast("Registrasi berhasil!")
                finish()
            }
            .addOnFailureListener {
                toast("Gagal menyimpan data user")
            }
    }
    // ===================== Util =====================
    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
