package ro.pub.cs.systems.eim.colocviu2_jetpack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private var serverThread: ServerThread? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WeatherApp()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serverThread?.stopServer()
    }

    @Composable
    fun WeatherApp() {
        var serverPort by remember { mutableStateOf("") }
        var isServerStarted by remember { mutableStateOf(false) }
        var serverStatusMessage by remember { mutableStateOf("") }

        var clientAddress by remember { mutableStateOf("127.0.0.1") }
        var clientPort by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        var infoType by remember { mutableStateOf("") }
        var resultText by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Server Settings",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            TextField(
                value = serverPort,
                onValueChange = { serverPort = it },
                placeholder = { Text("Server Port") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    if (serverPort.isNotEmpty()) {
                        serverThread = ServerThread(serverPort.toInt())
                        serverThread?.start()
                        isServerStarted = true
                        serverStatusMessage = "Server started on port $serverPort"
                    } else {
                        serverStatusMessage = "Please enter a valid port"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isServerStarted
            ) {
                Text("Start Server")
            }

            if (serverStatusMessage.isNotEmpty()) {
                Text(
                    text = serverStatusMessage,
                    color = if (isServerStarted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Client Settings",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            TextField(
                value = clientAddress,
                onValueChange = { clientAddress = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )
            
            TextField(
                value = clientPort,
                onValueChange = { clientPort = it },
                placeholder = { Text("Client Port") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )
            
            TextField(
                value = city,
                onValueChange = { city = it },
                placeholder = { Text("City") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.LightGray
                )
            )
            
            TextField(
                value = infoType,
                onValueChange = { infoType = it },
                placeholder = { Text("Information Type (all, temperature, wind_speed, condition, pressure, humidity)") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Black
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (clientAddress.isNotEmpty() && clientPort.isNotEmpty() && city.isNotEmpty() && infoType.isNotEmpty()) {
                        val clientThread = ClientThread(
                            clientAddress,
                            clientPort.toInt(),
                            city,
                            infoType
                        ) { response ->
                            resultText = response
                        }
                        clientThread.start()
                    } else {
                        resultText = "Please fill all fields"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Get Weather Info")
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Result",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = resultText,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
