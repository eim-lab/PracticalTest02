package ro.pub.cs.systems.eim.colocviu2_kotlin

import android.util.Log
import java.io.IOException
import java.net.ServerSocket
import java.net.Socket

class ServerThread(private val port: Int) : Thread() {

    private var serverSocket: ServerSocket? = null
    // 3a) [10%] gestiunea obiectului local cu informațiile meteorologice solicitate anterior;
    val data: HashMap<String, WeatherForecastInformation> = HashMap()

    override fun run() {
        try {
            serverSocket = ServerSocket(port)
            while (!currentThread().isInterrupted) {
                Log.i(Constants.DEBUG_TAG, "[SERVER THREAD] Waiting for a client connection...")
                val socket = serverSocket?.accept()
                Log.i(Constants.DEBUG_TAG, "[SERVER THREAD] A connection request was received from ${socket?.inetAddress}:${socket?.port}")
                if (socket != null) {
                    val communicationThread = CommunicationThread(this, socket)
                    communicationThread.start()
                }
            }
        } catch (clientProtocolException: IOException) {
            Log.e(Constants.DEBUG_TAG, "[SERVER THREAD] An exception has occurred: ${clientProtocolException.message}")
            if (Constants.DEBUG_TAG != null) {
                clientProtocolException.printStackTrace()
            }
        }
    }

    fun stopThread() {
        interrupt()
        if (serverSocket != null) {
            try {
                serverSocket?.close()
            } catch (ioException: IOException) {
                Log.e(Constants.DEBUG_TAG, "[SERVER THREAD] An exception has occurred: ${ioException.message}")
                if (Constants.DEBUG_TAG != null) {
                    ioException.printStackTrace()
                }
            }
        }
    }
}
