package ro.pub.cs.systems.eim.colocviu2_jetpack

import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.HttpURLConnection
import java.net.Socket
import java.net.URL

class CommunicationThread(
    private val socket: Socket,
    private val weatherCache: HashMap<String, WeatherForecastInformation>
) : Thread() {

    override fun run() {
        try {
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val writer = PrintWriter(socket.getOutputStream(), true)

            val city = reader.readLine()
            val infoType = reader.readLine()

            if (city == null || infoType == null) {
                writer.println("Error: City or information type is missing")
                socket.close()
                return
            }

            Log.d("CommunicationThread", "Received request for $city, type: $infoType")

            val weatherInfo: WeatherForecastInformation?

            synchronized(weatherCache) {
                if (weatherCache.containsKey(city)) {
                    Log.d("CommunicationThread", "Getting info from cache for $city")
                    weatherInfo = weatherCache[city]
                } else {
                    Log.d("CommunicationThread", "Getting info from web for $city")
                    weatherInfo = fetchWeatherFromWeb(city)
                    if (weatherInfo != null) {
                        weatherCache[city] = weatherInfo
                    }
                }
            }

            if (weatherInfo == null) {
                writer.println("Error: Could not retrieve weather information")
            } else {
                val result = when (infoType) {
                    "temperature" -> weatherInfo.temperature
                    "wind_speed" -> weatherInfo.windSpeed
                    "condition" -> weatherInfo.condition
                    "pressure" -> weatherInfo.pressure
                    "humidity" -> weatherInfo.humidity
                    "all" -> weatherInfo.toString()
                    else -> "Error: Unknown information type"
                }
                writer.println(result)
            }
            socket.close()
        } catch (e: Exception) {
            Log.e("CommunicationThread", "Exception: ${e.message}")
        }
    }

    private fun fetchWeatherFromWeb(city: String): WeatherForecastInformation? {
        try {
            val apiKey = "e03c3b32cfb5a6f7069f2ef29237d87e"
            val urlString = "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$apiKey"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val response = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                response.append(line)
            }
            reader.close()

            val jsonObject = JSONObject(response.toString())
            
            val main = jsonObject.getJSONObject("main")
            val temperature = main.getString("temp")
            val pressure = main.getString("pressure")
            val humidity = main.getString("humidity")

            val wind = jsonObject.getJSONObject("wind")
            val windSpeed = wind.getString("speed")

            val weatherArray = jsonObject.getJSONArray("weather")
            val condition = weatherArray.getJSONObject(0).getString("description")

            return WeatherForecastInformation(temperature, windSpeed, condition, pressure, humidity)
        } catch (e: Exception) {
            Log.e("CommunicationThread", "Error fetching weather: ${e.message}")
            return null
        }
    }
}
