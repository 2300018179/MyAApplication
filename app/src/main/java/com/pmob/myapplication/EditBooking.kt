package com.pmob.myapplication

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class EditBooking : AppCompatActivity() {
    private lateinit var spinnerEditJadwal: Spinner
    private lateinit var btnConfirmEdit: Button
    private lateinit var bookingRef: DatabaseReference
    private lateinit var jadwalLama: String
    private val jadwalList = arrayOf(
        "Pilih Jadwal",
        "Senin 13.45 - 15.00 WIB",
        "Selasa 10.00 - 11.30 WIB",
        "Rabu 08.00 - 09.30 WIB",
        "Kamis 13.00 - 14.30 WIB"
    )
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_update_class)
        initView()
        initFirebase()
        initSpinner()
        initAction()
    }
    // ===================== Init =====================
    private fun initView() {
        spinnerEditJadwal = findViewById(R.id.spinnerEditJadwal)
        btnConfirmEdit = findViewById(R.id.btnConfirmEdit)
    }
    private fun initFirebase() {
        val bookingKey = intent.getStringExtra("bookingKey") ?: return
        jadwalLama = intent.getStringExtra("jadwal") ?: ""
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        bookingRef = FirebaseDatabase.getInstance()
            .getReference("bookings")
            .child(uid)
            .child(bookingKey)
    }
    private fun initSpinner() {
        spinnerEditJadwal.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            jadwalList
        )
        val index = jadwalList.indexOf(jadwalLama)
        if (index >= 0) spinnerEditJadwal.setSelection(index)
    }
    private fun initAction() {
        btnConfirmEdit.setOnClickListener {
            updateJadwal()
        }
    }
    // ===================== Update =====================
    private fun updateJadwal() {
        val jadwalBaru = spinnerEditJadwal.selectedItem.toString()
        if (jadwalBaru == "Pilih Jadwal") {
            toast("Pilih jadwal baru")
            return
        }
        bookingRef.child("jadwal")
            .setValue(jadwalBaru)
            .addOnSuccessListener {
                toast("Jadwal berhasil diubah")
                finish()
            }
            .addOnFailureListener {
                toast("Gagal mengubah jadwal")
            }
    }
    // ===================== Util =====================
    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}