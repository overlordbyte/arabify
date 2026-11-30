package uz.arabify.ui.screens.pronounce

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.webkit.WebViewAssetLoader
import uz.arabify.ui.theme.AppTheme
import uz.arabify.ui.theme.TextStyles

/**
 * 3D bosh modeli. Ichida WebView bor, u assets/head/head.html sahifasini ochadi.
 * Sahifa prototipdagi three.js ko'rsatuvchisini ishlatadi, shuning uchun model aynan bir xil.
 *
 * Har bir parametr o'zgarganda, JavaScript funksiyasi chaqiriladi.
 *
 * @param pose   Og'iz holati: "rest", "release" yoki harfga xos holat (masalan "bilabial").
 * @param slow   Sekin rejim: harakat ikki baravar uzoq davom etadi.
 * @param view   Kamera: "front", "mouth" yoki "side".
 * @param cut    Yon kesim (boshni yarmidan kesib ko'rsatish).
 * @param skin, bone, teeth  Qaysi qatlamlar ko'rinsin.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HeadModelView(
    pose: String,
    slow: Boolean,
    view: String,
    cut: Boolean,
    skin: Boolean,
    bone: Boolean,
    teeth: Boolean,
    modifier: Modifier = Modifier,
) {
    // Android Studio'dagi Preview WebView'ni chiza olmaydi: o'rniga yozuv ko'rsatamiz.
    if (LocalInspectionMode.current) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(text = "3D model", style = TextStyles.small, color = AppTheme.colors.textSecondary)
        }
        return
    }

    var webView by remember { mutableStateOf<WebView?>(null) }
    var ready by remember { mutableStateOf(false) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { context ->
                // assets papkasidagi fayllarni xavfsiz "https://appassets.androidplatform.net/assets/..." manzilida beradi.
                val assetLoader = WebViewAssetLoader.Builder()
                    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                    .build()

                WebView(context).apply {
                    setBackgroundColor(Color.TRANSPARENT)
                    settings.javaScriptEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                            return assetLoader.shouldInterceptRequest(request.url)
                        }
                    }
                    // Model yuklanganda sahifa Android.onReady() ni chaqiradi.
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onReady() {
                                Handler(Looper.getMainLooper()).post { ready = true }
                            }
                        },
                        "Android",
                    )
                    loadUrl("https://appassets.androidplatform.net/assets/head/head.html")
                    webView = this
                }
            },
            modifier = androidx.compose.ui.Modifier.matchParentSize(),
        )

        if (!ready) {
            CircularProgressIndicator(color = AppTheme.colors.primary)
        }
    }

    // Har bir parametr o'zgarsa, modelga xabar beramiz.
    val duration = if (slow) 900 else 450
    LaunchedEffect(webView, ready, pose) {
        if (ready) webView?.evaluateJavascript("head.setPose('$pose', $duration)", null)
    }
    LaunchedEffect(webView, ready, view) {
        if (ready) webView?.evaluateJavascript("head.setView('$view')", null)
    }
    LaunchedEffect(webView, ready, cut) {
        if (ready) webView?.evaluateJavascript("head.setCut($cut)", null)
    }
    LaunchedEffect(webView, ready, skin, bone, teeth) {
        if (ready) webView?.evaluateJavascript("head.setLayers({skin: $skin, bone: $bone, teeth: $teeth})", null)
    }
}
