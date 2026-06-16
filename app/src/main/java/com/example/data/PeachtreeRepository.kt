package com.example.data

import kotlinx.coroutines.flow.Flow
import java.io.Serializable

class PeachtreeRepository(private val dao: PeachtreeDao) {

    // --- Posts ---
    val allPosts: Flow<List<PostEntity>> = dao.getAllPosts()
    val newsFeed: Flow<List<PostEntity>> = dao.getNewsFeed()

    fun getPostsByNeighborhood(neighborhood: String): Flow<List<PostEntity>> =
        dao.getPostsByNeighborhood(neighborhood)

    fun getPostsByChannel(channel: String): Flow<List<PostEntity>> =
        dao.getPostsByChannel(channel)

    fun getPostsByGroup(groupName: String): Flow<List<PostEntity>> =
        dao.getPostsByGroup(groupName)

    suspend fun insertPost(post: PostEntity) = dao.insertPost(post)

    suspend fun updatePost(post: PostEntity) = dao.updatePost(post)

    suspend fun deletePost(postId: Int) = dao.deletePost(postId)

    // --- User Profile ---
    suspend fun getUserProfile(userId: Int): User? = dao.getUserById(userId)
    suspend fun saveUserProfile(user: User) = dao.insertUser(user)

    // --- Groups ---
    val allGroups: Flow<List<GroupEntity>> = dao.getAllGroups()
    suspend fun insertGroup(group: GroupEntity) = dao.insertGroup(group)
    suspend fun joinGroup(groupName: String, joined: Boolean) = dao.toggleGroupJoin(groupName, joined)

    // --- Events ---
    val allEvents: Flow<List<EventEntity>> = dao.getAllEvents()
    val rsvpedEvents: Flow<List<EventEntity>> = dao.getMyRSVPedEvents()
    suspend fun insertEvent(event: EventEntity) = dao.insertEvent(event)
    suspend fun toggleRSVP(eventId: Int, isRSVPed: Boolean) = dao.toggleEventRSVP(eventId, isRSVPed)

    // --- Businesses ---
    val allBusinesses: Flow<List<BusinessEntity>> = dao.getAllBusinesses()
    fun getBusinessesByNeighborhood(neighborhood: String): Flow<List<BusinessEntity>> =
        dao.getBusinessesByNeighborhood(neighborhood)
    suspend fun insertBusiness(business: BusinessEntity) = dao.insertBusiness(business)

    // --- Marketplace ---
    val activeMarketplace: Flow<List<MarketplaceItem>> = dao.getActiveMarketplace()
    suspend fun insertMarketplaceItem(item: MarketplaceItem) = dao.insertMarketplaceItem(item)
    suspend fun markMarketplaceItemSold(id: Int, sold: Boolean) = dao.setMarketplaceItemSold(id, sold)

    // --- City Passports ---
    val allBadges: Flow<List<PassportBadge>> = dao.getAllBadges()
    suspend fun insertBadge(badge: PassportBadge) = dao.insertBadge(badge)
    suspend fun updateBadgeProgress(badgeId: Int, progress: Int) = dao.updateBadgeProgress(badgeId, progress)

    // --- CityWire News ---
    val newsArticles: Flow<List<LocalNewsItem>> = dao.getAllNewsArticles()
    suspend fun insertNewsArticle(article: LocalNewsItem) = dao.insertNewsArticle(article)

    // --- AI Assistant Chat Logs ---
    val chatMessages: Flow<List<AssistantMessage>> = dao.getChatMessages()
    suspend fun insertChatMessage(message: AssistantMessage) = dao.insertChatMessage(message)
    suspend fun clearChat() = dao.clearChat()
}
