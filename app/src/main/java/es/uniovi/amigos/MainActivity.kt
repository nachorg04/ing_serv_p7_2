package es.uniovi.amigos

import android.content.pm.PackageManager
import android.os.Bundle
import android.preference.PreferenceManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MainActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(applicationContext, PreferenceManager.getDefaultSharedPreferences(applicationContext))
        setContentView(R.layout.activity_main)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        val mapController = map.controller
        mapController.setZoom(5.0)
        val startPoint = GeoPoint(48.8583, 2.2944)
        mapController.setCenter(startPoint)

        // Inicializamos el ViewModel
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        viewModel.amigos.observe(this) { listaAmigos ->
            map.overlays.clear()
            if (listaAmigos != null) {
                for (amigo in listaAmigos) {
                    val marker = Marker(map)
                    marker.position = GeoPoint(amigo.lat, amigo.lon)
                    marker.title = "${amigo.name} ${amigo.surname ?: ""}"
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    map.overlays.add(marker)
                }
            }
            map.invalidate()
        }

        checkLocationPermission()
    }

    // --- GESTIÓN DE PERMISOS ---

    private fun checkLocationPermission() {
        val permissions = arrayOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // ¿Tenemos permiso ya?
        if (checkSelfPermission(permissions[0]) == PackageManager.PERMISSION_GRANTED) {
            // SÍ: Arrancamos el GPS del ViewModel directamente
            viewModel.activarGPS()
        } else {
            // NO: Pedimos permiso al usuario
            requestPermissions(permissions, 1)
        }
    }

    // Esta función se ejecuta cuando el usuario pulsa "Permitir" o "Denegar"
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 1) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // El usuario dijo que SÍ -> Arrancamos el GPS
                viewModel.activarGPS()
            }
        }
    }
}