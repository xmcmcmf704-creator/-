package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorrorViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    episodeId: Int,
    viewModel: HorrorViewModel,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allEpisodes by viewModel.allEpisodes.collectAsState()
    val episode = allEpisodes.find { it.id == episodeId }

    val scrollState = rememberScrollState()

    // Calculate reading progress fraction
    val progress = if (scrollState.maxValue > 0) {
        scrollState.value.toFloat() / scrollState.maxValue.toFloat()
    } else {
        0f
    }

    if (episode == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepObsidian),
            contentAlignment = Alignment.Center
        ) {
            Text("جاري استحضار الأسطر الملعونة...", color = BoneWhite)
        }
        return
    }

    var showConfigDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = episode.title.take(20) + "...",
                        color = CrimsonDread,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "العودة",
                            tint = BoneWhite
                        )
                    }
                },
                actions = {
                    // Immersive Reader styling dialog toggler
                    IconButton(onClick = { showConfigDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "تخصيص القراءة",
                            tint = PhantasmGold
                        )
                    }

                    // Toggle Favorite directly inside reading screen
                    IconButton(onClick = {
                        viewModel.toggleFavorite(episode.id, episode.isFavorite)
                        coroutineScope.launch {
                            val msg = if (!episode.isFavorite) "تمت الإضافة للمفضلة 🖤" else "تمت الإزالة من المفضلة 💀"
                            snackbarHostState.showSnackbar(msg)
                        }
                    }) {
                        Icon(
                            imageVector = if (episode.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "أضف للمفضلة",
                            tint = if (episode.isFavorite) CrimsonDread else BoneWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkAsylum)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = when (viewModel.readerThemeType) {
            "Crimson" -> DeepObsidian
            "DeepObsidian" -> Color.Black
            else -> Color(0xFF1E1414)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Immersive scroll progress bar (blood red style)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = CrimsonDread,
                trackColor = Color.Transparent,
            )

            // Content Body with customized scrolling and text styles
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Story Title & Author details Header in reader
                    Text(
                        text = episode.title,
                        color = CrimsonDread,
                        fontSize = (viewModel.readerFontSize + 4).sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "بقلم الكاتب: ${episode.author}",
                            color = PhantasmGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "⏱️ ${episode.duration}",
                            color = GhastlyGray,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                    ) {
                        drawLine(
                            color = TerrorRed.copy(alpha = 0.5f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 2f
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Main reading paragraphs
                    Text(
                        text = episode.content,
                        color = when (viewModel.readerThemeType) {
                            "Crimson" -> BoneWhite
                            "DeepObsidian" -> Color(0xFFD6CFCF)
                            else -> Color(0xFFF0E5E5)
                        },
                        fontSize = viewModel.readerFontSize.sp,
                        lineHeight = (viewModel.readerFontSize * 1.6f).sp,
                        textAlign = TextAlign.Right,
                        fontFamily = FontFamily.Default,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 30.dp)
                    )

                    // Atmospheric End Header
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Box(
                        modifier = Modifier
                            .background(TerrorRed.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "توقيع",
                                tint = CrimsonDread,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "مع تمنيات الكاتب علي شحاته بالسلامة والنجاة في عتمة الليل المظلم... 🕯️",
                                color = PhantasmGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // --- Comments System Section ---
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Text(
                        text = "آراء القراء والطقوس المصاحبة 💬",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Right
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Comment input block
                    var commentInput by remember { mutableStateOf("") }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (commentInput.isNotBlank()) {
                                    viewModel.postComment(
                                        episodeId = episode.id,
                                        content = commentInput,
                                        onModerated = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("⚠️ تم حظر هذا التعليق وحجبه تلقائياً بواسطة نظام الإشراف الإلكتروني لمخالفته الذوق العام!")
                                            }
                                        },
                                        onPosted = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("تم نشر تعليقك بنجاح في السرداب 🕯️")
                                            }
                                        }
                                    )
                                    commentInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonDread),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("علّق 🕯️", color = Color.White)
                        }
                        
                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            placeholder = { Text("اكتب تعليقك هنا وغذّي عتمة الليل...", color = GhastlyGray, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                                focusedBorderColor = CrimsonDread,
                                unfocusedBorderColor = GhastlyGray
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Fetch comments
                    val commentsStream by viewModel.getCommentsForEpisode(episode.id).collectAsState(initial = emptyList())
                    
                    if (commentsStream.isEmpty()) {
                        Text(
                            text = "لا توجد تعليقات بعد... كن أول من يترك أثراً في هذا المحراب الغامض!",
                            color = GhastlyGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            commentsStream.forEach { comment ->
                                if (comment.isApproved) {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Time
                                                Text(
                                                    text = "منذ قليل ⏱️",
                                                    color = GhastlyGray,
                                                    fontSize = 10.sp
                                                )
                                                // Username
                                                Text(
                                                    text = "@${comment.username}",
                                                    color = PhantasmGold,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            
                                            Spacer(modifier = Modifier.height(6.dp))
                                            
                                            Text(
                                                text = comment.content,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                                textAlign = TextAlign.Right,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            HorizontalDivider(color = TerrorRed.copy(alpha = 0.1f))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Unsafe/Report flag
                                                IconButton(
                                                    onClick = {
                                                        coroutineScope.launch {
                                                            viewModel.flagInappropriateComment(comment.id)
                                                            snackbarHostState.showSnackbar("⚠️ تم الإبلاغ عن التعليق بنجاح وإخفاؤه بانتظار مراجعته")
                                                        }
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Warning,
                                                        contentDescription = "إبلاغ عن محتوى غير لائق",
                                                        tint = GhastlyGray.copy(alpha = 0.5f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                
                                                // Like Button Group
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = comment.likesCount.toString(),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        fontSize = 12.sp
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            viewModel.toggleLikeComment(comment.id)
                                                        },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Favorite,
                                                            contentDescription = "إعجاب",
                                                            tint = if (comment.likedByUsers.contains(viewModel.userProfile.value?.username ?: "none")) CrimsonDread else GhastlyGray,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Soft hidden placeholder for moderated comments showing system transparency
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = TerrorRed.copy(alpha = 0.1f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "⛔ حُجب هذا التعليق تلقائياً بواسطة نظام الإشراف التلقائي لاحتوائه على كلمات غير لائقة.",
                                            color = GhastlyGray,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(64.dp))
                }
            }

            // Atmospheric control floating deck
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkAsylum),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "مؤثرات العتمة:", color = BoneWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                    // Atmospheric Effect 1: Spooky Wind
                    AtmosphericSoundToggle(
                        iconValue = "🌪️",
                        label = "رياح",
                        isActive = viewModel.readerTypewriterSoundEnabled,
                        onClick = {
                            viewModel.readerTypewriterSoundEnabled = !viewModel.readerTypewriterSoundEnabled
                            coroutineScope.launch {
                                val sMsg = if (viewModel.readerTypewriterSoundEnabled) "تم تشغيل صدى الرياح الملعونة 🌪️" else "تم كتم الرياح"
                                snackbarHostState.showSnackbar(sMsg)
                            }
                        }
                    )

                    // Atmospheric Effect 2: Typewriter clicks
                    var typeSoundActive by remember { mutableStateOf(false) }
                    AtmosphericSoundToggle(
                        iconValue = "✍️",
                        label = "الكتابة",
                        isActive = typeSoundActive,
                        onClick = {
                            typeSoundActive = !typeSoundActive
                            coroutineScope.launch {
                                val sMsg = if (typeSoundActive) "تم استحضار صوت قلم علي شحاته ✍️" else "تم إيقاف صوت القلم"
                                snackbarHostState.showSnackbar(sMsg)
                            }
                        }
                    )

                    // Atmospheric Effect 3: Clock Tick-Tock
                    var clockActive by remember { mutableStateOf(true) }
                    AtmosphericSoundToggle(
                        iconValue = "⏰",
                        label = "ساعة",
                        isActive = clockActive,
                        onClick = {
                            clockActive = !clockActive
                            coroutineScope.launch {
                                val sMsg = if (clockActive) "دقات ساعة منتصف الليل بدأت تنبض ⏰" else "كتم صوت الزمن"
                                snackbarHostState.showSnackbar(sMsg)
                            }
                        }
                    )
                }
            }
        }

        // Customization Modal Sheet Dialog
        if (showConfigDialog) {
            AlertDialog(
                onDismissRequest = { showConfigDialog = false },
                title = {
                    Text(
                        text = "طقوس قراءة الرواية",
                        color = CrimsonDread,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        // Slider for custom fonts
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "حجم الخط المكتوب:", color = BoneWhite, fontSize = 14.sp)
                                Text(
                                    text = "${viewModel.readerFontSize.toInt()}sp",
                                    color = PhantasmGold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = viewModel.readerFontSize,
                                onValueChange = { viewModel.readerFontSize = it },
                                valueRange = 14f..30f,
                                colors = SliderDefaults.colors(
                                    thumbColor = CrimsonDread,
                                    activeTrackColor = CrimsonDread
                                )
                            )
                        }

                        // Theme switchers
                        Column {
                            Text(
                                text = "لون الخلفية والورق:",
                                color = BoneWhite,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ReaderThemeOptionButton(
                                    text = "قرمزي",
                                    isSelected = viewModel.readerThemeType == "Crimson",
                                    bgColor = DeepObsidian,
                                    textColor = BoneWhite,
                                    onClick = { viewModel.readerThemeType = "Crimson" }
                                )
                                ReaderThemeOptionButton(
                                    text = "بئر العتمة",
                                    isSelected = viewModel.readerThemeType == "DeepObsidian",
                                    bgColor = Color.Black,
                                    textColor = Color(0xFFD3CFCF),
                                    onClick = { viewModel.readerThemeType = "DeepObsidian" }
                                )
                                ReaderThemeOptionButton(
                                    text = "البيت القديم",
                                    isSelected = viewModel.readerThemeType == "Parchment",
                                    bgColor = Color(0xFF1E1414),
                                    textColor = Color(0xFFEDE0D4),
                                    onClick = { viewModel.readerThemeType = "Parchment" }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showConfigDialog = false }) {
                        Text(text = "إغلاق الطقوس", color = CrimsonDread, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = DarkAsylum
            )
        }
    }
}

@Composable
fun AtmosphericSoundToggle(
    iconValue: String,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) TerrorRed.copy(alpha = 0.4f) else Color.Transparent
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = iconValue, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, color = if (isActive) PhantasmGold else GhastlyGray, fontSize = 10.sp)
        }
    }
}

@Composable
fun ReaderThemeOptionButton(
    text: String,
    isSelected: Boolean,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) CrimsonDread else DarkAsylum
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(
                if (isSelected) listOf(CrimsonDread, Color.Transparent) else listOf(TerrorRed.copy(0.3f), Color.Transparent)
            )
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(bgColor, CircleShape)
            )
            Text(text = text, color = if (isSelected) BoneWhite else GhastlyGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
