import java.net.URL
import java.net.HttpURLConnection

fun main() {
    try {
        val url = URL("https://api.aladhan.com/v1/timingsByCity?city=Istanbul&country=Turkey&method=13")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        val response = conn.inputStream.bufferedReader().use { it.readText() }
        println(response.substring(0, 200))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
