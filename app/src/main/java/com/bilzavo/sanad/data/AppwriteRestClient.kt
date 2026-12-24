package com.bilzavo.sanad.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class AppwriteApiException(
    val statusCode: Int,
    override val message: String
) : Exception(message)

/**
 * Minimal Appwrite REST client for Android.
 * It uses the signed-in user's session cookie only; never embed an Appwrite API key in the app.
 */
class AppwriteRestClient(context: Context) {
    private val sessions = SecureSessionStore(context.applicationContext)

    suspend fun register(name: String, email: String, password: String): JSONObject {
        require(name.isNotBlank() && email.isNotBlank() && password.length >= 8)
        request(
            method = "POST",
            path = "/account",
            body = JSONObject()
                .put("userId", "unique()")
                .put("name", name.trim())
                .put("email", email.trim())
                .put("password", password)
        )
        return login(email.trim(), password)
    }

    suspend fun login(email: String, password: String): JSONObject {
        require(email.isNotBlank() && password.isNotBlank())
        request(
            method = "POST",
            path = "/account/sessions/email",
            body = JSONObject().put("email", email.trim()).put("password", password),
            persistSessionCookie = true
        )
        return currentAccount()
    }

    suspend fun currentAccount(): JSONObject =
        request(method = "GET", path = "/account", authenticated = true).body

    suspend fun logout() {
        if (sessions.read() == null) return
        try {
            request(method = "DELETE", path = "/account/sessions/current", authenticated = true)
        } finally {
            sessions.clear()
        }
    }

    suspend fun getProfile(userId: String): JSONObject =
        request(
            method = "GET",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/profiles/rows/${encode(userId)}",
            authenticated = true
        ).body

    suspend fun saveProfile(
        name: String,
        specialty: String,
        university: String? = null,
        studyYear: String? = null,
        bio: String? = null
    ): JSONObject {
        require(name.isNotBlank() && name.length <= 128)
        require(specialty.isNotBlank() && specialty.length <= 64)
        require(university == null || university.length <= 128)
        require(studyYear == null || studyYear.length <= 40)
        require(bio == null || bio.length <= 10_000)
        val account = currentAccount()
        val userId = account.getString("$" + "id")
        val data = JSONObject()
            .put("user_id", userId)
            .put("name", name.trim())
            .put("specialty", specialty.trim())
        university?.let { data.put("university", it.trim()) }
        studyYear?.let { data.put("study_year", it.trim()) }
        bio?.let { data.put("bio", it.trim()) }

        val permissions = org.json.JSONArray()
            .put("read(\"any\")")
            .put("update(\"user:$userId\")")
            .put("delete(\"user:$userId\")")

        val rowPath = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/profiles/rows/${encode(userId)}"
        val rowExists = try {
            getProfile(userId)
            true
        } catch (error: AppwriteApiException) {
            if (error.statusCode == 404) false else throw error
        }

        return if (rowExists) {
            // PUT is Appwrite's upsert endpoint; using it avoids PATCH, which
            // HttpURLConnection does not support consistently across Android versions.
            request(
                method = "PUT",
                path = rowPath,
                body = JSONObject().put("data", data).put("permissions", permissions),
                authenticated = true
            ).body
        } else {
            request(
                method = "POST",
                path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/profiles/rows",
                body = JSONObject()
                    .put("rowId", userId)
                    .put("data", data)
                    .put("permissions", permissions),
                authenticated = true
            ).body
        }
    }

    suspend fun listProfiles(limit: Int = 50): JSONObject {
        require(limit in 1..100)
        val limitQuery = URLEncoder.encode(
            JSONObject().put("method", "limit").put("values", org.json.JSONArray().put(limit)).toString(),
            "UTF-8"
        )
        return request(
            method = "GET",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/profiles/rows?queries%5B%5D=$limitQuery&total=false",
            authenticated = true
        ).body
    }

    suspend fun listMessagesWith(otherUserId: String, limit: Int = 50): List<JSONObject> {
        require(otherUserId.isNotBlank() && otherUserId.length <= 36)
        require(limit in 1..100)
        val currentId = currentAccount().getString("$" + "id")
        require(currentId != otherUserId) { "You cannot open a conversation with yourself." }

        suspend fun loadDirection(senderId: String, receiverId: String): List<JSONObject> {
            fun query(attribute: String, value: String): String = URLEncoder.encode(
                JSONObject()
                    .put("method", "equal")
                    .put("attribute", attribute)
                    .put("values", org.json.JSONArray().put(value))
                    .toString(),
                "UTF-8"
            )
            val order = URLEncoder.encode(
                JSONObject().put("method", "orderAsc").put("attribute", "created_at").toString(),
                "UTF-8"
            )
            val cap = URLEncoder.encode(
                JSONObject().put("method", "limit").put("values", org.json.JSONArray().put(limit)).toString(),
                "UTF-8"
            )
            val response = request(
                method = "GET",
                path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/messages/rows?queries%5B%5D=${query("sender_id", senderId)}&queries%5B%5D=${query("receiver_id", receiverId)}&queries%5B%5D=$order&queries%5B%5D=$cap&total=false",
                authenticated = true
            ).body
            val rows = response.optJSONArray("rows") ?: return emptyList()
            return buildList {
                for (index in 0 until rows.length()) rows.optJSONObject(index)?.let(::add)
            }
        }

        val sent = loadDirection(currentId, otherUserId)
        val received = loadDirection(otherUserId, currentId)
        return (sent + received)
            .distinctBy { it.optString("$" + "id") }
            .sortedBy { it.optString("created_at") }
    }

    suspend fun sendMessage(receiverId: String, body: String): JSONObject {
        require(receiverId.isNotBlank() && receiverId.length <= 36)
        require(body.isNotBlank() && body.length <= 5_000)
        val account = currentAccount()
        val senderId = account.getString("$" + "id")
        require(senderId != receiverId) { "You cannot send a message to yourself." }
        val senderProfile = getProfile(senderId)
        getProfile(receiverId)
        val senderName = senderProfile.optString("name").ifBlank { account.optString("name") }
        require(senderName.isNotBlank()) { "Complete your student profile before messaging." }

        val createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
        val data = JSONObject()
            .put("sender_id", senderId)
            .put("receiver_id", receiverId)
            .put("sender_name", senderName)
            .put("body", body.trim())
            .put("created_at", createdAt)
            .put("is_read", false)
        val permissions = org.json.JSONArray()
            .put("read(\"user:$senderId\")")
            .put("read(\"user:$receiverId\")")
            .put("update(\"user:$receiverId\")")
            .put("delete(\"user:$senderId\")")
            .put("delete(\"user:$receiverId\")")

        return request(
            method = "POST",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/messages/rows",
            body = JSONObject()
                .put("rowId", "unique()")
                .put("data", data)
                .put("permissions", permissions),
            authenticated = true
        ).body
    }

    suspend fun markMessageRead(messageId: String): JSONObject {
        require(messageId.isNotBlank() && messageId.length <= 36)
        val currentId = currentAccount().getString("$" + "id")
        val path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/messages/rows/${encode(messageId)}"
        val message = request(method = "GET", path = path, authenticated = true).body
        require(message.optString("receiver_id") == currentId) {
            "Only the message recipient can mark it as read."
        }
        if (message.optBoolean("is_read")) return message
        val permissions = message.optJSONArray("$" + "permissions") ?: org.json.JSONArray()
        return request(
            method = "PUT",
            path = path,
            body = JSONObject()
                .put("data", JSONObject().put("is_read", true))
                .put("permissions", permissions),
            authenticated = true
        ).body
    }

    suspend fun listQuestions(limit: Int = 25): JSONObject {
        require(limit in 1..100)
        val newestFirst = JSONObject()
            .put("method", "orderDesc")
            .put("attribute", "created_at")
        val orderQuery = URLEncoder.encode(newestFirst.toString(), "UTF-8")
        val limitQuery = URLEncoder.encode(
            JSONObject().put("method", "limit").put("values", org.json.JSONArray().put(limit)).toString(),
            "UTF-8"
        )
        return request(
            method = "GET",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/questions/rows?queries%5B%5D=$orderQuery&queries%5B%5D=$limitQuery&total=false",
            authenticated = true
        ).body
    }

    suspend fun listAnswers(questionId: String, limit: Int = 20): JSONObject {
        require(questionId.isNotBlank() && questionId.length <= 36)
        require(limit in 1..100)
        val filter = URLEncoder.encode(
            JSONObject()
                .put("method", "equal")
                .put("attribute", "question_id")
                .put("values", org.json.JSONArray().put(questionId))
                .toString(),
            "UTF-8"
        )
        val newestFirst = URLEncoder.encode(
            JSONObject().put("method", "orderDesc").put("attribute", "created_at").toString(),
            "UTF-8"
        )
        val limitQuery = URLEncoder.encode(
            JSONObject().put("method", "limit").put("values", org.json.JSONArray().put(limit)).toString(),
            "UTF-8"
        )
        return request(
            method = "GET",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/answers/rows?queries%5B%5D=$filter&queries%5B%5D=$newestFirst&queries%5B%5D=$limitQuery&total=false",
            authenticated = true
        ).body
    }

    suspend fun getQuestion(questionId: String): JSONObject {
        require(questionId.isNotBlank() && questionId.length <= 36)
        return request(
            method = "GET",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/questions/rows/${encode(questionId)}",
            authenticated = true
        ).body
    }

    suspend fun closeQuestion(questionId: String): JSONObject {
        val userId = currentAccount().getString("$" + "id")
        val question = getQuestion(questionId)
        require(question.optString("author_id") == userId) {
            "Only the request owner can close this request."
        }
        val permissions = question.optJSONArray("$" + "permissions") ?: org.json.JSONArray()
        return request(
            method = "PUT",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/questions/rows/${encode(questionId)}",
            body = JSONObject()
                .put("data", JSONObject().put("status", "closed"))
                .put("permissions", permissions),
            authenticated = true
        ).body
    }

    suspend fun createAnswer(questionId: String, body: String): JSONObject {
        require(questionId.isNotBlank() && questionId.length <= 36)
        require(body.isNotBlank() && body.length <= 5_000)
        val question = getQuestion(questionId)
        require(question.optString("status", "open") == "open") { "This request is closed." }
        val account = currentAccount()
        val userId = account.getString("$" + "id")
        val profile = getProfile(userId)
        val authorName = profile.optString("name").ifBlank { account.optString("name") }
        require(authorName.isNotBlank()) { "Complete your student profile before answering." }

        val createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
        val data = JSONObject()
            .put("question_id", questionId)
            .put("author_id", userId)
            .put("author_name", authorName)
            .put("body", body.trim())
            .put("created_at", createdAt)
        val permissions = org.json.JSONArray()
            .put("read(\"any\")")
            .put("update(\"user:$userId\")")
            .put("delete(\"user:$userId\")")

        return request(
            method = "POST",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/answers/rows",
            body = JSONObject()
                .put("rowId", "unique()")
                .put("data", data)
                .put("permissions", permissions),
            authenticated = true
        ).body
    }

    suspend fun createQuestion(subject: String, body: String): JSONObject {
        require(subject.isNotBlank() && subject.length <= 80)
        require(body.isNotBlank() && body.length <= 5_000)

        val account = currentAccount()
        val userId = account.getString("$" + "id")
        val profile = getProfile(userId)
        val authorName = profile.optString("name").ifBlank { account.optString("name") }
        val specialty = profile.optString("specialty")
        require(authorName.isNotBlank() && specialty.isNotBlank()) {
            "Complete your student profile before publishing a help request."
        }

        val createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

        val data = JSONObject()
            .put("author_id", userId)
            .put("author_name", authorName)
            .put("specialty", specialty)
            .put("subject", subject.trim())
            .put("body", body.trim())
            .put("created_at", createdAt)
            .put("status", "open")

        val permissions = org.json.JSONArray()
            .put("read(\"any\")")
            .put("update(\"user:$userId\")")
            .put("delete(\"user:$userId\")")

        return request(
            method = "POST",
            path = "/tablesdb/${AppwriteConfig.DATABASE_ID}/tables/questions/rows",
            body = JSONObject()
                .put("rowId", "unique()")
                .put("data", data)
                .put("permissions", permissions),
            authenticated = true
        ).body
    }

    private suspend fun request(
        method: String,
        path: String,
        body: JSONObject? = null,
        authenticated: Boolean = false,
        persistSessionCookie: Boolean = false
    ): ApiResponse = withContext(Dispatchers.IO) {
        val connection = (URL(AppwriteConfig.ENDPOINT + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("X-Appwrite-Project", AppwriteConfig.PROJECT_ID)
            setRequestProperty("X-Appwrite-Response-Format", "2.8.0")
            if (authenticated) {
                val cookie = sessions.read() ?: throw IllegalStateException("Sign in is required.")
                setRequestProperty("Cookie", cookie)
            }
            if (body != null) {
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
        }

        try {
            val status = connection.responseCode
            if (persistSessionCookie && status in 200..299) {
                val cookiePrefix = "a_session_${AppwriteConfig.PROJECT_ID}"
                val cookieHeader = connection.headerFields.entries
                    .firstOrNull { it.key?.equals("Set-Cookie", ignoreCase = true) == true }
                    ?.value
                    .orEmpty()
                    .map { it.substringBefore(';') }
                    .filter { pair ->
                        val name = pair.substringBefore('=')
                        name == cookiePrefix || name == "${cookiePrefix}_legacy"
                    }
                    .joinToString("; ")
                if (cookieHeader.isBlank()) {
                    throw IllegalStateException("Appwrite did not return a session cookie.")
                }
                sessions.save(cookieHeader)
            }

            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            }.orEmpty()
            val json = if (responseText.isBlank()) JSONObject() else JSONObject(responseText)
            if (status !in 200..299) {
                throw AppwriteApiException(status, json.optString("message", "Appwrite request failed ($status)."))
            }
            ApiResponse(json)
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private data class ApiResponse(val body: JSONObject)
}
