package com.pmob.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore

class BookingClass : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var bookingRef: DatabaseReference
    private lateinit var spinnerMapel: Spinner
    private lateinit var spinnerJadwal: Spinner
    private lateinit var edtNama: EditText
    private lateinit var edtEmail: EditText
    private lateinit var btnBook: Button
    private lateinit var iconHome: ImageView
    private lateinit var iconBooking: ImageView
    private lateinit var iconReport: ImageView
    private lateinit var iconProfile: ImageView
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.booking)
        initView()
        initFirebase()
        checkAuth()
        setupSpinner()
        setupBottomNavigation()
        setupAction()
    }
    // ===================== Init =====================
    private fun initView() {
        spinnerMapel = findViewById(R.id.spinnerMapel)
        spinnerJadwal = findViewById(R.id.spinnerJadwal)
        edtNama = findViewById(R.id.edtNama)
        edtEmail = findViewById(R.id.edtEmail)
        btnBook = findViewById(R.id.btnBook)
        iconHome = findViewById(R.id.iconHome)
        iconBooking = findViewById(R.id.iconBooking)
        iconReport = findViewById(R.id.iconReport)
        iconProfile = findViewById(R.id.iconProfile)
        // Read only
        edtNama.isEnabled = false
        edtEmail.isEnabled = false
    }
    private fun initFirebase() {
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
    }
    private fun checkAuth() {
        val user = auth.currentUser
        if (user == null) {
            toast("User belum login")
            finish()
            return
        }
        bookingRef = FirebaseDatabase.getInstance()
            .getReference("bookings")
            .child(user.uid)
        loadUserData(user.uid)
    }
    // ===================== User data =====================
    private fun loadUserData(uid: String) {
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    edtNama.setText(doc.getString("nama"))
                    edtEmail.setText(doc.getString("email"))
                }
            }
            .addOnFailureListener {
                toast("Gagal memuat data user")
            }
    }
    // ===================== Spinner =====================
    private fun setupSpinner() {
        val mapelList = arrayOf(
            "Pilih Mata Pelajaran",
            "Matematika",
            "Fisika",
            "Biologi",
            "Kimia",
            "Informatika",
            "PPKN",
            "Bahasa Inggris",
            "Bahasa Indonesia"
        )
        val jadwalList = arrayOf(
            "Pilih Jadwal",
            "Senin 13.45 - 15.00 WIB",
            "Selasa 10.00 - 11.30 WIB",
            "Rabu 08.00 - 09.30 WIB",
            "Kamis 13.00 - 14.30 WIB"
        )
        spinnerMapel.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, mapelList)
        spinnerJadwal.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jadwalList)
    }
    private fun setupAction() {
        btnBook.setOnClickListener {
            handleBooking()
        }
    }
    // ===================== Booking =====================
    private fun handleBooking() {
        val mapel = spinnerMapel.selectedItem.toString()
        val jadwal = spinnerJadwal.selectedItem.toString()
        if (mapel == "Pilih Mata Pelajaran" || jadwal == "Pilih Jadwal") {
            toast("Lengkapi semua data")
            return
        }
        bookingRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.childrenCount >= 3) {
                    toast("Maksimal 3 kelas")
                    return
                }
                val bookingData = hashMapOf(
                    "mapel" to mapel,
                    "jadwal" to jadwal,
                    "nama" to edtNama.text.toString(),
                    "email" to edtEmail.text.toString(),
                    "timestamp" to System.currentTimeMillis()
                )
                bookingRef.push()
                    .setValue(bookingData)
                    .addOnSuccessListener {
                        toast("Booking berhasil")
                        move(Home::class.java)
                    }
                    .addOnFailureListener {
                        toast("Gagal menyimpan data")
                    }
            }
            override fun onCancelled(error: DatabaseError) {
                toast("Database error")
            }
        })
    }
    // ===================== Botton nav =====================
    private fun setupBottomNavigation() {
        iconHome.setOnClickListener {
            move(Home::class.java)
        }
        iconReport.setOnClickListener {
            move(Report::class.java)
        }
        iconProfile.setOnClickListener {
            move(Profile::class.java)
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
