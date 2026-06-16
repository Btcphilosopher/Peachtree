package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PeachtreeDao {
    // --- Posts ---
    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE neighborhood = :neighborhood ORDER BY timestamp DESC")
    fun getPostsByNeighborhood(neighborhood: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE channel = :channel ORDER BY timestamp DESC")
    fun getPostsByChannel(channel: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE groupName = :groupName ORDER BY timestamp DESC")
    fun getPostsByGroup(groupName: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isNews = 1 ORDER BY timestamp DESC")
    fun getNewsFeed(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity): Long

    @Update
    suspend fun updatePost(post: PostEntity)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePost(postId: Int)

    // --- User Profiles ---
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // --- Groups ---
    @Query("SELECT * FROM groups ORDER BY name ASC")
    fun getAllGroups(): Flow<List<GroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity)

    @Query("UPDATE groups SET joined = :joined, membersCount = membersCount + (CASE WHEN :joined = 1 THEN 1 ELSE -1 END) WHERE name = :name")
    suspend fun toggleGroupJoin(name: String, joined: Boolean)

    // --- Events ---
    @Query("SELECT * FROM events ORDER BY date ASC, time ASC")
    fun getAllEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isRSVPed = 1 ORDER BY date ASC")
    fun getMyRSVPedEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Query("UPDATE events SET isRSVPed = :rsvp, attendeesCount = attendeesCount + (CASE WHEN :rsvp = 1 THEN 1 ELSE -1 END) WHERE id = :eventId")
    suspend fun toggleEventRSVP(eventId: Int, rsvp: Boolean)

    // --- Businesses ---
    @Query("SELECT * FROM businesses ORDER BY rating DESC, name ASC")
    fun getAllBusinesses(): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE neighborhood = :neighborhood")
    fun getBusinessesByNeighborhood(neighborhood: String): Flow<List<BusinessEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusiness(business: BusinessEntity)

    // --- Marketplace ---
    @Query("SELECT * FROM marketplace WHERE isSold = 0 ORDER BY timestamp DESC")
    fun getActiveMarketplace(): Flow<List<MarketplaceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItem(item: MarketplaceItem)

    @Query("UPDATE marketplace SET isSold = :sold WHERE id = :id")
    suspend fun setMarketplaceItemSold(id: Int, sold: Boolean)

    // --- City Passports ---
    @Query("SELECT * FROM passport_badges ORDER BY id ASC")
    fun getAllBadges(): Flow<List<PassportBadge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadge(badge: PassportBadge)

    @Query("UPDATE passport_badges SET progress = :progress, isEarned = (CASE WHEN :progress >= maxProgress THEN 1 ELSE 0 END), dateEarned = (CASE WHEN :progress >= maxProgress THEN :timestamp ELSE NULL END) WHERE id = :badgeId")
    suspend fun updateBadgeProgress(badgeId: Int, progress: Int, timestamp: Long = System.currentTimeMillis())

    // --- CityWire News ---
    @Query("SELECT * FROM news ORDER BY timestamp DESC")
    fun getAllNewsArticles(): Flow<List<LocalNewsItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsArticle(article: LocalNewsItem)

    // --- AI Assistant Chat Logs ---
    @Query("SELECT * FROM assistant_messages ORDER BY timestamp ASC")
    fun getChatMessages(): Flow<List<AssistantMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: AssistantMessage)

    @Query("DELETE FROM assistant_messages")
    suspend fun clearChat()
}
