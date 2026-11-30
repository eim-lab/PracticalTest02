package ro.pub.cs.systems.eim.colocviu2_kotlin

data class WeatherForecastInformation(
    val temperature: String,
    val windSpeed: String,
    val condition: String,
    val pressure: String,
    val humidity: String
) {
    override fun toString(): String {
        return "Temperature: $temperature\n" +
                "Wind Speed: $windSpeed\n" +
                "Condition: $condition\n" +
                "Pressure: $pressure\n" +
                "Humidity: $humidity"
    }
}
