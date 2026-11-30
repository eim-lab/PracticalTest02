package ro.pub.cs.systems.eim.colocviu2_kotlin

import android.util.Log
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.PrintWriter
import java.lang.StringBuilder
import java.net.HttpURLConnection
import java.net.Socket
import java.net.URL

class CommunicationThread(private val serverThread: ServerThread, private val socket: Socket) : Thread() {

    override fun run() {
        if (socket == null) {
            Log.e(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] Socket is null!")
            return
        }
        try {
            val bufferedReader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val printWriter = PrintWriter(socket.getOutputStream(), true)

            Log.i(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] Waiting for parameters from client (city / information type!")
            // 3c) [5%] prelucrarea unei cereri provenite de la client;
            val city = bufferedReader.readLine()
            val informationType = bufferedReader.readLine()

            if (city == null || city.isEmpty() || informationType == null || informationType.isEmpty()) {
                Log.e(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] Error receiving parameters from client (city / information type!")
                return
            }

            val data = serverThread.data
            var weatherForecastInformation: WeatherForecastInformation? = null
            // 3a) [10%] gestiunea obiectului local cu informațiile meteorologice solicitate anterior (verificare cache);
            if (data.containsKey(city)) {
                Log.i(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] Getting the information from the cache...")
                weatherForecastInformation = data[city]
            } else {
                Log.i(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] Getting the information from the webservice...")
                // 3b) [20%] preluarea informațiilor meteorologice prin accesarea serviciului Internet;
                val urlString = "${Constants.WEB_SERVICE_ADDRESS}?q=$city&APPID=${Constants.WEB_SERVICE_API_KEY}&units=${Constants.UNITS}"
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connect()

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseReader = BufferedReader(InputStreamReader(connection.inputStream))
                    val responseStringBuilder = StringBuilder()
                    var line: String?
                    while (responseReader.readLine().also { line = it } != null) {
                        responseStringBuilder.append(line)
                    }
                    responseReader.close()
                    val pageSourceCode = responseStringBuilder.toString()

                    val content = JSONObject(pageSourceCode)
                    val weatherArray = content.getJSONArray("weather")
                    val condition = if (weatherArray.length() > 0) {
                        weatherArray.getJSONObject(0).getString("main")
                    } else {
                        Constants.EMPTY_STRING
                    }

                    val mainObject = content.getJSONObject("main")
                    val temperature = mainObject.getString("temp")
                    val pressure = mainObject.getString("pressure")
                    val humidity = mainObject.getString("humidity")

                    val windObject = content.getJSONObject("wind")
                    val windSpeed = windObject.getString("speed")

                    weatherForecastInformation = WeatherForecastInformation(
                        temperature, windSpeed, condition, pressure, humidity
                    )
                    serverThread.data[city] = weatherForecastInformation
                } else {
                    Log.e(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] Error getting info from webservice, code: $responseCode")
                }
            }

            if (weatherForecastInformation == null) {
                Log.e(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] Weather Forecast Information is null!")
                return
            }

            val result = when (informationType) {
                "all" -> weatherForecastInformation.toString()
                "temperature" -> weatherForecastInformation.temperature
                "wind_speed" -> weatherForecastInformation.windSpeed
                "condition" -> weatherForecastInformation.condition
                "pressure" -> weatherForecastInformation.pressure
                "humidity" -> weatherForecastInformation.humidity
                else -> "Wrong information type (all / temperature / wind_speed / condition / pressure / humidity)!"
            }
            
            // 3d) [5%] transmiterea unui răspuns către clienți.
            printWriter.println(result)
            printWriter.flush()

        } catch (ioException: IOException) {
            Log.e(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] An exception has occurred: ${ioException.message}")
            if (Constants.DEBUG_TAG != null) {
                ioException.printStackTrace()
            }
        } catch (jsonException: JSONException) {
            Log.e(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] An exception has occurred: ${jsonException.message}")
            if (Constants.DEBUG_TAG != null) {
                jsonException.printStackTrace()
            }
        } finally {
            try {
                socket.close()
            } catch (ioException: IOException) {
                Log.e(Constants.DEBUG_TAG, "[COMMUNICATION THREAD] An exception has occurred: ${ioException.message}")
                if (Constants.DEBUG_TAG != null) {
                    ioException.printStackTrace()
                }
            }
        }
    }
}
