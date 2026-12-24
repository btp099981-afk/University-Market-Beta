package com.bilzavo.sanad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.bilzavo.sanad.data.AppwriteApiException
import com.bilzavo.sanad.data.AppwriteRestClient
import kotlinx.coroutines.launch

@Composable
fun ProfilePanel(api: AppwriteRestClient, isArabic: Boolean, onSignedOut: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var university by remember { mutableStateOf("") }
    var editName by remember { mutableStateOf("") }
    var editSpecialty by remember { mutableStateOf("") }
    var editUniversity by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var signingOut by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(api) {
        loading = true
        try {
            val account = api.currentAccount()
            name = account.optString("name")
            email = account.optString("email")
            try {
                val profile = api.getProfile(account.getString("$" + "id"))
                specialty = profile.optString("specialty")
                university = profile.optString("university")
            } catch (profileError: AppwriteApiException) {
                if (profileError.statusCode != 404) throw profileError
                editing = true
                error = if (isArabic) "أكمل ملفك الشخصي حتى تظهر في دليل الطلاب." else "Complete your profile to appear in the student directory."
            }
            editName = name
            editSpecialty = specialty
            editUniversity = university
        } catch (exception: Exception) {
            error = exception.message
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isArabic) "ملفك الشخصي" else "Your profile", style = MaterialTheme.typography.titleLarge)
                if (loading) {
                    CircularProgressIndicator()
                } else if (editing) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it.take(128); error = null },
                        label = { Text(if (isArabic) "الاسم الظاهر" else "Display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editSpecialty,
                        onValueChange = { editSpecialty = it.take(64); error = null },
                        label = { Text(if (isArabic) "التخصص" else "Field of study") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editUniversity,
                        onValueChange = { editUniversity = it.take(128) },
                        label = { Text(if (isArabic) "الجامعة" else "University") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        if (isArabic) "هذه المعلومات تظهر للطلاب في دليل المجتمع. بريدك الإلكتروني خاص."
                        else "These details appear in the student directory. Your email remains private.",
                        color = Color(0xFF718491),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        enabled = !saving && editName.isNotBlank() && editSpecialty.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            scope.launch {
                                saving = true
                                error = null
                                saved = false
                                try {
                                    api.saveProfile(editName.trim(), editSpecialty.trim(), editUniversity.trim())
                                    name = editName.trim()
                                    specialty = editSpecialty.trim()
                                    university = editUniversity.trim()
                                    editing = false
                                    saved = true
                                } catch (exception: Exception) {
                                    error = exception.message ?: if (isArabic) "تعذر حفظ الملف الشخصي." else "Could not save profile."
                                } finally {
                                    saving = false
                                }
                            }
                        }
                    ) {
                        if (saving) CircularProgressIndicator()
                        else Text(if (isArabic) "حفظ الملف" else "Save profile")
                    }
                    TextButton(
                        onClick = {
                            editName = name
                            editSpecialty = specialty
                            editUniversity = university
                            editing = false
                            error = null
                        },
                        enabled = !saving
                    ) { Text(if (isArabic) "إلغاء" else "Cancel") }
                } else {
                    Text(name.ifBlank { if (isArabic) "طالب سند" else "SANAD student" }, style = MaterialTheme.typography.titleMedium)
                    Text(email, color = Color(0xFF718491))
                    if (specialty.isNotBlank()) Text(specialty, color = Color(0xFF168B78))
                    if (university.isNotBlank()) Text(university, color = Color(0xFF718491))
                    TextButton(onClick = {
                        editName = name
                        editSpecialty = specialty
                        editUniversity = university
                        editing = true
                        saved = false
                    }) { Text(if (isArabic) "تعديل الملف الشخصي" else "Edit profile") }
                }
                if (saved) Text(if (isArabic) "تم حفظ التغييرات." else "Changes saved.", color = Color(0xFF168B78))
                if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(if (isArabic) "رصيد SANAD" else "SANAD Credits", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (isArabic) "المكافآت غير نقدية ولا تمثل محفظة مالية. ستظهر هنا عند تفعيل نظام المكافآت."
                    else "Credits are non-cash rewards, not a wallet. Your balance will appear here when the rewards system is enabled.",
                    color = Color(0xFF718491)
                )
            }
        }
        Button(
            enabled = !signingOut && !saving,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                scope.launch {
                    signingOut = true
                    try {
                        api.logout()
                    } catch (exception: Exception) {
                        error = exception.message ?: "Signed out on this device; server confirmation was unavailable."
                    } finally {
                        signingOut = false
                        onSignedOut()
                    }
                }
            }
        ) {
            if (signingOut) CircularProgressIndicator()
            else Text(if (isArabic) "تسجيل الخروج" else "Sign out")
        }
    }
}
