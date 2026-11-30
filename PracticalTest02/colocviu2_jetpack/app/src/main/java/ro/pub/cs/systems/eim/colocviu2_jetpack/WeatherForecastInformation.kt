package ro.pub.cs.systems.eim.colocviu2_jetpack

data class WeatherForecastInformation(
    val temperature: String,
    val windSpeed: String,
    val condition: String,
    val pressure: String,
    val humidity: String
) {
    override fun toString(): String {
        return "Temp: $temperature, Wind: $windSpeed, Condition: $condition, Pressure: $pressure, Humidity: $humidity"
    }
}
