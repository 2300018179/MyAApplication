package com.pmob.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.database.FirebaseDatabase

class Admin : AppCompatActivity() {
    private lateinit var btnBack: ImageView
    private lateinit var spinnerMapel: Spinner
    private lateinit var txtFileTitle: TextView
    private lateinit var txtNamaPdf: TextView
    private lateinit var btnTambahMateri: Button
    private lateinit var btnConfirm: Button
    private val PICK_FILE = 101
    private var selectedFileUri: Uri? = null
    private var originalFileName: String? = null
    private var uploadedUrl: String? = null
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.admin)
        initView()
        initSpinner()
        initAction()
    }
    // ===================== Init =====================
    private fun initView() {
        btnBack = findViewById(R.id.btnBack)
        spinnerMapel = findViewById(R.id.spinnerMapel)
        txtFileTitle = findViewById(R.id.txtFileTitle)
        txtNamaPdf = findViewById(R.id.txtNamaPdf)
        btnTambahMateri = findViewById(R.id.btnTambahMateri)
        btnConfirm = findViewById(R.id.btnConfirm)
    }
    private fun initSpinner() {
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
        spinnerMapel.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            mapelList
        )
    }
    private fun initAction() {
        // Back
        btnBack.setOnClickListener { finish() }
        // Pilih PDF
        btnTambahMateri.setOnClickListener {
            pickPdfFile()
        }
        // Confirm Upload
        btnConfirm.setOnClickListener {
            validateAndUpload()
        }
    }
    // ===================== Pick file =====================
    private fun pickPdfFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "application/pdf"
        }
        startActivityForResult(intent, PICK_FILE)
    }
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_FILE && resultCode == RESULT_OK) {
            selectedFileUri = data?.data ?: return
            originalFileName = getOriginalFileName(selectedFileUri!!)
            txtFileTitle.visibility = View.VISIBLE
            txtNamaPdf.visibility = View.VISIBLE
            txtNamaPdf.text = originalFileName
        }
    }
    // ===================== Validation =====================
    private fun validateAndUpload() {
        val mapel = spinnerMapel.selectedItem.toString()
        when {
            mapel == "Pilih Mata Pelajaran" -> {
                toast("Pilih mata pelajaran terlebih dahulu")
            }
            selectedFileUri == null -> {
                toast("Silakan pilih file PDF")
            }
            else -> {
                uploadToCloudinary(selectedFileUri!!, mapel)
            }
        }
    }
    // ===================== Ambil nama file asli =====================
    private fun getOriginalFileName(uri: Uri): String {
        var result = "file.pdf"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) result = cursor.getString(index)
            }
        }
        return result
    }
    // ===================== Upload cloudinary =====================
    private fun uploadToCloudinary(fileUri: Uri, mapel: String) {
        MediaManager.get()
            .upload(fileUri)
            .option("folder", "materi/$mapel")
            .option("resource_type", "raw")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {
                    toast("Upload materi...")
                }
                override fun onProgress(
                    requestId: String?,
                    bytes: Long,
                    totalBytes: Long
                ) {}
                override fun onSuccess(
                    requestId: String?,
                    resultData: Map<*, *>
                ) {
                    uploadedUrl = resultData["secure_url"].toString()
                    saveToFirebase(mapel)
                }
                override fun onError(
                    requestId: String?,
                    error: com.cloudinary.android.callback.ErrorInfo?
                ) {
                    toast("Upload gagal")
                }
                override fun onReschedule(
                    requestId: String?,
                    error: com.cloudinary.android.callback.ErrorInfo?
                ) {}
            })
            .dispatch()
    }
    // ===================== Simpan ke firebase =====================
    private fun saveToFirebase(mapel: String) {
        val materiRef = FirebaseDatabase.getInstance()
            .getReference("materi")
        val id = materiRef.push().key ?: return
        val data = hashMapOf(
            "mapel" to mapel,
            "namaFile" to originalFileName,
            "url" to uploadedUrl,
            "uploader" to "admin",
            "waktuUpload" to System.currentTimeMillis()
        )
        materiRef.child(id)
            .setValue(data)
            .addOnSuccessListener {
                toast("Materi berhasil disimpan")
                resetForm()
            }
            .addOnFailureListener {
                toast("Gagal menyimpan data")
            }
    }
    // ===================== Reset =====================
    private fun resetForm() {
        spinnerMapel.setSelection(0)
        txtFileTitle.visibility = View.GONE
        txtNamaPdf.visibility = View.GONE
        txtNamaPdf.text = ""
        selectedFileUri = null
        originalFileName = null
        uploadedUrl = null
    }
    // ===================== Util =====================
    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
