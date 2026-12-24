package com.bilzavo.sanad

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bilzavo.sanad.data.AppwriteRestClient
import kotlinx.coroutines.launch
import org.json.JSONObject

private data class StudentDirectoryItem(
    val id: String,
    val name: String,
    val specialty: String,
    val university: String
)

private data class PrivateMessageItem(
    val id: String,
    val senderId: String,
    val senderName: String,
    val body: String
)

@Composable
fun CommunityPanel(api: AppwriteRestClient, isArabic: Boolean) {
    var students by remember { mutableStateOf<List<StudentDirectoryItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<StudentDirectoryItem?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(api) {
        loading = true
        error = false
        try {
            val account = api.currentAccount()
            val ownId = account.optString("$" + "id")
            val response = api.listProfiles(50)
            val rows = response.optJSONArray("rows")
            students = buildList {
                if (rows != null) {
                    for (index in 0 until rows.length()) {
                        val row = rows.optJSONObject(index) ?: continue
                        val id = row.optString("user_id").ifBlank { row.optString("$" + "id") }
                        if (id.isBlank() || id == ownId) continue
                        add(
                            StudentDirectoryItem(
                                id = id,
                                name = row.optString("name"),
                                specialty = row.optString("specialty"),
                                university = row.optString("university")
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            error = true
        } finally {
            loading = false
        }
    }

    val visibleStudents = students.filter { student ->
        searchQuery.isBlank() ||
            student.name.contains(searchQuery, ignoreCase = true) ||
            student.specialty.contains(searchQuery, ignoreCase = true) ||
            student.university.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(if (isArabic) "تواصل مع زملائك" else "Connect with students", style = MaterialTheme.typography.titleMedium)
        Text(
            if (isArabic) "اختر طالباً لبدء محادثة خاصة. لا تظهر الرسائل إلا لطرفي المحادثة."
            else "Choose a student to start a private conversation. Messages are visible only to the participants.",
            color = Color(0xFF718491),
            style = MaterialTheme.typography.bodySmall
        )
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text(if (isArabic) "ابحث بالاسم أو التخصص أو الجامعة" else "Search name, field or university") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        when {
            loading -> CircularProgressIndicator()
            error -> Text(if (isArabic) "تعذر تحميل الطلاب. تحقق من الاتصال." else "Could not load students. Check your connection.", color = Color(0xFF9B4545))
            students.isEmpty() -> Text(if (isArabic) "سيظهر الطلاب هنا عندما ينشئون ملفاتهم الشخصية." else "Students will appear here as they create their profiles.", color = Color(0xFF718491))
            visibleStudents.isEmpty() -> Text(if (isArabic) "لا توجد نتائج مطابقة." else "No matching students.", color = Color(0xFF718491))
            else -> visibleStudents.forEach { student ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selected = student },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(student.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            listOf(student.specialty, student.university).filter { it.isNotBlank() }.joinToString(" · "),
                            color = Color(0xFF718491),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(if (isArabic) "إرسال رسالة" else "Send a message", color = Color(0xFF1769AA), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }

    selected?.let { student ->
        PrivateMessageDialog(api, student, isArabic) { selected = null }
    }
}

@Composable
private fun PrivateMessageDialog(
    api: AppwriteRestClient,
    student: StudentDirectoryItem,
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    var messages by remember(student.id) { mutableStateOf<List<PrivateMessageItem>>(emptyList()) }
    var currentUserId by remember(student.id) { mutableStateOf("") }
    var draft by remember(student.id) { mutableStateOf("") }
    var loading by remember(student.id) { mutableStateOf(true) }
    var sending by remember(student.id) { mutableStateOf(false) }
    var error by remember(student.id) { mutableStateOf<String?>(null) }
    var refreshKey by remember(student.id) { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(student.id, refreshKey) {
        loading = true
        try {
            currentUserId = api.currentAccount().optString("$" + "id")
            val rows = api.listMessagesWith(student.id)
            messages = rows.map { row ->
                PrivateMessageItem(
                    id = row.optString("$" + "id"),
                    senderId = row.optString("sender_id"),
                    senderName = row.optString("sender_name"),
                    body = row.optString("body")
                )
            }
            rows.filter { row ->
                row.optString("receiver_id") == currentUserId && !row.optBoolean("is_read")
            }.forEach { row ->
                runCatching { api.markMessageRead(row.optString("$" + "id")) }
            }
            error = null
        } catch (exception: Exception) {
            error = exception.message ?: if (isArabic) "تعذر تحميل المحادثة." else "Could not load conversation."
        } finally {
            loading = false
        }
    }

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text(student.name) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    listOf(student.specialty, student.university).filter { it.isNotBlank() }.joinToString(" · "),
                    color = Color(0xFF718491),
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    if (isArabic) "لا ترسل بيانات مرضى أو معلومات شخصية حساسة." else "Do not send patient-identifying or sensitive personal information.",
                    color = Color(0xFF9B6A32),
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = { refreshKey++ }) {
                    Text(if (isArabic) "تحديث المحادثة" else "Refresh conversation")
                }
                if (loading) CircularProgressIndicator()
                else if (messages.isEmpty()) Text(if (isArabic) "ابدأ المحادثة برسالة محترمة." else "Start the conversation with a respectful message.", color = Color(0xFF718491))
                else messages.forEach { message ->
                    val ownMessage = message.senderId == currentUserId
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (ownMessage) Color(0xFFEAF3FA) else Color(0xFFF0F4F5),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            if (ownMessage) { if (isArabic) "أنت" else "You" } else message.senderName,
                            color = Color(0xFF168B78),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(message.body, color = Color(0xFF173449), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it; error = null },
                    label = { Text(if (isArabic) "اكتب رسالة" else "Write a message") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !sending && draft.isNotBlank() && draft.length <= 5_000,
                onClick = {
                    scope.launch {
                        sending = true
                        error = null
                        try {
                            api.sendMessage(student.id, draft)
                            draft = ""
                            refreshKey++
                        } catch (exception: Exception) {
                            error = exception.message ?: if (isArabic) "تعذر إرسال الرسالة." else "Could not send message."
                        } finally {
                            sending = false
                        }
                    }
                }
            ) {
                if (sending) CircularProgressIndicator()
                else Text(if (isArabic) "إرسال" else "Send")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !sending) {
                Text(if (isArabic) "إغلاق" else "Close")
            }
        }
    )
}
