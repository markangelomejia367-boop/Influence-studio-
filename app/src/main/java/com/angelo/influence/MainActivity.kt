package com.angelo.influence

import android.accounts.Account
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.webkit.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.ComponentActivity
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.credentials.*
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewAssetLoader
import com.google.android.gms.auth.api.identity.*
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.*
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private var email: String? = null
    private var pendingAction = ""
    private var pendingPayload = ""
    private var busy = false
    private val authLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        try { finishAuthorization(Identity.getAuthorizationClient(this).getAuthorizationResultFromIntent(result.data)) }
        catch (_: Exception) { busy = false; emit("error", "Drive authorization was cancelled or failed. Try again.") }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.setPadding(0, 0, 0, 0)
        web.setOnApplyWindowInsetsListener { view, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            }
            insets
        }
        val loader = WebViewAssetLoader.Builder().addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this)).build()
        web.settings.apply {
            javaScriptEnabled = true; domStorageEnabled = true
            allowFileAccess = false; allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportMultipleWindows(false)
        }
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        web.webChromeClient = WebChromeClient()
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                return loader.shouldInterceptRequest(request.url) ?: WebResourceResponse("text/plain", "UTF-8", 403, "Blocked", emptyMap(), "Blocked".byteInputStream())
            }
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val u = request.url
                if (u.scheme == "https" && u.host == "appassets.androidplatform.net") return false
                if (u.scheme == "https" && request.isForMainFrame) {
                    try { startActivity(Intent(Intent.ACTION_VIEW, u)) } catch (_: Exception) { emit("error", "No browser is available.") }
                }
                return true
            }
        }
        web.addJavascriptInterface(Bridge(), "AndroidApp")
        setContentView(web)
        web.requestApplyInsets()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { if (web.canGoBack()) web.goBack() else finish() }
        })
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }
    private fun emit(type: String, value: String) = runOnUiThread {
        val message = JSONObject().put("type", type).put("value", value).toString()
        web.evaluateJavascript("window.nativeEvent($message)", null)
    }
    inner class Bridge {
        @JavascriptInterface fun isDemoBuild(): Boolean = BuildConfig.DEMO_MODE
        @JavascriptInterface fun signIn() = runOnUiThread {
            if (BuildConfig.DEMO_MODE) { emit("error", "Google sign-in is disabled in the Demo build. Use the Standard build after OAuth setup."); return@runOnUiThread }
            if (busy) return@runOnUiThread
            if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) { emit("error", "Google sign-in needs the project's OAuth client ID. See the setup guide."); return@runOnUiThread }
            busy = true
            lifecycleScope.launch {
                try {
                    val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
                    val result = CredentialManager.create(this@MainActivity).getCredential(this@MainActivity, GetCredentialRequest.Builder().addCredentialOption(option).build())
                    val credential = result.credential as? CustomCredential ?: error("Unsupported credential")
                    require(credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
                    val google = GoogleIdTokenCredential.createFrom(credential.data)
                    email = google.id
                    emit("signedIn", JSONObject().put("email", google.id).put("name", google.displayName ?: "Learner").toString())
                } catch (_: Exception) { emit("error", "Google sign-in was cancelled or failed. Check OAuth configuration and try again.") }
                finally { busy = false }
            }
        }
        @JavascriptInterface fun signOut() = runOnUiThread {
            email = null
            lifecycleScope.launch { try { CredentialManager.create(this@MainActivity).clearCredentialState(ClearCredentialStateRequest()) } catch (_: Exception) {} }
            emit("signedOut", "")
        }
        @JavascriptInterface fun drive(action: String, payload: String) = runOnUiThread {
            if (BuildConfig.DEMO_MODE) { emit("error", "Drive cloud backup is disabled in the Demo build. Your progress is saved locally on this device."); return@runOnUiThread }
            if (busy) { emit("error", "Another account or sync operation is running."); return@runOnUiThread }
            val account = email ?: run { emit("error", "Sign in before accessing Drive."); return@runOnUiThread }
            if (action !in listOf("save", "restore", "delete") || payload.length > 200000) { emit("error", "Invalid sync request."); return@runOnUiThread }
            pendingAction = action; pendingPayload = payload; busy = true
            val request = AuthorizationRequest.builder().setAccount(Account(account, "com.google"))
                .setRequestedScopes(listOf(Scope("https://www.googleapis.com/auth/drive.appdata"))).build()
            Identity.getAuthorizationClient(this@MainActivity).authorize(request)
                .addOnSuccessListener { result ->
                    if (result.hasResolution()) authLauncher.launch(IntentSenderRequest.Builder(result.pendingIntent!!.intentSender).build())
                    else finishAuthorization(result)
                }.addOnFailureListener { busy = false; emit("error", "Drive permission could not be obtained.") }
        }
    }
    private fun finishAuthorization(result: AuthorizationResult) {
        val token = result.accessToken ?: run { busy = false; emit("error", "Drive access was not granted."); return }
        val action = pendingAction; val payload = pendingPayload
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { syncDrive(token, action, payload) }
                emit(action, response)
            } catch (_: Exception) { emit("error", "Drive operation failed. Your local progress is safe. Check connectivity and permission, then retry.") }
            finally { busy = false; pendingPayload = "" }
        }
    }
    private fun http(token: String, method: String, url: String, body: String? = null, type: String = "application/json"): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method; connection.connectTimeout = 15000; connection.readTimeout = 15000
            connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) { connection.doOutput = true; connection.setRequestProperty("Content-Type", type); connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) } }
            require(connection.responseCode in 200..299) { "Drive request failed" }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally { connection.disconnect() }
    }
    private fun syncDrive(token: String, action: String, payload: String): String {
        val query = URLEncoder.encode("name = 'influence-progress-v1.json' and trashed = false", "UTF-8")
        val files = JSONObject(http(token, "GET", "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=$query&fields=files(id)&pageSize=100")).getJSONArray("files")
        if (action == "delete") {
            for (i in 0 until files.length()) http(token, "DELETE", "https://www.googleapis.com/drive/v3/files/${files.getJSONObject(i).getString("id")}")
            return "Cloud backup deleted."
        }
        val id = if (files.length() > 0) files.getJSONObject(0).getString("id") else null
        if (action == "restore") return if (id == null) "" else http(token, "GET", "https://www.googleapis.com/drive/v3/files/$id?alt=media")
        require(JSONObject(payload).getInt("version") == 1)
        if (id != null) http(token, "PATCH", "https://www.googleapis.com/upload/drive/v3/files/$id?uploadType=media", payload)
        else {
            val boundary = "influence_${java.util.UUID.randomUUID()}"
            val metadata = JSONObject().put("name", "influence-progress-v1.json").put("parents", org.json.JSONArray().put("appDataFolder")).toString()
            val body = "--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$metadata\r\n--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$payload\r\n--$boundary--\r\n"
            http(token, "POST", "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart", body, "multipart/related; boundary=$boundary")
        }
        return "Backup saved to your private Drive app folder."
    }
    override fun onDestroy() { web.removeJavascriptInterface("AndroidApp"); web.destroy(); super.onDestroy() }
}
