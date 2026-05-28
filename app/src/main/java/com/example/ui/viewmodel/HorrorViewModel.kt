package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.HorrorDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.Episode
import com.example.data.model.UserProfile
import com.example.data.model.Comment
import com.example.data.repository.HorrorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HorrorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HorrorRepository
    
    val allEpisodes: StateFlow<List<Episode>>
    val favoriteEpisodes: StateFlow<List<Episode>>
    val chatHistory: StateFlow<List<ChatMessage>>
    val userProfile: StateFlow<UserProfile?>

    // Dynamic Night Mode State - Defaults to true for dark horror mood!
    private val _isNightMode = MutableStateFlow(true)
    val isNightMode: StateFlow<Boolean> = _isNightMode.asStateFlow()

    fun toggleNightMode() {
        _isNightMode.value = !_isNightMode.value
    }

    // Readable dynamic config for the immersive reader
    var readerFontSize by mutableStateOf(18f)
    var readerTypewriterSoundEnabled by mutableStateOf(true)
    var readerThemeType by mutableStateOf("Crimson") // "Crimson", "DeepObsidian", "Parchment"

    // Authentication States
    private val _authLoading = MutableStateFlow(false)
    val authLoading = _authLoading.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading = _chatLoading.asStateFlow()

    init {
        val database = HorrorDatabase.getDatabase(application)
        repository = HorrorRepository(database.horrorDao())

        // Collect db state
        allEpisodes = repository.allEpisodes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        favoriteEpisodes = repository.favoriteEpisodes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        chatHistory = repository.chatHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        userProfile = repository.userProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        // Prepopulate on launch
        viewModelScope.launch {
            repository.initializeDatabase()
            // Make sure profile room exists, if not, save guest
            val currentProfile = database.horrorDao().getUserProfileOnce()
            if (currentProfile == null) {
                repository.saveUserProfile(UserProfile())
            }
        }
    }

    // Toggle Favorite
    fun toggleFavorite(episodeId: Int, currentFavorite: Boolean) {
        viewModelScope.launch {
            repository.updateFavorite(episodeId, !currentFavorite)
        }
    }

    // Increment View Count when read
    fun markEpisodeRead(episodeId: Int) {
        viewModelScope.launch {
            repository.incrementViews(episodeId)
        }
    }

    // Send Message to Story Keeper Chatbot
    fun sendChatMessage(messageText: String) {
        if (messageText.trim().isEmpty()) return

        viewModelScope.launch {
            _chatLoading.value = true
            
            // Insert User Message
            val userMsg = ChatMessage(sender = "user", message = messageText)
            repository.insertChatMessage(userMsg)

            // Generate Keeper Reply
            val botReplyText = repository.generateBotResponse(messageText)
            
            // Insert Keeper Message
            val keeperMsg = ChatMessage(sender = "keeper", message = botReplyText)
            repository.insertChatMessage(keeperMsg)

            _chatLoading.value = false
        }
    }

    // Clear Chat logs
    fun clearChatLogs() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    // Simulated Social Login (Google / Facebook)
    fun simulateSocialLogin(method: String, username: String, email: String, profilePic: String) {
        viewModelScope.launch {
            _authLoading.value = true
            // Artificial delay to simulate genuine OAuth API responses
            kotlinx.coroutines.delay(1000)

            // Persist the verified account in user_accounts to make Google/FB login fully real and registered, too!
            val userAccount = com.example.data.model.UserAccount(
                username = username,
                email = email,
                passwordHash = "social_oauth_token"
            )
            repository.registerUser(username, email, "social_oauth_token")

            val profile = UserProfile(
                username = username,
                email = email,
                loginMethod = method,
                profilePic = profilePic,
                isLoggedIn = true
            )
            repository.saveUserProfile(profile)
            _authLoading.value = false
        }
    }

    // Real Database Registration
    fun registerWithDatabase(username: String, email: String, secret: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _authLoading.value = true
            val result = repository.registerUser(username, email, secret)
            _authLoading.value = false
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { err -> onError(err.message ?: "حدث خطأ غير متوقع") }
            )
        }
    }

    // Real Database Login
    fun loginWithDatabase(email: String, secret: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _authLoading.value = true
            val result = repository.loginUser(email, secret)
            _authLoading.value = false
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { err -> onError(err.message ?: "بيانات الدخول غير صحيحة") }
            )
        }
    }

    // Sign out User
    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
        }
    }

    // --- Dynamic Comments Engine ---
    fun getCommentsForEpisode(episodeId: Int): kotlinx.coroutines.flow.Flow<List<Comment>> {
        return repository.getCommentsForEpisode(episodeId)
    }

    fun postComment(
        episodeId: Int,
        content: String,
        onModerated: () -> Unit,
        onPosted: () -> Unit
    ) {
        val message = content.trim()
        if (message.isEmpty()) return
        
        val who = userProfile.value?.username ?: "قارئ مجهول"
        viewModelScope.launch {
            val freshComment = Comment(
                episodeId = episodeId,
                username = who,
                content = message
            )
            val isClean = repository.insertComment(freshComment)
            if (!isClean) {
                onModerated()
            } else {
                onPosted()
            }
        }
    }

    fun toggleLikeComment(commentId: Int) {
        val who = userProfile.value?.username ?: "قارئ مجهول"
        viewModelScope.launch {
            repository.likeComment(commentId, who)
        }
    }

    fun flagInappropriateComment(commentId: Int) {
        viewModelScope.launch {
            repository.reportComment(commentId)
        }
    }

    // --- Write Custom Stories ---
    fun createCustomStory(
        title: String,
        content: String,
        themeTag: String = "عام",
        duration: String = "10 دقائق",
        isReleased: Boolean = true,
        releaseDate: String = "تم النشر حديثاً"
    ) {
        viewModelScope.launch {
            val newEp = Episode(
                title = title,
                content = content,
                author = "علي شحاته",
                duration = duration,
                isReleased = isReleased,
                releaseDate = releaseDate,
                themeTag = themeTag
            )
            repository.insertEpisode(newEp)
            
            // Pop a real system notifications about the scary new entry!
            com.example.util.NotificationHelper.showNewStoryNotification(
                getApplication(),
                title,
                "علي شحاتة"
            )
        }
    }
}
