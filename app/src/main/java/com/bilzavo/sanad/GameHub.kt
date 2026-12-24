package com.bilzavo.sanad

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bilzavo.sanad.games.GameCategory
import com.bilzavo.sanad.games.GameCatalog
import com.bilzavo.sanad.games.PlayPreferences

private data class TermQuestion(
    val promptEn: String, val promptAr: String,
    val optionsEn: List<String>, val optionsAr: List<String>,
    val answer: Int, val explanationEn: String, val explanationAr: String
)
private val starterQuestions = listOf(
    TermQuestion("What does bradycardia mean?", "ماذا يعني مصطلح Bradycardia؟",
        listOf("Fast heart rate", "Slow heart rate", "High blood pressure"),
        listOf("سرعة ضربات القلب", "بطء ضربات القلب", "ارتفاع ضغط الدم"), 1,
        "Bradycardia means a slower-than-expected heart rate.", "يعني بطء القلب أن معدل ضربات القلب أقل من المتوقع."),
    TermQuestion("Which term means difficulty breathing?", "أي مصطلح يعني صعوبة التنفس؟",
        listOf("Dyspnea", "Dysphagia", "Diplopia"),
        listOf("Dyspnea – ضيق التنفس", "Dysphagia – صعوبة البلع", "Diplopia – ازدواج الرؤية"), 0,
        "Dyspnea means difficult or uncomfortable breathing.", "Dyspnea تعني صعوبة التنفس أو الشعور بعدم الارتياح أثناء التنفس."),
    TermQuestion("What is the medical term for low blood sugar?", "ما المصطلح الطبي لانخفاض سكر الدم؟",
        listOf("Hyperglycemia", "Hypoglycemia", "Hypertension"),
        listOf("Hyperglycemia – ارتفاع سكر الدم", "Hypoglycemia – انخفاض سكر الدم", "Hypertension – ارتفاع ضغط الدم"), 1,
        "Hypoglycemia means blood glucose lower than normal.", "Hypoglycemia تعني انخفاض مستوى الجلوكوز في الدم عن المعدل الطبيعي.")
)

@Composable
fun GameHub(isArabic: Boolean) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("sanad_play_preferences", Context.MODE_PRIVATE) }
    var interests by remember {
        mutableStateOf(prefs.getStringSet("interests", setOf("MEDICAL_TERMS", "WORD_GAMES"))
            .orEmpty().mapNotNull { runCatching { GameCategory.valueOf(it) }.getOrNull() }.toSet())
    }
    var personalize by remember { mutableStateOf(prefs.getBoolean("personalization_enabled", true)) }
    fun saveInterests(next: Set<GameCategory>) {
        interests = next
        prefs.edit().putStringSet("interests", next.map { it.name }.toSet()).apply()
    }
    var questionIndex by remember { mutableStateOf(-1) }
    var score by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var memoryActive by remember { mutableStateOf(false) }
    var memoryCards by remember { mutableStateOf(listOf("heart", "lung", "kidney", "heart", "lung", "kidney").shuffled()) }
    var memoryFirst by remember { mutableStateOf<Int?>(null) }
    var memorySecond by remember { mutableStateOf<Int?>(null) }
    var memoryMatched by remember { mutableStateOf(setOf<String>()) }
    var memoryMoves by remember { mutableStateOf(0) }
    val recommended = GameCatalog.recommend(PlayPreferences(interests = interests, personalizationEnabled = personalize))

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.fillMaxWidth().background(Color(0xFF102F45), RoundedCornerShape(22.dp)).padding(20.dp)) {
            Text(if (isArabic) "استراحة تستحقها 🎮" else "A break worth taking 🎮", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text(if (isArabic) "ألعاب قصيرة للتعلّم والتسلية." else "Short games for learning and fun.", color = Color(0xFFE1EEF2), modifier = Modifier.padding(top = 8.dp))
        }
        Text(if (isArabic) "ماذا تحب أن تلعب؟" else "What do you enjoy?", style = MaterialTheme.typography.titleMedium)
        Text(if (isArabic) "اختر اهتماماتك أو أوقف التخصيص. يمكنك تغييرها لاحقاً." else "Choose interests or turn personalization off. You can change these anytime.", color = Color(0xFF718491), style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FilterChip(selected = GameCategory.MEDICAL_TERMS in interests, onClick = { saveInterests(interests.toggle(GameCategory.MEDICAL_TERMS)) }, label = { Text(if (isArabic) "مصطلحات طبية" else "Medical terms") })
            FilterChip(selected = GameCategory.WORD_GAMES in interests, onClick = { saveInterests(interests.toggle(GameCategory.WORD_GAMES)) }, label = { Text(if (isArabic) "كلمات" else "Word games") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FilterChip(selected = GameCategory.MEMORY in interests, onClick = { saveInterests(interests.toggle(GameCategory.MEMORY)) }, label = { Text(if (isArabic) "ذاكرة" else "Memory") })
            FilterChip(selected = GameCategory.LOGIC_PUZZLES in interests, onClick = { saveInterests(interests.toggle(GameCategory.LOGIC_PUZZLES)) }, label = { Text(if (isArabic) "ألغاز" else "Puzzles") })
            FilterChip(selected = GameCategory.CASUAL in interests, onClick = { saveInterests(interests.toggle(GameCategory.CASUAL)) }, label = { Text(if (isArabic) "ترفيه" else "Casual") })
        }
        OutlinedButton(onClick = { personalize = !personalize; prefs.edit().putBoolean("personalization_enabled", personalize).apply() }) {
            Text(if (personalize) { if (isArabic) "إيقاف التخصيص" else "Turn personalization off" } else { if (isArabic) "تفعيل التخصيص" else "Turn personalization on" })
        }
        Text(if (isArabic) "مقترحة لك" else "Recommended for you", style = MaterialTheme.typography.titleMedium)
        recommended.forEach { item ->
            val title = when (item.game.id) {
                "term-match" -> if (isArabic) "تحدي المصطلحات الطبية" else "Medical Term Match"
                "word-sprint" -> if (isArabic) "سباق الكلمات الطبية" else "Medical Word Sprint"
                "memory-pairs" -> if (isArabic) "لعبة الذاكرة" else "Memory Pairs"
                else -> if (isArabic) "استراحة ألغاز منطقية" else "Logic Break"
            }
            val reason = when (item.reasonKey) {
                "reason_selected_interest" -> if (isArabic) "لأنك اخترت هذا النوع" else "Because you selected this interest"
                "reason_explore" -> if (isArabic) "اكتشف شيئاً جديداً" else "Explore something new"
                else -> if (isArabic) "قد يعجبك اكتشافه" else "Something new to discover"
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFE3EAED)), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().clickable { if (item.game.id == "term-match") { questionIndex = 0; score = 0; selected = null }
                    else if (item.game.id == "memory-pairs") { memoryActive = true; memoryCards = listOf("heart", "lung", "kidney", "heart", "lung", "kidney").shuffled(); memoryFirst = null; memorySecond = null; memoryMatched = emptySet(); memoryMoves = 0 } }.padding(15.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        Text(reason, color = Color(0xFF718491), style = MaterialTheme.typography.bodySmall)
                        Text(if (item.game.id == "term-match" || item.game.id == "memory-pairs") { if (isArabic) "متاحة دون إنترنت" else "Playable offline" } else { if (isArabic) "قيد التطوير" else "In development" }, color = if (item.game.id == "term-match" || item.game.id == "memory-pairs") Color(0xFF168B78) else Color(0xFF718491), style = MaterialTheme.typography.labelSmall)
                    }
                    Text(if (item.game.id == "term-match" || item.game.id == "memory-pairs") { if (isArabic) "ابدأ ←" else "Play →" } else { if (isArabic) "قريباً" else "Planned" }, color = Color(0xFF1769AA))
                }
            }
        }
        Text(if (isArabic) "الألعاب الأخرى ستضاف بعد اختبار كل لعبة." else "More games will appear after each one is built and tested.", color = Color(0xFF718491), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.padding(bottom = 6.dp))
    }

    if (memoryActive) {
        AlertDialog(
            onDismissRequest = { memoryActive = false },
            title = { Text(if (isArabic) "لعبة الذاكرة" else "Memory Pairs") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isArabic) "اعثر على الأزواج المتطابقة. المحاولات: $memoryMoves" else "Find the matching pairs. Moves: $memoryMoves")
                    listOf(0, 1, 2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (row * 2 until row * 2 + 2).forEach { index ->
                                val value = memoryCards[index]
                                val visible = index == memoryFirst || index == memorySecond || value in memoryMatched
                                val label = if (!visible) "?" else when (value) {
                                    "heart" -> if (isArabic) "قلب" else "Heart"
                                    "lung" -> if (isArabic) "رئة" else "Lung"
                                    else -> if (isArabic) "كلية" else "Kidney"
                                }
                                OutlinedButton(
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (value !in memoryMatched && index != memoryFirst && index != memorySecond) {
                                            if (memorySecond != null) { memoryFirst = null; memorySecond = null }
                                            if (memoryFirst == null) memoryFirst = index
                                            else {
                                                memorySecond = index
                                                memoryMoves++
                                                if (memoryCards[memoryFirst!!] == value) memoryMatched = memoryMatched + value
                                            }
                                        }
                                    },
                                    enabled = !visible
                                ) { Text(label) }
                            }
                        }
                    }
                    if (memoryMatched.size == 3) {
                        Text(if (isArabic) "أحسنت! أكملت اللعبة في $memoryMoves محاولات." else "Well done! Completed in $memoryMoves moves.")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    memoryCards = listOf("heart", "lung", "kidney", "heart", "lung", "kidney").shuffled()
                    memoryFirst = null; memorySecond = null; memoryMatched = emptySet(); memoryMoves = 0
                }) { Text(if (isArabic) "إعادة اللعب" else "Restart") }
            },
            dismissButton = { TextButton(onClick = { memoryActive = false }) { Text(if (isArabic) "إغلاق" else "Close") } }
        )
    }

    if (questionIndex >= 0) {
        val question = starterQuestions[questionIndex]
        AlertDialog(
            onDismissRequest = { questionIndex = -1 },
            title = { Text(if (isArabic) "تحدي المصطلحات · ${questionIndex + 1}/3" else "Term Match · ${questionIndex + 1}/3") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isArabic) question.promptAr else question.promptEn)
                    (if (isArabic) question.optionsAr else question.optionsEn).forEachIndexed { index, option ->
                        OutlinedButton(onClick = { if (selected == null) { selected = index; if (index == question.answer) score++ } }, enabled = selected == null) { Text(option) }
                    }
                    if (selected != null) {
                        Text(if (selected == question.answer) { if (isArabic) "إجابة صحيحة!" else "Correct!" } else { if (isArabic) "ليست الإجابة الصحيحة." else "Not quite." })
                        Text(if (isArabic) question.explanationAr else question.explanationEn, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (selected == null) questionIndex = -1
                    else if (questionIndex == starterQuestions.lastIndex) questionIndex = -2
                    else { questionIndex++; selected = null }
                }) { Text(if (selected == null) { if (isArabic) "إنهاء" else "Exit" } else if (questionIndex == starterQuestions.lastIndex) { if (isArabic) "النتيجة" else "Results" } else { if (isArabic) "التالي" else "Next" }) }
            }
        )
    } else if (questionIndex == -2) {
        AlertDialog(onDismissRequest = { questionIndex = -1 }, title = { Text(if (isArabic) "أحسنت!" else "Nice work!") }, text = { Text(if (isArabic) "نتيجتك: ${score} من 3" else "Your score: ${score} / 3") }, confirmButton = { TextButton(onClick = { questionIndex = -1 }) { Text(if (isArabic) "إغلاق" else "Close") } })
    }
}

private fun Set<GameCategory>.toggle(category: GameCategory): Set<GameCategory> =
    if (category in this) this - category else this + category
