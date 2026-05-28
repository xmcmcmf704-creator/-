package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorrorViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    viewModel: HorrorViewModel,
    onBack: () -> Unit
) {
    val chatHistory by viewModel.chatHistory.collectAsState()
    val chatLoading by viewModel.chatLoading.collectAsState()

    var userMessageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Scroll to latest message on load or list updates
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Creepy Glowing skull oracle avatar
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.dp, CrimsonDread, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "💀", fontSize = 16.sp)
                        }

                        Column {
                            Text(
                                text = "حارس الروايات والأسرار",
                                color = CrimsonDread,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Serif
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color.Green, CircleShape)
                                )
                                Text(
                                    text = "مستيقظ في العتمة",
                                    color = GhastlyGray,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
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
                    // Purge Chat Logs Ghost Button (Simulates burning the scrolls!)
                    IconButton(
                        onClick = { viewModel.clearChatLogs() },
                        modifier = Modifier.testTag("clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حرق المحادثات",
                            tint = GhastlyGray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkAsylum)
            )
        },
        containerColor = DeepObsidian
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Chat Logs list
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (chatHistory.isEmpty()) {
                    // Empty state welcoming instructions
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🕯️ أهلاً بك في مجمع الأسرار",
                            color = PhantasmGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "أنا 'حارس الروايات'، حامي كتابات الكاتب علي شحاته. تحدّث معي هنا لتسألني عن أي حلقة، ومواعيد نزول الحلقات الجديدة، أو استفسر عن تفاصيل القصة الغامضة التي تحير عقلك وسأجيبك من جوف العتمة.",
                            color = GhastlyGray,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(chatHistory) { message ->
                            ChatBubble(message = message)
                        }

                        if (chatLoading) {
                            item {
                                KeeperTypingBubble()
                            }
                        }
                    }
                }
            }

            // Quick Query Helpers Scroll Row
            Text(
                text = "استفسارات سريعة لشعاع العتمة:",
                color = GhastlyGray,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val helpers = listOf(
                    "مين علي شحاته؟" to "من هو الكاتب المبدع علي شحاته وصاحب البوابة المظلمة؟",
                    "موعد الحلقة القادمة؟" to "متى مواعيد نزول الحلقة الخامسة القادمة بجدول رعب منتصف الليل؟",
                    "قصة مرعبة دقيقة" to "احكِ لي لغزاً قصيراً مرعباً ومسلياً من أساطير المقابر الفرعونية."
                )

                helpers.forEach { (label, fullQuery) ->
                    Box(
                        modifier = Modifier
                            .background(DarkAsylum, RoundedCornerShape(12.dp))
                            .border(1.dp, TerrorRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .clickable {
                                userMessageText = fullQuery
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            color = BoneWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // User Chat Input controller row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkAsylum)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Send Action Button
                IconButton(
                    onClick = {
                        if (userMessageText.trim().isNotEmpty() && !chatLoading) {
                            val txt = userMessageText
                            userMessageText = ""
                            viewModel.sendChatMessage(txt)
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .background(CrimsonDread, CircleShape)
                        .testTag("send_message_button"),
                    enabled = userMessageText.trim().isNotEmpty() && !chatLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "إرسال",
                        tint = BoneWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // TextInput Box
                OutlinedTextField(
                    value = userMessageText,
                    onValueChange = { userMessageText = it },
                    placeholder = {
                        Text(
                            text = "اهمس بأسرارك للحارس هنا...",
                            color = GhastlyGray,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonDread,
                        unfocusedBorderColor = TerrorRed.copy(0.4f),
                        focusedContainerColor = DeepObsidian,
                        unfocusedContainerColor = DeepObsidian
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.sender == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            // Keeper Avatar
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "💀", fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(
                    color = if (isUser) CrimsonDread else DarkAsylum,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 0.dp,
                        bottomEnd = if (isUser) 0.dp else 16.dp
                    )
                )
                .border(
                    width = 1.dp,
                    color = if (isUser) Color.Transparent else TerrorRed.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 0.dp,
                        bottomEnd = if (isUser) 0.dp else 16.dp
                    )
                )
                .padding(14.dp)
        ) {
            Text(
                text = message.message,
                color = BoneWhite,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Right
            )
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            // User avatar
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(TerrorRed)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "👤", fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun KeeperTypingBubble() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "💀", fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .background(DarkAsylum, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CircularProgressIndicator(
                    color = CrimsonDread,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "الحارس يستمع للأرواح...",
                    color = GhastlyGray,
                    fontSize = 12.sp
                )
            }
        }
    }
}
