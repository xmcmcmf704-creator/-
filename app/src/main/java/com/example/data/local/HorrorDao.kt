package com.example.data.local

import androidx.room.*
import com.example.data.model.ChatMessage
import com.example.data.model.Episode
import com.example.data.model.UserProfile
import com.example.data.model.UserAccount
import com.example.data.model.Comment
import kotlinx.coroutines.flow.Flow

@Dao
interface HorrorDao {

    // --- Episodes ---
    @Query("SELECT * FROM episodes ORDER BY timestamp DESC")
    fun getAllEpisodes(): Flow<List<Episode>>

    @Query("SELECT * FROM episodes WHERE id = :id")
    fun getEpisodeById(id: Int): Flow<Episode?>

    @Query("SELECT * FROM episodes WHERE id = :id LIMIT 1")
    suspend fun getEpisodeByIdOnce(id: Int): Episode?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: Episode)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<Episode>)

    @Update
    suspend fun updateEpisode(episode: Episode)

    @Query("UPDATE episodes SET isFavorite = :isFave WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFave: Boolean)

    @Query("UPDATE episodes SET viewsCount = viewsCount + 1 WHERE id = :id")
    suspend fun incrementViews(id: Int)

    @Query("SELECT * FROM episodes WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteEpisodes(): Flow<List<Episode>>

    @Query("SELECT COUNT(*) FROM episodes")
    suspend fun getEpisodesCount(): Int

    @Query("DELETE FROM episodes")
    suspend fun deleteAllEpisodes()


    // --- Comments System ---
    @Query("SELECT * FROM comments WHERE id = :id LIMIT 1")
    suspend fun getCommentById(id: Int): Comment?

    @Query("SELECT * FROM comments WHERE episodeId = :episodeId ORDER BY timestamp DESC")
    fun getCommentsForEpisode(episodeId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Update
    suspend fun updateComment(comment: Comment)

    @Query("DELETE FROM comments WHERE id = :commentId")
    suspend fun deleteCommentById(commentId: Int)

    @Query("UPDATE episodes SET commentCount = (SELECT COUNT(*) FROM comments WHERE episodeId = :episodeId AND isApproved = 1) WHERE id = :episodeId")
    suspend fun syncCommentCountForEpisode(episodeId: Int)



    // --- Chat Messages ---
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatHistory(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()


    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    // --- User Accounts ---
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getUserAccountByEmail(email: String): UserAccount?

    @Query("SELECT EXISTS(SELECT * FROM user_accounts WHERE email = :email)")
    suspend fun isEmailRegistered(email: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserAccount(account: UserAccount): Long
}
