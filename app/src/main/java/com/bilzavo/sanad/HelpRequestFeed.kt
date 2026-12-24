package com.bilzavo.sanad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bilzavo.sanad.data.AppwriteRestClient

private data class HelpRequestItem(
    val author: String,
    val specialty: String,
    val subject: String,
    val body: String
)

@Composable
fun HelpRequestFeed(api: AppwriteRestClient, isArabic: Boolean, limit: Int = 10, refreshKey: Int = 0) {
    var items by remember { mutableStateOf<List<HelpRequestItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }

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
                                author = row.optString("author_name"),
                                specialty = row.optString("specialty"),
                                subject = row.optString("subject"),
                                body = row.optString("body")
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
                    modifier = Modifier.fillMaxWidth(),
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
                    }
                }
            }
        }
    }
}
