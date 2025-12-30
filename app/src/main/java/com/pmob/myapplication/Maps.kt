package com.pmob.myapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class Maps : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var googleMap: GoogleMap
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.maps)
        initMap()
    }
    // ===================== Init =====================
    private fun initMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        showKantorBimbel()
    }
    // ===================== Location =====================
    private fun showKantorBimbel() {
        // Koordinat kantor bimbel
        val kantorBimbel = LatLng(
             -7.832632,
            110.382517
        )
        googleMap.addMarker(
            MarkerOptions()
                .position(kantorBimbel)
                .title("Kantor Bimbel Kelasin Aja")
        )
        googleMap.animateCamera(
            CameraUpdateFactory.newLatLngZoom(kantorBimbel, 17f)
        )
    }
}
