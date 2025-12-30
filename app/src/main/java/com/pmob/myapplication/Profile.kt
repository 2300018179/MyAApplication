package com.pmob.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Profile : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnLogout: Button
    private lateinit var iconHome: ImageView
    private lateinit var iconBooking: ImageView
    private lateinit var iconReport: ImageView
    private lateinit var btnLocation: ImageView
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.profile)
        initFirebase()
        initView()
        loadUserProfile()
        initAction()
    }
    // ===================== Init =====================
    private fun initFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }
    private fun initView() {
        etNama = findViewById(R.id.etNama)
        etEmail = findViewById(R.id.etEmail)
        btnLogout = findViewById(R.id.btnLogout)
        iconHome = findViewById(R.id.iconHome)
        iconBooking = findViewById(R.id.iconBooking)
        iconReport = findViewById(R.id.iconReport)
        btnLocation = findViewById(R.id.btnLocation)
    }
    // ===================== Profile data =====================
    private fun loadUserProfile() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    etNama.setText(doc.getString("nama"))
                    etEmail.setText(doc.getString("email"))
                }
            }
            .addOnFailureListener {
                toast("Gagal memuat data profil")
            }
    }
    // ===================== Botton nav =====================
    private fun initAction() {
        btnLogout.setOnClickListener {
            auth.signOut()
            toast("Logout berhasil")
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        iconHome.setOnClickListener {
            move(Home::class.java)
        }
        iconBooking.setOnClickListener {
            move(BookingClass::class.java)
        }
        iconReport.setOnClickListener {
            move(Report::class.java)
        }
        btnLocation.setOnClickListener {
            startActivity(Intent(this, Maps::class.java))
        }
    }
    // ===================== Util =====================
    private fun move(target: Class<*>) {
        startActivity(Intent(this, target))
        finish()
    }
    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
