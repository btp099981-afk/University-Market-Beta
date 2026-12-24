package com.bilzavo.sanad

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.bilzavo.sanad.data.AppwriteRestClient
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(api: AppwriteRestClient, onAuthenticated: () -> Unit) {
    var isArabic by remember { mutableStateOf(true) }
    var registerMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var university by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F7F8))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("SANAD", color = Color(0xFF102F45), style = MaterialTheme.typography.headlineLarge)
            Text("BY BILZAVO · TOGETHER WE GROW", color = Color(0xFF168B78), style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(22.dp))
            Text(
                if (isArabic) { if (registerMode) "أنشئ حسابك في سند" else "مرحباً بعودتك" }
                else { if (registerMode) "Create your SANAD account" else "Welcome back" },
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                if (isArabic) "مساحة لمساعدة الطلاب والتعلّم معاً."
                else "A place for students to help each other and learn together.",
                color = Color(0xFF718491)
            )
            Spacer(Modifier.height(18.dp))

            if (registerMode) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(128); error = null },
                    label = { Text(if (isArabic) "الاسم الظاهر" else "Display name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it.take(64); error = null },
                    label = { Text(if (isArabic) "التخصص" else "Field of study") },
                    placeholder = { Text(if (isArabic) "طب، أسنان، صيدلة، تمريض، مختبرات..." else "Medicine, Dentistry, Pharmacy, Nursing, Laboratory...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = university,
                    onValueChange = { university = it.take(128) },
                    label = { Text(if (isArabic) "الجامعة (اختياري)" else "University (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    if (isArabic) "اسمك وتخصصك وجامعتك تظهر للطلاب في دليل المجتمع. بريدك الإلكتروني لا يظهر للعامة."
                    else "Your name, field and university appear in the student directory. Your email is not public.",
                    color = Color(0xFF718491),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it.trim().take(254); error = null },
                label = { Text(if (isArabic) "البريد الإلكتروني" else "Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = null },
                label = { Text(if (isArabic) "كلمة المرور (8 أحرف على الأقل)" else "Password (8+ characters)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    val missingRequired = email.isBlank() || password.isBlank() ||
                        (registerMode && (name.isBlank() || specialty.isBlank()))
                    if (missingRequired) {
                        error = if (isArabic) "أكمل الحقول المطلوبة أولاً." else "Please complete the required fields."
                    } else if (registerMode && password.length < 8) {
                        error = if (isArabic) "كلمة المرور يجب ألا تقل عن 8 أحرف." else "Password must contain at least 8 characters."
                    } else {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                if (registerMode) {
                                    api.register(name.trim(), email.trim(), password)
                                    try {
                                        api.saveProfile(name.trim(), specialty.trim(), university.trim().takeIf { it.isNotBlank() })
                                    } catch (profileError: Exception) {
                                        registerMode = false
                                        error = if (isArabic) {
                                            "تم إنشاء الحساب، لكن تعذر حفظ الملف الشخصي. سجّل الدخول وحاول إكماله لاحقاً."
                                        } else {
                                            "Your account was created, but the profile could not be saved. Sign in and complete it later."
                                        }
                                        return@launch
                                    }
                                } else {
                                    api.login(email.trim(), password)
                                }
                                onAuthenticated()
                            } catch (exception: Exception) {
                                error = exception.message ?: if (isArabic) "تعذر تسجيل الدخول. حاول مجدداً." else "Could not sign in. Please try again."
                            } finally {
                                loading = false
                            }
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (loading) CircularProgressIndicator()
                else Text(
                    if (isArabic) { if (registerMode) "إنشاء الحساب" else "تسجيل الدخول" }
                    else { if (registerMode) "Create account" else "Sign in" }
                )
            }

            TextButton(onClick = { registerMode = !registerMode; error = null }) {
                Text(
                    if (isArabic) { if (registerMode) "لديك حساب؟ سجّل الدخول" else "ليس لديك حساب؟ أنشئ حساباً" }
                    else { if (registerMode) "Already have an account? Sign in" else "New to SANAD? Create an account" }
                )
            }
            TextButton(onClick = { isArabic = !isArabic }) { Text(if (isArabic) "English" else "العربية") }
        }
    }
}
