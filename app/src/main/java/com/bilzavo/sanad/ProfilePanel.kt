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
import androidx.compose.material3.Text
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

@Composable
fun ProfilePanel(api: AppwriteRestClient, isArabic: Boolean, onSignedOut: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var signingOut by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(api) {
        loading = true
        try {
            val account = api.currentAccount()
            name = account.optString("name")
            email = account.optString("email")
            val profile = api.getProfile(account.getString("$" + "id"))
            specialty = profile.optString("specialty")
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
                } else {
                    Text(name.ifBlank { if (isArabic) "طالب سند" else "SANAD student" }, style = MaterialTheme.typography.titleMedium)
                    Text(email, color = Color(0xFF718491))
                    if (specialty.isNotBlank()) Text(specialty, color = Color(0xFF168B78))
                    if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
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
            enabled = !signingOut,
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
