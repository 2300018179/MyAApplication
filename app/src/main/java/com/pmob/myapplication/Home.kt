package com.pmob.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class Home : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var bookingRef: DatabaseReference
    private lateinit var txtNoBooking: TextView
    private lateinit var card1: LinearLayout
    private lateinit var card2: LinearLayout
    private lateinit var card3: LinearLayout
    private lateinit var iconHome: ImageView
    private lateinit var iconBooking: ImageView
    private lateinit var iconReport: ImageView
    private lateinit var iconProfile: ImageView
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home)
        initFirebase()
        checkUser()
        initView()
        initBottomNav()
        loadBookingData()
    }
    // ===================== Init =====================
    private fun initFirebase() {
        auth = FirebaseAuth.getInstance()
    }
    private fun checkUser() {
        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        bookingRef = FirebaseDatabase.getInstance()
            .getReference("bookings")
            .child(user.uid)
    }
    private fun initView() {
        txtNoBooking = findViewById(R.id.txtNoBooking)
        card1 = findViewById(R.id.card1)
        card2 = findViewById(R.id.card2)
        card3 = findViewById(R.id.card3)
        iconHome = findViewById(R.id.iconHome)
        iconBooking = findViewById(R.id.iconBooking)
        iconReport = findViewById(R.id.iconReport)
        iconProfile = findViewById(R.id.iconProfile)
    }
    // ===================== Card data =====================
    private fun loadBookingData() {
        val cards = listOf(card1, card2, card3)
        bookingRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                cards.forEach { it.visibility = View.GONE }
                if (!snapshot.exists()) {
                    txtNoBooking.visibility = View.VISIBLE
                    return
                }
                txtNoBooking.visibility = View.GONE
                var index = 0
                for (data in snapshot.children) {
                    if (index >= cards.size) break
                    val mapel = data.child("mapel").value.toString()
                    val jadwal = data.child("jadwal").value.toString()
                    val bookingKey = data.key ?: continue
                    setupCard(cards[index], mapel, jadwal, bookingKey)
                    cards[index].visibility = View.VISIBLE
                    index++
                }
            }
            override fun onCancelled(error: DatabaseError) {
                toast("Gagal memuat data")
            }
        })
    }
    // ===================== Booking class card =====================
    private fun setupCard(
        card: LinearLayout,
        mapel: String,
        jadwal: String,
        bookingKey: String
    ) {
        val txtMapel = card.findViewById<TextView>(R.id.txtMapel)
        val txtJadwal = card.findViewById<TextView>(R.id.txtJadwal)
        val btnJoin = card.findViewById<Button>(R.id.btnJoin)
        val btnEdit = card.findViewById<Button>(R.id.btnEdit)
        val btnDelete = card.findViewById<Button>(R.id.btnDelete)
        txtMapel.text = mapel
        txtJadwal.text = jadwal
        btnJoin.setOnClickListener {
            showClassRoomDialog(
                sesi = "Pertemuan 1",
                slot = jadwal,
                durasi = "75 menit",
                mapel = mapel
            )
        }
        btnEdit.setOnClickListener {
            showEditDialog(bookingKey, jadwal)
        }
        btnDelete.setOnClickListener {
            showDeleteDialog(bookingKey)
        }
    }
    // ===================== Class room =====================
    private fun showClassRoomDialog(
        sesi: String,
        slot: String,
        durasi: String,
        mapel: String
    ) {
        val view = layoutInflater.inflate(R.layout.dialog_join_class, null)
        view.findViewById<TextView>(R.id.txtSesi).text = sesi
        view.findViewById<TextView>(R.id.txtSlot).text = slot
        view.findViewById<TextView>(R.id.txtDurasi).text = durasi
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()
        view.findViewById<Button>(R.id.btnMeet).setOnClickListener {
            openLink("https://meet.google.com/xxx-yyy")
        }
        view.findViewById<Button>(R.id.btnMateri).setOnClickListener {
            openMateriByMapel(mapel)
        }
        view.findViewById<Button>(R.id.btnClose).setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }
    // ===================== Materi =====================
    private fun openMateriByMapel(mapel: String) {
        FirebaseDatabase.getInstance()
            .getReference("materi")
            .orderByChild("mapel")
            .equalTo(mapel)
            .limitToLast(1)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        toast("Materi $mapel belum tersedia")
                        return
                    }
                    val url = snapshot.children.first()
                        .child("url").value.toString()
                    val viewer =
                        "https://docs.google.com/gview?embedded=true&url=$url"
                    openLink(viewer)
                }
                override fun onCancelled(error: DatabaseError) {
                    toast("Gagal membuka materi")
                }
            })
    }
    // ===================== Edit booking class card =====================
    private fun showEditDialog(bookingKey: String, currentJadwal: String) {
        val view = layoutInflater.inflate(R.layout.dialog_update_class, null)
        val spinner = view.findViewById<Spinner>(R.id.spinnerEditJadwal)
        val btnConfirm = view.findViewById<Button>(R.id.btnConfirmEdit)
        val jadwalList = arrayOf(
            "Senin 13.45 - 15.00 WIB",
            "Selasa 10.00 - 11.30 WIB",
            "Rabu 08.00 - 09.30 WIB",
            "Kamis 13.00 - 14.30 WIB"
        )
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            jadwalList
        )
        spinner.setSelection(jadwalList.indexOf(currentJadwal))
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()
        btnConfirm.setOnClickListener {
            bookingRef.child(bookingKey)
                .child("jadwal")
                .setValue(spinner.selectedItem.toString())
            dialog.dismiss()
        }
        dialog.show()
    }
    // ===================== Delete booking class card =====================
    private fun showDeleteDialog(bookingKey: String) {
        val view = layoutInflater.inflate(R.layout.dialog_delete_class, null)
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .create()
        view.findViewById<Button>(R.id.btnIya).setOnClickListener {
            bookingRef.child(bookingKey).removeValue()
            dialog.dismiss()
        }
        view.findViewById<Button>(R.id.btnTidak).setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }
    // ===================== Botton nav =====================
    private fun initBottomNav() {
        iconBooking.setOnClickListener {
            startActivity(Intent(this, BookingClass::class.java))
            finish()
        }
        iconReport.setOnClickListener {
            startActivity(Intent(this, Report::class.java))
            finish()
        }
        iconProfile.setOnClickListener {
            startActivity(Intent(this, Profile::class.java))
            finish()
        }
    }
    // ===================== Util =====================
    private fun openLink(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
