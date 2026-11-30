package ro.pub.cs.systems.eim.colocviu2_jetpack

import android.util.Log
import java.net.ServerSocket

class ServerThread(private val port: Int) : Thread() {
    private var serverSocket: ServerSocket? = null
    private val weatherCache = HashMap<String, WeatherForecastInformation>()
    @Volatile var isRunning = true

    override fun run() {
        try {
            serverSocket = ServerSocket(port)
            Log.d("ServerThread", "Server started on port $port")
            while (isRunning) {
                val socket = serverSocket?.accept()
                socket?.let {
                    CommunicationThread(it, weatherCache).start()
                }
            }
        } catch (e: Exception) {
            Log.e("ServerThread", "Exception: ${e.message}")
        }
    }

    fun stopServer() {
        isRunning = false
        serverSocket?.close()
    }
}
