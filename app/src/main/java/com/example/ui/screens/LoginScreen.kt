package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HorrorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: HorrorViewModel,
    onLoginSuccess: () -> Unit
) {
    val authLoading by viewModel.authLoading.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var isMusicMuted by remember { mutableStateOf(false) }

    // Start spooky ambient drone music in the background instantly
    DisposableEffect(isMusicMuted) {
        if (!isMusicMuted) {
            com.example.util.SpookyAudioEngine.startSpookyAmbientMusic()
        } else {
            com.example.util.SpookyAudioEngine.stopSpookyAmbientMusic()
        }
        onDispose {
            com.example.util.SpookyAudioEngine.stopSpookyAmbientMusic()
        }
    }

    // Redirect if already logged in (isLoggedIn == true)
    LaunchedEffect(userProfile) {
        if (userProfile?.isLoggedIn == true) {
            onLoginSuccess()
        }
    }

    // Form inputs and toggles
    var isSignUpMode by remember { mutableStateOf(false) }
    var usernameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localErrorMessage by remember { mutableStateOf<String?>(null) }
    
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidian)
    ) {
        // Spooky background fog gradient in Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gradient = Brush.radialGradient(
                colors = listOf(TerrorRed.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(size.width / 2f, size.height / 3f),
                radius = size.width * 0.9f
            )
            drawRect(brush = gradient)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Title and Creator Metadata
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "قفل العتمة",
                    tint = CrimsonDread,
                    modifier = Modifier
                        .size(54.dp)
                        .padding(bottom = 6.dp)
                        .clickable {
                            com.example.util.SpookyAudioEngine.playHeartbeat(1)
                        }
                )

                Text(
                    text = "رعب منتصف الليل",
                    color = CrimsonDread,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "بوابة الكاتب والمؤلف علي شحاته",
                    color = BoneWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Spooky Subtitle tag
                Box(
                    modifier = Modifier
                        .background(TerrorRed.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🕯️ لا تفتح أبواب منتصف الليل إلا بمفردك",
                        color = PhantasmGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive ambient horror music toggle pill
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isMusicMuted) DarkAsylum.copy(alpha = 0.4f) else TerrorRed.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .clickable { isMusicMuted = !isMusicMuted }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isMusicMuted) "🔇 تشغيل الموسيقى المرعبة" else "🔊 اللحن الملعون يعزف في الخلفية 💀",
                            color = if (isMusicMuted) GhastlyGray else PhantasmGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Real DB Login & Sign Up Form Box
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkAsylum.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.verticalGradient(
                        listOf(TerrorRed, Color.Transparent)
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Form Header Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepObsidian, RoundedCornerShape(10.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Sign In Tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (!isSignUpMode) TerrorRed.copy(alpha = 0.25f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    isSignUpMode = false
                                    localErrorMessage = null
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "تسجيل الدخول",
                                color = if (!isSignUpMode) PhantasmGold else GhastlyGray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Register Tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSignUpMode) TerrorRed.copy(alpha = 0.25f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    isSignUpMode = true
                                    localErrorMessage = null
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "إنشاء حساب",
                                color = if (isSignUpMode) PhantasmGold else GhastlyGray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Display validation message if any
                    localErrorMessage?.let { errMsg ->
                        Text(
                            text = "❌ $errMsg",
                            color = TerrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    // Form Fields
                    if (isSignUpMode) {
                        // Username Field
                        OutlinedTextField(
                            value = usernameInput,
                            onValueChange = { 
                                usernameInput = it
                                localErrorMessage = null
                            },
                            label = { Text("اسم القارئ المستعار", color = GhastlyGray) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TerrorRed) },
                            modifier = Modifier.fillMaxWidth().testTag("username_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BoneWhite,
                                unfocusedTextColor = BoneWhite,
                                focusedBorderColor = CrimsonDread,
                                unfocusedBorderColor = TerrorRed.copy(0.4f),
                                focusedContainerColor = DeepObsidian,
                                unfocusedContainerColor = DeepObsidian
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Email Field
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { 
                            emailInput = it
                            localErrorMessage = null
                        },
                        label = { Text("البريد الإلكتروني", color = GhastlyGray) },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TerrorRed) },
                        modifier = Modifier.fillMaxWidth().testTag("email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = BoneWhite,
                            unfocusedTextColor = BoneWhite,
                            focusedBorderColor = CrimsonDread,
                            unfocusedBorderColor = TerrorRed.copy(0.4f),
                            focusedContainerColor = DeepObsidian,
                            unfocusedContainerColor = DeepObsidian
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Password Field
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { 
                            passwordInput = it
                            localErrorMessage = null
                        },
                        label = { Text("تعويذة السر (كلمة المرور)", color = GhastlyGray) },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TerrorRed) },
                        trailingIcon = {
                            Text(
                                text = if (passwordVisible) "حجب 👁️" else "كشف 👁️",
                                color = if (passwordVisible) PhantasmGold else GhastlyGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clickable { passwordVisible = !passwordVisible }
                                    .padding(8.dp) // Generous touch padding target >= 48.dp
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = BoneWhite,
                            unfocusedTextColor = BoneWhite,
                            focusedBorderColor = CrimsonDread,
                            unfocusedBorderColor = TerrorRed.copy(0.4f),
                            focusedContainerColor = DeepObsidian,
                            unfocusedContainerColor = DeepObsidian
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Dynamic Main Action Button
                    Button(
                        onClick = {
                            com.example.util.SpookyAudioEngine.playScarySweep()
                            com.example.util.SpookyAudioEngine.playHeartbeat(2)
                            
                            if (isSignUpMode) {
                                viewModel.registerWithDatabase(
                                    username = usernameInput,
                                    email = emailInput,
                                    secret = passwordInput,
                                    onSuccess = {
                                        // Auto-redirection is handled via LaunchedEffect on userProfile
                                    },
                                    onError = { errMsg ->
                                        localErrorMessage = errMsg
                                    }
                                )
                            } else {
                                viewModel.loginWithDatabase(
                                    email = emailInput,
                                    secret = passwordInput,
                                    onSuccess = {
                                        // Handled
                                    },
                                    onError = { errMsg ->
                                        localErrorMessage = errMsg
                                    }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TerrorRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_auth_button")
                    ) {
                        Text(
                            text = if (isSignUpMode) "تحرير أختام التسجيل 🕯️" else "فك الرموز والدخول البابوي 💀",
                            color = BoneWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Quick Social Authentication Options
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "أو اختر طريقًا سريعًا وموثقًا للولوج:",
                    color = GhastlyGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Google Fast Entry
                    Button(
                        onClick = {
                            com.example.util.SpookyAudioEngine.playScarySweep()
                            com.example.util.SpookyAudioEngine.playHeartbeat(2)
                            viewModel.simulateSocialLogin(
                                method = "Google",
                                username = "القارئ المغرم بالقمر",
                                email = "reader.google@gmail.com",
                                profilePic = "google_user"
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("google_login_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("جوجل", color = Color(0xFF1E1E1E), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Facebook Fast Entry
                    Button(
                        onClick = {
                            com.example.util.SpookyAudioEngine.playScarySweep()
                            com.example.util.SpookyAudioEngine.playHeartbeat(2)
                            viewModel.simulateSocialLogin(
                                method = "Facebook",
                                username = "عاشق الرعب والغموض",
                                email = "seeker.facebook@gmail.com",
                                profilePic = "facebook_user"
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("facebook_login_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("f", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فيسبوك", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Guest fast entrance
                TextButton(
                    onClick = {
                        com.example.util.SpookyAudioEngine.playScarySweep()
                        com.example.util.SpookyAudioEngine.playHeartbeat(1)
                        viewModel.simulateSocialLogin(
                            method = "Guest",
                            username = "الزائر الصامت والمقنع",
                            email = "guest@midnighthorror.com",
                            profilePic = "guest_user"
                        )
                    },
                    modifier = Modifier.testTag("guest_login_link")
                ) {
                    Text(
                        text = "دخول سريع كزائر صامت",
                        color = GhastlyGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Animated full overlay loader
        AnimatedVisibility(
            visible = authLoading,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = CrimsonDread,
                        strokeWidth = 4.dp,
                        modifier = Modifier.size(54.dp)
                    )
                    Text(
                        text = "جاري التحقق من مسارات الكيان...",
                        color = BoneWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "تنفتح أقفال بوابة الرعب لمنتصف الليل الآن...",
                        color = GhastlyGray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
