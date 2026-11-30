package ro.pub.cs.systems.eim.colocviu2_kotlin

import android.util.Log
import android.widget.TextView
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

class ClientThread(
    private val address: String,
    private val port: Int,
    private val city: String,
    private val informationType: String,
    private val weatherForecastTextView: TextView
) : Thread() {

    private var socket: Socket? = null

    override fun run() {
        try {
            // 4a) [15%] Să se acceseze funcționalitatea oferită de server prin intermediul unui client, implementat în cadrul aceleiași aplicații Android.
            socket = Socket(address, port)
            if (socket == null) {
                Log.e(Constants.DEBUG_TAG, "[CLIENT THREAD] Could not create socket!")
                return
            }

            val bufferedReader = BufferedReader(InputStreamReader(socket!!.getInputStream()))
            val printWriter = PrintWriter(socket!!.getOutputStream(), true)

            printWriter.println(city)
            printWriter.flush()
            printWriter.println(informationType)
            printWriter.flush()

            var weatherInformation: String? = ""
            var line: String?
            while (bufferedReader.readLine().also { line = it } != null) {
                weatherInformation += line + "\n"
            }

            weatherForecastTextView.post {
                weatherForecastTextView.text = weatherInformation
            }

        } catch (ioException: IOException) {
            Log.e(Constants.DEBUG_TAG, "[CLIENT THREAD] An exception has occurred: ${ioException.message}")
            if (Constants.DEBUG_TAG != null) {
                ioException.printStackTrace()
            }
        } finally {
            if (socket != null) {
                try {
                    socket?.close()
                } catch (ioException: IOException) {
                    Log.e(Constants.DEBUG_TAG, "[CLIENT THREAD] An exception has occurred: ${ioException.message}")
                    if (Constants.DEBUG_TAG != null) {
                        ioException.printStackTrace()
                    }
                }
            }
        }
    }
}
