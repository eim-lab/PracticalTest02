package ro.pub.cs.systems.eim.colocviu2_jetpack

import android.os.Handler
import android.os.Looper
import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

class ClientThread(
    private val address: String,
    private val port: Int,
    private val city: String,
    private val informationType: String,
    private val onResult: (String) -> Unit
) : Thread() {

    override fun run() {
        val handler = Handler(Looper.getMainLooper())
        try {
            val socket = Socket(address, port)
            val writer = PrintWriter(socket.getOutputStream(), true)
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))

            writer.println(city)
            writer.println(informationType)

            val response = reader.readText()
            handler.post {
                onResult(response)
            }
            
            socket.close()
        } catch (e: Exception) {
            Log.e("ClientThread", "Exception: ${e.message}")
            handler.post {
                onResult("Error: ${e.message}")
            }
        }
    }
}
