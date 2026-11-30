package ro.pub.cs.systems.eim.colocviu2_kotlin

/**
 * Manual steps for the exam:
 * 1. a) Github repo PracticalTest02 with README, .gitignore, LICENSE.
 * 1. b) Download repo to local disk.
 * 1. c) Create Android project with matching name, package, API 16, etc.
 * 4. b) Query server via telnet/nc and monitor response times.
 * 5. Commit to Github.
 * 6. & 7. DNS-SD advertisement on local Linux.
 */

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var serverThread: ServerThread? = null
    private var clientThread: ClientThread? = null

    private lateinit var serverPortEditText: EditText
    private lateinit var connectButton: Button
    
    private lateinit var clientAddressEditText: EditText
    private lateinit var clientPortEditText: EditText
    private lateinit var cityEditText: EditText
    private lateinit var informationTypeEditText: EditText
    private lateinit var getWeatherButton: Button
    private lateinit var weatherForecastTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 2. [15%] Să se implementeze o interfață grafică minimală pentru aplicația client-server.
        setContentView(R.layout.activity_main)

        serverPortEditText = findViewById(R.id.server_port_edit_text)
        connectButton = findViewById(R.id.connect_button)
        
        clientAddressEditText = findViewById(R.id.client_address_edit_text)
        clientPortEditText = findViewById(R.id.client_port_edit_text)
        cityEditText = findViewById(R.id.city_edit_text)
        informationTypeEditText = findViewById(R.id.information_type_edit_text)
        getWeatherButton = findViewById(R.id.get_weather_button)
        weatherForecastTextView = findViewById(R.id.weather_forecast_text_view)

        connectButton.setOnClickListener {
            val serverPort = serverPortEditText.text.toString()
            if (serverPort.isEmpty()) {
                Toast.makeText(applicationContext, "[MAIN ACTIVITY] Server port should be filled!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            serverThread = ServerThread(serverPort.toInt())
            if (serverThread?.data != null) {
                serverThread?.start()
                Log.i(Constants.DEBUG_TAG, "Server thread started")
                Toast.makeText(applicationContext, "Server thread started", Toast.LENGTH_SHORT).show()
            } else {
                Log.e(Constants.DEBUG_TAG, "[MAIN ACTIVITY] Could not create server thread!")
            }
        }

        getWeatherButton.setOnClickListener {
            // 4. Să se implementeze funcționalitatea specifică clientului.
            val clientAddress = clientAddressEditText.text.toString()
            val clientPort = clientPortEditText.text.toString()
            if (clientAddress.isEmpty() || clientPort.isEmpty()) {
                Toast.makeText(applicationContext, "[MAIN ACTIVITY] Client connection parameters should be filled!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (serverThread == null || !serverThread!!.isAlive) {
                Toast.makeText(applicationContext, "[MAIN ACTIVITY] There is no server to connect to!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val city = cityEditText.text.toString()
            val informationType = informationTypeEditText.text.toString()
            if (city.isEmpty() || informationType.isEmpty()) {
                Toast.makeText(applicationContext, "[MAIN ACTIVITY] Parameters from client (city / information type) should be filled", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            weatherForecastTextView.text = Constants.EMPTY_STRING

            clientThread = ClientThread(clientAddress, clientPort.toInt(), city, informationType, weatherForecastTextView)
            clientThread?.start()
        }
    }

    override fun onDestroy() {
        Log.i(Constants.DEBUG_TAG, "[MAIN ACTIVITY] onDestroy() callback method has been invoked")
        if (serverThread != null) {
            serverThread?.stopThread()
        }
        super.onDestroy()
    }
}
