package es.uniovi.amigos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _amigos = MutableLiveData<List<Amigo>>()
    val amigos: LiveData<List<Amigo>> = _amigos

    // Asegúrate de que este ID existe en tu base de datos (Pepe = 1)
    private val myId = 1

    init {
        startPolling()
    }

    fun activarGPS() {
        startTrackingGPS()
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                try {
                    val lista = RetrofitClient.api.listAmigos()
                    _amigos.value = lista
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(5000)
            }
        }
    }

    private fun startTrackingGPS() {
        // Usamos try-catch por si acaso fallan los permisos en tiempo de ejecución
        try {
            val locationFlow = LocationFlow(getApplication()).locationFlow

            viewModelScope.launch {
                locationFlow.collect { location ->
                    try {
                        val yo = Amigo(
                            id = myId,
                            name = "Yo",
                            lat = location.latitude,
                            lon = location.longitude
                        )
                        RetrofitClient.api.updateAmigo(myId.toString(), yo)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}