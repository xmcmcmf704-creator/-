package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Episode
import com.example.data.model.UserProfile
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorrorViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HorrorViewModel,
    onNavigateToReader: (Int) -> Unit,
    onNavigateToChat: () -> Unit,
    onLogout: () -> Unit
) {
    val allEpisodes by viewModel.allEpisodes.collectAsState()
    val favoriteEpisodes by viewModel.favoriteEpisodes.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isNight by viewModel.isNightMode.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = الحلقات المنشورة, 1 = المفضلة, 2 = جدول المواعيد, 3 = الكاتب والناشر
    var showAddStoryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Welcome thud inside the horror story lounge
        com.example.util.SpookyAudioEngine.playHeartbeat(1)
    }

    if (showAddStoryDialog) {
        AddStoryDialog(
            onDismiss = { showAddStoryDialog = false },
            onConfirm = { title, content, themeTag, duration ->
                viewModel.createCustomStory(title, content, themeTag, duration)
                showAddStoryDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "رعب منتصف الليل 🕯️",
                        color = CrimsonDread,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "تسجيل الخروج",
                            tint = GhastlyGray
                        )
                    }
                },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showAddStoryDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "أضف قصة جديدة",
                                tint = CrimsonDread
                            )
                        }
                        IconButton(onClick = { viewModel.toggleNightMode() }) {
                            Text(
                                text = if (isNight) "☀️" else "🌙",
                                fontSize = 18.sp
                            )
                        }
                        IconButton(onClick = onNavigateToChat) {
                            BadgedBox(badge = { Badge { Text("AI") } }) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = "تحدث مع حارس الروايات",
                                    tint = CrimsonDread
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = CrimsonDread
                )
            )
        },
        floatingActionButton = {
            // Horror Bot Quick Action FAB
            FloatingActionButton(
                onClick = onNavigateToChat,
                containerColor = CrimsonDread,
                contentColor = BoneWhite,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .testTag("chat_faq_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "اسأل الحارس"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "اسأل الحارس",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        bottomBar = {
            // Elegant M3 Bottom Navigation
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val tabs = listOf(
                    Triple("الحلقات", Icons.Default.Home, 0),
                    Triple("المفضلة", Icons.Default.Favorite, 1),
                    Triple("المواعيد", Icons.Default.DateRange, 2),
                    Triple("الكاتب", Icons.Default.Person, 3)
                )

                tabs.forEach { (title, icon, index) ->
                    NavigationBarItem(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        icon = { Icon(imageVector = icon, contentDescription = title) },
                        label = { Text(text = title, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CrimsonDread,
                            selectedTextColor = CrimsonDread,
                            indicatorColor = CrimsonDread.copy(alpha = 0.15f),
                            unselectedIconColor = GhastlyGray,
                            unselectedTextColor = GhastlyGray
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Content according to active tab
            when (activeTab) {
                0 -> PublishedEpisodesTab(
                    episodes = allEpisodes.filter { it.isReleased },
                    onEpisodeClick = { id ->
                        viewModel.markEpisodeRead(id)
                        onNavigateToReader(id)
                    },
                    userProfile = userProfile,
                    onToggleFavorite = { ep -> viewModel.toggleFavorite(ep.id, ep.isFavorite) }
                )
                1 -> FavoritesTab(
                    favorites = favoriteEpisodes,
                    onEpisodeClick = { id -> onNavigateToReader(id) },
                    onToggleFavorite = { ep -> viewModel.toggleFavorite(ep.id, ep.isFavorite) }
                )
                2 -> ScheduleTab(
                    upcomingEpisodes = allEpisodes.filter { !it.isReleased },
                    onInquireBot = onNavigateToChat
                )
                3 -> AuthorTab(userProfile = userProfile, onLogout = onLogout)
            }
        }
    }
}

@Composable
fun PublishedEpisodesTab(
    episodes: List<Episode>,
    onEpisodeClick: (Int) -> Unit,
    userProfile: UserProfile?,
    onToggleFavorite: (Episode) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // Welcoming Card with rich descriptive text as requested
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile Image placeholder based on login style
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    when (userProfile?.loginMethod) {
                                        "Google" -> Color(0xFF4285F4)
                                        "Facebook" -> Color(0xFF1877F2)
                                        else -> TerrorRed
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (userProfile?.username?.take(1) ?: "G").uppercase(),
                                color = BoneWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "أهلاً بك، ${userProfile?.username ?: "عشاق الروايات الغامضة"}",
                                color = PhantasmGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (userProfile?.isLoggedIn == true) "مستوى القراءة: مرابط في السرداب 💀" else "أنت من زوار منتصف الليل الصامتين",
                                color = GhastlyGray,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Divider(color = TerrorRed.copy(alpha = 0.2f), thickness = 1.dp)

                    // Cozy Spooky Welcome Message
                    Text(
                        text = "🌑 رعب منتصف الليل 🌑\n\n“مش كل الحكايات خيال… ومش كل اللي هنحكيه تقدر تنساه.”\n\nأول قصص رعب تعرض على هيئة حلقات داخل الجروب،\nأحداث مترابطة،\nغموض،\nرعب نفسي،\nوأسرار هتتكشف بالتدريج.\n\n🎬 مواعيد عرض الحلقات:\nالسبت — الاثنين — الأربعاء\n⏰ الساعة 12:00 بعد منتصف الليل\n\nيُفضل القراءة ليلًا…\nفي هدوء تام\n\n✍️ تأليف: علي شحاتة",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Beautiful Interactive Notification Settings Banner & Test Trigger
        item {
            val context = androidx.compose.ui.platform.LocalContext.current
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonDread.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "الإشعارات مفعّلة",
                        tint = CrimsonDread,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "جرس منتصف الليل نشط 🔔",
                            color = PhantasmGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ستتلقى تنبيهًا فور صدور أي قصة مرعبة أو حلقة جديدة للكاتب علي شحاتة.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            com.example.util.NotificationHelper.showNewStoryNotification(
                                context = context,
                                storyTitle = "تجربة طقوس منتصف الليل",
                                author = "علي شحاتة"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonDread),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp)
                    ) {
                        Text(
                            text = "اختبر الآن",
                            color = BoneWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Section Title
        item {
            Text(
                text = "أقوى حلقات الرعب المكتوبة 🕯️",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (episodes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد حلقات منشورة حالياً... ترقب الإصدار!",
                        color = GhastlyGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(episodes) { episode ->
                EpisodeItemCard(
                    episode = episode,
                    onClick = { onEpisodeClick(episode.id) },
                    onToggleFavorite = { onToggleFavorite(episode) }
                )
            }
        }
    }
}

@Composable
fun FavoritesTab(
    favorites: List<Episode>,
    onEpisodeClick: (Int) -> Unit,
    onToggleFavorite: (Episode) -> Unit
) {
    if (favorites.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "مفضلة خالية",
                    tint = GhastlyGray,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "مكتبتك المفضلة خالية تماماً",
                    color = BoneWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "أضف بضع حلقات مشوقة بالضغط على علامة القلب داخل بطاقة الحلقة لتظهر أسرارها هنا دائماً.",
                    color = GhastlyGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
        ) {
            item {
                Text(
                    text = "الحلقات المفضلة المحفوظة 🖤",
                    color = PhantasmGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            items(favorites) { episode ->
                EpisodeItemCard(
                    episode = episode,
                    onClick = { onEpisodeClick(episode.id) },
                    onToggleFavorite = { onToggleFavorite(episode) }
                )
            }
        }
    }
}

@Composable
fun ScheduleTab(
    upcomingEpisodes: List<Episode>,
    onInquireBot: () -> Unit
) {
    // Interactive countdown timer to simulate release date excitement!
    var timeLeftSeconds by remember { mutableStateOf(154200L) } // ~42 hours to represent standard wait
    LaunchedEffect(Unit) {
        while (timeLeftSeconds > 0) {
            delay(1000)
            timeLeftSeconds--
        }
    }

    val hours = (timeLeftSeconds / 3600)
    val minutes = (timeLeftSeconds % 3600) / 60
    val seconds = (timeLeftSeconds % 60)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        item {
            // Live Countdown Tracker card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkAsylum),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "العد التنازلي للحلقة القادمة ⏳",
                        color = PhantasmGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CountdownUnit(value = hours.toString().padStart(2, '0'), label = "ساعة")
                        Text(text = ":", color = CrimsonDread, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        CountdownUnit(value = minutes.toString().padStart(2, '0'), label = "دقيقة")
                        Text(text = ":", color = CrimsonDread, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        CountdownUnit(value = seconds.toString().padStart(2, '0'), label = "ثانية")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "الحلقة الخامسة: طلاسم الغرفة المظلمة",
                        color = BoneWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TerrorRed.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "📢",
                        fontSize = 22.sp
                    )
                    Column {
                        Text(
                            text = "مواعيد النشر للكاتب علي شحاته 🕯️",
                            color = PhantasmGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "تُنشر الحلقات الجديدة والمشيرة للرعب والغموض كل:\nالسبت — الاثنين — الأربعاء\nبتمام الساعة 12:00 بعد منتصف الليل!",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "جدول مواعيد الحلقات القادمة 🔔",
                color = BoneWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (upcomingEpisodes.isEmpty()) {
            item {
                Text(
                    text = "لا توجد حلقات قادمة في الجدول حالياً.",
                    color = GhastlyGray,
                    modifier = Modifier.padding(8.dp)
                )
            }
        } else {
            items(upcomingEpisodes) { episode ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkAsylum),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TerrorRed.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "قفل زمني",
                                tint = CrimsonDread
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = episode.title,
                                color = BoneWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "الموعد: " + episode.releaseDate,
                                color = PhantasmGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Action prompt card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TerrorRed.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.verticalGradient(listOf(TerrorRed, Color.Transparent))),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onInquireBot() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "استفسار",
                        tint = CrimsonDread,
                        modifier = Modifier.size(36.dp)
                    )
                    Column {
                        Text(
                            text = "هل تشعر بالفضول حامي الأسرار؟ 🤔",
                            color = BoneWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "انقر هنا لتسأل البوت الذكي حارس الروايات مباشرة عن مواعيد الحلقات الجديدة القادمة وسيخبرك بكل شيء بشوق ورعب!",
                            color = GhastlyGray,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CountdownUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .background(TerrorRed.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = value,
                color = BoneWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = GhastlyGray,
            fontSize = 10.sp
        )
    }
}

@Composable
fun AuthorTab(
    userProfile: UserProfile?,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Author Bio Card
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkAsylum),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(TerrorRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Create,
                        contentDescription = "قلم كاتب",
                        tint = BoneWhite,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "الكاتب علي شحاته",
                    color = CrimsonDread,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
                Text(
                    text = "سيد رواد قصص الرعب ومنتصف الليل الكلاسيكي",
                    color = PhantasmGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "مؤلف وروائي مصري متخصص في أدب التشويق والرعب النفسي والأساطير الريفية المصرية القديمة. تتميز كتاباته بحبكة غامضة تنبض بأسرار المقابر وعوالم الجن الخفية وصراعات الإنس في حكايات تدور بوسط قرى النيل وممرات المشرحة القديمة بتمثيلات مشوقة تخلب ألباب القراء في مصر والوطن العربي.",
                    color = BoneWhite,
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Account / Session Status
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkAsylum),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "تفاصيل الجلسة الحالية",
                    color = BoneWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "اسم المستخدم:", color = GhastlyGray, fontSize = 13.sp)
                    Text(text = userProfile?.username ?: "زائر", color = BoneWhite, fontSize = 13.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "طريقة التسجيل:", color = GhastlyGray, fontSize = 13.sp)
                    Text(
                        text = when(userProfile?.loginMethod) {
                            "Google" -> "جوجل 🌐"
                            "Facebook" -> "فيسبوك 👥"
                            else -> "تصفح مجهول 🔒"
                        }, 
                        color = PhantasmGold, 
                        fontSize = 13.sp
                    )
                }

                Divider(color = TerrorRed.copy(alpha = 0.25f))

                // Sign Out Action Button
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = TerrorRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("logout_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "تسجيل الخروج")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "تسجيل خروج من البوابة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EpisodeItemCard(
    episode: Episode,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row: Theme tag & duration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(TerrorRed.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = episode.themeTag,
                        color = CrimsonDread,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "زمن القراءة",
                        tint = GhastlyGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = episode.duration,
                        color = GhastlyGray,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Episode Title
            Text(
                text = episode.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Sub-teaser excerpt text
            Text(
                text = episode.content.take(120) + "...",
                color = GhastlyGray,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Footer statistics & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Read count indication
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "مشاهدات",
                        tint = PhantasmGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${episode.viewsCount} تالٍ",
                        color = BoneWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Interactive Heart Button for favorites
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (episode.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "تفضيل",
                        tint = if (episode.isFavorite) CrimsonDread else GhastlyGray,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddStoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, content: String, themeTag: String, duration: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var themeTag by remember { mutableStateOf("جن وعوالم أخرى") }
    var duration by remember { mutableStateOf("١٥ دقيقة") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onConfirm(title, content, themeTag, duration)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonDread)
            ) {
                Text("نشر الآن 🕯️", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("تراجع", color = GhastlyGray)
            }
        },
        title = {
            Text(
                "اكتب قصة رعب جديدة ✍️",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = CrimsonDread
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان القصة") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = CrimsonDread,
                        unfocusedBorderColor = GhastlyGray
                    )
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("أحداث القصة المرعبة") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    maxLines = 10,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = CrimsonDread,
                        unfocusedBorderColor = GhastlyGray
                    )
                )

                OutlinedTextField(
                    value = themeTag,
                    onValueChange = { themeTag = it },
                    label = { Text("نوع الرعب (علامة التصنيف)") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("مثل: جن، بيوت مسكونة، مقابر") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = CrimsonDread,
                        unfocusedBorderColor = GhastlyGray
                    )
                )

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("زمن القراءة المقدر") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("مثال: ١٠ دقائق") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = CrimsonDread,
                        unfocusedBorderColor = GhastlyGray
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp)
    )
}

