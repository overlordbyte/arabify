package uz.arabify.data

import android.content.Context
import org.json.JSONObject

/** Telegram orqali kirishning birinchi bosqichi natijasi. */
data class LoginStart(val loginToken: String, val botUrl: String)

/**
 * Kirish: telefon -> Telegram bot -> 6 xonali kod -> tokenlar.
 * Tokenlar telefonning yopiq SharedPreferences'ida saqlanadi (boshqa ilova o'qiy olmaydi).
 */
class AuthRepository(context: Context) {

    private val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    val isLoggedIn: Boolean
        get() = prefs.getString("refresh", null) != null

    /** Telefon raqamni yuboradi. Qaytgan havolani ochib, botda "Raqamni ulashish" bosiladi. */
    fun start(phone: String): LoginStart {
        val r = ApiClient.post("/api/auth/start", JSONObject().put("phone", phone))
        prefs.edit().putString("loginToken", r.getString("loginToken")).apply()
        return LoginStart(r.getString("loginToken"), r.getString("botUrl"))
    }

    /** Bot kodni yuborganini tekshiradi: WAITING_CONTACT, CODE_SENT, USED, FAILED, EXPIRED. */
    fun status(): String {
        val token = prefs.getString("loginToken", null) ?: return "EXPIRED"
        return ApiClient.post("/api/auth/status", JSONObject().put("loginToken", token)).getString("status")
    }

    /** Kodni tasdiqlaydi va tokenlarni saqlaydi. [name] bo'sh bo'lmasa profilga yoziladi. */
    fun verify(code: String, name: String) {
        val token = prefs.getString("loginToken", null) ?: throw ApiException(400, "Avval telefon raqamni yuboring")
        val r = ApiClient.post("/api/auth/verify", JSONObject().put("loginToken", token).put("code", code))
        prefs.edit()
            .putString("access", r.getString("accessToken"))
            .putString("refresh", r.getString("refreshToken"))
            .remove("loginToken")
            .apply()
        if (name.isNotBlank()) {
            runCatching {
                ApiClient.patch("/api/app/me", JSONObject().put("fullName", name.trim()), r.getString("accessToken"))
            }
        }
    }

    /** Chiqish: serverga bildirib, keyin tokenlarni o'chiradi (server xato bersa ham o'chadi). */
    fun logOut() {
        val refresh = prefs.getString("refresh", null)
        prefs.edit().clear().apply()
        if (refresh != null) {
            Thread {
                runCatching { ApiClient.post("/api/auth/logout", JSONObject().put("refreshToken", refresh)) }
            }.start()
        }
    }
}
