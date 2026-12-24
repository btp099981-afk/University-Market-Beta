package com.bilzavo.sanad

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bilzavo.sanad.data.AppwriteRestClient
import kotlinx.coroutines.launch

private data class HelpRequestItem(
    val id: String,
    val author: String,
    val authorId: String,
    val specialty: String,
    val subject: String,
    val body: String,
    val status: String
)

private data class HelpAnswerItem(
    val author: String,
    val body: String
)

@Composable
fun HelpRequestFeed(api: AppwriteRestClient, isArabic: Boolean, limit: Int = 10, refreshKey: Int = 0) {
    var items by remember { mutableStateOf<List<HelpRequestItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<HelpRequestItem?>(null) }

    LaunchedEffect(api, limit, refreshKey) {
        loading = true
        error = false
        try {
            val response = api.listQuestions(limit)
            val rows = response.optJSONArray("rows")
            items = buildList {
                if (rows != null) {
                    for (index in 0 until rows.length()) {
                        val row = rows.optJSONObject(index) ?: continue
                        add(
                            HelpRequestItem(
                                id = row.optString("$" + "id"),
                                author = row.optString("author_name"),
                                authorId = row.optString("author_id"),
                                specialty = row.optString("specialty"),
                                subject = row.optString("subject"),
                                body = row.optString("body"),
                                status = row.optString("status", "open")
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

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when {
            loading -> Text(if (isArabic) "جارٍ تحميل الطلبات..." else "Loading requests…", color = Color(0xFF718491))
            error -> Text(if (isArabic) "تعذر تحميل الطلبات. تحقق من الاتصال وحاول مجدداً." else "Could not load requests. Check your connection and try again.", color = Color(0xFF9B4545))
            items.isEmpty() -> Text(if (isArabic) "لا توجد طلبات بعد. كن أول من يطلب المساعدة." else "No requests yet. Be the first to ask for help.", color = Color(0xFF718491))
            else -> items.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selectedItem = item },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(item.subject, style = MaterialTheme.typography.titleMedium, color = Color(0xFF173449))
                        Text(item.body, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF425C6B), maxLines = 4)
                        Text(
                            listOf(item.author, item.specialty).filter { it.isNotBlank() }.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF718491)
                        )
                        Text(
                            if (item.status == "open") { if (isArabic) "مفتوح" else "Open" }
                            else { if (isArabic) "مغلق" else "Closed" },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.status == "open") Color(0xFF168B78) else Color(0xFF718491)
                        )
                        Text(if (isArabic) "افتح الطلب وأضف إجابة" else "Open request and add an answer", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1769AA))
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        HelpRequestDetailDialog(
            api = api,
            question = item,
            isArabic = isArabic,
            onStatusChanged = { status ->
                val updated = item.copy(status = status)
                selectedItem = updated
                items = items.map { if (it.id == updated.id) updated else it }
            },
            onDismiss = { selectedItem = null }
        )
    }
}

@Composable
private fun HelpRequestDetailDialog(
    api: AppwriteRestClient,
    question: HelpRequestItem,
    isArabic: Boolean,
    onStatusChanged: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var answers by remember(question.id) { mutableStateOf<List<HelpAnswerItem>>(emptyList()) }
    var answerText by remember(question.id) { mutableStateOf("") }
    var loading by remember(question.id) { mutableStateOf(true) }
    var posting by remember(question.id) { mutableStateOf(false) }
    var error by remember(question.id) { mutableStateOf<String?>(null) }
    var sent by remember(question.id) { mutableStateOf(false) }
    var requestStatus by remember(question.id) { mutableStateOf(question.status) }
    var currentUserId by remember(question.id) { mutableStateOf("") }
    var closing by remember(question.id) { mutableStateOf(false) }
    var refreshKey by remember(question.id) { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(question.id, refreshKey) {
        loading = true
        try {
            currentUserId = api.currentAccount().optString("$" + "id")
            requestStatus = api.getQuestion(question.id).optString("status", question.status)
            val response = api.listAnswers(question.id, 20)
            val rows = response.optJSONArray("rows")
            answers = buildList {
                if (rows != null) {
                    for (index in 0 until rows.length()) {
                        val row = rows.optJSONObject(index) ?: continue
                        add(HelpAnswerItem(row.optString("author_name"), row.optString("body")))
                    }
                }
            }
            error = null
        } catch (exception: Exception) {
            error = exception.message ?: if (isArabic) "تعذر تحميل الإجابات." else "Could not load answers."
        } finally {
            loading = false
        }
    }

    AlertDialog(
        onDismissRequest = { if (!posting) onDismiss() },
        title = { Text(question.subject) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(question.body, color = Color(0xFF425C6B))
                Text(
                    if (requestStatus == "open") { if (isArabic) "الحالة: مفتوح" else "Status: Open" }
                    else { if (isArabic) "الحالة: مغلق" else "Status: Closed" },
                    color = if (requestStatus == "open") Color(0xFF168B78) else Color(0xFF718491),
                    style = MaterialTheme.typography.labelMedium
                )
                if (question.authorId == currentUserId && requestStatus == "open") {
                    TextButton(
                        enabled = !closing,
                        onClick = {
                            scope.launch {
                                closing = true
                                try {
                                    api.closeQuestion(question.id)
                                    requestStatus = "closed"
                                    onStatusChanged("closed")
                                } catch (exception: Exception) {
                                    error = exception.message ?: if (isArabic) "تعذر إغلاق الطلب." else "Could not close request."
                                } finally {
                                    closing = false
                                }
                            }
                        }
                    ) {
                        Text(if (isArabic) "إغلاق الطلب" else "Close request")
                    }
                }
                Text(
                    listOf(question.author, question.specialty).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF718491)
                )
                TextButton(
                    onClick = {
                        val shareText = buildString {
                            append("SANAD · ")
                            append(question.subject)
                            append("\n\n")
                            append(question.body)
                            append("\n\n")
                            append(if (isArabic) "طلب مساعدة دراسية من مجتمع سند." else "A study-help request from the SANAD community.")
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, if (isArabic) "مشاركة الطلب" else "Share request"))
                    }
                ) {
                    Text(if (isArabic) "مشاركة الطلب" else "Share request")
                }
                Spacer(Modifier.height(4.dp))
                Text(if (isArabic) "الإجابات" else "Answers", style = MaterialTheme.typography.titleSmall)
                if (loading) {
                    CircularProgressIndicator()
                } else if (answers.isEmpty()) {
                    Text(if (isArabic) "لا توجد إجابات بعد. كن أول من يساعد." else "No answers yet. Be the first to help.", color = Color(0xFF718491))
                } else {
                    answers.take(3).forEach { answer ->
                        Column {
                            Text(answer.author, style = MaterialTheme.typography.labelMedium, color = Color(0xFF168B78))
                            Text(answer.body, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                OutlinedTextField(
                    enabled = requestStatus == "open",
                    value = answerText,
                    onValueChange = { answerText = it; sent = false; error = null },
                    label = { Text(if (isArabic) "اكتب إجابتك أو مساعدتك" else "Write your answer") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                if (sent) Text(if (isArabic) "تم إرسال إجابتك." else "Your answer was sent.", color = Color(0xFF168B78))
                if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(
                enabled = requestStatus == "open" && !posting && answerText.isNotBlank() && answerText.length <= 5_000,
                onClick = {
                    scope.launch {
                        posting = true
                        error = null
                        try {
                            api.createAnswer(question.id, answerText)
                            answerText = ""
                            sent = true
                            refreshKey++
                        } catch (exception: Exception) {
                            error = exception.message ?: if (isArabic) "تعذر إرسال الإجابة." else "Could not send your answer."
                        } finally {
                            posting = false
                        }
                    }
                }
            ) {
                if (posting) CircularProgressIndicator()
                else Text(if (isArabic) "إرسال الإجابة" else "Send answer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !posting) {
                Text(if (isArabic) "إغلاق" else "Close")
            }
        }
    )
}
