package uz.arabify.data

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import uz.arabify.BuildConfig

/** Server xato qaytarganda (4xx/5xx). [message] foydalanuvchiga ko'rsatishga yaroqli. */
class ApiException(val status: Int, override val message: String) : Exception(message)

/**
 * Backend bilan JSON orqali gaplashadi. Qo'shimcha kutubxona yo'q: faqat Android'ning o'zi.
 * Chaqiruvlar bloklaydi, shuning uchun ularni fon oqimida (Dispatchers.IO) chaqiring.
 */
object ApiClient {

    fun get(path: String, token: String? = null): JSONObject = call("GET", path, null, token)

    fun post(path: String, body: JSONObject, token: String? = null): JSONObject = call("POST", path, body, token)

    fun patch(path: String, body: JSONObject, token: String? = null): JSONObject = call("PATCH", path, body, token)

    private fun call(method: String, path: String, body: JSONObject?, token: String?): JSONObject {
        val conn = URL(BuildConfig.API_BASE_URL + path).openConnection() as HttpURLConnection
        try {
            // Android'ning HttpURLConnection'i PATCH ni qo'llaydi (OkHttp asosida).
            conn.requestMethod = method
            conn.connectTimeout = 10_000
            conn.readTimeout = 20_000
            conn.setRequestProperty("Accept", "application/json")
            if (token != null) conn.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val msg = runCatching { JSONObject(text).optString("error") }.getOrNull()
                throw ApiException(status, if (msg.isNullOrBlank()) "Xatolik ($status)" else msg)
            }
            return if (text.isBlank()) JSONObject() else JSONObject(text)
        } finally {
            conn.disconnect()
        }
    }
}
