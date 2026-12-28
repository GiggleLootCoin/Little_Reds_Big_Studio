package com.littleredbigstudio.data

import com.littleredbigstudio.BuildConfig
import com.littleredbigstudio.model.BuddyMessage
import com.littleredbigstudio.model.CreatorProfile
import com.littleredbigstudio.model.StationItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class AuthResult(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
    val displayName: String,
)

data class PublicStationResult(
    val profile: CreatorProfile,
    val items: List<StationItem>,
)

/**
 * Optional Supabase REST client matching src/lib/supabase-rest.ts.
 * Credentials are injected via BuildConfig from .env / AI Studio Secrets.
 * When unconfigured, the app runs seamlessly in local-first mode.
 */
class SupabaseRepository {
    private val baseUrl: String = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val anonKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()
    private val json = Json { ignoreUnknownKeys = true }
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
    private val chatClient = client.newBuilder()
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && anonKey.isNotBlank()

    suspend fun chatWithBuddy(messages: List<BuddyMessage>, accessToken: String): Result<String> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) {
                return@withContext Result.failure(
                    IllegalStateException("Live AI is not configured in this build. Set the Supabase URL and publishable key."),
                )
            }
            if (accessToken.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Sign in to your Studio account to use live AI chat."),
                )
            }
            runCatching {
                val payload = buildJsonObject {
                    put(
                        "messages",
                        JsonArray(
                            messages.takeLast(20).map { message ->
                                buildJsonObject {
                                    put("role", if (message.isUser) "user" else "model")
                                    put("content", message.content)
                                }
                            },
                        ),
                    )
                }.toString()
                val req = Request.Builder()
                    .url("$baseUrl/functions/v1/buddy-chat")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer $accessToken")
                    .post(payload.toRequestBody(jsonMedia))
                    .build()
                chatClient.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    val obj = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException(
                            obj?.get("error")?.jsonPrimitive?.contentOrNull
                                ?: "Live AI request failed (${resp.code}).",
                        )
                    }
                    obj?.get("reply")?.jsonPrimitive?.contentOrNull
                        ?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("Live AI returned an empty reply.")
                }
            }
        }

    suspend fun signIn(email: String, password: String): Result<AuthResult> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(
                IllegalStateException("Cloud sync is not configured in this build. Set SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY in AI Studio Secrets."),
            )
        }
        runCatching {
            val payload = buildJsonObject {
                put("email", email)
                put("password", password)
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=password")
                .addHeader("apikey", anonKey)
                .post(payload.toRequestBody(jsonMedia))
                .build()
            executeAuthRequest(req, email)
        }
    }

    suspend fun signUp(email: String, password: String, displayName: String): Result<AuthResult> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) {
                return@withContext Result.failure(
                    IllegalStateException("Cloud sync is not configured in this build. Set SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY in AI Studio Secrets."),
                )
            }
            runCatching {
                val payload = buildJsonObject {
                    put("email", email)
                    put("password", password)
                    put("data", buildJsonObject { put("display_name", displayName) })
                }.toString()
                val req = Request.Builder()
                    .url("$baseUrl/auth/v1/signup")
                    .addHeader("apikey", anonKey)
                    .post(payload.toRequestBody(jsonMedia))
                    .build()
                executeAuthRequest(req, email, fallbackName = displayName)
            }
        }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(
                IllegalStateException("Cloud sync is not configured in this build."),
            )
        }
        runCatching {
            val payload = buildJsonObject { put("email", email) }.toString()
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/recover")
                .addHeader("apikey", anonKey)
                .post(payload.toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Password reset failed (${resp.code}).")
                }
            }
        }
    }

    suspend fun fetchPublicStation(handle: String): Result<PublicStationResult?> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) {
                return@withContext Result.success(null)
            }
            runCatching {
                val safeHandle = handle.trim().lowercase()
                val profileReq = Request.Builder()
                    .url("$baseUrl/rest/v1/profiles?handle=eq.$safeHandle&is_public=eq.true&limit=1")
                    .addHeader("apikey", anonKey)
                    .get()
                    .build()
                val profileObj: JsonObject? = client.newCall(profileReq).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    val arr = json.parseToJsonElement(body) as? JsonArray
                    arr?.firstOrNull()?.jsonObject
                }
                if (profileObj == null) return@runCatching null
                val userId = profileObj["id"]?.jsonPrimitive?.contentOrNull ?: return@runCatching null
                val profile = CreatorProfile(
                    id = userId,
                    displayName = profileObj["display_name"]?.jsonPrimitive?.contentOrNull ?: "Creator",
                    handle = profileObj["handle"]?.jsonPrimitive?.contentOrNull ?: safeHandle,
                    stationName = profileObj["station_name"]?.jsonPrimitive?.contentOrNull ?: "Official Station",
                    bio = profileObj["bio"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    websiteUrl = profileObj["website_url"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    isPublic = true,
                )
                val itemsReq = Request.Builder()
                    .url("$baseUrl/rest/v1/station_items?user_id=eq.$userId&visibility=eq.public&order=sort_order.asc,created_at.desc")
                    .addHeader("apikey", anonKey)
                    .get()
                    .build()
                val items: List<StationItem> = client.newCall(itemsReq).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val body = resp.body?.string().orEmpty()
                    val arr = json.parseToJsonElement(body) as? JsonArray ?: return@use emptyList()
                    arr.mapNotNull { elem ->
                        val obj = elem.jsonObject
                        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                        val title = obj["title"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                        val assetUrl = obj["asset_url"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                        StationItem(
                            id = id,
                            kind = obj["kind"]?.jsonPrimitive?.contentOrNull ?: "music",
                            title = title,
                            description = obj["description"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                            assetUrl = assetUrl,
                            visibility = obj["visibility"]?.jsonPrimitive?.contentOrNull ?: "public",
                        )
                    }
                }
                PublicStationResult(profile = profile, items = items)
            }
        }

    private fun executeAuthRequest(req: Request, email: String, fallbackName: String = "Creator"): AuthResult {
        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            val obj = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
            if (!resp.isSuccessful) {
                val msg = obj?.get("msg")?.jsonPrimitive?.contentOrNull
                    ?: obj?.get("error_description")?.jsonPrimitive?.contentOrNull
                    ?: "Authentication failed (${resp.code})."
                throw IllegalStateException(msg)
            }
            val token = obj?.get("access_token")?.jsonPrimitive?.contentOrNull
                ?: throw IllegalStateException("Account created. Check your email to confirm before signing in.")
            val refresh = obj["refresh_token"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val userObj = obj["user"]?.jsonObject
            val userId = userObj?.get("id")?.jsonPrimitive?.contentOrNull.orEmpty()
            val userMeta = userObj?.get("user_metadata")?.jsonObject
            val displayName = userMeta?.get("display_name")?.jsonPrimitive?.contentOrNull ?: fallbackName
            return AuthResult(token, refresh, userId, email, displayName)
        }
    }
}
