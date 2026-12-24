package com.bilzavo.sanad

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bilzavo.sanad.data.AppwriteRestClient
import kotlinx.coroutines.launch

@Composable
fun HelpRequestDialog(
    api: AppwriteRestClient,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onCreated: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var published by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss() },
        title = {
            Text(
                if (published) {
                    if (isArabic) "تم نشر طلبك" else "Your request is published"
                } else {
                    if (isArabic) "اطلب مساعدة دراسية" else "Request study help"
                }
            )
        },
        text = {
            if (published) {
                Text(
                    if (isArabic) "أصبح طلبك متاحاً للطلاب الآخرين. يمكنك متابعة الردود عند إضافة صفحة الطلبات."
                    else "Your request is now visible to other students. You can follow responses when the requests feed is connected."
                )
            } else {
                Column {
                    Text(
                        if (isArabic) "اكتب عنواناً واضحاً وما الذي تحتاج إلى فهمه."
                        else "Describe clearly what you need help understanding."
                    )
                    Text(
                        if (isArabic) "للتعلّم وتبادل الخبرة فقط، وليس للطوارئ أو التشخيص. لا تذكر أسماء المرضى أو أي بيانات تكشف هويتهم."
                        else "For peer learning only, not emergencies or diagnosis. Never include patient names or identifying details.",
                        color = androidx.compose.ui.graphics.Color(0xFF9B6A32),
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it; error = null },
                        label = { Text(if (isArabic) "عنوان الطلب" else "Request title") },
                        supportingText = { Text(if (isArabic) "80 حرفاً كحد أقصى" else "Up to 80 characters") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it; error = null },
                        label = { Text(if (isArabic) "اشرح ما تحتاجه" else "What do you need help with?") },
                        minLines = 4,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(error.orEmpty())
                    }
                }
            }
        },
        confirmButton = {
            if (published) {
                TextButton(onClick = onDismiss) { Text(if (isArabic) "حسناً" else "Done") }
            } else {
                Button(
                    enabled = !loading && subject.isNotBlank() && body.isNotBlank() && subject.length <= 80 && body.length <= 5_000,
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                api.createQuestion(subject, body)
                                published = true
                                onCreated()
                            } catch (exception: Exception) {
                                error = exception.message ?: if (isArabic) "تعذر نشر الطلب. حاول مجدداً." else "Could not publish the request. Please try again."
                            } finally {
                                loading = false
                            }
                        }
                    }
                ) {
                    if (loading) CircularProgressIndicator()
                    else Text(if (isArabic) "نشر الطلب" else "Publish request")
                }
            }
        },
        dismissButton = {
            if (!published) {
                TextButton(onClick = onDismiss, enabled = !loading) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        }
    )
}
