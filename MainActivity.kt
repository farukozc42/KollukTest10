package com.ornek.kolluktest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import org.json.JSONObject
import kotlin.math.roundToInt

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF151D30)
private val Panel2 = Color(0xFF1C2940)
private val Accent = Color(0xFF63D6C5)
private val Muted = Color(0xFF9AA8BD)
private val Good = Color(0xFF43C58A)
private val Bad = Color(0xFFFF6B78)

data class Option(val key: String, val text: String)
data class Question(val id: Int, val section: Int, val sectionTitle: String, val number: Int, val question: String, val options: List<Option>, val answer: String?)
data class Section(val id: Int, val title: String, val count: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = JSONObject(assets.open("questions.json").bufferedReader().use { it.readText() })
        val sections = root.getJSONArray("sections").let { a -> (0 until a.length()).map { i -> a.getJSONObject(i).let { Section(it.getInt("id"), it.getString("title"), it.getInt("count")) } } }
        val questions = root.getJSONArray("questions").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i); val arr = o.getJSONArray("options")
            Question(o.getInt("id"), o.getInt("section"), o.getString("sectionTitle"), o.getInt("number"), o.getString("question"),
                (0 until arr.length()).map { k -> arr.getJSONObject(k).let { Option(it.getString("key"), it.getString("text")) } },
                if (o.isNull("answer")) null else o.getString("answer"))
        } }
        setContent { KollukApp(sections, questions) }
    }
}

@Composable fun KollukApp(sections: List<Section>, all: List<Question>) {
    var selectedSection by remember { mutableStateOf<Int?>(null) }
    var screen by remember { mutableStateOf("home") }
    var testQuestions by remember { mutableStateOf(emptyList<Question>()) }
    var answers by remember { mutableStateOf(mapOf<Int, String>()) }
    var result by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(10) }
    var shuffle by remember { mutableStateOf(false) }
    val base = if (selectedSection == null) all else all.filter { it.section == selectedSection }
    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Accent, onBackground = Color.White, onSurface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            when (screen) {
                "home" -> Home(sections, all.size, { selectedSection = it; screen = "topics" }, {
                    selectedSection = null; startTest(all, count, shuffle) { q -> testQuestions = q; answers = emptyMap(); result = false; screen = "quiz" }
                }, { count = it }, count, { shuffle = it }, shuffle)
                "topics" -> Topics(sections, selectedSection, all, { selectedSection = null; screen = "home" }, { s -> selectedSection = s; screen = "setup" })
                "setup" -> Setup(base, selectedSection?.let { sections.first { s -> s.id == it }.title } ?: "Tüm konular", count, { count = it }, shuffle, { shuffle = it }, { startTest(base, count, shuffle) { q -> testQuestions = q; answers = emptyMap(); result = false; screen = "quiz" } }, { screen = "topics" })
                "quiz" -> Quiz(testQuestions, answers, { answers = answers + (it.first to it.second) }, result, { result = true }, { result = false; answers = emptyMap() }, { screen = "home" })
            }
        }
    }
}

private fun startTest(source: List<Question>, count: Int, shuffle: Boolean, done: (List<Question>) -> Unit) {
    val q = if (shuffle) source.shuffled() else source
    done(q.take(if (count == 0) q.size else count))
}

@Composable fun Page(title: String, subtitle: String? = null, back: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (back != null) { IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }; Spacer(Modifier.width(4.dp)) }
            Column(Modifier.weight(1f)) { Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold); if (subtitle != null) Text(subtitle, color = Muted, fontSize = 13.sp) }
        }
        Spacer(Modifier.height(18.dp)); content()
    }
}

@Composable fun Home(sections: List<Section>, total: Int, openTopics: (Int?) -> Unit, quick: () -> Unit, setCount: (Int) -> Unit, count: Int, setShuffle: (Boolean) -> Unit, shuffle: Boolean) {
    Page("Kolluk Test", "Bilgini ölç, eksiklerini tamamla") {
        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(20.dp)) {
            Text("SINAVA HAZIR MISIN?", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp)); Text("Kolluk Bilgisi ve\nUygulamaları", fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 33.sp)
            Spacer(Modifier.height(8.dp)); Text("PDF soru havuzundan çalışma", color = Muted)
            Spacer(Modifier.height(20.dp)); Row(verticalAlignment = Alignment.CenterVertically) {
                Stat("$total", "Soru"); Spacer(Modifier.width(30.dp)); Stat("${sections.size}", "Konu")
            }
            Spacer(Modifier.height(20.dp)); Button(onClick = quick, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("TESTE BAŞLA", fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(22.dp)); Text("TEST AYARLARI", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp)); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(10,20,50,0).forEach { n -> FilterChip(selected = count == n, onClick = { setCount(n) }, label = { Text(if (n == 0) "Tümü" else "$n soru") }) } }
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Soruları karıştır", Modifier.weight(1f)); Switch(checked = shuffle, onCheckedChange = setShuffle) }
        Spacer(Modifier.height(12.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Text("KONULAR", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f)); TextButton(onClick = { openTopics(null) }) { Text("Tümünü gör") } }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) { items(sections.take(4)) { s -> SectionCard(s, { openTopics(s.id) }) } }
    }
}

@Composable fun Stat(value: String, label: String) { Column { Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold); Text(label, color = Muted, fontSize = 12.sp) } }
@Composable fun SectionCard(s: Section, click: () -> Unit) { Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(15.dp)).clickable(onClick = click).padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(38.dp).background(Panel2, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.MenuBook, null, tint = Accent) }; Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(s.title, maxLines = 2, fontWeight = FontWeight.SemiBold, fontSize = 13.sp); Text("${s.count} soru", color = Muted, fontSize = 12.sp) }; Icon(Icons.Default.ChevronRight, null, tint = Muted) } }

@Composable fun Topics(sections: List<Section>, selected: Int?, all: List<Question>, back: () -> Unit, choose: (Int) -> Unit) {
    Page("Konular", "PDF'deki konu sırasına göre", back) { LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(sections) { s -> SectionCard(s) { choose(s.id) } } } }
}

@Composable fun Setup(source: List<Question>, title: String, count: Int, setCount: (Int) -> Unit, shuffle: Boolean, setShuffle: (Boolean) -> Unit, start: () -> Unit, back: () -> Unit) {
    Page("Testi hazırla", title, back) {
        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
            Text("Soru sayısı", fontWeight = FontWeight.Bold); Spacer(Modifier.height(12.dp)); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(10,20,50,0).forEach { n -> FilterChip(selected = count == n, onClick = { setCount(n) }, label = { Text(if(n==0) "Tümü" else "$n") }, enabled = n == 0 || n <= source.size) } }
            Text("Bu konuda ${source.size} soru var.", color = Muted, fontSize = 12.sp); Spacer(Modifier.height(16.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Text("Soruları karıştır", Modifier.weight(1f)); Switch(shuffle, setShuffle) }
        }
        Spacer(Modifier.height(18.dp)); Button(onClick = start, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) { Text("TESTİ BAŞLAT") }
    }
}

@Composable fun Quiz(qs: List<Question>, answers: Map<Int,String>, setAnswer: (Pair<Int,String>) -> Unit, result: Boolean, check: () -> Unit, retry: () -> Unit, home: () -> Unit) {
    val correct = qs.count { it.answer != null && answers[it.id] == it.answer }
    val scored = qs.count { it.answer != null }
    val wrong = qs.count { it.answer != null && answers.containsKey(it.id) && answers[it.id] != it.answer }
    val unanswered = qs.size - answers.size
    Page(if(result) "Test sonucu" else "Test çöz", "${answers.size}/${qs.size} soru cevaplandı", if(result) home else null) {
        if (!result) {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(qs) { index, q ->
                    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(17.dp)).padding(16.dp)) {
                        Text("SORU ${index+1} / ${qs.size}", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp)); Text(q.question, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp)
                        Spacer(Modifier.height(12.dp)); q.options.forEach { op ->
                            val chosen = answers[q.id] == op.key
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp).background(if(chosen) Color(0xFF24443F) else Panel2, RoundedCornerShape(11.dp)).clickable { setAnswer(q.id to op.key) }.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Box(Modifier.size(25.dp).background(if(chosen) Accent else Color(0xFF33415A), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { Text(op.key, color = if(chosen) Bg else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                                Spacer(Modifier.width(10.dp)); Text(op.text, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp)); Button(onClick = check, enabled = answers.isNotEmpty(), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) { Text("TESTİ BİTİR VE KONTROL ET") }; Spacer(Modifier.height(10.dp))
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(20.dp)) {
                    Text("BAŞARI PUANI", color = Muted, fontSize = 12.sp); Text(if(scored==0) "—" else "${(correct * 100f / scored).roundToInt()}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Accent)
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) { Stat("$correct", "Doğru"); Stat("$wrong", "Yanlış"); Stat("$unanswered", "Boş") }
                    if (qs.any { it.answer == null }) { Spacer(Modifier.height(10.dp)); Text("PDF'de cevap anahtarı bulunmayan soru puanlamaya dahil edilmedi.", color = Muted, fontSize = 12.sp) }
                }
                Spacer(Modifier.height(14.dp)); Text("YANLIŞ VE BOŞ CEVAPLAR", fontWeight = FontWeight.Bold)
                qs.filter { it.answer == null || answers[it.id] != it.answer }.forEach { q ->
                    Column(Modifier.fillMaxWidth().padding(top=9.dp).background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)) {
                        Text(q.question, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Senin cevabın: ${answers[q.id] ?: "Boş"}", color = Bad, fontSize = 12.sp)
                        Text("Doğru cevap: ${q.answer ?: "PDF'de belirtilmemiş"}", color = Good, fontSize = 12.sp)
                        q.answer?.let { key -> Text(q.options.firstOrNull { it.key == key }?.text ?: "", color = Muted, fontSize = 12.sp) }
                    }
                }
            }
            Button(onClick = retry, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("TEKRAR ÇÖZ") }; Spacer(Modifier.height(8.dp)); OutlinedButton(onClick = home, modifier = Modifier.fillMaxWidth()) { Text("ANA SAYFA") }; Spacer(Modifier.height(8.dp))
        }
    }
}
