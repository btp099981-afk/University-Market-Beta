package com.bilzavo.sanad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.bilzavo.sanad.data.AppwriteRestClient
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF102F45)
private val Blue = Color(0xFF1769AA)
private val Teal = Color(0xFF168B78)
private val Canvas = Color(0xFFF4F7F8)
private val Ink = Color(0xFF173449)
private val Muted = Color(0xFF718491)
private val Border = Color(0xFFE3EAED)

private enum class Destination { HOME, HELP, COMMUNITY, PLAY, PROFILE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SanadApp() }
    }
}

@Composable
private fun SanadApp() {
    val context = LocalContext.current
    val api = remember(context) { AppwriteRestClient(context.applicationContext) }
    var authState by rememberSaveable { mutableStateOf("checking") }

    LaunchedEffect(api) {
        authState = try {
            api.currentAccount()
            "signed_in"
        } catch (_: Exception) {
            "signed_out"
        }
    }

    if (authState == "checking") {
        Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("SANAD", color = Navy, fontSize = 28.sp, fontWeight = FontWeight.Black)
            }
        }
        return
    }

    if (authState != "signed_in") {
        AuthScreen(api = api, onAuthenticated = { authState = "signed_in" })
        return
    }

    SanadMainApp()
}

@Composable
private fun SanadMainApp() {
    var language by rememberSaveable { mutableStateOf("ar") }
    var destination by rememberSaveable { mutableStateOf(Destination.HOME) }
    var showRequest by rememberSaveable { mutableStateOf(false) }
    val isArabic = language == "ar"
    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    BackHandler(enabled = showRequest || destination != Destination.HOME) {
        if (showRequest) showRequest = false else destination = Destination.HOME
    }

    CompositionDirection(direction) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Blue,
                secondary = Teal,
                background = Canvas,
                surface = Color.White,
                onPrimary = Color.White,
                onSurface = Ink
            )
        ) {
            Scaffold(
                containerColor = Canvas,
                bottomBar = {
                    NavigationBar(
                        selected = destination,
                        isArabic = isArabic,
                        onSelect = { destination = it }
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Header(
                            isArabic = isArabic,
                            onLanguage = { language = if (isArabic) "en" else "ar" }
                        )
                    }
                    when (destination) {
                        Destination.HOME -> {
                            item { WelcomeHero(isArabic, onAsk = { showRequest = true }) }
                            item { QuickActions(isArabic, onAsk = { showRequest = true }, onHelp = { destination = Destination.HELP }) }
                            item { SectionTitle(if (isArabic) "طلبات تحتاج إلى مساعدة" else "Students asking for help", if (isArabic) "اكتشف الطلبات" else "Explore") }
                            item { RequestPreview(isArabic) }
                            item { SectionTitle(if (isArabic) "كيف يعمل سند؟" else "How SANAD works", "") }
                            item { HowItWorks(isArabic) }
                        }
                        Destination.HELP -> {
                            item { PageIntro(if (isArabic) "اطلب أو قدّم المساعدة" else "Get or offer help", if (isArabic) "اطلب شرحاً لدرس، أو اعرض خبرتك لمساعدة زميل." else "Ask someone to explain a lesson, or offer your knowledge to a peer.") }
                            item { QuickActions(isArabic, onAsk = { showRequest = true }, onHelp = { showRequest = true }) }
                            item { RequestPreview(isArabic) }
                        }
                        Destination.COMMUNITY -> {
                            item { PageIntro(if (isArabic) "مجتمعات الدراسة" else "Study communities", if (isArabic) "مساحات صغيرة للتعلّم والنقاش والتعاون." else "Small spaces for learning, discussion and collaboration.") }
                            item { FeatureCard("01", if (isArabic) "مجموعات حسب المادة" else "Subject-based groups", if (isArabic) "اجتمع مع زملائك حول مادة أو موضوع محدد." else "Study with peers around a subject or topic.") }
                            item { FeatureCard("02", if (isArabic) "أسئلة وإجابات" else "Questions and answers", if (isArabic) "شارك ما تعرفه واستفد من خبرات الآخرين." else "Share what you know and learn from others.") }
                            item { FeatureCard("03", if (isArabic) "شارك رابط مجموعتك" else "Share your group", if (isArabic) "ادعُ زملاءك من واتساب والمنصات الأخرى." else "Invite classmates from WhatsApp and other platforms.") }
                        }
                        Destination.PLAY -> { item { GameHub(isArabic) } }
                        Destination.PROFILE -> {
                            item { PageIntro(if (isArabic) "ملفك في سند" else "Your SANAD profile", if (isArabic) "سيظهر هنا ملفك ومساعداتك ورصيد المكافآت بعد ربط الحساب." else "Your profile, help activity and reward credits will appear here after account integration.") }
                            item { FeatureCard("✦", if (isArabic) "رصيد SANAD" else "SANAD Credits", if (isArabic) "رصيد مكافآت غير نقدي للمشاركة المفيدة، وليس محفظة مالية." else "Non-cash rewards for meaningful participation, not a wallet.") }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
            if (showRequest) {
                AlertDialog(
                    onDismissRequest = { showRequest = false },
                    title = { Text(if (isArabic) "اطلب مساعدة" else "Request help") },
                    text = { Text(if (isArabic) "ستتم إضافة نموذج الطلب وربطه بحسابك في المرحلة التالية. هذه شاشة تأسيسية وليست طلباً منشوراً." else "The request form and account connection are the next milestone. This foundation screen does not publish a real request.") },
                    confirmButton = {
                        TextButton(onClick = { showRequest = false }) {
                            Text(if (isArabic) "حسناً" else "Got it")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CompositionDirection(direction: LayoutDirection, content: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides direction, content = content)
}

@Composable
private fun Header(isArabic: Boolean, onLanguage: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("سَنَد", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
            Text("BY BILZAVO · TOGETHER WE GROW", color = Color(0xFFB8D9D4), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        OutlinedButton(
            onClick = onLanguage,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF648092))
        ) { Text(if (isArabic) "EN" else "عربي", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun WelcomeHero(isArabic: Boolean, onAsk: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).background(
            androidx.compose.ui.graphics.Brush.linearGradient(listOf(Navy, Blue, Teal)),
            RoundedCornerShape(24.dp)
        ).padding(22.dp)
    ) {
        Text(if (isArabic) "ما واضح ليك موضوع؟" else "Something unclear?", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            if (isArabic) "خلّينا نفهمه سوا. اطلب شرحاً أو ساعد زميلاً بما تعرفه." else "Let's figure it out together. Ask for an explanation or help a peer with what you know.",
            color = Color(0xFFE4F0F3), fontSize = 14.sp, lineHeight = 23.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(
            onClick = onAsk,
            modifier = Modifier.padding(top = 18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy)
        ) { Text(if (isArabic) "اطلب مساعدة الآن" else "Request help now", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun QuickActions(isArabic: Boolean, onAsk: () -> Unit, onHelp: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ActionTile("＋", if (isArabic) "أحتاج مساعدة" else "I need help", Blue, Modifier.weight(1f), onAsk)
        ActionTile("↗", if (isArabic) "أستطيع المساعدة" else "I can help", Teal, Modifier.weight(1f), onHelp)
    }
}

@Composable
private fun ActionTile(symbol: String, title: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Box(Modifier.size(38.dp).background(color.copy(alpha = .1f), CircleShape), contentAlignment = Alignment.Center) {
                Text(symbol, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (action.isNotBlank()) Text(action, color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RequestPreview(isArabic: Boolean) {
    Column(Modifier.padding(horizontal = 16.dp).background(Color.White, RoundedCornerShape(18.dp)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).background(Color(0xFFE7F1F5), CircleShape), contentAlignment = Alignment.Center) {
                Text("ط", color = Blue, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(if (isArabic) "طلب توضيحي تجريبي" else "Illustrative help request", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(if (isArabic) "مثال للواجهة · ليس طلباً حقيقياً" else "UI example · not a live request", color = Muted, fontSize = 10.sp)
            }
            Surface(color = Color(0xFFEAF5F1), shape = RoundedCornerShape(20.dp)) {
                Text(if (isArabic) "شرح درس" else "Lesson help", color = Teal, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
            }
        }
        Text(if (isArabic) "أحتاج مساعدة في فهم أساسيات فسيولوجيا القلب." else "I need help understanding the basics of cardiac physiology.", color = Ink, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 13.dp))
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isArabic) "طب بشري" else "Medicine", color = Muted, fontSize = 11.sp)
            Text("•", color = Muted)
            Text(if (isArabic) "مساعدة مجانية أو باتفاق" else "Free or by agreement", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PageIntro(title: String, subtitle: String) {
    Column(Modifier.padding(horizontal = 16.dp).background(Color.White, RoundedCornerShape(20.dp)).padding(20.dp)) {
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text(subtitle, color = Muted, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun FeatureCard(number: String, title: String, description: String) {
    Row(Modifier.padding(horizontal = 16.dp).background(Color.White, RoundedCornerShape(18.dp)).padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Color(0xFFEAF3F7), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Text(number, color = Blue, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = Ink, fontWeight = FontWeight.Bold)
            Text(description, color = Muted, fontSize = 12.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun HowItWorks(isArabic: Boolean) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        listOf(
            (if (isArabic) "اطلب شرحاً" else "Ask for an explanation") to (if (isArabic) "حدد المادة والدرس وما تحتاج فهمه." else "Choose the subject, lesson and what you need."),
            (if (isArabic) "اختر المساعد" else "Choose a helper") to (if (isArabic) "قارن العروض والوقت وطريقة المساعدة." else "Compare offers, availability and approach."),
            (if (isArabic) "تعلّم وساند غيرك" else "Learn and help others") to (if (isArabic) "أكمل المساعدة وشارك خبرتك مع زملائك." else "Complete the help and share your knowledge.")
        ).forEachIndexed { index, item ->
            FeatureCard("0${index + 1}", item.first, item.second)
        }
    }
}

@Composable
private fun NavigationBar(selected: Destination, isArabic: Boolean, onSelect: (Destination) -> Unit) {
    Surface(shadowElevation = 10.dp, color = Color.White) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
            NavItem("⌂", if (isArabic) "الرئيسية" else "Home", selected == Destination.HOME) { onSelect(Destination.HOME) }
            NavItem("＋", if (isArabic) "المساعدة" else "Help", selected == Destination.HELP) { onSelect(Destination.HELP) }
            NavItem("◎", if (isArabic) "المجتمع" else "Community", selected == Destination.COMMUNITY) { onSelect(Destination.COMMUNITY) }
            NavItem("🎮", if (isArabic) "العب" else "Play", selected == Destination.PLAY) { onSelect(Destination.PLAY) }
            NavItem("♙", if (isArabic) "حسابي" else "Profile", selected == Destination.PROFILE) { onSelect(Destination.PROFILE) }
        }
    }
}

@Composable
private fun NavItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clickable(onClick = onClick).padding(horizontal = 9.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, color = if (selected) Blue else Muted, fontSize = 20.sp)
        Text(label, color = if (selected) Blue else Muted, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
