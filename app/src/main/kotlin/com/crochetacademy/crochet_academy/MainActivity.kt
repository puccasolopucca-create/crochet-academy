package com.crochetacademy.crochet_academy

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.crochetacademy.crochet_academy.ads.AdConfig
import com.crochetacademy.crochet_academy.ads.AdPlacement
import com.crochetacademy.crochet_academy.ads.AdPolicy
import com.crochetacademy.crochet_academy.ads.BannerAdSlot
import com.crochetacademy.crochet_academy.ads.LocalConsentManager
import com.crochetacademy.crochet_academy.ads.PrivacyOptionsAction
import com.crochetacademy.crochet_academy.ads.ProvideAdvertising
import com.crochetacademy.crochet_academy.data.Catalog
import com.crochetacademy.crochet_academy.data.CrochetPattern
import com.crochetacademy.crochet_academy.data.ImageAssetPaths
import com.crochetacademy.crochet_academy.data.Lesson
import com.crochetacademy.crochet_academy.data.LibraryItem
import com.crochetacademy.crochet_academy.data.catalogImageAsset
import com.crochetacademy.crochet_academy.ui.CrochetTheme
import com.crochetacademy.crochet_academy.ui.StudioBackground
import com.crochetacademy.crochet_academy.ui.StudioLine
import com.crochetacademy.crochet_academy.ui.StudioPrimary
import com.crochetacademy.crochet_academy.ui.StudioText

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as CrochetAcademyApp
        // The consent check only runs in builds that can show ads.
        if (BuildConfig.ADS_ENABLED) app.consentManager.requestOnLaunch(this)
        setContent {
            val viewModel: StudioViewModel = viewModel()
            val language by viewModel.language.collectAsState()
            LaunchedEffect(language) {
                val applied = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (!applied.equals(language, ignoreCase = true)) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
                }
            }
            ProvideAdvertising(app.adMobManager, app.consentManager) {
                CrochetTheme {
                    CrochetApp(viewModel)
                }
            }
        }
    }
}

private data class Tab(val route: String, val label: Int, val icon: @Composable () -> Unit)

@Composable
private fun CrochetApp(viewModel: StudioViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route?.substringBefore("?") ?: "home"
    val tabs = listOf(
        Tab("home", R.string.nav_home) { Icon(Icons.Outlined.Home, null) },
        Tab("learn", R.string.nav_learn) { Icon(Icons.Outlined.School, null) },
        Tab("patterns", R.string.nav_patterns) { Icon(Icons.Outlined.GridView, null) },
        Tab("saved", R.string.nav_saved) { Icon(Icons.Outlined.BookmarkBorder, null) },
        Tab("profile", R.string.nav_profile) { Icon(Icons.Outlined.Person, null) },
    )
    val showBar = route in tabs.map { it.route }
    Scaffold(
        containerColor = StudioBackground,
        topBar = {
            if (AdConfig.useOfficialTestAds()) {
                Surface(color = StudioText) {
                    Text(
                        stringResource(R.string.debug_test_ads_indicator),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        color = StudioBackground,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = androidx.compose.ui.graphics.Color.White) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = tab.icon,
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(padding),
        ) {
            composable("home") { HomeScreen(viewModel, nav::navigate) }
            composable(
                "learn?level={level}",
                arguments = listOf(navArgument("level") { type = NavType.StringType; defaultValue = "" }),
            ) { entry ->
                LearnScreen(viewModel, entry.arguments?.getString("level").orEmpty(), nav::navigate)
            }
            composable("learn") { LearnScreen(viewModel, "", nav::navigate) }
            composable(
                "patterns?category={category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType; defaultValue = "" }),
            ) { entry ->
                PatternsScreen(viewModel, entry.arguments?.getString("category").orEmpty(), nav::navigate)
            }
            composable("patterns") { PatternsScreen(viewModel, "", nav::navigate) }
            composable("saved") { SavedScreen(viewModel, nav::navigate) }
            composable("profile") { ProfileScreen(viewModel, nav::navigate) }
            composable(
                "lesson/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                LessonDetailScreen(viewModel, entry.arguments?.getString("id").orEmpty(), nav::popBackStack)
            }
            composable(
                "pattern/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                PatternDetailScreen(viewModel, entry.arguments?.getString("id").orEmpty(), nav::popBackStack)
            }
            composable(
                "search?q={q}",
                arguments = listOf(navArgument("q") { type = NavType.StringType; defaultValue = "" }),
            ) { entry ->
                SearchScreen(viewModel, entry.arguments?.getString("q").orEmpty(), nav::popBackStack, nav::navigate)
            }
            composable("settings") { SettingsScreen(viewModel, nav::popBackStack) }
            composable("sign-in") { SignInScreen(nav::popBackStack) }
        }
    }
}

@Composable
private fun CatalogBody(
    viewModel: StudioViewModel,
    content: @Composable (Catalog, String) -> Unit,
) {
    val catalog by viewModel.catalog.collectAsState()
    val error by viewModel.catalogError.collectAsState()
    val language by viewModel.language.collectAsState()
    val loaded = catalog
    when {
        loaded != null -> content(loaded, language)
        error -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(stringResource(R.string.error_title), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.error_body))
            TextButton(onClick = viewModel::reloadCatalog) { Text(stringResource(R.string.retry)) }
        }
        else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = StudioPrimary)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.loading_message))
            }
        }
    }
}

@Composable
private fun HomeScreen(viewModel: StudioViewModel, navigate: (String) -> Unit) {
    CatalogBody(viewModel) { catalog, language ->
        val progress by viewModel.progress.collectAsState()
        var query by remember { mutableStateOf("") }
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineLarge)
                Text(stringResource(R.string.welcome_subtitle))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    singleLine = true,
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = { navigate("search?q=${Uri.encode(query)}") }) {
                                Icon(Icons.Outlined.Search, stringResource(R.string.search_title))
                            }
                        }
                    },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Search,
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSearch = {
                            if (query.isNotBlank()) navigate("search?q=${Uri.encode(query)}")
                        },
                    ),
                )
            }
            catalog.featured?.let { pattern ->
                item {
                    StudioCard(onClick = { navigate("pattern/${pattern.id}") }) {
                        AssetImage(pattern.image, Modifier.fillMaxWidth().height(170.dp))
                        Column(Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.featured_label), style = MaterialTheme.typography.labelLarge)
                            Text(pattern.title.text(language), style = MaterialTheme.typography.headlineSmall)
                            Text(pattern.summary.text(language), maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { navigate("pattern/${pattern.id}") }) {
                                Text(stringResource(R.string.view_project))
                            }
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.section_paths), style = MaterialTheme.typography.titleLarge) }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(homePaths()) { path ->
                        StudioCard(onClick = { navigate(path.route) }, modifier = Modifier.width(168.dp)) {
                            AssetImage(path.image, Modifier.fillMaxWidth().height(84.dp))
                            Column(Modifier.padding(14.dp)) {
                                Text(stringResource(path.title), style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(path.subtitle), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            }
                        }
                    }
                }
            }
            item {
                SectionLink(stringResource(R.string.section_popular)) { navigate("learn") }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(catalog.popularLessons) { lesson ->
                        ContentCard(
                            title = lesson.title.text(language),
                            meta = lessonMeta(lesson.level, lesson.minutes),
                            image = lesson.image,
                            progress = ratio(progress, lesson.id, lesson.steps.size),
                            onClick = { navigate("lesson/${lesson.id}") },
                        )
                    }
                }
            }
            item { SectionLink(stringResource(R.string.section_recommended)) { navigate("patterns") } }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(catalog.recommendedPatterns) { pattern ->
                        ContentCard(
                            title = pattern.title.text(language),
                            meta = patternMeta(pattern),
                            image = pattern.image,
                            progress = ratio(progress, pattern.id, pattern.steps.size),
                            onClick = { navigate("pattern/${pattern.id}") },
                        )
                    }
                }
            }
            item { SectionLink(stringResource(R.string.section_recent)) { navigate("search?q=") } }
            items(catalog.recent()) { item ->
                LibraryRow(item, language, progress, navigate)
            }
            item { BannerAdSlot(AdPlacement.HOME) }
        }
    }
}

private data class PathLink(val title: Int, val subtitle: Int, val route: String, val image: String)

private fun homePaths() = listOf(
    PathLink(R.string.level_beginner, R.string.path_beginner, "learn?level=beginner", ImageAssetPaths.category("beginner")),
    PathLink(R.string.level_intermediate, R.string.path_intermediate, "learn?level=intermediate", ImageAssetPaths.category("intermediate")),
    PathLink(R.string.level_advanced, R.string.path_advanced, "learn?level=advanced", ImageAssetPaths.category("advanced")),
    PathLink(R.string.category_amigurumi, R.string.path_amigurumi, "patterns?category=amigurumi", ImageAssetPaths.category("amigurumi")),
    PathLink(R.string.category_bags, R.string.path_bags, "patterns?category=bags", ImageAssetPaths.category("bags")),
    PathLink(R.string.category_home, R.string.path_home, "patterns?category=homeDecor", ImageAssetPaths.category("home")),
)

@Composable
private fun LearnScreen(viewModel: StudioViewModel, initialLevel: String, navigate: (String) -> Unit) {
    CatalogBody(viewModel) { catalog, language ->
        val progress by viewModel.progress.collectAsState()
        var level by remember(initialLevel) { mutableStateOf(initialLevel) }
        val lessons = catalog.lessons.filter { level.isBlank() || it.level == level }
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(stringResource(R.string.learn_title), style = MaterialTheme.typography.headlineLarge)
                Text(stringResource(R.string.learn_subtitle))
                Spacer(Modifier.height(8.dp))
                LevelChips(level) { level = it }
                Text(stringResource(R.string.lesson_count, lessons.size), style = MaterialTheme.typography.bodySmall)
            }
            items(lessons) { lesson ->
                LibraryRow(LibraryItem.LessonItem(lesson), language, progress, navigate)
            }
            item { BannerAdSlot(AdPlacement.LEARN) }
        }
    }
}

@Composable
private fun PatternsScreen(viewModel: StudioViewModel, initialCategory: String, navigate: (String) -> Unit) {
    CatalogBody(viewModel) { catalog, language ->
        val progress by viewModel.progress.collectAsState()
        var category by remember(initialCategory) { mutableStateOf(initialCategory) }
        var query by remember { mutableStateOf("") }
        val patterns = catalog.patterns.filter {
            (category.isBlank() || it.category == category) && it.matches(query)
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Text(stringResource(R.string.patterns_title), style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.patterns_subtitle))
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                singleLine = true,
            )
            CategoryChips(category) { category = it }
            if (patterns.isEmpty()) {
                Text(stringResource(R.string.patterns_empty_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.patterns_empty_body))
            } else {
                Text(stringResource(R.string.results_count, patterns.size))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp),
                ) {
                    items(patterns, key = { it.id }) { pattern ->
                        ContentCard(
                            title = pattern.title.text(language),
                            meta = patternMeta(pattern),
                            image = pattern.image,
                            progress = ratio(progress, pattern.id, pattern.steps.size),
                            onClick = { navigate("pattern/${pattern.id}") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            BannerAdSlot(AdPlacement.PATTERNS)
        }
    }
}

@Composable
private fun SavedScreen(viewModel: StudioViewModel, navigate: (String) -> Unit) {
    CatalogBody(viewModel) { catalog, language ->
        val lessonsSaved by viewModel.favoriteLessons.collectAsState()
        val patternsSaved by viewModel.favoritePatterns.collectAsState()
        val progress by viewModel.progress.collectAsState()
        val lessons = catalog.lessons.filter { it.id in lessonsSaved }
        val patterns = catalog.patterns.filter { it.id in patternsSaved }
        if (lessons.isEmpty() && patterns.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text(stringResource(R.string.saved_empty_title), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.saved_empty_body))
                Spacer(Modifier.height(12.dp))
                Button(onClick = { navigate("patterns") }) { Text(stringResource(R.string.browse_patterns)) }
                TextButton(onClick = { navigate("learn") }) { Text(stringResource(R.string.browse_lessons)) }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text(stringResource(R.string.saved_title), style = MaterialTheme.typography.headlineLarge)
                    Text(stringResource(R.string.saved_subtitle))
                }
                if (lessons.isNotEmpty()) {
                    item { Text(stringResource(R.string.saved_lessons), style = MaterialTheme.typography.titleLarge) }
                    items(lessons) { lesson ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) {
                                LibraryRow(LibraryItem.LessonItem(lesson), language, progress, navigate)
                            }
                            IconButton(onClick = { viewModel.toggleLessonFavorite(lesson.id) }) {
                                Icon(Icons.Rounded.Close, stringResource(R.string.remove))
                            }
                        }
                    }
                }
                if (patterns.isNotEmpty()) {
                    item { Text(stringResource(R.string.saved_patterns), style = MaterialTheme.typography.titleLarge) }
                    items(patterns) { pattern ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) {
                                LibraryRow(LibraryItem.PatternItem(pattern), language, progress, navigate)
                            }
                            IconButton(onClick = { viewModel.togglePatternFavorite(pattern.id) }) {
                                Icon(Icons.Rounded.Close, stringResource(R.string.remove))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(viewModel: StudioViewModel, navigate: (String) -> Unit) {
    CatalogBody(viewModel) { catalog, _ ->
        val progress by viewModel.progress.collectAsState()
        val savedLessons by viewModel.favoriteLessons.collectAsState()
        val savedPatterns by viewModel.favoritePatterns.collectAsState()
        val language by viewModel.language.collectAsState()
        val finished = catalog.lessons.count { lesson ->
            progress[lesson.id].orEmpty().size >= lesson.steps.size && lesson.steps.isNotEmpty()
        }
        val inProgress = catalog.lessons.count { lesson ->
            val done = progress[lesson.id].orEmpty().size
            done in 1 until lesson.steps.size
        }
        val overall = if (catalog.lessons.isEmpty()) 0f else {
            catalog.lessons.sumOf { lesson ->
                val total = lesson.steps.size.coerceAtLeast(1)
                progress[lesson.id].orEmpty().size.coerceAtMost(total).toDouble() / total
            }.toFloat() / catalog.lessons.size
        }
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.profile_name), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.profile_subtitle))
            }
            item {
                StudioCard {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.section_progress), style = MaterialTheme.typography.titleMedium)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(R.string.overall_progress))
                            Text(stringResource(R.string.progress_percent, (overall * 100).toInt()))
                        }
                        LinearProgressIndicator(
                            progress = { overall },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            color = StudioPrimary,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Stat(finished.toString(), stringResource(R.string.stat_finished))
                            Stat(inProgress.toString(), stringResource(R.string.stat_in_progress))
                            Stat((savedLessons.size + savedPatterns.size).toString(), stringResource(R.string.stat_saved))
                        }
                    }
                }
            }
            item { LanguageCard(language, viewModel::setLanguage) }
            item {
                StudioCard(onClick = { navigate("settings") }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.settings_subtitle))
                    }
                }
                Spacer(Modifier.height(12.dp))
                StudioCard(onClick = { navigate("sign-in") }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.sign_in_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.sign_in_subtitle))
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailScreen(viewModel: StudioViewModel, id: String, back: () -> Unit) {
    CatalogBody(viewModel) { catalog, language ->
        val lesson = catalog.lesson(id)
        if (lesson == null) {
            Missing(back)
        } else {
            val progress by viewModel.progress.collectAsState()
            val saved by viewModel.favoriteLessons.collectAsState()
            DetailBody(
                title = lesson.title.text(language),
                summary = lesson.summary.text(language),
                image = lesson.image,
                meta = lessonMeta(lesson.level, lesson.minutes),
                done = progress[lesson.id].orEmpty(),
                steps = lesson.steps.map { it.text(language) },
                saved = lesson.id in saved,
                onBack = back,
                onSave = { viewModel.toggleLessonFavorite(lesson.id) },
                onToggle = { viewModel.toggleStep(lesson.id, it) },
                youtubeId = lesson.youtubeId,
                extraTitle = stringResource(R.string.you_will_learn),
                extra = lesson.outcomes.map { it.text(language) },
            )
        }
    }
}

@Composable
private fun PatternDetailScreen(viewModel: StudioViewModel, id: String, back: () -> Unit) {
    CatalogBody(viewModel) { catalog, language ->
        val pattern = catalog.pattern(id)
        if (pattern == null) {
            Missing(back)
        } else {
            val progress by viewModel.progress.collectAsState()
            val saved by viewModel.favoritePatterns.collectAsState()
            DetailBody(
                title = pattern.title.text(language),
                summary = pattern.summary.text(language),
                image = pattern.image,
                meta = patternMeta(pattern),
                done = progress[pattern.id].orEmpty(),
                steps = pattern.steps.map { it.text(language) },
                saved = pattern.id in saved,
                onBack = back,
                onSave = { viewModel.togglePatternFavorite(pattern.id) },
                onToggle = { viewModel.toggleStep(pattern.id, it) },
                youtubeId = pattern.youtubeId,
                extraTitle = stringResource(R.string.materials_title),
                extra = pattern.materials.map { it.text(language) },
            )
        }
    }
}

@Composable
private fun SearchScreen(
    viewModel: StudioViewModel,
    initialQuery: String,
    back: () -> Unit,
    navigate: (String) -> Unit,
) {
    CatalogBody(viewModel) { catalog, language ->
        val progress by viewModel.progress.collectAsState()
        var query by remember { mutableStateOf(initialQuery) }
        val lessons = catalog.lessons.filter { it.matches(query) }
        val patterns = catalog.patterns.filter { it.matches(query) }
        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = back) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.go_back)) }
                Text(stringResource(R.string.search_title), style = MaterialTheme.typography.titleLarge)
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                singleLine = true,
            )
            if (query.isNotBlank() && lessons.isEmpty() && patterns.isEmpty()) {
                Column(Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.search_empty_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.search_empty_body))
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(if (query.isBlank()) catalog.recent(6) else lessons.map { LibraryItem.LessonItem(it) } + patterns.map { LibraryItem.PatternItem(it) }) { item ->
                        LibraryRow(item, language, progress, navigate)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(viewModel: StudioViewModel, back: () -> Unit) {
    val language by viewModel.language.collectAsState()
    var confirm by remember { mutableStateOf(false) }
    var resetDone by remember { mutableStateOf(false) }
    var about by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.go_back)) }
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
        }
        Text(stringResource(R.string.settings_subtitle))
        LanguageCard(language, viewModel::setLanguage)
        PrivacyOptionsCard()
        PrivacyPolicyCard()
        StudioCard(onClick = { about = true }) {
            Text(stringResource(R.string.about_title), modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
        }
        StudioCard(onClick = { confirm = true }) {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.reset_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.reset_body))
            }
        }
        if (resetDone) Text(stringResource(R.string.reset_done))
        val version = LocalContext.current.packageManager.getPackageInfo(LocalContext.current.packageName, 0).versionName
        Text(stringResource(R.string.version_label, version ?: "1.0.0"), style = MaterialTheme.typography.bodySmall)
    }
    if (confirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.reset_title)) },
            text = { Text(stringResource(R.string.reset_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetLearning()
                    resetDone = true
                    confirm = false
                }) { Text(stringResource(R.string.reset_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.reset_cancel)) }
            },
        )
    }
    if (about) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { about = false },
            title = { Text(stringResource(R.string.about_title)) },
            text = { Text(stringResource(R.string.about_body)) },
            confirmButton = {
                TextButton(onClick = { about = false }) { Text(stringResource(R.string.close)) }
            },
        )
    }
}

private const val PRIVACY_POLICY_URL = "https://sites.google.com/view/youness-devl/home"

@Composable
private fun PrivacyPolicyCard() {
    val context = LocalContext.current
    StudioCard(onClick = {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: ActivityNotFoundException) {
        }
    }) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.privacy_policy_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.privacy_policy_body))
        }
    }
}

@Composable
private fun PrivacyOptionsCard() {
    if (!BuildConfig.ADS_ENABLED) return
    val consent = LocalConsentManager.current ?: return
    val snapshot by consent.snapshot.collectAsState()
    val activity = LocalActivity.current
    val required = snapshot.privacyOptionsRequired
    val host = activity
    StudioCard(
        onClick = host?.takeIf {
            AdPolicy.privacyOptionsAction(required) == PrivacyOptionsAction.OPEN_FORM
        }?.let { activity ->
            { consent.showPrivacyOptions(activity) }
        },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.privacy_ads_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.privacy_ads_body))
            Text(
                if (required) {
                    stringResource(R.string.privacy_ads_open)
                } else {
                    stringResource(R.string.privacy_ads_unavailable)
                },
                style = MaterialTheme.typography.labelLarge,
            )
            snapshot.errorMessage?.let {
                Text(stringResource(R.string.privacy_ads_error))
            }
        }
    }
}

@Composable
private fun SignInScreen(back: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IconButton(onClick = back) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.go_back)) }
        Text(stringResource(R.string.sign_in_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.sign_in_body), style = MaterialTheme.typography.bodyLarge)
        Button(onClick = back) { Text(stringResource(R.string.continue_guest)) }
    }
}

@Composable
private fun DetailBody(
    title: String,
    summary: String,
    image: String?,
    meta: String,
    done: Set<Int>,
    steps: List<String>,
    saved: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onToggle: (Int) -> Unit,
    youtubeId: String?,
    extraTitle: String,
    extra: List<String>,
) {
    val status = when (progressStatus(done.size, steps.size)) {
        "finished" -> stringResource(R.string.finished_label)
        "inProgress" -> stringResource(R.string.in_progress_label)
        else -> stringResource(R.string.not_started_label)
    }
    LazyColumn {
        item {
            Box {
                AssetImage(
                    image,
                    Modifier.fillMaxWidth().height(230.dp).background(StudioBackground),
                    contentScale = ContentScale.Fit,
                    contentDescription = title,
                )
                IconButton(onClick = onBack, modifier = Modifier.padding(8.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.go_back))
                }
            }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Text(summary)
                Text(meta, style = MaterialTheme.typography.bodySmall)
                Text(status, style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.progress_label))
                LinearProgressIndicator(
                    progress = { ratioValue(done.size, steps.size) },
                    modifier = Modifier.fillMaxWidth(),
                    color = StudioPrimary,
                )
                Text(stringResource(R.string.progress_percent, (ratioValue(done.size, steps.size) * 100).toInt()))
                Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                    Icon(if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (saved) stringResource(R.string.saved_state) else stringResource(R.string.save))
                }
                if (!youtubeId.isNullOrBlank()) {
                    TutorialBlock(youtubeId)
                }
                Text(extraTitle, style = MaterialTheme.typography.titleLarge)
                extra.forEach { Text("• $it") }
                Text(stringResource(R.string.steps_title), style = MaterialTheme.typography.titleLarge)
            }
        }
        items(steps.size) { index ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = index in done, onCheckedChange = { onToggle(index) })
                Text(steps[index], modifier = Modifier.weight(1f))
            }
        }
        item { Spacer(Modifier.height(28.dp)) }
    }
}

@Composable
private fun TutorialBlock(youtubeId: String) {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }
    val needsConnection = stringResource(R.string.tutorial_needs_connection)
    Text(stringResource(R.string.watch_tutorial), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(R.string.tutorial_body))
    OutlinedButton(onClick = {
        val uri = Uri.parse("https://www.youtube.com/watch?v=$youtubeId")
        val opened = try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
        message = if (opened) null else needsConnection
    }) {
        Icon(Icons.Rounded.PlayCircle, stringResource(R.string.watch_tutorial))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.watch_tutorial))
    }
    message?.let { Text(it) }
}

@Composable
private fun Missing(back: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text(stringResource(R.string.not_found_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.not_found_body))
        Button(onClick = back) { Text(stringResource(R.string.go_back)) }
    }
}

@Composable
private fun LanguageCard(language: String, onChange: (String) -> Unit) {
    StudioCard {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.section_preferences), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.language_title))
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = language != "fr",
                    onClick = { onChange("en") },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) { Text(stringResource(R.string.language_english)) }
                SegmentedButton(
                    selected = language == "fr",
                    onClick = { onChange("fr") },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) { Text(stringResource(R.string.language_french)) }
            }
        }
    }
}

@Composable
private fun LevelChips(selected: String, onSelect: (String) -> Unit) {
    val chips = listOf(
        "" to R.string.category_all,
        "beginner" to R.string.level_beginner,
        "intermediate" to R.string.level_intermediate,
        "advanced" to R.string.level_advanced,
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
        items(chips) { (value, label) ->
            val image = levelImage(value)
            if (image == null) {
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(stringResource(label)) },
                )
            } else {
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(stringResource(label)) },
                    leadingIcon = { AssetImage(image, Modifier.size(18.dp)) },
                )
            }
        }
    }
}

@Composable
private fun CategoryChips(selected: String, onSelect: (String) -> Unit) {
    val chips = listOf(
        "" to R.string.category_all,
        "amigurumi" to R.string.category_amigurumi,
        "bags" to R.string.category_bags,
        "clothing" to R.string.category_clothing,
        "flowers" to R.string.category_flowers,
        "homeDecor" to R.string.category_home,
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
        items(chips) { (value, label) ->
            val image = categoryImage(value)
            if (image == null) {
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(stringResource(label)) },
                )
            } else {
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(stringResource(label)) },
                    leadingIcon = { AssetImage(image, Modifier.size(18.dp)) },
                )
            }
        }
    }
}

@Composable
private fun LibraryRow(
    item: LibraryItem,
    language: String,
    progress: Map<String, Set<Int>>,
    navigate: (String) -> Unit,
) {
    val steps = when (item) {
        is LibraryItem.LessonItem -> item.lesson.steps.size
        is LibraryItem.PatternItem -> item.pattern.steps.size
    }
    ContentCard(
        title = item.title.text(language),
        meta = lessonMeta(item.level, item.minutes),
        image = item.image,
        progress = ratio(progress, item.id, steps),
        onClick = {
            navigate(if (item is LibraryItem.LessonItem) "lesson/${item.id}" else "pattern/${item.id}")
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContentCard(
    title: String,
    meta: String,
    image: String?,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.width(200.dp),
) {
    StudioCard(onClick = onClick, modifier = modifier) {
        AssetImage(image, Modifier.fillMaxWidth().height(96.dp), contentDescription = title)
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(meta, style = MaterialTheme.typography.bodySmall)
            if (progress > 0f) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    color = StudioPrimary,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    if (onClick == null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = androidx.compose.ui.graphics.Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioLine),
            content = content,
        )
    } else {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioLine),
        ) {
            content()
        }
    }
}

@Composable
private fun levelImage(level: String): String? = when (level) {
    "beginner" -> ImageAssetPaths.category("beginner")
    "intermediate" -> ImageAssetPaths.category("intermediate")
    "advanced" -> ImageAssetPaths.category("advanced")
    else -> null
}

private fun categoryImage(category: String): String? = when (category) {
    "amigurumi" -> ImageAssetPaths.category("amigurumi")
    "bags" -> ImageAssetPaths.category("bags")
    "clothing" -> ImageAssetPaths.category("clothing")
    "flowers" -> ImageAssetPaths.category("flowers")
    "homeDecor" -> ImageAssetPaths.category("home")
    else -> null
}

@Composable
private fun AssetImage(
    path: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null,
) {
    val context = LocalContext.current
    val bitmap = remember(path) {
        val asset = catalogImageAsset(path)
        asset?.let {
            runCatching {
                context.assets.open(it).use { stream -> BitmapFactory.decodeStream(stream) }
            }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier.clip(RoundedCornerShape(0.dp)),
            contentScale = contentScale,
        )
    } else {
        Box(modifier.background(StudioPrimary.copy(alpha = 0.25f)))
    }
}

@Composable
private fun SectionLink(title: String, onSeeAll: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onSeeAll) { Text(stringResource(R.string.see_all)) }
    }
}

@Composable
private fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun lessonMeta(level: String, minutes: Int): String {
    val label = when (level) {
        "intermediate" -> stringResource(R.string.level_intermediate)
        "advanced" -> stringResource(R.string.level_advanced)
        else -> stringResource(R.string.level_beginner)
    }
    val duration = when {
        minutes < 60 -> stringResource(R.string.minutes_short, minutes)
        minutes % 60 == 0 -> stringResource(R.string.hours_short, minutes / 60)
        else -> stringResource(R.string.hours_minutes_short, minutes / 60, minutes % 60)
    }
    return "$label · $duration"
}

@Composable
private fun patternMeta(pattern: CrochetPattern): String {
    val category = when (pattern.category) {
        "amigurumi" -> stringResource(R.string.category_amigurumi)
        "bags" -> stringResource(R.string.category_bags)
        "clothing" -> stringResource(R.string.category_clothing)
        "flowers" -> stringResource(R.string.category_flowers)
        else -> stringResource(R.string.category_home)
    }
    return "$category · ${lessonMeta(pattern.level, pattern.minutes)}"
}

private fun ratio(progress: Map<String, Set<Int>>, id: String, total: Int): Float =
    ratioValue(progress[id].orEmpty().size, total)

private fun ratioValue(done: Int, total: Int): Float =
    if (total <= 0) 0f else done.coerceAtMost(total).toFloat() / total
