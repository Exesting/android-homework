package ru.detmir.kmp.core.network.itis.android.inception26

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
 import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.detmir.kmp.core.network.itis.android.inception26.ui.theme.Itisandroidinception26Theme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Itisandroidinception26Theme { HomeworkApp(this) } }
    }
}

private enum class SortMode(val title: String) { ALPHABET("По алфавиту"), ID("По ID"), NEWEST("По дате: сначала новые") }
private data class Movie(val id: Int, val title: String, val date: LocalDate)

private val movies = listOf(
    Movie(14, "Аватар", LocalDate.of(2022, 12, 16)), Movie(3, "Бегущий по лезвию 2049", LocalDate.of(2017, 10, 5)),
    Movie(19, "Властелин колец", LocalDate.of(2001, 12, 19)), Movie(7, "Гравитация", LocalDate.of(2013, 10, 3)),
    Movie(1, "Дюна", LocalDate.of(2021, 9, 15)), Movie(11, "Интерстеллар", LocalDate.of(2014, 11, 6)),
    Movie(20, "К звёздам", LocalDate.of(2019, 9, 19)), Movie(5, "Ла-Ла Ленд", LocalDate.of(2016, 12, 8)),
    Movie(16, "Матрица", LocalDate.of(1999, 3, 31)), Movie(9, "Начало", LocalDate.of(2010, 7, 16)),
    Movie(12, "Остров проклятых", LocalDate.of(2010, 2, 18)), Movie(2, "Паразиты", LocalDate.of(2019, 5, 30)),
    Movie(18, "Побег из Шоушенка", LocalDate.of(1994, 9, 10)), Movie(6, "Прибытие", LocalDate.of(2016, 9, 1)),
    Movie(15, "Семь", LocalDate.of(1995, 9, 22)), Movie(4, "Тёмный рыцарь", LocalDate.of(2008, 7, 14)),
    Movie(10, "Форрест Гамп", LocalDate.of(1994, 7, 6)), Movie(17, "Ходячий замок", LocalDate.of(2004, 11, 20)),
    Movie(8, "Человек-паук: Через вселенные", LocalDate.of(2018, 12, 6)), Movie(13, "Шоу Трумана", LocalDate.of(1998, 6, 5))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun HomeworkApp(context: Context) {
    val preferences = remember { context.getSharedPreferences("homework_4", Context.MODE_PRIVATE) }
    var onboardingVisible by remember { mutableStateOf(!preferences.getBoolean("onboarding_done", false)) }
    var sortingVisible by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(SortMode.entries[preferences.getInt("sort_mode", 0)]) }
    val sorted = remember(sortMode) { when (sortMode) { SortMode.ALPHABET -> movies.sortedBy { it.title }; SortMode.ID -> movies.sortedBy { it.id }; SortMode.NEWEST -> movies.sortedByDescending { it.date } } }
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Кинотека") }) },
        floatingActionButton = { FloatingActionButton(onClick = { sortingVisible = true }) { Icon(Icons.Default.Sort, "Открыть сортировку") } }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 8.dp, 16.dp, padding.calculateBottomPadding() + 88.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sorted, key = { it.id }) { MovieCard(it) }
        }
    }
    if (onboardingVisible) OnboardingSheet { preferences.edit().putBoolean("onboarding_done", true).apply(); onboardingVisible = false }
    if (sortingVisible) SortingSheet(sortMode, { mode -> preferences.edit().putInt("sort_mode", mode.ordinal).apply(); sortMode = mode; sortingVisible = false }, { sortingVisible = false })
}

@Composable private fun MovieCard(movie: Movie) {
    val formatter = remember { DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru")) }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(movie.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp)); Text("ID: ${movie.id}  •  ${movie.date.format(formatter)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun OnboardingSheet(onFinished: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { newValue -> newValue != SheetValue.Hidden }
    )
    ModalBottomSheet(onDismissRequest = {}, sheetState = sheetState, sheetGesturesEnabled = false, properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)) {
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 28.dp)) {
            AnimatedContent(page, transitionSpec = { if (targetState > initialState) slideInHorizontally(tween(280)) { it } togetherWith slideOutHorizontally(tween(280)) { -it } else slideInHorizontally(tween(280)) { -it } togetherWith slideOutHorizontally(tween(280)) { it } }, label = "onboarding_page") { OnboardingPicture(it) }
            Spacer(Modifier.height(16.dp)); Dots(page); Spacer(Modifier.height(12.dp))
            Text(onboardingTitles[page], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp)); Text(onboardingDescriptions[page], style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { page-- }, enabled = page > 0) { Text("Назад") }
                Button(onClick = { if (page == 4) onFinished() else page++ }) { Text(if (page == 4) "Завершить" else "Вперёд") }
            }
        }
    }
}

private val onboardingTitles = listOf("Добро пожаловать!", "Любимые фильмы", "Удобный список", "Выберите порядок", "Всё готово")
private val onboardingDescriptions = listOf("Познакомьтесь с вашей личной кинотекой.", "Здесь собраны 20 фильмов с названием, ID и датой.", "Листайте коллекцию в удобном темпе.", "Используйте кнопку внизу, чтобы изменить сортировку.", "Приятного просмотра!")
private val illustrationColors = listOf(Color(0xFF6750A4), Color(0xFF006C4C), Color(0xFF355F9E), Color(0xFF9C4146), Color(0xFF745B00))

@Composable private fun OnboardingPicture(page: Int) {
    val accent = illustrationColors[page]
    Box(Modifier.fillMaxWidth().aspectRatio(1.65f).clip(RoundedCornerShape(28.dp)).background(accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(170.dp)) { val w = size.width; val h = size.height
            drawCircle(accent.copy(alpha = .22f), w * .46f, androidx.compose.ui.geometry.Offset(w / 2, h / 2))
            when (page) {
                0 -> { drawRoundRect(accent, androidx.compose.ui.geometry.Offset(w*.19f,h*.23f), androidx.compose.ui.geometry.Size(w*.62f,h*.54f), androidx.compose.ui.geometry.CornerRadius(20f)); drawCircle(Color.White, w*.09f, androidx.compose.ui.geometry.Offset(w*.5f,h*.5f)) }
                1 -> { drawCircle(accent, w*.29f, androidx.compose.ui.geometry.Offset(w*.5f,h*.5f)); drawCircle(Color.White, w*.08f, androidx.compose.ui.geometry.Offset(w*.42f,h*.42f)); drawCircle(Color.White, w*.08f, androidx.compose.ui.geometry.Offset(w*.58f,h*.58f)) }
                2 -> repeat(3) { i -> drawRoundRect(accent, androidx.compose.ui.geometry.Offset(w*.22f,h*(.22f+i*.19f)), androidx.compose.ui.geometry.Size(w*.56f,h*.12f), androidx.compose.ui.geometry.CornerRadius(16f)) }
                3 -> { drawLine(accent, androidx.compose.ui.geometry.Offset(w*.25f,h*.68f), androidx.compose.ui.geometry.Offset(w*.75f,h*.32f), 18f); drawCircle(accent, w*.1f, androidx.compose.ui.geometry.Offset(w*.25f,h*.68f)); drawCircle(accent, w*.1f, androidx.compose.ui.geometry.Offset(w*.75f,h*.32f)) }
                else -> { drawCircle(accent, w*.3f, androidx.compose.ui.geometry.Offset(w*.5f,h*.5f), style = Stroke(18f)); drawLine(accent, androidx.compose.ui.geometry.Offset(w*.34f,h*.51f), androidx.compose.ui.geometry.Offset(w*.46f,h*.65f), 18f); drawLine(accent, androidx.compose.ui.geometry.Offset(w*.46f,h*.65f), androidx.compose.ui.geometry.Offset(w*.7f,h*.36f), 18f) }
            }
        }
    }
}
@Composable private fun Dots(selected: Int) = Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { repeat(5) { i -> Box(Modifier.padding(horizontal = 4.dp).size(if (i == selected) 10.dp else 8.dp).clip(CircleShape).background(if (i == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)) } }

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun SortingSheet(selected: SortMode, onSelected: (SortMode) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) { Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Text("Сортировка", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp))
        SortMode.entries.forEach { mode -> ListItem(headlineContent = { Text(mode.title) }, leadingContent = { RadioButton(selected == mode, null) }, trailingContent = { if (selected == mode) Icon(Icons.Default.Check, "Выбрано") }, modifier = Modifier.fillMaxWidth().clickable { onSelected(mode) }); HorizontalDivider() }
    } }
}
