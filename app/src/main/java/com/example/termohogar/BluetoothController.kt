package com.example.termohogar

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.os.Handler
import android.os.Looper
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothController(private val context: Context) {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter

    private var socket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var outputStream: OutputStream? = null

    @Volatile
    private var mantenerConexion = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val uuidSPP: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    @SuppressLint("MissingPermission")
    fun conectar(
        nombreDispositivo: String,
        onEstadoCambiado: (String) -> Unit,
        onDatoRecibido: (String) -> Unit
    ) {
        if (mantenerConexion) return
        mantenerConexion = true

        Thread {
            while (mantenerConexion) {
                try {
                    val dispositivo = bluetoothAdapter?.bondedDevices?.find { it.name == nombreDispositivo }
                    if (dispositivo == null) {
                        notificarEstado(onEstadoCambiado, "No emparejado")
                        Thread.sleep(3000)
                        continue
                    }

                    notificarEstado(onEstadoCambiado, "Conectando...")
                    val nuevoSocket = dispositivo.createRfcommSocketToServiceRecord(uuidSPP)
                    bluetoothAdapter?.cancelDiscovery()
                    nuevoSocket.connect()

                    socket = nuevoSocket
                    inputStream = nuevoSocket.inputStream
                    outputStream = nuevoSocket.outputStream
                    notificarEstado(onEstadoCambiado, "Conectado")

                    // Escuchar datos mientras la conexión esté activa
                    val reader = inputStream!!.bufferedReader()
                    while (mantenerConexion) {
                        val linea = reader.readLine() ?: throw IOException("Conexión cerrada")
                        if (linea.isNotBlank()) {
                            mainHandler.post { onDatoRecibido(linea.trim()) }
                        }
                    }
                } catch (e: Exception) {
                    cerrarSocketSilencioso()
                    if (mantenerConexion) {
                        notificarEstado(onEstadoCambiado, "Reconectando...")
                        try {
                            Thread.sleep(3000) // Espera 3 segundos antes de reintentar
                        } catch (_: InterruptedException) {
                            break
                        }
                    }
                }
            }
            notificarEstado(onEstadoCambiado, "Desconectado")
        }.start()
    }

    fun enviarComando(comando: String) {
        Thread {
            try {
                outputStream?.write(comando.toByteArray())
                outputStream?.flush()
            } catch (_: IOException) {
                // Si falla al enviar, el hilo de lectura detectará la caída y reconectará solo
            }
        }.start()
    }

    fun desconectar() {
        mantenerConexion = false
        cerrarSocketSilencioso()
    }

    private fun cerrarSocketSilencioso() {
        try { inputStream?.close() } catch (_: Exception) {}
        try { outputStream?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        inputStream = null
        outputStream = null
        socket = null
    }

    private fun notificarEstado(callback: (String) -> Unit, estado: String) {
        mainHandler.post { callback(estado) }
    }
}